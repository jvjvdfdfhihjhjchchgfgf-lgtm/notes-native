package com.papernotes.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** 手绘小图标，避免依赖 material-icons-extended。全部 2dp 描边、纸墨风。 */

fun DrawScope.drawPin(color: Color) {
    val s = size.minDimension
    val cx = size.width / 2f
    val headR = s * 0.18f
    drawCircle(color = color, radius = headR, center = Offset(cx, s * 0.24f))
    val body = Path().apply {
        moveTo(cx + headR * 0.7f, s * 0.30f)
        lineTo(cx + s * 0.16f, s * 0.86f)
        moveTo(cx - headR * 0.7f, s * 0.30f)
        lineTo(cx - s * 0.16f, s * 0.86f)
    }
    drawPath(body, color, style = Stroke(width = s * 0.08f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
}

fun DrawScope.drawArchive(color: Color) {
    val s = size.minDimension
    drawRect(
        color = color,
        topLeft = Offset(s * 0.12f, s * 0.34f),
        size = Size(s - s * 0.24f, s * 0.52f),
        style = Stroke(width = s * 0.08f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )
    val lid = Path().apply {
        moveTo(s * 0.08f, s * 0.28f)
        lineTo(s * 0.92f, s * 0.28f)
    }
    drawPath(lid, color, style = Stroke(width = s * 0.08f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    val handle = Path().apply {
        moveTo(s * 0.38f, s * 0.28f)
        lineTo(s * 0.38f, s * 0.20f)
        lineTo(s * 0.62f, s * 0.20f)
        lineTo(s * 0.62f, s * 0.28f)
    }
    drawPath(handle, color, style = Stroke(width = s * 0.08f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
}

fun DrawScope.drawTrash(color: Color) {
    val s = size.minDimension
    val body = Path().apply {
        moveTo(s * 0.18f, s * 0.30f)
        lineTo(s * 0.22f, s * 0.88f)
        lineTo(s * 0.78f, s * 0.88f)
        lineTo(s * 0.82f, s * 0.30f)
        close()
    }
    drawPath(body, color, style = Stroke(width = s * 0.08f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    val lid = Path().apply {
        moveTo(s * 0.10f, s * 0.30f)
        lineTo(s * 0.90f, s * 0.30f)
    }
    drawPath(lid, color, style = Stroke(width = s * 0.08f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    val handle = Path().apply {
        moveTo(s * 0.40f, s * 0.30f)
        lineTo(s * 0.40f, s * 0.22f)
        lineTo(s * 0.60f, s * 0.22f)
        lineTo(s * 0.60f, s * 0.30f)
    }
    drawPath(handle, color, style = Stroke(width = s * 0.08f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
}

@Composable
fun PinGlyph(modifier: Modifier = Modifier, color: Color) =
    Canvas(modifier) { drawPin(color) }

@Composable
fun ArchiveGlyph(modifier: Modifier = Modifier, color: Color) =
    Canvas(modifier) { drawArchive(color) }

@Composable
fun TrashGlyph(modifier: Modifier = Modifier, color: Color) =
    Canvas(modifier) { drawTrash(color) }
