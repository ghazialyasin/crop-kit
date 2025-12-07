package com.tanishranjan.cropkit

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap

/**
 * Represents the current state of the crop frame.
 * This is the public API for accessing crop state information
 * when building custom crop views.
 *
 * @param bitmap The current bitmap being cropped.
 * @param imageBitmap The Compose-compatible ImageBitmap for rendering.
 * @param cropRect The current crop rectangle in canvas coordinates.
 * @param imageRect The image display rectangle in canvas coordinates.
 * @param handles The handle rectangles for the crop frame.
 * @param canvasSize The current canvas size.
 * @param isDragging Whether the user is currently dragging.
 * @param isGridlinesVisible Whether gridlines should be visible.
 * @param aspectRatio The current aspect ratio constraint (0 for free-form).
 */
data class CropFrameState(
    val bitmap: Bitmap,
    val imageBitmap: ImageBitmap?,
    val cropRect: Rect,
    val imageRect: Rect,
    val handles: HandlesRect,
    val canvasSize: Size,
    val isDragging: Boolean,
    val isGridlinesVisible: Boolean,
    val aspectRatio: Float
) {
    /**
     * The top-left corner of the crop rectangle.
     */
    val cropTopLeft: Offset get() = cropRect.topLeft

    /**
     * The size of the crop rectangle.
     */
    val cropSize: Size get() = cropRect.size

    /**
     * The width of the crop rectangle.
     */
    val cropWidth: Float get() = cropRect.width

    /**
     * The height of the crop rectangle.
     */
    val cropHeight: Float get() = cropRect.height

    /**
     * The center point of the crop rectangle.
     */
    val cropCenter: Offset get() = cropRect.center

    /**
     * Whether the crop shape is constrained to an aspect ratio.
     */
    val hasAspectRatioConstraint: Boolean get() = aspectRatio > 0f

    /**
     * Checks if a given point is inside the crop rectangle.
     *
     * @param offset The point to check.
     * @return True if the point is inside the crop rectangle.
     */
    fun isInsideCropRect(offset: Offset): Boolean {
        return offset.x >= cropRect.left && offset.x <= cropRect.right &&
                offset.y >= cropRect.top && offset.y <= cropRect.bottom
    }

    /**
     * Checks if a given point is inside the image bounds.
     *
     * @param offset The point to check.
     * @return True if the point is inside the image bounds.
     */
    fun isInsideImageBounds(offset: Offset): Boolean {
        return offset.x >= imageRect.left && offset.x <= imageRect.right &&
                offset.y >= imageRect.top && offset.y <= imageRect.bottom
    }

    /**
     * Finds which handle (if any) contains the given point.
     *
     * @param offset The point to check.
     * @param padding Additional padding around handles for easier touch detection.
     * @return The [HandlePosition] at the given point, or null if no handle is at that position.
     */
    fun findHandleAt(offset: Offset, padding: Float = 0f): HandlePosition? {
        val allHandles = listOf(
            handles.topLeft to HandlePosition.TOP_LEFT,
            handles.topRight to HandlePosition.TOP_RIGHT,
            handles.bottomLeft to HandlePosition.BOTTOM_LEFT,
            handles.bottomRight to HandlePosition.BOTTOM_RIGHT,
            handles.top to HandlePosition.TOP,
            handles.bottom to HandlePosition.BOTTOM,
            handles.left to HandlePosition.LEFT,
            handles.right to HandlePosition.RIGHT
        )

        for ((handleRect, position) in allHandles) {
            val paddedRect = Rect(
                left = handleRect.left - padding,
                top = handleRect.top - padding,
                right = handleRect.right + padding,
                bottom = handleRect.bottom + padding
            )
            if (offset.x >= paddedRect.left && offset.x <= paddedRect.right &&
                offset.y >= paddedRect.top && offset.y <= paddedRect.bottom
            ) {
                return position
            }
        }
        return null
    }

    companion object {
        /**
         * Creates an empty/initial CropFrameState.
         */
        fun empty(bitmap: Bitmap): CropFrameState = CropFrameState(
            bitmap = bitmap,
            imageBitmap = null,
            cropRect = Rect.Zero,
            imageRect = Rect.Zero,
            handles = HandlesRect(),
            canvasSize = Size.Zero,
            isDragging = false,
            isGridlinesVisible = false,
            aspectRatio = 0f
        )
    }
}
