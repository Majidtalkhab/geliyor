package com.example.features.coffee

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.example.core.util.toPersianDigits
import com.example.data.local.CoffeeCupZone
import com.example.data.local.CoffeeDataset
import com.example.data.local.CoffeeReadingReport
import com.example.data.local.CoffeeSilhouette
import com.example.data.local.CoffeeTopic
import com.example.data.local.FortuneDataset
import com.example.data.model.DivinationItem
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private enum class CoffeeStage {
    PREPARATION,
    SWIRLING,
    REPORT,
}

private val EspressoDark = Color(0xFF1F110A)
private val EspressoCrema = Color(0xFF6B3F22)
private val EspressoFoam = Color(0xFFA97142)
private val PorcelainRim = Color(0xFFF3E6D3)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoffeeFortuneScreen(
    onBack: () -> Unit,
    onSaveReading: (GeneratedReading) -> Unit,
) {
    val context = LocalContext.current
    var stage by remember { mutableStateOf(CoffeeStage.PREPARATION) }
    var selectedTopic by remember { mutableStateOf(CoffeeTopic.GENERAL) }
    var intention by remember { mutableStateOf("") }
    var swirlProgress by remember { mutableFloatStateOf(0f) }
    var report by remember { mutableStateOf<CoffeeReadingReport?>(null) }
    var focusedZoneIndex by remember { mutableIntStateOf(0) }
    var hasSaved by remember { mutableStateOf(false) }

    LaunchedEffect(stage) {
        if (stage == CoffeeStage.SWIRLING) {
            swirlProgress = 0f
            val totalSteps = 30
            for (step in 1..totalSteps) {
                delay(75L)
                swirlProgress = step / totalSteps.toFloat()
            }
            report = CoffeeDataset.generateReading(selectedTopic, intention)
            focusedZoneIndex = 0
            hasSaved = false
            stage = CoffeeStage.REPORT
        }
    }

    fun resetSession() {
        stage = CoffeeStage.PREPARATION
        swirlProgress = 0f
        report = null
        hasSaved = false
    }

    BackHandler {
        if (stage != CoffeeStage.PREPARATION) {
            resetSession()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF180C0E), DeepPurple.copy(alpha = 0.92f), DarkBackground)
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
                modifier = Modifier.testTag("coffee_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فال قهوه آنلاین و خوانش فنجان",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "شبیه‌سازی سنتی چرخاندن فنجان و کشف نقش تفاله‌ها",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                )
            }
            if (stage == CoffeeStage.REPORT) {
                IconButton(
                    onClick = ::resetSession,
                    modifier = Modifier.testTag("coffee_reset_button"),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "فنجان جدید", tint = GoldLight)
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
                CoffeeStage.PREPARATION -> {
                    // Cup visual preview ready for intention
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        CoffeeCupVisualCanvas(
                            isSwirling = false,
                            swirlProgress = 0f,
                            report = null,
                            focusedZoneIndex = -1,
                            modifier = Modifier.size(230.dp),
                        )
                    }

                    GlassMysticalCard(
                        borderColor = EspressoFoam.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "۱. انتخاب موضوع فال قهوه",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                CoffeeTopic.entries.forEach { topic ->
                                    FilterChip(
                                        selected = topic == selectedTopic,
                                        onClick = { selectedTopic = topic },
                                        label = { Text(topic.titleFa) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Gold,
                                            selectedLabelColor = DeepPurple,
                                            containerColor = SurfaceCard,
                                            labelColor = MutedLavender,
                                        ),
                                        modifier = Modifier.testTag("coffee_topic_${topic.id}"),
                                    )
                                }
                            }
                            Text(
                                text = selectedTopic.subtitleFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftPink,
                            )

                            OutlinedTextField(
                                value = intention,
                                onValueChange = { if (it.length <= 240) intention = it },
                                label = { Text("۲. نیت قلبی شما (اختیاری)") },
                                placeholder = { Text("مثلاً: وضعیت شغلی یا عاطفی من در این فصل چگونه خواهد بود؟") },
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
                                    .testTag("coffee_intention_input"),
                            )

                            GoldGradientButton(
                                text = "آماده‌سازی و چرخاندن فنجان",
                                leadingIcon = Icons.Outlined.Coffee,
                                onClick = { stage = CoffeeStage.SWIRLING },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("coffee_start_button"),
                            )
                        }
                    }
                }

                CoffeeStage.SWIRLING -> {
                    val phaseLabel = when {
                        swirlProgress < 0.38f -> "در حال نوشیدن و چرخاندن فنجان در جهت عقربه‌های ساعت..."
                        swirlProgress < 0.72f -> "برگرداندن فنجان روی نعلبکی و آرزوی نیت..."
                        else -> "خنک شدن فنجان و ته‌نشین شدن نقش تفاله‌ها..."
                    }

                    GlassMysticalCard(
                        borderColor = Gold.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        ) {
                            Text(
                                text = "مراسم فنجان قهوه",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )

                            CoffeeCupVisualCanvas(
                                isSwirling = true,
                                swirlProgress = swirlProgress,
                                report = null,
                                focusedZoneIndex = -1,
                                modifier = Modifier.size(250.dp),
                            )

                            Text(
                                text = phaseLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WhiteText,
                                textAlign = TextAlign.Center,
                            )

                            LinearProgressIndicator(
                                progress = { swirlProgress.coerceIn(0.05f, 1f) },
                                color = Gold,
                                trackColor = EspressoDark,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                            )
                        }
                    }
                }

                CoffeeStage.REPORT -> {
                    val currentReport = report
                    if (currentReport != null) {
                        // Cup Interior Reveal with Highlighted Grounds
                        GlassMysticalCard(
                            borderColor = Gold.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            ) {
                                Text(
                                    text = "نشانه‌های ظاهرشده در فنجان شما",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldLight,
                                )
                                Text(
                                    text = "موضوع: ${currentReport.topic.titleFa}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftPink,
                                )

                                CoffeeCupVisualCanvas(
                                    isSwirling = false,
                                    swirlProgress = 1f,
                                    report = currentReport,
                                    focusedZoneIndex = focusedZoneIndex,
                                    modifier = Modifier.size(252.dp),
                                )

                                // Interactive Zone Hotspot Selectors
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    currentReport.findings.forEachIndexed { idx, finding ->
                                        val active = idx == focusedZoneIndex
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (active) Gold.copy(alpha = 0.22f) else EspressoDark.copy(alpha = 0.65f))
                                                .border(
                                                    width = 1.dp,
                                                    color = if (active) Gold else GoldBorderSubtle,
                                                    shape = RoundedCornerShape(14.dp),
                                                )
                                                .clickable { focusedZoneIndex = idx }
                                                .padding(vertical = 8.dp, horizontal = 6.dp)
                                                .testTag("coffee_zone_$idx"),
                                        ) {
                                            Text(text = finding.symbol.symbolEmoji, fontSize = 20.sp)
                                            Text(
                                                text = finding.zone.titleFa,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (active) GoldLight else WhiteText,
                                            )
                                            Text(
                                                text = finding.symbol.nameFa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedLavender,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Coffee Report (Three Zones)
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { it / 4 },
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                currentReport.findings.forEachIndexed { idx, finding ->
                                    val isFocused = idx == focusedZoneIndex
                                    GlassMysticalCard(
                                        borderColor = if (isFocused) Gold else GoldBorderSubtle,
                                        onClick = { focusedZoneIndex = idx },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(text = finding.symbol.symbolEmoji, fontSize = 26.sp)
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column {
                                                        Text(
                                                            text = "${finding.zone.titleFa} • ${finding.zone.badgeFa}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = SoftPink,
                                                        )
                                                        Text(
                                                            text = finding.symbol.nameFa,
                                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = GoldLight,
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "نمای ظاهری در فنجان: ${finding.symbol.visualCueFa}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EspressoFoam,
                                            )
                                            Text(
                                                text = finding.interpretationFa,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = WhiteText,
                                            )
                                            Text(
                                                text = "افق زمانی: ${finding.zone.timeframeFa}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedLavender,
                                            )
                                        }
                                    }
                                }

                                // Final Coffee Report Summary Card
                                GlassMysticalCard(
                                    borderColor = Gold.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "گزارش نهایی فال قهوه",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GoldLight,
                                        )
                                        Text(
                                            text = currentReport.overallSummaryFa,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = WhiteText,
                                        )
                                        Text(
                                            text = currentReport.timeHorizonFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftPink,
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    GoldGradientButton(
                                        text = if (hasSaved) "ذخیره شد ✓" else "ذخیره گزارش فال",
                                        leadingIcon = Icons.Outlined.BookmarkAdd,
                                        enabled = !hasSaved,
                                        onClick = {
                                            val recordReading = buildSavableCoffeeReading(currentReport)
                                            onSaveReading(recordReading)
                                            hasSaved = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("coffee_save_button"),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            shareFortuneText(
                                                context = context,
                                                title = "گزارش فال قهوه (${currentReport.topic.titleFa})",
                                                cards = currentReport.findings.map {
                                                    "${it.zone.titleFa}: ${it.symbol.symbolEmoji} ${it.symbol.nameFa}"
                                                },
                                                summary = currentReport.overallSummaryFa,
                                            )
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("coffee_share_button"),
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = "اشتراک‌گذاری", tint = GoldLight)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("اشتراک", color = GoldLight)
                                    }
                                }

                                OutlinedButton(
                                    onClick = ::resetSession,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("coffee_new_reading_button"),
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = SoftPink, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("نیت و فنجان جدید", color = SoftPink)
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
}

private fun buildSavableCoffeeReading(report: CoffeeReadingReport): GeneratedReading {
    val category = FortuneDataset.getCategory("coffee")
    val mappedItems = report.findings.map { finding ->
        DivinationItem(
            id = finding.symbol.id,
            titleFa = "${finding.zone.titleFa}: ${finding.symbol.nameFa}",
            subtitleEn = report.topic.titleFa,
            symbolEmoji = finding.symbol.symbolEmoji,
            keywordsFa = finding.symbol.keywordsFa,
            uprightMeaningFa = finding.interpretationFa,
            loveMeaningFa = finding.symbol.loveMeaningFa,
            dailyAdviceFa = finding.interpretationFa,
            yesNoAnswerFa = finding.symbol.coreMeaningFa,
            deckCategory = "coffee",
        )
    }
    val individual = report.findings.joinToString("\n\n") { f ->
        "• ${f.zone.titleFa} — ${f.symbol.symbolEmoji} ${f.symbol.nameFa}:\n${f.interpretationFa}"
    }
    return GeneratedReading(
        category = category,
        mode = FortuneMode.AUTOMATIC,
        question = if (report.intention.isNotBlank()) "${report.topic.titleFa}: ${report.intention}" else report.topic.titleFa,
        items = mappedItems,
        positionLabels = report.findings.map { it.zone.titleFa },
        individualReadingsText = individual,
        combinedSummaryText = report.overallSummaryFa,
    )
}

@Composable
private fun CoffeeCupVisualCanvas(
    isSwirling: Boolean,
    swirlProgress: Float,
    report: CoffeeReadingReport?,
    focusedZoneIndex: Int,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "coffee_swirl")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "swirl_spin",
    )
    val smoothAngle by animateFloatAsState(
        targetValue = if (isSwirling) spinAngle else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "cup_angle",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val saucerRadius = size.minDimension * 0.46f
        val cupOuterRadius = size.minDimension * 0.36f
        val cupInnerRadius = size.minDimension * 0.305f

        // Saucer shadow + gold-rimmed porcelain saucer
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF3E2620), Color(0xFF231413)),
                center = center,
                radius = saucerRadius,
            ),
            radius = saucerRadius,
            center = center,
        )
        drawCircle(
            color = Gold.copy(alpha = 0.6f),
            radius = saucerRadius - 3.dp.toPx(),
            center = center,
            style = Stroke(width = 1.6.dp.toPx()),
        )

        // Cup handle on the right side
        val handleCenter = Offset(center.x + cupOuterRadius * 0.96f, center.y)
        drawArc(
            color = PorcelainRim,
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(handleCenter.x - 16.dp.toPx(), handleCenter.y - 18.dp.toPx()),
            size = Size(32.dp.toPx(), 36.dp.toPx()),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
        )

        // Cup porcelain rim
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PorcelainRim, Color(0xFFD8C2A8)),
                center = center,
                radius = cupOuterRadius,
            ),
            radius = cupOuterRadius,
            center = center,
        )
        drawCircle(
            color = Gold.copy(alpha = 0.78f),
            radius = cupOuterRadius - 2.dp.toPx(),
            center = center,
            style = Stroke(width = 1.8.dp.toPx()),
        )

        // Coffee interior
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EspressoDark,
                    EspressoCrema.copy(alpha = 0.92f),
                    Color(0xFFDFC7AE),
                ),
                center = center,
                radius = cupInnerRadius,
            ),
            radius = cupInnerRadius,
            center = center,
        )

        if (isSwirling) {
            rotate(degrees = smoothAngle * (1.2f - swirlProgress * 0.5f), pivot = center) {
                for (i in 0 until 22) {
                    val theta = (i * 0.45f)
                    val dist = cupInnerRadius * (0.2f + (i % 7) * 0.1f) * (1f - swirlProgress * 0.25f)
                    val x = center.x + cos(theta) * dist
                    val y = center.y + sin(theta) * dist
                    drawCircle(
                        color = EspressoDark.copy(alpha = 0.72f),
                        radius = (3f + (i % 4) * 1.5f).dp.toPx(),
                        center = Offset(x, y),
                    )
                }
                drawArc(
                    color = EspressoFoam.copy(alpha = 0.65f),
                    startAngle = 0f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(center.x - cupInnerRadius * 0.65f, center.y - cupInnerRadius * 0.65f),
                    size = Size(cupInnerRadius * 1.3f, cupInnerRadius * 1.3f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        } else if (report != null) {
            // Zone concentric guide rings inside cup
            drawCircle(
                color = Gold.copy(alpha = 0.24f),
                radius = cupInnerRadius * 0.68f,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = Gold.copy(alpha = 0.24f),
                radius = cupInnerRadius * 0.34f,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            // Draw settled ground spots + silhouette for Rim, Middle, Bottom
            val zoneOffsets = listOf(
                Offset(center.x, center.y - cupInnerRadius * 0.72f), // Rim
                Offset(center.x - cupInnerRadius * 0.44f, center.y + cupInnerRadius * 0.18f), // Middle
                Offset(center.x + cupInnerRadius * 0.08f, center.y + cupInnerRadius * 0.02f), // Bottom
            )
            report.findings.forEachIndexed { idx, finding ->
                val spot = zoneOffsets.getOrElse(idx) { center }
                val active = idx == focusedZoneIndex
                // Organic ground stain blotch
                drawCircle(
                    color = EspressoDark.copy(alpha = 0.88f),
                    radius = (if (active) 22.dp else 17.dp).toPx(),
                    center = spot,
                )
                drawSilhouetteShape(
                    silhouette = finding.symbol.silhouette,
                    spot = spot,
                    radius = if (active) 13.dp.toPx() else 10.dp.toPx(),
                    color = if (active) GoldLight else EspressoFoam,
                )
                if (active) {
                    drawCircle(
                        color = Gold,
                        radius = 24.dp.toPx(),
                        center = spot,
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }
        } else {
            // Fresh cup awaiting swirl
            drawCircle(
                color = EspressoFoam.copy(alpha = 0.38f),
                radius = cupInnerRadius * 0.55f,
                center = Offset(center.x - 6.dp.toPx(), center.y - 6.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawSilhouetteShape(
    silhouette: CoffeeSilhouette,
    spot: Offset,
    radius: Float,
    color: Color,
) {
    when (silhouette) {
        CoffeeSilhouette.SUN, CoffeeSilhouette.STAR, CoffeeSilhouette.FLOWER -> {
            drawCircle(color = color, radius = radius * 0.45f, center = spot)
            for (i in 0 until 8) {
                val angle = i * (Math.PI / 4.0)
                val end = Offset(
                    spot.x + (cos(angle) * radius).toFloat(),
                    spot.y + (sin(angle) * radius).toFloat(),
                )
                drawLine(color, spot, end, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        CoffeeSilhouette.RING, CoffeeSilhouette.COINS, CoffeeSilhouette.EYE -> {
            drawCircle(color = color, radius = radius * 0.72f, center = spot, style = Stroke(2.2.dp.toPx()))
            drawCircle(color = color, radius = radius * 0.22f, center = spot)
        }
        CoffeeSilhouette.HEART -> {
            val path = Path().apply {
                moveTo(spot.x, spot.y + radius * 0.7f)
                cubicTo(
                    spot.x - radius, spot.y + radius * 0.1f,
                    spot.x - radius * 0.8f, spot.y - radius * 0.7f,
                    spot.x, spot.y - radius * 0.25f,
                )
                cubicTo(
                    spot.x + radius * 0.8f, spot.y - radius * 0.7f,
                    spot.x + radius, spot.y + radius * 0.1f,
                    spot.x, spot.y + radius * 0.7f,
                )
                close()
            }
            drawPath(path, color = color)
        }
        CoffeeSilhouette.CRESCENT -> {
            drawCircle(color = color, radius = radius * 0.7f, center = spot)
            drawCircle(
                color = EspressoDark,
                radius = radius * 0.55f,
                center = Offset(spot.x + radius * 0.35f, spot.y - radius * 0.1f),
            )
        }
        else -> {
            // Organic geometric glyph silhouette (bird wings / key / mountain / tree)
            val path = Path().apply {
                moveTo(spot.x - radius * 0.8f, spot.y + radius * 0.4f)
                lineTo(spot.x, spot.y - radius * 0.7f)
                lineTo(spot.x + radius * 0.8f, spot.y + radius * 0.4f)
                close()
            }
            drawPath(path, color = color, style = Stroke(width = 2.2.dp.toPx()))
            drawCircle(color = color, radius = radius * 0.22f, center = spot)
        }
    }
}
