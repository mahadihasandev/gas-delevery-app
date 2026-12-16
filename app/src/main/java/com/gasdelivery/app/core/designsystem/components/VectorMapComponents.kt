package com.gasdelivery.app.core.designsystem.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import kotlin.math.roundToInt

/**
 * OpenFreeMap Bright vector style: 100% free, zero-API-key GPU-rendered vector tiles
 * that stay razor-sharp at every zoom level and screen DPI (480 dpi / xxxhdpi).
 */
const val VECTOR_MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/bright"

@Volatile
private var mapLibreInitialized = false

fun ensureMapLibreInitialized(context: Context) {
    if (!mapLibreInitialized) {
        synchronized(VECTOR_MAP_STYLE_URL) {
            if (!mapLibreInitialized) {
                MapLibre.getInstance(context.applicationContext)
                mapLibreInitialized = true
            }
        }
    }
}

/**
 * Creates a MapLibre [MapView] bound cleanly to the enclosing Compose [LifecycleOwner]
 * and configured to stop parent scrollable containers from stealing map drag gestures.
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
fun rememberCrispVectorMapView(vararg keys: Any?): MapView {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember(*keys) {
        ensureMapLibreInitialized(context)
        MapView(context).apply {
            onCreate(null)
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        // Ensure active if already resumed when composed
        val current = lifecycleOwner.lifecycle.currentState
        if (current.isAtLeast(Lifecycle.State.STARTED)) mapView.onStart()
        if (current.isAtLeast(Lifecycle.State.RESUMED)) mapView.onResume()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    return mapView
}

/**
 * Renders a razor-sharp vector teardrop map pin at the device's exact native DPI.
 */
fun createCrispPinBitmap(
    context: Context,
    fillArgb: Int,
    sizeDp: Float = 34f
): Bitmap {
    val density = context.resources.displayMetrics.density
    val widthPx = (sizeDp * density).roundToInt().coerceAtLeast(36)
    val heightPx = (sizeDp * 1.24f * density).roundToInt().coerceAtLeast(44)
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = widthPx / 2f
    val r = widthPx * 0.42f
    val topCy = r + (2.5f * density)
    val tipY = heightPx - (2f * density)

    val pinPath = Path().apply {
        moveTo(cx, tipY)
        cubicTo(
            cx - r * 0.95f, topCy + r * 1.05f,
            cx - r, topCy + r * 0.35f,
            cx - r, topCy
        )
        arcTo(cx - r, topCy - r, cx + r, topCy + r, 180f, 180f, false)
        cubicTo(
            cx + r, topCy + r * 0.35f,
            cx + r * 0.95f, topCy + r * 1.05f,
            cx, tipY
        )
        close()
    }

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.4f * density
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillArgb
        style = Paint.Style.FILL
    }
    val innerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }

    canvas.drawPath(pinPath, fillPaint)
    canvas.drawPath(pinPath, strokePaint)
    canvas.drawCircle(cx, topCy, r * 0.38f, innerDotPaint)

    return bitmap
}

/**
 * Renders a crisp circular rider marker with white halo ring and bold initials at native DPI.
 */
fun createCrispRiderDotBitmap(
    context: Context,
    fillArgb: Int,
    label: String = "R",
    sizeDp: Float = 34f
): Bitmap {
    val density = context.resources.displayMetrics.density
    val sizePx = (sizeDp * density).roundToInt().coerceAtLeast(40)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val radius = (sizePx / 2f) - (3f * density)

    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillArgb
        style = Paint.Style.FILL
    }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 12f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    canvas.drawCircle(cx, cx, radius + (2.4f * density), outerPaint)
    canvas.drawCircle(cx, cx, radius, innerPaint)

    val initials = label.trim().take(2).uppercase().ifBlank { "R" }
    val textY = cx - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(initials, cx, textY, textPaint)

    return bitmap
}
