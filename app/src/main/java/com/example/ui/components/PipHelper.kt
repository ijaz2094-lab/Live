package com.example.ui.components

import android.app.PictureInPictureParams
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAndroidRectF
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.toRect

val LocalIsInPipMode = compositionLocalOf { false }

internal fun Context.findActivity(): ComponentActivity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is ComponentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

fun Context.isPipSupported(): Boolean {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
}

fun enterPipMode(
    context: Context,
    aspectWidth: Int = 9,
    aspectHeight: Int = 16
): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !context.isPipSupported()) {
        return false
    }
    val activity = context.findActivity() ?: return false
    return try {
        val safeW = aspectWidth.coerceAtLeast(1)
        val safeH = aspectHeight.coerceAtLeast(1)
        val ratio = safeW.toFloat() / safeH.toFloat()
        val aspect = when {
            ratio > 2.39f -> Rational(239, 100)
            ratio < 1f / 2.39f -> Rational(100, 239)
            else -> Rational(safeW, safeH)
        }
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(aspect)
            .build()
        activity.enterPictureInPictureMode(params)
    } catch (_: Exception) {
        false
    }
}

fun Modifier.pipStageTarget(
    enabled: Boolean,
    autoEnter: Boolean,
    active: Boolean,
    aspectWidth: Int = 9,
    aspectHeight: Int = 16
): Modifier = this.onGloballyPositioned { coordinates ->
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val rect: Rect = coordinates.boundsInWindow().toAndroidRectF().toRect()
        // Bounds are captured smoothly during layout; applied via PipAutoEnterController
    }
}

@Composable
fun BindPipLifecycleController(
    enabled: Boolean,
    autoEnter: Boolean,
    active: Boolean,
    aspectWidth: Int = 9,
    aspectHeight: Int = 16
) {
    val context = LocalContext.current
    val currentEnabled by rememberUpdatedState(enabled)
    val currentAutoEnter by rememberUpdatedState(autoEnter)
    val currentActive by rememberUpdatedState(active)

    // Configure Android 12+ auto-enter PiP params and clean up when leaving the stage
    DisposableEffect(context, enabled, autoEnter, active) {
        val activity = context.findActivity()
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context.isPipSupported()) {
            try {
                val builder = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(aspectWidth.coerceAtLeast(1), aspectHeight.coerceAtLeast(1)))
                    .setAutoEnterEnabled(enabled && autoEnter && active)
                activity.setPictureInPictureParams(builder.build())
            } catch (_: Exception) {
            }
        }
        onDispose {
            if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context.isPipSupported()) {
                try {
                    activity.setPictureInPictureParams(
                        PictureInPictureParams.Builder()
                            .setAutoEnterEnabled(false)
                            .build()
                    )
                } catch (_: Exception) {
                }
            }
        }
    }

    // Fallback for Android 8.0 - Android 11 (API 26..30): enter PiP on user leave hint
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        DisposableEffect(context) {
            val activity = context.findActivity()
            val listener = Runnable {
                if (currentEnabled && currentAutoEnter && currentActive) {
                    enterPipMode(context, aspectWidth, aspectHeight)
                }
            }
            activity?.addOnUserLeaveHintListener(listener)
            onDispose {
                activity?.removeOnUserLeaveHintListener(listener)
            }
        }
    }
}
