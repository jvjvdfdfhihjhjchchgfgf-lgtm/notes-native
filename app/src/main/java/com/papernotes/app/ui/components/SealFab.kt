package com.papernotes.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.papernotes.app.ui.theme.Dimens
import com.papernotes.app.ui.theme.Motion
import com.papernotes.app.ui.theme.MotionPrefs

/** 朱砂印章 FAB：按下旋转 45°，三枚纸片标签弹簧错峰展开。 */
@Composable
fun SealFab(onClick: () -> Unit, motion: MotionPrefs) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val rotation by animateFloatAsState(
        targetValue = if (pressed) 45f else 0f,
        animationSpec = if (motion.duration(Motion.SLOW) == 0) spring(0f) else spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMediumLow,
        ),
    )
    val petals = remember { Animatable(0f) }
    LaunchedEffect(pressed) {
        if (pressed) {
            petals.snapTo(0f)
            repeat(3) { i ->
                petals.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
            }
        } else {
            petals.animateTo(0f, spring(dampingRatio = 0.8f))
        }
    }

    Box(Modifier.size(Dimens.fabSize), contentAlignment = Alignment.Center) {
        // 三枚纸片花瓣（120° 分布）
        repeat(3) { i ->
            val angle = i * 120f
            Box(
                Modifier
                    .size(10.dp)
                    .clip(com.papernotes.app.ui.theme.PaperShapes.chip)
                    .background(Color(0xFFB0432B).copy(alpha = 0.85f))
                    .graphicsLayer {
                        rotationZ = angle
                        translationX = 26.dp.toPx() * petals.value
                        translationY = 26.dp.toPx() * petals.value
                        scaleX = petals.value
                        scaleY = petals.value
                        alpha = petals.value
                    },
            )
        }
        // 印章本体
        Box(
            Modifier
                .size(Dimens.fabSize)
                .clip(com.papernotes.app.ui.theme.PaperShapes.pill)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFB0432B), Color(0xFF8E3222)),
                    ),
                )
                .clickable(interactionSource = interactionSource, indication = null) { onClick() }
                .graphicsLayer { rotationZ = rotation },
            contentAlignment = Alignment.Center,
        ) {
            SealMark()
        }
    }
}

/** 印章纹样：朱砂方框 + 内点四枚，像印泥落点。 */
@Composable
fun SealMark() {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f) }
    androidx.compose.foundation.Canvas(Modifier.size(28.dp)) {
        val s = size.minDimension
        val p = anim.value
        drawRoundRect(
            color = Color.White.copy(alpha = p),
            topLeft = androidx.compose.ui.geometry.Offset(s * 0.12f, s * 0.12f),
            size = androidx.compose.ui.geometry.Size(s * 0.76f, s * 0.76f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.16f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = s * 0.06f),
        )
        // 内点四枚，像印泥落点
        repeat(2) { r ->
            repeat(2) { c ->
                drawCircle(
                    color = Color.White.copy(alpha = p * 0.9f),
                    radius = s * 0.07f,
                    center = androidx.compose.ui.geometry.Offset(
                        s * (0.32f + c * 0.36f),
                        s * (0.32f + r * 0.36f),
                    ),
                )
            }
        }
    }
}
