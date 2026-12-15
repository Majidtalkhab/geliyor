package com.example.features.courses

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.CatalogUiState
import com.example.R
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.formatPersianPrice
import com.example.data.local.FlashcardDeckType
import com.example.data.model.CourseItem
import com.example.data.repository.CatalogRepository
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    coursesState: CatalogUiState<CourseItem>,
    onRefresh: () -> Unit,
    onOpenCourseWeb: (url: String, title: String) -> Unit,
    onOpenFlashcards: (deckId: String) -> Unit,
    onOpenLearningTab: (deckId: String, tab: Int) -> Unit = { deck, _ -> onOpenFlashcards(deck) },
    bottomContentPadding: Dp = 96.dp,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<CourseItem?>(null) }

    val filteredCourses = remember(coursesState.items, searchQuery) {
        if (searchQuery.isBlank()) coursesState.items
        else coursesState.items.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = bottomContentPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "آموزش‌های تخصصی گلیور",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = if (coursesState.isLiveFromApi) {
                            "متصل به بخش آموزش گلیور"
                        } else {
                            "دوره‌های منتخب آکادمی گلیور"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPink,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onOpenCourseWeb(CatalogRepository.COURSES_PAGE_URL, "آموزش‌های تخصصی گلیور")
                        },
                        modifier = Modifier.testTag("courses_open_web_button"),
                    ) {
                        Icon(
                            Icons.Outlined.Language,
                            contentDescription = "مشاهده صفحه آموزش در وب‌سایت",
                            tint = SoftPink,
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("courses_refresh_button"),
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "به‌روزرسانی دوره‌ها", tint = GoldLight)
                    }
                }
            }
        }

        if (coursesState.isLoading) {
            item {
                LinearProgressIndicator(
                    color = Gold,
                    trackColor = DeepPurple,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            GlassMysticalCard(
                borderColor = Gold.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Quiz, contentDescription = null, tint = GoldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "آکادمی یادگیری تعاملی گلیور",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            Text(
                                text = "درس‌های مرحله‌ای، تمرین مستقیم و معکوس، آزمون و فلش‌کارت ۶تایی",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftPink,
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenLearningTab(FlashcardDeckType.TAROT.id, 1) },
                                label = { Text("مسیر درس‌ها") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = SurfaceCard, labelColor = GoldLight),
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenLearningTab(FlashcardDeckType.TAROT.id, 2) },
                                label = { Text("آزمایشگاه تمرین") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = SurfaceCard, labelColor = GoldLight),
                            )
                        }
                        items(FlashcardDeckType.entries) { deck ->
                            FilterChip(
                                selected = false,
                                onClick = { onOpenLearningTab(deck.id, 3) },
                                label = { Text("${deck.badgeEmoji} فلش‌کارت ${deck.shortTitleFa}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = SurfaceCard,
                                    labelColor = GoldLight,
                                ),
                                modifier = Modifier.testTag("courses_flashcard_${deck.id}"),
                            )
                        }
                    }

                    GoldGradientButton(
                        text = "ورود به داشبورد یادگیری و تمرین",
                        leadingIcon = Icons.Outlined.Quiz,
                        onClick = { onOpenLearningTab(FlashcardDeckType.TAROT.id, 0) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("courses_open_flashcards_button"),
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Gold) },
                placeholder = { Text("جستجو در دوره‌های تاروت، قهوه، حافظ...") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = GoldBorderSubtle,
                    focusedTextColor = WhiteText,
                    unfocusedTextColor = WhiteText,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (filteredCourses.isEmpty()) {
            item {
                GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                    ) {
                        Icon(Icons.Outlined.School, contentDescription = null, tint = Gold, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "دوره‌ای با این عنوان یافت نشد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                        )
                    }
                }
            }
        } else {
            items(filteredCourses, key = { it.id }) { course ->
                CourseListCard(
                    course = course,
                    onViewDetails = { selectedCourse = course },
                    onOpenWeb = { onOpenCourseWeb(course.webUrl, course.title) },
                )
            }
        }
    }

    selectedCourse?.let { course ->
        ModalBottomSheet(
            onDismissRequest = { selectedCourse = null },
            containerColor = DeepPurple,
            contentColor = WhiteText,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "${course.instructor} • ${course.duration} • سطح: ${course.level}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftPink,
                )
                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WhiteText,
                )
                Text(
                    text = "شهریه دوره: ${formatPersianPrice(course.priceToman)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Gold,
                )
                GoldGradientButton(
                    text = "مشاهده و ثبت‌نام در گلیور",
                    leadingIcon = Icons.Outlined.Language,
                    onClick = {
                        selectedCourse = null
                        onOpenCourseWeb(course.webUrl, course.title)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CourseListCard(
    course: CourseItem,
    onViewDetails: () -> Unit,
    onOpenWeb: () -> Unit,
) {
    GlassMysticalCard(
        onClick = onViewDetails,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(146.dp)
                    .background(RoyalPurple.copy(alpha = 0.3f)),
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
                Text(
                    text = course.level,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkBackground.copy(alpha = 0.82f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WhiteText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = formatPersianPrice(course.priceToman),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Gold,
                        )
                        Text(
                            text = course.duration,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedLavender,
                        )
                    }
                    GoldGradientButton(
                        text = "مشاهده دوره",
                        onClick = onOpenWeb,
                        modifier = Modifier.width(140.dp),
                    )
                }
            }
        }
    }
}
