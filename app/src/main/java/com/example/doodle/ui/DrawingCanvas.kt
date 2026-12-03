package com.example.doodle.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.doodle.CanvasBackground
import com.example.doodle.DoodleViewModel

/**
 * The drawing surface. Touch input is turned into strokes in the ViewModel, and
 * the Canvas redraws every stored stroke plus the one in progress. Because the
 * stroke lists are snapshot state read inside the draw lambda, Compose only
 * re-runs the draw phase when they change.
 */
@Composable
fun DrawingCanvas(vm: DoodleViewModel, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clipToBounds()
            .background(CanvasBackground)
            .semantics { contentDescription = "Drawing canvas" }
            .pointerInput(Unit) {
                // One gesture = finger down, any movement, finger up.
                // A tap with no movement becomes a single dot.
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    vm.startStroke(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        vm.extendStroke(change.position)
                        change.consume()
                    }
                    vm.endStroke()
                }
            }
    ) {
        vm.strokes.forEach { drawStroke(it.points, it.color, it.widthDp) }
        if (vm.currentPoints.isNotEmpty()) {
            drawStroke(vm.currentPoints, vm.currentColor, vm.currentWidth)
        }
    }
}

/** Draws a smoothed line through [points] (or a dot if there is only one point). */
private fun DrawScope.drawStroke(points: List<Offset>, color: Color, widthDp: Float) {
    if (points.isEmpty()) return
    val widthPx = widthDp.dp.toPx()

    if (points.size == 1) {
        drawCircle(color = color, radius = widthPx / 2f, center = points[0])
        return
    }

    // Quadratic curves through the midpoints give smoother lines than straight segments.
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val cur = points[i]
            quadraticTo(prev.x, prev.y, (prev.x + cur.x) / 2f, (prev.y + cur.y) / 2f)
        }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
