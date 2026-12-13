package com.example.features.learning

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.toPersianDigits
import com.example.data.local.FlashcardDataset
import com.example.data.local.FlashcardDeckType
import com.example.data.local.FlashcardQuizQuestion
import com.example.data.local.LearningFlashcard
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

private enum class LearningSubStage {
    FLASHCARDS,
    QUIZ,
    QUIZ_RESULT,
}

@Composable
fun FlashcardsLearningScreen(
    initialDeckId: String? = null,
    completedQuizSets: Set<String>,
    onMarkQuizCompleted: (quizSetKey: String) -> Unit,
    onBack: () -> Unit,
) {
    var selectedDeck by remember(initialDeckId) {
        mutableStateOf(FlashcardDeckType.fromId(initialDeckId))
    }
    var selectedSetIndex by remember(selectedDeck) { mutableIntStateOf(0) }
    var cardIndex by remember(selectedDeck, selectedSetIndex) { mutableIntStateOf(0) }
    var isCardFlipped by remember(selectedDeck, selectedSetIndex, cardIndex) { mutableStateOf(false) }

    var stage by remember { mutableStateOf(LearningSubStage.FLASHCARDS) }
    var quizQuestions by remember { mutableStateOf<List<FlashcardQuizQuestion>>(emptyList()) }
    var quizQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var correctAnswersCount by remember { mutableIntStateOf(0) }

    val deckCards = remember(selectedDeck) { FlashcardDataset.cardsForDeck(selectedDeck) }
    val setCount = remember(selectedDeck) { FlashcardDataset.setCountForDeck(selectedDeck) }
    val currentSetCards = remember(selectedDeck, selectedSetIndex) {
        FlashcardDataset.cardsForSet(selectedDeck, selectedSetIndex)
    }
    val currentCard = currentSetCards.getOrNull(cardIndex) ?: currentSetCards.first()
    val currentSetKey = FlashcardDataset.quizSetKey(selectedDeck, selectedSetIndex)

    fun startChallengeQuiz() {
        quizQuestions = FlashcardDataset.buildChallengeQuiz(currentSetCards, deckCards)
        quizQuestionIndex = 0
        selectedOptionIndex = null
        correctAnswersCount = 0
        stage = LearningSubStage.QUIZ
    }

    BackHandler {
        if (stage != LearningSubStage.FLASHCARDS) {
            stage = LearningSubStage.FLASHCARDS
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    if (stage != LearningSubStage.FLASHCARDS) {
                        stage = LearningSubStage.FLASHCARDS
                    } else {
                        onBack()
                    }
                },
                modifier = Modifier.testTag("flashcards_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فلش‌کارت‌های آموزشی و آزمون",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "${selectedDeck.titleFa} • هر ${6.toPersianDigits()} کارت آزمون چالشی",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                )
            }
        }

        when (stage) {
            LearningSubStage.FLASHCARDS -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Deck Selector (Tarot / Romance Oracle / Gilded Lenormand)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(FlashcardDeckType.entries) { _, deck ->
                            val selected = deck == selectedDeck
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedDeck = deck
                                    selectedSetIndex = 0
                                    cardIndex = 0
                                    isCardFlipped = false
                                },
                                label = { Text("${deck.badgeEmoji} ${deck.shortTitleFa}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold,
                                    selectedLabelColor = DeepPurple,
                                    containerColor = SurfaceCard,
                                    labelColor = MutedLavender,
                                ),
                                modifier = Modifier.testTag("flashcard_deck_${deck.id}"),
                            )
                        }
                    }

                    // 2. 6-Card Lesson Set Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        repeat(setCount) { sIdx ->
                            val setKey = FlashcardDataset.quizSetKey(selectedDeck, sIdx)
                            val passed = setKey in completedQuizSets
                            val active = sIdx == selectedSetIndex
                            val startNum = (sIdx * FlashcardDataset.SET_SIZE + 1).toPersianDigits()
                            val endNum = ((sIdx + 1) * FlashcardDataset.SET_SIZE)
                                .coerceAtMost(deckCards.size)
                                .toPersianDigits()

                            GlassMysticalCard(
                                onClick = {
                                    selectedSetIndex = sIdx
                                    cardIndex = 0
                                    isCardFlipped = false
                                },
                                cornerRadius = 14.dp,
                                borderColor = when {
                                    active -> Gold
                                    passed -> SuccessEmerald.copy(alpha = 0.65f)
                                    else -> GoldBorderSubtle
                                },
                                containerColor = if (active) RoyalPurple.copy(alpha = 0.48f) else SurfaceCard,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "بخش ${(sIdx + 1).toPersianDigits()}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) GoldLight else WhiteText,
                                        )
                                        if (passed) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                Icons.Outlined.CheckCircle,
                                                contentDescription = "تکمیل‌شده",
                                                tint = SuccessEmerald,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "کارت $startNum تا $endNum",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedLavender,
                                    )
                                }
                            }
                        }
                    }

                    // Progress Bar within 6-Card Set
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "کارت ${(cardIndex + 1).toPersianDigits()} از ${currentSetCards.size.toPersianDigits()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldLight,
                            )
                            Text(
                                text = if (isCardFlipped) "روی توضیح و نکته" else "برای دیدن معنی لمس کنید",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftPink,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (cardIndex + 1f) / currentSetCards.size.coerceAtLeast(1) },
                            color = Gold,
                            trackColor = DeepPurple,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                        )
                    }

                    // 3. Flippable 3D Flashcard
                    LearningFlipCard(
                        card = currentCard,
                        isFlipped = isCardFlipped,
                        onToggleFlip = { isCardFlipped = !isCardFlipped },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .testTag("learning_flashcard_view"),
                    )

                    // 4. Prev / Flip / Next or Challenge Quiz Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (cardIndex > 0) {
                                    cardIndex--
                                    isCardFlipped = false
                                }
                            },
                            enabled = cardIndex > 0,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GoldBorderSubtle),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("flashcard_prev_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = GoldLight)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("قبلی", color = GoldLight)
                        }

                        if (cardIndex < currentSetCards.lastIndex) {
                            GoldGradientButton(
                                text = "کارت بعدی",
                                leadingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = {
                                    cardIndex++
                                    isCardFlipped = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("flashcard_next_button"),
                            )
                        } else {
                            GoldGradientButton(
                                text = "شروع آزمون چالشی ۶ کارت",
                                leadingIcon = Icons.Outlined.Quiz,
                                onClick = ::startChallengeQuiz,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("flashcard_start_quiz_button"),
                            )
                        }
                    }

                    // Direct Quiz shortcut card at bottom
                    GlassMysticalCard(
                        onClick = ::startChallengeQuiz,
                        borderColor = SoftPink.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Gold)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "آزمون چالشی پایان این ۶ کارت",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = WhiteText,
                                    )
                                    Text(
                                        text = if (currentSetKey in completedQuizSets) {
                                            "این آزمون را با موفقیت گذرانده‌اید ✨ (برای تمرین مجدد لمس کنید)"
                                        } else {
                                            "۶ سوال چالشی از کارت‌های همین بخش برای تثبیت یادگیری"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (currentSetKey in completedQuizSets) SuccessEmerald else MutedLavender,
                                    )
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = GoldLight)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            LearningSubStage.QUIZ -> {
                val question = quizQuestions.getOrNull(quizQuestionIndex)
                if (question != null) {
                    val isAnswered = selectedOptionIndex != null
                    val isCorrect = selectedOptionIndex == question.correctIndex

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "آزمون چالشی • سوال ${(quizQuestionIndex + 1).toPersianDigits()} از ${quizQuestions.size.toPersianDigits()}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            Text(
                                text = "امتیاز: ${correctAnswersCount.toPersianDigits()}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = SuccessEmerald,
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (quizQuestionIndex + 1f) / quizQuestions.size.coerceAtLeast(1) },
                            color = Gold,
                            trackColor = DeepPurple,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                        )

                        GlassMysticalCard(
                            borderColor = Gold.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = question.clueLabelFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftPink,
                                )
                                Text(
                                    text = question.promptFa,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WhiteText,
                                )
                            }
                        }

                        question.optionsFa.forEachIndexed { idx, optText ->
                            val isChosen = selectedOptionIndex == idx
                            val isRightOption = idx == question.correctIndex
                            val bg = when {
                                !isAnswered -> SurfaceCard
                                isRightOption -> SuccessEmerald.copy(alpha = 0.22f)
                                isChosen -> ErrorRose.copy(alpha = 0.24f)
                                else -> SurfaceCard.copy(alpha = 0.6f)
                            }
                            val border = when {
                                !isAnswered -> GoldBorderSubtle
                                isRightOption -> SuccessEmerald
                                isChosen -> ErrorRose
                                else -> GoldBorderSubtle.copy(alpha = 0.3f)
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = bg,
                                border = BorderStroke(1.2.dp, border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isAnswered) {
                                        selectedOptionIndex = idx
                                        if (idx == question.correctIndex) {
                                            correctAnswersCount++
                                        }
                                    }
                                    .testTag("quiz_option_$idx"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp),
                                ) {
                                    Text(
                                        text = "${(idx + 1).toPersianDigits()}.",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Gold,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WhiteText,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        if (isAnswered) {
                            GlassMysticalCard(
                                borderColor = if (isCorrect) SuccessEmerald else ErrorRose,
                                containerColor = if (isCorrect) SuccessEmerald.copy(alpha = 0.14f) else ErrorRose.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = if (isCorrect) "آفرین! پاسخ کاملاً درست است ✨" else "نزدیک بود! نکته یادآوری:",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isCorrect) SuccessEmerald else ErrorRose,
                                    )
                                    Text(
                                        text = question.explanationFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WhiteText,
                                    )
                                }
                            }

                            GoldGradientButton(
                                text = if (quizQuestionIndex < quizQuestions.lastIndex) "سوال بعدی" else "مشاهده نتیجه نهایی",
                                leadingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = {
                                    if (quizQuestionIndex < quizQuestions.lastIndex) {
                                        quizQuestionIndex++
                                        selectedOptionIndex = null
                                    } else {
                                        if (correctAnswersCount >= 4) {
                                            onMarkQuizCompleted(currentSetKey)
                                        }
                                        stage = LearningSubStage.QUIZ_RESULT
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button"),
                            )
                        }
                    }
                }
            }

            LearningSubStage.QUIZ_RESULT -> {
                val total = quizQuestions.size.coerceAtLeast(1)
                val passed = correctAnswersCount >= 4
                val hasNextSet = selectedSetIndex + 1 < setCount

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    GlassMysticalCard(
                        borderColor = if (passed) Gold else SoftPink,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Gold.copy(alpha = 0.18f))
                                    .border(1.5.dp, Gold, CircleShape),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EmojiEvents,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(38.dp),
                                )
                            }

                            Text(
                                text = if (passed) "آفرین! تسلط عالی بر این ۶ کارت" else "تمرین خوبی بود!",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                                textAlign = TextAlign.Center,
                            )

                            Text(
                                text = "امتیاز شما: ${correctAnswersCount.toPersianDigits()} از ${total.toPersianDigits()} پاسخ صحیح",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (passed) SuccessEmerald else SoftPink,
                            )

                            Text(
                                text = if (passed) {
                                    "شما معانی و نکات کلیدی بخش ${(selectedSetIndex + 1).toPersianDigits()} (${selectedDeck.shortTitleFa}) را با موفقیت پشت سر گذاشتید."
                                } else {
                                    "برای ثبت نشان تسلط، حداقل ۴ پاسخ درست نیاز است. یک دور سریع کارت‌ها را مرور کنید و دوباره بیازمایید."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    if (hasNextSet) {
                        GoldGradientButton(
                            text = "ادامه به ۶ کارت بعدی (بخش ${(selectedSetIndex + 2).toPersianDigits()})",
                            leadingIcon = Icons.Outlined.AutoAwesome,
                            onClick = {
                                selectedSetIndex++
                                cardIndex = 0
                                isCardFlipped = false
                                stage = LearningSubStage.FLASHCARDS
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    GoldGradientButton(
                        text = "تکرار آزمون چالشی",
                        leadingIcon = Icons.Outlined.Replay,
                        onClick = ::startChallengeQuiz,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedButton(
                        onClick = { stage = LearningSubStage.FLASHCARDS },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, GoldBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Text("بازگشت به فلش‌کارت‌ها", color = WhiteText)
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningFlipCard(
    card: LearningFlashcard,
    isFlipped: Boolean,
    onToggleFlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "flashcard_flip",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = Gold)
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(GoldLight, Gold, SoftPink)),
                shape = RoundedCornerShape(24.dp),
            )
            .clickable(onClick = onToggleFlip),
    ) {
        if (rotation <= 90f) {
            // Front: Mystical Card Face
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF2D1152), DeepPurple, DarkBackground)
                        )
                    )
                    .padding(22.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = card.deck.shortTitleFa,
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(RoyalPurple.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Text(
                        text = "شماره ${card.cardNumber.toPersianDigits()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldLight,
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(Gold.copy(alpha = 0.14f))
                        .border(1.5.dp, Gold.copy(alpha = 0.65f), CircleShape),
                ) {
                    Text(text = card.symbolEmoji, fontSize = 48.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = card.titleFa,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.titleEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedLavender,
                        textAlign = TextAlign.Center,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Gold.copy(alpha = 0.14f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Icon(Icons.Outlined.Flip, contentDescription = null, tint = GoldLight, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "برای مشاهده معنای کارت لمس کنید",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldLight,
                    )
                }
            }
        } else {
            // Back: Detailed Persian Learning Content (mirror 180° for normal reading)
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .background(
                        Brush.verticalGradient(
                            listOf(DarkBackground, Color(0xFF240B42), DeepPurple)
                        )
                    )
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${card.symbolEmoji} ${card.titleFa}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Outlined.Flip, contentDescription = "برگرداندن", tint = SoftPink, modifier = Modifier.size(18.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "معنای اصلی:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Gold,
                    )
                    Text(
                        text = card.coreMeaningFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhiteText,
                    )
                    Text(
                        text = "در فال عاطفی و عملی:",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPink,
                    )
                    Text(
                        text = card.loveOrPracticalFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        card.keywordsFa.take(3).forEach { kw ->
                            Text(
                                text = kw,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoyalPurple.copy(alpha = 0.55f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = "💡 نکته طلایی: ${card.memoryTipFa}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight.copy(alpha = 0.92f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Gold.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
