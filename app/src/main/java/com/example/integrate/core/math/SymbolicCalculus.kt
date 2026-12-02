package com.example.integrate.core.math

import kotlin.math.abs

data class DifferentiationStep(
    val ruleName: String,
    val expressionLatex: String,
    val explanation: String
)

data class DifferentiationResult(
    val derivative: MathExpr,
    val steps: List<DifferentiationStep>
)

object SymbolicDifferentiator {

    fun differentiate(expr: MathExpr, variable: String = "x"): DifferentiationResult {
        val steps = mutableListOf<DifferentiationStep>()
        val raw = diffRecursive(expr, variable, steps)
        val simplified = MathSimplifier.simplify(raw)
        if (steps.isEmpty() || simplified != raw) {
            steps.add(
                DifferentiationStep(
                    ruleName = "Algebraic Simplification",
                    expressionLatex = simplified.toLatex(),
                    explanation = "Combine like terms and simplify constants."
                )
            )
        }
        return DifferentiationResult(simplified, steps)
    }

    private fun diffRecursive(
        expr: MathExpr,
        v: String,
        steps: MutableList<DifferentiationStep>
    ): MathExpr {
        return when (expr) {
            is MathExpr.NumberLiteral, is MathExpr.ConstantSymbol -> {
                steps.add(
                    DifferentiationStep(
                        ruleName = "Constant Rule",
                        expressionLatex = "0",
                        explanation = "The derivative of constant ${expr.toLatex()} with respect to $v is 0."
                    )
                )
                MathExpr.NumberLiteral(0.0)
            }

            is MathExpr.Variable -> {
                val res = if (expr.name == v) 1.0 else 0.0
                steps.add(
                    DifferentiationStep(
                        ruleName = if (expr.name == v) "Identity Rule" else "Constant Variable Rule",
                        expressionLatex = MathExpr.formatNumber(res),
                        explanation = if (expr.name == v) "d/d$v($v) = 1." else "Treating ${expr.name} as constant with respect to $v."
                    )
                )
                MathExpr.NumberLiteral(res)
            }

            is MathExpr.UnaryOp -> differentiateUnary(expr, v, steps)

            is MathExpr.BinaryOp -> when (expr.op) {
                BinaryOperator.ADD, BinaryOperator.SUB -> {
                    val dl = diffRecursive(expr.left, v, steps)
                    val dr = diffRecursive(expr.right, v, steps)
                    val combined = MathExpr.BinaryOp(expr.op, dl, dr)
                    steps.add(
                        DifferentiationStep(
                            ruleName = if (expr.op == BinaryOperator.ADD) "Sum Rule" else "Difference Rule",
                            expressionLatex = MathSimplifier.simplify(combined).toLatex(),
                            explanation = "Differentiate each term separately."
                        )
                    )
                    combined
                }

                BinaryOperator.MUL -> {
                    if (v !in expr.left.variables()) {
                        val dr = diffRecursive(expr.right, v, steps)
                        val res = MathExpr.BinaryOp(BinaryOperator.MUL, expr.left, dr)
                        steps.add(
                            DifferentiationStep(
                                ruleName = "Constant Multiple Rule",
                                expressionLatex = MathSimplifier.simplify(res).toLatex(),
                                explanation = "Factor out constant ${expr.left.toLatex()}."
                            )
                        )
                        res
                    } else if (v !in expr.right.variables()) {
                        val dl = diffRecursive(expr.left, v, steps)
                        val res = MathExpr.BinaryOp(BinaryOperator.MUL, dl, expr.right)
                        steps.add(
                            DifferentiationStep(
                                ruleName = "Constant Multiple Rule",
                                expressionLatex = MathSimplifier.simplify(res).toLatex(),
                                explanation = "Factor out constant ${expr.right.toLatex()}."
                            )
                        )
                        res
                    } else {
                        val dl = diffRecursive(expr.left, v, steps)
                        val dr = diffRecursive(expr.right, v, steps)
                        val term1 = MathExpr.BinaryOp(BinaryOperator.MUL, dl, expr.right)
                        val term2 = MathExpr.BinaryOp(BinaryOperator.MUL, expr.left, dr)
                        val res = MathExpr.BinaryOp(BinaryOperator.ADD, term1, term2)
                        steps.add(
                            DifferentiationStep(
                                ruleName = "Product Rule",
                                expressionLatex = MathSimplifier.simplify(res).toLatex(),
                                explanation = "Apply (fg)' = f'g + fg'."
                            )
                        )
                        res
                    }
                }

                BinaryOperator.DIV -> {
                    if (v !in expr.right.variables()) {
                        val dl = diffRecursive(expr.left, v, steps)
                        MathExpr.BinaryOp(BinaryOperator.DIV, dl, expr.right)
                    } else {
                        val dl = diffRecursive(expr.left, v, steps)
                        val dr = diffRecursive(expr.right, v, steps)
                        val num = MathExpr.BinaryOp(
                            BinaryOperator.SUB,
                            MathExpr.BinaryOp(BinaryOperator.MUL, dl, expr.right),
                            MathExpr.BinaryOp(BinaryOperator.MUL, expr.left, dr)
                        )
                        val den = MathExpr.BinaryOp(BinaryOperator.POW, expr.right, MathExpr.NumberLiteral(2.0))
                        val res = MathExpr.BinaryOp(BinaryOperator.DIV, num, den)
                        steps.add(
                            DifferentiationStep(
                                ruleName = "Quotient Rule",
                                expressionLatex = MathSimplifier.simplify(res).toLatex(),
                                explanation = "Apply (f/g)' = (f'g - fg') / g^2."
                            )
                        )
                        res
                    }
                }

                BinaryOperator.POW -> differentiatePower(expr.left, expr.right, v, steps)
            }
        }
    }

