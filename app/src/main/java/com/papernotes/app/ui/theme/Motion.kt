package com.papernotes.app.ui.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

object Motion {
    const val INSTANT = 90
    const val FAST = 160
    const val BASE = 240
    const val SLOW = 360
    const val HERO = 520

    val EMPHASIZED = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val GENTLE = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    val SPRING = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
    val LINEAR = LinearEasing
}

/** 动效偏好：读系统动画缩放 + 应用内「减少动效」开关。 */
class MotionPrefs(var scale: Float, var reduced: Boolean) {
    fun duration(base: Int): Int =
        if (reduced || scale <= 0f) 0 else (base * scale).toInt().coerceAtLeast(1)
}

val LocalMotion = staticCompositionLocalOf<MotionPrefs> {
    error("LocalMotion is not provided")
}

@Composable
fun rememberMotionPrefs(): MotionPrefs {
    val context = LocalContext.current
    var scale by remember { mutableStateOf(readAnimatorScale(context)) }
    return remember { MotionPrefs(scale, reduced = scale <= 0f) }
}

private fun readAnimatorScale(context: Context): Float = try {
    val resolver: android.content.ContentResolver = context.contentResolver
    if (Build.VERSION.SDK_INT >= 29) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    } else {
        @Suppress("DEPRECATION")
        Settings.System.getFloat(resolver, Settings.System.ANIMATOR_DURATION_SCALE, 1f)
    }
} catch (_: Exception) {
    1f
}

/**
 * 错峰入场：元素依次滑入、旋转归零。
 * reduced 或系统关闭动画时直接落到终态。
 */
fun Modifier.paperEntrance(
    delayMs: Int,
    duration: Int = Motion.BASE,
    rise: Float = 40f,
    rotateDeg: Float = -1.5f,
    motion: MotionPrefs,
): Modifier = composed {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(delayMs) {
        if (delayMs > 0 && !motion.reduced) delay(delayMs.toLong())
        anim.animateTo(1f, tween(duration(motionSpec = motion, base = duration)))
    }
    val p = anim.value
    graphicsLayer {
        alpha = p
        translationY = (1f - p) * rise
        rotationZ = (1f - p) * rotateDeg
    }
}

private fun tween(motionSpec: MotionPrefs, base: Int) =
    tween(base.coerceAtLeast(0), easing = Motion.GENTLE)

/** 状态驱动的缩放（多选、归档等），减少动效时瞬时切换。 */
@Composable
fun paperScaleAsState(target: Float, motion: MotionPrefs): Float {
    val spec = if (motion.duration(Motion.BASE) == 0) tween(0) else Motion.SPRING
    return animateFloatAsState(target, spec).value
}
