package com.example.features.oracle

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
import androidx.compose.material.icons.outlined.Spa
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
import androidx.compose.ui.geometry.Offset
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
import com.example.data.local.OracleCard
import com.example.data.local.OracleDeckDataset
import com.example.data.local.OracleReadingEngine
import com.example.data.local.OracleSpreadType
import com.example.data.local.OracleThemeGroup
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.WhiteText
import kotlin.math.cos
import kotlin.math.sin

private val PlumDeepDark = Color(0xFF1A081E)
private val PlumCardSurface = Color(0xFF2D1134)
private val RoseGold = Color(0xFFF3B3C8)
private val PearlBlush = Color(0xFFFDE6EE)
private val RoseGoldSubtle = Color(0x66F3B3C8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OracleExperienceScreen(
    initialMode: FortuneMode = FortuneMode.LOVE,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onSaveReading: (GeneratedReading) -> Unit,
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var inspectedCard by remember { mutableStateOf<OracleCard?>(null) }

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
                    listOf(PlumDeepDark, Color(0xFF2B0E33), Color(0xFF140519))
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
                    modifier = Modifier.testTag("oracle_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = RoseGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "اوراکل الهام گلیور (۴۴ کارت)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PearlBlush,
                    )
                    Text(
                        text = "۴۴ کارت مستقل عشق، شهود، شفا و رسالت",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseGold,
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PlumCardSurface.copy(alpha = 0.85f),
                contentColor = RoseGold,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                        color = RoseGold,
                    )
                },
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("فال و الهام") },
                    icon = { Icon(Icons.Outlined.Spa, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("oracle_tab_reading"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("گالری ۴۴ کارت") },
                    icon = { Icon(Icons.Outlined.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("oracle_tab_gallery"),
                )
            }

            if (selectedTab == 0) {
                OracleReadingTab(
                    initialSpread = OracleSpreadType.fromMode(initialMode),
                    onSaveReading = onSaveReading,
                    onInspectCard = { inspectedCard = it },
                )
            } else {
                OracleGalleryTab(onSelectCard = { inspectedCard = it })
            }
        }
    }

    inspectedCard?.let { card ->
        ModalBottomSheet(
            onDismissRequest = { inspectedCard = null },
            containerColor = PlumCardSurface,
            contentColor = WhiteText,
        ) {
            OracleDetailSheet(card = card)
        }
    }
}

