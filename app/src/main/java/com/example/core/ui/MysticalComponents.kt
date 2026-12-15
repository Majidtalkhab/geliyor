package com.example.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.DivinationItem
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText
import kotlin.math.cos
import kotlin.math.sin

private data class StarParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phase: Float,
    val isGold: Boolean,
)

private val StarField = listOf(
    StarParticle(0.12f, 0.08f, 1.8f, 0.0f, true),
    StarParticle(0.32f, 0.14f, 1.2f, 1.1f, false),
    StarParticle(0.55f, 0.06f, 2.0f, 2.2f, true),
    StarParticle(0.78f, 0.12f, 1.5f, 3.0f, true),
    StarParticle(0.89f, 0.24f, 1.3f, 0.7f, false),
    StarParticle(0.18f, 0.34f, 1.6f, 1.9f, true),
    StarParticle(0.45f, 0.28f, 1.1f, 2.6f, false),
    StarParticle(0.70f, 0.42f, 1.9f, 0.4f, true),
    StarParticle(0.08f, 0.58f, 1.4f, 2.1f, false),
    StarParticle(0.85f, 0.62f, 1.7f, 1.3f, true),
    StarParticle(0.28f, 0.74f, 1.5f, 2.8f, true),
    StarParticle(0.62f, 0.80f, 1.2f, 0.9f, false),
    StarParticle(0.92f, 0.86f, 1.8f, 1.6f, true),
    StarParticle(0.14f, 0.90f, 1.3f, 2.4f, false),
)

@Composable
fun MysticalBackground(
    modifier: Modifier = Modifier,
    animateStars: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cosmic_stars")
    val drift by if (animateStars) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "star_phase",
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBackground, DeepPurple, Color(0xFF1A0930), DarkBackground),
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle radial royal purple aura at top center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(RoyalPurple.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                    radius = size.width * 0.75f,
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.5f, size.height * 0.14f),
            )

            StarField.forEach { star ->
                val pulse = 0.35f + 0.55f * ((sin(drift + star.phase) + 1f) * 0.5f)
                val dx = cos(drift + star.phase) * 4.dp.toPx()
                val dy = sin(drift + star.phase) * 5.dp.toPx()
                val color = if (star.isGold) GoldLight else SoftPink
                drawCircle(
                    color = color.copy(alpha = pulse),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(
                        x = size.width * star.xFraction + dx,
                        y = size.height * star.yFraction + dy,
                    ),
                )
            }
        }
        content()
    }
}

const val GELIYOR_OFFICIAL_LOGO_URL = "https://geliyor.ir/wp-content/uploads/logo.webp"

/**
 * GeliYor brand emblem component.
 * Loads the official logo directly from https://geliyor.ir/wp-content/uploads/logo.webp
 * with bundled fallback if offline.
 */
@Composable
fun GeliYorLogo(
    size: Dp = 72.dp,
    showGlowRing: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val fallbackPainter = painterResource(id = R.drawable.img_geliyor_logo_1797145381792)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .then(
                if (showGlowRing) {
                    Modifier
                        .shadow(16.dp, CircleShape, ambientColor = Gold, spotColor = RoyalPurple)
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(GoldLight, GoldDark, SoftPink)),
                            shape = CircleShape,
                        )
                } else Modifier
            )
            .clip(CircleShape)
            .background(Color.White),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(GELIYOR_OFFICIAL_LOGO_URL)
                .crossfade(true)
                .build(),
            placeholder = fallbackPainter,
            error = fallbackPainter,
            fallback = fallbackPainter,
            contentDescription = "لوگوی رسمی گلیور",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding((size.value * 0.08f).dp),
        )
    }
}

