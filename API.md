# CropKit API Documentation

CropKit is a powerful image cropping library for Jetpack Compose that provides both a ready-to-use `ImageCropper` composable and a comprehensive API for building custom crop views.

## Table of Contents

- [Quick Start](#quick-start)
- [Basic Usage](#basic-usage)
- [Custom View API](#custom-view-api)
  - [State Observation](#state-observation)
  - [Gesture Handling](#gesture-handling)
  - [Custom Drawing](#custom-drawing)
  - [Programmatic Control](#programmatic-control)
- [State Callbacks](#state-callbacks)
- [Zoom and Pan](#zoom-and-pan)
- [API Reference](#api-reference)

---

## Quick Start

### Using the Built-in ImageCropper

```kotlin
@Composable
fun CropScreen(bitmap: Bitmap) {
    val controller = rememberCropController(
        bitmap = bitmap,
        cropOptions = CropDefaults.cropOptions(),
        cropColors = CropDefaults.cropColors()
    )

    Column {
        ImageCropper(
            cropController = controller,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Button(onClick = {
            val croppedBitmap = controller.crop()
            // Use the cropped bitmap
        }) {
            Text("Crop")
        }
    }
}
```

---

## Basic Usage

### CropController

The `CropController` is the central class for managing crop operations.

```kotlin
// Create controller
val controller = rememberCropController(
    bitmap = myBitmap,
    cropOptions = CropOptions(
        cropShape = CropShape.AspectRatio(CropRatio.SQUARE),
        contentScale = ContentScale.Fit,
        gridLinesVisibility = GridLinesVisibility.ON_TOUCH,
        gridLinesType = GridLinesType.GRID,
        handleRadius = 8.dp,
        touchPadding = 10.dp
    ),
    cropColors = CropColors(
        overlay = Color.Black.copy(alpha = 0.75f),
        overlayActive = Color.Black.copy(alpha = 0.5f),
        gridlines = Color.White.copy(alpha = 0.5f),
        cropRectangle = Color.White.copy(alpha = 0.5f),
        handle = Color.White
    )
)
```

### Crop Shapes

```kotlin
// Free-form cropping (any rectangle)
CropShape.FreeForm

// Maintain original image aspect ratio
CropShape.Original

// Custom aspect ratio
CropShape.AspectRatio(CropRatio.SQUARE)       // 1:1
CropShape.AspectRatio(CropRatio.LANDSCAPE_16_9) // 16:9
CropShape.AspectRatio(CropRatio.PORTRAIT_9_16)  // 9:16
CropShape.AspectRatio(4f / 3f)                // Custom ratio
```

### Image Transformations

```kotlin
controller.rotateClockwise()      // Rotate 90° clockwise
controller.rotateAntiClockwise()  // Rotate 90° counter-clockwise
controller.flipHorizontally()     // Mirror horizontally
controller.flipVertically()       // Flip vertically
```

---

## Custom View API

### State Observation

#### Using Flow

```kotlin
@Composable
fun CustomCropView(controller: CropController) {
    // Reactive state observation
    val state by controller.frameStateFlow.collectAsStateWithLifecycle()

    Canvas(modifier = Modifier.fillMaxSize()) {
        state.imageBitmap?.let { image ->
            drawImage(image, state.imageRect.topLeft)
        }

        // Draw crop rectangle
        drawRect(
            color = Color.White,
            topLeft = state.cropRect.topLeft,
            size = state.cropRect.size,
            style = Stroke(2.dp.toPx())
        )

        // Draw handles
        state.handles.getCornerHandles().forEach { handle ->
            drawOval(
                color = Color.White,
                topLeft = handle.topLeft,
                size = handle.size
            )
        }
    }
}
```

#### Direct State Access

```kotlin
// Get current state snapshot
val currentState = controller.currentFrameState

// Access specific properties
val cropRect = controller.cropRect
val imageRect = controller.imageRect
val isDragging = controller.isDragging
val aspectRatio = controller.aspectRatio
```

#### CropFrameState Properties

```kotlin
data class CropFrameState(
    val bitmap: Bitmap,              // Current bitmap
    val imageBitmap: ImageBitmap?,   // Compose-compatible image
    val cropRect: Rect,              // Crop rectangle
    val imageRect: Rect,             // Image display bounds
    val handles: HandlesRect,        // Handle positions
    val canvasSize: Size,            // Canvas dimensions
    val isDragging: Boolean,         // Drag state
    val isGridlinesVisible: Boolean, // Gridlines visibility
    val aspectRatio: Float           // Current aspect ratio
)

// Convenience properties
state.cropTopLeft      // Top-left of crop rect
state.cropSize         // Size of crop rect
state.cropWidth        // Width of crop rect
state.cropHeight       // Height of crop rect
state.cropCenter       // Center point of crop rect
state.hasAspectRatioConstraint  // Whether constrained

// Utility methods
state.isInsideCropRect(offset)   // Point inside crop rect?
state.isInsideImageBounds(offset) // Point inside image?
state.findHandleAt(offset, padding) // Find handle at point
```

---

### Gesture Handling

#### Using Modifier Extensions

```kotlin
import com.tanishranjan.cropkit.CropGestureHandler.cropGestures
import com.tanishranjan.cropkit.CropGestureHandler.onCropSizeChanged
import com.tanishranjan.cropkit.CropGestureHandler.cropInteraction

@Composable
fun CustomCropView(controller: CropController) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            // Option 1: Combined modifier
            .cropInteraction(controller)

            // Option 2: Separate modifiers
            // .onCropSizeChanged(controller)
            // .cropGestures(controller)
    ) {
        drawCropFrame(controller)
    }
}
```

#### Manual Gesture Handling

```kotlin
Canvas(
    modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { offset ->
                    controller.onDragStart(offset)
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    controller.onDrag(dragAmount)
                },
                onDragEnd = {
                    controller.onDragEnd()
                }
            )
        }
        .onSizeChanged { size ->
            controller.updateCanvasSize(size.toSize())
        }
) {
    // Drawing code
}
```

#### Gesture Callbacks

```kotlin
val callback = SimpleCropGestureCallback(
    onStarted = { offset, handle ->
        println("Drag started at $offset, handle: $handle")
    },
    onDragging = { amount ->
        println("Dragging by $amount")
    },
    onEnded = {
        println("Drag ended")
    }
)

Canvas(
    modifier = Modifier
        .fillMaxSize()
        .cropGesturesWithCallback(controller, callback)
) {
    // Drawing code
}
```

---

### Custom Drawing

#### Using CropFrameDrawer

```kotlin
Canvas(modifier = Modifier.fillMaxSize()) {
    val state = controller.currentFrameState
    val colors = controller.cropColors
    val options = controller.cropOptions

    // Draw all elements at once
    CropFrameDrawer.drawAll(this, state, colors, options)
}
```

#### Drawing Individual Elements

```kotlin
Canvas(modifier = Modifier.fillMaxSize()) {
    val state = controller.currentFrameState

    // Draw image
    CropFrameDrawer.drawImage(this, state)

    // Draw overlay
    CropFrameDrawer.drawOverlay(
        drawScope = this,
        state = state,
        overlayColor = Color.Black.copy(alpha = 0.7f),
        gridLinesType = GridLinesType.GRID
    )

    // Draw crop rectangle
    CropFrameDrawer.drawCropRectangle(
        drawScope = this,
        state = state,
        color = Color.White,
        strokeWidth = 2.dp.toPx()
    )

    // Draw gridlines
    CropFrameDrawer.drawGridlines(
        drawScope = this,
        state = state,
        color = Color.White.copy(alpha = 0.5f),
        gridLinesType = GridLinesType.GRID
    )

    // Draw handles
    CropFrameDrawer.drawHandles(
        drawScope = this,
        state = state,
        color = Color.White,
        cropShape = CropShape.FreeForm
    )
}
```

#### Custom Handle Styles

```kotlin
// Handles with outline
CropFrameDrawer.drawHandlesWithOutline(
    drawScope = this,
    state = state,
    fillColor = Color.White,
    strokeColor = Color.Black,
    strokeWidth = 1.dp.toPx(),
    cropShape = cropShape
)

// Corner bracket handles (L-shaped)
CropFrameDrawer.drawCornerBrackets(
    drawScope = this,
    state = state,
    color = Color.White,
    bracketLength = 20.dp.toPx(),
    strokeWidth = 3.dp.toPx()
)
```

#### DrawScope Extensions

```kotlin
Canvas(modifier = Modifier.fillMaxSize()) {
    // Extension function for convenience
    drawCropFrame(controller)

    // Or with explicit state
    drawCropFrame(
        state = controller.currentFrameState,
        colors = controller.cropColors,
        options = controller.cropOptions
    )
}
```

---

### Programmatic Control

#### Moving the Crop Rectangle

```kotlin
// Move to a specific center point
controller.moveCropTo(Offset(200f, 300f))

// Move by an offset
controller.moveCropBy(Offset(50f, -30f))
```

#### Setting the Crop Rectangle

```kotlin
// Set a specific crop rectangle
controller.setCropRect(
    Rect(
        left = 100f,
        top = 100f,
        right = 400f,
        bottom = 400f
    )
)

// Reset to initial state
controller.resetCrop()
```

#### Checking Positions

```kotlin
// Find handle at position
val handle = controller.findHandleAt(touchOffset, padding = 10f)
when (handle) {
    HandlePosition.TOP_LEFT -> { /* Handle top-left */ }
    HandlePosition.TOP_RIGHT -> { /* Handle top-right */ }
    // ... etc
    null -> { /* No handle at position */ }
}

// Check if inside crop rect
if (controller.isInsideCropRect(offset)) {
    // Point is inside crop area
}

// Check if inside image bounds
if (controller.isInsideImageBounds(offset)) {
    // Point is inside image
}
```

---

## State Callbacks

### Using Composable Observers

```kotlin
@Composable
fun CropScreenWithCallbacks(controller: CropController) {
    // Observe all state changes
    ObserveCropState(controller, cropStateCallback(
        onCropRectChanged = { rect ->
            println("Crop rect: $rect")
        },
        onDragStarted = {
            println("Started dragging")
        },
        onDragEnded = {
            println("Stopped dragging")
        },
        onStateChanged = { state ->
            println("State updated")
        }
    ))

    // Or observe specific changes
    ObserveCropRect(controller) { rect ->
        println("Crop rect changed: $rect")
    }

    ObserveDragState(
        controller = controller,
        onDragStart = { println("Drag started") },
        onDragEnd = { println("Drag ended") }
    )

    ImageCropper(cropController = controller)
}
```

### Using Builder Pattern

```kotlin
val callback = CropStateCallbackBuilder()
    .onCropRectChanged { rect ->
        updatePreview(rect)
    }
    .onDragStarted {
        showDragIndicator()
    }
    .onDragEnded {
        hideDragIndicator()
    }
    .onStateChanged { state ->
        logState(state)
    }
    .build()

ObserveCropState(controller, callback)
```

---

## Zoom and Pan

CropKit provides utilities for implementing zoom and pan functionality in custom crop views.

### Basic Zoom/Pan Setup

```kotlin
import com.tanishranjan.cropkit.CropZoomHandler.cropZoomPan

@Composable
fun ZoomableCropView(controller: CropController) {
    var transformState by remember { mutableStateOf(CropTransformState.Default) }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .cropTransformGestures(
                state = transformState,
                onStateChange = { transformState = it },
                zoomEnabled = true,
                panEnabled = true
            )
    ) {
        // Apply transformations
        withTransform({
            scale(transformState.scale)
            translate(transformState.offset.x, transformState.offset.y)
        }) {
            drawCropFrame(controller)
        }
    }
}
```

### CropTransformState

```kotlin
data class CropTransformState(
    val scale: Float = 1f,           // Current zoom level
    val offset: Offset = Offset.Zero, // Pan offset
    val rotation: Float = 0f,         // Rotation angle
    val minScale: Float = 0.5f,       // Min zoom limit
    val maxScale: Float = 4f          // Max zoom limit
)

// Convenience properties
transformState.isZoomedIn          // scale > 1
transformState.isZoomedOut         // scale < 1
transformState.isAtOriginalScale   // scale == 1

// Transformation methods
val newState = transformState.zoom(1.5f)     // Apply zoom
val newState = transformState.pan(offset)    // Apply pan
val newState = transformState.rotate(45f)    // Apply rotation
val newState = transformState.reset()        // Reset to defaults
```

### Individual Gesture Modifiers

```kotlin
// Zoom only
Modifier.cropZoom(
    onZoom = { zoomFactor -> /* Handle zoom */ }
)

// Pan only
Modifier.cropPan(
    onPan = { panOffset -> /* Handle pan */ }
)

// Combined with all options
Modifier.cropZoomPan(
    onZoom = { zoom -> },
    onPan = { pan -> },
    onRotate = { rotation -> },
    enabled = true
)
```

---

## API Reference

### Classes

| Class | Description |
|-------|-------------|
| `CropController` | Main controller for crop operations |
| `CropFrameState` | Public state representation |
| `CropOptions` | Configuration options |
| `CropColors` | Color customization |
| `CropDefaults` | Default factory functions |
| `CropFrameDrawer` | Drawing utilities |
| `CropGestureHandler` | Gesture handling utilities |
| `CropZoomHandler` | Zoom and pan gesture utilities |
| `CropTransformState` | State holder for zoom/pan transformations |
| `HandlesRect` | Handle positions container |

### Enums

| Enum | Values |
|------|--------|
| `HandlePosition` | TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, TOP, BOTTOM, LEFT, RIGHT |
| `GridLinesType` | GRID, CIRCLE, GRID_AND_CIRCLE, CROSSHAIR |
| `GridLinesVisibility` | ALWAYS, ON_TOUCH, NEVER |

### Sealed Classes

| Sealed Class | Options |
|--------------|---------|
| `CropShape` | FreeForm, Original, AspectRatio(ratio: Float) |

### CropRatio Constants

| Constant | Value |
|----------|-------|
| `CropRatio.SQUARE` | 1:1 |
| `CropRatio.PORTRAIT_9_16` | 9:16 |
| `CropRatio.LANDSCAPE_16_9` | 16:9 |
| `CropRatio.PORTRAIT_4_5` | 4:5 |
| `CropRatio.LANDSCAPE_5_4` | 5:4 |
| `CropRatio.PORTRAIT_3_4` | 3:4 |
| `CropRatio.LANDSCAPE_4_3` | 4:3 |
| `CropRatio.PORTRAIT_2_3` | 2:3 |
| `CropRatio.LANDSCAPE_3_2` | 3:2 |
| `CropRatio.PORTRAIT_5_7` | 5:7 |
| `CropRatio.LANDSCAPE_7_5` | 7:5 |
| `CropRatio.PORTRAIT_1_2` | 1:2 |
| `CropRatio.LANDSCAPE_2_1` | 2:1 |

---

## Complete Custom View Example

```kotlin
@Composable
fun FullyCustomCropView(bitmap: Bitmap) {
    val controller = rememberCropController(
        bitmap = bitmap,
        cropOptions = CropDefaults.cropOptions(
            cropShape = CropShape.FreeForm,
            gridLinesVisibility = GridLinesVisibility.ON_TOUCH
        ),
        cropColors = CropDefaults.cropColors()
    )

    val state by controller.frameStateFlow.collectAsStateWithLifecycle()

    // Observe changes
    ObserveCropRect(controller) { rect ->
        // Update your UI based on crop rect
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Custom crop canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .cropInteraction(controller)
        ) {
            // Custom drawing
            CropFrameDrawer.drawImage(this, state)
            CropFrameDrawer.drawOverlay(
                this, state,
                Color.Black.copy(alpha = 0.6f),
                GridLinesType.GRID
            )
            CropFrameDrawer.drawCropRectangle(this, state, Color.White)

            if (state.isGridlinesVisible) {
                CropFrameDrawer.drawGridlines(
                    this, state,
                    Color.White.copy(alpha = 0.5f),
                    GridLinesType.GRID
                )
            }

            // Custom corner brackets instead of handles
            CropFrameDrawer.drawCornerBrackets(
                this, state,
                Color.White,
                bracketLength = 24.dp.toPx()
            )
        }

        // Control buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = { controller.rotateAntiClockwise() }) {
                Icon(Icons.Default.RotateLeft, "Rotate Left")
            }
            IconButton(onClick = { controller.rotateClockwise() }) {
                Icon(Icons.Default.RotateRight, "Rotate Right")
            }
            IconButton(onClick = { controller.flipHorizontally() }) {
                Icon(Icons.Default.Flip, "Flip")
            }
            IconButton(onClick = { controller.resetCrop() }) {
                Icon(Icons.Default.Refresh, "Reset")
            }
        }

        Button(
            onClick = {
                val cropped = controller.crop()
                // Use cropped bitmap
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crop Image")
        }
    }
}
```
