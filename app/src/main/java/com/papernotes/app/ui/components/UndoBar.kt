package com.papernotes.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.papernotes.app.data.Note
import com.papernotes.app.ui.theme.Motion
import com.papernotes.app.ui.theme.MotionPrefs
import kotlinx.coroutines.delay

/**
 * 删除撤销条：从底部升起，5 秒倒计时环收缩，撤销后弹簧恢复。
 */
@Composable
fun UndoBar(notes: List<Note>, motion: MotionPrefs, onUndo: () -> Unit, onDismiss: () -> Unit) {
    val note = notes.first()
    val rise = remember { Animatable(0f) }
    val countdown = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        rise.animateTo(1f, tween(motion.duration(Motion.SLOW)))
        countdown.animateTo(0f, tween(5000, easing = LinearEasing))
        delay(60L)
        onDismiss()
    }

    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = rise.value
                translationY = (1f - rise.value) * 120.dp.toPx()
            }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .height(40.dp)
                .weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                if (notes.size > 1) "已删除 ${notes.size} 项笔记" else "已删除「${note.title}」",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        // 倒计时环
        val ringColor = MaterialTheme.colorScheme.primary
        androidx.compose.foundation.Canvas(Modifier.size(28.dp)) {
            val progress = 1f - countdown.value
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()),
            )
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onUndo() }
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                "撤销",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
