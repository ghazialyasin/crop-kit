package com.tanishranjan.cropkit

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.toSize

/**
 * Provides gesture handling utilities for building custom crop views.
 * This object contains modifier extensions and helper functions for
 * integrating crop gestures into custom Compose layouts.
 *
 * ## Basic Usage
 * ```kotlin
 * @Composable
 * fun CustomCropView(controller: CropController) {
 *     Canvas(
 *         modifier = Modifier
 *             .fillMaxSize()
 *             .cropGestures(controller)
 *             .onCropSizeChanged(controller)
 *     ) {
 *         // Custom drawing logic
 *     }
 * }
 * ```
 *
 * ## Manual Gesture Handling
 * ```kotlin
 * Canvas(
 *     modifier = Modifier
 *         .pointerInput(Unit) {
 *             detectDragGestures(
 *                 onDragStart = { controller.onDragStart(it) },
 *                 onDrag = { change, amount ->
 *                     change.consume()
 *                     controller.onDrag(amount)
 *                 },
 *                 onDragEnd = { controller.onDragEnd() }
 *             )
 *         }
 * )
 * ```
 */
object CropGestureHandler {

    /**
     * Adds crop gesture detection to a Composable.
     * This modifier handles drag gestures and forwards them to the controller.
     *
     * @param controller The [CropController] to receive gesture events.
     * @param enabled Whether gesture detection is enabled. Default is true.
     * @return A [Modifier] with crop gesture handling.
     */
    fun Modifier.cropGestures(
        controller: CropController,
        enabled: Boolean = true
    ): Modifier = if (enabled) {
        this.pointerInput(controller) {
            detectDragGestures(
                onDragStart = { offset ->
                    controller.onDragStart(offset)
                },
                onDragEnd = {
                    controller.onDragEnd()
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    controller.onDrag(dragAmount)
                }
            )
        }
    } else {
        this
    }

    /**
     * Adds size change detection to a Composable.
     * This modifier notifies the controller when the view size changes.
     *
     * @param controller The [CropController] to notify of size changes.
     * @return A [Modifier] with size change detection.
     */
    fun Modifier.onCropSizeChanged(controller: CropController): Modifier =
        this.onSizeChanged { size ->
            controller.updateCanvasSize(size.toSize())
        }

    /**
     * Combines both gesture handling and size change detection.
     * This is a convenience modifier that applies both [cropGestures] and [onCropSizeChanged].
     *
     * @param controller The [CropController] to connect.
     * @param gesturesEnabled Whether gesture detection is enabled. Default is true.
     * @return A [Modifier] with full crop interaction support.
     */
    fun Modifier.cropInteraction(
        controller: CropController,
        gesturesEnabled: Boolean = true
    ): Modifier = this
        .onCropSizeChanged(controller)
        .cropGestures(controller, gesturesEnabled)
}

/**
 * Callback interface for crop gesture events.
 * Implement this interface for fine-grained control over gesture handling.
 */
interface CropGestureCallback {
    /**
     * Called when a drag gesture starts.
     *
     * @param offset The starting position in canvas coordinates.
     * @param handle The handle being touched, or null if touching the crop area.
     */
    fun onDragStarted(offset: Offset, handle: HandlePosition?)

    /**
     * Called during a drag gesture.
     *
     * @param dragAmount The amount of movement since the last callback.
     */
    fun onDragging(dragAmount: Offset)

    /**
     * Called when a drag gesture ends.
     */
    fun onDragEnded()
}

/**
 * A simple implementation of [CropGestureCallback] with lambda callbacks.
 *
 * @param onStarted Called when drag starts.
 * @param onDragging Called during drag.
 * @param onEnded Called when drag ends.
 */
class SimpleCropGestureCallback(
    private val onStarted: (Offset, HandlePosition?) -> Unit = { _, _ -> },
    private val onDragging: (Offset) -> Unit = {},
    private val onEnded: () -> Unit = {}
) : CropGestureCallback {

    override fun onDragStarted(offset: Offset, handle: HandlePosition?) {
        onStarted(offset, handle)
    }

    override fun onDragging(dragAmount: Offset) {
        onDragging(dragAmount)
    }

    override fun onDragEnded() {
        onEnded()
    }
}

/**
 * Creates a [Modifier] that wraps gesture events with a callback.
 * This allows intercepting gesture events while still forwarding them to the controller.
 *
 * @param controller The [CropController] to receive gesture events.
 * @param callback The [CropGestureCallback] to receive gesture notifications.
 * @param enabled Whether gesture detection is enabled.
 * @return A [Modifier] with callback-wrapped gesture handling.
 */
fun Modifier.cropGesturesWithCallback(
    controller: CropController,
    callback: CropGestureCallback,
    enabled: Boolean = true
): Modifier = if (enabled) {
    this.pointerInput(controller, callback) {
        detectDragGestures(
            onDragStart = { offset ->
                val handle = controller.findHandleAt(
                    offset,
                    controller.cropOptions.touchPadding.toPx()
                )
                callback.onDragStarted(offset, handle)
                controller.onDragStart(offset)
            },
            onDragEnd = {
                callback.onDragEnded()
                controller.onDragEnd()
            },
            onDrag = { change, dragAmount ->
                change.consume()
                callback.onDragging(dragAmount)
                controller.onDrag(dragAmount)
            }
        )
    }
} else {
    this
}
