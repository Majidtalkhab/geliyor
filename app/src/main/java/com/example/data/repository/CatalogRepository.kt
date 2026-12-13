package com.example.data.repository

import android.content.Context
import android.text.Html
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.local.CatalogDiskCache
import com.example.data.remote.RemoteApiClient
import com.example.data.model.CourseItem
import com.example.data.model.StoreProduct
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CatalogResult<T>(
    val items: List<T>,
    val isLiveFromApi: Boolean,
)

class CatalogRepository(
    private val appContext: Context? = null,
    private val diskCache: CatalogDiskCache? = null,
) {
    private var cachedCourses: List<CourseItem>? = null
    private var cachedCoursesAtMs: Long = 0L

    private var cachedProducts: List<StoreProduct>? = null
    private var cachedProductsAtMs: Long = 0L

    fun loadCachedCoursesImmediate(): CatalogResult<CourseItem>? {
        val cached = diskCache?.readCourses() ?: return null
        cachedCourses = cached.items
        cachedCoursesAtMs = cached.cachedAtMillis
        return CatalogResult(cached.items, isLiveFromApi = true)
    }

    fun loadCachedProductsImmediate(): CatalogResult<StoreProduct>? {
        val cached = diskCache?.readProducts() ?: return null
        cachedProducts = cached.items
        cachedProductsAtMs = cached.cachedAtMillis
        return CatalogResult(cached.items, isLiveFromApi = true)
    }

    suspend fun fetchCourses(forceRefresh: Boolean = false): CatalogResult<CourseItem> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val memoryValid = !forceRefresh && cachedCourses != null && (now - cachedCoursesAtMs) < CACHE_TTL_MS
            if (memoryValid) {
                return@withContext CatalogResult(cachedCourses!!, isLiveFromApi = true)
            }

            val diskEnvelope = if (!forceRefresh) diskCache?.readCourses() else null
            if (diskEnvelope != null && (now - diskEnvelope.cachedAtMillis) < CACHE_TTL_MS) {
                cachedCourses = diskEnvelope.items
                cachedCoursesAtMs = diskEnvelope.cachedAtMillis
                return@withContext CatalogResult(diskEnvelope.items, isLiveFromApi = true)
            }

            // 1. Try WooCommerce Store API for product category "course-divinatio" on geliyor.ir
            val storeApiCourses = runCatching { fetchCoursesFromWooStoreApi() }
                .onFailure { if (it is CancellationException) throw it }
                .getOrNull()
                .orEmpty()
            if (storeApiCourses.isNotEmpty()) {
                cachedCourses = storeApiCourses
                cachedCoursesAtMs = now
                diskCache?.writeCourses(storeApiCourses)
                prefetchImages(storeApiCourses.mapNotNull { it.imageUrl })
                return@withContext CatalogResult(storeApiCourses, isLiveFromApi = true)
            }

            // 2. Fall back to fetching & parsing https://geliyor.ir/product-category/course-divinatio HTML
            val htmlCourses = runCatching { fetchCoursesFromCategoryHtml(COURSES_PAGE_URL) }
                .onFailure { if (it is CancellationException) throw it }
                .getOrNull()
                .orEmpty()
            if (htmlCourses.isNotEmpty()) {
                cachedCourses = htmlCourses
                cachedCoursesAtMs = now
                diskCache?.writeCourses(htmlCourses)
                prefetchImages(htmlCourses.mapNotNull { it.imageUrl })
                return@withContext CatalogResult(htmlCourses, isLiveFromApi = true)
            }

            // 3. Return stale disk cache if offline / unreachable before static fallback
            val staleDisk = diskCache?.readCourses()
            if (staleDisk != null) {
                return@withContext CatalogResult(staleDisk.items, isLiveFromApi = true)
            }

            CatalogResult(curatedCoursesFallback, isLiveFromApi = false)
        }

    private suspend fun fetchCoursesFromWooStoreApi(): List<CourseItem> {
        val terms = runCatching {
            RemoteApiClient.geliYorApi.getProductCategories(slug = COURSES_CATEGORY_SLUG)
        }.getOrNull().orEmpty()

        val targetTermId = terms.firstOrNull {
            it.slug.equals(COURSES_CATEGORY_SLUG, ignoreCase = true) ||
                it.slug.contains("course-divinatio", ignoreCase = true)
        }?.id

        val rawProducts = if (targetTermId != null && targetTermId > 0L) {
            RemoteApiClient.geliYorApi.getCourseProducts(
                categoryId = targetTermId.toString(),
                perPage = 24,
                page = 1,
            )
        } else {
            RemoteApiClient.geliYorApi.getCourseProducts(
                categoryId = null,
                perPage = 30,
                page = 1,
            ).filter { dto ->
                dto.categories.orEmpty().any { cat ->
                    cat.slug.contains("course-divinatio", ignoreCase = true) ||
                        cat.name.contains("آموزش")
                }
            }
        }

        return rawProducts.map { dto ->
            val rawPrice = dto.prices?.price?.toLongOrNull() ?: 0L
            val minor = dto.prices?.currencyMinorUnit ?: 0
            val normalized = if (minor > 0) rawPrice / pow10(minor) else rawPrice
            val toman = if (normalized > 20_000_000L) normalized / 10L else normalized
            CourseItem(
                id = "geliyor_wc_${dto.id}",
                title = stripHtml(dto.name).ifBlank { "دوره آموزشی گلیور" },
                description = stripHtml(dto.shortDescription.ifBlank { dto.description })
                    .ifBlank { "دوره آموزشی تخصصی آکادمی گلیور — آموزش گام‌به‌گام و کاربردی." },
                instructor = "آکادمی گلیور",
                duration = "دسترسی آنلاین در گلیور",
                level = dto.categories?.firstOrNull()?.name?.let { stripHtml(it) }
                    ?.ifBlank { null } ?: "دوره آموزشی",
                priceToman = toman.coerceAtLeast(0L),
                imageUrl = dto.images?.firstOrNull()?.src ?: dto.images?.firstOrNull()?.thumbnail,
                webUrl = dto.permalink.ifBlank { COURSES_PAGE_URL },
            )
        }
    }

    private fun fetchCoursesFromCategoryHtml(pageUrl: String): List<CourseItem> {
        val request = okhttp3.Request.Builder()
            .url(pageUrl)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .build()
        val html = RemoteApiClient.okHttp.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            response.body?.string().orEmpty()
        }
        if (html.isBlank()) return emptyList()

        val blockMatches = PRODUCT_LIST_ITEM_REGEX.findAll(html).toList()
            .ifEmpty { PRODUCT_ARTICLE_REGEX.findAll(html).toList() }
            .ifEmpty { PRODUCT_DIV_CARD_REGEX.findAll(html).toList() }

        val parsed = blockMatches.mapIndexedNotNull { index, match ->
            val block = match.groupValues.getOrNull(1) ?: match.value
            val titleRaw = PRODUCT_TITLE_REGEX.find(block)?.groupValues?.getOrNull(1)
                ?: ALT_TITLE_REGEX.find(block)?.groupValues?.getOrNull(1)
                ?: return@mapIndexedNotNull null
            val title = stripHtml(titleRaw)
            if (title.isBlank()) return@mapIndexedNotNull null

            val rawLink = PRODUCT_LINK_REGEX.find(block)?.groupValues?.getOrNull(1)
                ?: GENERIC_LINK_REGEX.find(block)?.groupValues?.getOrNull(1)
            val productUrl = normalizeUrl(rawLink) ?: COURSES_PAGE_URL

            val imageUrl = IMAGE_URL_REGEX.findAll(block)
                .mapNotNull { normalizeUrl(it.groupValues.getOrNull(1)) }
                .firstOrNull { candidate ->
                    candidate.startsWith("http") && !candidate.startsWith("data:")
                }

            val priceSection = SALE_INS_REGEX.find(block)?.groupValues?.getOrNull(1) ?: block
            val priceText = PRICE_BDI_REGEX.find(priceSection)?.groupValues?.getOrNull(1)
                ?.let { stripHtml(it) }
                ?: PRICE_AMOUNT_REGEX.find(priceSection)?.groupValues?.getOrNull(1)
                    ?.let { stripHtml(it) }
                ?: ""
            val priceToman = if (block.contains("رایگان")) 0L else extractTomanAmount(priceText)

            CourseItem(
                id = "geliyor_html_${index}_${productUrl.hashCode()}",
                title = title,
                description = "دوره تخصصی گلیور — مشاهده سرفصل‌های کامل و ثبت‌نام مستقیم در وب‌سایت.",
                instructor = "آکادمی گلیور",
                duration = "آموزش آنلاین",
                level = "دوره آموزشی",
                priceToman = priceToman,
                imageUrl = imageUrl,
                webUrl = productUrl,
            )
        }.distinctBy { it.webUrl + "|" + it.title }

        return parsed
    }

    private fun normalizeUrl(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty() || trimmed.startsWith("data:") || trimmed.startsWith("#")) return null
        return when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("/") -> "https://geliyor.ir$trimmed"
            else -> null
        }
    }

    suspend fun fetchProducts(forceRefresh: Boolean = false): CatalogResult<StoreProduct> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val memoryValid = !forceRefresh && cachedProducts != null && (now - cachedProductsAtMs) < CACHE_TTL_MS
            if (memoryValid) {
                return@withContext CatalogResult(cachedProducts!!, isLiveFromApi = true)
            }

            val diskEnvelope = if (!forceRefresh) diskCache?.readProducts() else null
            if (diskEnvelope != null && (now - diskEnvelope.cachedAtMillis) < CACHE_TTL_MS) {
                cachedProducts = diskEnvelope.items
                cachedProductsAtMs = diskEnvelope.cachedAtMillis
                return@withContext CatalogResult(diskEnvelope.items, isLiveFromApi = true)
            }

            try {
                val remoteProducts = RemoteApiClient.marjanCardApi.getProducts(perPage = 12, page = 1)
                if (remoteProducts.isNotEmpty()) {
                    val mapped = remoteProducts.map { dto ->
                        val rawPrice = dto.prices?.price?.toLongOrNull() ?: 0L
                        val minor = dto.prices?.currencyMinorUnit ?: 0
                        val normalized = if (minor > 0) rawPrice / pow10(minor) else rawPrice
                        // WooCommerce IR often configures Rial or Toman; normalize safely for display
                        val toman = if (normalized > 20_000_000L) normalized / 10L else normalized
                        StoreProduct(
                            id = "wc_${dto.id}",
                            title = stripHtml(dto.name).ifBlank { "محصول مرجان کارت" },
                            description = stripHtml(dto.shortDescription.ifBlank { dto.description })
                                .ifBlank { "کارت اورجینال با چاپ مخملی و کیفیت کلکسیونی مرجان کارت." },
                            categoryName = dto.categories?.firstOrNull()?.name?.let { stripHtml(it) }
                                ?: "کارت تاروت",
                            priceToman = toman.coerceAtLeast(0L),
                            inStock = dto.isInStock,
                            imageUrl = dto.images?.firstOrNull()?.src ?: dto.images?.firstOrNull()?.thumbnail,
                            checkoutUrl = dto.permalink.ifBlank { "https://marjancard.ir/" },
                        )
                    }
                    cachedProducts = mapped
                    cachedProductsAtMs = now
                    diskCache?.writeProducts(mapped)
                    prefetchImages(mapped.mapNotNull { it.imageUrl })
                    return@withContext CatalogResult(mapped, isLiveFromApi = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Gracefully fall back to disk cache or curated MarjanCard catalog
            }

            val staleDisk = diskCache?.readProducts()
            if (staleDisk != null) {
                return@withContext CatalogResult(staleDisk.items, isLiveFromApi = true)
            }

            CatalogResult(curatedProductsFallback, isLiveFromApi = false)
        }

    fun prefetchKeySitePages() {
        val ctx = appContext ?: return
        listOf(
            COURSES_PAGE_URL,
            "https://marjancard.ir/",
            "https://geliyor.ir/",
        ).forEach { url ->
            RemoteApiClient.prefetchWebPageToDisk(ctx, url)
        }
    }

    fun invalidateMemoryCache() {
        cachedCourses = null
        cachedCoursesAtMs = 0L
        cachedProducts = null
        cachedProductsAtMs = 0L
    }

    private fun prefetchImages(urls: List<String>) {
        val ctx = appContext ?: return
        val loader = ctx.imageLoader
        urls.distinct().take(12).forEach { imageUrl ->
            val request = ImageRequest.Builder(ctx)
                .data(imageUrl)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
            loader.enqueue(request)
        }
    }

    private fun extractTomanAmount(rawPrice: String): Long {
        if (rawPrice.isBlank()) return 0L
        val asciiDigits = buildString {
            for (ch in rawPrice) {
                when (ch) {
                    in '0'..'9' -> append(ch)
                    in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                    in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                }
            }
        }
        val num = asciiDigits.toLongOrNull() ?: 0L
        return if (rawPrice.contains("ریال") && num >= 10L) num / 10L else num
    }

    private fun stripHtml(html: String): String {
        return Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT).toString().trim()
    }

    private fun pow10(exp: Int): Long {
        var result = 1L
        repeat(exp.coerceIn(0, 6)) { result *= 10L }
        return result
    }

    companion object {
        const val COURSES_CATEGORY_SLUG = "course-divinatio"
        const val COURSES_PAGE_URL = "https://geliyor.ir/product-category/course-divinatio"
        private const val CACHE_TTL_MS = 30 * 60 * 1000L

        private val PRODUCT_LIST_ITEM_REGEX = Regex(
            """<li\b[^>]*class="[^"]*\bproduct\b[^"]*"[^>]*>([\s\S]*?)</li>""",
            RegexOption.IGNORE_CASE,
        )
        private val PRODUCT_ARTICLE_REGEX = Regex(
            """<article\b[^>]*class="[^"]*\bproduct\b[^"]*"[^>]*>([\s\S]*?)</article>""",
            RegexOption.IGNORE_CASE,
        )
        private val PRODUCT_DIV_CARD_REGEX = Regex(
            """<div\b[^>]*class="[^"]*\b(?:product-small|product-grid-item|wd-product)\b[^"]*"[^>]*>([\s\S]*?)</div>\s*</div>""",
            RegexOption.IGNORE_CASE,
        )
        private val PRODUCT_TITLE_REGEX = Regex(
            """<(?:h2|h3|p)[^>]*class="[^"]*(?:woocommerce-loop-product__title|product-title|wd-entities-title)[^"]*"[^>]*>([\s\S]*?)</(?:h2|h3|p)>""",
            RegexOption.IGNORE_CASE,
        )
        private val ALT_TITLE_REGEX = Regex(
            """<h2[^>]*>([\s\S]*?)</h2>""",
            RegexOption.IGNORE_CASE,
        )
        private val PRODUCT_LINK_REGEX = Regex(
            """href="(https?://[^"]*/product/[^"]+)"""",
            RegexOption.IGNORE_CASE,
        )
        private val GENERIC_LINK_REGEX = Regex(
            """href="(https?://geliyor\.ir/[^"]+)"""",
            RegexOption.IGNORE_CASE,
        )
        private val IMAGE_URL_REGEX = Regex(
            """(?:data-lazy-src|data-src|src)="([^"]+)"""",
            RegexOption.IGNORE_CASE,
        )
        private val SALE_INS_REGEX = Regex(
            """<ins>([\s\S]*?)</ins>""",
            RegexOption.IGNORE_CASE,
        )
        private val PRICE_BDI_REGEX = Regex(
            """<bdi>([\s\S]*?)</bdi>""",
            RegexOption.IGNORE_CASE,
        )
        private val PRICE_AMOUNT_REGEX = Regex(
            """<span[^>]*class="[^"]*woocommerce-Price-amount[^"]*"[^>]*>([\s\S]*?)</span>""",
            RegexOption.IGNORE_CASE,
        )

        val curatedCoursesFallback: List<CourseItem> = listOf(
            CourseItem(
                id = "course_tarot_basic",
                title = "دوره جامع آموزش تاروت کبیر و صغیر",
                description = "شناخت کامل ۷۸ کارت تاروت، چیدمان‌های کاربردی و تکنیک‌های شهودی برای تفسیر حرفه‌ای.",
                instructor = "آکادمی گلیور",
                duration = "۱۲ ساعت آموزش ویدئویی",
                level = "مقدماتی تا پیشرفته",
                priceToman = 1_450_000L,
                imageUrl = null,
                webUrl = COURSES_PAGE_URL,
            ),
            CourseItem(
                id = "course_coffee",
                title = "آموزش تخصصی فال قهوه و نمادشناسی فنجان",
                description = "اصول خوانش لبه، میانه و بن فنجان، تشخیص نمادهای زمانی و ترکیب معانی به زبان ساده.",
                instructor = "اساتید گلیور",
                duration = "۸ ساعت آموزش",
                level = "مقدماتی",
                priceToman = 980_000L,
                imageUrl = null,
                webUrl = COURSES_PAGE_URL,
            ),
            CourseItem(
                id = "course_lenormand",
                title = "دوره پیشرفته چیدمان بزرگ لنورماند",
                description = "تحلیل گرند تابلو، خانه کارت‌ها و زمان‌بندی رویدادها با متد اروپایی.",
                instructor = "آکادمی گلیور",
                duration = "۱۰ ساعت آموزش",
                level = "تخصصی",
                priceToman = 1_290_000L,
                imageUrl = null,
                webUrl = COURSES_PAGE_URL,
            ),
            CourseItem(
                id = "course_hafez_intro",
                title = "آیین تفأل و رمزگشایی غزلیات حافظ",
                description = "آشنایی رایگان با آداب نیت، تعبیر عرفانی ابیات و درک پیام‌های کلیدی لسان‌الغیب.",
                instructor = "اساتید گلیور",
                duration = "۳ ساعت وبینار",
                level = "عمومی",
                priceToman = 0L,
                imageUrl = null,
                webUrl = COURSES_PAGE_URL,
            ),
        )

        val curatedProductsFallback: List<StoreProduct> = listOf(
            StoreProduct(
                id = "prod_gold_tarot",
                title = "دسته کارت تاروت طلاکوب سلطنتی مرجان",
                description = "۷۸ کارت با حاشیه طلاکوب درخشان، روکش مخملی مات و دفترچه راهنمای فارسی.",
                categoryName = "تاروت کلکسیونی",
                priceToman = 890_000L,
                inStock = true,
                imageUrl = null,
                checkoutUrl = "https://marjancard.ir/",
            ),
            StoreProduct(
                id = "prod_lenormand_classic",
                title = "کارت فال لنورماند ۳۶ عددی مرجان کارت",
                description = "چاپ باکیفیت روی مقوای لمینت مات مقاوم، مناسب فال‌های روزانه و گرند تابلو.",
                categoryName = "لنورماند",
                priceToman = 560_000L,
                inStock = true,
                imageUrl = null,
                checkoutUrl = "https://marjancard.ir/",
            ),
            StoreProduct(
                id = "prod_velvet_cloth",
                title = "رومیزی مخمل بنفش چیدمان تاروت",
                description = "پارچه مخمل دست‌دوز با نقش‌ونگار طلایی هندسه مقدس برای چیدمان کارت‌ها.",
                categoryName = "لوازم جانبی",
                priceToman = 420_000L,
                inStock = true,
                imageUrl = null,
                checkoutUrl = "https://marjancard.ir/",
            ),
            StoreProduct(
                id = "prod_love_oracle",
                title = "اوراکل پیام‌های عشق و آگاهی",
                description = "۴۴ کارت الهام‌بخش فارسی برای خودآگاهی، روابط عاطفی و تمرین روزانه.",
                categoryName = "اوراکل فارسی",
                priceToman = 640_000L,
                inStock = true,
                imageUrl = null,
                checkoutUrl = "https://marjancard.ir/",
            ),
        )
    }
}