    private fun differentiatePower(
        base: MathExpr,
        exp: MathExpr,
        v: String,
        steps: MutableList<DifferentiationStep>
    ): MathExpr {
        val baseHasVar = v in base.variables()
        val expHasVar = v in exp.variables()

        return when {
            !baseHasVar && !expHasVar -> MathExpr.NumberLiteral(0.0)
            baseHasVar && !expHasVar -> {
                // Power rule + Chain rule: n * u^(n-1) * u'
                val newExp = MathSimplifier.simplify(
                    MathExpr.BinaryOp(BinaryOperator.SUB, exp, MathExpr.NumberLiteral(1.0))
                )
                val powerPart = MathExpr.BinaryOp(
                    BinaryOperator.MUL,
                    exp,
                    MathExpr.BinaryOp(BinaryOperator.POW, base, newExp)
                )
                val res = if (base is MathExpr.Variable && base.name == v) {
                    powerPart
                } else {
                    val du = diffRecursive(base, v, steps)
                    MathExpr.BinaryOp(BinaryOperator.MUL, powerPart, du)
                }
                steps.add(
                    DifferentiationStep(
                        ruleName = if (base is MathExpr.Variable) "Power Rule" else "Power & Chain Rule",
                        expressionLatex = MathSimplifier.simplify(res).toLatex(),
                        explanation = "Bring down exponent ${exp.toLatex()} and reduce power by 1."
                    )
                )
                res
            }
            !baseHasVar && expHasVar -> {
                // Exponential rule: a^u * ln(a) * u'
                val du = diffRecursive(exp, v, steps)
                val basePow = MathExpr.BinaryOp(BinaryOperator.POW, base, exp)
                val lnBase = if (base is MathExpr.ConstantSymbol && base.constant == MathConstant.E_CONST) {
                    MathExpr.NumberLiteral(1.0)
                } else {
                    MathExpr.UnaryOp(UnaryFunction.LN, base)
                }
                val res = MathExpr.BinaryOp(
                    BinaryOperator.MUL,
                    MathExpr.BinaryOp(BinaryOperator.MUL, basePow, lnBase),
                    du
                )
                steps.add(
                    DifferentiationStep(
                        ruleName = "Exponential Rule",
                        expressionLatex = MathSimplifier.simplify(res).toLatex(),
                        explanation = "d/d$v(a^u) = a^u ln(a) u'."
                    )
                )
                res
            }
            else -> {
                // Logarithmic differentiation: d/dx(u^v) = u^v * (v' ln(u) + v * u'/u)
                val du = diffRecursive(base, v, steps)
                val dv = diffRecursive(exp, v, steps)
                val term1 = MathExpr.BinaryOp(BinaryOperator.MUL, dv, MathExpr.UnaryOp(UnaryFunction.LN, base))
                val term2 = MathExpr.BinaryOp(
                    BinaryOperator.MUL,
                    exp,
                    MathExpr.BinaryOp(BinaryOperator.DIV, du, base)
                )
                val res = MathExpr.BinaryOp(
                    BinaryOperator.MUL,
                    MathExpr.BinaryOp(BinaryOperator.POW, base, exp),
                    MathExpr.BinaryOp(BinaryOperator.ADD, term1, term2)
                )
                steps.add(
                    DifferentiationStep(
                        ruleName = "Logarithmic Differentiation",
                        expressionLatex = MathSimplifier.simplify(res).toLatex(),
                        explanation = "Apply d/d$v(u^w) = u^w (w' ln(u) + w u'/u)."
                    )
                )
                res
            }
        }
    }

