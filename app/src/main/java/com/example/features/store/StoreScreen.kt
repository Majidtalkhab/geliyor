package com.example.features.store

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.CatalogUiState
import com.example.R
import com.example.core.ui.GlassMysticalCard
import com.example.core.ui.GoldGradientButton
import com.example.core.util.formatPersianPrice
import com.example.data.model.StoreProduct
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WhiteText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    productsState: CatalogUiState<StoreProduct>,
    onRefresh: () -> Unit,
    onOpenCheckoutWeb: (url: String, title: String) -> Unit,
) {
    val categories = remember(productsState.items) {
        listOf("همه") + productsState.items.map { it.categoryName }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("همه") }
    var selectedProduct by remember { mutableStateOf<StoreProduct?>(null) }

    val filtered = remember(productsState.items, selectedCategory) {
        if (selectedCategory == "همه") productsState.items
        else productsState.items.filter { it.categoryName == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "فروشگاه مرجان کارت",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldLight,
                    )
                    Text(
                        text = if (productsState.isLiveFromApi) {
                            "متصل به فروشگاه رسمی marjancard.ir"
                        } else {
                            "ابزار حرفه‌ای فال و کلکسیون تاروت"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPink,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("store_refresh_button"),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "به‌روزرسانی محصولات", tint = GoldLight)
                }
            }
        }

        if (productsState.isLoading) {
            item {
                LinearProgressIndicator(
                    color = Gold,
                    trackColor = DeepPurple,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Gold,
                            selectedLabelColor = DeepPurple,
                            containerColor = SurfaceCard,
                            labelColor = MutedLavender,
                        ),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassMysticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                    ) {
                        Icon(Icons.Outlined.Storefront, contentDescription = null, tint = Gold, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("محصولی در این دسته موجود نیست.", color = MutedLavender)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { product ->
                ProductListCard(
                    product = product,
                    onDetails = { selectedProduct = product },
                    onBuy = { onOpenCheckoutWeb(product.checkoutUrl, product.title) },
                )
            }
        }
    }

    selectedProduct?.let { product ->
        ModalBottomSheet(
            onDismissRequest = { selectedProduct = null },
            containerColor = DeepPurple,
            contentColor = WhiteText,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldLight,
                )
                Text(
                    text = "${product.categoryName} • ${if (product.inStock) "موجود در انبار" else "ناموجود"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (product.inStock) SuccessEmerald else ErrorRose,
                )
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WhiteText,
                )
                Text(
                    text = formatPersianPrice(product.priceToman),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Gold,
                )
                GoldGradientButton(
                    text = "سفارش و پرداخت در مرجان کارت",
                    leadingIcon = Icons.Outlined.ShoppingBag,
                    onClick = {
                        selectedProduct = null
                        onOpenCheckoutWeb(product.checkoutUrl, product.title)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProductListCard(
    product: StoreProduct,
    onDetails: () -> Unit,
    onBuy: () -> Unit,
) {
    GlassMysticalCard(
        onClick = onDetails,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(DeepPurple),
            ) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_marjan_deck_1797145382279),
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = if (product.inStock) "موجود" else "ناموجود",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (product.inStock) SuccessEmerald else ErrorRose,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkBackground.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = product.categoryName,
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftPink,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WhiteText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = formatPersianPrice(product.priceToman),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Gold,
                    )
                    GoldGradientButton(
                        text = "خرید محصول",
                        leadingIcon = Icons.Outlined.ShoppingBag,
                        onClick = onBuy,
                        modifier = Modifier.width(142.dp),
                    )
                }
            }
        }
    }
}
