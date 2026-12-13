package com.example.features.tools

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.AbjadCalculator
import com.example.core.util.toPersianDigits
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AbjadCalculatorScreen(
    onBack: () -> Unit,
) {
    var pairMode by remember { mutableStateOf(false) }
    var primaryName by remember { mutableStateOf("گلیور") }
    var secondaryName by remember { mutableStateOf("") }

    val singleResult = remember(primaryName) { AbjadCalculator.calculate(primaryName) }
    val pairResult = remember(primaryName, secondaryName, pairMode) {
        if (pairMode) AbjadCalculator.calculatePair(primaryName, secondaryName) else null
    }

    val quickSamples = remember { listOf("گلیور", "مریم", "علی", "امید", "عشق") }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("abjad_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "محاسبه‌گر عدد ابجد",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "محاسبه ابجد کبیر، صغیر، ریشه عددی و عنصر وجودی",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Mode Switch: Single Name vs Two Names / Name + Mother Name
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !pairMode,
                    onClick = { pairMode = false },
                    label = { Text("محاسبه یک نام / عبارت") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = com.example.ui.theme.DeepPurple,
                        containerColor = SurfaceCard,
                        labelColor = MutedLavender,
                    ),
                )
                FilterChip(
                    selected = pairMode,
                    onClick = { pairMode = true },
                    label = { Text("ابجد جفت (دو نام / نام مادر)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = com.example.ui.theme.DeepPurple,
                        containerColor = SurfaceCard,
                        labelColor = MutedLavender,
                    ),
                )
            }

            // Input Card
            GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = primaryName,
                        onValueChange = { primaryName = it },
                        label = { Text(if (pairMode) "نام اول" else "نام یا عبارت فارسی") },
                        placeholder = { Text("مثلاً: سارا یا گلیور") },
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
                            .testTag("abjad_primary_input"),
                    )

                    if (pairMode) {
                        OutlinedTextField(
                            value = secondaryName,
                            onValueChange = { secondaryName = it },
                            label = { Text("نام دوم (یا نام مادر)") },
                            placeholder = { Text("مثلاً: فاطمه یا امیر") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SoftPink,
                                unfocusedBorderColor = GoldBorderSubtle,
                                focusedTextColor = WhiteText,
                                unfocusedTextColor = WhiteText,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("abjad_secondary_input"),
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickSamples) { sample ->
                            FilterChip(
                                selected = primaryName == sample,
                                onClick = { primaryName = sample },
                                label = { Text(sample) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPurple,
                                    selectedLabelColor = GoldLight,
                                    containerColor = SurfaceCard,
                                    labelColor = MutedLavender,
                                ),
                            )
                        }
                    }
                }
            }

            // Primary Result Card
            GlassMysticalCard(
                borderColor = Gold.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "عدد ابجد کبیر",
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftPink,
                            )
                            Text(
                                text = singleResult.abjadKabir.toPersianDigits(),
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AbjadStatMiniBadge(
                                label = "ابجد صغیر",
                                value = singleResult.abjadSaghir.toPersianDigits(),
                            )
                            AbjadStatMiniBadge(
                                label = "ریشه عددی",
                                value = singleResult.digitalRoot.toPersianDigits(),
                            )
                        }
                    }

                    // Element & Planet Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalPurple.copy(alpha = 0.42f))
                            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = singleResult.element.symbolEmoji,
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "عنصر: ${singleResult.element.titleFa} (${singleResult.element.natureFa})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                            Text(
                                text = "کوکب هم‌راستا: ${singleResult.element.planetFa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftPink,
                            )
                        }
                    }

                    Text(
                        text = singleResult.interpretationFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhiteText,
                    )

                    if (singleResult.abjadKabir > 0) {
                        Text(
                            text = "ویژگی طبع: ${singleResult.element.adviceFa}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender,
                        )
                    }

                    // Letter breakdown chips
                    if (singleResult.letters.isNotEmpty()) {
                        Text(
                            text = "تفکیک حروف:",
                            style = MaterialTheme.typography.labelMedium,
                            color = Gold,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            singleResult.letters.forEach { entry ->
                                Text(
                                    text = "${entry.letter} = ${entry.value.toPersianDigits()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WhiteText,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceCard)
                                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Pair Compatibility Card if pairMode is active
            if (pairResult != null) {
                GlassMysticalCard(
                    borderColor = SoftPink.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = SoftPink)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تحلیل ابجد جفت (${pairResult.combinedTotal.toPersianDigits()})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldLight,
                            )
                        }
                        Text(
                            text = pairResult.compatibilityTitleFa,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftPink,
                        )
                        Text(
                            text = pairResult.compatibilityDescriptionFa,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhiteText,
                        )
                        Text(
                            text = "طبع ترکیبی: ${pairResult.combinedElement.symbolEmoji} ${pairResult.combinedElement.titleFa} (${pairResult.combinedElement.natureFa})",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldLight,
                        )
                    }
                }
            }

            // Clear CTA to reset or focus
            if (primaryName.isNotBlank() || secondaryName.isNotBlank()) {
                GoldGradientButton(
                    text = "پاک کردن و محاسبه جدید",
                    leadingIcon = Icons.Outlined.Calculate,
                    onClick = {
                        primaryName = ""
                        secondaryName = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AbjadStatMiniBadge(
    label: String,
    value: String,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
                textAlign = TextAlign.Center,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedLavender,
            )
        }
    }
}
