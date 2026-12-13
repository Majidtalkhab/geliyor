package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class WpRenderedText(
    val rendered: String = "",
)

data class WpMediaDetails(
    @Json(name = "source_url") val sourceUrl: String? = null,
)

data class WpEmbedded(
    @Json(name = "wp:featuredmedia") val featuredMedia: List<WpMediaDetails>? = null,
)

data class WpPostDto(
    val id: Long = 0,
    val link: String = "",
    val title: WpRenderedText = WpRenderedText(),
    val excerpt: WpRenderedText = WpRenderedText(),
    @Json(name = "_embedded") val embedded: WpEmbedded? = null,
)

data class WooImageDto(
    val src: String? = null,
    val thumbnail: String? = null,
)

data class WooPricesDto(
    val price: String? = null,
    @Json(name = "currency_minor_unit") val currencyMinorUnit: Int? = 0,
)

data class WooCategoryDto(
    val id: Long = 0,
    val name: String = "",
    val slug: String = "",
)

data class WooStoreCategoryTermDto(
    val id: Long = 0,
    val name: String = "",
    val slug: String = "",
    val link: String = "",
)

data class WooStoreProductDto(
    val id: Long = 0,
    val name: String = "",
    val permalink: String = "",
    @Json(name = "short_description") val shortDescription: String = "",
    val description: String = "",
    @Json(name = "is_in_stock") val isInStock: Boolean = true,
    val prices: WooPricesDto? = null,
    val images: List<WooImageDto>? = null,
    val categories: List<WooCategoryDto>? = null,
)

interface GeliYorWpApi {
    @GET("wp-json/wc/store/v1/products/categories")
    suspend fun getProductCategories(
        @Query("slug") slug: String = "course-divinatio",
    ): List<WooStoreCategoryTermDto>

    @GET("wp-json/wc/store/v1/products")
    suspend fun getCourseProducts(
        @Query("category") categoryId: String? = null,
        @Query("per_page") perPage: Int = 24,
        @Query("page") page: Int = 1,
    ): List<WooStoreProductDto>

    @GET("wp-json/wp/v2/posts")
    suspend fun getPosts(
        @Query("per_page") perPage: Int = 10,
        @Query("_embed") embed: Int = 1,
    ): List<WpPostDto>
}

interface MarjanCardStoreApi {
    // Public WooCommerce Store API (requires no consumer secret in APK)
    @GET("wp-json/wc/store/v1/products")
    suspend fun getProducts(
        @Query("per_page") perPage: Int = 12,
        @Query("page") page: Int = 1,
    ): List<WooStoreProductDto>
}

object RemoteApiClient {
    private const val HEADER_FORCE_NETWORK = "X-GeliYor-Force-Network"
    private const val HTTP_CACHE_SIZE_BYTES = 25L * 1024L * 1024L

    @Volatile
    private var appContext: android.content.Context? = null

    @Volatile
    private var httpCache: okhttp3.Cache? = null

    fun init(context: android.content.Context) {
        val app = context.applicationContext
        if (appContext == null) {
            appContext = app
            val cacheDir = java.io.File(app.cacheDir, "geliyor_http_cache").apply { mkdirs() }
            httpCache = okhttp3.Cache(cacheDir, HTTP_CACHE_SIZE_BYTES)
        }
    }

    fun isNetworkAvailable(context: android.content.Context? = appContext): Boolean {
        val ctx = context ?: return true
        val cm = ctx.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
            ?: return true
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun clearHttpCache() {
        runCatching { httpCache?.evictAll() }
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val offlineCacheInterceptor = okhttp3.Interceptor { chain ->
        var request = chain.request()
        val forceNetwork = request.header(HEADER_FORCE_NETWORK) == "true"
        if (forceNetwork) {
            request = request.newBuilder()
                .removeHeader(HEADER_FORCE_NETWORK)
                .cacheControl(okhttp3.CacheControl.FORCE_NETWORK)
                .build()
        } else if (!isNetworkAvailable()) {
            request = request.newBuilder()
                .header("Cache-Control", "public, only-if-cached, max-stale=604800")
                .build()
        }
        chain.proceed(request)
    }

    private val onlineCacheRewriteInterceptor = okhttp3.Interceptor { chain ->
        val response = chain.proceed(chain.request())
        if (response.isSuccessful && chain.request().method == "GET") {
            response.newBuilder()
                .removeHeader("Pragma")
                .header("Cache-Control", "public, max-age=1800")
                .build()
        } else {
            response
        }
    }

    val okHttp: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor(offlineCacheInterceptor)
            .addNetworkInterceptor(onlineCacheRewriteInterceptor)
        httpCache?.let { builder.cache(it) }
        builder.build()
    }

    val geliYorApi: GeliYorWpApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://geliyor.ir/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeliYorWpApi::class.java)
    }

    val marjanCardApi: MarjanCardStoreApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://marjancard.ir/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(MarjanCardStoreApi::class.java)
    }

    fun prefetchWebPageToDisk(context: android.content.Context, url: String) {
        init(context)
        if (!isNetworkAvailable(context)) return
        runCatching {
            val req = okhttp3.Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                .build()
            okHttp.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    if (body.length > 200) {
                        saveHtmlSnapshot(context, url, body)
                    }
                }
            }
        }
    }

    fun saveHtmlSnapshot(context: android.content.Context, url: String, html: String) {
        if (html.length < 200) return
        runCatching {
            val dir = java.io.File(context.applicationContext.cacheDir, "geliyor_web_snapshots").apply { mkdirs() }
            val key = url.hashCode().toUInt().toString(16)
            java.io.File(dir, "$key.html").writeText(html)
        }
    }

    fun readHtmlSnapshot(context: android.content.Context, url: String): String? {
        return runCatching {
            val dir = java.io.File(context.applicationContext.cacheDir, "geliyor_web_snapshots")
            val key = url.hashCode().toUInt().toString(16)
            val file = java.io.File(dir, "$key.html")
            if (file.exists() && file.length() > 200) file.readText() else null
        }.getOrNull()
    }
}