    private fun differentiateUnary(
        expr: MathExpr.UnaryOp,
        v: String,
        steps: MutableList<DifferentiationStep>
    ): MathExpr {
        val u = expr.operand
        if (expr.op == UnaryFunction.NEG) {
            return MathExpr.UnaryOp(UnaryFunction.NEG, diffRecursive(u, v, steps))
        }
        val du = if (u is MathExpr.Variable && u.name == v) {
            MathExpr.NumberLiteral(1.0)
        } else {
            diffRecursive(u, v, steps)
        }
        val outer = when (expr.op) {
            UnaryFunction.SIN -> MathExpr.UnaryOp(UnaryFunction.COS, u)
            UnaryFunction.COS -> MathExpr.UnaryOp(UnaryFunction.NEG, MathExpr.UnaryOp(UnaryFunction.SIN, u))
            UnaryFunction.TAN -> MathExpr.BinaryOp(
                BinaryOperator.POW,
                MathExpr.UnaryOp(UnaryFunction.SEC, u),
                MathExpr.NumberLiteral(2.0)
            )
            UnaryFunction.SEC -> MathExpr.BinaryOp(
                BinaryOperator.MUL,
                MathExpr.UnaryOp(UnaryFunction.SEC, u),
                MathExpr.UnaryOp(UnaryFunction.TAN, u)
            )
            UnaryFunction.CSC -> MathExpr.UnaryOp(
                UnaryFunction.NEG,
                MathExpr.BinaryOp(
                    BinaryOperator.MUL,
                    MathExpr.UnaryOp(UnaryFunction.CSC, u),
                    MathExpr.UnaryOp(UnaryFunction.COT, u)
                )
            )
            UnaryFunction.COT -> MathExpr.UnaryOp(
                UnaryFunction.NEG,
                MathExpr.BinaryOp(
                    BinaryOperator.POW,
                    MathExpr.UnaryOp(UnaryFunction.CSC, u),
                    MathExpr.NumberLiteral(2.0)
                )
            )
            UnaryFunction.ASIN -> MathExpr.BinaryOp(
                BinaryOperator.DIV,
                MathExpr.NumberLiteral(1.0),
                MathExpr.UnaryOp(
                    UnaryFunction.SQRT,
                    MathExpr.BinaryOp(
                        BinaryOperator.SUB,
                        MathExpr.NumberLiteral(1.0),
                        MathExpr.BinaryOp(BinaryOperator.POW, u, MathExpr.NumberLiteral(2.0))
                    )
                )
            )
            UnaryFunction.ACOS -> MathExpr.UnaryOp(
                UnaryFunction.NEG,
                MathExpr.BinaryOp(
                    BinaryOperator.DIV,
                    MathExpr.NumberLiteral(1.0),
                    MathExpr.UnaryOp(
                        UnaryFunction.SQRT,
                        MathExpr.BinaryOp(
                            BinaryOperator.SUB,
                            MathExpr.NumberLiteral(1.0),
                            MathExpr.BinaryOp(BinaryOperator.POW, u, MathExpr.NumberLiteral(2.0))
                        )
                    )
                )
            )
            UnaryFunction.ATAN -> MathExpr.BinaryOp(
                BinaryOperator.DIV,
                MathExpr.NumberLiteral(1.0),
                MathExpr.BinaryOp(
                    BinaryOperator.ADD,
                    MathExpr.NumberLiteral(1.0),
                    MathExpr.BinaryOp(BinaryOperator.POW, u, MathExpr.NumberLiteral(2.0))
                )
            )
            UnaryFunction.SINH -> MathExpr.UnaryOp(UnaryFunction.COSH, u)
            UnaryFunction.COSH -> MathExpr.UnaryOp(UnaryFunction.SINH, u)
            UnaryFunction.TANH -> MathExpr.BinaryOp(
                BinaryOperator.DIV,
                MathExpr.NumberLiteral(1.0),
                MathExpr.BinaryOp(
                    BinaryOperator.POW,
                    MathExpr.UnaryOp(UnaryFunction.COSH, u),
                    MathExpr.NumberLiteral(2.0)
                )
            )
            UnaryFunction.LN -> MathExpr.BinaryOp(BinaryOperator.DIV, MathExpr.NumberLiteral(1.0), u)
            UnaryFunction.LOG10 -> MathExpr.BinaryOp(
                BinaryOperator.DIV,
                MathExpr.NumberLiteral(1.0),
                MathExpr.BinaryOp(
                    BinaryOperator.MUL,
                    u,
                    MathExpr.UnaryOp(UnaryFunction.LN, MathExpr.NumberLiteral(10.0))
                )
            )
            UnaryFunction.EXP -> MathExpr.UnaryOp(UnaryFunction.EXP, u)
            UnaryFunction.SQRT -> MathExpr.BinaryOp(
                BinaryOperator.DIV,
                MathExpr.NumberLiteral(1.0),
                MathExpr.BinaryOp(
                    BinaryOperator.MUL,
                    MathExpr.NumberLiteral(2.0),
                    MathExpr.UnaryOp(UnaryFunction.SQRT, u)
                )
            )
            UnaryFunction.ABS -> MathExpr.BinaryOp(BinaryOperator.DIV, u, MathExpr.UnaryOp(UnaryFunction.ABS, u))
            UnaryFunction.NEG -> throw IllegalStateException()
        }
        val combined = MathExpr.BinaryOp(BinaryOperator.MUL, outer, du)
        steps.add(
            DifferentiationStep(
                ruleName = if (u is MathExpr.Variable && u.name == v) "${expr.op.symbol.uppercase()} Rule" else "Chain Rule (${expr.op.symbol})",
                expressionLatex = MathSimplifier.simplify(combined).toLatex(),
                explanation = "Differentiate outer ${expr.op.symbol} and multiply by inner derivative."
            )
        )
        return combined
    }
}

