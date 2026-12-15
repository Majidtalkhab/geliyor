package com.example.features.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.toPersianDigits
import com.example.data.model.CourseAccessState
import com.example.data.model.LastViewedCourseRecord
import com.example.data.model.PurchasedCourseItem
import com.example.data.model.SiteAccountState
import com.example.data.model.SiteLoginMethod
import com.example.data.model.SiteOrderRecord
import com.example.data.model.SiteUserProfile
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PurchasedCourseFilter(val labelFa: String) {
    ALL("همه"),
    ACTIVE("فعال"),
    PENDING("در انتظار پرداخت"),
    INACTIVE("غیرفعال"),
    FAVORITES("علاقه‌مندی‌ها"),
}

@Composable
fun SiteAccountSignedOutCard(
    state: SiteAccountState.SignedOut,
    onOpenLoginSheet: () -> Unit,
    onOpenDirectSiteLogin: () -> Unit,
    onOpenSiteSignup: () -> Unit,
    onCheckBridge: () -> Unit,
) {
    GlassMysticalCard(
        borderColor = Gold.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(RoyalPurple.copy(alpha = 0.6f))
                        .border(1.5.dp, Gold, CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "حساب کاربری وب‌سایت گلیور",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = "ورود یکپارچه با حساب geliyor.ir و دسترسی به دوره‌های خریداری‌شده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                }
            }

            if (state.lastInfoMessage != null) {
                Text(
                    text = state.lastInfoMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftPink,
                )
            }

            if (!state.bridgeStatus.isAvailable && state.bridgeStatus.statusMessageFa.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard.copy(alpha = 0.8f))
                        .padding(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = state.bridgeStatus.statusMessageFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedLavender,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onCheckBridge, enabled = !state.isCheckingBridge) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "بررسی وضعیت اتصال سایت", tint = GoldLight)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BenefitLine("همگام‌سازی خودکار دوره‌های آموزشی خریداری‌شده از ووکامرس")
                BenefitLine("نمایش وضعیت پرداخت، سفارش‌های فعال و در انتظار پرداخت")
                BenefitLine("ورود بدون ساخت حساب تکراری با شماره موبایل (Digits) یا رمز عبور")
            }

            GoldGradientButton(
                text = "ورود به حساب کاربری گلیور",
                leadingIcon = Icons.AutoMirrored.Outlined.Login,
                onClick = onOpenLoginSheet,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_site_login_button"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenDirectSiteLogin,
                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("signed_out_web_portal_button"),
                ) {
                    Icon(Icons.Outlined.Language, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("درگاه سایت", color = GoldLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenSiteSignup,
                    border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("signed_out_signup_button"),
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = null, tint = SoftPink, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت‌نام", color = SoftPink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun BenefitLine(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Gold, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = WhiteText)
    }
}

@Composable
fun SiteAccountProfileHeaderCard(
    state: SiteAccountState.Authenticated,
    onSync: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenNotificationsAndActivity: () -> Unit,
    onOpenLogoutDialog: () -> Unit,
) {
    val profile = state.profile
    val loginMethod = SiteLoginMethod.fromKey(state.session.loginMethod)
    GlassMysticalCard(
        borderColor = Gold.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isSyncing) {
                LinearProgressIndicator(
                    color = Gold,
                    trackColor = DeepPurple,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(RoyalPurple.copy(alpha = 0.65f))
                        .border(1.5.dp, Gold, CircleShape),
                ) {
                    if (profile.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = profile.avatarUrl,
                            contentDescription = "تصویر پروفایل ${profile.displayName}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = profile.displayName.firstOrNull()?.toString() ?: "گ",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.displayName.ifBlank { "کاربر گلیور" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = "حساب سایت گلیور",
                            tint = Gold,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusChip(
                            text = "وضعیت: ${profile.accountStatusFa.ifBlank { "فعال" }}",
                            isPositive = profile.accountStatus != "restricted",
                        )
                        if (state.isOfflineCached) {
                            StatusChip(text = "نمایش آفلاین", isPositive = false)
                        }
                    }
                }

                IconButton(onClick = onOpenNotificationsAndActivity, modifier = Modifier.testTag("site_notifications_button")) {
                    BadgedBox(
                        badge = {
                            if (profile.unreadNotificationsCount > 0) {
                                Badge(containerColor = Gold, contentColor = DeepPurple) {
                                    Text(profile.unreadNotificationsCount.toPersianDigits())
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "اعلان‌ها و فعالیت‌ها", tint = GoldLight)
                    }
                }

                IconButton(onClick = onSync, enabled = !state.isSyncing, modifier = Modifier.testTag("site_sync_button")) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "به‌روزرسانی با سرور", tint = GoldLight)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCard.copy(alpha = 0.7f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ProfileMetaRow("شناسه کاربری / نام کاربری", "${profile.userId.toString().toPersianDigits()} • ${profile.username.ifBlank { "-" }}")
                if (profile.mobile.isNotBlank()) {
                    ProfileMetaRow("شماره موبایل", profile.mobile.toPersianDigits())
                }
                if (profile.email.isNotBlank()) {
                    ProfileMetaRow("ایمیل", profile.email)
                }
                if (profile.registeredAt.isNotBlank()) {
                    ProfileMetaRow("تاریخ عضویت", profile.registeredAt.toPersianDigits())
                }
                ProfileMetaRow("روش اتصال", loginMethod.labelFa)
                if (state.lastSyncedAtMillis > 0L) {
                    val fmt = remember { SimpleDateFormat("HH:mm • yyyy/MM/dd", Locale.US) }
                    ProfileMetaRow("آخرین همگام‌سازی", fmt.format(Date(state.lastSyncedAtMillis)).toPersianDigits())
                }
            }

            if (state.syncErrorMessage != null) {
                Text(
                    text = state.syncErrorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftPink,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenEditProfile,
                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_site_profile_button"),
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ویرایش اطلاعات", color = GoldLight)
                }

                OutlinedButton(
                    onClick = onOpenLogoutDialog,
                    border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("site_logout_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ErrorRose, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("خروج از حساب", color = ErrorRose)
                }
            }
        }
    }
}

@Composable
fun SiteAccountMetricsAndResumeCard(
    activeCoursesCount: Int,
    pendingCoursesCount: Int,
    ordersCount: Int,
    lastViewedCourse: LastViewedCourseRecord?,
    onBrowseCoursesTab: () -> Unit,
    onResumeCourse: (LastViewedCourseRecord) -> Unit,
) {
    GlassMysticalCard(
        borderColor = GoldBorderSubtle,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AccountStatPill(
                    label = "دوره‌های فعال",
                    value = activeCoursesCount.toPersianDigits(),
                    accent = SuccessEmerald,
                    modifier = Modifier.weight(1f),
                )
                AccountStatPill(
                    label = "در انتظار پرداخت",
                    value = pendingCoursesCount.toPersianDigits(),
                    accent = Gold,
                    modifier = Modifier.weight(1f),
                )
                AccountStatPill(
                    label = "کل سفارش‌ها",
                    value = ordersCount.toPersianDigits(),
                    accent = SoftPink,
                    modifier = Modifier.weight(1f),
                )
            }

            if (lastViewedCourse != null && lastViewedCourse.courseUrl.startsWith("https://")) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard.copy(alpha = 0.8f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ادامه آخرین دوره مشاهده‌شده",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedLavender,
                        )
                        Text(
                            text = lastViewedCourse.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = WhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = { onResumeCourse(lastViewedCourse) },
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("resume_last_course_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ادامه", color = GoldLight)
                    }
                }
            }

            OutlinedButton(
                onClick = onBrowseCoursesTab,
                border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("quick_browse_courses_button"),
            ) {
                Icon(Icons.Outlined.School, contentDescription = null, tint = SoftPink, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("دسترسی سریع به آموزش‌ها", color = SoftPink)
            }
        }
    }
}