@Composable
private fun OracleReadingTab(
    initialSpread: OracleSpreadType,
    onSaveReading: (GeneratedReading) -> Unit,
    onInspectCard: (OracleCard) -> Unit,
) {
    val context = LocalContext.current
    var selectedSpread by remember { mutableStateOf(initialSpread) }
    var question by remember { mutableStateOf("") }
    var pool by remember(selectedSpread) {
        mutableStateOf(
            OracleDeckDataset.allCards.shuffled().take(maxOf(selectedSpread.cardCount + 3, 7))
        )
    }
    val revealedIndices = remember(selectedSpread) { mutableStateListOf<Int>() }
    var readingResult by remember(selectedSpread) { mutableStateOf<GeneratedReading?>(null) }
    var hasSaved by remember(selectedSpread) { mutableStateOf(false) }

    fun reshuffle() {
        pool = OracleDeckDataset.allCards.shuffled().take(maxOf(selectedSpread.cardCount + 3, 7))
        revealedIndices.clear()
        readingResult = null
        hasSaved = false
    }

    fun revealAllAuto() {
        revealedIndices.clear()
        val picks = (0 until selectedSpread.cardCount.coerceAtMost(pool.size)).toList()
        revealedIndices.addAll(picks)
        readingResult = OracleReadingEngine.buildSavableReading(selectedSpread, question, picks.map { pool[it] })
        hasSaved = false
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(OracleSpreadType.entries) { _, spread ->
                    val active = spread == selectedSpread
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedSpread = spread
                            reshuffle()
                        },
                        label = { Text(spread.titleFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoseGold,
                            selectedLabelColor = PlumDeepDark,
                            containerColor = PlumCardSurface,
                            labelColor = PearlBlush,
                        ),
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = question,
                onValueChange = { if (it.length <= 240) question = it },
                label = { Text("نیت قلبی یا نیاز روحی امروز (اختیاری)") },
                placeholder = { Text("مثلاً: در این رابطه یا مرحله زندگی چه پیامی برایم هست؟") },
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoseGold,
                    unfocusedBorderColor = RoseGoldSubtle,
                    focusedTextColor = WhiteText,
                    unfocusedTextColor = WhiteText,
                    focusedLabelColor = RoseGold,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            GlassMysticalCard(
                containerColor = PlumCardSurface.copy(alpha = 0.88f),
                borderColor = RoseGoldSubtle,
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
                            color = PearlBlush,
                        )
                        Text(
                            text = if (readingResult == null) {
                                "${selectedSpread.cardCount.toPersianDigits()} کارت الهام‌بخش را از میان چیدمان گل نیلوفر برگزین"
                            } else {
                                "پیام اوراکل و جمله تأکیدی آماده است ✨"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = RoseGold,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (readingResult == null) {
                            OutlinedButton(
                                onClick = ::revealAllAuto,
                                border = BorderStroke(1.dp, RoseGold),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text("خودکار", color = RoseGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        IconButton(onClick = ::reshuffle) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "بر زدن مجدد", tint = RoseGold)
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
                    OracleFlipCard(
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
                                    readingResult = OracleReadingEngine.buildSavableReading(selectedSpread, question, drawn)
                                }
                            }
                        },
                        modifier = Modifier
                            .width(128.dp)
                            .height(188.dp)
                            .testTag("oracle_pool_card_$idx"),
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
                            containerColor = PlumCardSurface,
                            borderColor = RoseGold.copy(alpha = 0.75f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "پیام کلی و جمله تأکیدی اوراکل",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PearlBlush,
                                )
                                Text(
                                    text = reading.combinedSummaryText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WhiteText,
                                )
                            }
                        }

                        drawn.forEachIndexed { idx, card ->
                            val pos = reading.positionLabels.getOrElse(idx) { "پیام ${(idx + 1).toPersianDigits()}" }
                            GlassMysticalCard(
                                onClick = { onInspectCard(card) },
                                containerColor = PlumCardSurface.copy(alpha = 0.85f),
                                borderColor = RoseGoldSubtle,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "${card.symbolEmoji} $pos: ${card.titleFa} (${card.titleEn})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PearlBlush,
                                    )
                                    Text(
                                        text = card.messageFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WhiteText,
                                    )
                                    Text(
                                        text = "✨ جمله تأکیدی: «${card.affirmationFa}»",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldLight,
                                    )
                                    Text(
                                        text = "گام عملی: ${card.practicalAdviceFa}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoseGold,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GoldGradientButton(
                                text = if (hasSaved) "ذخیره شد ✓" else "ذخیره فال اوراکل",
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
                                        title = "فال اوراکل گلیور (${selectedSpread.titleFa})",
                                        cards = drawn.map { "${it.symbolEmoji} ${it.titleFa}" },
                                        summary = reading.combinedSummaryText,
                                    )
                                },
                                border = BorderStroke(1.dp, RoseGold),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(52.dp),
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = "اشتراک", tint = RoseGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اشتراک", color = RoseGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OracleGalleryTab(onSelectCard: (OracleCard) -> Unit) {
    var query by remember { mutableStateOf("") }
    var themeFilter by remember { mutableStateOf<OracleThemeGroup?>(null) }

    val filtered = remember(query, themeFilter) {
        OracleReadingEngine.search(OracleDeckDataset.allCards, query, themeFilter)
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
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = RoseGold) },
            placeholder = { Text("جستجو در ۴۴ کارت اوراکل یا جملات تأکیدی...") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoseGold,
                unfocusedBorderColor = RoseGoldSubtle,
                focusedTextColor = WhiteText,
                unfocusedTextColor = WhiteText,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = themeFilter == null,
                    onClick = { themeFilter = null },
                    label = { Text("همه (${44.toPersianDigits()})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoseGold,
                        selectedLabelColor = PlumDeepDark,
                        containerColor = PlumCardSurface,
                        labelColor = PearlBlush,
                    ),
                )
            }
            items(OracleThemeGroup.entries) { theme ->
                FilterChip(
                    selected = themeFilter == theme,
                    onClick = { themeFilter = theme },
                    label = { Text("${theme.badgeEmoji} ${theme.titleFa}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoseGold,
                        selectedLabelColor = PlumDeepDark,
                        containerColor = PlumCardSurface,
                        labelColor = PearlBlush,
                    ),
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 108.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(filtered, key = { it.id }) { card ->
                Surface(
                    onClick = { onSelectCard(card) },
                    shape = RoundedCornerShape(18.dp),
                    color = PlumCardSurface,
                    border = BorderStroke(1.dp, RoseGoldSubtle),
                    modifier = Modifier.height(156.dp),
                ) {
                    OracleCardFace(card = card, positionLabel = null)
                }
            }
        }
    }
}

@Composable
private fun OracleFlipCard(
    card: OracleCard,
    isRevealed: Boolean,
    positionLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing),
        label = "oracle_flip",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .shadow(10.dp, RoundedCornerShape(20.dp), spotColor = RoseGold)
            .clip(RoundedCornerShape(20.dp))
            .border(1.5.dp, RoseGold.copy(alpha = if (isRevealed) 0.92f else 0.45f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        if (rotation <= 90f) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlumCardSurface),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.28f
                    repeat(8) { idx ->
                        val angle = idx * (Math.PI / 4.0)
                        val px = cx + cos(angle).toFloat() * r * 0.65f
                        val py = cy + sin(angle).toFloat() * r * 0.65f
                        drawCircle(
                            color = RoseGold.copy(alpha = 0.25f),
                            radius = r * 0.52f,
                            center = Offset(px, py),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                    drawCircle(color = RoseGold.copy(alpha = 0.35f), radius = r * 0.3f, style = Stroke(1.2.dp.toPx()))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = PearlBlush)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("اوراکل", style = MaterialTheme.typography.labelSmall, color = RoseGold)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
            ) {
                OracleCardFace(card = card, positionLabel = positionLabel)
            }
        }
    }
}

