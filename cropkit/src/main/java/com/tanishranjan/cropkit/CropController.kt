package com.tanishranjan.cropkit

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.tanishranjan.cropkit.internal.CropStateManager
import com.tanishranjan.cropkit.internal.CropStateChangeActions
import com.tanishranjan.cropkit.internal.DragHandle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * CropController is the main class that is used to interact with the [ImageCropper]
 * and provides comprehensive API for building custom crop views.
 *
 * ## Basic Usage with ImageCropper
 * ```kotlin
 * val controller = rememberCropController(
 *     bitmap = myBitmap,
 *     cropOptions = CropDefaults.cropOptions(),
 *     cropColors = CropDefaults.cropColors()
 * )
 *
 * ImageCropper(
 *     cropController = controller,
 *     modifier = Modifier.fillMaxSize()
 * )
 *
 * // Crop the image
 * val croppedBitmap = controller.crop()
 * ```
 *
 * ## Custom View Usage
 * ```kotlin
 * // Observe state changes
 * val state by controller.frameStateFlow.collectAsStateWithLifecycle()
 *
 * // Or get current state directly
 * val currentState = controller.currentFrameState
 *
 * // Handle gestures manually
 * controller.onDragStart(offset)
 * controller.onDrag(dragAmount)
 * controller.onDragEnd()
 *
 * // Programmatic control
 * controller.setCropRect(newRect)
 * controller.moveCropTo(newCenter)
 * controller.resetCrop()
 * ```
 *
 * @param bitmap The bitmap that needs to be cropped.
 * @param cropOptions The options that are used to configure the ImageCropper.
 * @param cropColors The colors that are used to style the ImageCropper.
 */
