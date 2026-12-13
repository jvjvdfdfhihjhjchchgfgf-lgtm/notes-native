package com.papernotes.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.papernotes.app.data.Note
import com.papernotes.app.ui.AppState
import com.papernotes.app.ui.theme.Dimens
import com.papernotes.app.ui.theme.PaperShapes
import kotlinx.coroutines.delay

/**
 * 搜索：真输入框 + 250ms 防抖，只搜标题和正文关键词。
 */
@Composable
fun SearchScreen(state: AppState, onBack: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    // 打开即聚焦，键盘自动弹出。
    LaunchedEffect(Unit) {
        delay(120)
        focus.requestFocus()
    }

    // 250ms 防抖：输入停顿后再过滤，避免每键全表扫描。
    LaunchedEffect(input) {
        if (input == query) return@LaunchedEffect
        delay(250)
        query = input
    }

    val notes = state.notes.toList()
    val results = remember(query, notes) {
        if (query.isBlank()) {
            notes.filter { !it.archived }
        } else {
            notes.filter {
                !it.archived &&
                    (it.title.contains(query, ignoreCase = true) ||
                        it.body.contains(query, ignoreCase = true))
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens.screenPadding)
                .padding(top = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "‹",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(PaperShapes.button)
                        .clickable { onBack() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focus),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    placeholder = {
                        Text(
                            "搜索标题或正文…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    shape = PaperShapes.pill,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        query = input
                        keyboard?.hide()
                    }),
                    trailingIcon = {
                        if (input.isNotEmpty()) {
                            Text(
                                "×",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(PaperShapes.button)
                                    .clickable {
                                        input = ""
                                        query = ""
                                    }
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    },
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                if (query.isBlank()) "全部笔记" else "${results.size} 个结果",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            if (results.isEmpty() && query.isNotBlank()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "纸上留白",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "没有找到「$query」",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            } else {
                LazyColumn {
                    items(results, key = { it.id }) { note ->
                        SearchResultRow(
                            note = note,
                            query = query.trim(),
                            onClick = { state.openDetail(note.id) },
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(note: Note, query: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(PaperShapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, PaperShapes.card)
            .clickable { onClick() }
            .padding(16.dp),
    ) {
        Text(
            highlightSpans(note.title, query, MaterialTheme.colorScheme.primary),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            highlightSpans(note.preview, query, MaterialTheme.colorScheme.primary),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 高亮命中词；query 为空时直接返回原文，绝不进入循环。 */
private fun highlightSpans(text: String, query: String, accent: Color): AnnotatedString {
    if (query.isEmpty()) return AnnotatedString(text)
    val b = AnnotatedString.Builder()
    var rest = text
    var i = rest.indexOf(query, ignoreCase = true)
    while (i >= 0) {
        b.append(rest.substring(0, i))
        val start = b.length
        b.append(rest.substring(i, i + query.length))
        b.addStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold), start, b.length)
        rest = rest.substring(i + query.length)
        i = rest.indexOf(query, ignoreCase = true)
    }
    b.append(rest)
    return b.toAnnotatedString()
}
