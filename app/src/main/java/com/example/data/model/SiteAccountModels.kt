package com.example.data.model

import androidx.annotation.Keep
import com.squareup.moshi.Json
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

enum class SiteLoginMethod(val key: String, val labelFa: String) {
    OTP("otp", "کد تأیید پیامکی (Digits)"),
    PASSWORD("password", "نام کاربری / موبایل و رمز عبور"),
    WEB_PORTAL("web_portal", "درگاه مستقیم وب‌سایت گلیور");

    companion object {
        fun fromKey(raw: String): SiteLoginMethod =
            entries.firstOrNull { it.key == raw } ?: PASSWORD
    }
}

enum class CourseAccessState(val wireKey: String, val badgeFa: String) {
    ACTIVE("active", "دسترسی فعال"),
    PENDING_PAYMENT("pending", "در انتظار پرداخت"),
    INACTIVE_REVOKED("inactive", "غیرفعال / لغوشده");

    companion object {
        fun fromWire(raw: String): CourseAccessState = when (raw.lowercase()) {
            "active" -> ACTIVE
            "pending", "on-hold" -> PENDING_PAYMENT
            else -> INACTIVE_REVOKED
        }
    }
}

data class SiteBridgeStatus(
    val isAvailable: Boolean = false,
    val digitsActive: Boolean = false,
    val wooCommerceActive: Boolean = false,
    val siteName: String = "گلیور",
    val myAccountUrl: String = "https://geliyor.ir/my_account/",
    val purchasedPageUrl: String = "https://geliyor.ir/my_account/purchased-products/",
    val checkedAtMillis: Long = 0L,
    val statusMessageFa: String = "",
)

@Keep
data class SiteAuthSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtEpochSec: Long = 0L,
    val userId: Long = 0L,
    val loginMethod: String = SiteLoginMethod.PASSWORD.key,
    val lastSyncedAtMillis: Long = 0L,
) {
    val isNativeBearerSession: Boolean
        get() = accessToken.isNotBlank() && refreshToken.isNotBlank() && userId > 0L

    val isWebPortalSession: Boolean
        get() = loginMethod == SiteLoginMethod.WEB_PORTAL.key && userId >= 0L && accessToken.isBlank()

    fun isAccessTokenExpiringSoon(nowEpochSec: Long = System.currentTimeMillis() / 1000L): Boolean =
        accessToken.isBlank() || expiresAtEpochSec <= (nowEpochSec + 45L)
}

@Keep
data class SiteNotificationItem(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val dateFa: String = "",
    val isUnread: Boolean = false,
)

@Keep
data class SiteActivityItem(
    val title: String = "",
    val timestamp: String = "",
)

@Keep
data class SiteUserProfile(
    val userId: Long = 0L,
    val username: String = "",
    val displayName: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val mobile: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val registeredAt: String = "",
    val accountStatus: String = "active",
    val accountStatusFa: String = "فعال",
    val unreadNotificationsCount: Int = 0,
    val notifications: List<SiteNotificationItem> = emptyList(),
    val recentActivities: List<SiteActivityItem> = emptyList(),
)

@Keep
data class PurchasedCourseItem(
    val courseId: String = "",
    val productId: Long = 0L,
    val title: String = "",
    val shortDescription: String = "",
    val thumbnailUrl: String = "",
    val purchaseDate: String = "",
    val orderId: Long = 0L,
    val orderNumber: String = "",
    val paymentStatus: String = "",
    val paymentStatusFa: String = "",
    val accessStatus: String = CourseAccessState.INACTIVE_REVOKED.wireKey,
    val accessReasonFa: String = "",
    val courseUrl: String = "",
    val orderDetailUrl: String = "",
    val priceFormatted: String = "",
    val isFavorite: Boolean = false,
) {
    val accessState: CourseAccessState
        get() = CourseAccessState.fromWire(accessStatus)

    val canEnterCourse: Boolean
        get() = accessState == CourseAccessState.ACTIVE && courseUrl.startsWith("https://")
}

@Keep
data class SiteOrderRecord(
    val orderId: Long = 0L,
    val orderNumber: String = "",
    val createdAt: String = "",
    val status: String = "",
    val statusFa: String = "",
    val paymentMethodFa: String = "",
    val totalFormatted: String = "",
    val itemTitles: List<String> = emptyList(),
    val isPaid: Boolean = false,
)

@Keep
data class LastViewedCourseRecord(
    val courseId: String = "",
    val title: String = "",
    val courseUrl: String = "",
    val viewedAtMillis: Long = 0L,
)

@Keep
data class CachedSiteAccountSnapshot(
    val profile: SiteUserProfile = SiteUserProfile(),
    val courses: List<PurchasedCourseItem> = emptyList(),
    val orders: List<SiteOrderRecord> = emptyList(),
    val favoriteCourseIds: Set<String> = emptySet(),
    val lastViewedCourse: LastViewedCourseRecord? = null,
    val lastSyncedAtMillis: Long = 0L,
)

sealed interface SiteAccountState {
    data object Loading : SiteAccountState

    data class SignedOut(
        val bridgeStatus: SiteBridgeStatus = SiteBridgeStatus(),
        val isCheckingBridge: Boolean = false,
        val lastInfoMessage: String? = null,
    ) : SiteAccountState

    data class Authenticated(
        val session: SiteAuthSession,
        val profile: SiteUserProfile,
        val courses: List<PurchasedCourseItem>,
        val orders: List<SiteOrderRecord>,
        val bridgeStatus: SiteBridgeStatus,
        val lastViewedCourse: LastViewedCourseRecord? = null,
        val isSyncing: Boolean = false,
        val isOfflineCached: Boolean = false,
        val lastSyncedAtMillis: Long = 0L,
        val syncErrorMessage: String? = null,
    ) : SiteAccountState
}

