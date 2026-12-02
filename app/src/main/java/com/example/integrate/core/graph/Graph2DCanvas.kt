package com.example.integrate.core.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.integrate.core.math.MathExpr
import com.example.integrate.core.math.NumericalCalculus
import com.example.integrate.core.math.RiemannMethod
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin

data class PlottedFunction(
    val expr: MathExpr,
    val label: String,
    val color: Color,
    val strokeWidth: Float = 4.5f,
    val isDashed: Boolean = false
)

data class GraphViewport(
    val centerX: Double = 0.0,
    val centerY: Double = 0.0,
    val scalePxPerUnit: Float = 55f
)

@Composable
fun InteractiveGraph2DCanvas(
    functions: List<PlottedFunction>,
    viewport: GraphViewport,
    onViewportChange: (GraphViewport) -> Unit,
    modifier: Modifier = Modifier,
    tangentAtX: Double? = null,
    secantDeltaH: Double? = null,
    riemannExpr: MathExpr? = null,
    riemannBounds: Pair<Double, Double>? = null,
    riemannCount: Int = 8,
    riemannMethod: RiemannMethod = RiemannMethod.MIDPOINT,
    polarExpr: MathExpr? = null,
    epsilonDeltaTarget: Pair<Double, Double>? = null, // (x0, epsilon)
    parameterBindings: Map<String, Double> = emptyMap()
) {
    val textMeasurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val tangentColor = MaterialTheme.colorScheme.tertiary
    val secantColor = MaterialTheme.colorScheme.secondary
    val areaColor = MaterialTheme.colorScheme.primary

    val labelStyle = remember(labelColor) {
        TextStyle(color = labelColor, fontSize = 10.sp)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("interactive_2d_graph")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(viewport) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (viewport.scalePxPerUnit * zoom).coerceIn(14f, 400f)
                        val newCenterX = viewport.centerX - pan.x / newScale
                        val newCenterY = viewport.centerY + pan.y / newScale
                        onViewportChange(GraphViewport(newCenterX, newCenterY, newScale))
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val scale = viewport.scalePxPerUnit

            fun toScreenX(mx: Double): Float = (w / 2f + (mx - viewport.centerX) * scale).toFloat()
            fun toScreenY(my: Double): Float = (h / 2f - (my - viewport.centerY) * scale).toFloat()
            fun toMathX(sx: Float): Double = viewport.centerX + (sx - w / 2f) / scale
            fun toMathY(sy: Float): Double = viewport.centerY - (sy - h / 2f) / scale

            val minX = toMathX(0f)
            val maxX = toMathX(w)
            val minY = toMathY(h)
            val maxY = toMathY(0f)

            drawGridAndAxes(
                minX, maxX, minY, maxY,
                ::toScreenX, ::toScreenY,
                gridColor, axisColor, textMeasurer, labelStyle
            )

            // Draw Riemann rectangles & shaded integral if configured
            if (riemannExpr != null && riemannBounds != null) {
                val (a, b) = riemannBounds
                val lo = minOf(a, b)
                val hi = maxOf(a, b)
                val n = riemannCount.coerceIn(1, 80)
                val dx = (hi - lo) / n
                if (dx > 0) {
                    for (i in 0 until n) {
                        val xL = lo + i * dx
                        val xR = xL + dx
                        val ySample = when (riemannMethod) {
                            RiemannMethod.LEFT -> riemannExpr.evaluate(parameterBindings + ("x" to xL))
                            RiemannMethod.RIGHT -> riemannExpr.evaluate(parameterBindings + ("x" to xR))
                            RiemannMethod.MIDPOINT -> riemannExpr.evaluate(parameterBindings + ("x" to (xL + xR) / 2.0))
                            RiemannMethod.TRAPEZOID -> {
                                val yl = riemannExpr.evaluate(parameterBindings + ("x" to xL))
                                val yr = riemannExpr.evaluate(parameterBindings + ("x" to xR))
                                (yl + yr) / 2.0
                            }
                        }
                        if (!ySample.isNaN() && !ySample.isInfinite()) {
                            val leftPx = toScreenX(xL)
                            val rightPx = toScreenX(xR)
                            val zeroPx = toScreenY(0.0)
                            val valPx = toScreenY(ySample)
                            val topPx = minOf(zeroPx, valPx)
                            val rectH = abs(zeroPx - valPx)
                            val rectColor = if (ySample >= 0) areaColor else secantColor
                            drawRect(
                                color = rectColor.copy(alpha = 0.24f),
                                topLeft = Offset(leftPx, topPx),
                                size = Size((rightPx - leftPx).coerceAtLeast(1f), rectH)
                            )
                            drawRect(
                                color = rectColor.copy(alpha = 0.65f),
                                topLeft = Offset(leftPx, topPx),
                                size = Size((rightPx - leftPx).coerceAtLeast(1f), rectH),
                                style = Stroke(width = 1.5f)
                            )
                        }
                    }
                }
            }

            // Epsilon-Delta visual band if in Limit Lab
            if (epsilonDeltaTarget != null && functions.isNotEmpty()) {
                val (x0, eps) = epsilonDeltaTarget
                val f0 = functions.first().expr.evaluate(parameterBindings + ("x" to (x0 + 1e-4)))
                if (!f0.isNaN() && !f0.isInfinite()) {
                    val yTop = toScreenY(f0 + eps)
                    val yBot = toScreenY(f0 - eps)
                    drawRect(
                        color = tangentColor.copy(alpha = 0.12f),
                        topLeft = Offset(0f, yTop),
                        size = Size(w, abs(yBot - yTop))
                    )
                    drawLine(tangentColor, Offset(0f, yTop), Offset(w, yTop), strokeWidth = 1.5f)
                    drawLine(tangentColor, Offset(0f, yBot), Offset(w, yBot), strokeWidth = 1.5f)
                }
            }

            // Plot Cartesian functions
            val sampleStepPx = 2.5f
            for (fn in functions) {
                val path = Path()
                var penDown = false
                var prevScreenY = 0f
                var sx = 0f
                while (sx <= w) {
                    val mx = toMathX(sx)
                    val my = fn.expr.evaluate(parameterBindings + ("x" to mx))
                    if (my.isNaN() || my.isInfinite() || abs(my) > 1e5) {
                        penDown = false
                    } else {
                        val sy = toScreenY(my)
                        if (penDown && abs(sy - prevScreenY) > h * 0.75f) {
                            penDown = false
                        }
                        if (!penDown) {
                            path.moveTo(sx, sy)
                            penDown = true
                        } else {
                            path.lineTo(sx, sy)
                        }
                        prevScreenY = sy
                    }
                    sx += sampleStepPx
                }
                drawPath(
                    path = path,
                    color = fn.color,
                    style = Stroke(
                        width = fn.strokeWidth,
                        pathEffect = if (fn.isDashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null
                    )
                )
            }

            // Plot Polar curve r(theta) if provided
            if (polarExpr != null) {
                val path = Path()
                var started = false
                val steps = 360
                for (i in 0..steps) {
                    val theta = i * (2.0 * Math.PI / steps)
                    val r = polarExpr.evaluate(parameterBindings + ("theta" to theta) + ("x" to theta))
                    if (!r.isNaN() && !r.isInfinite()) {
                        val px = toScreenX(r * cos(theta))
                        val py = toScreenY(r * sin(theta))
                        if (!started) {
                            path.moveTo(px, py)
                            started = true
                        } else {
                            path.lineTo(px, py)
                        }
                    } else {
                        started = false
                    }
                }
                drawPath(path = path, color = areaColor, style = Stroke(width = 4f))
            }

            // Plot Tangent & Secant line for first function
            if (tangentAtX != null && functions.isNotEmpty()) {
                val primary = functions.first().expr
                val y0 = primary.evaluate(parameterBindings + ("x" to tangentAtX))
                val slope = NumericalCalculus.derivativeAt(primary, tangentAtX)
                if (!y0.isNaN() && !slope.isNaN()) {
                    val yLeft = y0 + slope * (minX - tangentAtX)
                    val yRight = y0 + slope * (maxX - tangentAtX)
                    drawLine(
                        color = tangentColor,
                        start = Offset(toScreenX(minX), toScreenY(yLeft)),
                        end = Offset(toScreenX(maxX), toScreenY(yRight)),
                        strokeWidth = 3.2f
                    )
                    drawCircle(
                        color = tangentColor,
                        radius = 8f,
                        center = Offset(toScreenX(tangentAtX), toScreenY(y0))
                    )

                    if (secantDeltaH != null && abs(secantDeltaH) > 1e-4) {
                        val x1 = tangentAtX + secantDeltaH
                        val y1 = primary.evaluate(parameterBindings + ("x" to x1))
                        if (!y1.isNaN()) {
                            val secSlope = (y1 - y0) / secantDeltaH
                            val syLeft = y0 + secSlope * (minX - tangentAtX)
                            val syRight = y0 + secSlope * (maxX - tangentAtX)
                            drawLine(
                                color = secantColor,
                                start = Offset(toScreenX(minX), toScreenY(syLeft)),
                                end = Offset(toScreenX(maxX), toScreenY(syRight)),
                                strokeWidth = 2.6f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                            )
                            drawCircle(
                                color = secantColor,
                                radius = 7f,
                                center = Offset(toScreenX(x1), toScreenY(y1))
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Pinch to zoom · Drag to pan",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        )
    }
}

private fun DrawScope.drawGridAndAxes(
    minX: Double,
    maxX: Double,
    minY: Double,
    maxY: Double,
    toScreenX: (Double) -> Float,
    toScreenY: (Double) -> Float,
    gridColor: Color,
    axisColor: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle
) {
    val span = (maxX - minX).coerceAtLeast(0.1)
    val rawStep = span / 6.0
    val mag = 10.0.pow(floor(log10(rawStep)))
    val norm = rawStep / mag
    val niceStep = when {
        norm < 1.5 -> 1.0 * mag
        norm < 3.5 -> 2.0 * mag
        norm < 7.5 -> 5.0 * mag
        else -> 10.0 * mag
    }

    val startX = floor(minX / niceStep) * niceStep
    var gx = startX
    while (gx <= maxX) {
        val sx = toScreenX(gx)
        drawLine(gridColor, Offset(sx, 0f), Offset(sx, size.height), strokeWidth = 1f)
        if (abs(gx) > niceStep * 0.1 && sx in 18f..(size.width - 28f)) {
            val axisY = toScreenY(0.0).coerceIn(14f, size.height - 20f)
            drawText(
                textMeasurer = textMeasurer,
                text = MathExpr.formatNumber(gx),
                topLeft = Offset(sx + 3f, axisY + 2f),
                style = labelStyle
            )
        }
        gx += niceStep
    }

    val startY = floor(minY / niceStep) * niceStep
    var gy = startY
    while (gy <= maxY) {
        val sy = toScreenY(gy)
        drawLine(gridColor, Offset(0f, sy), Offset(size.width, sy), strokeWidth = 1f)
        if (abs(gy) > niceStep * 0.1 && sy in 14f..(size.height - 18f)) {
            val axisX = toScreenX(0.0).coerceIn(6f, size.width - 36f)
            drawText(
                textMeasurer = textMeasurer,
                text = MathExpr.formatNumber(gy),
                topLeft = Offset(axisX + 4f, sy - 14f),
                style = labelStyle
            )
        }
        gy += niceStep
    }

    val y0 = toScreenY(0.0)
    if (y0 in 0f..size.height) {
        drawLine(axisColor, Offset(0f, y0), Offset(size.width, y0), strokeWidth = 2.2f)
    }
    val x0 = toScreenX(0.0)
    if (x0 in 0f..size.width) {
        drawLine(axisColor, Offset(x0, 0f), Offset(x0, size.height), strokeWidth = 2.2f)
    }
}
