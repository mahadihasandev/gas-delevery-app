package com.gasdelivery.app.feature.customer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import com.gasdelivery.app.feature.customer.domain.model.ProductCategory

fun brandCylinderColor(brandName: String?): Color {
    val name = brandName.orEmpty().lowercase()
    return when {
        "bashundhara" in name -> Color(0xFFC62828)
        "omera" in name -> Color(0xFF007B83)
        "laugfs" in name -> Color(0xFFD99B00)
        "total" in name -> Color(0xFFD84315)
        "jamuna" in name -> Color(0xFF1565C0)
        "fresh" in name -> Color(0xFF2E7D32)
        "bm" in name -> Color(0xFF6A1B9A)
        else -> Color(0xFF7D441B)
    }
}

@DrawableRes
fun productImageRes(product: CatalogProduct): Int {
    val brand = product.brandName.orEmpty().lowercase()
    val name = product.name.lowercase()
    return when (product.category) {
        ProductCategory.REFILL -> when {
            "omera" in brand -> R.drawable.prod_omera_refill
            "bashundhara" in brand -> R.drawable.prod_bashundhara_refill
            "laugfs" in brand -> R.drawable.prod_cylinder_yellow
            "total" in brand -> R.drawable.prod_cylinder_red2
            "jamuna" in brand -> R.drawable.prod_cylinder_blue
            "fresh" in brand -> R.drawable.prod_omera_package
            "bm" in brand -> R.drawable.prod_cylinder_generic
            else -> R.drawable.prod_bashundhara_refill
        }
        ProductCategory.PACKAGE -> when {
            "omera" in brand -> R.drawable.prod_omera_package
            "bashundhara" in brand -> R.drawable.prod_cylinder_red2
            "jamuna" in brand -> R.drawable.prod_cylinder_blue
            else -> R.drawable.prod_cylinder_yellow
        }
        ProductCategory.ACCESSORY -> when {
            "2-burner" in name || "double" in name -> R.drawable.prod_stove_double
            "1-burner" in name || "single" in name || "stove" in name -> R.drawable.prod_stove_single
            "regulator" in name -> R.drawable.prod_regulator
            else -> R.drawable.prod_hose_pipe
        }
    }
}

/**
 * Renders the product's uploaded dashboard photo when available via Coil, falling back
 * immediately to the bundled brand/category drawable so cards never flash blank.
 */
@Composable
fun ProductPhoto(
    product: CatalogProduct,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallbackPainter = painterResource(id = productImageRes(product))
    val url = product.imageUrl?.takeIf { it.isNotBlank() }
    if (url != null) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(url)
                .crossfade(true)
                .build(),
            contentDescription = product.displayTitle,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            fallback = fallbackPainter,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = fallbackPainter,
            contentDescription = product.displayTitle,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

/**
 * Displays the real downloaded product photograph clipped cleanly inside studio cards.
 */
@Composable
fun ProductIllustration(
    product: CatalogProduct,
    modifier: Modifier = Modifier,
    size: Dp = 92.dp
) {
    val resId = productImageRes(product)
    val contentScale = if (resId == R.drawable.prod_omera_refill) {
        ContentScale.Fit
    } else {
        ContentScale.Crop
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = product.displayTitle,
        contentScale = contentScale,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(AppRadius.sm))
    )
}

@Composable
fun RealProductImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(AppRadius.md))
    )
}