object SymbolicIntegrator {
    /**
     * Basic symbolic antiderivative engine for elementary forms (polynomials, 1/x, exp, sin, cos).
     * Returns null when a closed-form elementary rule in this subset is not matched.
     */
    fun integrate(expr: MathExpr, variable: String = "x"): MathExpr? {
        val simplified = MathSimplifier.simplify(expr)
        val raw = integrateInternal(simplified, variable) ?: return null
        return MathSimplifier.simplify(raw)
    }

    private fun integrateInternal(expr: MathExpr, v: String): MathExpr? = when (expr) {
        is MathExpr.NumberLiteral, is MathExpr.ConstantSymbol ->
            MathExpr.BinaryOp(BinaryOperator.MUL, expr, MathExpr.Variable(v))

        is MathExpr.Variable -> if (expr.name == v) {
            MathExpr.BinaryOp(
                BinaryOperator.DIV,
                MathExpr.BinaryOp(BinaryOperator.POW, expr, MathExpr.NumberLiteral(2.0)),
                MathExpr.NumberLiteral(2.0)
            )
        } else {
            MathExpr.BinaryOp(BinaryOperator.MUL, expr, MathExpr.Variable(v))
        }

        is MathExpr.UnaryOp -> when (expr.op) {
            UnaryFunction.NEG -> integrateInternal(expr.operand, v)?.let { MathExpr.UnaryOp(UnaryFunction.NEG, it) }
            UnaryFunction.SIN -> {
                if (expr.operand is MathExpr.Variable && expr.operand.name == v) {
                    MathExpr.UnaryOp(UnaryFunction.NEG, MathExpr.UnaryOp(UnaryFunction.COS, expr.operand))
                } else null
            }
            UnaryFunction.COS -> {
                if (expr.operand is MathExpr.Variable && expr.operand.name == v) {
                    MathExpr.UnaryOp(UnaryFunction.SIN, expr.operand)
                } else null
            }
            UnaryFunction.EXP -> {
                if (expr.operand is MathExpr.Variable && expr.operand.name == v) {
                    MathExpr.UnaryOp(UnaryFunction.EXP, expr.operand)
                } else null
            }
            else -> null
        }

        is MathExpr.BinaryOp -> when (expr.op) {
            BinaryOperator.ADD, BinaryOperator.SUB -> {
                val l = integrateInternal(expr.left, v) ?: return null
                val r = integrateInternal(expr.right, v) ?: return null
                MathExpr.BinaryOp(expr.op, l, r)
            }
            BinaryOperator.MUL -> {
                if (v !in expr.left.variables()) {
                    integrateInternal(expr.right, v)?.let { MathExpr.BinaryOp(BinaryOperator.MUL, expr.left, it) }
                } else if (v !in expr.right.variables()) {
                    integrateInternal(expr.left, v)?.let { MathExpr.BinaryOp(BinaryOperator.MUL, expr.right, it) }
                } else null
            }
            BinaryOperator.DIV -> {
                if (v !in expr.right.variables()) {
                    integrateInternal(expr.left, v)?.let { MathExpr.BinaryOp(BinaryOperator.DIV, it, expr.right) }
                } else if (expr.left is MathExpr.NumberLiteral && expr.right is MathExpr.Variable && expr.right.name == v) {
                    MathExpr.BinaryOp(
                        BinaryOperator.MUL,
                        expr.left,
                        MathExpr.UnaryOp(UnaryFunction.LN, MathExpr.UnaryOp(UnaryFunction.ABS, expr.right))
                    )
                } else null
            }
            BinaryOperator.POW -> {
                if (expr.left is MathExpr.Variable && expr.left.name == v && v !in expr.right.variables()) {
                    if (expr.right is MathExpr.NumberLiteral && abs(expr.right.value + 1.0) < 1e-12) {
                        MathExpr.UnaryOp(UnaryFunction.LN, MathExpr.UnaryOp(UnaryFunction.ABS, expr.left))
                    } else {
                        val newExp = MathExpr.BinaryOp(BinaryOperator.ADD, expr.right, MathExpr.NumberLiteral(1.0))
                        MathExpr.BinaryOp(
                            BinaryOperator.DIV,
                            MathExpr.BinaryOp(BinaryOperator.POW, expr.left, newExp),
                            newExp
                        )
                    }
                } else if (expr.left is MathExpr.ConstantSymbol && expr.left.constant == MathConstant.E_CONST &&
                    expr.right is MathExpr.Variable && expr.right.name == v
                ) {
                    expr
                } else null
            }
        }
    }
}

