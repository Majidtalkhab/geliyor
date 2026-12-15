package com.example.features.lenormand

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.outlined.TouchApp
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.shareFortuneText
import com.example.core.util.toPersianDigits
import com.example.data.local.LenormandCard
import com.example.data.local.LenormandDeckDataset
import com.example.data.local.LenormandEdition
import com.example.data.local.LenormandPolarity
import com.example.data.local.LenormandReadingEngine
import com.example.data.local.LenormandSpreadType
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WhiteText

private val PrussianNavyDark = Color(0xFF071124)
private val PrussianNavyCard = Color(0xFF10213F)
private val BrassGold = Color(0xFFE5BA5D)
private val BrassSubtle = Color(0x55E5BA5D)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LenormandExperienceScreen(
    initialMode: FortuneMode = FortuneMode.THREE_CARD,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onSaveReading: (GeneratedReading) -> Unit,
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var inspectedCard by remember { mutableStateOf<LenormandCard?>(null) }

    BackHandler {
        if (inspectedCard != null) {
            inspectedCard = null
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(PrussianNavyDark, Color(0xFF0E1D3B), Color(0xFF060E1D))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("lenormand_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = BrassGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "لنورماند گیلد (۴۴ کارت)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = BrassGold,
                    )
                    Text(
                        text = "۳۶ کارت کلاسیک + ۸ کارت توسعه‌یافته مستقل",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA7C4EC),
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PrussianNavyCard.copy(alpha = 0.85f),
                contentColor = BrassGold,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                        color = BrassGold,
                    )
                },
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("فال و چیدمان") },
                    icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("lenormand_tab_reading"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("گالری ۴۴ کارت") },
                    icon = { Icon(Icons.Outlined.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("lenormand_tab_gallery"),
                )
            }

            if (selectedTab == 0) {
                LenormandReadingTab(
                    initialSpread = LenormandSpreadType.fromMode(initialMode),
                    onSaveReading = onSaveReading,
                    onInspectCard = { inspectedCard = it },
                )
            } else {
                LenormandGalleryTab(onSelectCard = { inspectedCard = it })
            }
        }
    }

    inspectedCard?.let { card ->
        ModalBottomSheet(
            onDismissRequest = { inspectedCard = null },
            containerColor = PrussianNavyCard,
            contentColor = WhiteText,
        ) {
            LenormandDetailSheet(card = card)
        }
    }
}

