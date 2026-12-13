package com.papernotes.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.papernotes.app.ui.AppState
import com.papernotes.app.ui.theme.Dimens
import com.papernotes.app.ui.theme.LocalMotion
import com.papernotes.app.ui.theme.Motion
import com.papernotes.app.ui.theme.MotionPrefs
import com.papernotes.app.ui.theme.PaperShapes
import kotlinx.coroutines.delay

/**
 * 编辑器：纸面输入框 + 置顶/归档胶囊 + 保存印章（路径绘制对勾 + 印章弹跳 + 触感）。
 */
@Composable
fun EditorScreen(
    state: AppState,
    noteId: Long?,
    onBack: () -> Unit,
) {
    val motion = LocalMotion.current
    val haptic = LocalHapticFeedback.current
    val existing = noteId?.let { state.noteById(it) }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var body by remember { mutableStateOf(existing?.body ?: "") }
    var pinned by remember { mutableStateOf(existing?.pinned ?: false) }
    var archived by remember { mutableStateOf(existing?.archived ?: false) }
    var saved by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().padding(horizontal = Dimens.screenPadding),
    ) {
        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BackButton(onBack, motion)
            Text(
                if (existing == null) "新笔记" else "编辑",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Capsule(
                text = if (pinned) "已置顶" else "置顶",
                active = pinned,
                activeColor = MaterialTheme.colorScheme.tertiary,
                onClick = { pinned = !pinned },
                modifier = Modifier.weight(1f),
            )
            Capsule(
                text = if (archived) "已归档" else "归档",
                active = archived,
                activeColor = MaterialTheme.colorScheme.primary,
                onClick = { archived = !archived },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; saved = false },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("标题", style = MaterialTheme.typography.titleMedium) },
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineMedium,
            colors = paperFieldColors(),
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = body,
            onValueChange = { body = it; saved = false },
            modifier = Modifier.fillMaxWidth().height(240.dp),
            placeholder = { Text("写点什么…", style = MaterialTheme.typography.bodyLarge) },
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = paperFieldColors(),
        )
        Spacer(Modifier.weight(1f))
        SaveSeal(
            saved = saved,
            enabled = title.isNotBlank() || body.isNotBlank(),
            motion = motion,
            onSave = {
                saved = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onComplete = {
                state.saveNote(title, body, pinned, archived, noteId)
            },
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Capsule(
    text: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(if (active) 1f else 0.98f, spring(dampingRatio = 0.7f))
    Row(
        modifier
            .clip(PaperShapes.pill)
            .background(if (active) activeColor.copy(alpha = 0.16f) else Color.Transparent)
            .border(
                1.dp,
                if (active) activeColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
                PaperShapes.pill,
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(8.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(PaperShapes.chip)
                .background(if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant),
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SaveSeal(
    saved: Boolean,
    enabled: Boolean,
    motion: MotionPrefs,
    onSave: () -> Unit,
    onComplete: () -> Unit,
) {
    val checkProgress = remember { Animatable(0f) }
    val stampScale = remember { Animatable(1f) }
    val savedLabel = remember { Animatable(0f) }
    LaunchedEffect(saved) {
        if (saved) {
            checkProgress.animateTo(1f, tween(motion.duration(Motion.SLOW), easing = LinearEasing))
            stampScale.animateTo(1.35f, tween(motion.duration(Motion.FAST)))
            stampScale.animateTo(1f, spring(dampingRatio = 0.55f))
            savedLabel.animateTo(1f, tween(motion.duration(Motion.BASE)))
            delay(motion.duration(Motion.HERO).toLong())
            onComplete()
        } else {
            checkProgress.snapTo(0f)
            stampScale.snapTo(1f)
            savedLabel.snapTo(0f)
        }
    }

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "保存",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.graphicsLayer { alpha = savedLabel.value }.padding(end = 4.dp),
            )
            if (saved && savedLabel.value > 0.5f) {
                Text(
                    "已盖印 ✓",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.graphicsLayer { alpha = savedLabel.value }.padding(top = 2.dp),
                )
            }
        }
        Spacer(Modifier.width(16.dp))
        Box(
            Modifier
                .size(64.dp)
                .graphicsLayer { scaleX = stampScale.value; scaleY = stampScale.value }
                .clip(PaperShapes.pill)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(enabled = enabled) { onSave() },
            contentAlignment = Alignment.Center,
        ) {
            if (saved) {
                CheckPath(Modifier.size(30.dp), Color.White, checkProgress.value)
            } else {
                Text(
                    "墨",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CheckPath(modifier: Modifier, color: Color, progress: Float) {
    androidx.compose.foundation.Canvas(modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.52f)
            lineTo(size.width * 0.42f, size.height * 0.76f)
            lineTo(size.width * 0.84f, size.height * 0.28f)
        }
        val pm = PathMeasure(path, false)
        val seg = Path()
        pm.getSegment(0f, pm.length * progress.coerceIn(0f, 1f), seg, true)
        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint().apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = 3.5.dp.toPx()
                strokeCap = android.graphics.Paint.Cap.ROUND
                this.color = color.toArgb()
            }
            canvas.drawPath(seg, paint)
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit, motion: MotionPrefs) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (!motion.reduced) {
            delay(60)
            anim.animateTo(1f, tween(motion.duration(Motion.SLOW)))
        } else anim.snapTo(1f)
    }
    Row(
        Modifier
            .graphicsLayer { alpha = anim.value; translationX = (1f - anim.value) * -24f }
            .clip(PaperShapes.button)
            .clickable { onBack() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("‹", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        Text("返回", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun paperFieldColors() = androidx.compose.material3.outlinedTextFieldColors(
    focusedBorderColor = MaterialTheme.colorScheme.outline,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    cursorColor = MaterialTheme.colorScheme.primary,
)
