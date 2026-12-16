package com.gasdelivery.app.feature.auth.presentation.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class CapturedLiveLocation(
    val lat: Double,
    val lng: Double,
    val address: String? = null,
    val area: String? = null
)

/**
 * Shared, optional live GPS picker card wrapping [AppCard] used on both Sign In
 * and Create Account screens. Lets the user opt-in to sharing their current live
 * location to auto-fill address/area and save exact delivery coordinates.
 */
@Composable
fun OptionalLiveLocationCard(
    selectedLocation: CapturedLiveLocation?,
    enabled: Boolean,
    onLocationCaptured: (CapturedLiveLocation) -> Unit,
    onLocationCleared: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "বর্তমান লাইভ লোকেশন (Live Location)",
    subtitle: String = "দ্রুত গ্যাস ডেলিভারির জন্য আপনার বর্তমান জিপিএস ঠিকানা দিন (ঐচ্ছিক)"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLocating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }

    fun fetchLocation() {
        isLocating = true
        locationError = null
        fetchCurrentLiveLocation(
            context = context,
            onResult = { lat, lng ->
                scope.launch {
                    val (addr, area) = reverseGeocodeLocation(context, lat, lng)
                    isLocating = false
                    onLocationCaptured(
                        CapturedLiveLocation(
                            lat = lat,
                            lng = lng,
                            address = addr,
                            area = area
                        )
                    )
                }
            },
            onError = { msg ->
                isLocating = false
                locationError = msg
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLocation()
        } else {
            locationError = "Location permission denied. You can continue without it."
        }
    }

    fun triggerCapture() {
        if (!enabled || isLocating) return
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            fetchLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val hasLocation = selectedLocation != null

    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        borderColor = if (hasLocation) {
            SuccessGreen.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
        },
        onClick = if (enabled && !isLocating && !hasLocation) {
            { triggerCapture() }
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasLocation) SuccessGreen.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (hasLocation) Icons.Rounded.CheckCircle else Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = if (hasLocation) SuccessGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isLocating -> "লাইভ লোকেশন খোঁজা হচ্ছে…"
                            hasLocation -> "লাইভ লোকেশন নির্বাচিত (Selected)"
                            else -> title
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val detail = when {
                        selectedLocation != null -> buildString {
                            val label = selectedLocation.address ?: selectedLocation.area
                            if (!label.isNullOrBlank()) {
                                append(label)
                                append(" • ")
                            }
                            append("${"%.4f".format(selectedLocation.lat)}, ${"%.4f".format(selectedLocation.lng)}")
                        }
                        else -> subtitle
                    }
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasLocation && !isLocating) {
                    IconButton(
                        onClick = {
                            locationError = null
                            onLocationCleared()
                        },
                        enabled = enabled,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear location",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else if (!isLocating) {
                    Surface(
                        onClick = { triggerCapture() },
                        enabled = enabled,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(AppRadius.pill)
                    ) {
                        Text(
                            text = "নির্বাচন (Select)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = locationError != null) {
                locationError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchCurrentLiveLocation(
    context: Context,
    onResult: (Double, Double) -> Unit,
    onError: (String) -> Unit
) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    runCatching {
        client.lastLocation
            .addOnSuccessListener { last ->
                val isFresh = last != null && (System.currentTimeMillis() - last.time) < 120_000L
                if (isFresh) {
                    onResult(last!!.latitude, last.longitude)
                } else {
                    val tokenSource = CancellationTokenSource()
                    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                        .addOnSuccessListener { current ->
                            val resolved = current ?: last
                            if (resolved != null) {
                                onResult(resolved.latitude, resolved.longitude)
                            } else {
                                onError("Could not get GPS fix. Make sure Location/GPS is turned on.")
                            }
                        }
                        .addOnFailureListener {
                            if (last != null) {
                                onResult(last.latitude, last.longitude)
                            } else {
                                onError("Unable to read GPS location right now.")
                            }
                        }
                }
            }
            .addOnFailureListener {
                onError("Unable to access location service.")
            }
    }.onFailure {
        onError("Location service unavailable on this device.")
    }
}

@Suppress("DEPRECATION")
private suspend fun reverseGeocodeLocation(
    context: Context,
    lat: Double,
    lng: Double
): Pair<String?, String?> = withContext(Dispatchers.IO) {
    runCatching {
        if (!Geocoder.isPresent()) return@runCatching null to null
        val geocoder = Geocoder(context, Locale.getDefault())
        val list = geocoder.getFromLocation(lat, lng, 1)
        val first = list?.firstOrNull() ?: return@runCatching null to null
        val addressLine = first.getAddressLine(0)?.takeIf { it.isNotBlank() }
        val area = first.subLocality?.takeIf { it.isNotBlank() }
            ?: first.locality?.takeIf { it.isNotBlank() }
            ?: first.subAdminArea?.takeIf { it.isNotBlank() }
        addressLine to area
    }.getOrDefault(null to null)
}
