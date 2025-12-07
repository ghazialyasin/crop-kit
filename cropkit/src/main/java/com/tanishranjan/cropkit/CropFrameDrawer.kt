package com.tanishranjan.cropkit

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

/**
 * Utility object for drawing crop frame elements in custom views.
 * Provides drawing functions that can be used within a [DrawScope] (Canvas).
 *
 * ## Basic Usage
 * ```kotlin
 * Canvas(modifier = Modifier.fillMaxSize()) {
 *     val state = controller.currentFrameState
 *     val colors = controller.cropColors
 *     val options = controller.cropOptions
 *
 *     // Draw all crop elements
 *     CropFrameDrawer.drawAll(
 *         drawScope = this,
 *         state = state,
 *         colors = colors,
 *         options = options
 *     )
 * }
 * ```
 *
 * ## Individual Element Drawing
 * ```kotlin
 * Canvas(modifier) {
 *     // Draw only specific elements
 *     CropFrameDrawer.drawImage(this, state)
 *     CropFrameDrawer.drawOverlay(this, state, colors.overlay, options.gridLinesType)
 *     CropFrameDrawer.drawCropRectangle(this, state, colors.cropRectangle)
 *     CropFrameDrawer.drawHandles(this, state, colors.handle, options.cropShape)
 * }
 * ```
 */
object CropFrameDrawer {

    /**
     * Draws all crop frame elements in the correct order.
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     * @param colors The [CropColors] to use for styling.
     * @param options The [CropOptions] for configuration.
     */
    fun drawAll(
        drawScope: DrawScope,
        state: CropFrameState,
        colors: CropColors,
        options: CropOptions
    ) {
        with(drawScope) {
            drawImage(this, state)

            val overlayColor = if (state.isDragging) colors.overlayActive else colors.overlay
            drawOverlay(this, state, overlayColor, options.gridLinesType)

            drawCropRectangle(this, state, colors.cropRectangle)

            if (state.isGridlinesVisible) {
                drawGridlines(this, state, colors.gridlines, options.gridLinesType)
            }

            drawHandles(this, state, colors.handle, options.cropShape)
        }
    }

    /**
     * Draws the image bitmap.
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     */
    fun drawImage(drawScope: DrawScope, state: CropFrameState) {
        state.imageBitmap?.let { imageBitmap ->
            drawScope.drawImage(
                image = imageBitmap,
                topLeft = state.imageRect.topLeft
            )
        }
    }

    /**
     * Draws the dark overlay outside the crop area.
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     * @param overlayColor The color of the overlay.
     * @param gridLinesType The type of gridlines (affects overlay shape).
     */
    fun drawOverlay(
        drawScope: DrawScope,
        state: CropFrameState,
        overlayColor: Color,
        gridLinesType: GridLinesType
    ) {
        if (state.imageBitmap == null) return

        drawScope.clipPath(
            path = Path().apply {
                when (gridLinesType) {
                    GridLinesType.CIRCLE, GridLinesType.GRID_AND_CIRCLE -> addOval(state.cropRect)
                    else -> addRect(state.cropRect)
                }
            },
            clipOp = ClipOp.Difference
        ) {
            drawRect(
                color = overlayColor,
                topLeft = state.imageRect.topLeft,
                size = state.imageRect.size
            )
        }
    }

    /**
     * Draws the crop rectangle border.
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     * @param color The color of the crop rectangle border.
     * @param strokeWidth The width of the border stroke in pixels.
     */
    fun drawCropRectangle(
        drawScope: DrawScope,
        state: CropFrameState,
        color: Color,
        strokeWidth: Float = with(drawScope) { 2.dp.toPx() }
    ) {
        drawScope.drawRect(
            color = color,
            topLeft = state.cropRect.topLeft,
            size = state.cropRect.size,
            style = Stroke(width = strokeWidth)
        )
    }

    /**
     * Draws the gridlines based on the specified type.
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     * @param color The color of the gridlines.
     * @param gridLinesType The type of gridlines to draw.
     * @param strokeWidth The width of the gridline stroke in pixels.
     */
    fun drawGridlines(
        drawScope: DrawScope,
        state: CropFrameState,
        color: Color,
        gridLinesType: GridLinesType,
        strokeWidth: Float = with(drawScope) { 1.dp.toPx() }
    ) {
        val cropRect = state.cropRect

        when (gridLinesType) {
            GridLinesType.GRID -> drawGrid(drawScope, cropRect, color, strokeWidth)
            GridLinesType.CIRCLE -> drawCircle(drawScope, cropRect, color, strokeWidth)
            GridLinesType.GRID_AND_CIRCLE -> {
                drawGrid(drawScope, cropRect, color, strokeWidth)
                drawCircle(drawScope, cropRect, color, strokeWidth)
            }
            GridLinesType.CROSSHAIR -> drawCrosshair(drawScope, cropRect, color, strokeWidth)
        }
    }

    /**
     * Draws the drag handles.
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     * @param color The color of the handles.
     * @param cropShape The crop shape (determines which handles to show).
     */
    fun drawHandles(
        drawScope: DrawScope,
        state: CropFrameState,
        color: Color,
        cropShape: CropShape
    ) {
        val handles = if (cropShape is CropShape.FreeForm) {
            state.handles.getAllHandles()
        } else {
            state.handles.getCornerHandles()
        }

        handles.forEach { handle ->
            drawScope.drawOval(
                color = color,
                topLeft = handle.topLeft,
                size = handle.size,
                style = Fill
            )
        }
    }

