package com.tanishranjan.cropkit

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Provides zoom and pan gesture handling utilities for crop views.
 * This object contains modifier extensions for integrating zoom/pan
 * gestures into custom Compose layouts.
 *
 * ## Basic Usage
 * ```kotlin
 * @Composable
 * fun ZoomableCropView(controller: CropController) {
 *     var scale by remember { mutableFloatStateOf(1f) }
 *     var offset by remember { mutableStateOf(Offset.Zero) }
 *
 *     Canvas(
 *         modifier = Modifier
 *             .fillMaxSize()
 *             .cropZoomPan(
 *                 onZoom = { zoom -> scale *= zoom },
 *                 onPan = { pan -> offset += pan }
 *             )
 *     ) {
 *         // Apply transformations
 *         scale(scale) {
 *             translate(offset.x, offset.y) {
 *                 drawCropFrame(controller)
 *             }
 *         }
 *     }
 * }
 * ```
 */
object CropZoomHandler {

    /**
     * Default minimum zoom scale.
     */
    const val DEFAULT_MIN_ZOOM = 0.5f

    /**
     * Default maximum zoom scale.
     */
    const val DEFAULT_MAX_ZOOM = 4f

    /**
     * Adds zoom and pan gesture detection to a Composable.
     *
     * @param onZoom Called when zoom gesture is detected with the zoom factor.
     * @param onPan Called when pan gesture is detected with the pan offset.
     * @param onRotate Called when rotation gesture is detected with the rotation angle.
     * @param enabled Whether gesture detection is enabled.
     * @return A [Modifier] with zoom/pan gesture handling.
     */
    fun Modifier.cropZoomPan(
        onZoom: (Float) -> Unit = {},
        onPan: (Offset) -> Unit = {},
        onRotate: (Float) -> Unit = {},
        enabled: Boolean = true
    ): Modifier = if (enabled) {
        this.pointerInput(Unit) {
            detectTransformGestures { _, pan, zoom, rotation ->
                onZoom(zoom)
                onPan(pan)
                onRotate(rotation)
            }
        }
    } else {
        this
    }

    /**
     * Adds zoom gesture detection only.
     *
     * @param onZoom Called when zoom gesture is detected.
     * @param enabled Whether gesture detection is enabled.
     * @return A [Modifier] with zoom gesture handling.
     */
    fun Modifier.cropZoom(
        onZoom: (Float) -> Unit,
        enabled: Boolean = true
    ): Modifier = cropZoomPan(
        onZoom = onZoom,
        enabled = enabled
    )

    /**
     * Adds pan gesture detection only.
     *
     * @param onPan Called when pan gesture is detected.
     * @param enabled Whether gesture detection is enabled.
     * @return A [Modifier] with pan gesture handling.
     */
    fun Modifier.cropPan(
        onPan: (Offset) -> Unit,
        enabled: Boolean = true
    ): Modifier = cropZoomPan(
        onPan = onPan,
        enabled = enabled
    )
}

/**
 * State holder for zoom and pan transformations.
 *
 * @param scale The current zoom scale (1f = original size).
 * @param offset The current pan offset.
 * @param rotation The current rotation angle in degrees.
 * @param minScale The minimum allowed zoom scale.
 * @param maxScale The maximum allowed zoom scale.
 */
data class CropTransformState(
    val scale: Float = 1f,
    val offset: Offset = Offset.Zero,
    val rotation: Float = 0f,
    val minScale: Float = CropZoomHandler.DEFAULT_MIN_ZOOM,
    val maxScale: Float = CropZoomHandler.DEFAULT_MAX_ZOOM
) {
    /**
     * Whether the view is currently zoomed in.
     */
    val isZoomedIn: Boolean get() = scale > 1f

    /**
     * Whether the view is currently zoomed out.
     */
    val isZoomedOut: Boolean get() = scale < 1f

    /**
     * Whether the view is at its original scale.
     */
    val isAtOriginalScale: Boolean get() = scale == 1f

    /**
     * Creates a new state with the zoom applied.
     *
     * @param zoomFactor The factor to multiply the current scale by.
     * @return A new [CropTransformState] with the zoom applied.
     */
    fun zoom(zoomFactor: Float): CropTransformState {
        val newScale = (scale * zoomFactor).coerceIn(minScale, maxScale)
        return copy(scale = newScale)
    }

    /**
     * Creates a new state with the pan applied.
     *
     * @param panOffset The offset to add to the current offset.
     * @return A new [CropTransformState] with the pan applied.
     */
    fun pan(panOffset: Offset): CropTransformState {
        return copy(offset = offset + panOffset)
    }

    /**
     * Creates a new state with the rotation applied.
     *
     * @param angle The angle to add to the current rotation.
     * @return A new [CropTransformState] with the rotation applied.
     */
    fun rotate(angle: Float): CropTransformState {
        return copy(rotation = rotation + angle)
    }

    /**
     * Resets the transformation state to defaults.
     *
     * @return A new [CropTransformState] with default values.
     */
    fun reset(): CropTransformState {
        return copy(scale = 1f, offset = Offset.Zero, rotation = 0f)
    }

    companion object {
        /**
         * Creates a default transformation state.
         */
        val Default = CropTransformState()
    }
}

/**
 * Extension function to apply zoom/pan gestures that update a [CropTransformState].
 *
 * @param state The current transform state.
 * @param onStateChange Called when the state changes.
 * @param zoomEnabled Whether zoom gestures are enabled.
 * @param panEnabled Whether pan gestures are enabled.
 * @param rotationEnabled Whether rotation gestures are enabled.
 * @return A [Modifier] with transform gesture handling.
 */
fun Modifier.cropTransformGestures(
    state: CropTransformState,
    onStateChange: (CropTransformState) -> Unit,
    zoomEnabled: Boolean = true,
    panEnabled: Boolean = true,
    rotationEnabled: Boolean = false
): Modifier = this.pointerInput(state, zoomEnabled, panEnabled, rotationEnabled) {
    detectTransformGestures { _, pan, zoom, rotation ->
        var newState = state

        if (zoomEnabled && zoom != 1f) {
            newState = newState.zoom(zoom)
        }

        if (panEnabled && pan != Offset.Zero) {
            newState = newState.pan(pan)
        }

        if (rotationEnabled && rotation != 0f) {
            newState = newState.rotate(rotation)
        }

        if (newState != state) {
            onStateChange(newState)
        }
    }
}