@Composable
private fun LenormandReadingTab(
    initialSpread: LenormandSpreadType,
    onSaveReading: (GeneratedReading) -> Unit,
    onInspectCard: (LenormandCard) -> Unit,
) {
    val context = LocalContext.current
    var selectedSpread by remember { mutableStateOf(initialSpread) }
    var question by remember { mutableStateOf("") }
    var pool by remember(selectedSpread) {
        mutableStateOf(
            LenormandReadingEngine.drawSpread(
                allCards = LenormandDeckDataset.allCards,
                spread = LenormandSpreadType.MINI_TABLEAU_NINE,
            ).let { picked ->
                val count = maxOf(selectedSpread.cardCount + 3, 9).coerceAtMost(LenormandDeckDataset.allCards.size)
                LenormandDeckDataset.allCards.shuffled().take(count)
            }
        )
    }
    val revealedIndices = remember(selectedSpread) { mutableStateListOf<Int>() }
    var readingResult by remember(selectedSpread) { mutableStateOf<GeneratedReading?>(null) }
    var hasSaved by remember(selectedSpread) { mutableStateOf(false) }

    fun reshuffle() {
        val count = maxOf(selectedSpread.cardCount + 3, 9).coerceAtMost(LenormandDeckDataset.allCards.size)
        pool = LenormandDeckDataset.allCards.shuffled().take(count)
        revealedIndices.clear()
        readingResult = null
        hasSaved = false
    }

    fun revealAllAuto() {
        revealedIndices.clear()
        val chosenIndices = (0 until selectedSpread.cardCount.coerceAtMost(pool.size)).toList()
        revealedIndices.addAll(chosenIndices)
        val drawn = chosenIndices.map { pool[it] }
        readingResult = LenormandReadingEngine.buildSavableReading(selectedSpread, question, drawn)
        hasSaved = false
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(LenormandSpreadType.entries) { _, spread ->
                    val active = spread == selectedSpread
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedSpread = spread
                            reshuffle()
                        },
                        label = { Text(spread.titleFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = PrussianNavyDark,
                            containerColor = PrussianNavyCard,
                            labelColor = Color(0xFFBFD4F2),
                        ),
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = question,
                onValueChange = { if (it.length <= 240) question = it },
                label = { Text("پرسش یا موضوع چیدمان لنورماند") },
                placeholder = { Text("مثلاً: نتیجه قرارداد جدید یا وضعیت این رابطه چیست؟") },
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrassGold,
                    unfocusedBorderColor = BrassSubtle,
                    focusedTextColor = WhiteText,
                    unfocusedTextColor = WhiteText,
                    focusedLabelColor = BrassGold,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            GlassMysticalCard(
                containerColor = PrussianNavyCard.copy(alpha = 0.88f),
                borderColor = BrassSubtle,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedSpread.titleFa,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrassGold,
                        )
                        Text(
                            text = if (readingResult == null) {
                                "${selectedSpread.cardCount.toPersianDigits()} کارت را لمس کنید تا زنجیره معنایی لنورماند ساخته شود"
                            } else {
                                "خوانش ترکیبی ${selectedSpread.cardCount.toPersianDigits()} کارتی آماده است"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB5CAE8),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (readingResult == null) {
                            OutlinedButton(
                                onClick = ::revealAllAuto,
                                border = BorderStroke(1.dp, BrassGold),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text("خودکار", color = BrassGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        IconButton(onClick = ::reshuffle) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "بر زدن مجدد", tint = BrassGold)
                        }
                    }
                }
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(pool) { idx, card ->
                    val isRevealed = idx in revealedIndices
                    val orderIdx = revealedIndices.indexOf(idx)
                    val posLabel = if (orderIdx >= 0) selectedSpread.positionsFa.getOrNull(orderIdx) else null
                    LenormandFlipCard(
                        card = card,
                        isRevealed = isRevealed,
                        positionLabel = posLabel,
                        onClick = {
                            if (isRevealed) {
                                onInspectCard(card)
                            } else if (revealedIndices.size < selectedSpread.cardCount) {
                                revealedIndices.add(idx)
                                if (revealedIndices.size == selectedSpread.cardCount) {
                                    val drawn = revealedIndices.map { pool[it] }
                                    readingResult = LenormandReadingEngine.buildSavableReading(
                                        selectedSpread,
                                        question,
                                        drawn,
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .width(126.dp)
                            .height(184.dp)
                            .testTag("lenormand_pool_card_$idx"),
                    )
                }
            }
        }

        readingResult?.let { reading ->
            item {
                AnimatedVisibility(visible = true, enter = fadeIn()) {
                    val drawn = revealedIndices.map { pool[it] }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassMysticalCard(
                            containerColor = PrussianNavyCard,
                            borderColor = BrassGold.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "تفسیر زنجیره ترکیبی لنورماند",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BrassGold,
                                )
                                Text(
                                    text = reading.combinedSummaryText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WhiteText,
                                )
                            }
                        }

                        drawn.forEachIndexed { idx, card ->
                            val pos = reading.positionLabels.getOrElse(idx) { "جایگاه ${(idx + 1).toPersianDigits()}" }
                            GlassMysticalCard(
                                onClick = { onInspectCard(card) },
                                containerColor = PrussianNavyCard.copy(alpha = 0.85f),
                                borderColor = BrassSubtle,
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
                                            text = "${card.symbolEmoji} $pos: ${card.number.toPersianDigits()}. ${card.titleFa}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BrassGold,
                                        )
                                        Text(
                                            text = card.playingCardBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFB5CAE8),
                                        )
                                    }
                                    Text(
                                        text = card.coreMeaningFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WhiteText,
                                    )
                                    Text(
                                        text = "هم‌نشینی: ${card.combinationHintFa}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrassGold.copy(alpha = 0.88f),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GoldGradientButton(
                                text = if (hasSaved) "ذخیره شد ✓" else "ذخیره فال لنورماند",
                                leadingIcon = Icons.Outlined.BookmarkAdd,
                                enabled = !hasSaved,
                                onClick = {
                                    onSaveReading(reading)
                                    hasSaved = true
                                },
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(
                                onClick = {
                                    shareFortuneText(
                                        context = context,
                                        title = "فال لنورماند گلیور (${selectedSpread.titleFa})",
                                        cards = drawn.map { "${it.symbolEmoji} ${it.number}. ${it.titleFa}" },
                                        summary = reading.combinedSummaryText,
                                    )
                                },
                                border = BorderStroke(1.dp, BrassGold),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(52.dp),
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = "اشتراک", tint = BrassGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اشتراک", color = BrassGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LenormandGalleryTab(onSelectCard: (LenormandCard) -> Unit) {
    var query by remember { mutableStateOf("") }
    var editionFilter by remember { mutableStateOf<LenormandEdition?>(null) }

    val filteredCards = remember(query, editionFilter) {
        LenormandReadingEngine.search(LenormandDeckDataset.allCards, query, editionFilter)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = BrassGold) },
            placeholder = { Text("جستجو در ۴۴ کارت (شماره، نام یا کلیدواژه)...") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrassGold,
                unfocusedBorderColor = BrassSubtle,
                focusedTextColor = WhiteText,
                unfocusedTextColor = WhiteText,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = editionFilter == null,
                    onClick = { editionFilter = null },
                    label = { Text("همه (${44.toPersianDigits()})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrassGold,
                        selectedLabelColor = PrussianNavyDark,
                        containerColor = PrussianNavyCard,
                        labelColor = Color(0xFFB5CAE8),
                    ),
                )
            }
            items(LenormandEdition.entries) { ed ->
                FilterChip(
                    selected = editionFilter == ed,
                    onClick = { editionFilter = ed },
                    label = { Text(ed.titleFa) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrassGold,
                        selectedLabelColor = PrussianNavyDark,
                        containerColor = PrussianNavyCard,
                        labelColor = Color(0xFFB5CAE8),
                    ),
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 106.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(filteredCards, key = { it.id }) { card ->
                Surface(
                    onClick = { onSelectCard(card) },
                    shape = RoundedCornerShape(16.dp),
                    color = PrussianNavyCard,
                    border = BorderStroke(1.dp, BrassSubtle),
                    modifier = Modifier.height(152.dp),
                ) {
                    LenormandCardFace(card = card, positionLabel = null)
                }
            }
        }
    }
}

@Composable
private fun LenormandFlipCard(
    card: LenormandCard,
    isRevealed: Boolean,
    positionLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "lenormand_flip",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = BrassGold)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, BrassGold.copy(alpha = if (isRevealed) 0.9f else 0.45f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        if (rotation <= 90f) {
            // Back of Gilded Lenormand
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrussianNavyCard),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val m = 8.dp.toPx()
                    drawRoundRect(
                        color = BrassGold.copy(alpha = 0.55f),
                        topLeft = Offset(m, m),
                        size = Size(size.width - m * 2, size.height - m * 2),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                    drawCircle(
                        color = BrassGold.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.26f,
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = BrassGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("لنورماند", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
            ) {
                LenormandCardFace(card = card, positionLabel = positionLabel)
            }
        }
    }
}

@Composable
private fun LenormandCardFace(card: LenormandCard, positionLabel: String?) {
    val polarityColor = when (card.polarity) {
        LenormandPolarity.POSITIVE -> SuccessEmerald
        LenormandPolarity.NEUTRAL -> BrassGold
        LenormandPolarity.CAUTION -> ErrorRose
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF152B52), PrussianNavyCard, PrussianNavyDark))
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = 5.dp.toPx()
            drawRoundRect(
                color = BrassGold.copy(alpha = 0.48f),
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2, size.height - inset * 2),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = card.number.toPersianDigits(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = BrassGold,
                )
                Text(
                    text = card.playingCardBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBDD4F5),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(polarityColor.copy(alpha = 0.14f))
                    .border(1.dp, BrassGold.copy(alpha = 0.6f), CircleShape),
            ) {
                Text(text = card.symbolEmoji, fontSize = 24.sp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!positionLabel.isNullOrBlank()) {
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftPink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = card.titleFa,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = card.titleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9FB8DC),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LenormandDetailSheet(card: LenormandCard) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = card.symbolEmoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${card.number.toPersianDigits()}. ${card.titleFa}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = BrassGold,
                )
                Text(
                    text = "${card.titleEn} • خال بازی: ${card.playingCardBadge} • ${card.edition.titleFa}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFB5CAE8),
                )
            }
        }
        Text("قطبیت کارت: ${card.polarity.titleFa}", style = MaterialTheme.typography.labelLarge, color = SoftPink)
        Text("نمادشناسی: ${card.symbolismFa}", style = MaterialTheme.typography.bodyMedium, color = MutedLavender)
        Text("معنای اصلی: ${card.coreMeaningFa}", style = MaterialTheme.typography.bodyMedium, color = WhiteText)
        Text("در عشق و روابط: ${card.loveMeaningFa}", style = MaterialTheme.typography.bodyMedium, color = WhiteText)
        Text("در کار و امور مالی: ${card.workMeaningFa}", style = MaterialTheme.typography.bodyMedium, color = WhiteText)
        Text("زمان‌بندی: ${card.timingFa}", style = MaterialTheme.typography.labelLarge, color = BrassGold)
        Text("نکته هم‌نشینی کارت‌ها: ${card.combinationHintFa}", style = MaterialTheme.typography.bodySmall, color = GoldLight)
        Spacer(modifier = Modifier.height(16.dp))
    }
}