    /**
     * Draws custom styled handles with outline.
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     * @param fillColor The fill color of the handles.
     * @param strokeColor The stroke color of the handles.
     * @param strokeWidth The width of the handle outline.
     * @param cropShape The crop shape (determines which handles to show).
     */
    fun drawHandlesWithOutline(
        drawScope: DrawScope,
        state: CropFrameState,
        fillColor: Color,
        strokeColor: Color,
        strokeWidth: Float = with(drawScope) { 1.dp.toPx() },
        cropShape: CropShape
    ) {
        val handles = if (cropShape is CropShape.FreeForm) {
            state.handles.getAllHandles()
        } else {
            state.handles.getCornerHandles()
        }

        handles.forEach { handle ->
            drawScope.drawOval(
                color = fillColor,
                topLeft = handle.topLeft,
                size = handle.size,
                style = Fill
            )
            drawScope.drawOval(
                color = strokeColor,
                topLeft = handle.topLeft,
                size = handle.size,
                style = Stroke(width = strokeWidth)
            )
        }
    }

    /**
     * Draws corner bracket handles (L-shaped corners).
     *
     * @param drawScope The [DrawScope] to draw in.
     * @param state The current [CropFrameState].
     * @param color The color of the brackets.
     * @param bracketLength The length of each bracket arm.
     * @param strokeWidth The width of the bracket stroke.
     */
    fun drawCornerBrackets(
        drawScope: DrawScope,
        state: CropFrameState,
        color: Color,
        bracketLength: Float = with(drawScope) { 20.dp.toPx() },
        strokeWidth: Float = with(drawScope) { 3.dp.toPx() }
    ) {
        val rect = state.cropRect

        // Top-left corner
        drawScope.drawLine(color, Offset(rect.left, rect.top), Offset(rect.left + bracketLength, rect.top), strokeWidth)
        drawScope.drawLine(color, Offset(rect.left, rect.top), Offset(rect.left, rect.top + bracketLength), strokeWidth)

        // Top-right corner
        drawScope.drawLine(color, Offset(rect.right, rect.top), Offset(rect.right - bracketLength, rect.top), strokeWidth)
        drawScope.drawLine(color, Offset(rect.right, rect.top), Offset(rect.right, rect.top + bracketLength), strokeWidth)

        // Bottom-left corner
        drawScope.drawLine(color, Offset(rect.left, rect.bottom), Offset(rect.left + bracketLength, rect.bottom), strokeWidth)
        drawScope.drawLine(color, Offset(rect.left, rect.bottom), Offset(rect.left, rect.bottom - bracketLength), strokeWidth)

        // Bottom-right corner
        drawScope.drawLine(color, Offset(rect.right, rect.bottom), Offset(rect.right - bracketLength, rect.bottom), strokeWidth)
        drawScope.drawLine(color, Offset(rect.right, rect.bottom), Offset(rect.right, rect.bottom - bracketLength), strokeWidth)
    }

    // ==================== Private Helper Functions ====================

    private fun drawGrid(
        drawScope: DrawScope,
        cropRect: Rect,
        color: Color,
        strokeWidth: Float
    ) {
        val thirdWidth = cropRect.width / 3
        val thirdHeight = cropRect.height / 3

        // Vertical gridlines
        for (i in 1..2) {
            drawScope.drawLine(
                color = color,
                start = Offset(cropRect.left + thirdWidth * i, cropRect.top),
                end = Offset(cropRect.left + thirdWidth * i, cropRect.bottom),
                strokeWidth = strokeWidth
            )
        }

        // Horizontal gridlines
        for (i in 1..2) {
            drawScope.drawLine(
                color = color,
                start = Offset(cropRect.left, cropRect.top + thirdHeight * i),
                end = Offset(cropRect.right, cropRect.top + thirdHeight * i),
                strokeWidth = strokeWidth
            )
        }
    }

    private fun drawCircle(
        drawScope: DrawScope,
        cropRect: Rect,
        color: Color,
        strokeWidth: Float
    ) {
        drawScope.drawOval(
            color = color,
            topLeft = cropRect.topLeft,
            size = cropRect.size,
            style = Stroke(width = strokeWidth)
        )
    }

    private fun drawCrosshair(
        drawScope: DrawScope,
        cropRect: Rect,
        color: Color,
        strokeWidth: Float
    ) {
        // Vertical crosshair
        drawScope.drawLine(
            color = color,
            start = Offset(cropRect.left + cropRect.width / 2, cropRect.top),
            end = Offset(cropRect.left + cropRect.width / 2, cropRect.bottom),
            strokeWidth = strokeWidth
        )

        // Horizontal crosshair
        drawScope.drawLine(
            color = color,
            start = Offset(cropRect.left, cropRect.top + cropRect.height / 2),
            end = Offset(cropRect.right, cropRect.top + cropRect.height / 2),
            strokeWidth = strokeWidth
        )
    }
}

/**
 * Extension function to draw all crop elements directly in a DrawScope.
 *
 * @param controller The [CropController] containing state and configuration.
 */
fun DrawScope.drawCropFrame(controller: CropController) {
    CropFrameDrawer.drawAll(
        drawScope = this,
        state = controller.currentFrameState,
        colors = controller.cropColors,
        options = controller.cropOptions
    )
}

/**
 * Extension function to draw all crop elements with a specific state.
 *
 * @param state The [CropFrameState] to draw.
 * @param colors The [CropColors] for styling.
 * @param options The [CropOptions] for configuration.
 */
fun DrawScope.drawCropFrame(
    state: CropFrameState,
    colors: CropColors,
    options: CropOptions
) {
    CropFrameDrawer.drawAll(
        drawScope = this,
        state = state,
        colors = colors,
        options = options
    )
}
