package com.example.doodle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.doodle.CanvasBackground
import com.example.doodle.DoodleViewModel
import com.example.doodle.Palette
import kotlin.math.roundToInt

/**
 * Tool panel: color palette, brush size slider with a live preview,
 * brush/eraser toggle, undo/redo, and clear canvas (with confirmation).
 */
@Composable
fun ToolPanel(vm: DoodleViewModel, modifier: Modifier = Modifier) {
    var showClearDialog by remember { mutableStateOf(false) }

    Surface(modifier = modifier, tonalElevation = 2.dp, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // ---- Color ----
            Text("Color", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Palette) { color ->
                    ColorSwatch(
                        color = color,
                        selected = !vm.isEraser && color == vm.brushColor,
                        onClick = { vm.selectColor(color) },
                    )
                }
            }

            // ---- Size ----
            Text(
                "Size: ${vm.brushSize.roundToInt()} dp",
                style = MaterialTheme.typography.labelLarge,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Slider(
                    value = vm.brushSize,
                    onValueChange = { vm.brushSize = it },
                    valueRange = 2f..60f,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Brush size" },
                )
                Spacer(Modifier.size(12.dp))
                BrushPreview(
                    sizeDp = vm.brushSize,
                    color = if (vm.isEraser) CanvasBackground else vm.brushColor,
                )
            }

            // ---- Tool mode ----
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !vm.isEraser,
                    onClick = { vm.isEraser = false },
                    label = { Text("Brush") },
                )
                FilterChip(
                    selected = vm.isEraser,
                    onClick = { vm.isEraser = true },
                    label = { Text("Eraser") },
                )
            }

            // ---- Actions ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = vm::undo, enabled = vm.canUndo) { Text("Undo") }
                OutlinedButton(onClick = vm::redo, enabled = vm.canRedo) { Text("Redo") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { showClearDialog = true },
                    enabled = vm.strokes.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Clear") }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear canvas?") },
            text = { Text("This erases the whole drawing and can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearCanvas()
                    showClearDialog = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.LightGray,
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Color swatch" },
    )
}

/** Shows a dot at the actual brush size and color. */
@Composable
private fun BrushPreview(sizeDp: Float, color: Color) {
    Box(
        modifier = Modifier.size(64.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, Color.LightGray, CircleShape),
        )
    }
}