class CropController(
    bitmap: Bitmap,
    val cropOptions: CropOptions,
    val cropColors: CropColors
) {

    private val stateManager: CropStateManager = CropStateManager(
        bitmap = bitmap,
        cropShape = cropOptions.cropShape,
        contentScale = cropOptions.contentScale,
        gridLinesVisibility = cropOptions.gridLinesVisibility,
        handleRadius = cropOptions.handleRadius,
        touchPadding = cropOptions.touchPadding
    )

    /**
     * State flow of the ImageCropper current state.
     * For internal use by ImageCropper composable.
     */
    internal val state = stateManager.state

    // ==================== State Observation API ====================

    /**
     * Observable flow of the crop frame state.
     * Use this to observe state changes in custom views.
     *
     * Example:
     * ```kotlin
     * val state by controller.frameStateFlow.collectAsStateWithLifecycle()
     *
     * Canvas(modifier) {
     *     state.imageBitmap?.let { drawImage(it, state.imageRect.topLeft) }
     *     drawRect(color, state.cropRect.topLeft, state.cropRect.size)
     * }
     * ```
     */
    val frameStateFlow: Flow<CropFrameState>
        get() = state.map { internalState ->
            CropFrameState(
                bitmap = internalState.bitmap,
                imageBitmap = internalState.imageBitmap,
                cropRect = internalState.cropRect,
                imageRect = internalState.imageRect,
                handles = internalState.handles,
                canvasSize = internalState.canvasSize,
                isDragging = internalState.isDragging,
                isGridlinesVisible = internalState.gridlinesActive,
                aspectRatio = internalState.aspectRatio
            )
        }

    /**
     * Returns the current crop frame state snapshot.
     * Use this for immediate state access when you don't need reactivity.
     */
    val currentFrameState: CropFrameState
        get() = state.value.let { internalState ->
            CropFrameState(
                bitmap = internalState.bitmap,
                imageBitmap = internalState.imageBitmap,
                cropRect = internalState.cropRect,
                imageRect = internalState.imageRect,
                handles = internalState.handles,
                canvasSize = internalState.canvasSize,
                isDragging = internalState.isDragging,
                isGridlinesVisible = internalState.gridlinesActive,
                aspectRatio = internalState.aspectRatio
            )
        }

    /**
     * Returns the current crop rectangle.
     */
    val cropRect: Rect
        get() = state.value.cropRect

    /**
     * Returns the current image display rectangle.
     */
    val imageRect: Rect
        get() = state.value.imageRect

    /**
     * Returns whether the user is currently dragging.
     */
    val isDragging: Boolean
        get() = state.value.isDragging

    /**
     * Returns the current aspect ratio constraint (0 for free-form).
     */
    val aspectRatio: Float
        get() = state.value.aspectRatio

    // ==================== Crop Operations ====================

    /**
     * Returns the cropped bitmap based on the current crop rectangle.
     *
     * @return The cropped portion of the original bitmap.
     */
    fun crop(): Bitmap = stateManager.crop()

    // ==================== Image Transformations ====================

    /**
     * Rotates the bitmap clockwise by 90 degrees.
     * This will reset the crop rectangle to fit the new image dimensions.
     */
    fun rotateClockwise() = stateManager.rotateClockwise()

    /**
     * Rotates the bitmap anti-clockwise by 90 degrees.
     * This will reset the crop rectangle to fit the new image dimensions.
     */
    fun rotateAntiClockwise() = stateManager.rotateAntiClockwise()

    /**
     * Flips the bitmap horizontally (mirror effect).
     * This will reset the crop rectangle to fit the new image dimensions.
     */
    fun flipHorizontally() = stateManager.flipHorizontally()

    /**
     * Flips the bitmap vertically.
     * This will reset the crop rectangle to fit the new image dimensions.
     */
    fun flipVertically() = stateManager.flipVertically()

    // ==================== Gesture Handling API ====================

    /**
     * Notifies the controller that a drag gesture has started.
     * Call this from your custom view when the user starts touching the screen.
     *
     * @param offset The starting position of the drag in canvas coordinates.
     */
    fun onDragStart(offset: Offset) {
        stateManager.onDragStart(offset)
    }

    /**
     * Notifies the controller of drag movement.
     * Call this from your custom view during drag gestures.
     *
     * @param dragAmount The amount of movement since the last onDrag call.
     */
    fun onDrag(dragAmount: Offset) {
        stateManager.onDrag(dragAmount)
    }

    /**
     * Notifies the controller that a drag gesture has ended.
     * Call this from your custom view when the user lifts their finger.
     */
    fun onDragEnd() {
        stateManager.onDragEnd()
    }

    /**
     * Updates the canvas size.
     * Call this when your custom view's size changes.
     *
     * @param size The new canvas size.
     */
    fun updateCanvasSize(size: Size) {
        stateManager.updateCanvasSize(size)
    }

    // ==================== Programmatic Control API ====================

    /**
     * Moves the crop rectangle to center on the specified point.
     * The rectangle will be constrained to stay within image bounds.
     *
     * @param center The new center point for the crop rectangle.
     */
    fun moveCropTo(center: Offset) {
        val currentRect = state.value.cropRect
        val imageRect = state.value.imageRect

        val halfWidth = currentRect.width / 2
        val halfHeight = currentRect.height / 2

        val newLeft = (center.x - halfWidth)
            .coerceIn(imageRect.left, imageRect.right - currentRect.width)
        val newTop = (center.y - halfHeight)
            .coerceIn(imageRect.top, imageRect.bottom - currentRect.height)

        stateManager.setCropRect(
            Rect(
                left = newLeft,
                top = newTop,
                right = newLeft + currentRect.width,
                bottom = newTop + currentRect.height
            )
        )
    }

    /**
     * Moves the crop rectangle by the specified offset.
     * The rectangle will be constrained to stay within image bounds.
     *
     * @param offset The offset to move the crop rectangle by.
     */
    fun moveCropBy(offset: Offset) {
        val currentRect = state.value.cropRect
        moveCropTo(Offset(currentRect.center.x + offset.x, currentRect.center.y + offset.y))
    }

    /**
     * Sets the crop rectangle to the specified rectangle.
     * The rectangle will be validated and constrained to image bounds.
     *
     * Note: For aspect ratio constrained crop shapes, the rectangle will be
     * adjusted to maintain the aspect ratio.
     *
     * @param rect The new crop rectangle in canvas coordinates.
     */
    fun setCropRect(rect: Rect) {
        stateManager.setCropRect(rect)
    }

    /**
     * Resets the crop rectangle to its initial state based on the crop shape.
     * - For FreeForm: fills the entire image area
     * - For AspectRatio/Original: centered rectangle maintaining the aspect ratio
     */
    fun resetCrop() {
        stateManager.resetCropRect()
    }

    /**
     * Finds which handle (if any) is at the given position.
     * Useful for custom views to determine what the user is interacting with.
     *
     * @param offset The position to check in canvas coordinates.
     * @param padding Additional padding around handles for easier touch detection.
     * @return The [HandlePosition] at the given position, or null if no handle.
     */
    fun findHandleAt(offset: Offset, padding: Float = 0f): HandlePosition? {
        return currentFrameState.findHandleAt(offset, padding)
    }

    /**
     * Checks if the given position is inside the crop rectangle.
     *
     * @param offset The position to check in canvas coordinates.
     * @return True if the position is inside the crop rectangle.
     */
    fun isInsideCropRect(offset: Offset): Boolean {
        return currentFrameState.isInsideCropRect(offset)
    }

    /**
     * Checks if the given position is inside the image bounds.
     *
     * @param offset The position to check in canvas coordinates.
     * @return True if the position is inside the image bounds.
     */
    fun isInsideImageBounds(offset: Offset): Boolean {
        return currentFrameState.isInsideImageBounds(offset)
    }

    // ==================== Internal Methods ====================

    internal fun onStateChange(action: CropStateChangeActions) {
        when (action) {
            is CropStateChangeActions.DragStart -> stateManager.onDragStart(action.offset)
            is CropStateChangeActions.DragEnd -> stateManager.onDragEnd()
            is CropStateChangeActions.DragBy -> stateManager.onDrag(action.offset)
            is CropStateChangeActions.CanvasSizeChanged -> stateManager.updateCanvasSize(action.size)
        }
    }

    companion object {
        /**
         * Converts a [HandlePosition] to the internal [DragHandle] type.
         */
        internal fun HandlePosition.toDragHandle(): DragHandle = when (this) {
            HandlePosition.TOP_LEFT -> DragHandle.TopLeft
            HandlePosition.TOP_RIGHT -> DragHandle.TopRight
            HandlePosition.BOTTOM_LEFT -> DragHandle.BottomLeft
            HandlePosition.BOTTOM_RIGHT -> DragHandle.BottomRight
            HandlePosition.TOP -> DragHandle.Top
            HandlePosition.BOTTOM -> DragHandle.Bottom
            HandlePosition.LEFT -> DragHandle.Left
            HandlePosition.RIGHT -> DragHandle.Right
        }
    }
}
