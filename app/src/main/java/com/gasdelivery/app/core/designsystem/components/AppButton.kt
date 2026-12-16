package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenBorderDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenBorderLight
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContainerDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContainerLight
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContentDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContentLight
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.RejectRedBorderDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedBorderLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedContainerDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedContainerLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedContentDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedContentLight

enum class AppButtonVariant {
    Primary,
    Secondary,
    Success,
    Danger,
    Outlined
}

/**
 * Reusable action button with built-in loading indicator, subtle press-scale animation,
 * and large one-handed touch target sizing.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillWidth: Boolean = true,
    leadingIcon: ImageVector? = null,
    variant: AppButtonVariant = AppButtonVariant.Primary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val effectiveEnabled = enabled && !isLoading
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && effectiveEnabled) 0.97f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "buttonPressScale"
    )

    val sizeModifier = (if (fillWidth) modifier.fillMaxWidth() else modifier)
        .heightIn(min = 50.dp)
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
    val contentPadding = PaddingValues(horizontal = AppSpacing.md, vertical = AppSpacing.sm)

    when (variant) {
        AppButtonVariant.Primary -> Button(
            onClick = onClick,
            modifier = sizeModifier,
            enabled = effectiveEnabled,
            shape = MaterialTheme.shapes.medium,
            contentPadding = contentPadding,
            interactionSource = interactionSource
        ) {
            ButtonInnerContent(text = text, isLoading = isLoading, leadingIcon = leadingIcon)
        }

        AppButtonVariant.Secondary -> Button(
            onClick = onClick,
            modifier = sizeModifier,
            enabled = effectiveEnabled,
            shape = MaterialTheme.shapes.medium,
            contentPadding = contentPadding,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            interactionSource = interactionSource
        ) {
            ButtonInnerContent(text = text, isLoading = isLoading, leadingIcon = leadingIcon)
        }

        AppButtonVariant.Success -> {
            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val container = if (isDark) AcceptGreenContainerDark else AcceptGreenContainerLight
            val content = if (isDark) AcceptGreenContentDark else AcceptGreenContentLight
            val border = if (isDark) AcceptGreenBorderDark.copy(alpha = 0.5f) else AcceptGreenBorderLight
            Button(
                onClick = onClick,
                modifier = sizeModifier,
                enabled = effectiveEnabled,
                shape = MaterialTheme.shapes.medium,
                contentPadding = contentPadding,
                border = BorderStroke(1.dp, border),
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = content,
                    disabledContainerColor = container.copy(alpha = 0.45f),
                    disabledContentColor = content.copy(alpha = 0.45f)
                ),
                interactionSource = interactionSource
            ) {
                ButtonInnerContent(text = text, isLoading = isLoading, leadingIcon = leadingIcon)
            }
        }

        AppButtonVariant.Danger -> {
            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val container = if (isDark) RejectRedContainerDark else RejectRedContainerLight
            val content = if (isDark) RejectRedContentDark else RejectRedContentLight
            val border = if (isDark) RejectRedBorderDark.copy(alpha = 0.5f) else RejectRedBorderLight
            Button(
                onClick = onClick,
                modifier = sizeModifier,
                enabled = effectiveEnabled,
                shape = MaterialTheme.shapes.medium,
                contentPadding = contentPadding,
                border = BorderStroke(1.dp, border),
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = content,
                    disabledContainerColor = container.copy(alpha = 0.45f),
                    disabledContentColor = content.copy(alpha = 0.45f)
                ),
                interactionSource = interactionSource
            ) {
                ButtonInnerContent(text = text, isLoading = isLoading, leadingIcon = leadingIcon)
            }
        }

        AppButtonVariant.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = sizeModifier,
            enabled = effectiveEnabled,
            shape = MaterialTheme.shapes.medium,
            contentPadding = contentPadding,
            interactionSource = interactionSource
        ) {
            ButtonInnerContent(text = text, isLoading = isLoading, leadingIcon = leadingIcon)
        }
    }
}

@Composable
private fun ButtonInnerContent(
    text: String,
    isLoading: Boolean,
    leadingIcon: ImageVector?
) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp
        )
        Spacer(modifier = Modifier.width(AppSpacing.xs))
    } else if (leadingIcon != null) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(AppSpacing.xs))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge)
}