@Composable
private fun OracleCardFace(card: OracleCard, positionLabel: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF42194B), PlumCardSurface, PlumDeepDark))
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.43f
            drawCircle(
                color = RoseGold.copy(alpha = 0.14f),
                radius = size.minDimension * 0.34f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = GoldLight.copy(alpha = 0.18f),
                radius = size.minDimension * 0.42f,
                center = Offset(cx, cy),
                style = Stroke(width = 0.8.dp.toPx()),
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
                    color = RoseGold,
                )
                Text(
                    text = card.theme.badgeEmoji,
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(RoseGold.copy(alpha = 0.16f))
                    .border(1.dp, RoseGold.copy(alpha = 0.65f), CircleShape),
            ) {
                Text(text = card.symbolEmoji, fontSize = 25.sp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!positionLabel.isNullOrBlank()) {
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = card.titleFa,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PearlBlush,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = card.titleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = RoseGold.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun OracleDetailSheet(card: OracleCard) {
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
                    color = PearlBlush,
                )
                Text(
                    text = "${card.titleEn} • ${card.theme.titleFa}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoseGold,
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = RoseGold.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, RoseGoldSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "جمله تأکیدی: «${card.affirmationFa}»",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
                modifier = Modifier.padding(12.dp),
            )
        }
        Text("پیام الهام‌بخش: ${card.messageFa}", style = MaterialTheme.typography.bodyMedium, color = WhiteText)
        Text("نمادشناسی: ${card.symbolismFa}", style = MaterialTheme.typography.bodyMedium, color = MutedLavender)
        Text("گام عملی امروز: ${card.practicalAdviceFa}", style = MaterialTheme.typography.bodyMedium, color = PearlBlush)
        Spacer(modifier = Modifier.height(16.dp))
    }
}
