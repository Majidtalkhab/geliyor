package com.example.features.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ui.FlippableTarotCard
import com.example.core.ui.GeliYorLogo
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.ui.MysticalBackground
import com.example.core.util.toPersianDigits
import com.example.data.local.FortuneDataset
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WhiteText
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { 5 })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage

    MysticalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with Persian page indicator & Skip on screens 1..4
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${(currentPage + 1).toPersianDigits()} از ${5.toPersianDigits()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoyalPurple.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )

                AnimatedVisibility(visible = currentPage < 4) {
                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier.testTag("onboarding_skip_button"),
                    ) {
                        Text(
                            text = "رد کردن معرفی",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedLavender,
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
            ) { page ->
                when (page) {
                    0 -> OnboardingPageWelcome()
                    1 -> OnboardingPageCategories()
                    2 -> OnboardingPageInteractiveTarot()
                    3 -> OnboardingPageLearning()
                    else -> OnboardingPageMarjanCard()
                }
            }

            // Progress dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp),
            ) {
                repeat(5) { index ->
                    val width by animateDpAsState(
                        targetValue = if (index == currentPage) 26.dp else 8.dp,
                        label = "dot_width",
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(if (index == currentPage) Gold else MutedLavender.copy(alpha = 0.35f))
                    )
                }
            }

            // Navigation controls
            if (currentPage < 4) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(currentPage - 1) }
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorderSubtle),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("onboarding_prev_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "قبلی",
                                tint = GoldLight,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "قبلی", color = GoldLight)
                        }
                    }

                    GoldGradientButton(
                        text = "مرحله بعد",
                        leadingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_next_button"),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GoldGradientButton(
                        text = "ورود به دنیای گلیور",
                        leadingIcon = Icons.Outlined.AutoAwesome,
                        onClick = onComplete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_start_button"),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(currentPage - 1) }
                            },
                        ) {
                            Text("قبلی", color = MutedLavender)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        TextButton(
                            onClick = onComplete,
                            modifier = Modifier.testTag("onboarding_final_skip_button"),
                        ) {
                            Text("رد کردن معرفی", color = SoftPink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageFrame(
    title: String,
    description: String,
    visual: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            visual()
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = GoldLight,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MutedLavender,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun OnboardingPageWelcome() {
    val floatTransition = rememberInfiniteTransition(label = "welcome_float")
    val floatOffset by floatTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_y",
    )

    OnboardingPageFrame(
        title = "به دنیای اسرارآمیز گلیور خوش آمدید",
        description = "اینجا دنیایی از فال‌های متنوع، تجربه‌های جذاب و آموزش‌های تخصصی در انتظار شماست.",
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            // Subtle floating decorative tarot card backs behind logo
            Image(
                painter = painterResource(id = R.drawable.img_tarot_card_back_1797145381470),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(98.dp, 136.dp)
                    .offset(x = (-82).dp, y = (floatOffset * 1.2f).dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp)),
            )
            Image(
                painter = painterResource(id = R.drawable.img_tarot_card_back_1797145381470),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(98.dp, 136.dp)
                    .offset(x = 82.dp, y = (-floatOffset * 1.2f).dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp)),
            )
            GeliYorLogo(
                size = 132.dp,
                modifier = Modifier.offset(y = (-floatOffset * 0.5f).dp),
            )
        }
    }
}

@Composable
private fun OnboardingPageCategories() {
    OnboardingPageFrame(
        title = "فال مورد علاقه‌ات را انتخاب کن",
        description = "از فال تاروت و قهوه تا حافظ، لنورماند و دیگر روش‌های فال‌گیری را تجربه کن.",
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.height(155.dp).fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_coffee_cup_1797145381914),
                        contentDescription = "نماد فال قهوه گلیور",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DeepPurple.copy(alpha = 0.78f))
                                )
                            )
                    )
                    Text(
                        text = "فال قهوه • تاروت • حافظ • لنورماند",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldLight,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp),
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OnboardingSymbolChip(Icons.Outlined.Style, "تاروت", Modifier.weight(1f))
                OnboardingSymbolChip(Icons.Outlined.Coffee, "قهوه", Modifier.weight(1f))
                OnboardingSymbolChip(Icons.Outlined.MenuBook, "حافظ", Modifier.weight(1f))
                OnboardingSymbolChip(Icons.Outlined.Favorite, "عشق", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun OnboardingSymbolChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    GlassMysticalCard(modifier = modifier, cornerRadius = 14.dp) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = WhiteText)
        }
    }
}

@Composable
private fun OnboardingPageInteractiveTarot() {
    val sampleCards = remember { FortuneDataset.tarotCards.take(3) }
    val revealed = remember { mutableStateListOf(false, true, false) }

    OnboardingPageFrame(
        title = "کارت‌ها را خودت انتخاب کن",
        description = "با انتخاب کارت‌های مورد علاقه‌ات، تجربه‌ای تعاملی و جذاب از فال تاروت داشته باش.",
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                sampleCards.forEachIndexed { idx, card ->
                    FlippableTarotCard(
                        item = card,
                        isRevealed = revealed[idx],
                        onClick = { revealed[idx] = !revealed[idx] },
                        isHighlighted = revealed[idx],
                        modifier = Modifier
                            .weight(1f)
                            .height(176.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "روی هر کارت ضربه بزن تا رو شود",
                style = MaterialTheme.typography.labelMedium,
                color = SoftPink,
            )
        }
    }
}

@Composable
private fun OnboardingPageLearning() {
    OnboardingPageFrame(
        title = "مهارت فال‌گیری را یاد بگیر",
        description = "با دوره‌های آموزشی تخصصی گلیور، از مقدماتی تا پیشرفته دانش خود را توسعه بده.",
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            FortuneDataset.categories.take(3).forEachIndexed { index, cat ->
                GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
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
                                .background(RoyalPurple.copy(alpha = 0.55f)),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                tint = Gold,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "دوره تخصصی ${cat.titleFa}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = WhiteText,
                            )
                            Text(
                                text = cat.shortDescFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                            )
                        }
                        Text(
                            text = if (index == 0) "مقدماتی" else "پیشرفته",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageMarjanCard() {
    OnboardingPageFrame(
        title = "ابزار حرفه‌ای فال‌گیری را تهیه کن",
        description = "مجموعه‌ای از کارت‌های فال و تاروت مرجان کارت را مشاهده و سفارش بده.",
    ) {
        GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Image(
                    painter = painterResource(id = R.drawable.img_marjan_deck_1797145382279),
                    contentDescription = "کلکسیون کارت‌های مرجان کارت",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                )
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "فروشگاه تخصصی مرجان کارت",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "کلکسیون کارت‌های تاروت طلاکوب، لنورماند، اوراکل فارسی و رومیزی‌های مخمل دست‌دوز",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                }
            }
        }
    }
}
