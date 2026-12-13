package com.papernotes.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.papernotes.app.ui.components.UndoBar
import com.papernotes.app.ui.screens.ArchiveScreen
import com.papernotes.app.ui.screens.EditorScreen
import com.papernotes.app.ui.screens.HomeScreen
import com.papernotes.app.ui.screens.NoteDetailScreen
import com.papernotes.app.ui.screens.SearchScreen
import com.papernotes.app.ui.theme.LocalMotion
import com.papernotes.app.ui.theme.rememberMotionPrefs

/** 应用根：屏幕状态机 + 撤销条 + 动效设置。 */
@Composable
fun AppRoot() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state = remember { AppState(context) }
    val motion = rememberMotionPrefs()

    CompositionLocalProvider(LocalMotion provides motion) {
        Box(Modifier.fillMaxSize()) {
            when (val s = state.screen) {
                Screen.Home -> HomeScreen(
                    state = state,
                    onOpenSearch = { state.screen = Screen.Search },
                    onOpenArchive = { state.screen = Screen.Archive },
                    onCreate = { state.screen = Screen.Editor(null) },
                )

                is Screen.Detail -> NoteDetailScreen(
                    state = state,
                    noteId = s.id,
                    onBack = { state.screen = Screen.Home },
                )

                is Screen.Editor -> EditorScreen(
                    state = state,
                    noteId = s.id,
                    onBack = {
                        state.screen = if (s.id != null) Screen.Detail(s.id) else Screen.Home
                    },
                )

                Screen.Search -> SearchScreen(
                    state = state,
                    onBack = { state.screen = Screen.Home },
                )

                Screen.Archive -> ArchiveScreen(
                    state = state,
                    onBack = { state.screen = Screen.Home },
                )
            }

            // 系统返回手势/返回键：多选时先退出多选，其余沿页面栈回退。
            BackHandler {
                when (val s = state.screen) {
                    is Screen.Detail -> state.screen = Screen.Home
                    is Screen.Editor -> state.screen = if (s.id != null) Screen.Detail(s.id) else Screen.Home
                    Screen.Search, Screen.Archive -> state.screen = Screen.Home
                    Screen.Home -> if (state.selectionMode) state.exitSelection() else Unit
                }
            }

            // 撤销提示：屏幕正中，拇指可达。
            state.justDeleted.takeIf { it.isNotEmpty() }?.let { deleted ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    UndoBar(
                        notes = deleted,
                        motion = motion,
                        onUndo = { state.undoDelete() },
                        onDismiss = { state.dismissUndo() },
                    )
                }
            }

            if (state.showMotionSettings) {
                MotionSettingsDialog(
                    motion = motion,
                    onDismiss = { state.showMotionSettings = false },
                )
            }
        }
    }
}

@Composable
private fun MotionSettingsDialog(motion: com.papernotes.app.ui.theme.MotionPrefs, onDismiss: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "动效设置",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        "减少动效",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "同时遵循系统动画缩放设置",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Switch(
                    checked = motion.reduced,
                    onCheckedChange = { motion.reduced = it },
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "关闭",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clickable { onDismiss() }
                    .padding(horizontal = 24.dp, vertical = 10.dp),
            )
        }
    }
}
