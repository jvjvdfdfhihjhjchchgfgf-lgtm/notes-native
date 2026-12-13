package com.papernotes.app.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.papernotes.app.data.Note
import com.papernotes.app.ui.AppState
import com.papernotes.app.ui.components.ArchiveGlyph
import com.papernotes.app.ui.components.PinGlyph
import com.papernotes.app.ui.components.TrashGlyph
import com.papernotes.app.ui.theme.Dimens
import com.papernotes.app.ui.theme.LocalMotion
import com.papernotes.app.ui.theme.Motion
import com.papernotes.app.ui.theme.MotionPrefs
import com.papernotes.app.ui.theme.PaperShapes
import kotlinx.coroutines.delay

/**
 * 详情页：纸张从卡片位置 morph 成整页，段落错峰浮现。
 */
@Composable
fun NoteDetailScreen(
    state: AppState,
    noteId: Long,
    onBack: () -> Unit,
) {
    val motion = LocalMotion.current
    val note = state.noteById(noteId) ?: return
    val paragraphs = remember(noteId) { note.body.split("\n").filter { it.isNotBlank() } }
    val source = state.cardBounds[noteId]
    val morph = remember { Animatable(if (source != null) 0f else 1f) }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val lineColor = MaterialTheme.colorScheme.outline
    LaunchedEffect(Unit) {
        if (!motion.reduced) morph.animateTo(1f, tween(motion.duration(Motion.HERO))) else morph.snapTo(1f)
    }

    Box(Modifier.fillMaxSize()) {
        // 纸张 morph 层：从卡片 rect 插值到整屏
        if (source != null) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val t = morph.value
                val w = size.width
                val h = size.height
                val left = source.left + (0f - source.left) * t
                val top = source.top + (0f - source.top) * t
                val right = source.right + (w - source.right) * t
                val bottom = source.bottom + (h - source.bottom) * t
                drawRect(
                    color = surfaceColor,
                    topLeft = Offset(left, top),
                    size = Size(right - left, bottom - top),
                )
                drawRect(
                    color = lineColor,
                    topLeft = Offset(left, top),
                    size = Size(right - left, bottom - top),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenPadding),
        ) {
            Spacer(Modifier.height(12.dp))
            BackButton(onBack, motion)
            Spacer(Modifier.height(24.dp))
            Text(
                note.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                note.dateText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, bottom = 18.dp),
            )
            HorizontalRule()
            paragraphs.forEachIndexed { i, para ->
                val anim = remember { Animatable(0f) }
                LaunchedEffect(noteId, i) {
                    if (!motion.reduced) {
                        delay((i * 70).toLong())
                        anim.animateTo(1f, tween(motion.duration(Motion.SLOW)))
                    } else anim.snapTo(1f)
                }
                Text(
                    para,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (i == 0) 0.dp else 14.dp)
                        .graphicsLayer {
                            alpha = anim.value
                            translationY = (1f - anim.value) * 18f
                        },
                )
            }
            Spacer(Modifier.height(28.dp))
            ActionRow(note, state, onBack)
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit, motion: MotionPrefs) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (!motion.reduced) {
            delay(80)
            anim.animateTo(1f, tween(motion.duration(Motion.SLOW)))
        } else anim.snapTo(1f)
    }
    Row(
        Modifier
            .graphicsLayer { alpha = anim.value; translationX = (1f - anim.value) * -24f }
            .clip(RoundedCornerShape(50))
            .clickable { onBack() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("‹", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        Text("返回", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun HorizontalRule() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(bottom = 20.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    )
}

@Composable
private fun ActionRow(note: Note, state: AppState, onBack: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PaperAction(
            modifier = Modifier.weight(1f),
            text = if (note.pinned) "取消置顶" else "置顶",
            color = if (note.pinned) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            icon = { PinGlyph(Modifier.size(18.dp), if (note.pinned) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant) },
            onClick = { state.togglePin(note.id) },
        )
        PaperAction(
            modifier = Modifier.weight(1f),
            text = if (note.archived) "取消归档" else "归档",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = { ArchiveGlyph(Modifier.size(18.dp), MaterialTheme.colorScheme.onSurfaceVariant) },
            onClick = {
                if (note.archived) state.unarchive(note.id) else state.archive(note.id)
                onBack()
            },
        )
        PaperAction(
            modifier = Modifier.weight(1f),
            text = "删除",
            color = MaterialTheme.colorScheme.error,
            icon = { TrashGlyph(Modifier.size(18.dp), MaterialTheme.colorScheme.error) },
            onClick = { state.delete(note.id) },
        )
    }
}

@Composable
private fun PaperAction(
    modifier: Modifier,
    text: String,
    color: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .clip(PaperShapes.button)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, color.copy(alpha = 0.35f), PaperShapes.button)
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Text(text, style = MaterialTheme.typography.bodyLarge, color = color, modifier = Modifier.padding(start = 8.dp))
    }
}
