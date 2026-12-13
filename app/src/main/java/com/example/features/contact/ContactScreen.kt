package com.example.features.contact

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ui.GeliYorLogo
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.openExternalUrl
import com.example.core.util.toPersianDigits
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WhiteText

private const val SUPPORT_PHONE = "09909024696"
private const val WHATSAPP_CHAT_URL =
    "https://api.whatsapp.com/send?phone=989909024696&text=%D8%B3%D9%84%D8%A7%D9%85%20%DA%A9%D8%A7%D8%B1%D8%A8%D8%B1%20%D8%B3%D8%A7%DB%8C%D8%AA%20%DA%AF%D9%84%DB%8C%D9%88%D8%B1%20%D9%87%D8%B3%D8%AA%D9%85%20%D9%88%20%D8%B3%D9%88%D8%A7%D9%84%DB%8C%20%D8%AF%D8%A7%D8%B4%D8%AA%D9%85%20....."
private const val TELEGRAM_SUPPORT_URL = "https://t.me/+989909024696"
private const val TELEGRAM_CHANNEL_URL = "https://t.me/falbegir_com"
private const val YOUTUBE_CHANNEL_URL = "https://www.youtube.com/results?search_query=geliyor"
private const val COURSES_IMPORTANT_URL = "https://geliyor.ir/product-category/course-divination/"
private const val SITE_GUIDE_URL = "https://geliyor.ir/site-training/"

