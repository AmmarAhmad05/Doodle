# Doodle: IA08 Technical I

A simple Android drawing app built entirely with **Jetpack Compose** (no XML layouts, no custom `View.onDraw()`).

## Features

**Required**
- **Tool panel** with:
  - **Brush color**: a horizontally scrolling palette of 10 colors (`LazyRow`)
  - **Brush size**: a slider (2–60 dp) with a live preview dot showing the actual size and color
  - **Clear canvas**: asks for confirmation first
- **Drawing canvas**: a Compose `Canvas` with pointer-input handling. Strokes are recorded in state and redrawn automatically.

**Bonus features**
- **Undo / Redo**: steps backward and forward through strokes
- **Eraser**: switch between Brush and Eraser modes. The eraser uses the current size slider.
- **Smooth lines**: strokes are drawn as quadratic curves through the midpoints of the touch points, not straight segments
- **Tap to dot**: a single tap draws a round dot
- **Survives rotation**: drawing state lives in a `ViewModel`
- **Adaptive layout**: tools sit above the canvas in portrait and to the left of it in landscape or on tablets

## How to run

1. Install **Android Studio** (any recent version) with an Android SDK (API 35 recommended) and create an emulator, or connect a physical device with USB debugging on.
2. Clone this repo:
   ```
   git clone https://github.com/AmmarAhmad05/Doodle.git
   ```
3. In Android Studio choose **File → Open** and select the cloned folder. Wait for the Gradle sync to finish. If Android Studio offers to upgrade the Android Gradle Plugin, you can accept it.
4. Pick your emulator or device and click **Run ▶**.

Command line alternative: `./gradlew installDebug` (Windows: `gradlew.bat installDebug`).

**Requirements:** minSdk 24 (Android 7.0), compileSdk/targetSdk 35, Kotlin 2.0, Compose BOM 2024.10.01.

## How to use

- Drag on the white area to draw. Tap to place a dot.
- Tap a color to choose it. This also switches you back to the brush.
- Drag the **Size** slider to change the line thickness. The dot to the right shows the size.
- Choose **Eraser** to erase and **Brush** to go back to drawing.
- **Undo** / **Redo** step through your strokes.
- **Clear** wipes the canvas after you confirm.

## Project structure

```
app/src/main/java/com/example/doodle/
├── MainActivity.kt        # Activity + DoodleApp layout (portrait/landscape)
├── DoodleViewModel.kt     # All state: strokes, brush settings, undo/redo, clear
└── ui/
    ├── ToolPanel.kt       # Color palette, size slider, brush/eraser, undo/redo/clear
    ├── DrawingCanvas.kt   # Canvas + pointerInput gesture handling + stroke rendering
    └── theme/Theme.kt     # Material 3 theme
```

## Design notes

- Strokes are stored in `mutableStateListOf<BrushStroke>()`. The stroke in progress is a separate `mutableStateListOf<Offset>()`. Compose reads these inside the `Canvas` draw lambda. When the lists change, Compose re-runs only the **draw phase**, so the app never calls `invalidate()`.
- Gestures use `pointerInput` + `awaitEachGesture` / `awaitFirstDown`. Each finger-down → move → up sequence becomes exactly one stroke, and drawing starts at the first touch point instead of after the touch slop.
- Each stroke stores its own color and width (in dp), so changing brush settings never changes strokes that are already drawn.

## References

- Jetpack Compose tutorial: https://developer.android.com/develop/ui/compose/tutorial
- Lists and grids (`LazyRow`): https://developer.android.com/develop/ui/compose/lists
- Understand gestures (`pointerInput`, `awaitEachGesture`): https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures
- Compose phases: https://developer.android.com/develop/ui/compose/phases
- Graphics in Compose (`Canvas`, `DrawScope`, `Path`): https://developer.android.com/develop/ui/compose/graphics/draw/overview
- State and Jetpack Compose: https://developer.android.com/develop/ui/compose/state
- ViewModel with Compose: https://developer.android.com/topic/libraries/architecture/viewmodel
- Material 3 components (Slider, FilterChip, AlertDialog): https://developer.android.com/develop/ui/compose/components
