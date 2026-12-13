package com.papernotes.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.papernotes.app.data.Note
import com.papernotes.app.ui.AppState
import com.papernotes.app.ui.components.ArchiveGlyph
import com.papernotes.app.ui.components.NoteCard
import com.papernotes.app.ui.components.SealMark
import com.papernotes.app.ui.theme.Dimens
import com.papernotes.app.ui.theme.LocalMotion
import com.papernotes.app.ui.theme.Motion
import com.papernotes.app.ui.theme.MotionPrefs
import com.papernotes.app.ui.theme.PaperShapes
import com.papernotes.app.ui.theme.paperEntrance

@Composable
fun HomeScreen(
    state: AppState,
    onOpenSearch: () -> Unit,
    onOpenArchive: () -> Unit,
    onCreate: () -> Unit,
) {
    val motion = LocalMotion.current
    val pinned = state.notes.filter { it.pinned && !it.archived }
    val recent = state.notes.filter { !it.pinned && !it.archived }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = state.homeScrollIndex)
    DisposableEffect(Unit) {
        onDispose { state.homeScrollIndex = listState.firstVisibleItemIndex }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = { com.papernotes.app.ui.components.SealFab(onCreate, motion) },
        topBar = {
            AnimatedContent(state.selectionMode, label = "topbar") { selection ->
                if (selection) SelectionBar(state) else NormalBar(state)
            }
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Dimens.screenPadding),
        ) {
            item { HeaderBlock(onOpenSearch, motion) }
            pinned.firstOrNull()?.let { note ->
                item {
                    HeroCard(
                        note = note,
                        motion = motion,
                        delayMs = 200,
                        onBounds = { id, rect -> state.cardBounds[id] = rect },
                        onTap = { state.openDetail(note.id) },
                    )
                }
            }
            item {
                SectionLabel(
                    text = if (recent.isEmpty()) "纸上留白" else "最近",
                    motion = motion,
                    delayMs = if (pinned.isEmpty()) 160 else 320,
                )
            }
            itemsIndexed(recent, key = { _, note -> note.id }) { index, note ->
                NoteCard(
                    note = note,
                    index = index,
                    motion = motion,
                    selectionMode = state.selectionMode,
                    isSelected = note.id in state.selected,
                    onBounds = { id, rect -> state.cardBounds[id] = rect },
                    onTap = {
                        if (state.selectionMode) {
                            if (note.id in state.selected) state.selected.remove(note.id) else state.selected.add(note.id)
                            if (state.selected.isEmpty()) state.selectionMode = false
                        } else state.openDetail(note.id)
                    },
                    onLongPress = {
                        state.selectionMode = true
                        state.selected.add(note.id)
                    },
                    onPin = { state.togglePin(note.id) },
                    onArchive = { state.archive(note.id) },
                    onDelete = { state.delete(note.id) },
                )
                Spacer(Modifier.height(Dimens.cardGap))
            }
            item {
                ArchiveEntry(
                    count = state.notes.count { it.archived },
                    motion = motion,
                    onOpen = onOpenArchive,
                )
            }
            item { Spacer(Modifier.height(96.dp)) }
        }
    }
}

@Composable
private fun NormalBar(state: AppState) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = Dimens.screenPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            "PAPER · NOTES",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            "动效设置",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable { state.showMotionSettings = true },
        )
    }
}

@Composable
private fun SelectionBar(state: AppState) {
    val count = state.selected.size
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = Dimens.screenPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            "已选 $count 项",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "取消",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        state.selectionMode = false
                        state.selected.clear()
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (count > 0) {
                Text(
                    "删除",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.error)
                        .clickable {
                            val ids = state.selected.toList()
                            ids.forEach { state.delete(it) }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun HeaderBlock(onSearch: () -> Unit, motion: MotionPrefs) {
    val now = java.text.SimpleDateFormat("yyyy年M月d日 EEEE", java.util.Locale.CHINA).format(java.util.Date())
    Column(Modifier.padding(top = 12.dp, bottom = 20.dp)) {
        Text(
            now.uppercase(java.util.Locale.CHINA),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .paperEntrance(delayMs = 0, motion = motion)
                .padding(bottom = 10.dp),
        )
        Text(
            "纸上笔记",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.paperEntrance(delayMs = 60, rise = 24f, motion = motion),
        )
        Text(
            "纸墨之间，落字成文。",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .paperEntrance(delayMs = 120, rise = 16f, motion = motion)
                .padding(top = 6.dp, bottom = 18.dp),
        )
        SearchPill(onSearch, motion)
    }
}

@Composable
private fun SearchPill(onSearch: () -> Unit, motion: MotionPrefs) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (!motion.reduced) {
            kotlinx.coroutines.delay(140)
            scale.animateTo(1f, tween(motion.duration(Motion.SLOW), easing = androidx.compose.animation.core.CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)))
        } else scale.snapTo(1f)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value; alpha = scale.value }
            .clip(PaperShapes.pill)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, PaperShapes.pill)
            .clickable { onSearch() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(18.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Text("⌕", color = MaterialTheme.colorScheme.surface, style = MaterialTheme.typography.labelLarge)
        }
        Text(
            "搜索笔记…",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeroCard(
    note: Note,
    motion: MotionPrefs,
    delayMs: Int,
    onBounds: (Long, Rect) -> Unit,
    onTap: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(bottom = Dimens.cardGap)
            .onGloballyPositioned { coords ->
                val s = coords.size
                val p = coords.localToWindow(Offset.Zero)
                onBounds(note.id, Rect(p.x, p.y, p.x + s.width, p.y + s.height))
            }
            .clip(PaperShapes.hero)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, PaperShapes.hero)
            .paperEntrance(delayMs = delayMs, rise = 48f, motion = motion)
            .clickable { onTap() }
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    note.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    note.preview,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    note.dateText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            Box(
                Modifier
                    .size(52.dp)
                    .graphicsLayer { rotationZ = 8f }
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                SealMark()
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, motion: MotionPrefs, delayMs: Int) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(bottom = 12.dp)
            .paperEntrance(delayMs = delayMs, rise = 12f, motion = motion),
    )
}

@Composable
private fun ArchiveEntry(count: Int, motion: MotionPrefs, onOpen: () -> Unit) {
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(count) {
        if (!motion.reduced) {
            pulse.animateTo(1.06f, tween(180))
            pulse.animateTo(1f, tween(220))
        }
    }
    val scale by animateFloatAsState(pulse.value, spring(dampingRatio = 0.8f))
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(PaperShapes.button)
            .clickable { onOpen() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArchiveGlyph(Modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "归档",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(
            if (count == 0) "空" else count.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
