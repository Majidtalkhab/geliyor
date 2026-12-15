package com.example.features.fortunes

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.data.local.FortuneDataset
import com.example.data.model.FortuneMode
import com.example.features.home.categoryIcon
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WhiteText

@Composable
fun FortunesHubScreen(
    onLaunchReading: (categoryId: String, mode: FortuneMode) -> Unit,
    onOpenGallery: (deckCategory: String) -> Unit = {},
    onOpenFlashcards: () -> Unit,
    onOpenAbjadTool: () -> Unit,
    onOpenSaadNahsTool: () -> Unit,
) {
    val categories = remember { FortuneDataset.categories }
    val modes = remember { FortuneMode.entries }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text(
                    text = "دنیای فال‌های گلیور",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "روش یا نیت مورد نظرت را انتخاب کن و بین تجربه تعاملی یا خودکار برگزین.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                )
            }
        }

        item {
            GlassMysticalCard(
                borderColor = Gold.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "شروع سریع تاروت سه‌کارتی",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "گذشته، حال و چشم‌انداز آینده را با انتخاب سه کارت تاروت بررسی کن.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldGradientButton(
                            text = "انتخاب تعاملی",
                            leadingIcon = Icons.Outlined.AutoAwesome,
                            onClick = { onLaunchReading("tarot", FortuneMode.THREE_CARD) },
                            modifier = Modifier.weight(1f),
                        )
                        GlassMysticalCard(
                            onClick = { onLaunchReading("tarot", FortuneMode.AUTOMATIC) },
                            cornerRadius = 16.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Text(
                                    text = "فال خودکار",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SoftPink,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "حالت‌های مختلف فال",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )
        }

        items(modes.chunked(2)) { pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                pair.forEach { mode ->
                    GlassMysticalCard(
                        onClick = {
                            val defaultCat = when (mode) {
                                FortuneMode.LOVE -> "love"
                                FortuneMode.DAILY -> "daily"
                                FortuneMode.YES_NO -> "other"
                                else -> "tarot"
                            }
                            onLaunchReading(defaultCat, mode)
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = mode.titleFa,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = WhiteText,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mode.subtitleFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "ابزارهای نجومی و یادگیری",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                GlassMysticalCard(
                    onClick = onOpenAbjadTool,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Outlined.Calculate, contentDescription = "محاسبه عدد ابجد", tint = Gold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "محاسبه ابجد",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                        )
                        Text(
                            text = "کبیر، صغیر و عنصر نام",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }
                }
                GlassMysticalCard(
                    onClick = onOpenSaadNahsTool,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = "روزهای سعد و نحس", tint = SoftPink)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "سعد و نحس روزها",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                        )
                        Text(
                            text = "تقویم شمسی و قمری",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                GlassMysticalCard(
                    onClick = { onOpenGallery("tarot") },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("گالری تاروت", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                        Text("۷۸ کارت کامل", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                    }
                }
                GlassMysticalCard(
                    onClick = { onOpenGallery("lenormand") },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("لنورماند", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                        Text("۴۴ کارت گیلد", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                    }
                }
                GlassMysticalCard(
                    onClick = { onOpenGallery("oracle") },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("اوراکل", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                        Text("۴۴ کارت نوری", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                    }
                }
            }
        }

        item {
            GlassMysticalCard(
                onClick = onOpenFlashcards,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                ) {
                    Icon(Icons.Outlined.Quiz, contentDescription = "آکادمی یادگیری تعاملی", tint = GoldLight)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "آکادمی تعاملی تاروت، لنورماند و اوراکل",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                        )
                        Text(
                            text = "درس‌های مرحله‌ای، تمرین مستقیم/معکوس، آزمون و فلش‌کارت ۶تایی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Gold)
                }
            }
        }

        item {
            Text(
                text = "تمام شاخه‌های فال",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )
        }

        items(categories, key = { it.id }) { cat ->
            GlassMysticalCard(
                onClick = { onLaunchReading(cat.id, cat.defaultMode) },
                modifier = Modifier.fillMaxWidth(),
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
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalPurple.copy(alpha = 0.55f))
                            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp)),
                    ) {
                        Icon(
                            imageVector = categoryIcon(cat.id),
                            contentDescription = cat.titleFa,
                            tint = GoldLight,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = cat.titleFa,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WhiteText,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = cat.accentTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftPink,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoyalPurple.copy(alpha = 0.45f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = cat.shortDescFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Gold,
                    )
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.disclaimer_entertainment),
                style = MaterialTheme.typography.bodySmall,
                color = MutedLavender.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
    }
}
