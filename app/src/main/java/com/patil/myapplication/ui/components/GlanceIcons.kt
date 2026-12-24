package com.patil.myapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.patil.myapplication.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlanceLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 30.dp
) {
    Image(
        painter = painterResource(id = R.drawable.os_glance_logo),
        contentDescription = "O's glance notes logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.27f))
    )
}

@Composable
fun DragGripIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(16.dp, 20.dp)) {
        val radius = 1.4.dp.toPx()
        val col1 = size.width * 0.34f
        val col2 = size.width * 0.66f
        val rows = listOf(0.24f, 0.5f, 0.76f)
        for (rowY in rows) {
            drawCircle(color = tint, radius = radius, center = Offset(col1, size.height * rowY))
            drawCircle(color = tint, radius = radius, center = Offset(col2, size.height * rowY))
        }
    }
}

@Composable
fun PaletteOutlineIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        drawCircle(
            color = tint,
            radius = w * 0.39f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = stroke)
        )
        val dotR = 1.55.dp.toPx()
        drawCircle(tint, dotR, Offset(w * 0.36f, h * 0.40f))
        drawCircle(tint, dotR, Offset(w * 0.52f, h * 0.32f))
        drawCircle(tint, dotR, Offset(w * 0.66f, h * 0.43f))
        drawCircle(tint, dotR * 1.15f, Offset(w * 0.56f, h * 0.64f))
    }
}

@Composable
fun WallsGridIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(21.dp)) {
        val stroke = 1.75.dp.toPx()
        val cell = size.width * 0.32f
        val gap = size.width * 0.12f
        val start = (size.width - (cell * 2 + gap)) / 2f
        val radius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
        for (r in 0..1) {
            for (c in 0..1) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(start + c * (cell + gap), start + r * (cell + gap)),
                    size = Size(cell, cell),
                    cornerRadius = radius,
                    style = Stroke(width = stroke)
                )
            }
        }
    }
}

@Composable
fun LockApplyIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(19.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        val pad = w * 0.14f
        val len = w * 0.22f
        val path = Path().apply {
            moveTo(pad, pad + len)
            lineTo(pad, pad)
            lineTo(pad + len, pad)
            moveTo(w - pad - len, pad)
            lineTo(w - pad, pad)
            lineTo(w - pad, pad + len)
            moveTo(pad, h - pad - len)
            lineTo(pad, h - pad)
            lineTo(pad + len, h - pad)
            moveTo(w - pad - len, h - pad)
            lineTo(w - pad, h - pad)
            lineTo(w - pad, h - pad - len)
        }
        drawPath(path, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.34f, h * 0.42f), Offset(w * 0.66f, h * 0.42f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.34f, h * 0.58f), Offset(w * 0.56f, h * 0.58f), stroke, StrokeCap.Round)
    }
}

@Composable
fun AlignLinesIcon(
    alignmentIndex: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val stroke = 1.8.dp.toPx()
        val ys = listOf(0.26f, 0.5f, 0.74f)
        val widths = listOf(0.84f, 0.54f, 0.72f)
        val pad = size.width * 0.08f
        val avail = size.width - pad * 2
        ys.zip(widths).forEach { (yf, wf) ->
            val lineW = avail * wf
            val startX = when (alignmentIndex) {
                1 -> pad + (avail - lineW) / 2f
                2 -> pad + avail - lineW
                else -> pad
            }
            drawLine(
                color = tint,
                start = Offset(startX, size.height * yf),
                end = Offset(startX + lineW, size.height * yf),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun AddPlusIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = (size.toPx() * 0.12f).coerceAtLeast(1.6.dp.toPx())
        val pad = this.size.width * 0.22f
        val midX = this.size.width / 2f
        val midY = this.size.height / 2f
        drawLine(tint, Offset(pad, midY), Offset(this.size.width - pad, midY), stroke, StrokeCap.Round)
        drawLine(tint, Offset(midX, pad), Offset(midX, this.size.height - pad), stroke, StrokeCap.Round)
    }
}

@Composable
fun CheckMarkIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = (size.toPx() * 0.13f).coerceAtLeast(1.7.dp.toPx())
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(path, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CloseCrossIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.9.dp.toPx()
        val pad = this.size.width * 0.25f
        drawLine(tint, Offset(pad, pad), Offset(this.size.width - pad, this.size.height - pad), stroke, StrokeCap.Round)
        drawLine(tint, Offset(this.size.width - pad, pad), Offset(pad, this.size.height - pad), stroke, StrokeCap.Round)
    }
}

@Composable
fun DeleteTrashIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.7.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        // Top lid bar + handle
        drawLine(tint, Offset(w * 0.22f, h * 0.28f), Offset(w * 0.78f, h * 0.28f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.40f, h * 0.18f), Offset(w * 0.60f, h * 0.18f), stroke, StrokeCap.Round)
        // Can body
        val body = Path().apply {
            moveTo(w * 0.29f, h * 0.28f)
            lineTo(w * 0.34f, h * 0.80f)
            lineTo(w * 0.66f, h * 0.80f)
            lineTo(w * 0.71f, h * 0.28f)
        }
        drawPath(body, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.44f, h * 0.42f), Offset(w * 0.45f, h * 0.68f), stroke * 0.85f, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.56f, h * 0.42f), Offset(w * 0.55f, h * 0.68f), stroke * 0.85f, StrokeCap.Round)
    }
}

@Composable
fun MoreDotsIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val r = 1.6.dp.toPx()
        val cx = this.size.width / 2f
        drawCircle(tint, r, Offset(cx, this.size.height * 0.25f))
        drawCircle(tint, r, Offset(cx, this.size.height * 0.50f))
        drawCircle(tint, r, Offset(cx, this.size.height * 0.75f))
    }
}

@Composable
fun SettingsGearIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val stroke = 1.7.dp.toPx()
        val innerR = this.size.width * 0.16f
        val ringR = this.size.width * 0.30f
        drawCircle(tint, innerR, Offset(cx, cy), style = Stroke(width = stroke))
        drawCircle(tint, ringR, Offset(cx, cy), style = Stroke(width = stroke))
        for (i in 0 until 8) {
            val angle = (i * 45.0) * PI / 180.0
            val rStart = ringR * 0.98f
            val rEnd = this.size.width * 0.41f
            drawLine(
                color = tint,
                start = Offset((cx + cos(angle) * rStart).toFloat(), (cy + sin(angle) * rStart).toFloat()),
                end = Offset((cx + cos(angle) * rEnd).toFloat(), (cy + sin(angle) * rEnd).toFloat()),
                strokeWidth = stroke * 1.15f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun PhotoGalleryIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 21.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.75.dp.toPx()
        val pad = w * 0.12f
        val rectSize = Size(w - pad * 2, h - pad * 2)
        drawRoundRect(
            color = tint,
            topLeft = Offset(pad, pad),
            size = rectSize,
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = tint,
            radius = w * 0.08f,
            center = Offset(w * 0.34f, h * 0.36f)
        )
        val mountains = Path().apply {
            moveTo(pad + stroke * 0.5f, h - pad - stroke * 0.5f)
            lineTo(w * 0.40f, h * 0.55f)
            lineTo(w * 0.56f, h * 0.70f)
            lineTo(w * 0.70f, h * 0.49f)
            lineTo(w - pad - stroke * 0.5f, h - pad - stroke * 0.5f)
        }
        drawPath(
            path = mountains,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