// --- Network Wire DTOs ---

@Keep
data class BridgeStatusDto(
    val ok: Boolean = false,
    val version: String = "",
    val siteName: String = "",
    val digitsActive: Boolean = false,
    val wooCommerceActive: Boolean = false,
    val myAccountUrl: String = "https://geliyor.ir/my_account/",
    val purchasedPageUrl: String = "https://geliyor.ir/my_account/purchased-products/",
)

@Keep
data class OtpRequestBody(
    val mobile: String,
)

@Keep
data class OtpRequestResponseDto(
    val ok: Boolean = false,
    val message: String = "",
    val expiresInSec: Int = 180,
    val resendWaitSec: Int = 60,
)

@Keep
data class OtpVerifyBody(
    val mobile: String,
    val code: String,
)

@Keep
data class PasswordLoginBody(
    val identifier: String,
    val password: String,
)

@Keep
data class RefreshTokenBody(
    val refreshToken: String,
)

@Keep
data class LogoutBody(
    val refreshToken: String = "",
    val allDevices: Boolean = false,
)

@Keep
data class SsoExchangeBody(
    val targetUrl: String,
)

@Keep
data class SsoExchangeResponseDto(
    val ok: Boolean = false,
    val ticket: String = "",
    val consumeUrl: String = "",
    val targetUrl: String = "",
    val expiresIn: Int = 60,
)

@Keep
data class AuthSessionResponseDto(
    val ok: Boolean = false,
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtEpochSec: Long = 0L,
    val loginMethod: String = "password",
    val profile: SiteUserProfile? = null,
)

@Keep
data class ProfileResponseDto(
    val ok: Boolean = false,
    val message: String = "",
    val profile: SiteUserProfile? = null,
)

@Keep
data class UpdateProfileBody(
    val firstName: String,
    val lastName: String,
    val displayName: String,
    val email: String,
)

@Keep
data class CoursesAndOrdersResponseDto(
    val ok: Boolean = false,
    val courses: List<PurchasedCourseItem> = emptyList(),
    val orders: List<SiteOrderRecord> = emptyList(),
)

@Keep
data class WpApiErrorDto(
    val ok: Boolean = false,
    val code: String = "",
    val message: String = "",
)

@Keep
data class WpRestUserMeDto(
    val id: Long = 0L,
    val name: String = "",
    val slug: String = "",
    @Json(name = "avatar_urls") val avatarUrls: Map<String, String>? = null,
)

object SiteErrorMapper {
    fun map(httpStatus: Int? = null, apiCode: String? = null, serverMessage: String? = null, throwable: Throwable? = null): String {
        val code = apiCode?.lowercase().orEmpty()
        return when {
            code == "rest_no_route" || httpStatus == 404 && code.contains("route") ->
                "ماژول API حساب کاربری گلیور (geliyor-app/v1) هنوز روی سایت نصب یا فعال نشده است. می‌توانید موقتاً از «ورود مستقیم از سایت» استفاده کنید."
            code == "invalid_mobile" -> "شماره موبایل واردشده معتبر نیست. لطفاً شماره‌ای مانند ۰۹۱۲۳۴۵۶۷۸۹ وارد کنید."
            code == "user_not_found" ->
                serverMessage?.takeIf { it.isNotBlank() }
                    ?: "حسابی با این مشخصات در سایت گلیور یافت نشد. ابتدا در سایت ثبت‌نام کنید."
            code == "invalid_otp" -> "کد تأیید واردشده نادرست است. لطفاً دوباره بررسی کنید."
            code == "otp_expired" -> "کد تأیید منقضی شده است. لطفاً درخواست کد جدید بدهید."
            code == "invalid_credentials" -> "نام کاربری، شماره موبایل یا رمز عبور نادرست است."
            code == "duplicate_email" -> "این ایمیل قبلاً برای حساب کاربری دیگری ثبت شده است."
            code == "invalid_email" -> "فرمت ایمیل واردشده معتبر نیست."
            code == "account_restricted" -> "حساب کاربری شما در سایت گلیور محدود یا غیرفعال شده است."
            code == "sms_gateway_unavailable" ->
                serverMessage?.takeIf { it.isNotBlank() }
                    ?: "سرویس ارسال پیامک سایت در حال حاضر آماده نیست؛ از ورود با رمز عبور یا درگاه مستقیم سایت استفاده کنید."
            code == "rate_limited" || httpStatus == 429 ->
                "تعداد تلاش‌های شما زیاد بود. لطفاً چند دقیقه صبر کنید و دوباره امتحان نمایید."
            code == "token_expired" || code == "invalid_token" || httpStatus == 401 ->
                "نشست کاربری شما منقضی شده است. لطفاً مجدداً وارد شوید."
            httpStatus == 403 -> "شما مجوز دسترسی به این بخش را ندارید."
            httpStatus != null && httpStatus >= 500 ->
                "سرور گلیور موقتاً با خطای داخلی مواجه شد. لطفاً لحظاتی دیگر تلاش کنید."
            throwable is SocketTimeoutException ->
                "پاسخ سرور گلیور بیش از حد طول کشید. لطفاً اتصال اینترنت را بررسی کرده و دوباره تلاش کنید."
            throwable is UnknownHostException || throwable is IOException ->
                "اتصال اینترنت برقرار نیست یا دسترسی به سرور گلیور ممکن نشد."
            !serverMessage.isNullOrBlank() -> serverMessage
            else -> "خطایی در ارتباط با سرور گلیور رخ داد. لطفاً دوباره تلاش کنید."
        }
    }
}
