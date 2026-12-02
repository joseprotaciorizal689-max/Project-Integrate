package com.example.integrate.core.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.integrate.core.math.MathExpr
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Surface3DCanvas(
    expr: MathExpr,
    probePoint: Pair<Double, Double>,
    modifier: Modifier = Modifier
) {
    var yaw by remember { mutableFloatStateOf(0.65f) }
    var pitch by remember { mutableFloatStateOf(0.55f) }

    val lowColor = MaterialTheme.colorScheme.secondary
    val highColor = MaterialTheme.colorScheme.primary
    val gradColor = MaterialTheme.colorScheme.tertiary
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("surface_3d_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        yaw += drag.x * 0.008f
                        pitch = (pitch + drag.y * 0.008f).coerceIn(-1.2f, 1.3f)
                    }
                }
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val scale = minOf(size.width, size.height) * 0.14f

            fun project(x: Double, y: Double, z: Double): Offset {
                val cosY = cos(yaw.toDouble())
                val sinY = sin(yaw.toDouble())
                val cosP = cos(pitch.toDouble())
                val sinP = sin(pitch.toDouble())
                val x1 = x * cosY - y * sinY
                val y1 = x * sinY + y * cosY
                val y2 = y1 * cosP - z * sinP
                val z2 = y1 * sinP + z * cosP
                val persp = 1.0 / (1.0 + 0.06 * y2)
                return Offset((cx + x1 * scale * persp).toFloat(), (cy - z2 * scale * 0.45 * persp).toFloat())
            }

            // Axes
            drawLine(axisColor, project(-3.0, 0.0, 0.0), project(3.0, 0.0, 0.0), 1.5f)
            drawLine(axisColor, project(0.0, -3.0, 0.0), project(0.0, 3.0, 0.0), 1.5f)
            drawLine(axisColor, project(0.0, 0.0, -2.5), project(0.0, 0.0, 2.5), 1.5f)

            val n = 16
            val range = 2.5
            val step = (2 * range) / n

            val gridPts = Array(n + 1) { i ->
                Array(n + 1) { j ->
                    val x = -range + i * step
                    val y = -range + j * step
                    val z = expr.evaluate(mapOf("x" to x, "y" to y)).let {
                        if (it.isNaN() || it.isInfinite()) 0.0 else it.coerceIn(-4.5, 4.5)
                    }
                    Triple(project(x, y, z), z, x to y)
                }
            }

            for (i in 0..n) {
                for (j in 0..n) {
                    val (p, z, _) = gridPts[i][j]
                    val t = ((z + 3.0) / 6.0).toFloat().coerceIn(0f, 1f)
                    val col = Color(
                        red = lowColor.red * (1 - t) + highColor.red * t,
                        green = lowColor.green * (1 - t) + highColor.green * t,
                        blue = lowColor.blue * (1 - t) + highColor.blue * t
                    )
                    if (i < n) {
                        drawLine(col.copy(alpha = 0.85f), p, gridPts[i + 1][j].first, strokeWidth = 2f)
                    }
                    if (j < n) {
                        drawLine(col.copy(alpha = 0.85f), p, gridPts[i][j + 1].first, strokeWidth = 2f)
                    }
                }
            }

            // Probe point & Gradient vector
            val (px, py) = probePoint
            val pz = expr.evaluate(mapOf("x" to px, "y" to py)).let { if (it.isNaN()) 0.0 else it.coerceIn(-4.5, 4.5) }
            val h = 1e-4
            val dfdx = (expr.evaluate(mapOf("x" to (px + h), "y" to py)) - expr.evaluate(mapOf("x" to (px - h), "y" to py))) / (2 * h)
            val dfdy = (expr.evaluate(mapOf("x" to px, "y" to (py + h))) - expr.evaluate(mapOf("x" to px, "y" to (py - h)))) / (2 * h)

            val pStart = project(px, py, pz)
            drawCircle(gradColor, radius = 8f, center = pStart)
            if (!dfdx.isNaN() && !dfdy.isNaN()) {
                val pEnd = project(px + dfdx.coerceIn(-1.5, 1.5) * 0.45, py + dfdy.coerceIn(-1.5, 1.5) * 0.45, pz)
                drawLine(gradColor, pStart, pEnd, strokeWidth = 4.5f)
                drawCircle(gradColor, radius = 4.5f, center = pEnd)
            }
        }

        Text(
            text = "Drag to rotate 3D surface · Amber arrow = ∇f",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        )
    }
}

