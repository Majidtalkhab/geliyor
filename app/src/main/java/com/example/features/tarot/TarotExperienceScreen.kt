package com.example.features.tarot

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.ui.MysticalBackground
import com.example.core.util.shareFortuneText
import com.example.core.util.toPersianDigits
import com.example.data.local.DrawnTarotPosition
import com.example.data.local.FortuneDataset
import com.example.data.local.TarotArcanaGroup
import com.example.data.local.TarotCard
import com.example.data.local.TarotDeckDataset
import com.example.data.local.TarotSpreadType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarotExperienceScreen(
    categoryId: String,
    initialMode: FortuneMode,
    initialTab: Int = 0, // 0 = Reading, 1 = 78-Card Gallery
    onBack: () -> Unit,
    onSaveReading: (GeneratedReading) -> Unit,
) {
    val context = LocalContext.current
    val category = remember(categoryId) { FortuneDataset.getCategory(categoryId) }
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    // Reading state
    var currentSpread by remember(initialMode) { mutableStateOf(TarotSpreadType.fromMode(initialMode)) }
    var allowReversed by remember { mutableStateOf(true) }
    var question by remember { mutableStateOf("") }
    var poolSize by remember(currentSpread) {
        mutableIntStateOf((currentSpread.cardCount + 4).coerceAtMost(14))
    }
    var deckPool by remember(currentSpread, allowReversed) {
        mutableStateOf(
            TarotDeckDataset.allCards.shuffled().take(poolSize).map { card ->
                card to (allowReversed && (0..99).random() < 30)
            }
        )
    }
    val pickedIndices = remember(currentSpread) { mutableStateListOf<Int>() }
    var drawnResult by remember(currentSpread) { mutableStateOf<List<DrawnTarotPosition>>(emptyList()) }
    var savedReading by remember(currentSpread) { mutableStateOf<GeneratedReading?>(null) }
    var hasSavedCurrent by remember(currentSpread) { mutableStateOf(false) }

    // Gallery state
    var selectedGroup by remember { mutableStateOf<TarotArcanaGroup?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedCard by remember { mutableStateOf<TarotCard?>(null) }
    var inspectReversed by remember { mutableStateOf(false) }

    fun resetReading() {
        pickedIndices.clear()
        drawnResult = emptyList()
        savedReading = null
        hasSavedCurrent = false
        poolSize = (currentSpread.cardCount + 4).coerceAtMost(14)
        deckPool = TarotDeckDataset.allCards.shuffled().take(poolSize).map { card ->
            card to (allowReversed && (0..99).random() < 30)
        }
    }

    fun finalizeReadingFromPicks(indices: List<Int>) {
        val result = indices.mapIndexed { posIdx, poolIdx ->
            val (card, rev) = deckPool[poolIdx]
            DrawnTarotPosition(
                positionLabel = currentSpread.positionsFa.getOrElse(posIdx) { "کارت ${posIdx + 1}" },
                card = card,
                isReversed = rev,
            )
        }
        drawnResult = result
        savedReading = TarotDeckDataset.buildSavableReading(category, currentSpread, question, result)
    }

    // Automatic draw immediately if launched in AUTOMATIC mode
    LaunchedEffect(initialMode) {
        if (initialMode == FortuneMode.AUTOMATIC && savedReading == null) {
            val auto = (0 until currentSpread.cardCount.coerceAtMost(deckPool.size)).toList()
            pickedIndices.clear()
            pickedIndices.addAll(auto)
            finalizeReadingFromPicks(auto)
        }
    }

    BackHandler {
        if (activeTab == 1) {
            activeTab = 0
        } else {
            onBack()
        }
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
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tarot_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.titleFa,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = "مجموعه کامل ${78.toPersianDigits()} کارت تاروت (کبیر و صغیر)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftPink,
                    )
                }
                if (activeTab == 0) {
                    IconButton(
                        onClick = ::resetReading,
                        modifier = Modifier.testTag("tarot_reset_button"),
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "بر زدن مجدد", tint = GoldLight)
                    }
                }
            }

            // Reading vs Full 78-Card Gallery Tabs
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = DeepPurple.copy(alpha = 0.65f),
                contentColor = GoldLight,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[activeTab]),
                        color = Gold,
                    )
                },
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("فال و چیدمان") },
                    icon = { Icon(Icons.Outlined.Style, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tarot_tab_reading"),
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("گالری ${78.toPersianDigits()} کارت") },
                    icon = { Icon(Icons.Outlined.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tarot_tab_gallery"),
                )
            }

            if (activeTab == 0) {
                // READING TAB
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Spread selector chips (1, 3, 5, 10 Celtic Cross)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TarotSpreadType.entries) { spread ->
                            FilterChip(
                                selected = spread == currentSpread,
                                onClick = {
                                    currentSpread = spread
                                    resetReading()
                                },
                                label = { Text(spread.titleFa) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold,
                                    selectedLabelColor = DeepPurple,
                                    containerColor = SurfaceCard,
                                    labelColor = MutedLavender,
                                ),
                                modifier = Modifier.testTag("tarot_spread_${spread.id}"),
                            )
                        }
                    }

                    // Reversed cards toggle + intention input
                    GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "امکان ظهور کارت‌های معکوس",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = WhiteText,
                                )
                                Text(
                                    text = currentSpread.subtitleFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedLavender,
                                )
                            }
                            Switch(
                                checked = allowReversed,
                                onCheckedChange = {
                                    allowReversed = it
                                    resetReading()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = DeepPurple,
                                    checkedTrackColor = Gold,
                                ),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = question,
                        onValueChange = { if (it.length <= 280) question = it },
                        label = { Text("نیت یا پرسش شما (اختیاری)") },
                        placeholder = { Text("مثلاً: در مسیر کاری یا رابطه پیش رو چه پیامی برایم هست؟") },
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
                                    text = if (savedReading == null) {
                                        "${currentSpread.cardCount.toPersianDigits()} کارت را با تمرکز انتخاب کنید"
                                    } else {
                                        "چیدمان ${currentSpread.titleFa} آماده است"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldLight,
                                )
                                Text(
                                    text = "انتخاب‌شده: ${pickedIndices.size.toPersianDigits()} از ${currentSpread.cardCount.toPersianDigits()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender,
                                )
                            }
                            if (savedReading == null) {
                                OutlinedButton(
                                    onClick = {
                                        val auto = (0 until currentSpread.cardCount.coerceAtMost(deckPool.size)).toList()
                                        pickedIndices.clear()
                                        pickedIndices.addAll(auto)
                                        finalizeReadingFromPicks(auto)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("انتخاب تصادفی", color = SoftPink)
                                }
                            }
                        }
                    }

                    // Deck Row to Pick Cards
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        itemsIndexed(deckPool) { idx, (card, isRev) ->
                            val isSelected = idx in pickedIndices
                            val orderPos = pickedIndices.indexOf(idx)
                            val posLabel = if (isSelected) {
                                currentSpread.positionsFa.getOrNull(orderPos)
                            } else {
                                null
                            }

                            TarotCardFlipView(
                                card = card,
                                isRevealed = isSelected,
                                isReversed = isRev,
                                positionLabel = posLabel,
                                onClick = {
                                    if (!isSelected && pickedIndices.size < currentSpread.cardCount) {
                                        pickedIndices.add(idx)
                                        if (pickedIndices.size == currentSpread.cardCount) {
                                            finalizeReadingFromPicks(pickedIndices.toList())
                                        }
                                    } else if (isSelected) {
                                        inspectedCard = card
                                        inspectReversed = isRev
                                    }
                                },
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(190.dp)
                                    .testTag("deck_card_$idx"),
                            )
                        }
                    }

                    // Result Interpretation Section
                    AnimatedVisibility(
                        visible = savedReading != null,
                        enter = fadeIn() + slideInVertically { it / 5 },
                    ) {
                        val reading = savedReading
                        if (reading != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                drawnResult.forEach { pos ->
                                    GlassMysticalCard(
                                        onClick = {
                                            inspectedCard = pos.card
                                            inspectReversed = pos.isReversed
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                    Text(text = pos.card.symbolEmoji, style = MaterialTheme.typography.headlineMedium)
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column {
                                                        Text(
                                                            text = pos.positionLabel,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = SoftPink,
                                                        )
                                                        Text(
                                                            text = "${pos.card.titleFa} (${pos.card.titleEn})",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = GoldLight,
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = if (pos.isReversed) "معکوس" else "مستقیم",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (pos.isReversed) SoftPink else Gold,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(RoyalPurple.copy(alpha = 0.55f))
                                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            val text = when {
                                                currentSpread == TarotSpreadType.LOVE_TRIAD && !pos.isReversed -> pos.card.loveMeaningFa
                                                pos.isReversed -> pos.card.reversedMeaningFa
                                                else -> pos.card.uprightMeaningFa
                                            }
                                            Text(
                                                text = text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = WhiteText,
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "توصیه: ${pos.card.adviceFa}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MutedLavender,
                                            )
                                        }
                                    }
                                }

                                GlassMysticalCard(
                                    borderColor = Gold.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "جمع‌بندی چیدمان تاروت",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GoldLight,
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = reading.combinedSummaryText,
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
                                        text = if (hasSavedCurrent) "ذخیره شد ✓" else "ذخیره در تاریخچه",
                                        leadingIcon = Icons.Outlined.BookmarkAdd,
                                        enabled = !hasSavedCurrent,
                                        onClick = {
                                            onSaveReading(reading)
                                            hasSavedCurrent = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("save_fortune_button"),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            shareFortuneText(
                                                context = context,
                                                title = "${reading.category.titleFa} • ${currentSpread.titleFa}",
                                                cards = reading.items.map { "${it.symbolEmoji} ${it.titleFa}" },
                                                summary = reading.combinedSummaryText,
                                            )
                                        },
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
                                    onClick = ::resetReading,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("new_reading_button"),
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = SoftPink, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("چیدمان و بر زدن جدید", color = SoftPink)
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
            } else {
                // FULL 78-CARD GALLERY TAB
                val galleryCards = remember(searchQuery, selectedGroup) {
                    TarotDeckDataset.search(searchQuery, selectedGroup)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Gold) },
                        placeholder = { Text("جستجو در نام فارسی، انگلیسی یا کلیدواژه کارت...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = WhiteText,
                            unfocusedTextColor = WhiteText,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tarot_gallery_search"),
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedGroup == null,
                                onClick = { selectedGroup = null },
                                label = { Text("همه (${78.toPersianDigits()})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold,
                                    selectedLabelColor = DeepPurple,
                                    containerColor = SurfaceCard,
                                    labelColor = MutedLavender,
                                ),
                            )
                        }
                        items(TarotArcanaGroup.entries) { grp ->
                            FilterChip(
                                selected = selectedGroup == grp,
                                onClick = { selectedGroup = grp },
                                label = { Text("${grp.badgeEmoji} ${grp.titleFa} (${grp.expectedCount.toPersianDigits()})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold,
                                    selectedLabelColor = DeepPurple,
                                    containerColor = SurfaceCard,
                                    labelColor = MutedLavender,
                                ),
                            )
                        }
                    }

                    Text(
                        text = "نمایش ${galleryCards.size.toPersianDigits()} کارت",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPink,
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 112.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(galleryCards, key = { it.id }) { card ->
                            GlassMysticalCard(
                                onClick = {
                                    inspectedCard = card
                                    inspectReversed = false
                                },
                                cornerRadius = 16.dp,
                                borderColor = tarotArcanaAccent(card.arcana).copy(alpha = 0.5f),
                                modifier = Modifier
                                    .height(172.dp)
                                    .testTag("tarot_gallery_card_${card.id}"),
                            ) {
                                TarotCardFrontVisual(
                                    card = card,
                                    compact = true,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full Card Detail Modal (Upright/Reversed toggle + Symbolism + Meanings)
    inspectedCard?.let { card ->
        ModalBottomSheet(
            onDismissRequest = { inspectedCard = null },
            containerColor = DeepPurple,
            contentColor = WhiteText,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(144.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, tarotArcanaAccent(card.arcana), RoundedCornerShape(14.dp)),
                    ) {
                        TarotCardFrontVisual(
                            card = card,
                            isReversed = inspectReversed,
                            compact = true,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${card.arcana.titleFa} • ${card.arcana.elementFa}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftPink,
                        )
                        Text(
                            text = card.titleFa,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                        )
                        Text(
                            text = card.titleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = !inspectReversed,
                                onClick = { inspectReversed = false },
                                label = { Text("حالت مستقیم") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold,
                                    selectedLabelColor = DeepPurple,
                                ),
                            )
                            FilterChip(
                                selected = inspectReversed,
                                onClick = { inspectReversed = true },
                                label = { Text("حالت معکوس") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftPink,
                                    selectedLabelColor = DeepPurple,
                                ),
                            )
                        }
                    }
                }

                Text(
                    text = if (inspectReversed) "معنای کارت در حالت معکوس:" else "معنای کارت در حالت مستقیم:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (inspectReversed) SoftPink else GoldLight,
                )
                Text(
                    text = if (inspectReversed) card.reversedMeaningFa else card.uprightMeaningFa,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WhiteText,
                )

                Text(
                    text = "نمادشناسی و تصویر کارت:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = card.symbolismFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                )

                Text(
                    text = "در عشق و روابط: ${card.loveMeaningFa}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftPink,
                )
                Text(
                    text = "توصیه کاربردی: ${card.adviceFa}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WhiteText,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
