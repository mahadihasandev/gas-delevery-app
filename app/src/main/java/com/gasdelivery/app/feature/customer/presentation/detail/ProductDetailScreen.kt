package com.gasdelivery.app.feature.customer.presentation.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppLoadingState
import com.gasdelivery.app.core.designsystem.components.ErrorState
import com.gasdelivery.app.core.designsystem.components.MoneyText
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.RatingGold
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import com.gasdelivery.app.feature.customer.domain.model.ProductCategory
import com.gasdelivery.app.feature.customer.presentation.components.ProductDetailsInfoCard
import com.gasdelivery.app.feature.customer.presentation.components.ProductPhoto
import com.gasdelivery.app.feature.customer.presentation.components.RelatedProductCard
import com.gasdelivery.app.feature.customer.presentation.components.productImageRes

@Composable
fun ProductDetailScreen(
    productId: Long,
    appContainer: AppContainer,
    onNavigateBack: () -> Unit,
    onOpenCart: () -> Unit,
    onProductClick: (Long) -> Unit,
    onAddedSnackbar: (String) -> Unit
) {
    val cartState by appContainer.cartManager.state.collectAsStateWithLifecycle()

    val initialBundle = remember(productId) {
        appContainer.customerRepository.getCachedProductDetail(productId)
    }
    var isLoading by remember(productId) { mutableStateOf(initialBundle == null) }
    var error by remember(productId) { mutableStateOf<UiText?>(null) }
    var product by remember(productId) { mutableStateOf(initialBundle?.product) }
    var relatedProducts by remember(productId) {
        mutableStateOf(initialBundle?.relatedProducts.orEmpty())
    }
    var isFavorite by remember(productId) { mutableStateOf(false) }
    var quantityToAdd by remember(productId) { mutableIntStateOf(1) }
    var reloadTick by remember(productId) { mutableIntStateOf(0) }

    LaunchedEffect(productId, reloadTick) {
        if (product != null && reloadTick == 0) return@LaunchedEffect
        isLoading = true
        error = null
        when (val res = appContainer.customerRepository.getProductDetail(productId)) {
            is AppResult.Success -> {
                product = res.data.product
                relatedProducts = res.data.relatedProducts
                isLoading = false
            }
            is AppResult.Error -> {
                error = res.error.toUiText()
                isLoading = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = Triple(isLoading, error, product),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "product_detail_state"
        ) { (loading, err, currentProduct) ->
            when {
                loading -> {
                    AppLoadingState(
                        message = "Loading product details…",
                        subtitle = "Checking today's live LPG rate"
                    )
                }
                err != null || currentProduct == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        Box(modifier = Modifier.padding(AppSpacing.md)) {
                            FloatingCircleButton(onClick = onNavigateBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                            }
                        }
                        ErrorState(
                            message = err?.asString() ?: stringResource(R.string.error_generic),
                            actionLabel = stringResource(R.string.retry),
                            onRetry = { reloadTick++ }
                        )
                    }
                }
                else -> {
                    val inCartQty = cartState.quantityOf(currentProduct.id)
                    val favScale by animateFloatAsState(
                        targetValue = if (isFavorite) 1.2f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "detail_fav_scale"
                    )

                    Box(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = if (cartState.isEmpty) 112.dp else 168.dp),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
                        ) {
                            // 1. Full-bleed edge-to-edge hero product photo
                            item(key = "hero_image") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(320.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    ProductPhoto(
                                        product = currentProduct,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Top subtle gradient so buttons are always legible
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(104.dp)
                                            .align(Alignment.TopCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent)
                                                )
                                            )
                                    )

                                    // Bottom subtle gradient for weight badge
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(72.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.32f))
                                                )
                                            )
                                    )

                                    // Floating top actions
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .statusBarsPadding()
                                            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FloatingCircleButton(onClick = onNavigateBack) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = stringResource(R.string.back),
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FloatingCircleButton(onClick = { isFavorite = !isFavorite }) {
                                                Icon(
                                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                    contentDescription = "Favorite",
                                                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.scale(favScale)
                                                )
                                            }
                                            FloatingCircleButton(onClick = onOpenCart) {
                                                if (cartState.totalItemCount > 0) {
                                                    BadgedBox(badge = { Badge { Text(cartState.totalItemCount.toString()) } }) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.ShoppingCart,
                                                            contentDescription = stringResource(R.string.nav_cart),
                                                            tint = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.ShoppingCart,
                                                        contentDescription = stringResource(R.string.nav_cart),
                                                        tint = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Weight & category pill bottom-left
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(AppSpacing.md),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        currentProduct.sizeKg?.let { kg ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                                shape = RoundedCornerShape(AppRadius.pill)
                                            ) {
                                                Text(
                                                    text = Formatters.formatWeightKg(kg),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(AppRadius.pill)
                                        ) {
                                            Text(
                                                text = when (currentProduct.category) {
                                                    ProductCategory.REFILL -> stringResource(R.string.shop_category_refills)
                                                    ProductCategory.PACKAGE -> stringResource(R.string.shop_category_packages)
                                                    ProductCategory.ACCESSORY -> stringResource(R.string.shop_category_accessories)
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Brand, Title, Rating & Today's Live Price
                            item(key = "title_price") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = AppSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    currentProduct.brandName?.let { brand ->
                                        Text(
                                            text = brand.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Text(
                                        text = currentProduct.displayTitle,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = RatingGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "4.9 • Authentic Sealed LPG",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (inCartQty > 0) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(AppRadius.pill)
                                            ) {
                                                Text(
                                                    text = "$inCartQty in cart",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MoneyText(
                                            amount = currentProduct.price,
                                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(AppRadius.pill)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.product_detail_live_price),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Dedicated Product Details Info Card (wraps AppCard)
                            item(key = "details_card") {
                                ProductDetailsInfoCard(
                                    product = currentProduct,
                                    modifier = Modifier.padding(horizontal = AppSpacing.md)
                                )
                            }

                            // 4. Related Products Carousel
                            if (relatedProducts.isNotEmpty()) {
                                item(key = "related_heading") {
                                    Text(
                                        text = stringResource(R.string.product_detail_related),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = AppSpacing.md)
                                    )
                                }
                                item(key = "related_row") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = AppSpacing.md),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(relatedProducts, key = { "rel_${it.id}" }) { related ->
                                            RelatedProductCard(
                                                product = related,
                                                onClick = { onProductClick(related.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Sticky bottom action bar (includes prominent View Cart bar when cart has items)
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            tonalElevation = 0.dp
                        ) {
                            Column(modifier = Modifier.navigationBarsPadding()) {
                                HorizontalDivider(
                                    thickness = 0.6.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )

                                AnimatedVisibility(visible = !cartState.isEmpty) {
                                    Surface(
                                        onClick = onOpenCart,
                                        color = MaterialTheme.colorScheme.secondary,
                                        shape = RoundedCornerShape(AppRadius.md),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                start = AppSpacing.md,
                                                end = AppSpacing.md,
                                                top = AppSpacing.sm
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ShoppingCart,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "View Cart • ${cartState.totalItemCount} ${if (cartState.totalItemCount == 1) "item" else "items"}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            Text(
                                                text = "${Formatters.formatCurrency(cartState.total)} →",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                                ) {
                                    // Quantity selector pill
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(AppRadius.pill)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .clickable { if (quantityToAdd > 1) quantityToAdd-- },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Remove,
                                                    contentDescription = "Decrease quantity",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = quantityToAdd.toString(),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary)
                                                    .clickable { if (quantityToAdd < 20) quantityToAdd++ },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Increase quantity",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Add to Cart CTA
                                    val linePrice = Formatters.formatCurrency(currentProduct.price * quantityToAdd)
                                    val addedMsg = stringResource(
                                        R.string.product_detail_added_snackbar,
                                        quantityToAdd,
                                        currentProduct.displayTitle
                                    )
                                    AppButton(
                                        text = stringResource(R.string.product_detail_add_to_cart, linePrice),
                                        leadingIcon = Icons.Rounded.ShoppingBag,
                                        onClick = {
                                            repeat(quantityToAdd) {
                                                appContainer.cartManager.addProduct(currentProduct)
                                            }
                                            onAddedSnackbar(addedMsg)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCircleButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 0.5.dp,
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