enum class RiemannMethod { LEFT, RIGHT, MIDPOINT, TRAPEZOID }

object NumericalCalculus {

    fun derivativeAt(expr: MathExpr, x: Double, variable: String = "x", h: Double = 1e-5): Double {
        val fPlus = expr.evaluate(mapOf(variable to (x + h)))
        val fMinus = expr.evaluate(mapOf(variable to (x - h)))
        return if (fPlus.isNaN() || fMinus.isNaN()) Double.NaN else (fPlus - fMinus) / (2.0 * h)
    }

    fun riemannSum(
        expr: MathExpr,
        a: Double,
        b: Double,
        n: Int,
        method: RiemannMethod,
        variable: String = "x"
    ): Double {
        if (n <= 0 || a == b) return 0.0
        val dx = (b - a) / n
        var sum = 0.0
        for (i in 0 until n) {
            val xLeft = a + i * dx
            val xRight = xLeft + dx
            val height = when (method) {
                RiemannMethod.LEFT -> expr.evaluate(mapOf(variable to xLeft))
                RiemannMethod.RIGHT -> expr.evaluate(mapOf(variable to xRight))
                RiemannMethod.MIDPOINT -> expr.evaluate(mapOf(variable to ((xLeft + xRight) / 2.0)))
                RiemannMethod.TRAPEZOID -> {
                    val fl = expr.evaluate(mapOf(variable to xLeft))
                    val fr = expr.evaluate(mapOf(variable to xRight))
                    if (fl.isNaN() || fr.isNaN()) Double.NaN else (fl + fr) / 2.0
                }
            }
            if (height.isNaN()) return Double.NaN
            sum += height * dx
        }
        return sum
    }

