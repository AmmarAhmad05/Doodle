package com.example.doodle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel

/** Background color of the drawing surface. The eraser paints with this color. */
val CanvasBackground = Color.White

/** Colors offered in the tool panel. */
val Palette = listOf(
    Color(0xFF000000), // black
    Color(0xFFE53935), // red
    Color(0xFFFB8C00), // orange
    Color(0xFFFDD835), // yellow
    Color(0xFF43A047), // green
    Color(0xFF1E88E5), // blue
    Color(0xFF8E24AA), // purple
    Color(0xFFD81B60), // pink
    Color(0xFF6D4C41), // brown
    Color(0xFF9E9E9E), // gray
)

/**
 * One finished stroke: the points the finger passed through, plus the brush
 * settings that were active when the stroke started. [widthDp] is in dp so the
 * line looks the same thickness on any screen density.
 */
data class BrushStroke(
    val points: List<Offset>,
    val color: Color,
    val widthDp: Float,
)

/**
 * Holds all drawing state. Everything is stored in Compose state objects, so the
 * UI recomposes / redraws automatically when it changes (no invalidate() calls).
 * Living in a ViewModel means the drawing survives screen rotation.
 */
class DoodleViewModel : ViewModel() {

    // ---- Brush settings (driven by the tool panel) ----
    var brushColor by mutableStateOf(Palette.first())
        private set
    var brushSize by mutableFloatStateOf(12f)
    var isEraser by mutableStateOf(false)

    // ---- Drawing data ----
    /** Completed strokes, oldest first. */
    val strokes = mutableStateListOf<BrushStroke>()

    /** Strokes removed by Undo that Redo can bring back. */
    private val redoStack = mutableStateListOf<BrushStroke>()

    /** Points of the stroke currently being drawn (empty when the finger is up). */
    val currentPoints = mutableStateListOf<Offset>()
    var currentColor by mutableStateOf(brushColor)
        private set
    var currentWidth by mutableFloatStateOf(brushSize)
        private set

    val canUndo: Boolean get() = strokes.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun selectColor(color: Color) {
        brushColor = color
        isEraser = false // picking a color switches back to the brush
    }

    // ---- Called by the canvas gesture handler ----

    fun startStroke(point: Offset) {
        currentColor = if (isEraser) CanvasBackground else brushColor
        currentWidth = brushSize
        currentPoints.clear()
        currentPoints.add(point)
    }

    fun extendStroke(point: Offset) {
        if (currentPoints.isNotEmpty()) currentPoints.add(point)
    }

    fun endStroke() {
        if (currentPoints.isEmpty()) return
        strokes.add(BrushStroke(currentPoints.toList(), currentColor, currentWidth))
        currentPoints.clear()
        redoStack.clear() // a new stroke invalidates the redo history
    }

    // ---- Tool panel actions ----

    fun undo() {
        if (strokes.isNotEmpty()) redoStack.add(strokes.removeAt(strokes.lastIndex))
    }

    fun redo() {
        if (redoStack.isNotEmpty()) strokes.add(redoStack.removeAt(redoStack.lastIndex))
    }

    fun clearCanvas() {
        strokes.clear()
        redoStack.clear()
        currentPoints.clear()
    }
}