@Composable
private fun AccountStatPill(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceCard.copy(alpha = 0.75f))
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedLavender,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProfileMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MutedLavender)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = WhiteText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatusChip(text: String, isPositive: Boolean) {
    val tint = if (isPositive) SuccessEmerald else SoftPink
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = tint,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(tint.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
fun PurchasedCourseCard(
    course: PurchasedCourseItem,
    onToggleFavorite: () -> Unit,
    onOpenCourse: () -> Unit,
    onOpenOrderDetail: () -> Unit,
) {
    val accessState = course.accessState
    val statusColor = when (accessState) {
        CourseAccessState.ACTIVE -> SuccessEmerald
        CourseAccessState.PENDING_PAYMENT -> Gold
        CourseAccessState.INACTIVE_REVOKED -> ErrorRose
    }

    GlassMysticalCard(
        borderColor = statusColor.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("purchased_course_card_${course.courseId}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RoyalPurple.copy(alpha = 0.4f)),
                ) {
                    if (course.thumbnailUrl.isNotBlank()) {
                        AsyncImage(
                            model = course.thumbnailUrl,
                            contentDescription = course.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_cosmos_1797145382395),
                            contentDescription = course.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = course.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = if (course.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "علاقه‌مندی دوره",
                                tint = if (course.isFavorite) SoftPink else MutedLavender,
                            )
                        }
                    }

                    if (course.shortDescription.isNotBlank()) {
                        Text(
                            text = course.shortDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (accessState) {
                            CourseAccessState.ACTIVE -> Icons.Outlined.CheckCircle
                            CourseAccessState.PENDING_PAYMENT -> Icons.Outlined.HourglassBottom
                            CourseAccessState.INACTIVE_REVOKED -> Icons.Outlined.LockClock
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = accessState.badgeFa,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                    )
                }
                if (course.orderNumber.isNotBlank()) {
                    Text(
                        text = "سفارش #${course.orderNumber.toPersianDigits()} • ${course.purchaseDate.toPersianDigits()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedLavender,
                    )
                }
            }

            Text(
                text = buildString {
                    if (course.paymentStatusFa.isNotBlank()) append("پرداخت: ${course.paymentStatusFa}")
                    if (course.accessReasonFa.isNotBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append(course.accessReasonFa)
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = SoftPink,
            )

            when {
                course.canEnterCourse -> {
                    GoldGradientButton(
                        text = "ورود به محتوای دوره",
                        leadingIcon = Icons.Outlined.School,
                        onClick = onOpenCourse,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enter_course_button_${course.courseId}"),
                    )
                }
                accessState == CourseAccessState.PENDING_PAYMENT && course.orderDetailUrl.isNotBlank() -> {
                    OutlinedButton(
                        onClick = onOpenOrderDetail,
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("مشاهده و پیگیری وضعیت پرداخت", color = GoldLight)
                    }
                }
            }
        }
    }
}

@Composable
fun PurchasedCourseFiltersRow(
    selected: PurchasedCourseFilter,
    counts: Map<PurchasedCourseFilter, Int>,
    onSelect: (PurchasedCourseFilter) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(PurchasedCourseFilter.entries) { filter ->
            val count = counts[filter] ?: 0
            FilterChip(
                selected = selected == filter,
                onClick = { onSelect(filter) },
                label = { Text("${filter.labelFa} (${count.toPersianDigits()})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Gold,
                    selectedLabelColor = DeepPurple,
                    containerColor = SurfaceCard,
                    labelColor = MutedLavender,
                ),
                modifier = Modifier.testTag("course_filter_${filter.name.lowercase()}"),
            )
        }
    }
}

@Composable
fun SiteOrderCard(
    order: SiteOrderRecord,
    onOpenOrdersPortal: () -> Unit,
) {
    val tint = if (order.isPaid) SuccessEmerald else SoftPink
    GlassMysticalCard(
        onClick = onOpenOrdersPortal,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "سفارش #${order.orderNumber.toPersianDigits()}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = WhiteText,
                    )
                }
                Text(
                    text = order.statusFa,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = tint,
                )
            }
            if (order.itemTitles.isNotEmpty()) {
                Text(
                    text = order.itemTitles.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${order.createdAt.toPersianDigits()} • ${order.paymentMethodFa}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedLavender,
                )
                Text(
                    text = order.totalFormatted.toPersianDigits(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
            }
        }
    }
}

@Composable
fun EditSiteProfileDialog(
    profile: SiteUserProfile,
    onDismiss: () -> Unit,
    onSave: (firstName: String, lastName: String, displayName: String, email: String, onDone: (Boolean, String) -> Unit) -> Unit,
) {
    var firstName by remember(profile) { mutableStateOf(profile.firstName) }
    var lastName by remember(profile) { mutableStateOf(profile.lastName) }
    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var isSaving by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = DeepPurple,
        titleContentColor = GoldLight,
        textContentColor = WhiteText,
        title = { Text("ویرایش اطلاعات پروفایل") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("نام") },
                    singleLine = true,
                    colors = editColors(),
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("نام خانوادگی") },
                    singleLine = true,
                    colors = editColors(),
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("نام نمایشی") },
                    singleLine = true,
                    colors = editColors(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorText = null },
                    label = { Text("ایمیل") },
                    singleLine = true,
                    colors = editColors(),
                )
                if (errorText != null) {
                    Text(text = errorText ?: "", style = MaterialTheme.typography.bodySmall, color = ErrorRose)
                }
            }
        },
        confirmButton = {
            GoldGradientButton(
                text = if (isSaving) "در حال ذخیره..." else "ذخیره تغییرات",
                enabled = !isSaving,
                onClick = {
                    isSaving = true
                    onSave(firstName, lastName, displayName, email) { ok, msg ->
                        isSaving = false
                        if (ok) onDismiss() else errorText = msg
                    }
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("انصراف", color = MutedLavender)
            }
        },
    )
}

