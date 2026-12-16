package com.gasdelivery.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared rounded-bottom top header container.
 * Uses crisp pure white (#FFFFFF) in Light Mode and clean elevated surface in Dark Mode.
 */
@Composable
fun BrandedHeaderSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    shadowElevation: Dp = 2.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDark = surfaceColor.luminance() < 0.5f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius),
        color = if (isDark) surfaceColor else Color.White,
        border = BorderStroke(0.65.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        shadowElevation = if (isDark) shadowElevation else 2.dp,
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}
