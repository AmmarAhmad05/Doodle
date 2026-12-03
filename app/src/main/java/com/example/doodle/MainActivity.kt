package com.example.doodle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doodle.ui.DrawingCanvas
import com.example.doodle.ui.ToolPanel
import com.example.doodle.ui.theme.DoodleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DoodleTheme {
                DoodleApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoodleApp(vm: DoodleViewModel = viewModel()) {
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Doodle") }) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            if (maxWidth > maxHeight) {
                // Landscape / tablet: tools on the left, canvas on the right.
                Row(Modifier.fillMaxSize()) {
                    ToolPanel(
                        vm = vm,
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    )
                    DrawingCanvas(vm, Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                // Portrait: tools on top, canvas fills the rest.
                Column(Modifier.fillMaxSize()) {
                    ToolPanel(vm = vm, modifier = Modifier.fillMaxWidth())
                    DrawingCanvas(vm, Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
    }
}