@Composable
fun SiteNotificationsAndActivityDialog(
    profile: SiteUserProfile,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepPurple,
        titleContentColor = GoldLight,
        textContentColor = WhiteText,
        title = { Text("اعلان‌ها و تاریخچه فعالیت‌های حساب") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("اعلان‌های حساب", style = MaterialTheme.typography.titleSmall, color = GoldLight)
                if (profile.notifications.isEmpty()) {
                    Text(
                        text = "اعلان جدیدی از سایت ثبت نشده است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                } else {
                    profile.notifications.take(5).forEach { notif ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceCard)
                                .padding(10.dp),
                        ) {
                            Text(notif.title, style = MaterialTheme.typography.labelLarge, color = WhiteText)
                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MutedLavender)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("تاریخچه فعالیت‌ها", style = MaterialTheme.typography.titleSmall, color = SoftPink)
                if (profile.recentActivities.isEmpty()) {
                    Text(
                        text = "فعالیت اخیری در سرور ثبت نشده است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                } else {
                    profile.recentActivities.take(6).forEach { act ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.History, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(act.title, style = MaterialTheme.typography.bodySmall, color = WhiteText)
                                Text(act.timestamp.toPersianDigits(), style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن", color = GoldLight)
            }
        },
    )
}

@Composable
fun SiteLogoutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmLogout: (allDevices: Boolean) -> Unit,
) {
    var allDevices by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepPurple,
        titleContentColor = GoldLight,
        textContentColor = WhiteText,
        title = { Text("خروج از حساب کاربری گلیور") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "آیا مطمئن هستید؟ با خروج از حساب، توکن‌های دسترسی، کوکی‌های ورود و اطلاعات کش‌شده حساب از این دستگاه پاک می‌شوند.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = allDevices,
                        onCheckedChange = { allDevices = it },
                        colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = DeepPurple),
                    )
                    Text("خروج هم‌زمان از سایر دستگاه‌های متصل", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = { onConfirmLogout(allDevices) },
                border = BorderStroke(1.dp, ErrorRose),
                modifier = Modifier.testTag("confirm_site_logout_button"),
            ) {
                Text("بله، خارج شو", color = ErrorRose)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = MutedLavender)
            }
        },
    )
}

@Composable
private fun editColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold,
    unfocusedBorderColor = GoldBorderSubtle,
    focusedTextColor = WhiteText,
    unfocusedTextColor = WhiteText,
    focusedLabelColor = GoldLight,
    unfocusedLabelColor = MutedLavender,
)
