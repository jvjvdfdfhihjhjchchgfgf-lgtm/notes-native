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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.papernotes.app.data.Note
import com.papernotes.app.ui.AppState
import com.papernotes.app.ui.theme.Dimens
import com.papernotes.app.ui.theme.LocalMotion
import com.papernotes.app.ui.theme.PaperShapes

/**
 * 搜索：浮层展开，命中文字高亮，结果交叉淡入。
 */
@Composable
fun SearchScreen(state: AppState, onBack: () -> Unit) {
    val motion = LocalMotion.current
    var query by remember { mutableStateOf("") }
    val results = remember(query) {
        state.notes
            .filter { !it.archived }
            .filter {
                val q = query.trim()
                q.isEmpty() || it.title.contains(q, ignoreCase = true) || it.body.contains(q, ignoreCase = true)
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "‹",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(PaperShapes.button)
                        .clickable { onBack() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
                Box(
                    Modifier
                        .weight(1f)
                        .clip(PaperShapes.pill)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, PaperShapes.pill)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        if (query.isEmpty()) "搜索笔记…" else query,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (query.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    )
                }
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
                    Text(
                        "纸上留白",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
private fun SearchResultRow(note: com.papernotes.app.data.Note, query: String, onClick: () -> Unit) {
    val highlight = query.isNotEmpty()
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
            if (highlight) highlightSpans(note.title, query, MaterialTheme.colorScheme.primary) else note.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            note.preview,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

private fun highlightSpans(text: String, query: String, accent: Color): AnnotatedString {
    val b = AnnotatedString.Builder()
    var i = text.indexOf(query)
    var rest = text
    while (i >= 0) {
        b.append(rest.substring(0, i))
        val start = b.length
        b.append(query)
        b.addStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold), start, b.length)
        rest = rest.substring(i + query.length)
        i = rest.indexOf(query)
    }
    b.append(rest)
    return b.toAnnotatedString()
}
