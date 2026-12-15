package com.example.features.hafez

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.shareFortuneText
import com.example.data.local.FortuneDataset
import com.example.data.local.HafezDataset
import com.example.data.local.HafezGhazal
import com.example.data.local.HafezIntentionFocus
import com.example.data.model.DivinationItem
import com.example.data.model.FortuneMode
import com.example.data.model.FortuneRecord
import com.example.data.model.GeneratedReading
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
import kotlinx.coroutines.delay

private enum class HafezStage {
    INTENTION,
    OPENING_BOOK,
    REVEALED,
}

private val ShirazCrimson = Color(0xFF42112B)
private val ManuscriptParchment = Color(0xFF281326)
private val TazhibGold = Color(0xFFE5BD59)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HafezFortuneScreen(
    savedFortunes: List<FortuneRecord>,
    onBack: () -> Unit,
    onSaveReading: (GeneratedReading) -> Unit,
) {
    val context = LocalContext.current
    var stage by remember { mutableStateOf(HafezStage.INTENTION) }
    var focus by remember { mutableStateOf(HafezIntentionFocus.GENERAL) }
    var intention by remember { mutableStateOf("") }
    var selectedGhazal by remember { mutableStateOf<HafezGhazal?>(null) }
    var hasSaved by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

    val hafezHistory = remember(savedFortunes) {
        savedFortunes.filter { it.categoryId == "hafez" }
    }

    LaunchedEffect(stage) {
        if (stage == HafezStage.OPENING_BOOK) {
            delay(1350L)
            selectedGhazal = HafezDataset.drawRandomGhazal()
            hasSaved = false
            stage = HafezStage.REVEALED
        }
    }

    fun resetDivan() {
        selectedGhazal = null
        hasSaved = false
        stage = HafezStage.INTENTION
    }

    BackHandler {
        if (stage != HafezStage.INTENTION) {
            resetDivan()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF250B24), DeepPurple, DarkBackground)
                )
            )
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
                modifier = Modifier.testTag("hafez_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فال حافظ شیرازی",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "تفأل به دیوان لسان‌الغیب با شعر و تعبیر نیت",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                )
            }
            IconButton(
                onClick = { showHistorySheet = true },
                modifier = Modifier.testTag("hafez_history_button"),
            ) {
                Icon(Icons.Outlined.History, contentDescription = "فال‌های قبلی حافظ", tint = GoldLight)
            }
            if (stage == HafezStage.REVEALED) {
                IconButton(
                    onClick = ::resetDivan,
                    modifier = Modifier.testTag("hafez_reset_button"),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "تفأل تازه", tint = SoftPink)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (stage) {
                HafezStage.INTENTION -> {
                    DivanBookVisual(
                        isOpen = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                    )

                    GlassMysticalCard(
                        borderColor = TazhibGold.copy(alpha = 0.55f),
                        containerColor = ManuscriptParchment.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "ای حافظ شیرازی، تو محرم هر رازی...",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = "با آرامش قلب نیت خود را در دل بگذرانید، سپس دیوان را بگشایید تا غزل و تعبیر آن نمایان شود.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                HafezIntentionFocus.entries.forEach { item ->
                                    FilterChip(
                                        selected = item == focus,
                                        onClick = { focus = item },
                                        label = { Text(item.titleFa) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Gold,
                                            selectedLabelColor = DeepPurple,
                                            containerColor = SurfaceCard,
                                            labelColor = MutedLavender,
                                        ),
                                        modifier = Modifier.testTag("hafez_focus_${item.id}"),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = intention,
                                onValueChange = { if (it.length <= 240) intention = it },
                                label = { Text("نیت شما (اختیاری)") },
                                placeholder = { Text("خواسته یا پرسش خود را برای لسان‌الغیب بنویسید...") },
                                maxLines = 2,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold,
                                    unfocusedBorderColor = GoldBorderSubtle,
                                    focusedTextColor = WhiteText,
                                    unfocusedTextColor = WhiteText,
                                    focusedLabelColor = GoldLight,
                                    unfocusedLabelColor = MutedLavender,
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hafez_intention_input"),
                            )

                            GoldGradientButton(
                                text = "نیت کردم، دیوان را بگشا",
                                leadingIcon = Icons.Outlined.AutoStories,
                                onClick = { stage = HafezStage.OPENING_BOOK },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hafez_open_button"),
                            )
                        }
                    }
                }

                HafezStage.OPENING_BOOK -> {
                    GlassMysticalCard(
                        borderColor = Gold,
                        containerColor = ManuscriptParchment,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                        ) {
                            DivanBookVisual(
                                isOpen = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp),
                            )
                            Text(
                                text = "در حال گشودن دیوان حافظ شیرازی...",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            Text(
                                text = "غزل متناسب با نیت قلبی شما در حال انتخاب است",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftPink,
                            )
                        }
                    }
                }

                HafezStage.REVEALED -> {
                    val ghazal = selectedGhazal
                    if (ghazal != null) {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { it / 5 },
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Illuminated Tazhib Poetry Manuscript Card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(ShirazCrimson.copy(alpha = 0.82f), ManuscriptParchment, DarkBackground)
                                            )
                                        )
                                        .border(1.5.dp, TazhibGold.copy(alpha = 0.78f), RoundedCornerShape(22.dp))
                                        .padding(18.dp),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "${ghazal.ghazalNumberFa} • ${ghazal.titleFa}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GoldLight,
                                            textAlign = TextAlign.Center,
                                        )
                                        HorizontalDivider(color = TazhibGold.copy(alpha = 0.35f))

                                        ghazal.couplets.forEach { (firstHemistich, secondHemistich) ->
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                            ) {
                                                Text(
                                                    text = firstHemistich,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        lineHeight = 28.sp,
                                                    ),
                                                    color = WhiteText,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                Text(
                                                    text = secondHemistich,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        lineHeight = 28.sp,
                                                    ),
                                                    color = GoldLight.copy(alpha = 0.92f),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }

                                // Fluent Meaning of the Ghazal
                                GlassMysticalCard(
                                    borderColor = SoftPink.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "معنی روان غزل",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SoftPink,
                                        )
                                        Text(
                                            text = ghazal.fluentMeaningFa,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = WhiteText,
                                        )
                                    }
                                }

                                // Interpretation linked directly to the user's intention
                                val intentionInterpretation = remember(ghazal, focus, intention) {
                                    ghazal.interpretationFor(focus, intention)
                                }
                                GlassMysticalCard(
                                    borderColor = Gold.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "تعبیر فال در ارتباط با نیت شما",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GoldLight,
                                        )
                                        Text(
                                            text = intentionInterpretation,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = WhiteText,
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    GoldGradientButton(
                                        text = if (hasSaved) "ذخیره شد ✓" else "ذخیره در دیوان من",
                                        leadingIcon = Icons.Outlined.BookmarkAdd,
                                        enabled = !hasSaved,
                                        onClick = {
                                            val savable = buildSavableHafezReading(ghazal, focus, intention)
                                            onSaveReading(savable)
                                            hasSaved = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("hafez_save_button"),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val fullPoem = ghazal.couplets.joinToString("\n") { "${it.first} / ${it.second}" }
                                            shareFortuneText(
                                                context = context,
                                                title = "فال حافظ • ${ghazal.ghazalNumberFa}",
                                                cards = listOf(ghazal.titleFa),
                                                summary = "$fullPoem\n\n$intentionInterpretation",
                                            )
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("hafez_share_button"),
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = "اشتراک", tint = GoldLight)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("اشتراک", color = GoldLight)
                                    }
                                }

                                OutlinedButton(
                                    onClick = ::resetDivan,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("hafez_again_button"),
                                ) {
                                    Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = SoftPink, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("نیت و تفأل دوباره", color = SoftPink)
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.disclaimer_entertainment),
                style = MaterialTheme.typography.bodySmall,
                color = MutedLavender.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = DeepPurple,
            contentColor = WhiteText,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "فال‌های قبلی حافظ شما",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                if (hafezHistory.isEmpty()) {
                    Text(
                        text = "هنوز فالی از حافظ ذخیره نکرده‌اید. پس از گشودن دیوان، دکمه ذخیره را بزنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavender,
                        modifier = Modifier.padding(vertical = 18.dp),
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                    ) {
                        items(hafezHistory, key = { it.id }) { rec ->
                            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = rec.selectedCards.joinToString(" • "),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GoldLight,
                                    )
                                    if (rec.question.isNotBlank()) {
                                        Text(
                                            text = "نیت: ${rec.question}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftPink,
                                        )
                                    }
                                    Text(
                                        text = rec.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WhiteText,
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
}

private fun buildSavableHafezReading(
    ghazal: HafezGhazal,
    focus: HafezIntentionFocus,
    intention: String,
): GeneratedReading {
    val category = FortuneDataset.getCategory("hafez")
    val poemText = ghazal.couplets.joinToString("\n") { "${it.first}  /  ${it.second}" }
    val interp = ghazal.interpretationFor(focus, intention)
    val item = DivinationItem(
        id = ghazal.id,
        titleFa = "${ghazal.ghazalNumberFa}: ${ghazal.titleFa}",
        subtitleEn = ghazal.openingLineFa,
        symbolEmoji = "📜",
        keywordsFa = ghazal.keywordsFa,
        uprightMeaningFa = ghazal.fluentMeaningFa,
        loveMeaningFa = ghazal.loveInterpretationFa,
        dailyAdviceFa = ghazal.adviceFa,
        yesNoAnswerFa = ghazal.generalInterpretationFa,
        deckCategory = "hafez",
    )
    return GeneratedReading(
        category = category,
        mode = FortuneMode.DAILY,
        question = intention.ifBlank { focus.titleFa },
        items = listOf(item),
        positionLabels = listOf(ghazal.ghazalNumberFa),
        individualReadingsText = poemText,
        combinedSummaryText = "${ghazal.fluentMeaningFa}\n\n$interp",
    )
}

@Composable
private fun DivanBookVisual(
    isOpen: Boolean,
    modifier: Modifier = Modifier,
) {
    val openProgress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
        label = "divan_book_open",
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(
            modifier = Modifier
                .size(width = 240.dp, height = 190.dp)
                .graphicsLayer {
                    scaleX = 0.94f + 0.12f * openProgress
                    scaleY = 0.96f + 0.06f * openProgress
                }
        ) {
            val w = size.width
            val h = size.height
            if (openProgress < 0.35f) {
                // Closed crimson velvet Diwan cover with gold Shamsa
                val coverLeft = w * 0.18f
                val coverW = w * 0.64f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(ShirazCrimson, Color(0xFF280818))),
                    topLeft = Offset(coverLeft, 8.dp.toPx()),
                    size = Size(coverW, h - 16.dp.toPx()),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                )
                drawRoundRect(
                    color = TazhibGold,
                    topLeft = Offset(coverLeft + 6.dp.toPx(), 14.dp.toPx()),
                    size = Size(coverW - 12.dp.toPx(), h - 28.dp.toPx()),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
                val center = Offset(w / 2f, h / 2f)
                drawCircle(
                    color = TazhibGold.copy(alpha = 0.85f),
                    radius = 28.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = TazhibGold.copy(alpha = 0.28f),
                    radius = 22.dp.toPx(),
                    center = center,
                )
            } else {
                // Open double illuminated manuscript pages
                val halfW = (w - 24.dp.toPx()) / 2f
                // Left & Right pages
                drawRoundRect(
                    color = Color(0xFFF6E7C8),
                    topLeft = Offset(8.dp.toPx(), 12.dp.toPx()),
                    size = Size(halfW, h - 24.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFFFDF2DA),
                    topLeft = Offset(w / 2f + 4.dp.toPx(), 12.dp.toPx()),
                    size = Size(halfW, h - 24.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx()),
                )
                // Gold Tazhib borders on pages
                drawRoundRect(
                    color = TazhibGold,
                    topLeft = Offset(14.dp.toPx(), 18.dp.toPx()),
                    size = Size(halfW - 12.dp.toPx(), h - 36.dp.toPx()),
                    cornerRadius = CornerRadius(5.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                drawRoundRect(
                    color = TazhibGold,
                    topLeft = Offset(w / 2f + 10.dp.toPx(), 18.dp.toPx()),
                    size = Size(halfW - 12.dp.toPx(), h - 36.dp.toPx()),
                    cornerRadius = CornerRadius(5.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                // Calligraphic couplet lines on both pages
                for (i in 0 until 5) {
                    val y = 38.dp.toPx() + i * 22.dp.toPx()
                    drawLine(
                        color = ShirazCrimson.copy(alpha = 0.5f),
                        start = Offset(24.dp.toPx(), y),
                        end = Offset(w / 2f - 14.dp.toPx(), y),
                        strokeWidth = 2.dp.toPx(),
                    )
                    drawLine(
                        color = ShirazCrimson.copy(alpha = 0.5f),
                        start = Offset(w / 2f + 18.dp.toPx(), y),
                        end = Offset(w - 22.dp.toPx(), y),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
        }
        if (!isOpen) {
            Text(
                text = "دیوان\nحافظ",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
                textAlign = TextAlign.Center,
            )
        }
    }
}
