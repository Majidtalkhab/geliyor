package com.example.features.account

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Cached
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.UiState
import com.example.core.ui.GeliYorLogo
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.formatFortuneTimestamp
import com.example.core.util.formatPersianTime
import com.example.core.util.toPersianDigits
import com.example.core.util.todayDateKey
import com.example.data.local.CatalogDiskCache
import com.example.data.local.FortuneDataset
import com.example.data.local.LocalAppPreferences
import com.example.data.model.FortuneRecord
import com.example.data.model.UserProfile
import com.example.features.auth.GoogleSignInButton
import com.example.features.auth.signOut
import com.example.notifications.NotificationChannels
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AccountScreen(
    isSignedIn: Boolean,
    profileState: UiState<UserProfile?>,
    fortunesState: UiState<List<FortuneRecord>>,
    localPrefs: LocalAppPreferences,
    onUpdateReminderSettings: (displayName: String, enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onToggleFavorite: (fortuneId: String, currentFavorite: Boolean) -> Unit,
    onDeleteFortune: (fortuneId: String) -> Unit,
    onOpenWebPortal: (url: String, title: String) -> Unit,
    onReplayOnboarding: () -> Unit,
    onClearAppCache: () -> Unit,
    onOpenContact: () -> Unit,
    onAuthFeedback: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser = if (isSignedIn) Firebase.auth.currentUser else null

    var showAboutDialog by remember { mutableStateOf(false) }
    var selectedFortune by remember { mutableStateOf<FortuneRecord?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var cacheSizeBytes by remember { mutableLongStateOf(0L) }
    var hasNotificationPermission by remember {
        mutableStateOf(NotificationChannels.hasNotificationPermission(context))
    }

    LaunchedEffect(Unit) {
        cacheSizeBytes = CatalogDiskCache.computeTotalCacheBytes(context)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            val name = (profileState as? UiState.Success)?.data?.displayName
                ?: currentUser?.displayName
                ?: "کاربر گلیور"
            onUpdateReminderSettings(name, true, localPrefs.reminderHour, localPrefs.reminderMinute)
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { null }
        ?: currentUser?.displayName?.ifBlank { null }
        ?: "کاربر مهمان"
    val email = profile?.email?.ifBlank { null } ?: currentUser?.email ?: ""
    val reminderEnabled = profile?.dailyReminderEnabled ?: localPrefs.dailyReminderEnabled
    val reminderHour = (profile?.reminderHour ?: localPrefs.reminderHour.toLong()).toInt()
    val reminderMinute = (profile?.reminderMinute ?: localPrefs.reminderMinute.toLong()).toInt()

    val presetTimes = remember { listOf(8 to 0, 9 to 0, 12 to 30, 20 to 0, 21 to 30) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. User Profile / Optional Sign-In Header Card
        item {
            GlassMysticalCard(
                borderColor = Gold.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(RoyalPurple.copy(alpha = 0.6f))
                                .border(1.5.dp, Gold, CircleShape),
                        ) {
                            if (isSignedIn) {
                                Text(
                                    text = displayName.firstOrNull()?.toString() ?: "گ",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldLight,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.PersonOutline,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isSignedIn) displayName else "استفاده بدون حساب (مهمان)",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = WhiteText,
                                )
                                if (isSignedIn) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.Outlined.Verified,
                                        contentDescription = "حساب تاییدشده گوگل",
                                        tint = Gold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            if (isSignedIn && email.isNotBlank()) {
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender,
                                )
                            }
                            Text(
                                text = if (isSignedIn) {
                                    "همگام‌سازی ابری فعال است"
                                } else {
                                    "تمام امکانات فال بدون ساخت حساب در دسترس است؛ تاریخچه روی این دستگاه ذخیره می‌شود."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSignedIn) SuccessEmerald else SoftPink,
                            )
                        }
                    }

                    if (!isSignedIn) {
                        GoogleSignInButton(
                            onAuthSuccess = {
                                onAuthFeedback("ورود با حساب گوگل با موفقیت انجام شد ✨")
                            },
                            onAuthError = { msg ->
                                onAuthFeedback(msg)
                            },
                        )
                    }
                }
            }
        }

        // 2. Daily Reminder & FCM Notifications Card
        item {
            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = Gold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "یادآور فال روزانه و پیام‌های FCM",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = WhiteText,
                                )
                                Text(
                                    text = if (reminderEnabled) {
                                        "زمان یادآور روزانه: ساعت ${formatPersianTime(reminderHour, reminderMinute)}"
                                    } else {
                                        "یادآور روزانه غیرفعال است"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender,
                                )
                            }
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { checked ->
                                if (checked && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateReminderSettings(displayName, checked, reminderHour, reminderMinute)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepPurple,
                                checkedTrackColor = Gold,
                            ),
                            modifier = Modifier.testTag("daily_reminder_switch"),
                        )
                    }

                    if (reminderEnabled) {
                        Text(
                            text = "ساعت ارسال یادآور:",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftPink,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(presetTimes) { (h, m) ->
                                val active = reminderHour == h && reminderMinute == m
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        onUpdateReminderSettings(displayName, true, h, m)
                                    },
                                    label = { Text(formatPersianTime(h, m)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Gold,
                                        selectedLabelColor = DeepPurple,
                                        containerColor = SurfaceCard,
                                        labelColor = MutedLavender,
                                    ),
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val card = FortuneDataset.dailyCardForDate(todayDateKey(), localPrefs.lastDailyCardId)
                                        NotificationChannels.showNotification(
                                            context = context,
                                            channelId = context.getString(R.string.notification_channel_daily_id),
                                            notificationId = 8081,
                                            title = "✨ پیام فال روزانه گلیور",
                                            body = "کارت امروز (${card.titleFa}): ${card.dailyAdviceFa}",
                                            targetTab = "daily",
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_notification_button"),
                            ) {
                                Text("تست اعلان فارسی", color = GoldLight)
                            }
                        }
                    }

                    Text(
                        text = if (localPrefs.fcmToken.isNotBlank()) {
                            "وضعیت FCM: عضویت کانال‌های فارسی فعال است"
                        } else {
                            "اعلان‌های زمان‌بندی‌شده محلی فعال‌اند؛ برای پوش‌نوتیفیکیشن از سرور، FCM را در کنسول فایربیس متصل کنید."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedLavender.copy(alpha = 0.8f),
                    )
                }
            }
        }

        // 3. Course Access & Store Orders Portals
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                GlassMysticalCard(
                    onClick = { onOpenWebPortal("https://geliyor.ir/my-account/", "پنل دوره‌های گلیور") },
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Icon(Icons.Outlined.School, contentDescription = null, tint = Gold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("دوره‌های من", style = MaterialTheme.typography.titleSmall, color = WhiteText)
                    }
                }
                GlassMysticalCard(
                    onClick = { onOpenWebPortal("https://marjancard.ir/my-account/", "سفارش‌های مرجان کارت") },
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = SoftPink)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("سفارش‌های من", style = MaterialTheme.typography.titleSmall, color = WhiteText)
                    }
                }
            }
        }

        // 4. Saved Fortunes Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "تاریخچه فال‌های ذخیره‌شده",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    label = { Text("علاقه‌مندی‌ها") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = DeepPurple,
                        containerColor = SurfaceCard,
                        labelColor = MutedLavender,
                    ),
                )
            }
        }

        when (fortunesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                    ) {
                        CircularProgressIndicator(color = Gold)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = fortunesState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ErrorRose,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
            is UiState.Success -> {
                val records = if (favoritesOnly) {
                    fortunesState.data.filter { it.favorite }
                } else {
                    fortunesState.data
                }
                if (records.isEmpty()) {
                    item {
                        GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                            ) {
                                Icon(Icons.Outlined.Bookmark, contentDescription = null, tint = Gold, modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "هنوز فالی ذخیره نکرده‌اید. پس از گرفتن فال، دکمه ذخیره را لمس کنید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender,
                                )
                            }
                        }
                    }
                } else {
                    items(records, key = { it.id }) { record ->
                        FortuneHistoryCard(
                            record = record,
                            onClick = { selectedFortune = record },
                            onToggleFavorite = { onToggleFavorite(record.id, record.favorite) },
                            onDelete = { onDeleteFortune(record.id) },
                        )
                    }
                }
            }
        }

        // 5. Settings & About & Optional Sign Out
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassMysticalCard(
                    onClick = onReplayOnboarding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("replay_onboarding_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(Icons.Outlined.Replay, contentDescription = null, tint = Gold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("مشاهده مجدد معرفی اپلیکیشن", color = WhiteText)
                    }
                }

                GlassMysticalCard(
                    onClick = {
                        onClearAppCache()
                        cacheSizeBytes = 0L
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_cache_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Cached, contentDescription = null, tint = GoldLight)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("حافظه کش صفحات و تصاویر", color = WhiteText)
                                val sizeText = when {
                                    cacheSizeBytes < 1024L -> "کش سریع فعال است"
                                    cacheSizeBytes < 1024L * 1024L ->
                                        "حجم ذخیره‌شده: ${(cacheSizeBytes / 1024L).toInt().toPersianDigits()} کیلوبایت"
                                    else -> {
                                        val mb = String.format(java.util.Locale.US, "%.1f", cacheSizeBytes / (1024f * 1024f))
                                        "حجم ذخیره‌شده: ${mb.toPersianDigits()} مگابایت"
                                    }
                                }
                                Text(sizeText, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            }
                        }
                        Text(
                            text = "پاکسازی",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SoftPink,
                        )
                    }
                }

                GlassMysticalCard(
                    onClick = onOpenContact,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_contact_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(Icons.Outlined.SupportAgent, contentDescription = null, tint = GoldLight)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("تماس با ما و پشتیبانی گلیور", color = WhiteText)
                    }
                }

                GlassMysticalCard(
                    onClick = { showAboutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_geliyor_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = SoftPink)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("درباره گلیور و مرجان کارت", color = WhiteText)
                    }
                }

                if (isSignedIn) {
                    OutlinedButton(
                        onClick = {
                            signOut(credentialManager = credentialManager, scope = scope)
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRose.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sign_out_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ErrorRose)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("خروج از حساب کاربری", color = ErrorRose)
                    }
                }
            }
        }
    }

    selectedFortune?.let { rec ->
        AlertDialog(
            onDismissRequest = { selectedFortune = null },
            containerColor = DeepPurple,
            titleContentColor = GoldLight,
            textContentColor = WhiteText,
            title = { Text("${rec.categoryTitle} • ${formatFortuneTimestamp(rec.createdAt)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (rec.question.isNotBlank()) {
                        Text("نیت: ${rec.question}", color = SoftPink, style = MaterialTheme.typography.labelLarge)
                    }
                    Text(
                        text = rec.selectedCards.joinToString(" ، "),
                        color = GoldLight,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = rec.summary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedFortune = null }) {
                    Text("بستن", color = Gold)
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = DeepPurple,
            titleContentColor = GoldLight,
            textContentColor = WhiteText,
            icon = { GeliYorLogo(size = 64.dp) },
            title = { Text("گلیور | دنیای فال و آگاهی") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اپلیکیشن گلیور تجربه‌ای مدرن، لوکس و فارسی برای فال تاروت، فال حافظ، فال قهوه، آموزش‌های تخصصی و خرید محصولات مرجان کارت است.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "وب‌سایت رسمی: geliyor.ir\nفروشگاه مرجان کارت: marjancard.ir",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPink,
                    )
                    Text(
                        text = stringResource(R.string.disclaimer_entertainment),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "مشاهده سایت گلیور",
                    onClick = {
                        showAboutDialog = false
                        onOpenWebPortal("https://geliyor.ir/", "وب‌سایت رسمی گلیور")
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("بستن", color = MutedLavender)
                }
            },
        )
    }
}

@Composable
private fun FortuneHistoryCard(
    record: FortuneRecord,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
) {
    GlassMysticalCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.categoryTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = formatFortuneTimestamp(record.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedLavender,
                    )
                }
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (record.favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "علاقه‌مندی",
                            tint = if (record.favorite) SoftPink else MutedLavender,
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف فال",
                            tint = ErrorRose,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = record.selectedCards.joinToString(" • "),
                style = MaterialTheme.typography.labelMedium,
                color = SoftPink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = record.summary,
                style = MaterialTheme.typography.bodySmall,
                color = WhiteText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
