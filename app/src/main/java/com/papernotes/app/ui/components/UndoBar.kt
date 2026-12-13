package com.papernotes.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.papernotes.app.data.Note
import com.papernotes.app.ui.theme.Motion
import com.papernotes.app.ui.theme.MotionPrefs
import com.papernotes.app.ui.theme.PaperShapes
import kotlinx.coroutines.delay

/**
 * 撤销提示：屏幕正中的纸卡，5 秒倒计时条 + 大号撤销按钮，拇指可直接够到。
 */
@Composable
fun UndoBar(notes: List<Note>, motion: MotionPrefs, onUndo: () -> Unit, onDismiss: () -> Unit) {
    val rise = remember { Animatable(0f) }
    val countdown = remember { Animatable(1f) }

    LaunchedEffect(notes) {
        rise.snapTo(0f)
        countdown.snapTo(1f)
        rise.animateTo(1f, tween(motion.duration(Motion.SLOW)))
        countdown.animateTo(0f, tween(5000, easing = LinearEasing))
        delay(60L)
        onDismiss()
    }

    Column(
        Modifier
            .graphicsLayer {
                val p = rise.value
                alpha = p
                scaleX = 0.92f + 0.08f * p
                scaleY = 0.92f + 0.08f * p
            }
            .clip(PaperShapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, PaperShapes.card)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (notes.size > 1) "已删除 ${notes.size} 篇笔记" else "已删除「${notes.first().title}」",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            "5 秒内可撤销",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(countdown.value.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Box(
            Modifier
                .padding(top = 18.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onUndo() }
                .padding(horizontal = 40.dp, vertical = 14.dp),
        ) {
            Text(
                "撤销",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
