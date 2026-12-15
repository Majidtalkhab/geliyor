package com.example.features.tarot

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.TarotArcanaGroup
import com.example.data.local.TarotCard
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink

fun tarotArcanaAccent(arcana: TarotArcanaGroup): Color = when (arcana) {
    TarotArcanaGroup.MAJOR -> Gold
    TarotArcanaGroup.WANDS -> Color(0xFFFF8A50)
    TarotArcanaGroup.CUPS -> Color(0xFF4FC3F7)
    TarotArcanaGroup.SWORDS -> Color(0xFFB39DDB)
    TarotArcanaGroup.PENTACLES -> Color(0xFF66BB6A)
}

@Composable
fun TarotCardFlipView(
    card: TarotCard,
    isRevealed: Boolean,
    isReversed: Boolean,
    positionLabel: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "tarot_78_flip",
    )

    val accent = tarotArcanaAccent(card.arcana)
    val borderBrush = if (isRevealed) {
        Brush.linearGradient(listOf(GoldLight, accent, SoftPink))
    } else {
        Brush.linearGradient(listOf(GoldBorderSubtle, RoyalPurple))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .shadow(
                elevation = if (isRevealed) 14.dp else 6.dp,
                shape = RoundedCornerShape(18.dp),
                spotColor = if (isRevealed) accent else RoyalPurple,
            )
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, borderBrush, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        if (rotation <= 90f) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_tarot_card_back_1797145381470),
                    contentDescription = "پشت کارت تاروت",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, DeepPurple.copy(alpha = 0.58f)))
                        )
                )
                if (!positionLabel.isNullOrBlank()) {
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .background(DarkBackground.copy(alpha = 0.82f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        } else {
            TarotCardFrontVisual(
                card = card,
                isReversed = isReversed,
                positionLabel = positionLabel,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
            )
        }
    }
}

@Composable
fun TarotCardFrontVisual(
    card: TarotCard,
    isReversed: Boolean = false,
    positionLabel: String? = null,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val accent = tarotArcanaAccent(card.arcana)

    Box(
        modifier = modifier.background(DarkBackground),
    ) {
        // Authentic 1909 Rider-Waite-Smith Tarot painting loaded locally from assets/tarot
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(card.assetUri)
                .crossfade(true)
                .build(),
            contentDescription = card.titleFa,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = if (isReversed) 180f else 0f },
        )

        // Top & bottom gradient scrims for crisp Persian label readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to DarkBackground.copy(alpha = 0.52f),
                        0.22f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1.0f to DarkBackground.copy(alpha = 0.90f),
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 6.dp else 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = card.numberLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkBackground.copy(alpha = 0.72f))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
                if (isReversed) {
                    Text(
                        text = "معکوس",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftPink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC581139))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                } else if (!positionLabel.isNullOrBlank()) {
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkBackground.copy(alpha = 0.72f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkBackground.copy(alpha = 0.68f))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                Text(
                    text = card.titleFa,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!compact) {
                    Text(
                        text = card.titleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
