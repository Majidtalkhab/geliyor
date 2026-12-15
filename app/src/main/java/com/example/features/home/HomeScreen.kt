package com.example.features.home

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.CatalogUiState
import com.example.R
import com.example.core.ui.FlippableTarotCard
import com.example.core.ui.GeliYorLogo
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.formatPersianPrice
import com.example.data.local.FortuneDataset
import com.example.data.model.CourseItem
import com.example.data.model.DivinationItem
import com.example.data.model.FortuneCategory
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import com.example.data.model.StoreProduct
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WhiteText

@Composable
fun HomeScreen(
    dailyCard: DivinationItem,
    isDailyRevealed: Boolean,
    coursesState: CatalogUiState<CourseItem>,
    productsState: CatalogUiState<StoreProduct>,
    onRevealDailyCard: () -> Unit,
    onSaveDailyReading: (GeneratedReading) -> Unit,
    onOpenFortuneFlow: (categoryId: String, mode: FortuneMode) -> Unit,
    onOpenGallery: (deckCategory: String) -> Unit = {},
    onOpenAllCourses: () -> Unit,
    onOpenCourseWeb: (CourseItem) -> Unit,
    onOpenAllStore: () -> Unit,
    onOpenProductWeb: (StoreProduct) -> Unit,
    onOpenFlashcards: (deckId: String?) -> Unit,
    onOpenAbjadTool: () -> Unit,
    onOpenSaadNahsTool: () -> Unit,
    onOpenContact: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    val heroPagerState = rememberPagerState(pageCount = { 3 })
    val categories = remember { FortuneDataset.categories }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(DeepPurple.copy(alpha = 0.96f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GeliYorLogo(size = 44.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "گلیور | GeliYor",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                        )
                        Text(
                            text = stringResource(R.string.brand_slogan),
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftPink,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenContact,
                        modifier = Modifier.testTag("home_contact_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SupportAgent,
                            contentDescription = "تماس با ما",
                            tint = SoftPink,
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "تنظیمات اعلان‌ها",
                            tint = GoldLight,
                        )
                    }
                    IconButton(
                        onClick = onOpenAccount,
                        modifier = Modifier.testTag("home_profile_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountCircle,
                            contentDescription = "حساب کاربری",
                            tint = WhiteText,
                        )
                    }
                }
            }
        }

        // 2. Hero Banner Carousel
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                HorizontalPager(
                    state = heroPagerState,
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                ) { page ->
                    when (page) {
                        0 -> HeroSlideCard(
                            drawableRes = R.drawable.img_hero_cosmos_1797145382395,
                            title = "راز آینده‌ات را کشف کن",
                            subtitle = "دنیایی از فال و تجربه‌های متفاوت",
                            ctaText = "شروع فال",
                            onCtaClick = { onOpenFortuneFlow("tarot", FortuneMode.INTERACTIVE) },
                        )
                        1 -> HeroSlideCard(
                            drawableRes = R.drawable.img_coffee_cup_1797145381914,
                            title = "آموزش‌های تخصصی گلیور",
                            subtitle = "مهارت تاروت، قهوه و لنورماند را حرفه‌ای بیاموز",
                            ctaText = "مشاهده دوره‌ها",
                            onCtaClick = onOpenAllCourses,
                        )
                        else -> HeroSlideCard(
                            drawableRes = R.drawable.img_marjan_deck_1797145382279,
                            title = "کلکسیون مرجان کارت",
                            subtitle = "کارت‌های تاروت طلاکوب و لوازم حرفه‌ای فال",
                            ctaText = "ورود به فروشگاه",
                            onCtaClick = onOpenAllStore,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { idx ->
                        val active = heroPagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) Gold else MutedLavender.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        }

        // 3. Quick Fortune Categories (8 categories in 2 rows of 4 or 4 rows of 2)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                SectionHeader(
                    title = "دسته‌بندی فال‌ها",
                    actionText = "همه فال‌ها",
                    onActionClick = { onOpenFortuneFlow("tarot", FortuneMode.INTERACTIVE) },
                )
                Spacer(modifier = Modifier.height(10.dp))
                categories.chunked(2).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                    ) {
                        rowItems.forEach { category ->
                            CategoryTile(
                                category = category,
                                icon = categoryIcon(category.id),
                                onClick = {
                                    onOpenFortuneFlow(category.id, category.defaultMode)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // 4. Daily Fortune Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                SectionHeader(
                    title = "فال روزانه شما",
                    actionText = if (isDailyRevealed) "ذخیره در تاریخچه" else null,
                    onActionClick = {
                        if (isDailyRevealed) {
                            val reading = FortuneDataset.buildReading(
                                category = FortuneDataset.getCategory("daily"),
                                mode = FortuneMode.DAILY,
                                question = "فال روزانه",
                                selectedItems = listOf(dailyCard),
                            )
                            onSaveDailyReading(reading)
                        }
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlassMysticalCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = Gold.copy(alpha = 0.5f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FlippableTarotCard(
                            item = dailyCard,
                            isRevealed = isDailyRevealed,
                            isHighlighted = true,
                            onClick = onRevealDailyCard,
                            modifier = Modifier
                                .width(114.dp)
                                .height(164.dp)
                                .testTag("daily_fortune_card"),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (!isDailyRevealed) {
                                Text(
                                    text = "پیام امروز در انتظار توست",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldLight,
                                )
                                Text(
                                    text = "چند لحظه آرام نفس بکش، نیت کن و کارت روزانه خودت را برگردان.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender,
                                )
                                GoldGradientButton(
                                    text = "انتخاب کارت",
                                    onClick = onRevealDailyCard,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("daily_fortune_reveal_button"),
                                )
                            } else {
                                Text(
                                    text = "${dailyCard.symbolEmoji} ${dailyCard.titleFa}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldLight,
                                )
                                Text(
                                    text = dailyCard.dailyAdviceFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WhiteText,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    dailyCard.keywordsFa.take(2).forEach { kw ->
                                        Text(
                                            text = kw,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftPink,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(RoyalPurple.copy(alpha = 0.45f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        val reading = FortuneDataset.buildReading(
                                            category = FortuneDataset.getCategory("daily"),
                                            mode = FortuneMode.DAILY,
                                            question = "فال روزانه",
                                            selectedItems = listOf(dailyCard),
                                        )
                                        onSaveDailyReading(reading)
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                ) {
                                    Icon(
                                        Icons.Outlined.BookmarkAdd,
                                        contentDescription = null,
                                        tint = Gold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ذخیره این پیام", color = Gold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Interactive vs Automatic Mode Quick Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassMysticalCard(
                    onClick = { onOpenFortuneFlow("tarot", FortuneMode.INTERACTIVE) },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Outlined.Style, contentDescription = null, tint = Gold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "فال تعاملی",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                        )
                        Text(
                            text = "انتخاب دستی کارت با چرخش سه‌بعدی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }
                }
                GlassMysticalCard(
                    onClick = { onOpenFortuneFlow("tarot", FortuneMode.AUTOMATIC) },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = SoftPink)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "فال خودکار",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                        )
                        Text(
                            text = "چیدمان سریع با یک لمس",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }
                }
            }
        }

        // 5.2 Card Galleries Strip (78 Tarot, 44 Lenormand, 44 Oracle)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassMysticalCard(
                    onClick = { onOpenGallery("tarot") },
                    cornerRadius = 14.dp,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                    ) {
                        Text("گالری تاروت", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                        Text("۷۸ کارت کامل", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                    }
                }
                GlassMysticalCard(
                    onClick = { onOpenGallery("lenormand") },
                    cornerRadius = 14.dp,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                    ) {
                        Text("لنورماند", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                        Text("۴۴ کارت گیلد", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                    }
                }
                GlassMysticalCard(
                    onClick = { onOpenGallery("oracle") },
                    cornerRadius = 14.dp,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                    ) {
                        Text("اوراکل الهام", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                        Text("۴۴ کارت نوری", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                    }
                }
            }
        }

        // 5.5 Interactive Learning Academy & Abjad & Saad/Nahs Tools
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionHeader(
                    title = "آکادمی تعاملی و ابزارهای ابجد",
                    actionText = "ورود به آکادمی",
                    onActionClick = { onOpenFlashcards(null) },
                )

                GlassMysticalCard(
                    onClick = { onOpenFlashcards("tarot") },
                    borderColor = Gold.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_flashcards_card"),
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
                                .background(RoyalPurple.copy(alpha = 0.55f))
                                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp)),
                        ) {
                            Icon(Icons.Outlined.Quiz, contentDescription = "آکادمی یادگیری تعاملی", tint = GoldLight)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "یادگیری تعاملی تاروت، لنورماند و اوراکل",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            Text(
                                text = "درس‌های مرحله‌ای، تمرین مستقیم/معکوس، آزمون و داشبورد پیشرفت",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    GlassMysticalCard(
                        onClick = onOpenAbjadTool,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_abjad_card"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Outlined.Calculate, contentDescription = "محاسبه عدد ابجد", tint = Gold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "محاسبه عدد ابجد",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = WhiteText,
                            )
                            Text(
                                text = "ابجد کبیر، صغیر و تطبیق نام",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                            )
                        }
                    }

                    GlassMysticalCard(
                        onClick = onOpenSaadNahsTool,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_saad_nahs_card"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = "تقویم سعد و نحس", tint = SoftPink)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "روزهای سعد و نحس",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = WhiteText,
                            )
                            Text(
                                text = "کوکب روز و ایام قمری",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                            )
                        }
                    }
                }
            }
        }

        // 6. Educational Courses Section
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "آموزش‌های تخصصی گلیور",
                        actionText = "مشاهده همه دوره‌ها",
                        onActionClick = onOpenAllCourses,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(coursesState.items, key = { it.id }) { course ->
                        HomeCourseCard(course = course, onClick = { onOpenCourseWeb(course) })
                    }
                }
            }
        }

        // 7. Marjan Card Products Section
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "محصولات منتخب مرجان کارت",
                        actionText = "ورود به فروشگاه",
                        onActionClick = onOpenAllStore,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(productsState.items, key = { it.id }) { product ->
                        HomeProductCard(product = product, onClick = { onOpenProductWeb(product) })
                    }
                }
            }
        }

        // 7.5 Contact Us & Support Banner
        item {
            GlassMysticalCard(
                onClick = onOpenContact,
                borderColor = Gold.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_contact_card"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalPurple.copy(alpha = 0.55f))
                            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp)),
                    ) {
                        Icon(Icons.Outlined.SupportAgent, contentDescription = "تماس با ما", tint = GoldLight)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تماس با ما و پشتیبانی گلیور",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                        )
                        Text(
                            text = "تماس مستقیم، واتساپ، تلگرام، ایتا، بله و کانال‌های رسمی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }
                }
            }
        }

        // 8. Entertainment disclaimer
        item {
            Text(
                text = stringResource(R.string.disclaimer_entertainment),
                style = MaterialTheme.typography.bodySmall,
                color = MutedLavender.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun HeroSlideCard(
    drawableRes: Int,
    title: String,
    subtitle: String,
    ctaText: String,
    onCtaClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(24.dp)),
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DarkBackground.copy(alpha = 0.90f),
                            DeepPurple.copy(alpha = 0.65f),
                            Color.Transparent,
                        )
                    )
                )
        )
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WhiteText,
                )
            }

            GoldGradientButton(
                text = ctaText,
                leadingIcon = Icons.Outlined.AutoAwesome,
                onClick = onCtaClick,
                modifier = Modifier.widthIn(min = 148.dp),
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String?,
    onActionClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = GoldLight,
        )
        if (actionText != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftPink,
                )
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: FortuneCategory,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassMysticalCard(
        onClick = onClick,
        cornerRadius = 18.dp,
        modifier = modifier.testTag("category_card_${category.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalPurple.copy(alpha = 0.55f))
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp)),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = category.titleFa,
                    tint = GoldLight,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.titleFa,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WhiteText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = category.shortDescFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedLavender,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HomeCourseCard(
    course: CourseItem,
    onClick: () -> Unit,
) {
    GlassMysticalCard(
        onClick = onClick,
        modifier = Modifier.width(248.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .background(RoyalPurple.copy(alpha = 0.35f)),
        ) {
            if (!course.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = course.imageUrl,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkBackground.copy(alpha = 0.8f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Icon(Icons.Outlined.School, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(course.level, style = MaterialTheme.typography.labelSmall, color = GoldLight)
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = WhiteText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = course.description,
                style = MaterialTheme.typography.bodySmall,
                color = MutedLavender,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatPersianPrice(course.priceToman),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Gold,
                )
                Text(
                    text = "مشاهده دوره",
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftPink,
                )
            }
        }
    }
}

@Composable
private fun HomeProductCard(
    product: StoreProduct,
    onClick: () -> Unit,
) {
    GlassMysticalCard(
        onClick = onClick,
        modifier = Modifier.width(214.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .background(DeepPurple),
        ) {
            if (!product.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_marjan_deck_1797145382279),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = product.categoryName,
                style = MaterialTheme.typography.labelSmall,
                color = SoftPink,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = product.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = WhiteText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatPersianPrice(product.priceToman),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Gold,
                )
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = "خرید محصول",
                    tint = GoldLight,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

fun categoryIcon(id: String): ImageVector = when (id) {
    "tarot" -> Icons.Outlined.Style
    "coffee" -> Icons.Outlined.Coffee
    "hafez" -> Icons.Outlined.MenuBook
    "lenormand" -> Icons.Outlined.Stars
    "oracle" -> Icons.Outlined.Spa
    "pasoor" -> Icons.Outlined.Casino
    "love" -> Icons.Outlined.FavoriteBorder
    "daily" -> Icons.Outlined.WbSunny
    else -> Icons.Outlined.AutoAwesome
}