    fun definiteIntegralSimpson(
        expr: MathExpr,
        a: Double,
        b: Double,
        subIntervals: Int = 200,
        variable: String = "x"
    ): Double {
        val n = if (subIntervals % 2 == 0) subIntervals else subIntervals + 1
        if (a == b) return 0.0
        val h = (b - a) / n
        val fa = expr.evaluate(mapOf(variable to a))
        val fb = expr.evaluate(mapOf(variable to b))
        if (fa.isNaN() || fb.isNaN()) return Double.NaN
        var total = fa + fb
        for (i in 1 until n) {
            val x = a + i * h
            val fx = expr.evaluate(mapOf(variable to x))
            if (fx.isNaN()) return Double.NaN
            total += (if (i % 2 == 0) 2.0 else 4.0) * fx
        }
        return total * h / 3.0
    }

    fun findRootNewton(
        expr: MathExpr,
        initialGuess: Double,
        variable: String = "x",
        maxIterations: Int = 40,
        tolerance: Double = 1e-9
    ): Double? {
        var x = initialGuess
        repeat(maxIterations) {
            val fx = expr.evaluate(mapOf(variable to x))
            if (fx.isNaN()) return null
            if (abs(fx) < tolerance) return x
            val dfx = derivativeAt(expr, x, variable)
            if (dfx.isNaN() || abs(dfx) < 1e-12) return null
            x -= fx / dfx
        }
        val finalVal = expr.evaluate(mapOf(variable to x))
        return if (!finalVal.isNaN() && abs(finalVal) < 1e-5) x else null
    }

    data class LimitApproximation(
        val leftTable: List<Pair<Double, Double>>,
        val rightTable: List<Pair<Double, Double>>,
        val leftEstimate: Double,
        val rightEstimate: Double,
        val twoSidedExists: Boolean
    )

    fun estimateLimit(expr: MathExpr, target: Double, variable: String = "x"): LimitApproximation {
        val deltas = listOf(0.1, 0.01, 0.001, 0.0001)
        val left = deltas.map { d ->
            val x = target - d
            x to expr.evaluate(mapOf(variable to x))
        }
        val right = deltas.map { d ->
            val x = target + d
            x to expr.evaluate(mapOf(variable to x))
        }
        val lEst = left.last().second
        val rEst = right.last().second
        val exists = !lEst.isNaN() && !rEst.isNaN() &&
            !lEst.isInfinite() && !rEst.isInfinite() &&
            abs(lEst - rEst) < 1e-2
        return LimitApproximation(left, right, lEst, rEst, exists)
    }
}
