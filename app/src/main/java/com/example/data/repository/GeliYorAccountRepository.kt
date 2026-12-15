package com.example.data.repository

import android.content.Context
import android.webkit.CookieManager
import com.example.core.util.isAllowedInAppUrl
import com.example.data.local.SecureSessionStorage
import com.example.data.model.AuthSessionResponseDto
import com.example.data.model.CachedSiteAccountSnapshot
import com.example.data.model.CourseAccessState
import com.example.data.model.LastViewedCourseRecord
import com.example.data.model.LogoutBody
import com.example.data.model.OtpRequestBody
import com.example.data.model.OtpRequestResponseDto
import com.example.data.model.OtpVerifyBody
import com.example.data.model.PasswordLoginBody
import com.example.data.model.PurchasedCourseItem
import com.example.data.model.RefreshTokenBody
import com.example.data.model.SiteAccountState
import com.example.data.model.SiteAuthSession
import com.example.data.model.SiteBridgeStatus
import com.example.data.model.SiteErrorMapper
import com.example.data.model.SiteLoginMethod
import com.example.data.model.SiteOrderRecord
import com.example.data.model.SiteUserProfile
import com.example.data.model.SsoExchangeBody
import com.example.data.model.UpdateProfileBody
import com.example.data.model.WpApiErrorDto
import com.example.data.remote.GeliYorAccountApi
import com.example.data.remote.GeliYorAccountApiClient
import com.example.data.remote.RemoteApiClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Response
import java.net.URLEncoder
import java.util.Locale

sealed interface WebViewLaunchRequest {
    data class GetUrl(val url: String, val title: String) : WebViewLaunchRequest
    data class PostSso(val consumeUrl: String, val postBodyBytes: ByteArray, val title: String) : WebViewLaunchRequest
}

sealed interface SiteRepoResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : SiteRepoResult<T>
    data class Failure(
        val message: String,
        val apiCode: String? = null,
        val requiresReauth: Boolean = false,
    ) : SiteRepoResult<Nothing>
}

interface WebCookieBridge {
    fun getSiteCookies(): String
    fun clearAllSiteCookies()
}

class AndroidWebCookieBridge : WebCookieBridge {
    override fun getSiteCookies(): String = runCatching {
        CookieManager.getInstance().getCookie("https://geliyor.ir").orEmpty()
    }.getOrDefault("")

    override fun clearAllSiteCookies() {
        runCatching {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
        }
    }
}

