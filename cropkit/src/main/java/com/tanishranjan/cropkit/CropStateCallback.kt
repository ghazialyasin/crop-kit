package com.tanishranjan.cropkit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.geometry.Rect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Callback interface for observing crop state changes.
 * Implement this interface to receive notifications about crop operations.
 */
interface CropStateCallback {
    /**
     * Called when the crop rectangle changes.
     *
     * @param cropRect The new crop rectangle.
     */
    fun onCropRectChanged(cropRect: Rect) {}

    /**
     * Called when dragging starts.
     */
    fun onDragStarted() {}

    /**
     * Called when dragging ends.
     */
    fun onDragEnded() {}

    /**
     * Called when the state changes.
     *
     * @param state The new crop frame state.
     */
    fun onStateChanged(state: CropFrameState) {}
}

/**
 * A builder class for creating [CropStateCallback] instances with lambda functions.
 *
 * Example:
 * ```kotlin
 * val callback = CropStateCallbackBuilder()
 *     .onCropRectChanged { rect ->
 *         println("Crop rect changed: $rect")
 *     }
 *     .onDragStarted {
 *         println("Drag started")
 *     }
 *     .build()
 * ```
 */
class CropStateCallbackBuilder {
    private var onCropRectChanged: ((Rect) -> Unit)? = null
    private var onDragStarted: (() -> Unit)? = null
    private var onDragEnded: (() -> Unit)? = null
    private var onStateChanged: ((CropFrameState) -> Unit)? = null

    /**
     * Sets the callback for crop rectangle changes.
     */
    fun onCropRectChanged(callback: (Rect) -> Unit): CropStateCallbackBuilder {
        onCropRectChanged = callback
        return this
    }

    /**
     * Sets the callback for drag start events.
     */
    fun onDragStarted(callback: () -> Unit): CropStateCallbackBuilder {
        onDragStarted = callback
        return this
    }

    /**
     * Sets the callback for drag end events.
     */
    fun onDragEnded(callback: () -> Unit): CropStateCallbackBuilder {
        onDragEnded = callback
        return this
    }

    /**
     * Sets the callback for state changes.
     */
    fun onStateChanged(callback: (CropFrameState) -> Unit): CropStateCallbackBuilder {
        onStateChanged = callback
        return this
    }

    /**
     * Builds the [CropStateCallback] instance.
     */
    fun build(): CropStateCallback = object : CropStateCallback {
        override fun onCropRectChanged(cropRect: Rect) {
            onCropRectChanged?.invoke(cropRect)
        }

        override fun onDragStarted() {
            onDragStarted?.invoke()
        }

        override fun onDragEnded() {
            onDragEnded?.invoke()
        }

        override fun onStateChanged(state: CropFrameState) {
            onStateChanged?.invoke(state)
        }
    }
}

/**
 * Creates a simple [CropStateCallback] with the provided lambda functions.
 *
 * @param onCropRectChanged Called when crop rectangle changes.
 * @param onDragStarted Called when dragging starts.
 * @param onDragEnded Called when dragging ends.
 * @param onStateChanged Called when any state changes.
 * @return A [CropStateCallback] implementation.
 */
fun cropStateCallback(
    onCropRectChanged: ((Rect) -> Unit)? = null,
    onDragStarted: (() -> Unit)? = null,
    onDragEnded: (() -> Unit)? = null,
    onStateChanged: ((CropFrameState) -> Unit)? = null
): CropStateCallback = object : CropStateCallback {
    override fun onCropRectChanged(cropRect: Rect) {
        onCropRectChanged?.invoke(cropRect)
    }

    override fun onDragStarted() {
        onDragStarted?.invoke()
    }

    override fun onDragEnded() {
        onDragEnded?.invoke()
    }

    override fun onStateChanged(state: CropFrameState) {
        onStateChanged?.invoke(state)
    }
}

/**
 * Composable effect that observes crop state changes and invokes the callback.
 *
 * @param controller The [CropController] to observe.
 * @param callback The [CropStateCallback] to invoke on changes.
 *
 * Example:
 * ```kotlin
 * @Composable
 * fun MyCropScreen(controller: CropController) {
 *     ObserveCropState(controller, cropStateCallback(
 *         onCropRectChanged = { rect ->
 *             // Handle crop rect change
 *         },
 *         onDragStarted = {
 *             // Handle drag start
 *         }
 *     ))
 *
 *     ImageCropper(cropController = controller)
 * }
 * ```
 */
@Composable
fun ObserveCropState(
    controller: CropController,
    callback: CropStateCallback
) {
    // Observe crop rect changes
    LaunchedEffect(controller) {
        controller.frameStateFlow
            .map { it.cropRect }
            .distinctUntilChanged()
            .collectLatest { cropRect ->
                callback.onCropRectChanged(cropRect)
            }
    }

    // Observe drag state changes
    LaunchedEffect(controller) {
        var wasDragging = false
        controller.frameStateFlow
            .map { it.isDragging }
            .distinctUntilChanged()
            .collectLatest { isDragging ->
                if (isDragging && !wasDragging) {
                    callback.onDragStarted()
                } else if (!isDragging && wasDragging) {
                    callback.onDragEnded()
                }
                wasDragging = isDragging
            }
    }

    // Observe full state changes
    LaunchedEffect(controller) {
        controller.frameStateFlow
            .collectLatest { state ->
                callback.onStateChanged(state)
            }
    }
}

/**
 * Composable effect for observing crop rectangle changes only.
 *
 * @param controller The [CropController] to observe.
 * @param onChanged Called when the crop rectangle changes.
 */
@Composable
fun ObserveCropRect(
    controller: CropController,
    onChanged: (Rect) -> Unit
) {
    LaunchedEffect(controller) {
        controller.frameStateFlow
            .map { it.cropRect }
            .distinctUntilChanged()
            .collectLatest { cropRect ->
                onChanged(cropRect)
            }
    }
}

/**
 * Composable effect for observing drag state changes.
 *
 * @param controller The [CropController] to observe.
 * @param onDragStart Called when dragging starts.
 * @param onDragEnd Called when dragging ends.
 */
@Composable
fun ObserveDragState(
    controller: CropController,
    onDragStart: () -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    LaunchedEffect(controller) {
        var wasDragging = false
        controller.frameStateFlow
            .map { it.isDragging }
            .distinctUntilChanged()
            .collectLatest { isDragging ->
                if (isDragging && !wasDragging) {
                    onDragStart()
                } else if (!isDragging && wasDragging) {
                    onDragEnd()
                }
                wasDragging = isDragging
            }
    }
}
