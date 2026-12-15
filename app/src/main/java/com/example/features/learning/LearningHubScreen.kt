package com.example.features.learning

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.ui.MysticalBackground
import com.example.core.util.toPersianDigits
import com.example.data.local.CurriculumLesson
import com.example.data.local.FlashcardDeckType
import com.example.data.local.LearningCurriculumRepository
import com.example.data.local.LearningProgressPreferences
import com.example.data.local.LearningProgressState
import com.example.data.local.LearningTrackId
import com.example.data.local.LessonQuestion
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
import kotlinx.coroutines.launch

@Composable
fun LearningHubScreen(
    initialDeckId: String? = null,
    initialTab: Int = 0,
    completedFlashcardSets: Set<String>,
    onMarkFlashcardQuizCompleted: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val learningPrefs = remember(context) { LearningProgressPreferences(context) }
    val progress by learningPrefs.progressFlow.collectAsStateWithLifecycle(initialValue = LearningProgressState())

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var activeTrack by remember(initialDeckId) {
        mutableStateOf(
            when (initialDeckId) {
                "gilded_lenormand", "lenormand" -> LearningTrackId.LENORMAND
                "romance_oracle", "oracle" -> LearningTrackId.ORACLE
                else -> LearningTrackId.TAROT
            }
        )
    }
    var openedLesson by remember { mutableStateOf<CurriculumLesson?>(null) }

    BackHandler {
        if (openedLesson != null) {
            openedLesson = null
        } else {
            onBack()
        }
    }

    if (selectedTab == 3) {
        val mappedDeck = when (activeTrack) {
            LearningTrackId.LENORMAND -> FlashcardDeckType.GILDED_LENORMAND.id
            LearningTrackId.ORACLE -> FlashcardDeckType.ROMANCE_ORACLE.id
            LearningTrackId.TAROT -> FlashcardDeckType.TAROT.id
        }
        FlashcardsLearningScreen(
            initialDeckId = mappedDeck,
            completedQuizSets = completedFlashcardSets,
            onMarkQuizCompleted = onMarkFlashcardQuizCompleted,
            onBack = { selectedTab = 0 },
        )
        return
    }

    MysticalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (openedLesson != null) openedLesson = null else onBack()
                    },
                    modifier = Modifier.testTag("learning_hub_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (openedLesson != null) openedLesson!!.titleFa else "آکادمی تعاملی گلیور",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = "امتیاز کل: ${progress.totalXp.toPersianDigits()} XP • آموزش، تمرین و ارزیابی",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftPink,
                    )
                }
            }

            if (openedLesson != null) {
                LessonDetailView(
                    lesson = openedLesson!!,
                    isAlreadyCompleted = openedLesson!!.id in progress.completedLessonIds,
                    onComplete = { lesson, answeredCorrect ->
                        scope.launch {
                            learningPrefs.markLessonCompleted(lesson.track.id, lesson.id, xpReward = 35)
                            learningPrefs.recordPracticeAnswer(
                                topicId = lesson.checkQuestion.topicId,
                                topicTitleFa = lesson.checkQuestion.topicTitleFa,
                                isCorrect = answeredCorrect,
                                xpOnCorrect = 15,
                            )
                            openedLesson = null
                        }
                    },
                )
            } else {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SurfaceCard.copy(alpha = 0.72f),
                    contentColor = GoldLight,
                    edgePadding = 8.dp,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = Gold,
                        )
                    },
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("داشبورد") },
                        icon = { Icon(Icons.Outlined.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("مسیر درس‌ها") },
                        icon = { Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("آزمایشگاه تمرین") },
                        icon = { Icon(Icons.Outlined.Psychology, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("فلش‌کارت ۶تایی") },
                        icon = { Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                }

                when (selectedTab) {
                    0 -> LearningDashboardTab(
                        progress = progress,
                        onResumeLastLesson = {
                            val lesson = LearningCurriculumRepository.findLesson(progress.lastVisitedLessonId)
                                ?: LearningCurriculumRepository.allLessons.first()
                            activeTrack = lesson.track
                            openedLesson = lesson
                        },
                        onSelectTrackPath = { track ->
                            activeTrack = track
                            selectedTab = 1
                        },
                        onStartLab = {
                            selectedTab = 2
                        },
                    )

                    1 -> CurriculumLessonsTab(
                        activeTrack = activeTrack,
                        completedIds = progress.completedLessonIds,
                        onChangeTrack = { activeTrack = it },
                        onOpenLesson = { lesson ->
                            scope.launch { learningPrefs.setLastVisitedLesson(lesson.track.id, lesson.id) }
                            openedLesson = lesson
                        },
                    )

                    2 -> PracticalLabTab(
                        activeTrack = activeTrack,
                        onChangeTrack = { activeTrack = it },
                        onRecordAnswer = { q, isRight ->
                            scope.launch {
                                learningPrefs.recordPracticeAnswer(q.topicId, q.topicTitleFa, isRight)
                            }
                        },
                        onRecordQuizComplete = { track, title, topicId, topicTitle, score, total ->
                            scope.launch {
                                learningPrefs.recordQuizAttempt(track.id, title, topicId, topicTitle, score, total)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LearningDashboardTab(
    progress: LearningProgressState,
    onResumeLastLesson: () -> Unit,
    onSelectTrackPath: (LearningTrackId) -> Unit,
    onStartLab: () -> Unit,
) {
    val allLessons = remember { LearningCurriculumRepository.allLessons }
    val completedCount = allLessons.count { it.id in progress.completedLessonIds }
    val overallPct = if (allLessons.isEmpty()) 0 else (completedCount * 100) / allLessons.size
    val badges = remember(progress) { LearningCurriculumRepository.computeBadges(progress) }
    val lastLesson = remember(progress.lastVisitedLessonId) {
        LearningCurriculumRepository.findLesson(progress.lastVisitedLessonId) ?: allLessons.first()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            GlassMysticalCard(borderColor = Gold.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "پیشرفت کلی آکادمی",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            Text(
                                text = "${completedCount.toPersianDigits()} از ${allLessons.size.toPersianDigits()} درس تکمیل شده (${overallPct.toPersianDigits()}٪)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Gold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Gold),
                        ) {
                            Text(
                                text = "${progress.totalXp.toPersianDigits()} XP",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { overallPct / 100f },
                        color = Gold,
                        trackColor = DeepPurple,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                    )

                    GoldGradientButton(
                        text = "ادامه از آخرین درس: ${lastLesson.titleFa}",
                        leadingIcon = Icons.Outlined.PlayArrow,
                        onClick = onResumeLastLesson,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("learning_resume_button"),
                    )
                }
            }
        }

        item {
            Text(
                text = "مسیرهای مستقل آموزشی",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )
        }

        items(LearningTrackId.entries) { track ->
            val trackLessons = LearningCurriculumRepository.lessonsForTrack(track)
            val done = trackLessons.count { it.id in progress.completedLessonIds }
            val frac = if (trackLessons.isEmpty()) 0f else done.toFloat() / trackLessons.size
            GlassMysticalCard(
                onClick = { onSelectTrackPath(track) },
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
                        Text(
                            text = "${track.badgeEmoji} ${track.titleFa}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WhiteText,
                        )
                        Text(
                            text = "${done.toPersianDigits()}/${trackLessons.size.toPersianDigits()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Gold,
                        )
                    }
                    Text(track.subtitleFa, style = MaterialTheme.typography.bodySmall, color = MutedLavender)
                    LinearProgressIndicator(
                        progress = { frac },
                        color = SoftPink,
                        trackColor = DeepPurple,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape),
                    )
                }
            }
        }

        // Weaknesses & Strengths
        item {
            GlassMysticalCard(
                borderColor = SoftPink.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "تحلیل نقاط قوت و ضعف شما",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    if (progress.topicStats.isEmpty()) {
                        Text(
                            text = "با انجام تمرین‌ها یا آزمون هر درس، نقاط قوت و بخش‌های نیازمند مرور در اینجا تحلیل می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                        OutlinedButton(onClick = onStartLab, shape = RoundedCornerShape(12.dp)) {
                            Text("ورود به آزمایشگاه تمرین", color = SoftPink)
                        }
                    } else {
                        progress.strongTopics.take(2).forEach { st ->
                            Text(
                                text = "✓ نقطه قوت — ${st.topicTitleFa}: ${st.accuracyPercent.toPersianDigits()}٪ دقت",
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessEmerald,
                            )
                        }
                        progress.weakTopics.take(2).forEach { wk ->
                            Text(
                                text = "! نیازمند مرور — ${wk.topicTitleFa}: ${wk.accuracyPercent.toPersianDigits()}٪ دقت",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRose,
                            )
                        }
                        if (progress.strongTopics.isEmpty() && progress.weakTopics.isEmpty()) {
                            progress.topicStats.take(3).forEach { stat ->
                                Text(
                                    text = "• ${stat.topicTitleFa}: ${stat.correctCount.toPersianDigits()} از ${stat.totalAttempts.toPersianDigits()} صحیح",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WhiteText,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Achievements & Badges
        item {
            Text(
                text = "نشان‌ها و دستاوردها",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(badges, key = { it.id }) { badge ->
                    GlassMysticalCard(
                        borderColor = if (badge.isUnlocked) Gold else GoldBorderSubtle.copy(alpha = 0.35f),
                        containerColor = if (badge.isUnlocked) RoyalPurple.copy(alpha = 0.55f) else SurfaceCard.copy(alpha = 0.5f),
                        modifier = Modifier.width(156.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (badge.isUnlocked) badge.emoji else "🔒",
                                fontSize = 24.sp,
                            )
                            Text(
                                text = badge.titleFa,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (badge.isUnlocked) GoldLight else MutedLavender,
                            )
                            Text(
                                text = badge.descFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender,
                            )
                        }
                    }
                }
            }
        }

        // Quiz History
        item {
            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.History, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تاریخچه آزمون‌های گذشته",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                        )
                    }
                    if (progress.quizHistory.isEmpty()) {
                        Text(
                            text = "هنوز آزمونی ثبت نشده است. از تب «آزمایشگاه تمرین» اولین آزمون را شروع کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    } else {
                        progress.quizHistory.take(5).forEach { rec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(rec.titleFa, style = MaterialTheme.typography.bodySmall, color = WhiteText)
                                Text(
                                    text = "${rec.score.toPersianDigits()}/${rec.totalQuestions.toPersianDigits()} (${rec.percentage.toPersianDigits()}٪)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (rec.percentage >= 70) SuccessEmerald else SoftPink,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurriculumLessonsTab(
    activeTrack: LearningTrackId,
    completedIds: Set<String>,
    onChangeTrack: (LearningTrackId) -> Unit,
    onOpenLesson: (CurriculumLesson) -> Unit,
) {
    val lessons = remember(activeTrack) { LearningCurriculumRepository.lessonsForTrack(activeTrack) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LearningTrackId.entries) { track ->
                    FilterChip(
                        selected = track == activeTrack,
                        onClick = { onChangeTrack(track) },
                        label = { Text("${track.badgeEmoji} ${track.titleFa}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Gold,
                            selectedLabelColor = DeepPurple,
                            containerColor = SurfaceCard,
                            labelColor = MutedLavender,
                        ),
                    )
                }
            }
        }

        items(lessons, key = { it.id }) { lesson ->
            val unlocked = LearningCurriculumRepository.isLessonUnlocked(lesson, completedIds)
            val completed = lesson.id in completedIds

            GlassMysticalCard(
                onClick = if (unlocked) { { onOpenLesson(lesson) } } else null,
                borderColor = when {
                    completed -> SuccessEmerald.copy(alpha = 0.7f)
                    unlocked -> Gold.copy(alpha = 0.65f)
                    else -> GoldBorderSubtle.copy(alpha = 0.25f)
                },
                containerColor = if (unlocked) SurfaceCard else DarkBackground.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("curriculum_lesson_${lesson.id}"),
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
                            .background(
                                when {
                                    completed -> SuccessEmerald.copy(alpha = 0.2f)
                                    unlocked -> Gold.copy(alpha = 0.18f)
                                    else -> RoyalPurple.copy(alpha = 0.25f)
                                }
                            ),
                    ) {
                        Icon(
                            imageVector = when {
                                completed -> Icons.Outlined.CheckCircle
                                unlocked -> Icons.Outlined.School
                                else -> Icons.Outlined.Lock
                            },
                            contentDescription = null,
                            tint = when {
                                completed -> SuccessEmerald
                                unlocked -> GoldLight
                                else -> MutedLavender
                            },
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${lesson.level.titleFa} • ${lesson.chapterTitleFa}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftPink,
                        )
                        Text(
                            text = "${lesson.orderNumber.toPersianDigits()}. ${lesson.titleFa}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (unlocked) WhiteText else MutedLavender.copy(alpha = 0.65f),
                        )
                        if (!unlocked) {
                            Text(
                                text = "پس از تکمیل درس قبلی باز می‌شود",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender.copy(alpha = 0.65f),
                            )
                        }
                    }
                    if (unlocked) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Gold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: CurriculumLesson,
    isAlreadyCompleted: Boolean,
    onComplete: (CurriculumLesson, Boolean) -> Unit,
) {
    var selectedAnswer by remember(lesson.id) { mutableStateOf<Int?>(null) }
    val q = lesson.checkQuestion
    val isAnswered = selectedAnswer != null
    val isRight = selectedAnswer == q.correctIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GlassMysticalCard(borderColor = Gold.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${lesson.level.titleFa} • ${lesson.chapterTitleFa}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftPink,
                )
                Text(
                    text = lesson.summaryFa,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WhiteText,
                )
            }
        }

        GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "نکات کلیدی این درس",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                lesson.keyConceptsFa.forEach { pt ->
                    Text("• $pt", style = MaterialTheme.typography.bodyMedium, color = WhiteText)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "مثال عملی: ${lesson.exampleCardTitleFa}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Gold,
                )
                Text(
                    text = lesson.exampleExplanationFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                )
            }
        }

        // Embedded quick interactive check before completion
        GlassMysticalCard(borderColor = SoftPink.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "تمرین تثبیت درس (${q.cardEmoji})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SoftPink,
                )
                Text(text = q.promptFa, style = MaterialTheme.typography.bodyMedium, color = WhiteText)

                q.optionsFa.forEachIndexed { idx, opt ->
                    val chosen = selectedAnswer == idx
                    val right = idx == q.correctIndex
                    val border = when {
                        !isAnswered -> GoldBorderSubtle
                        right -> SuccessEmerald
                        chosen -> ErrorRose
                        else -> GoldBorderSubtle.copy(alpha = 0.3f)
                    }
                    Surface(
                        onClick = { if (!isAnswered) selectedAnswer = idx },
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.2.dp, border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "${(idx + 1).toPersianDigits()}. $opt",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhiteText,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                if (isAnswered) {
                    Text(
                        text = if (isRight) "عالی! ${q.explanationFa}" else "نکته یادآوری: ${q.explanationFa}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isRight) SuccessEmerald else GoldLight,
                    )
                }
            }
        }

        GoldGradientButton(
            text = if (isAlreadyCompleted) "ثبت مرور و بازگشت" else "تکمیل درس و باز کردن مرحله بعد",
            leadingIcon = Icons.Outlined.CheckCircle,
            enabled = isAnswered,
            onClick = { onComplete(lesson, isRight) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lesson_complete_button"),
        )
    }
}

@Composable
private fun PracticalLabTab(
    activeTrack: LearningTrackId,
    onChangeTrack: (LearningTrackId) -> Unit,
    onRecordAnswer: (LessonQuestion, Boolean) -> Unit,
    onRecordQuizComplete: (LearningTrackId, String, String, String, Int, Int) -> Unit,
) {
    val context = LocalContext.current
    var activeQuestions by remember { mutableStateOf<List<LessonQuestion>>(emptyList()) }
    var activeDrillTitle by remember { mutableStateOf("") }
    var questionIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    fun startDrill(mode: String, title: String) {
        activeQuestions = LearningCurriculumRepository.generatePracticalDrill(activeTrack, mode)
        activeDrillTitle = title
        questionIdx = 0
        selectedOpt = null
        score = 0
        finished = false
    }

    if (activeQuestions.isEmpty()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LearningTrackId.entries) { track ->
                        FilterChip(
                            selected = track == activeTrack,
                            onClick = { onChangeTrack(track) },
                            label = { Text("${track.badgeEmoji} ${track.titleFa}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gold,
                                selectedLabelColor = DeepPurple,
                                containerColor = SurfaceCard,
                                labelColor = MutedLavender,
                            ),
                        )
                    }
                }
            }

            item {
                LabExerciseCard(
                    title = "۱. تمرین تشخیص مفهوم کارت (${activeTrack.badgeEmoji})",
                    desc = "سوالات تصادفی از تمام کارت‌های بانک ${activeTrack.titleFa} برای تقویت حافظه بصری و معنایی.",
                    onClick = { startDrill("meaning", "تشخیص مفهوم کارت • ${activeTrack.titleFa}") },
                )
            }

            item {
                LabExerciseCard(
                    title = "۲. مربی مستقیم و معکوس تاروت (۷۸ کارت)",
                    desc = "نمایش تصویر واقعی کارت تاروت در وضعیت ایستاده یا چرخیده ۱۸۰ درجه و تشخیص تفاوت معنی.",
                    onClick = { startDrill("upright_reversed", "تمرین مستقیم و معکوس تاروت") },
                )
            }

            item {
                LabExerciseCard(
                    title = "۳. آزمایشگاه سناریوی واقعی فال",
                    desc = "تحلیل پرسش‌های واقعی کاربران در ترکیب چند کارت با توضیح کارشناسی در پایان هر پاسخ.",
                    onClick = { startDrill("scenario", "سناریوی واقعی • ${activeTrack.titleFa}") },
                )
            }
        }
        return
    }

    if (finished) {
        val total = activeQuestions.size.coerceAtLeast(1)
        val pct = (score * 100) / total
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            GlassMysticalCard(borderColor = Gold, modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                ) {
                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = GoldLight, modifier = Modifier.size(48.dp))
                    Text(activeDrillTitle, style = MaterialTheme.typography.titleMedium, color = SoftPink, textAlign = TextAlign.Center)
                    Text(
                        text = "نتیجه: ${score.toPersianDigits()} از ${total.toPersianDigits()} (${pct.toPersianDigits()}٪)",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            GoldGradientButton(
                text = "تکرار تمرین با کارت‌های جدید",
                leadingIcon = Icons.Outlined.Replay,
                onClick = {
                    val mode = when {
                        activeDrillTitle.contains("معکوس") -> "upright_reversed"
                        activeDrillTitle.contains("سناریو") -> "scenario"
                        else -> "meaning"
                    }
                    startDrill(mode, activeDrillTitle)
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { activeQuestions = emptyList() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("بازگشت به لیست تمرین‌ها", color = WhiteText)
            }
        }
        return
    }

    val currentQ = activeQuestions[questionIdx]
    val answered = selectedOpt != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "سوال ${(questionIdx + 1).toPersianDigits()} از ${activeQuestions.size.toPersianDigits()}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
            )
            Text(
                text = "امتیاز: ${score.toPersianDigits()}",
                style = MaterialTheme.typography.labelLarge,
                color = SuccessEmerald,
            )
        }

        if (currentQ.tarotAssetUri != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(currentQ.tarotAssetUri).build(),
                    contentDescription = currentQ.topicTitleFa,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = 132.dp, height = 210.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, Gold, RoundedCornerShape(14.dp))
                        .graphicsLayer {
                            rotationZ = if (currentQ.isTarotReversedVisual) 180f else 0f
                        },
                )
            }
        }

        GlassMysticalCard(borderColor = Gold.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = currentQ.promptFa,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = WhiteText,
                modifier = Modifier.padding(16.dp),
            )
        }

        currentQ.optionsFa.forEachIndexed { idx, opt ->
            val chosen = selectedOpt == idx
            val right = idx == currentQ.correctIndex
            val border = when {
                !answered -> GoldBorderSubtle
                right -> SuccessEmerald
                chosen -> ErrorRose
                else -> GoldBorderSubtle.copy(alpha = 0.28f)
            }
            Surface(
                onClick = {
                    if (!answered) {
                        selectedOpt = idx
                        val ok = idx == currentQ.correctIndex
                        if (ok) score++
                        onRecordAnswer(currentQ, ok)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = SurfaceCard,
                border = BorderStroke(1.2.dp, border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${(idx + 1).toPersianDigits()}. $opt",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WhiteText,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        if (answered) {
            Text(
                text = currentQ.explanationFa,
                style = MaterialTheme.typography.bodySmall,
                color = if (selectedOpt == currentQ.correctIndex) SuccessEmerald else GoldLight,
            )
            GoldGradientButton(
                text = if (questionIdx < activeQuestions.lastIndex) "سوال بعدی" else "ثبت نتیجه تمرین",
                leadingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {
                    if (questionIdx < activeQuestions.lastIndex) {
                        questionIdx++
                        selectedOpt = null
                    } else {
                        onRecordQuizComplete(
                            activeTrack,
                            activeDrillTitle,
                            currentQ.topicId,
                            currentQ.topicTitleFa,
                            score,
                            activeQuestions.size,
                        )
                        finished = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LabExerciseCard(title: String, desc: String, onClick: () -> Unit) {
    GlassMysticalCard(
        onClick = onClick,
        borderColor = Gold.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Icon(Icons.Outlined.Style, contentDescription = null, tint = GoldLight)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                Spacer(modifier = Modifier.height(4.dp))
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MutedLavender)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Gold)
        }
    }
}