@Composable
fun GlassMysticalCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = GoldBorderSubtle,
    containerColor: Color = GlassSurface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Gold.copy(alpha = 0.25f)),
                            onClick = onClick,
                        )
                } else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun GoldGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = DeepPurple,
            disabledContainerColor = SurfaceCard,
            disabledContentColor = MutedLavender,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .height(52.dp)
            .shadow(if (enabled) 12.dp else 0.dp, RoundedCornerShape(16.dp), spotColor = Gold),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (enabled) {
                        Brush.horizontalGradient(listOf(GoldDark, Gold, GoldLight))
                    } else {
                        Brush.horizontalGradient(listOf(SurfaceCard, SurfaceCard))
                    }
                )
                .padding(horizontal = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (enabled) DeepPurple else MutedLavender,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (enabled) DeepPurple else MutedLavender,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun FlippableTarotCard(
    item: DivinationItem?,
    isRevealed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    positionLabel: String? = null,
    isHighlighted: Boolean = false,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "tarot_card_flip",
    )

    val borderBrush = if (isHighlighted || isRevealed) {
        Brush.linearGradient(listOf(GoldLight, Gold, SoftPink))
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
                elevation = if (isHighlighted || isRevealed) 14.dp else 6.dp,
                shape = RoundedCornerShape(18.dp),
                spotColor = if (isHighlighted || isRevealed) Gold else RoyalPurple,
            )
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, borderBrush, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        if (rotation <= 90f) {
            // Card Back
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_tarot_card_back_1797145381470),
                    contentDescription = "پشت کارت تاروت گلیور",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, DeepPurple.copy(alpha = 0.55f))
                            )
                        )
                )
                if (!positionLabel.isNullOrBlank()) {
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                            .background(DarkBackground.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        } else {
            // Card Front (mirror rotationY by 180 so text reads properly!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF2B124C), DeepPurple, DarkBackground)
                        )
                    ),
            ) {
                val uri = item?.imageUri
                if (!uri.isNullOrBlank()) {
                    val ctx = LocalContext.current
                    AsyncImage(
                        model = ImageRequest.Builder(ctx).data(uri).crossfade(true).build(),
                        contentDescription = item.titleFa,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to DarkBackground.copy(alpha = 0.45f),
                                    0.35f to Color.Transparent,
                                    0.7f to Color.Transparent,
                                    1.0f to DarkBackground.copy(alpha = 0.90f),
                                )
                            )
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                ) {
                    if (!positionLabel.isNullOrBlank()) {
                        Text(
                            text = positionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftPink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .background(DarkBackground.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    if (uri.isNullOrBlank()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Gold.copy(alpha = 0.14f))
                                .border(1.dp, Gold.copy(alpha = 0.55f), CircleShape),
                        ) {
                            Text(
                                text = item?.symbolEmoji ?: "✨",
                                fontSize = 28.sp,
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (!uri.isNullOrBlank()) DarkBackground.copy(alpha = 0.72f) else Color.Transparent,
                                RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = item?.titleFa ?: "کارت گلیور",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item?.keywordsFa?.take(2)?.joinToString(" • ") ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedLavender,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

enum class MainNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    FORTUNES("fortunes", R.string.nav_fortunes, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_fortunes"),
    COURSES("courses", R.string.nav_courses, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "tab_courses"),
    STORE("store", R.string.nav_store, Icons.Filled.Storefront, Icons.Outlined.Storefront, "tab_store"),
    ACCOUNT("account", R.string.nav_account, Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle, "tab_account"),
}

@Composable
fun GeliYorBottomBar(
    currentRoute: String?,
    onSelectTab: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xF0170A29),
        border = BorderStroke(1.dp, GoldBorderSubtle),
        tonalElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainNavTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val tintColor by animateColorAsState(
                    targetValue = if (selected) Gold else MutedLavender.copy(alpha = 0.78f),
                    label = "nav_tint",
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) Gold.copy(alpha = 0.16f) else Color.Transparent,
                    label = "nav_bg",
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(pillBg)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 6.dp)
                        .testTag(tab.testTag),
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = androidx.compose.ui.res.stringResource(tab.labelRes),
                        tint = tintColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = androidx.compose.ui.res.stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = tintColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
