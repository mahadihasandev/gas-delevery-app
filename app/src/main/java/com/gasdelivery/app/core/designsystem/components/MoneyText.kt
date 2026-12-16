package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.gasdelivery.app.core.common.util.Formatters

/**
 * Displays formatted BDT currency with tabular numerals and optional smooth value animation.
 */
@Composable
fun MoneyText(
    amount: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    animateValue: Boolean = false,
    maxLines: Int = 1
) {
    val displayedAmount = if (animateValue) {
        val animated by animateFloatAsState(
            targetValue = amount.toFloat(),
            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
            label = "moneyAmountAnimation"
        )
        animated.toDouble()
    } else {
        amount
    }

    Text(
        text = Formatters.formatCurrency(displayedAmount),
        modifier = modifier,
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}
