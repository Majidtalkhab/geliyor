package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SecureSessionStorage
import com.example.data.local.SessionCipher
import com.example.data.model.CachedSiteAccountSnapshot
import com.example.data.model.CourseAccessState
import com.example.data.model.SiteAccountState
import com.example.data.model.SiteAuthSession
import com.example.data.model.SiteErrorMapper
import com.example.data.model.SiteUserProfile
import com.example.data.remote.GeliYorAccountApiClient
import com.example.data.repository.GeliYorAccountRepository
import com.example.data.repository.SiteRepoResult
import com.example.data.repository.WebCookieBridge
import com.example.data.repository.WebViewLaunchRequest
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.SocketTimeoutException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SiteAccountIntegrationTest {

    private class TestXorCipher : SessionCipher {
        override fun encrypt(plainBytes: ByteArray): ByteArray =
            ByteArray(plainBytes.size) { i -> (plainBytes[i].toInt() xor 0x5A).toByte() }

        override fun decrypt(encryptedBlob: ByteArray): ByteArray =
            ByteArray(encryptedBlob.size) { i -> (encryptedBlob[i].toInt() xor 0x5A).toByte() }
    }

    private class FakeCookieBridge(
        var cookies: String = "",
    ) : WebCookieBridge {
        var clearCount = 0
        override fun getSiteCookies(): String = cookies
        override fun clearAllSiteCookies() {
            clearCount++
            cookies = ""
        }
    }

    private fun jsonResponse(request: okhttp3.Request, code: Int, json: String): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code in 200..299) "OK" else "ERR")
            .body(json.toResponseBody("application/json; charset=utf-8".toMediaType()))
            .build()

    @Test
    fun `secure storage encrypts session and wipes completely on clearAll`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = SecureSessionStorage(context, TestXorCipher())
        storage.clearAll()

        val session = SiteAuthSession(
            accessToken = "header.payload.sig",
            refreshToken = "42.secret_refresh",
            expiresAtEpochSec = 9999999999L,
            userId = 42L,
            loginMethod = "otp",
        )
        storage.saveSession(session)
        storage.saveAccountSnapshot(
            CachedSiteAccountSnapshot(
                profile = SiteUserProfile(userId = 42L, displayName = "مریم", mobile = "09123456789"),
                lastSyncedAtMillis = 12345L,
            )
        )

        val readBack = storage.readSession()
        assertNotNull(readBack)
        assertEquals("header.payload.sig", readBack?.accessToken)
        assertEquals(42L, storage.readAccountSnapshot()?.profile?.userId)

        storage.clearAll()
        assertNull(storage.readSession())
        assertNull(storage.readAccountSnapshot())
    }

    @Test
    fun `iranian mobile normalization supports persian digits and country codes`() {
        assertEquals("09123456789", GeliYorAccountRepository.normalizeIranianMobile("۰۹۱۲۳۴۵۶۷۸۹"))
        assertEquals("09123456789", GeliYorAccountRepository.normalizeIranianMobile("+98 912 345 6789"))
        assertEquals("09123456789", GeliYorAccountRepository.normalizeIranianMobile("989123456789"))
        assertEquals("09123456789", GeliYorAccountRepository.normalizeIranianMobile("9123456789"))
        assertNull(GeliYorAccountRepository.normalizeIranianMobile("12345"))
        assertNull(GeliYorAccountRepository.normalizeIranianMobile("08123456789"))
    }

    @Test
    fun `otp login syncs profile and enforces active pending and cancelled course access rules`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = SecureSessionStorage(context, TestXorCipher()).apply { clearAll() }
        val cookies = FakeCookieBridge()

        val interceptor = Interceptor { chain ->
            val req = chain.request()
            val path = req.url.encodedPath
            when {
                path.endsWith("/status") -> jsonResponse(
                    req, 200,
                    """{"ok":true,"version":"1.0.0","siteName":"گلیور","digitsActive":true,"wooCommerceActive":true}""",
                )
                path.endsWith("/auth/otp/request") -> jsonResponse(
                    req, 200,
                    """{"ok":true,"message":"کد ارسال شد","expiresInSec":180,"resendWaitSec":60}""",
                )
                path.endsWith("/auth/otp/verify") -> jsonResponse(
                    req, 200,
                    """{"ok":true,"accessToken":"acc_1","refreshToken":"15.ref_1","expiresAtEpochSec":9999999999,"loginMethod":"otp","profile":{"userId":15,"username":"sara_g","displayName":"سارا","mobile":"09120001122","email":"sara@example.com","registeredAt":"1404/01/10","accountStatus":"active","accountStatusFa":"فعال"}}""",
                )
                path.endsWith("/courses") -> jsonResponse(
                    req, 200,
                    """{"ok":true,"courses":[
                        {"courseId":"2620","productId":2620,"title":"آموزش فال قهوه حرفه ای","purchaseDate":"1404/09/01","orderId":501,"orderNumber":"501","paymentStatus":"completed","paymentStatusFa":"تکمیل شده","accessStatus":"active","accessReasonFa":"دسترسی کامل","courseUrl":"https://geliyor.ir/?cms_lesson=fal-ghahve"},
                        {"courseId":"2430","productId":2430,"title":"آموزش لنورماند","purchaseDate":"1404/09/05","orderId":502,"orderNumber":"502","paymentStatus":"pending","paymentStatusFa":"در انتظار پرداخت","accessStatus":"pending","accessReasonFa":"در انتظار پرداخت","courseUrl":""},
                        {"courseId":"2471","productId":2471,"title":"آموزش فال پاسور","purchaseDate":"1404/08/10","orderId":503,"orderNumber":"503","paymentStatus":"cancelled","paymentStatusFa":"لغو شده","accessStatus":"inactive","accessReasonFa":"سفارش لغو شده","courseUrl":""}
                    ],"orders":[{"orderId":501,"orderNumber":"501","createdAt":"1404/09/01","status":"completed","statusFa":"تکمیل شده","paymentMethodFa":"درگاه بانکی","totalFormatted":"1,100,000 تومان","itemTitles":["آموزش فال قهوه حرفه ای"],"isPaid":true}]}""",
                )
                path.endsWith("/auth/sso-exchange") -> jsonResponse(
                    req, 200,
                    """{"ok":true,"ticket":"one_time_ticket_abc","consumeUrl":"https://geliyor.ir/wp-json/geliyor-app/v1/auth/sso-consume","targetUrl":"https://geliyor.ir/?cms_lesson=fal-ghahve","expiresIn":60}""",
                )
                path.endsWith("/me") -> jsonResponse(
                    req, 200,
                    """{"ok":true,"profile":{"userId":15,"username":"sara_g","displayName":"سارا","mobile":"09120001122","email":"sara@example.com","registeredAt":"1404/01/10","accountStatus":"active","accountStatusFa":"فعال"}}""",
                )
                path.endsWith("/auth/logout") -> jsonResponse(req, 200, """{"ok":true}""")
                else -> jsonResponse(req, 404, """{"code":"rest_no_route"}""")
            }
        }
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
        val api = GeliYorAccountApiClient.create("https://geliyor.ir/", client)
        val repo = GeliYorAccountRepository(
            context = context,
            secureStorage = storage,
            api = api,
            rawHttpClient = client,
            cookieBridge = cookies,
            networkChecker = { true },
        )

        val otpReq = repo.requestOtp("۰۹۱۲۰۰۰۱۱۲۲")
        assertTrue(otpReq is SiteRepoResult.Success)

        val verifyRes = repo.verifyOtp("09120001122", "123456")
        assertTrue(verifyRes is SiteRepoResult.Success)
        val authState = (verifyRes as SiteRepoResult.Success).data
        assertEquals("سارا", authState.profile.displayName)
        assertEquals(3, authState.courses.size)

        val activeCourse = authState.courses.first { it.courseId == "2620" }
        val pendingCourse = authState.courses.first { it.courseId == "2430" }
        val cancelledCourse = authState.courses.first { it.courseId == "2471" }

        assertEquals(CourseAccessState.ACTIVE, activeCourse.accessState)
        assertTrue(activeCourse.canEnterCourse)
        assertEquals(CourseAccessState.PENDING_PAYMENT, pendingCourse.accessState)
        assertFalse(pendingCourse.canEnterCourse)
        assertEquals(CourseAccessState.INACTIVE_REVOKED, cancelledCourse.accessState)
        assertFalse(cancelledCourse.canEnterCourse)

        // Record last viewed course & verify persistence across sync and initial reload
        val recorded = repo.recordLastViewedCourse(activeCourse.courseId, activeCourse.title, activeCourse.courseUrl)
        assertNotNull(recorded)
        assertEquals("2620", storage.readAccountSnapshot()?.lastViewedCourse?.courseId)

        val synced = repo.syncAccount()
        assertTrue(synced is SiteRepoResult.Success)
        assertEquals("2620", (synced as SiteRepoResult.Success).data.lastViewedCourse?.courseId)

        val reloaded = repo.loadInitialAccountState()
        assertTrue(reloaded is SiteAccountState.Authenticated)
        assertEquals("2620", (reloaded as SiteAccountState.Authenticated).lastViewedCourse?.courseId)

        // SSO launch uses POST ticket (never leaks token in URL)
        val webReq = repo.prepareWebViewLaunch(activeCourse.courseUrl, activeCourse.title)
        assertTrue(webReq is WebViewLaunchRequest.PostSso)
        assertFalse((webReq as WebViewLaunchRequest.PostSso).consumeUrl.contains("one_time_ticket_abc"))
        assertTrue(String(webReq.postBodyBytes).contains("ticket=one_time_ticket_abc"))

        // Logout clears storage & cookies including lastViewedCourse
        val signedOut = repo.logout()
        assertNull(storage.readSession())
        assertNull(storage.readAccountSnapshot())
        assertEquals(1, cookies.clearCount)
        assertTrue(signedOut.bridgeStatus.isAvailable)
    }

    @Test
    fun `missing server bridge reports clear rest_no_route message and offline mode serves encrypted cache`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = SecureSessionStorage(context, TestXorCipher()).apply { clearAll() }
        val cookies = FakeCookieBridge()
        var online = true

        val interceptor = Interceptor { chain ->
            jsonResponse(chain.request(), 404, """{"code":"rest_no_route","message":"No route was found"}""")
        }
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
        val api = GeliYorAccountApiClient.create("https://geliyor.ir/", client)
        val repo = GeliYorAccountRepository(
            context = context,
            secureStorage = storage,
            api = api,
            rawHttpClient = client,
            cookieBridge = cookies,
            networkChecker = { online },
        )

        val initial = repo.loadInitialAccountState()
        assertTrue(initial is SiteAccountState.SignedOut)
        val signedOut = initial as SiteAccountState.SignedOut
        assertFalse(signedOut.bridgeStatus.isAvailable)
        assertTrue(signedOut.bridgeStatus.statusMessageFa.contains("geliyor-app/v1"))

        // Seed stored session + offline cached snapshot and switch offline
        storage.saveSession(SiteAuthSession("tok", "ref", 9999999999L, 7L, "password"))
        storage.saveAccountSnapshot(
            CachedSiteAccountSnapshot(
                profile = SiteUserProfile(userId = 7L, displayName = "علی"),
                lastSyncedAtMillis = 1000L,
            )
        )
        online = false
        val offlineState = repo.loadInitialAccountState()
        assertTrue(offlineState is SiteAccountState.Authenticated)
        assertTrue((offlineState as SiteAccountState.Authenticated).isOfflineCached)
        assertEquals("علی", offlineState.profile.displayName)
    }

    @Test
    fun `persian error mapper covers all auth and network error cases`() {
        assertTrue(SiteErrorMapper.map(apiCode = "invalid_otp").contains("کد تأیید"))
        assertTrue(SiteErrorMapper.map(apiCode = "otp_expired").contains("منقضی"))
        assertTrue(SiteErrorMapper.map(apiCode = "invalid_credentials").contains("رمز عبور"))
        assertTrue(SiteErrorMapper.map(httpStatus = 429).contains("تلاش"))
        assertTrue(SiteErrorMapper.map(throwable = SocketTimeoutException()).contains("طول کشید"))
    }
}
