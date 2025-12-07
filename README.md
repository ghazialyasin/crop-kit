# Crop Kit 🏜️

Crop Kit is a Jetpack Compose library that allows you to easily crop images. It provides a simple
yet customizable crop composable to style embed it in your app seamlessly.

## ✨ Features

- Choose from a variety of crop shapes including:
    - Free Form: Crop to any desired rectangular size.
    - Original: Maintain image's original aspect ratio during cropping.
    - Aspect Ratio: Specify any custom aspect ratio (1:1, 16:9, 4:3, etc.) for precise and
      consistent cropping.
- Image Transformations:
    - Flip images vertically or horizontally.
    - Rotate images clockwise or anti-clockwise by 90 degrees.
- Customize GridLines:
    - Gridlines can be set to be always visible, be visible on touch or never be visible.
    - Several types of gridlines are available such as crosshair, 3x3 grid, circle, 3x3 grid with
      circle.
- **Custom View API**: Build your own crop UI with full control over state, gestures, and rendering.

## Preview

https://github.com/user-attachments/assets/df19cff9-95fe-415d-bf17-0a8bb4da7a32

## 🚀 Getting Started

1. **Add the JitPack repository to your root build.gradle file:**
    <details open>
    <summary>Kotlin DSL</summary>

    ```gradle
    dependencyResolutionManagement {
        ...
        repositories {
            ...
            maven { setUrl("https://jitpack.io") }
        }
    }
    ```

    </details>

    <details>
    <summary>Groovy DSL</summary>

    ```gradle
    dependencyResolutionManagement {
        ...
        repositories {
            ...
            maven { url 'https://jitpack.io' }
        }
    }
    ```

    </details>

2. **Add the dependency:**
    <details open>
    <summary>Kotlin DSL</summary>

    ```gradle
    dependencies {
        implementation("com.github.Tanish-Ranjan:crop-kit:version")
    }
    ```

    </details>

    <details>
    <summary>Groovy DSL</summary>

    ```gradle
    dependencies {
        implementation 'com.github.Tanish-Ranjan:crop-kit:version'
    }
    ```

    </details>

3. **Use the Composable:**
    ```kotlin
    @Composable
    fun ColumnScope.CropComposable() {
        // Create a crop controller and pass it your image bitmap
        val cropController = rememberCropController(bitmap = mBitmap)
   
        // Pass the controller to the ImageCropper composable
        ImageCropper(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(24.dp),
            cropController = cropController
        )
        
        Button(
            onClick = {
                val croppedBitmap = cropController.crop()
                // Handle the croppedBitmap
            }
        ) {
            Text("Crop")
        }  
    }
    ```

See [demo app](/app) for full implementation.

## 🎨 Custom View API

CropKit provides a comprehensive API for building custom crop views with full control over state, gestures, and rendering.

### State Observation

```kotlin
@Composable
fun CustomCropView(controller: CropController) {
    // Reactive state observation
    val state by controller.frameStateFlow.collectAsStateWithLifecycle()

    // Access crop information
    val cropRect = state.cropRect
    val isDragging = state.isDragging
    val handles = state.handles
}
```

### Custom Drawing

```kotlin
import com.tanishranjan.cropkit.CropGestureHandler.cropInteraction

@Composable
fun CustomCropView(controller: CropController) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .cropInteraction(controller) // Handles gestures + size changes
    ) {
        // Draw using built-in utilities
        drawCropFrame(controller)

        // Or draw individual elements
        CropFrameDrawer.drawImage(this, state)
        CropFrameDrawer.drawOverlay(this, state, overlayColor, gridLinesType)
        CropFrameDrawer.drawCropRectangle(this, state, borderColor)
        CropFrameDrawer.drawCornerBrackets(this, state, Color.White)
    }
}
```

### Programmatic Control

```kotlin
// Move crop rectangle
controller.moveCropTo(Offset(200f, 300f))
controller.moveCropBy(Offset(50f, -30f))

// Set crop rectangle
controller.setCropRect(Rect(100f, 100f, 400f, 400f))

// Reset to initial state
controller.resetCrop()
```

### State Callbacks

```kotlin
@Composable
fun CropScreenWithCallbacks(controller: CropController) {
    ObserveCropState(controller, cropStateCallback(
        onCropRectChanged = { rect -> /* Handle change */ },
        onDragStarted = { /* Handle drag start */ },
        onDragEnded = { /* Handle drag end */ }
    ))

    ImageCropper(cropController = controller)
}
```

For complete API documentation, see [API.md](API.md).

## 📖 API Reference

| Class | Description |
|-------|-------------|
| `CropController` | Main controller for crop operations |
| `CropFrameState` | Public state representation |
| `CropFrameDrawer` | Drawing utilities for custom views |
| `CropGestureHandler` | Gesture handling utilities |
| `CropOptions` | Configuration options |
| `CropColors` | Color customization |

## 🤝 Contributing

We welcome contributions! Please read our [Contributing Guide](CONTRIBUTING.md) for more information
on how to get involved.

## 📄 License

This project is licensed under the [MIT License](LICENSE).
