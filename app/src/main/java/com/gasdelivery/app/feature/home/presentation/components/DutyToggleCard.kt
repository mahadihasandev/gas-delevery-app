package com.gasdelivery.app.feature.home.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen

/**
 * Executive rider shift & live GPS hero card wrapping [AppCard] with animated
 * deep-navy (off duty) to emerald (on duty) gradient, pulsing GPS indicator,
 * greeting header, and one-handed shift toggle.
 */
@Composable
fun DutyToggleCard(
    isOnDuty: Boolean,
    dutyStartedAt: String?,
    isToggling: Boolean,
    onToggleDuty: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    greetingText: String? = null,
    dateText: String? = null
) {
    val startGrad by animateColorAsState(
        targetValue = if (isOnDuty) Color(0xFF0E5A36) else Color(0xFF0F2942),
        animationSpec = tween(durationMillis = 320),
        label = "dutyGradStart"
    )
    val endGrad by animateColorAsState(
        targetValue = if (isOnDuty) Color(0xFF157A4B) else Color(0xFF1C4366),
        animationSpec = tween(durationMillis = 320),
        label = "dutyGradEnd"
    )

    val pulseTransition = rememberInfiniteTransition(label = "gpsPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "gpsPulseAlpha"
    )

    val formattedTime = Formatters.formatIsoTime(dutyStartedAt)

    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        borderColor = Color.Transparent,
        onClick = if (!isToggling) {
            { onToggleDuty(!isOnDuty) }
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(startGrad, endGrad)))
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // Top greeting + live status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (!greetingText.isNullOrBlank()) {
                        Text(
                            text = greetingText,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    if (!dateText.isNullOrBlank()) {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(AppRadius.pill)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .alpha(if (isOnDuty) pulseAlpha else 1f)
                                .clip(CircleShape)
                                .background(if (isOnDuty) Color(0xFF4ADE80) else Color(0xFF94A3B8))
                        )
                        Text(
                            text = if (isOnDuty) "LIVE GPS" else "OFFLINE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Duty status row + switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(AppRadius.md))
                    .background(Color.White.copy(alpha = 0.11f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isOnDuty) Icons.Rounded.LocationOn else Icons.Rounded.LocationOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = stringResource(
                                if (isOnDuty) R.string.home_duty_on_title else R.string.home_duty_off_title
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = when {
                                isOnDuty && formattedTime != null ->
                                    stringResource(R.string.home_duty_on_subtitle, formattedTime)
                                isOnDuty ->
                                    stringResource(R.string.home_duty_on_subtitle_simple)
                                else ->
                                    stringResource(R.string.home_duty_off_subtitle)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                if (isToggling) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Switch(
                        checked = isOnDuty,
                        onCheckedChange = onToggleDuty,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF0E5A36),
                            checkedTrackColor = Color(0xFF4ADE80),
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.25f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { if (!isToggling) onToggleDuty(!isOnDuty) },
                enabled = !isToggling,
                shape = RoundedCornerShape(AppRadius.md),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOnDuty) Color.White.copy(alpha = 0.18f) else Color(0xFFE65100),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = if (isOnDuty) Icons.Rounded.LocationOff else Icons.Rounded.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(
                        if (isOnDuty) R.string.home_duty_action_end else R.string.home_duty_action_start
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
