package com.tanishranjan.cropkit_demo

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tanishranjan.cropkit.CropController
import com.tanishranjan.cropkit.CropDefaults
import com.tanishranjan.cropkit.CropFrameDrawer
import com.tanishranjan.cropkit.CropGestureHandler.cropInteraction
import com.tanishranjan.cropkit.CropShape
import com.tanishranjan.cropkit.GridLinesType
import com.tanishranjan.cropkit.ObserveDragState
import com.tanishranjan.cropkit.rememberCropController

/**
 * Example of a fully custom crop view using the CropKit API.
 * This demonstrates how to build your own crop UI with custom styling.
 */
@Composable
fun CustomCropViewExample(
    bitmap: Bitmap,
    onCrop: (Bitmap) -> Unit
) {
    val controller = rememberCropController(
        bitmap = bitmap,
        cropOptions = CropDefaults.cropOptions(
            cropShape = CropShape.FreeForm,
            gridLinesType = GridLinesType.GRID
        ),
        cropColors = CropDefaults.cropColors()
    )

    // Observe state for UI updates
    val state by controller.frameStateFlow.collectAsStateWithLifecycle()

    // Track drag state for visual feedback
    ObserveDragState(
        controller = controller,
        onDragStart = { /* Could show haptic feedback */ },
        onDragEnd = { /* Could hide indicators */ }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Info bar showing crop dimensions
        CropInfoBar(
            width = state.cropWidth.toInt(),
            height = state.cropHeight.toInt(),
            isDragging = state.isDragging
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Custom crop canvas with bracket-style handles
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
        ) {
            CustomCropCanvas(controller = controller)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Control buttons
        ControlButtonsRow(controller = controller)

        Spacer(modifier = Modifier.height(16.dp))

        // Crop button
        Button(
            onClick = { onCrop(controller.crop()) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crop Image")
        }
    }
}

@Composable
private fun CropInfoBar(
    width: Int,
    height: Int,
    isDragging: Boolean
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isDragging) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        label = "infoBgColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(12.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Crop Size: ${width} x ${height}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun CustomCropCanvas(controller: CropController) {
    val state by controller.frameStateFlow.collectAsStateWithLifecycle()
    val colors = controller.cropColors
    val options = controller.cropOptions

    // Animated overlay color
    val overlayColor by animateColorAsState(
        targetValue = if (state.isDragging) colors.overlayActive else colors.overlay,
        label = "overlayColor"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .cropInteraction(controller)
    ) {
        // Draw image
        CropFrameDrawer.drawImage(this, state)

        // Draw overlay
        CropFrameDrawer.drawOverlay(
            drawScope = this,
            state = state,
            overlayColor = overlayColor,
            gridLinesType = options.gridLinesType
        )

        // Draw crop rectangle with custom styling
        drawRect(
            color = Color.White,
            topLeft = state.cropRect.topLeft,
            size = state.cropRect.size,
            style = Stroke(width = 2.dp.toPx())
        )

        // Draw gridlines if visible
        if (state.isGridlinesVisible) {
            CropFrameDrawer.drawGridlines(
                drawScope = this,
                state = state,
                color = Color.White.copy(alpha = 0.4f),
                gridLinesType = options.gridLinesType
            )
        }

        // Draw corner brackets instead of circular handles
        CropFrameDrawer.drawCornerBrackets(
            drawScope = this,
            state = state,
            color = Color.White,
            bracketLength = 24.dp.toPx(),
            strokeWidth = 3.dp.toPx()
        )

        // Draw center crosshair when dragging
        if (state.isDragging) {
            val center = state.cropRect.center
            val crosshairSize = 20.dp.toPx()

            // Horizontal line
            drawLine(
                color = Color.White.copy(alpha = 0.6f),
                start = Offset(center.x - crosshairSize, center.y),
                end = Offset(center.x + crosshairSize, center.y),
                strokeWidth = 1.dp.toPx()
            )

            // Vertical line
            drawLine(
                color = Color.White.copy(alpha = 0.6f),
                start = Offset(center.x, center.y - crosshairSize),
                end = Offset(center.x, center.y + crosshairSize),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

@Composable
private fun ControlButtonsRow(controller: CropController) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { controller.rotateAntiClockwise() }) {
            Icon(
                painter = painterResource(R.drawable.ic_rotate_acw),
                contentDescription = "Rotate Left"
            )
        }

        IconButton(onClick = { controller.rotateClockwise() }) {
            Icon(
                painter = painterResource(R.drawable.ic_rotate_cw),
                contentDescription = "Rotate Right"
            )
        }

        IconButton(onClick = { controller.flipHorizontally() }) {
            Icon(
                painter = painterResource(R.drawable.ic_flip_horiz),
                contentDescription = "Flip Horizontal"
            )
        }

        IconButton(onClick = { controller.flipVertically() }) {
            Icon(
                painter = painterResource(R.drawable.ic_flip_vert),
                contentDescription = "Flip Vertical"
            )
        }

        IconButton(onClick = { controller.resetCrop() }) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Reset"
            )
        }
    }
}
