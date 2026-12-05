package com.expiryoracle.app.presentation.scanner

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.domain.scan.CircleGeometry
import com.expiryoracle.app.presentation.theme.OracleTeal
import kotlin.math.abs
import kotlin.math.hypot

private enum class DragMode {
    NONE,
    MOVE_CENTER,
    RESIZE_EDGE
}

/**
 * Interactive diagnostic target circle drawn over the camera preview.
 * - Dragging inside the circle moves its center within preview bounds.
 * - Dragging near the rim resizes the diameter (10-100 CU).
 * - Dual-tone stroke ensures visibility on both bright and dark scenes.
 */
@Composable
fun CircleOverlay(
    circle: CircleGeometry,
    enabled: Boolean,
    onPreviewSizeChanged: (width: Float, height: Float) -> Unit,
    onMoveBy: (deltaX: Float, deltaY: Float, previewW: Float, previewH: Float) -> Unit,
    onResizeToRadius: (targetRadiusPx: Float, previewW: Float, previewH: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var previewSize by remember { mutableStateOf(IntSize.Zero) }
    val widthPx = previewSize.width.toFloat()
    val heightPx = previewSize.height.toFloat()

    val targetRadius = circle.radiusPx(widthPx, heightPx)
    val animatedRadius by animateFloatAsState(
        targetValue = targetRadius,
        animationSpec = tween(durationMillis = 80),
        label = "circle_radius"
    )

    var dragMode by remember { mutableStateOf(DragMode.NONE) }
    val currentCircle by rememberUpdatedState(circle)
    val currentOnMoveBy by rememberUpdatedState(onMoveBy)
    val currentOnResizeToRadius by rememberUpdatedState(onResizeToRadius)

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val overlayAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "circle_appear"
    )
    val cutoutPath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .alpha(overlayAlpha)
            .onSizeChanged { newSize ->
                previewSize = newSize
                if (newSize.width > 0 && newSize.height > 0) {
                    onPreviewSizeChanged(newSize.width.toFloat(), newSize.height.toFloat())
                }
            }
            .pointerInput(enabled, widthPx, heightPx) {
                if (!enabled || widthPx <= 0f || heightPx <= 0f) return@pointerInput
                val edgeHitSlopPx = 28.dp.toPx()

                detectDragGestures(
                    onDragStart = { startOffset ->
                        val activeCircle = currentCircle
                        val (cx, cy) = activeCircle.centerPx(widthPx, heightPx)
                        val r = activeCircle.radiusPx(widthPx, heightPx)
                        val dist = hypot(startOffset.x - cx, startOffset.y - cy)
                        dragMode = when {
                            abs(dist - r) <= edgeHitSlopPx -> DragMode.RESIZE_EDGE
                            dist < r -> DragMode.MOVE_CENTER
                            else -> DragMode.NONE
                        }
                    },
                    onDragEnd = { dragMode = DragMode.NONE },
                    onDragCancel = { dragMode = DragMode.NONE },
                    onDrag = { change, dragAmount ->
                        when (dragMode) {
                            DragMode.MOVE_CENTER -> {
                                change.consume()
                                currentOnMoveBy(dragAmount.x, dragAmount.y, widthPx, heightPx)
                            }
                            DragMode.RESIZE_EDGE -> {
                                change.consume()
                                val (cx, cy) = currentCircle.centerPx(widthPx, heightPx)
                                val newRadius = hypot(change.position.x - cx, change.position.y - cy)
                                currentOnResizeToRadius(newRadius, widthPx, heightPx)
                            }
                            DragMode.NONE -> Unit
                        }
                    }
                )
            }
    ) {
        if (widthPx <= 0f || heightPx <= 0f || animatedRadius <= 0f) return@Canvas

        val (cx, cy) = circle.centerPx(widthPx, heightPx)
        val center = Offset(cx, cy)

        // Blackout everything outside the target circle so only the object inside is visible.
        cutoutPath.rewind()
        cutoutPath.addOval(
            Rect(
                left = cx - animatedRadius,
                top = cy - animatedRadius,
                right = cx + animatedRadius,
                bottom = cy + animatedRadius
            )
        )
        clipPath(path = cutoutPath, clipOp = ClipOp.Difference) {
            drawRect(color = Color.Black)
        }

        // Outer dark contrast halo for bright scenes
        drawCircle(
            color = Color.Black.copy(alpha = 0.6f),
            radius = animatedRadius,
            center = center,
            style = Stroke(width = 6.dp.toPx())
        )

        // Primary diagnostic teal ring
        drawCircle(
            color = OracleTeal,
            radius = animatedRadius,
            center = center,
            style = Stroke(width = 2.5.dp.toPx())
        )

        // Subtle inner crosshair ticks
        val tick = 10.dp.toPx()
        drawLine(
            color = OracleTeal.copy(alpha = 0.85f),
            start = Offset(cx - tick, cy),
            end = Offset(cx + tick, cy),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = OracleTeal.copy(alpha = 0.85f),
            start = Offset(cx, cy - tick),
            end = Offset(cx, cy + tick),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}
