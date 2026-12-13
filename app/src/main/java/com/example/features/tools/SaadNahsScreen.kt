package com.example.features.tools

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.ui.GlassMysticalCard
import com.example.core.util.DayAuspiciousStatus
import com.example.core.util.PersianCalendarUtils
import com.example.core.util.toPersianDigits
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SaadNahsScreen(
    onBack: () -> Unit,
) {
    var selectedOffset by remember { mutableIntStateOf(0) }
    val guidance = remember(selectedOffset) { PersianCalendarUtils.guidanceForOffset(selectedOffset) }
    val upcomingDays = remember {
        (-1..13).map { PersianCalendarUtils.guidanceForOffset(it) }
    }

    val statusColor = when (guidance.status) {
        DayAuspiciousStatus.SAAD_AKBAR -> SuccessEmerald
        DayAuspiciousStatus.SAAD -> Gold
        DayAuspiciousStatus.MOMTAZEJ -> SoftPink
        DayAuspiciousStatus.NAHS_CAUTION -> ErrorRose
    }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("saad_nahs_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تقویم روزهای سعد و نحس",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "تحلیل روزهای هفته، کوکب حاکم و ایام قمری",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                )
            }
            if (selectedOffset != 0) {
                TextButton(onClick = { selectedOffset = 0 }) {
                    Text("امروز", color = Gold)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 14-day quick selector strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(upcomingDays, key = { it.offsetFromToday }) { dayItem ->
                    val active = dayItem.offsetFromToday == selectedOffset
                    val badgeColor = when (dayItem.status) {
                        DayAuspiciousStatus.SAAD_AKBAR -> SuccessEmerald
                        DayAuspiciousStatus.SAAD -> Gold
                        DayAuspiciousStatus.MOMTAZEJ -> SoftPink
                        DayAuspiciousStatus.NAHS_CAUTION -> ErrorRose
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) RoyalPurple.copy(alpha = 0.6f) else SurfaceCard)
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) Gold else GoldBorderSubtle,
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable { selectedOffset = dayItem.offsetFromToday }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = if (dayItem.offsetFromToday == 0) "امروز" else dayItem.shamsi.dayOfWeekFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) GoldLight else MutedLavender,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${dayItem.shamsi.day.toPersianDigits()} ${dayItem.shamsi.monthNameFa}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dayItem.status.shortBadgeFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                        )
                    }
                }
            }

            // Main Day Guidance Card
            GlassMysticalCard(
                borderColor = statusColor.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = GoldLight)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = guidance.shamsi.formattedFa(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WhiteText,
                            )
                        }
                        Text(
                            text = guidance.status.shortBadgeFa,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DeepPurple,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(statusColor)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Text(
                        text = "تاریخ قمری تقریبی: ${guidance.hijri.formattedFa()} • کوکب حاکم: ${guidance.planetFa}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftPink,
                    )

                    Text(
                        text = guidance.status.labelFa,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                    )

                    Text(
                        text = guidance.lunarNoteFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhiteText,
                    )
                }
            }

            // Recommended & Caution Sections
            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CheckCircleOutline, contentDescription = null, tint = SuccessEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "امور مناسب این روز",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                        )
                    }
                    guidance.recommendedFa.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhiteText,
                        )
                    }
                }
            }

            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = ErrorRose)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نکات احتیاطی و پرهیزها",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftPink,
                        )
                    }
                    guidance.cautionFa.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                        )
                    }
                }
            }

            // Best Hours & Daily Zekr
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                GlassMysticalCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
                        Text(
                            text = "ساعات سعد پیشنهادی",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                        )
                        Text(
                            text = guidance.bestHoursFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = WhiteText,
                        )
                    }
                }
                GlassMysticalCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = SoftPink, modifier = Modifier.size(20.dp))
                        Text(
                            text = "ذکر و نیت روز",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SoftPink,
                        )
                        Text(
                            text = guidance.zekrFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = WhiteText,
                        )
                    }
                }
            }

            // Monthly Qamari Reference (1..30)
            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "جدول سریع روزهای سعد و نحس ماه قمری (${guidance.hijri.monthNameFa})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = "سبز: ایام سعد • قرمز: ایام نیازمند احتیاط و صدقه • خنثی: متعادل",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedLavender,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (qDay in 1..30) {
                            val isCurrent = qDay == guidance.hijri.day
                            val isNahs = PersianCalendarUtils.isQamariDayNahs(qDay)
                            val isSaad = PersianCalendarUtils.isQamariDaySaad(qDay)
                            val cellBg = when {
                                isCurrent -> Gold
                                isNahs -> ErrorRose.copy(alpha = 0.20f)
                                isSaad -> SuccessEmerald.copy(alpha = 0.20f)
                                else -> SurfaceCard
                            }
                            val textColor = when {
                                isCurrent -> DeepPurple
                                isNahs -> ErrorRose
                                isSaad -> SuccessEmerald
                                else -> MutedLavender
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellBg)
                                    .border(
                                        width = if (isCurrent) 1.5.dp else 0.8.dp,
                                        color = if (isCurrent) Color.White else GoldBorderSubtle.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(8.dp),
                                    ),
                            ) {
                                Text(
                                    text = qDay.toPersianDigits(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = textColor,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