@Composable
fun ContactScreen(
    onOpenWebPage: (url: String, title: String) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    fun copySupportPhone(message: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("GeliYor Support Phone", SUPPORT_PHONE))
        onFeedbackMessage(message)
    }

    fun launchMessengerOrWeb(packages: List<String>, fallbackWebUrl: String, messengerName: String) {
        copySupportPhone("شماره ${SUPPORT_PHONE.toPersianDigits()} کپی شد — در $messengerName جستجو کنید")
        val pm = context.packageManager
        val launchIntent = packages.firstNotNullOfOrNull { pkg -> pm.getLaunchIntentForPackage(pkg) }
        if (launchIntent != null) {
            runCatching { context.startActivity(launchIntent) }
        } else {
            openExternalUrl(context, fallbackWebUrl)
        }
    }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("contact_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تماس با ما و پشتیبانی",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "ارتباط مستقیم با تیم گلیور و کانال‌های رسمی",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Direct Phone Support Card
            GlassMysticalCard(
                borderColor = Gold.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            GeliYorLogo(size = 54.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "شماره تماس پشتیبانی گلیور",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldLight,
                                )
                                Text(
                                    text = "${SUPPORT_PHONE.toPersianDigits()} ($SUPPORT_PHONE)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = WhiteText,
                                )
                            }
                        }

                        IconButton(
                            onClick = { copySupportPhone("شماره ${SUPPORT_PHONE.toPersianDigits()} کپی شد ✨") },
                            modifier = Modifier.testTag("contact_copy_phone_button"),
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "کپی شماره", tint = GoldLight)
                        }
                    }

                    Text(
                        text = "این شماره در پیام‌رسان‌های ایتا، بله، واتساپ و تلگرام فعال است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftPink,
                    )

                    GoldGradientButton(
                        text = "تماس تلفنی (${SUPPORT_PHONE.toPersianDigits()})",
                        leadingIcon = Icons.Outlined.Call,
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$SUPPORT_PHONE")))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_dial_button"),
                    )
                }
            }

            // 2. Messengers (WhatsApp, Telegram, Eitaa, Bale)
            Text(
                text = "پیام‌رسان‌های ارتباطی (${SUPPORT_PHONE.toPersianDigits()})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MessengerTileCard(
                    title = "چت واتساپ",
                    subtitle = "ارسال پیام مستقیم",
                    iconRes = R.drawable.ic_whatsapp,
                    accentColor = Color(0xFF25D366),
                    onClick = { openExternalUrl(context, WHATSAPP_CHAT_URL) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_whatsapp_button"),
                )
                MessengerTileCard(
                    title = "تلگرام",
                    subtitle = "پشتیبانی شماره",
                    iconRes = R.drawable.ic_telegram,
                    accentColor = Color(0xFF2AABEE),
                    onClick = {
                        copySupportPhone("شماره ${SUPPORT_PHONE.toPersianDigits()} کپی شد")
                        openExternalUrl(context, TELEGRAM_SUPPORT_URL)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_telegram_dm_button"),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MessengerTileCard(
                    title = "ایتا",
                    subtitle = SUPPORT_PHONE.toPersianDigits(),
                    iconRes = R.drawable.ic_eitaa,
                    accentColor = Color(0xFFF57C00),
                    onClick = {
                        launchMessengerOrWeb(
                            packages = listOf("ir.eitaa.messenger"),
                            fallbackWebUrl = "https://web.eitaa.com/",
                            messengerName = "ایتا",
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_eitaa_button"),
                )
                MessengerTileCard(
                    title = "بله",
                    subtitle = SUPPORT_PHONE.toPersianDigits(),
                    iconRes = R.drawable.ic_bale,
                    accentColor = Color(0xFF00BFA5),
                    onClick = {
                        launchMessengerOrWeb(
                            packages = listOf("ir.nasim.bale", "ir.bale.messenger"),
                            fallbackWebUrl = "https://web.bale.ai/",
                            messengerName = "بله",
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_bale_button"),
                )
            }

            // 3. Official Channels (Telegram & YouTube)
            Text(
                text = "کانال‌های رسمی گلیور",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )

            ChannelRowCard(
                title = "کانال تلگرام گلیور",
                subtitle = "@falbegir_com • آموزش‌ها، نکات روزانه و اطلاعیه‌ها",
                iconRes = R.drawable.ic_telegram,
                accentColor = Color(0xFF2AABEE),
                onClick = { openExternalUrl(context, TELEGRAM_CHANNEL_URL) },
                modifier = Modifier.testTag("contact_telegram_channel_button"),
            )

            ChannelRowCard(
                title = "کانال یوتیوب گلیور",
                subtitle = "ویدیوهای آموزش تاروت، قهوه و تفسیر کارت‌ها",
                iconRes = R.drawable.ic_youtube,
                accentColor = Color(0xFFFF1744),
                onClick = { openExternalUrl(context, YOUTUBE_CHANNEL_URL) },
                modifier = Modifier.testTag("contact_youtube_channel_button"),
            )

            // 4. Important Links
            Text(
                text = "لینک‌های مهم",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )

            ImportantLinkCard(
                title = "دوره‌های آموزشی گلیور",
                subtitle = "https://geliyor.ir/product-category/course-divination/",
                icon = Icons.Outlined.School,
                onClick = { onOpenWebPage(COURSES_IMPORTANT_URL, "دوره‌های آموزشی گلیور") },
                modifier = Modifier.testTag("contact_courses_link_button"),
            )

            ImportantLinkCard(
                title = "راهنمای سایت گلیور",
                subtitle = "https://geliyor.ir/site-training/",
                icon = Icons.Outlined.MenuBook,
                onClick = { onOpenWebPage(SITE_GUIDE_URL, "راهنمای سایت گلیور") },
                modifier = Modifier.testTag("contact_guide_link_button"),
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MessengerTileCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassMysticalCard(
        onClick = onClick,
        borderColor = accentColor.copy(alpha = 0.45f),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.22f))
                    .border(1.2.dp, accentColor.copy(alpha = 0.7f), CircleShape),
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WhiteText,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedLavender,
                )
            }
        }
    }
}

@Composable
private fun ChannelRowCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassMysticalCard(
        onClick = onClick,
        borderColor = accentColor.copy(alpha = 0.45f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.2f))
                    .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WhiteText,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = GoldLight)
        }
    }
}

@Composable
private fun ImportantLinkCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassMysticalCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalPurple.copy(alpha = 0.55f))
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp)),
            ) {
                Icon(icon, contentDescription = title, tint = GoldLight)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WhiteText,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Gold)
        }
    }
}