class GeliYorAccountRepository(
    private val context: Context,
    private val secureStorage: SecureSessionStorage = SecureSessionStorage(context),
    private val api: GeliYorAccountApi = GeliYorAccountApiClient.create(),
    private val rawHttpClient: OkHttpClient = GeliYorAccountApiClient.authOkHttpClient,
    private val cookieBridge: WebCookieBridge = AndroidWebCookieBridge(),
    private val networkChecker: () -> Boolean = { RemoteApiClient.isNetworkAvailable(context) },
) {
    private val refreshMutex = Mutex()
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val errorAdapter = moshi.adapter(WpApiErrorDto::class.java)

    suspend fun loadInitialAccountState(): SiteAccountState = withContext(Dispatchers.IO) {
        val storedSession = secureStorage.readSession()
        val cachedSnapshot = secureStorage.readAccountSnapshot()

        if (storedSession == null) {
            // Check if user logged in via WebView portal cookie on live site
            val webCookie = cookieBridge.getSiteCookies()
            if (hasWordPressLoggedInCookie(webCookie)) {
                val synced = syncWebPortalCookieSessionInternal(webCookie)
                if (synced != null) return@withContext synced
            }
            val bridge = checkBridgeStatusInternal()
            return@withContext SiteAccountState.SignedOut(
                bridgeStatus = bridge,
                isCheckingBridge = false,
            )
        }

        if (storedSession.isWebPortalSession) {
            val webCookie = cookieBridge.getSiteCookies()
            if (hasWordPressLoggedInCookie(webCookie)) {
                val live = syncWebPortalCookieSessionInternal(webCookie)
                if (live != null) return@withContext live
            }
            if (!networkChecker() && cachedSnapshot != null) {
                return@withContext SiteAccountState.Authenticated(
                    session = storedSession,
                    profile = cachedSnapshot.profile,
                    courses = applyFavorites(cachedSnapshot.courses, cachedSnapshot.favoriteCourseIds),
                    orders = cachedSnapshot.orders,
                    bridgeStatus = SiteBridgeStatus(
                        myAccountUrl = SITE_MY_ACCOUNT_URL,
                        purchasedPageUrl = SITE_PURCHASED_COURSES_URL,
                    ),
                    lastViewedCourse = cachedSnapshot.lastViewedCourse,
                    isOfflineCached = true,
                    lastSyncedAtMillis = cachedSnapshot.lastSyncedAtMillis,
                )
            }
            // Cookie expired on web portal
            secureStorage.clearAll()
            val bridge = checkBridgeStatusInternal()
            return@withContext SiteAccountState.SignedOut(
                bridgeStatus = bridge,
                lastInfoMessage = "نشست وب‌سایت منقضی شده است. لطفاً دوباره وارد شوید.",
            )
        }

        // Native Bearer session
        if (!networkChecker()) {
            return@withContext if (cachedSnapshot != null) {
                SiteAccountState.Authenticated(
                    session = storedSession,
                    profile = cachedSnapshot.profile,
                    courses = applyFavorites(cachedSnapshot.courses, cachedSnapshot.favoriteCourseIds),
                    orders = cachedSnapshot.orders,
                    bridgeStatus = SiteBridgeStatus(isAvailable = true),
                    lastViewedCourse = cachedSnapshot.lastViewedCourse,
                    isOfflineCached = true,
                    lastSyncedAtMillis = cachedSnapshot.lastSyncedAtMillis,
                    syncErrorMessage = "اتصال اینترنت برقرار نیست؛ اطلاعات ذخیره‌شده نمایش داده می‌شود.",
                )
            } else {
                SiteAccountState.SignedOut(
                    bridgeStatus = SiteBridgeStatus(statusMessageFa = "اتصال اینترنت برقرار نیست."),
                    lastInfoMessage = "اتصال اینترنت برقرار نیست.",
                )
            }
        }

        // Return cached state if available while refreshing live, OR perform live sync
        return@withContext syncAuthenticatedSessionInternal(storedSession, cachedSnapshot)
    }

    suspend fun checkBridgeStatus(): SiteBridgeStatus = withContext(Dispatchers.IO) {
        checkBridgeStatusInternal()
    }

    private suspend fun checkBridgeStatusInternal(): SiteBridgeStatus {
        if (!networkChecker()) {
            return SiteBridgeStatus(
                isAvailable = false,
                statusMessageFa = "اتصال اینترنت برقرار نیست.",
                checkedAtMillis = System.currentTimeMillis(),
            )
        }
        return try {
            val resp = api.getBridgeStatus()
            val body = resp.body()
            if (resp.isSuccessful && body?.ok == true) {
                SiteBridgeStatus(
                    isAvailable = true,
                    digitsActive = body.digitsActive,
                    wooCommerceActive = body.wooCommerceActive,
                    siteName = body.siteName.ifBlank { "گلیور" },
                    myAccountUrl = body.myAccountUrl.ifBlank { SITE_MY_ACCOUNT_URL },
                    purchasedPageUrl = body.purchasedPageUrl.ifBlank { SITE_PURCHASED_COURSES_URL },
                    checkedAtMillis = System.currentTimeMillis(),
                    statusMessageFa = "اتصال مستقیم API سایت گلیور فعال است.",
                )
            } else {
                val wpErr = parseErrorDto(resp)
                val msg = if (wpErr?.code == "rest_no_route" || resp.code() == 404) {
                    "ماژول API اختصاصی اپلیکیشن (geliyor-app/v1) هنوز روی وردپرس گلیور نصب نشده است. می‌توانید با «ورود مستقیم از سایت» به حساب و دوره‌های خود دسترسی داشته باشید."
                } else {
                    SiteErrorMapper.map(httpStatus = resp.code(), apiCode = wpErr?.code, serverMessage = wpErr?.message)
                }
                SiteBridgeStatus(
                    isAvailable = false,
                    checkedAtMillis = System.currentTimeMillis(),
                    statusMessageFa = msg,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SiteBridgeStatus(
                isAvailable = false,
                checkedAtMillis = System.currentTimeMillis(),
                statusMessageFa = SiteErrorMapper.map(throwable = e),
            )
        }
    }

    suspend fun requestOtp(rawMobile: String): SiteRepoResult<OtpRequestResponseDto> = withContext(Dispatchers.IO) {
        val mobile = normalizeIranianMobile(rawMobile)
            ?: return@withContext SiteRepoResult.Failure(
                message = "شماره موبایل واردشده معتبر نیست. لطفاً شماره‌ای مانند ۰۹۱۲۳۴۵۶۷۸۹ وارد کنید.",
                apiCode = "invalid_mobile",
            )
        if (!networkChecker()) {
            return@withContext SiteRepoResult.Failure("اتصال اینترنت برقرار نیست.")
        }
        try {
            val resp = api.requestOtp(OtpRequestBody(mobile = mobile))
            val body = resp.body()
            if (resp.isSuccessful && body?.ok == true) {
                SiteRepoResult.Success(body, body.message.ifBlank { "کد تأیید پیامکی ارسال شد." })
            } else {
                val err = parseErrorDto(resp)
                SiteRepoResult.Failure(
                    message = SiteErrorMapper.map(resp.code(), err?.code, err?.message),
                    apiCode = err?.code,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SiteRepoResult.Failure(SiteErrorMapper.map(throwable = e))
        }
    }

    suspend fun verifyOtp(rawMobile: String, rawCode: String): SiteRepoResult<SiteAccountState.Authenticated> =
        withContext(Dispatchers.IO) {
            val mobile = normalizeIranianMobile(rawMobile)
                ?: return@withContext SiteRepoResult.Failure("شماره موبایل معتبر نیست.", "invalid_mobile")
            val code = persianToEnglishDigits(rawCode).filter { it.isDigit() }
            if (code.length < 4) {
                return@withContext SiteRepoResult.Failure("کد تأیید را به‌صورت کامل وارد کنید.", "invalid_otp")
            }
            if (!networkChecker()) {
                return@withContext SiteRepoResult.Failure("اتصال اینترنت برقرار نیست.")
            }
            try {
                val resp = api.verifyOtp(OtpVerifyBody(mobile = mobile, code = code))
                handleAuthResponse(resp, SiteLoginMethod.OTP)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SiteRepoResult.Failure(SiteErrorMapper.map(throwable = e))
            }
        }

    suspend fun loginWithPassword(
        rawIdentifier: String,
        password: String,
    ): SiteRepoResult<SiteAccountState.Authenticated> = withContext(Dispatchers.IO) {
        val cleanId = persianToEnglishDigits(rawIdentifier).trim()
        if (cleanId.isBlank() || password.isEmpty()) {
            return@withContext SiteRepoResult.Failure("نام کاربری / شماره موبایل و رمز عبور را وارد کنید.")
        }
        if (!networkChecker()) {
            return@withContext SiteRepoResult.Failure("اتصال اینترنت برقرار نیست.")
        }
        try {
            val normalizedId = normalizeIranianMobile(cleanId) ?: cleanId
            val resp = api.loginWithPassword(PasswordLoginBody(identifier = normalizedId, password = password))
            handleAuthResponse(resp, SiteLoginMethod.PASSWORD)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SiteRepoResult.Failure(SiteErrorMapper.map(throwable = e))
        }
    }

    private suspend fun handleAuthResponse(
        resp: Response<AuthSessionResponseDto>,
        method: SiteLoginMethod,
    ): SiteRepoResult<SiteAccountState.Authenticated> {
        val body = resp.body()
        if (!resp.isSuccessful || body == null || !body.ok || body.accessToken.isBlank()) {
            val err = parseErrorDto(resp)
            return SiteRepoResult.Failure(
                message = SiteErrorMapper.map(resp.code(), err?.code, err?.message),
                apiCode = err?.code,
            )
        }
        val profile = body.profile ?: SiteUserProfile()
        val now = System.currentTimeMillis()
        val session = SiteAuthSession(
            accessToken = body.accessToken,
            refreshToken = body.refreshToken,
            expiresAtEpochSec = body.expiresAtEpochSec,
            userId = profile.userId,
            loginMethod = method.key,
            lastSyncedAtMillis = now,
        )
        secureStorage.saveSession(session)

        val coursesOrders = fetchCoursesAndOrdersWithSession(session)
        val courses = coursesOrders?.first ?: emptyList()
        val orders = coursesOrders?.second ?: emptyList()

        val snapshot = CachedSiteAccountSnapshot(
            profile = profile,
            courses = courses,
            orders = orders,
            favoriteCourseIds = emptySet(),
            lastSyncedAtMillis = now,
        )
        secureStorage.saveAccountSnapshot(snapshot)

        return SiteRepoResult.Success(
            SiteAccountState.Authenticated(
                session = session,
                profile = profile,
                courses = courses,
                orders = orders,
                bridgeStatus = SiteBridgeStatus(isAvailable = true),
                isSyncing = false,
                isOfflineCached = false,
                lastSyncedAtMillis = now,
            )
        )
    }

    suspend fun syncAccount(): SiteRepoResult<SiteAccountState.Authenticated> = withContext(Dispatchers.IO) {
        val stored = secureStorage.readSession()
        val cached = secureStorage.readAccountSnapshot()
        if (stored == null) {
            val webCookie = cookieBridge.getSiteCookies()
            if (hasWordPressLoggedInCookie(webCookie)) {
                val webSynced = syncWebPortalCookieSessionInternal(webCookie)
                if (webSynced != null) return@withContext SiteRepoResult.Success(webSynced)
            }
            return@withContext SiteRepoResult.Failure("ابتدا وارد حساب کاربری خود شوید.", requiresReauth = true)
        }
        if (stored.isWebPortalSession) {
            val webCookie = cookieBridge.getSiteCookies()
            val synced = if (hasWordPressLoggedInCookie(webCookie)) {
                syncWebPortalCookieSessionInternal(webCookie)
            } else null
            return@withContext if (synced != null) {
                SiteRepoResult.Success(synced, "اطلاعات حساب و دوره‌ها از سایت همگام‌سازی شد.")
            } else {
                SiteRepoResult.Failure("نشست مرورگر سایت پایان یافته است. لطفاً مجدداً وارد شوید.", requiresReauth = true)
            }
        }

        if (!networkChecker()) {
            return@withContext if (cached != null) {
                SiteRepoResult.Success(
                    SiteAccountState.Authenticated(
                        session = stored,
                        profile = cached.profile,
                        courses = applyFavorites(cached.courses, cached.favoriteCourseIds),
                        orders = cached.orders,
                        bridgeStatus = SiteBridgeStatus(isAvailable = true),
                        lastViewedCourse = cached.lastViewedCourse,
                        isOfflineCached = true,
                        lastSyncedAtMillis = cached.lastSyncedAtMillis,
                        syncErrorMessage = "حالت آفلاین: نمایش آخرین اطلاعات همگام‌سازی‌شده",
                    )
                )
            } else {
                SiteRepoResult.Failure("اتصال اینترنت برقرار نیست.")
            }
        }

        val state = syncAuthenticatedSessionInternal(stored, cached)
        when (state) {
            is SiteAccountState.Authenticated -> {
                if (state.syncErrorMessage != null && state.isOfflineCached) {
                    SiteRepoResult.Failure(state.syncErrorMessage)
                } else {
                    SiteRepoResult.Success(state, "اطلاعات حساب و دوره‌های شما به‌روزرسانی شد.")
                }
            }
            is SiteAccountState.SignedOut ->
                SiteRepoResult.Failure(
                    message = state.lastInfoMessage ?: "نشست کاربری منقضی شده است.",
                    requiresReauth = true,
                )
            SiteAccountState.Loading -> SiteRepoResult.Failure("در حال بارگذاری...")
        }
    }

    private suspend fun syncAuthenticatedSessionInternal(
        session: SiteAuthSession,
        cached: CachedSiteAccountSnapshot?,
    ): SiteAccountState {
        val activeSession = ensureValidBearerSession(session)
        if (activeSession == null) {
            secureStorage.clearAll()
            val bridge = checkBridgeStatusInternal()
            return SiteAccountState.SignedOut(
                bridgeStatus = bridge,
                lastInfoMessage = "اعتبار نشست شما به پایان رسیده است. لطفاً دوباره وارد شوید.",
            )
        }

        return try {
            val bearer = "Bearer ${activeSession.accessToken}"
            val meResp = api.getProfile(bearer)
            if (meResp.code() == 401 || meResp.code() == 403) {
                secureStorage.clearAll()
                return SiteAccountState.SignedOut(
                    bridgeStatus = checkBridgeStatusInternal(),
                    lastInfoMessage = SiteErrorMapper.map(httpStatus = meResp.code()),
                )
            }
            val freshProfile = meResp.body()?.profile ?: cached?.profile
            if (!meResp.isSuccessful || freshProfile == null) {
                val err = parseErrorDto(meResp)
                val msg = SiteErrorMapper.map(meResp.code(), err?.code, err?.message)
                return fallbackToCacheOrError(activeSession, cached, msg)
            }

            val coResp = api.getCoursesAndOrders(bearer)
            val favIds = cached?.favoriteCourseIds.orEmpty()
            val rawCourses = coResp.body()?.courses ?: cached?.courses.orEmpty()
            val courses = applyFavorites(rawCourses, favIds)
            val orders = coResp.body()?.orders ?: cached?.orders.orEmpty()

            val now = System.currentTimeMillis()
            val updatedSession = activeSession.copy(lastSyncedAtMillis = now)
            secureStorage.saveSession(updatedSession)
            secureStorage.saveAccountSnapshot(
                CachedSiteAccountSnapshot(
                    profile = freshProfile,
                    courses = courses,
                    orders = orders,
                    favoriteCourseIds = favIds,
                    lastViewedCourse = cached?.lastViewedCourse,
                    lastSyncedAtMillis = now,
                )
            )
            SiteAccountState.Authenticated(
                session = updatedSession,
                profile = freshProfile,
                courses = courses,
                orders = orders,
                bridgeStatus = SiteBridgeStatus(isAvailable = true),
                lastViewedCourse = cached?.lastViewedCourse,
                isSyncing = false,
                isOfflineCached = false,
                lastSyncedAtMillis = now,
                syncErrorMessage = if (!coResp.isSuccessful) "خطا در دریافت لیست جدید دوره‌ها" else null,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            fallbackToCacheOrError(activeSession, cached, SiteErrorMapper.map(throwable = e))
        }
    }

    private fun fallbackToCacheOrError(
        session: SiteAuthSession,
        cached: CachedSiteAccountSnapshot?,
        errMsg: String,
    ): SiteAccountState {
        return if (cached != null) {
            SiteAccountState.Authenticated(
                session = session,
                profile = cached.profile,
                courses = applyFavorites(cached.courses, cached.favoriteCourseIds),
                orders = cached.orders,
                bridgeStatus = SiteBridgeStatus(isAvailable = true),
                lastViewedCourse = cached.lastViewedCourse,
                isSyncing = false,
                isOfflineCached = true,
                lastSyncedAtMillis = cached.lastSyncedAtMillis,
                syncErrorMessage = errMsg,
            )
        } else {
            SiteAccountState.SignedOut(
                bridgeStatus = SiteBridgeStatus(statusMessageFa = errMsg),
                lastInfoMessage = errMsg,
            )
        }
    }

    private suspend fun ensureValidBearerSession(session: SiteAuthSession): SiteAuthSession? {
        if (!session.isAccessTokenExpiringSoon()) return session
        return refreshMutex.withLock {
            val latest = secureStorage.readSession() ?: session
            if (!latest.isAccessTokenExpiringSoon()) return@withLock latest
            if (latest.refreshToken.isBlank()) return@withLock null
            try {
                val resp = api.refreshToken(RefreshTokenBody(latest.refreshToken))
                val body = resp.body()
                if (resp.isSuccessful && body?.ok == true && body.accessToken.isNotBlank()) {
                    val rotated = latest.copy(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken.ifBlank { latest.refreshToken },
                        expiresAtEpochSec = body.expiresAtEpochSec,
                        lastSyncedAtMillis = System.currentTimeMillis(),
                    )
                    secureStorage.saveSession(rotated)
                    rotated
                } else {
                    null
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep existing session if only transient network glitch and cached snapshot exists
                if (!networkChecker()) latest else null
            }
        }
    }

    private suspend fun fetchCoursesAndOrdersWithSession(
        session: SiteAuthSession,
    ): Pair<List<PurchasedCourseItem>, List<SiteOrderRecord>>? {
        return runCatching {
            val resp = api.getCoursesAndOrders("Bearer ${session.accessToken}")
            val body = resp.body()
            if (resp.isSuccessful && body?.ok == true) {
                body.courses to body.orders
            } else null
        }.getOrNull()
    }

    suspend fun updateProfile(
        firstName: String,
        lastName: String,
        displayName: String,
        email: String,
    ): SiteRepoResult<SiteUserProfile> = withContext(Dispatchers.IO) {
        val current = secureStorage.readSession()
            ?: return@withContext SiteRepoResult.Failure("ابتدا وارد حساب کاربری خود شوید.", requiresReauth = true)
        if (!current.isNativeBearerSession) {
            return@withContext SiteRepoResult.Failure(
                "ویرایش مستقیم پروفایل نیازمند نصب افزونه رابط API گلیور است. هم‌اکنون می‌توانید از صفحه پروفایل سایت ویرایش کنید."
            )
        }
        val active = ensureValidBearerSession(current)
            ?: return@withContext SiteRepoResult.Failure("نشست منقضی شده است.", requiresReauth = true)

        try {
            val resp = api.updateProfile(
                bearer = "Bearer ${active.accessToken}",
                body = UpdateProfileBody(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    displayName = displayName.trim(),
                    email = email.trim(),
                ),
            )
            val updated = resp.body()?.profile
            if (resp.isSuccessful && resp.body()?.ok == true && updated != null) {
                val snap = secureStorage.readAccountSnapshot() ?: CachedSiteAccountSnapshot()
                secureStorage.saveAccountSnapshot(snap.copy(profile = updated, lastSyncedAtMillis = System.currentTimeMillis()))
                SiteRepoResult.Success(updated, resp.body()?.message ?: "اطلاعات با موفقیت ذخیره شد.")
            } else {
                val err = parseErrorDto(resp)
                SiteRepoResult.Failure(SiteErrorMapper.map(resp.code(), err?.code, err?.message), err?.code)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SiteRepoResult.Failure(SiteErrorMapper.map(throwable = e))
        }
    }

    suspend fun prepareWebViewLaunch(
        targetUrl: String,
        title: String,
    ): WebViewLaunchRequest = withContext(Dispatchers.IO) {
        val safeUrl = if (targetUrl.startsWith("https://") && isAllowedInAppUrl(targetUrl)) {
            targetUrl
        } else {
            SITE_PURCHASED_COURSES_URL
        }
        val session = secureStorage.readSession()
        if (session != null && session.isNativeBearerSession && networkChecker()) {
            val active = ensureValidBearerSession(session)
            if (active != null) {
                val sso = runCatching {
                    api.exchangeSsoTicket("Bearer ${active.accessToken}", SsoExchangeBody(safeUrl))
                }.getOrNull()
                val body = sso?.body()
                if (sso?.isSuccessful == true && body?.ok == true && body.ticket.isNotBlank() && body.consumeUrl.startsWith("https://")) {
                    val encoded = URLEncoder.encode(body.ticket, "UTF-8")
                    return@withContext WebViewLaunchRequest.PostSso(
                        consumeUrl = body.consumeUrl,
                        postBodyBytes = "ticket=$encoded".toByteArray(Charsets.UTF_8),
                        title = title,
                    )
                }
            }
        }
        WebViewLaunchRequest.GetUrl(url = safeUrl, title = title)
    }

    suspend fun syncFromWebViewPortalIfLoggedIn(): SiteAccountState.Authenticated? = withContext(Dispatchers.IO) {
        val cookies = cookieBridge.getSiteCookies()
        if (!hasWordPressLoggedInCookie(cookies)) return@withContext null
        syncWebPortalCookieSessionInternal(cookies)
    }

    private suspend fun syncWebPortalCookieSessionInternal(cookieHeader: String): SiteAccountState.Authenticated? {
        return try {
            val accountReq = Request.Builder()
                .url(SITE_MY_ACCOUNT_URL)
                .header("Cookie", cookieHeader)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14)")
                .build()
            val html = rawHttpClient.newCall(accountReq).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string().orEmpty() else ""
            }
            if (html.isBlank()) return null

            val nonce = extractWpRestNonce(html)
            var wpUserId = 0L
            var wpName = "کاربر گلیور"
            var wpSlug = ""
            var avatarUrl = ""

            if (nonce != null) {
                val wpMe = runCatching { api.getWpUserMeWithCookie(cookieHeader, nonce) }.getOrNull()
                val dto = wpMe?.body()
                if (wpMe?.isSuccessful == true && dto != null && dto.id > 0L) {
                    wpUserId = dto.id
                    wpName = dto.name.ifBlank { dto.slug }.ifBlank { "کاربر گلیور" }
                    wpSlug = dto.slug
                    avatarUrl = dto.avatarUrls?.get("96") ?: dto.avatarUrls?.values?.firstOrNull().orEmpty()
                }
            }

            if (wpUserId == 0L && !html.contains("my_account", ignoreCase = true) && !html.contains("woocommerce-MyAccount")) {
                return null
            }

            // Also inspect /my_account/purchased-products/ HTML for real purchased links
            val purchasedReq = Request.Builder()
                .url(SITE_PURCHASED_COURSES_URL)
                .header("Cookie", cookieHeader)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14)")
                .build()
            val purchasedHtml = rawHttpClient.newCall(purchasedReq).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string().orEmpty() else ""
            }
            val parsedCourses = parsePurchasedCoursesFromAccountHtml(purchasedHtml)

            val now = System.currentTimeMillis()
            val session = SiteAuthSession(
                accessToken = "",
                refreshToken = "",
                expiresAtEpochSec = 0L,
                userId = wpUserId,
                loginMethod = SiteLoginMethod.WEB_PORTAL.key,
                lastSyncedAtMillis = now,
            )
            val profile = SiteUserProfile(
                userId = wpUserId,
                username = wpSlug,
                displayName = wpName,
                avatarUrl = avatarUrl,
                accountStatus = "active",
                accountStatusFa = "متصل از طریق درگاه وب",
            )
            val existingSnapshot = secureStorage.readAccountSnapshot()
            val cachedFavs = existingSnapshot?.favoriteCourseIds.orEmpty()
            val courses = applyFavorites(parsedCourses, cachedFavs)
            secureStorage.saveSession(session)
            secureStorage.saveAccountSnapshot(
                CachedSiteAccountSnapshot(
                    profile = profile,
                    courses = courses,
                    orders = emptyList(),
                    favoriteCourseIds = cachedFavs,
                    lastViewedCourse = existingSnapshot?.lastViewedCourse,
                    lastSyncedAtMillis = now,
                )
            )
            val bridgeStatus = checkBridgeStatusInternal()
            SiteAccountState.Authenticated(
                session = session,
                profile = profile,
                courses = courses,
                orders = emptyList(),
                bridgeStatus = bridgeStatus,
                lastViewedCourse = existingSnapshot?.lastViewedCourse,
                isSyncing = false,
                isOfflineCached = false,
                lastSyncedAtMillis = now,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun toggleFavoriteCourse(courseId: String): Set<String> = withContext(Dispatchers.IO) {
        secureStorage.toggleFavoriteCourse(courseId)
    }

    suspend fun recordLastViewedCourse(
        courseId: String,
        title: String,
        courseUrl: String,
    ): LastViewedCourseRecord? = withContext(Dispatchers.IO) {
        secureStorage.recordLastViewedCourse(courseId, title, courseUrl)
    }

    suspend fun logout(allDevices: Boolean = false): SiteAccountState.SignedOut = withContext(Dispatchers.IO) {
        val current = secureStorage.readSession()
        if (current != null && current.isNativeBearerSession && networkChecker()) {
            runCatching {
                api.logout(
                    bearer = "Bearer ${current.accessToken}",
                    body = LogoutBody(refreshToken = current.refreshToken, allDevices = allDevices),
                )
            }
        }
        cookieBridge.clearAllSiteCookies()
        secureStorage.clearAll()
        val bridge = checkBridgeStatusInternal()
        SiteAccountState.SignedOut(
            bridgeStatus = bridge,
            lastInfoMessage = "خروج از حساب کاربری سایت با موفقیت انجام شد.",
        )
    }

    private fun parseErrorDto(resp: Response<*>): WpApiErrorDto? {
        val raw = runCatching { resp.errorBody()?.string() }.getOrNull().orEmpty()
        if (raw.isBlank()) return null
        return runCatching { errorAdapter.fromJson(raw) }.getOrNull()
            ?: runCatching {
                val json = JSONObject(raw)
                WpApiErrorDto(
                    ok = false,
                    code = json.optString("code"),
                    message = json.optString("message"),
                )
            }.getOrNull()
    }

    private fun extractWpRestNonce(html: String): String? {
        val regex = Regex("""wpApiSettings\s*=\s*\{[^}]*"nonce"\s*:\s*"([a-zA-Z0-9]+)""""")
        return regex.find(html)?.groupValues?.getOrNull(1)
    }

    private fun parsePurchasedCoursesFromAccountHtml(html: String): List<PurchasedCourseItem> {
        if (html.isBlank()) return emptyList()
        // Extract real product/lesson links rendered inside WooCommerce purchased-products or cms_lesson lists
        val itemRegex = Regex(
            """<a[^>]+href="(https://geliyor\.ir/(?:product|course|\?cms_lesson=)[^"]+)"[^>]*>([^<]{3,120})</a>""",
            RegexOption.IGNORE_CASE,
        )
        val seenUrls = mutableSetOf<String>()
        val results = mutableListOf<PurchasedCourseItem>()
        itemRegex.findAll(html).forEachIndexed { idx, match ->
            val url = match.groupValues[1].trim()
            val title = match.groupValues[2].replace(Regex("\\s+"), " ").trim()
            if (url !in seenUrls && title.isNotBlank() && !title.contains("مشاهده سبد")) {
                seenUrls += url
                results += PurchasedCourseItem(
                    courseId = "web_${idx}_${url.hashCode().toUInt()}",
                    productId = 0L,
                    title = title,
                    shortDescription = "دوره فعال در پنل کاربری سایت گلیور",
                    paymentStatus = "completed",
                    paymentStatusFa = "تأییدشده در حساب سایت",
                    accessStatus = CourseAccessState.ACTIVE.wireKey,
                    accessReasonFa = "قابل مشاهده در پنل کاربری سایت",
                    courseUrl = url,
                )
            }
        }
        return results
    }

    private fun applyFavorites(
        courses: List<PurchasedCourseItem>,
        favorites: Set<String>,
    ): List<PurchasedCourseItem> = courses.map { it.copy(isFavorite = it.courseId in favorites) }

    private fun hasWordPressLoggedInCookie(cookieHeader: String): Boolean =
        cookieHeader.contains("wordpress_logged_in_", ignoreCase = true)

    companion object {
        const val SITE_MY_ACCOUNT_URL = "https://geliyor.ir/my_account/"
        const val SITE_SIGNUP_URL = "https://geliyor.ir/signup/"
        const val SITE_PURCHASED_COURSES_URL = "https://geliyor.ir/my_account/purchased-products/"
        const val SITE_ORDERS_URL = "https://geliyor.ir/my_account/orders/"

        fun persianToEnglishDigits(input: String): String {
            val sb = StringBuilder(input.length)
            for (ch in input) {
                when (ch) {
                    in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                    in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                    else -> sb.append(ch)
                }
            }
            return sb.toString()
        }

        fun normalizeIranianMobile(raw: String): String? {
            val digits = persianToEnglishDigits(raw).filter { it.isDigit() }
            val national = when {
                digits.length == 12 && digits.startsWith("989") -> digits.substring(2)
                digits.length == 11 && digits.startsWith("09") -> digits.substring(1)
                digits.length == 10 && digits.startsWith("9") -> digits
                else -> return null
            }
            return "0$national"
        }

        fun isValidEmail(raw: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return true // optional unless user enters one
            return Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(trimmed)
        }
    }
}
