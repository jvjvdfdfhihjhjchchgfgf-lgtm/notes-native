package com.papernotes.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.papernotes.app.data.Note
import com.papernotes.app.ui.theme.Dimens
import com.papernotes.app.ui.theme.MotionPrefs
import com.papernotes.app.ui.theme.PaperShapes
import com.papernotes.app.ui.theme.paperEntrance
import com.papernotes.app.ui.theme.paperScaleAsState
import kotlinx.coroutines.launch

/** 首页普通卡片：错峰入场 + 按压缩放 + 左滑露出 置顶/归档/删除 + 长按多选。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteCard(
    note: Note,
    index: Int,
    motion: MotionPrefs,
    selectionMode: Boolean,
    isSelected: Boolean,
    onBounds: (Long, Rect) -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onPin: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val accent = MaterialTheme.colorScheme.primary
    val success = MaterialTheme.colorScheme.tertiary
    val danger = MaterialTheme.colorScheme.error
    val surface = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val line = MaterialTheme.colorScheme.outline

    val visible = !note.archived
    val scale = paperScaleAsState(if (visible) 1f else 0.06f, motion)
    var dragX by remember { mutableFloatStateOf(0f) }
    val settleAnim = remember { Animatable(0f) }
    var settling by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale = if (pressed) 0.98f else 1f

    val maxSwipe = remember { with(density) { 216.dp.toPx() } }
    val threshold = maxSwipe * 0.4f

    fun settleTo(target: Float) {
        scope.launch {
            settling = true
            settleAnim.snapTo(dragX)
            settleAnim.animateTo(
                target,
                spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
            )
            dragX = target
            val nowRevealed = target < -threshold
            if (nowRevealed && !motion.reduced) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            revealed = nowRevealed
            settling = false
        }
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(104.dp)
            .onGloballyPositioned { coords ->
                val s = coords.size
                val p = coords.localToWindow(Offset.Zero)
                onBounds(note.id, Rect(p.x, p.y, p.x + s.width, p.y + s.height))
            }
            .paperEntrance(delayMs = index * Dimens.staggerMs, motion = motion)
            .clip(PaperShapes.card)
    ) {
        // 露出的操作层（右对齐三枚）
        Row(
            Modifier
                .fillMaxHeight()
                .width(216.dp)
                .align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.End,
        ) {
            SwipeAction(success, onPerform = {
                onPin()
                settleTo(0f)
            }, onReset = { settleTo(0f) }) { PinGlyph(Modifier.size(22.dp), success) }
            SwipeAction(accent, onPerform = {
                onArchive()
                settleTo(0f)
            }, onReset = { settleTo(0f) }) { ArchiveGlyph(Modifier.size(22.dp), accent) }
            SwipeAction(danger, onPerform = {
                onDelete()
                settleTo(0f)
            }, onReset = { settleTo(0f) }) { TrashGlyph(Modifier.size(22.dp), danger) }
        }

        // 前景卡片
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    translationX = if (settling) settleAnim.value else dragX
                    scaleX = scale * pressScale
                    scaleY = scale * pressScale
                }
                .background(surface)
                .border(1.dp, line, PaperShapes.card)
                .then(
                    if (selectionMode) Modifier else
                        Modifier.pointerInput(note.id) {
                            detectHorizontalDragGestures(
                                onDragStart = { revealed = false; settling = false },
                                onDragEnd = {
                                    val target = if (dragX <= -threshold) -maxSwipe else 0f
                                    scope.launch {
                                        settling = true
                                        settleAnim.snapTo(dragX)
                                        settleAnim.animateTo(
                                            target,
                                            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                                        )
                                        dragX = target
                                        revealed = target < -threshold
                                        settling = false
                                    }
                                },
                            ) { change, amount ->
                                change.consume()
                                dragX = (dragX + amount).coerceIn(-maxSwipe, 0f)
                            }
                        },
                )
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        if (revealed) settleTo(0f) else onTap()
                    },
                    onLongClick = { onLongPress() },
                )
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            CardContent(note, ink, muted, accent, selectionMode, isSelected)
        }
    }
}

@Composable
private fun SwipeAction(
    color: Color,
    onPerform: () -> Unit,
    onReset: () -> Unit,
    glyph: @Composable () -> Unit,
) {
    Box(
        Modifier
            .width(72.dp)
            .fillMaxHeight()
            .background(color.copy(alpha = 0.14f))
            .clickable { onPerform() }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        glyph()
    }
}

@Composable
private fun CardContent(
    note: Note,
    ink: Color,
    muted: Color,
    accent: Color,
    selectionMode: Boolean,
    isSelected: Boolean,
) {
    val badgeScale = remember { Animatable(if (isSelected) 1f else 0f) }
    LaunchedEffect(isSelected) {
        badgeScale.animateTo(
            if (isSelected) 1f else 0f,
            spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessHigh),
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (selectionMode) {
            Box(
                Modifier.size(44.dp).graphicsLayer {
                    scaleX = badgeScale.value
                    scaleY = badgeScale.value
                },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Box(
                        Modifier.size(26.dp).clip(RoundedCornerShape(50)).background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✓", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                note.title,
                style = MaterialTheme.typography.titleMedium,
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                note.preview,
                style = MaterialTheme.typography.bodyLarge,
                color = muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(note.dateText, style = MaterialTheme.typography.labelLarge, color = muted)
            if (note.pinned) {
                Box(
                    Modifier.padding(top = 6.dp).size(8.dp).clip(RoundedCornerShape(50)).background(accent),
                )
            }
        }
    }
}