enum class VectorFieldPreset(
    val title: String,
    val formulaLabel: String,
    val divLabel: String,
    val curlLabel: String,
    val eval: (Double, Double) -> Pair<Double, Double>
) {
    VORTEX("Rotational Vortex", "F(x,y) = (-y, x)", "∇·F = 0", "curl = 2", { x, y -> -y to x }),
    RADIAL_SOURCE("Radial Source", "F(x,y) = (x, y)", "∇·F = 2", "curl = 0", { x, y -> x to y }),
    SADDLE("Hyperbolic Saddle", "F(x,y) = (x, -y)", "∇·F = 0", "curl = 0", { x, y -> x to -y }),
    WAVE("Harmonic Flow", "F(x,y) = (sin(y), cos(x))", "∇·F = 0", "curl = -sin(x)-cos(y)", { x, y -> sin(y) to cos(x) })
}

@Composable
fun VectorAndComplexCanvas(
    isComplexMode: Boolean,
    vectorPreset: VectorFieldPreset,
    complexPowerN: Int,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val vecColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.tertiary
    val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("vector_complex_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val unitPx = minOf(w, h) * 0.14f

            drawLine(axisColor, Offset(0f, cy), Offset(w, cy), 1.8f)
            drawLine(axisColor, Offset(cx, 0f), Offset(cx, h), 1.8f)

            if (!isComplexMode) {
                // Vector Field Quiver
                val range = 3
                for (ix in -range..range) {
                    for (iy in -range..range) {
                        val x = ix.toDouble()
                        val y = iy.toDouble()
                        val (vx, vy) = vectorPreset.eval(x, y)
                        val sx = cx + ix * unitPx
                        val sy = cy - iy * unitPx
                        val mag = kotlin.math.hypot(vx, vy).coerceAtLeast(1e-6)
                        val scaleLen = (minOf(mag, 3.0) / 3.0) * unitPx * 0.72
                        val ex = sx + ((vx / mag) * scaleLen).toFloat()
                        val ey = sy - ((vy / mag) * scaleLen).toFloat()
                        val t = (mag / 4.2).toFloat().coerceIn(0f, 1f)
                        val c = Color(
                            red = vecColor.red * (1 - t) + accentColor.red * t,
                            green = vecColor.green * (1 - t) + accentColor.green * t,
                            blue = vecColor.blue * (1 - t) + accentColor.blue * t
                        )
                        drawLine(c, Offset(sx, sy), Offset(ex, ey), strokeWidth = 3f)
                        drawCircle(c, radius = 4f, center = Offset(ex, ey))
                    }
                }
            } else {
                // Complex Plane: Unit circle + Nth roots of unity + conformal phase rings
                val radiusPx = unitPx * 2.1f
                drawCircle(gridColor, radius = radiusPx, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                drawCircle(gridColor, radius = radiusPx * 0.5f, center = Offset(cx, cy), style = Stroke(width = 1.2f))

                val n = complexPowerN.coerceIn(2, 12)
                val pts = (0 until n).map { k ->
                    val angle = 2.0 * Math.PI * k / n
                    val px = cx + (radiusPx * cos(angle)).toFloat()
                    val py = cy - (radiusPx * sin(angle)).toFloat()
                    Offset(px, py)
                }
                for (i in pts.indices) {
                    val next = pts[(i + 1) % pts.size]
                    drawLine(vecColor.copy(alpha = 0.65f), pts[i], next, strokeWidth = 2.5f)
                    drawLine(axisColor.copy(alpha = 0.35f), Offset(cx, cy), pts[i], strokeWidth = 1.5f)
                    drawCircle(accentColor, radius = 8f, center = pts[i])
                }
            }
        }
    }
}
