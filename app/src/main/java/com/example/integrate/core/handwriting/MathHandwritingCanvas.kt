package com.example.integrate.core.handwriting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

@Composable
fun MathHandwritingWorkspace(
    strokes: List<MathStroke>,
    onStrokesChanged: (List<MathStroke>) -> Unit,
    annotations: List<SpatialAnnotation> = emptyList(),
    onRecognizeRequested: () -> Unit,
    modifier: Modifier = Modifier,
    canvasHeight: Dp = 280.dp
) {
    var undoStack by remember { mutableStateOf<List<List<MathStroke>>>(emptyList()) }
    var redoStack by remember { mutableStateOf<List<List<MathStroke>>>(emptyList()) }
    var activePoints by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var eraserMode by remember { mutableStateOf(false) }
    var strokeWidth by remember { mutableFloatStateOf(7f) }
    var showGrid by remember { mutableStateOf(true) }
    var nextId by remember(strokes.size) { mutableStateOf((strokes.maxOfOrNull { it.id } ?: 0) + 1) }

    val inkColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val correctColor = MaterialTheme.colorScheme.primary
    val warnColor = MaterialTheme.colorScheme.tertiary
    val errColor = MaterialTheme.colorScheme.error

    fun commitStrokes(newList: List<MathStroke>) {
        undoStack = undoStack + listOf(strokes)
        redoStack = emptyList()
        onStrokesChanged(newList)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Toolbar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = !eraserMode,
                        onClick = { eraserMode = false },
                        label = { Text("Pen") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("canvas_pen_btn")
                    )
                    Spacer(Modifier.width(6.dp))
                    FilterChip(
                        selected = eraserMode,
                        onClick = { eraserMode = true },
                        label = { Text("Eraser") },
                        leadingIcon = {
                            Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("canvas_eraser_btn")
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                val prev = undoStack.last()
                                undoStack = undoStack.dropLast(1)
                                redoStack = redoStack + listOf(strokes)
                                onStrokesChanged(prev)
                            }
                        },
                        enabled = undoStack.isNotEmpty(),
                        modifier = Modifier.testTag("canvas_undo_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = "Undo stroke")
                    }
                    IconButton(
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                val next = redoStack.last()
                                redoStack = redoStack.dropLast(1)
                                undoStack = undoStack + listOf(strokes)
                                onStrokesChanged(next)
                            }
                        },
                        enabled = redoStack.isNotEmpty(),
                        modifier = Modifier.testTag("canvas_redo_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = "Redo stroke")
                    }
                    IconButton(
                        onClick = { showGrid = !showGrid },
                        modifier = Modifier.testTag("canvas_grid_btn")
                    ) {
                        Icon(
                            Icons.Outlined.GridOn,
                            contentDescription = "Toggle grid",
                            tint = if (showGrid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            if (strokes.isNotEmpty()) commitStrokes(emptyList())
                        },
                        enabled = strokes.isNotEmpty(),
                        modifier = Modifier.testTag("canvas_clear_btn")
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear canvas")
                    }
                    IconButton(
                        onClick = onRecognizeRequested,
                        enabled = strokes.isNotEmpty(),
                        modifier = Modifier.testTag("canvas_recognize_btn")
                    ) {
                        Icon(
                            Icons.Outlined.AutoFixHigh,
                            contentDescription = "Recognize handwriting",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Stroke width control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Stroke ${strokeWidth.toInt()}px",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(10.dp))
            Slider(
                value = strokeWidth,
                onValueChange = { strokeWidth = it },
                valueRange = 3f..16f,
                modifier = Modifier.weight(1f)
            )
        }

        // Interactive Canvas Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .testTag("math_handwriting_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(eraserMode, strokeWidth, strokes) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (eraserMode) {
                                    val filtered = strokes.filterNot { stroke ->
                                        stroke.points.any { pt ->
                                            hypot((pt.x - offset.x).toDouble(), (pt.y - offset.y).toDouble()) < 28.0
                                        }
                                    }
                                    if (filtered.size != strokes.size) {
                                        commitStrokes(filtered)
                                    }
                                } else {
                                    activePoints = listOf(StrokePoint(offset.x, offset.y, 1f, System.currentTimeMillis()))
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                if (eraserMode) {
                                    val filtered = strokes.filterNot { stroke ->
                                        stroke.points.any { pt ->
                                            hypot((pt.x - pos.x).toDouble(), (pt.y - pos.y).toDouble()) < 28.0
                                        }
                                    }
                                    if (filtered.size != strokes.size) {
                                        onStrokesChanged(filtered)
                                    }
                                } else {
                                    activePoints = activePoints + StrokePoint(pos.x, pos.y, change.pressure, System.currentTimeMillis())
                                }
                            },
                            onDragEnd = {
                                if (!eraserMode && activePoints.size >= 2) {
                                    val newStroke = MathStroke(id = nextId++, points = activePoints, strokeWidth = strokeWidth)
                                    commitStrokes(strokes + newStroke)
                                }
                                activePoints = emptyList()
                            },
                            onDragCancel = {
                                activePoints = emptyList()
                            }
                        )
                    }
            ) {
                if (showGrid) {
                    val step = 36.dp.toPx()
                    var x = step
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                }

                // Draw committed strokes
                for (stroke in strokes) {
                    drawSmoothStroke(stroke.points, inkColor, stroke.strokeWidth)
                }

                // Draw live stroke
                if (activePoints.isNotEmpty()) {
                    drawSmoothStroke(activePoints, inkColor, strokeWidth)
                }

                // Draw spatial annotations mapped directly to recognized stroke coordinates
                for (ann in annotations) {
                    val color = when (ann.status) {
                        AnnotationStatus.CORRECT -> correctColor
                        AnnotationStatus.WARNING -> warnColor
                        AnnotationStatus.ERROR -> errColor
                    }
                    val pad = 6f
                    drawRoundRect(
                        color = color.copy(alpha = 0.14f),
                        topLeft = Offset(ann.boundingBox.left - pad, ann.boundingBox.top - pad),
                        size = Size(ann.boundingBox.width + pad * 2, ann.boundingBox.height + pad * 2),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(ann.boundingBox.left - pad, ann.boundingBox.top - pad),
                        size = Size(ann.boundingBox.width + pad * 2, ann.boundingBox.height + pad * 2),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }

            if (strokes.isEmpty() && activePoints.isEmpty()) {
                Text(
                    text = "Write mathematics here with finger or stylus",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothStroke(
    points: List<StrokePoint>,
    color: Color,
    strokeWidth: Float
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(color = color, radius = strokeWidth / 2f, center = Offset(points[0].x, points[0].y))
        return
    }
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = (prev.x + curr.x) / 2f
            val midY = (prev.y + curr.y) / 2f
            quadraticTo(prev.x, prev.y, midX, midY)
        }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
