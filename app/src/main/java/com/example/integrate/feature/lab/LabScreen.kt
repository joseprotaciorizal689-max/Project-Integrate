package com.example.integrate.feature.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.integrate.LabLaunchConfig
import com.example.integrate.core.graph.GraphViewport
import com.example.integrate.core.graph.InteractiveGraph2DCanvas
import com.example.integrate.core.graph.PlottedFunction
import com.example.integrate.core.graph.Surface3DCanvas
import com.example.integrate.core.graph.VectorAndComplexCanvas
import com.example.integrate.core.graph.VectorFieldPreset
import com.example.integrate.core.latex.MathDisplayCard
import com.example.integrate.core.math.MathExpr
import com.example.integrate.core.math.MathParser
import com.example.integrate.core.math.NumericalCalculus
import com.example.integrate.core.math.ParseResult
import com.example.integrate.core.math.RiemannMethod
import com.example.integrate.core.math.SymbolicDifferentiator
import com.example.integrate.core.math.SymbolicIntegrator
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.StatusPill
import com.example.integrate.domain.curriculum.LabMode
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabScreen(
    initialConfig: LabLaunchConfig,
    onSaveSnapshotToNotebook: (title: String, body: String, latex: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeLab by remember(initialConfig) { mutableStateOf(initialConfig.mode) }
    var exprInput1 by remember(initialConfig) { mutableStateOf(initialConfig.primaryExpression) }
    var exprInput2 by remember(initialConfig) { mutableStateOf(initialConfig.secondaryExpression.orEmpty()) }
    var paramA by remember { mutableFloatStateOf(1f) }
    var viewport by remember { mutableStateOf(GraphViewport(centerX = 0.0, centerY = 0.0, scalePxPerUnit = 60f)) }

    // Derivative Lab state
    var tangentX by remember(initialConfig) { mutableDoubleStateOf(initialConfig.x0) }
    var secantH by remember { mutableDoubleStateOf(1.2) }
    var animateSecant by remember { mutableStateOf(false) }
    var showSymbolicDerivative by remember { mutableStateOf(true) }

    // Integral Lab state
    var boundA by remember(initialConfig) { mutableDoubleStateOf(initialConfig.boundA) }
    var boundB by remember(initialConfig) { mutableDoubleStateOf(initialConfig.boundB) }
    var rectCount by remember { mutableIntStateOf(8) }
    var riemannMethod by remember { mutableStateOf(RiemannMethod.MIDPOINT) }

    // Limit Lab state
    var limitTarget by remember(initialConfig) { mutableDoubleStateOf(initialConfig.x0) }
    var epsilonBand by remember { mutableDoubleStateOf(0.4) }

    // Series Lab state
    var taylorPreset by remember { mutableStateOf("sin(x)") }
    var taylorDegree by remember { mutableIntStateOf(5) }

    // Vector / Complex Lab state
    var isComplexPlane by remember { mutableStateOf(false) }
    var vectorPreset by remember { mutableStateOf(VectorFieldPreset.VORTEX) }
    var complexRootsN by remember { mutableIntStateOf(5) }

    // 3D Lab state
    var surfaceExprInput by remember { mutableStateOf("sin(x)*cos(y)") }
    var probeX by remember { mutableDoubleStateOf(0.5) }
    var probeY by remember { mutableDoubleStateOf(0.5) }

    // Polar toggle in Function Explorer
    var polarMode by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(animateSecant) {
        while (animateSecant) {
            delay(50L)
            secantH = if (secantH > 0.04) secantH * 0.94 else 1.5
        }
    }

    val parse1 = remember(exprInput1) { MathParser.parse(exprInput1) }
    val parse2 = remember(exprInput2) { if (exprInput2.isBlank()) null else MathParser.parse(exprInput2) }
    val expr1 = (parse1 as? ParseResult.Success)?.expr
    val expr2 = (parse2 as? ParseResult.Success)?.expr

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("lab_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Lab Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val labels = mapOf(
                    LabMode.DERIVATIVE_LAB to "Derivative Lab",
                    LabMode.INTEGRAL_LAB to "Integral Lab",
                    LabMode.LIMIT_LAB to "Limit Lab",
                    LabMode.SERIES_LAB to "Series & Taylor",
                    LabMode.FUNCTION_EXPLORER to "2D / Polar Grapher",
                    LabMode.VECTOR_COMPLEX_LAB to "Vector & Complex",
                    LabMode.MULTIVARIABLE_3D_LAB to "3D Surfaces & ∇f"
                )
                items(LabMode.entries) { mode ->
                    FilterChip(
                        selected = activeLab == mode,
                        onClick = {
                            activeLab = mode
                            when (mode) {
                                LabMode.LIMIT_LAB -> if (exprInput1 == "x^2") { exprInput1 = "sin(x)/x"; limitTarget = 0.0 }
                                LabMode.SERIES_LAB -> exprInput1 = taylorPreset
                                else -> Unit
                            }
                        },
                        label = { Text(labels[mode] ?: mode.name) },
                        modifier = Modifier.testTag("lab_chip_${mode.name}")
                    )
                }
            }
        }

        if (savedBanner) {
            item {
                StatusPill("Saved Lab experiment snapshot to Notebook", MaterialTheme.colorScheme.primary)
            }
        }

        // Visualization Canvas
        item {
            when (activeLab) {
                LabMode.VECTOR_COMPLEX_LAB -> {
                    VectorAndComplexCanvas(
                        isComplexMode = isComplexPlane,
                        vectorPreset = vectorPreset,
                        complexPowerN = complexRootsN,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                    )
                }
                LabMode.MULTIVARIABLE_3D_LAB -> {
                    val surfExpr = remember(surfaceExprInput) {
                        MathParser.parseOrNull(surfaceExprInput) ?: MathParser.parseOrNull("x^2 + y^2")!!
                    }
                    Surface3DCanvas(
                        expr = surfExpr,
                        probePoint = probeX to probeY,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                    )
                }
                else -> {
                    val functions = buildList {
                        if (activeLab == LabMode.SERIES_LAB) {
                            MathParser.parseOrNull(taylorPreset)?.let {
                                add(PlottedFunction(it, taylorPreset, primaryColor))
                            }
                            buildTaylorPolynomialExpr(taylorPreset, taylorDegree)?.let {
                                add(PlottedFunction(it, "T_$taylorDegree(x)", tertiaryColor, isDashed = true))
                            }
                        } else if (!polarMode) {
                            if (expr1 != null) add(PlottedFunction(expr1, exprInput1, primaryColor))
                            if (expr2 != null) add(PlottedFunction(expr2, exprInput2, secondaryColor, isDashed = true))
                            if (activeLab == LabMode.DERIVATIVE_LAB && showSymbolicDerivative && expr1 != null) {
                                val deriv = SymbolicDifferentiator.differentiate(expr1).derivative
                                add(PlottedFunction(deriv, "f'(x)", secondaryColor, strokeWidth = 3.2f, isDashed = true))
                            }
                        }
                    }

                    InteractiveGraph2DCanvas(
                        functions = functions,
                        viewport = viewport,
                        onViewportChange = { viewport = it },
                        tangentAtX = if (activeLab == LabMode.DERIVATIVE_LAB) tangentX else null,
                        secantDeltaH = if (activeLab == LabMode.DERIVATIVE_LAB) secantH else null,
                        riemannExpr = if (activeLab == LabMode.INTEGRAL_LAB) expr1 else null,
                        riemannBounds = if (activeLab == LabMode.INTEGRAL_LAB) boundA to boundB else null,
                        riemannCount = rectCount,
                        riemannMethod = riemannMethod,
                        polarExpr = if (activeLab == LabMode.FUNCTION_EXPLORER && polarMode) expr1 else null,
                        epsilonDeltaTarget = if (activeLab == LabMode.LIMIT_LAB) limitTarget to epsilonBand else null,
                        parameterBindings = mapOf("a" to paramA.toDouble()),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                    )
                }
            }
        }

        // Lab Controls & Live Mathematical Telemetry
        item {
            ScientificCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Interactive Controls",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(onClick = { viewport = GraphViewport(0.0, 0.0, 60f) }) {
                            Icon(Icons.Outlined.CenterFocusStrong, contentDescription = "Reset viewport")
                        }
                        IconButton(onClick = {
                            onSaveSnapshotToNotebook(
                                "Lab Snapshot: ${activeLab.name}",
                                "Expression: $exprInput1\nParameters: x0=$tangentX, bounds=[$boundA, $boundB], n=$rectCount",
                                expr1?.toLatex() ?: exprInput1
                            )
                            savedBanner = true
                        }) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save snapshot to notebook")
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                when (activeLab) {
                    LabMode.FUNCTION_EXPLORER, LabMode.DERIVATIVE_LAB, LabMode.INTEGRAL_LAB, LabMode.LIMIT_LAB -> {
                        OutlinedTextField(
                            value = exprInput1,
                            onValueChange = { exprInput1 = it },
                            label = { Text(if (polarMode) "r(theta) (e.g. 2*cos(3*theta))" else "f(x) (use 'a' for slider param)") },
                            singleLine = true,
                            isError = parse1 is ParseResult.Error,
                            modifier = Modifier.fillMaxWidth().testTag("lab_expr1_input")
                        )
                        if (parse1 is ParseResult.Error) {
                            Text(parse1.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    else -> Unit
                }

                when (activeLab) {
                    LabMode.FUNCTION_EXPLORER -> {
                        OutlinedTextField(
                            value = exprInput2,
                            onValueChange = { exprInput2 = it },
                            label = { Text("g(x) secondary overlay (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Polar Mode r(theta)", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = polarMode, onCheckedChange = {
                                polarMode = it
                                if (it && exprInput1 == "x^2") exprInput1 = "2*cos(3*theta)"
                                if (!it && exprInput1 == "2*cos(3*theta)") exprInput1 = "x^2"
                            })
                        }
                        Text("Parameter a = ${MathExpr.formatNumber(paramA.toDouble())}", style = MaterialTheme.typography.labelMedium)
                        Slider(value = paramA, onValueChange = { paramA = it }, valueRange = -3f..3f)
                        expr1?.let {
                            val root = NumericalCalculus.findRootNewton(it, 1.0)
                            Text(
                                text = "Newton root near 1.0: ${root?.let { r -> MathExpr.formatNumber(r) } ?: "none found nearby"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    LabMode.DERIVATIVE_LAB -> {
                        expr1?.let { f ->
                            val diff = remember(f) { SymbolicDifferentiator.differentiate(f) }
                            val fVal = f.evaluate(mapOf("x" to tangentX))
                            val slope = diff.derivative.evaluate(mapOf("x" to tangentX))
                            val secSlope = if (abs(secantH) > 1e-6) {
                                (f.evaluate(mapOf("x" to (tangentX + secantH))) - fVal) / secantH
                            } else Double.NaN

                            MathDisplayCard(latex = "f'(x) = ${diff.derivative.toLatex()}", label = "Symbolic Derivative")
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "At x₀ = ${MathExpr.formatNumber(tangentX)}: Tangent f'(x₀) = ${MathExpr.formatNumber(slope)} | Secant (h=${MathExpr.formatNumber(secantH)}) = ${MathExpr.formatNumber(secSlope)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Tangent point x₀ = ${MathExpr.formatNumber(tangentX)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = tangentX.toFloat(), onValueChange = { tangentX = it.toDouble() }, valueRange = -4f..4f)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Secant step h = ${MathExpr.formatNumber(secantH)}", style = MaterialTheme.typography.labelSmall)
                            OutlinedButton(onClick = { animateSecant = !animateSecant }) {
                                Icon(if (animateSecant) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (animateSecant) "Pause h→0" else "Animate h→0")
                            }
                        }
                        Slider(value = secantH.toFloat(), onValueChange = { secantH = it.toDouble() }, valueRange = 0.02f..2.5f)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Overlay f'(x) graph", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = showSymbolicDerivative, onCheckedChange = { showSymbolicDerivative = it })
                        }
                    }

                    LabMode.INTEGRAL_LAB -> {
                        expr1?.let { f ->
                            val riemann = NumericalCalculus.riemannSum(f, boundA, boundB, rectCount, riemannMethod)
                            val exactNum = NumericalCalculus.definiteIntegralSimpson(f, boundA, boundB)
                            val anti = SymbolicIntegrator.integrate(f)

                            if (anti != null) {
                                MathDisplayCard(latex = "\\int f(x)\\,dx = ${anti.toLatex()} + C", label = "Symbolic Antiderivative")
                                Spacer(Modifier.height(8.dp))
                            }
                            Text(
                                text = "${riemannMethod.name} Sum (n=$rectCount) = ${MathExpr.formatNumber(riemann)} | Simpson Exact ≈ ${MathExpr.formatNumber(exactNum)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RiemannMethod.entries.forEach { m ->
                                FilterChip(
                                    selected = riemannMethod == m,
                                    onClick = { riemannMethod = m },
                                    label = { Text(m.name) }
                                )
                            }
                        }
                        Text("Rectangles n = $rectCount", style = MaterialTheme.typography.labelSmall)
                        Slider(value = rectCount.toFloat(), onValueChange = { rectCount = it.roundToInt().coerceIn(1, 60) }, valueRange = 1f..60f)
                        Text("Lower bound a = ${MathExpr.formatNumber(boundA)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = boundA.toFloat(), onValueChange = { boundA = it.toDouble() }, valueRange = -4f..3f)
                        Text("Upper bound b = ${MathExpr.formatNumber(boundB)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = boundB.toFloat(), onValueChange = { boundB = it.toDouble() }, valueRange = -2f..5f)
                    }

                    LabMode.LIMIT_LAB -> {
                        Text("Target x₀ = ${MathExpr.formatNumber(limitTarget)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = limitTarget.toFloat(), onValueChange = { limitTarget = it.toDouble() }, valueRange = -3f..3f)
                        Text("Tolerance band ε = ${MathExpr.formatNumber(epsilonBand)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = epsilonBand.toFloat(), onValueChange = { epsilonBand = it.toDouble() }, valueRange = 0.05f..1.5f)
                        expr1?.let { f ->
                            val approx = NumericalCalculus.estimateLimit(f, limitTarget)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Left approach: ${MathExpr.formatNumber(approx.leftEstimate)} | Right approach: ${MathExpr.formatNumber(approx.rightEstimate)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (approx.twoSidedExists) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = if (approx.twoSidedExists) "Two-sided limit appears to exist!" else "One-sided estimates diverge or jump.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    LabMode.SERIES_LAB -> {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("sin(x)", "cos(x)", "exp(x)", "1/(1-x)").forEach { p ->
                                FilterChip(selected = taylorPreset == p, onClick = { taylorPreset = p }, label = { Text(p) })
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Taylor Polynomial Degree N = $taylorDegree", style = MaterialTheme.typography.labelMedium)
                        Slider(value = taylorDegree.toFloat(), onValueChange = { taylorDegree = it.roundToInt().coerceIn(1, 9) }, valueRange = 1f..9f, steps = 7)
                        val trueExpr = MathParser.parseOrNull(taylorPreset)
                        val polyExpr = buildTaylorPolynomialExpr(taylorPreset, taylorDegree)
                        if (trueExpr != null && polyExpr != null) {
                            val errAt1 = abs(trueExpr.evaluate(mapOf("x" to 1.0)) - polyExpr.evaluate(mapOf("x" to 1.0)))
                            Text(
                                text = "Approximation error at x = 1.0: |f(1) - T_$taylorDegree(1)| = ${MathExpr.formatNumber(errAt1)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    LabMode.VECTOR_COMPLEX_LAB -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Complex Plane (zⁿ = 1 Roots)", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = isComplexPlane, onCheckedChange = { isComplexPlane = it })
                        }
                        if (!isComplexPlane) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VectorFieldPreset.entries.forEach { preset ->
                                    FilterChip(
                                        selected = vectorPreset == preset,
                                        onClick = { vectorPreset = preset },
                                        label = { Text(preset.title) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${vectorPreset.formulaLabel} · ${vectorPreset.divLabel} · ${vectorPreset.curlLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text("Nth Roots of Unity: n = $complexRootsN", style = MaterialTheme.typography.labelMedium)
                            Slider(value = complexRootsN.toFloat(), onValueChange = { complexRootsN = it.roundToInt().coerceIn(2, 12) }, valueRange = 2f..12f, steps = 9)
                        }
                    }

                    LabMode.MULTIVARIABLE_3D_LAB -> {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("sin(x)*cos(y)", "x^2 + y^2", "x^2 - y^2", "4 - x^2 - y^2").forEach { s ->
                                FilterChip(selected = surfaceExprInput == s, onClick = { surfaceExprInput = s }, label = { Text(s) })
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = surfaceExprInput,
                            onValueChange = { surfaceExprInput = it },
                            label = { Text("z = f(x, y)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Gradient Probe x₀ = ${MathExpr.formatNumber(probeX)}, y₀ = ${MathExpr.formatNumber(probeY)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = probeX.toFloat(), onValueChange = { probeX = it.toDouble() }, valueRange = -2f..2f)
                        Slider(value = probeY.toFloat(), onValueChange = { probeY = it.toDouble() }, valueRange = -2f..2f)
                    }
                }
            }
        }
    }
}

private fun buildTaylorPolynomialExpr(preset: String, degree: Int): MathExpr? {
    val terms = mutableListOf<String>()
    when (preset) {
        "exp(x)" -> {
            var fact = 1.0
            for (n in 0..degree) {
                if (n > 0) fact *= n
                terms.add(if (n == 0) "1" else "x^$n/$fact")
            }
        }
        "sin(x)" -> {
            for (n in 0..degree) {
                if (n % 2 == 1) {
                    val fact = (1..n).fold(1.0) { acc, v -> acc * v }
                    val sign = if (((n - 1) / 2) % 2 == 0) "+" else "-"
                    terms.add("$sign x^$n/$fact")
                }
            }
        }
        "cos(x)" -> {
            for (n in 0..degree) {
                if (n % 2 == 0) {
                    val fact = (1..n).fold(1.0) { acc, v -> acc * v }
                    val sign = if ((n / 2) % 2 == 0) "+" else "-"
                    terms.add(if (n == 0) "1" else "$sign x^$n/$fact")
                }
            }
        }
        "1/(1-x)" -> {
            for (n in 0..degree) {
                terms.add(if (n == 0) "1" else "x^$n")
            }
        }
    }
    if (terms.isEmpty()) return null
    val joined = terms.joinToString(" + ").replace("+ -", "- ").removePrefix("+ ")
    return MathParser.parseOrNull(joined)
}
