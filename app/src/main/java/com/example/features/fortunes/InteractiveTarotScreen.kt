package com.example.features.fortunes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ui.FlippableTarotCard
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.ui.MysticalBackground
import com.example.core.util.shareFortuneText
import com.example.core.util.toPersianDigits
import com.example.data.local.FortuneDataset
import com.example.data.model.DivinationItem
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText

@Composable
fun InteractiveTarotScreen(
    categoryId: String,
    initialMode: FortuneMode,
    onBack: () -> Unit,
    onSaveReading: (GeneratedReading) -> Unit,
) {
    val context = LocalContext.current
    val category = remember(categoryId) { FortuneDataset.getCategory(categoryId) }
    var currentMode by remember(categoryId, initialMode) { mutableStateOf(initialMode) }
    var question by remember { mutableStateOf("") }
    var deckPool by remember(categoryId, currentMode) {
        mutableStateOf(FortuneDataset.drawRandomItems(categoryId, count = 7))
    }
    val selectedIndices = remember(categoryId, currentMode) { mutableStateListOf<Int>() }
    var generatedReading by remember(categoryId, currentMode) { mutableStateOf<GeneratedReading?>(null) }
    var hasSavedCurrent by remember(categoryId, currentMode) { mutableStateOf(false) }

    val requiredCards = currentMode.cardCount

    // Automatic mode draws and reveals immediately on entry or mode switch
    LaunchedEffect(currentMode, deckPool) {
        if (currentMode == FortuneMode.AUTOMATIC && generatedReading == null) {
            selectedIndices.clear()
            val autoIndices = (0 until requiredCards.coerceAtMost(deckPool.size)).toList()
            selectedIndices.addAll(autoIndices)
            val chosen = autoIndices.map { deckPool[it] }
            generatedReading = FortuneDataset.buildReading(category, currentMode, question, chosen)
        }
    }

    fun resetSpread() {
        selectedIndices.clear()
        generatedReading = null
        hasSavedCurrent = false
        deckPool = FortuneDataset.drawRandomItems(categoryId, count = 7)
    }

    MysticalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tarot_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = GoldLight,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.titleFa,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = currentMode.titleFa,
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPink,
                    )
                }
                IconButton(
                    onClick = { resetSpread() },
                    modifier = Modifier.testTag("tarot_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "چیدمان جدید",
                        tint = WhiteText,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Mode selector chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(FortuneMode.entries) { _, mode ->
                        val selected = mode == currentMode
                        FilterChip(
                            selected = selected,
                            onClick = {
                                currentMode = mode
                                resetSpread()
                            },
                            label = {
                                Text(
                                    text = mode.titleFa,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gold,
                                selectedLabelColor = DeepPurple,
                                containerColor = SurfaceCard,
                                labelColor = MutedLavender,
                            ),
                        )
                    }
                }

                // Intention / Question Field
                OutlinedTextField(
                    value = question,
                    onValueChange = { if (it.length <= 280) question = it },
                    label = { Text("نیت یا پرسش شما (اختیاری)") },
                    placeholder = { Text("مثلاً: در مسیر شغلی یا عاطفی چه نکته‌ای را باید بدانم؟") },
                    singleLine = false,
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
                        .testTag("fortune_question_input"),
                )

                // Instruction banner
                GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (generatedReading == null) {
                                    "با تمرکز ${requiredCards.toPersianDigits()} کارت را انتخاب کن"
                                } else {
                                    "تفسیر فال شما آماده است"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            Text(
                                text = "انتخاب‌شده: ${selectedIndices.size.toPersianDigits()} از ${requiredCards.toPersianDigits()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                            )
                        }
                        if (generatedReading == null && currentMode != FortuneMode.AUTOMATIC) {
                            OutlinedButton(
                                onClick = {
                                    selectedIndices.clear()
                                    val picks = (0 until requiredCards.coerceAtMost(deckPool.size)).toList()
                                    selectedIndices.addAll(picks)
                                    generatedReading = FortuneDataset.buildReading(
                                        category = category,
                                        mode = currentMode,
                                        question = question,
                                        selectedItems = picks.map { deckPool[it] },
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("انتخاب خودکار", color = SoftPink)
                            }
                        }
                    }
                }

                // Interactive Deck Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    itemsIndexed(deckPool) { idx, item ->
                        val isSelected = idx in selectedIndices
                        val orderPos = selectedIndices.indexOf(idx)
                        val positionLabel = if (isSelected) {
                            when (currentMode) {
                                FortuneMode.THREE_CARD -> listOf("گذشته", "حال", "آینده").getOrNull(orderPos)
                                FortuneMode.LOVE -> listOf("احساس تو", "طرف مقابل", "پیوند").getOrNull(orderPos)
                                else -> "کارت ${(orderPos + 1).toPersianDigits()}"
                            }
                        } else null

                        FlippableTarotCard(
                            item = item,
                            isRevealed = isSelected,
                            isHighlighted = isSelected,
                            positionLabel = positionLabel,
                            onClick = {
                                if (!isSelected && selectedIndices.size < requiredCards) {
                                    selectedIndices.add(idx)
                                    if (selectedIndices.size == requiredCards) {
                                        generatedReading = FortuneDataset.buildReading(
                                            category = category,
                                            mode = currentMode,
                                            question = question,
                                            selectedItems = selectedIndices.map { deckPool[it] },
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .width(124.dp)
                                .height(186.dp)
                                .testTag("deck_card_$idx"),
                        )
                    }
                }

                // Reading Result Presentation
                AnimatedVisibility(
                    visible = generatedReading != null,
                    enter = fadeIn() + slideInVertically { it / 4 },
                ) {
                    val reading = generatedReading
                    if (reading != null) {
                        ReadingResultSection(
                            reading = reading,
                            hasSaved = hasSavedCurrent,
                            onSave = {
                                onSaveReading(reading)
                                hasSavedCurrent = true
                            },
                            onShare = {
                                shareFortuneText(
                                    context = context,
                                    title = "${reading.category.titleFa} (${reading.mode.titleFa})",
                                    cards = reading.items.map { "${it.symbolEmoji} ${it.titleFa}" },
                                    summary = reading.combinedSummaryText,
                                )
                            },
                            onNewReading = { resetSpread() },
                        )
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
    }
}

@Composable
private fun ReadingResultSection(
    reading: GeneratedReading,
    hasSaved: Boolean,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onNewReading: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Individual card interpretations
        reading.items.forEachIndexed { idx, item ->
            val pos = reading.positionLabels.getOrElse(idx) { "کارت ${(idx + 1).toPersianDigits()}" }
            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = item.symbolEmoji, style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = pos,
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftPink,
                            )
                            Text(
                                text = item.titleFa,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val text = when (reading.mode) {
                        FortuneMode.LOVE -> item.loveMeaningFa
                        FortuneMode.DAILY -> item.dailyAdviceFa
                        FortuneMode.YES_NO -> item.yesNoAnswerFa
                        else -> item.uprightMeaningFa
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhiteText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.keywordsFa.forEach { kw ->
                            Text(
                                text = kw,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoyalPurple.copy(alpha = 0.45f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }

        // Combined Summary
        GlassMysticalCard(
            borderColor = Gold.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "جمع‌بندی و پیام کلی فال",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = reading.combinedSummaryText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WhiteText,
                )
            }
        }

        // Actions
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            GoldGradientButton(
                text = if (hasSaved) "ذخیره شد ✓" else "ذخیره در تاریخچه",
                leadingIcon = Icons.Outlined.BookmarkAdd,
                enabled = !hasSaved,
                onClick = onSave,
                modifier = Modifier
                    .weight(1f)
                    .testTag("save_fortune_button"),
            )
            OutlinedButton(
                onClick = onShare,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("share_fortune_button"),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = "اشتراک‌گذاری", tint = GoldLight)
                Spacer(modifier = Modifier.width(6.dp))
                Text("اشتراک", color = GoldLight)
            }
        }

        OutlinedButton(
            onClick = onNewReading,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("new_reading_button"),
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = SoftPink, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("شروع فال جدید", color = SoftPink)
        }
    }
}
