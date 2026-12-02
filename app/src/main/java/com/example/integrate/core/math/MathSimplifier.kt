package com.example.integrate.core.math

import kotlin.math.abs
import kotlin.math.pow

object MathSimplifier {

    fun simplify(expr: MathExpr, maxPasses: Int = 6): MathExpr {
        var current = expr
        repeat(maxPasses) {
            val next = combineLikeTerms(simplifyOnce(current))
            if (next == current) return next
            current = next
        }
        return current
    }

    private fun simplifyOnce(expr: MathExpr): MathExpr = when (expr) {
        is MathExpr.NumberLiteral, is MathExpr.ConstantSymbol, is MathExpr.Variable -> expr
        is MathExpr.UnaryOp -> simplifyUnary(expr.op, simplifyOnce(expr.operand))
        is MathExpr.BinaryOp -> simplifyBinary(expr.op, simplifyOnce(expr.left), simplifyOnce(expr.right))
    }

    private fun simplifyUnary(op: UnaryFunction, operand: MathExpr): MathExpr {
        if (op == UnaryFunction.NEG) {
            return when (operand) {
                is MathExpr.NumberLiteral -> MathExpr.NumberLiteral(if (operand.value == 0.0) 0.0 else -operand.value)
                is MathExpr.UnaryOp -> if (operand.op == UnaryFunction.NEG) operand.operand else MathExpr.UnaryOp(op, operand)
                else -> MathExpr.UnaryOp(UnaryFunction.NEG, operand)
            }
        }
        if (operand is MathExpr.NumberLiteral) {
            val evaluated = MathExpr.UnaryOp(op, operand).evaluate()
            if (op == UnaryFunction.ABS && !evaluated.isNaN()) {
                return MathExpr.NumberLiteral(evaluated)
            }
            if (op == UnaryFunction.SQRT && !evaluated.isNaN()) {
                val r = kotlin.math.round(evaluated)
                if (abs(evaluated - r) < 1e-12) return MathExpr.NumberLiteral(r)
            }
        }
        if (op == UnaryFunction.LN && operand is MathExpr.ConstantSymbol && operand.constant == MathConstant.E_CONST) {
            return MathExpr.NumberLiteral(1.0)
        }
        if (op == UnaryFunction.LN && operand is MathExpr.NumberLiteral && abs(operand.value - 1.0) < 1e-12) {
            return MathExpr.NumberLiteral(0.0)
        }
        return MathExpr.UnaryOp(op, operand)
    }

    private fun simplifyBinary(op: BinaryOperator, left: MathExpr, right: MathExpr): MathExpr {
        return when (op) {
            BinaryOperator.ADD -> when {
                isZero(left) -> right
                isZero(right) -> left
                left is MathExpr.NumberLiteral && right is MathExpr.NumberLiteral ->
                    MathExpr.NumberLiteral(left.value + right.value)
                right is MathExpr.UnaryOp && right.op == UnaryFunction.NEG ->
                    simplifyBinary(BinaryOperator.SUB, left, right.operand)
                right is MathExpr.NumberLiteral && right.value < 0.0 ->
                    simplifyBinary(BinaryOperator.SUB, left, MathExpr.NumberLiteral(-right.value))
                else -> MathExpr.BinaryOp(BinaryOperator.ADD, left, right)
            }

            BinaryOperator.SUB -> when {
                isZero(right) -> left
                isZero(left) -> simplifyUnary(UnaryFunction.NEG, right)
                left == right -> MathExpr.NumberLiteral(0.0)
                left is MathExpr.NumberLiteral && right is MathExpr.NumberLiteral ->
                    MathExpr.NumberLiteral(left.value - right.value)
                right is MathExpr.UnaryOp && right.op == UnaryFunction.NEG ->
                    simplifyBinary(BinaryOperator.ADD, left, right.operand)
                right is MathExpr.NumberLiteral && right.value < 0.0 ->
                    simplifyBinary(BinaryOperator.ADD, left, MathExpr.NumberLiteral(-right.value))
                else -> MathExpr.BinaryOp(BinaryOperator.SUB, left, right)
            }

            BinaryOperator.MUL -> when {
                isZero(left) || isZero(right) -> MathExpr.NumberLiteral(0.0)
                isOne(left) -> right
                isOne(right) -> left
                isMinusOne(left) -> simplifyUnary(UnaryFunction.NEG, right)
                isMinusOne(right) -> simplifyUnary(UnaryFunction.NEG, left)
                left is MathExpr.NumberLiteral && right is MathExpr.NumberLiteral ->
                    MathExpr.NumberLiteral(left.value * right.value)
                right is MathExpr.NumberLiteral && left !is MathExpr.NumberLiteral ->
                    simplifyBinary(BinaryOperator.MUL, right, left)
                left is MathExpr.NumberLiteral && right is MathExpr.BinaryOp &&
                    right.op == BinaryOperator.MUL && right.left is MathExpr.NumberLiteral ->
                    simplifyBinary(
                        BinaryOperator.MUL,
                        MathExpr.NumberLiteral(left.value * right.left.value),
                        right.right
                    )
                left == right ->
                    MathExpr.BinaryOp(BinaryOperator.POW, left, MathExpr.NumberLiteral(2.0))
                else -> MathExpr.BinaryOp(BinaryOperator.MUL, left, right)
            }

            BinaryOperator.DIV -> when {
                isZero(left) && !isZero(right) -> MathExpr.NumberLiteral(0.0)
                isOne(right) -> left
                isMinusOne(right) -> simplifyUnary(UnaryFunction.NEG, left)
                left == right -> MathExpr.NumberLiteral(1.0)
                left is MathExpr.NumberLiteral && right is MathExpr.NumberLiteral && abs(right.value) > 1e-15 -> {
                    val ratio = left.value / right.value
                    val rounded = kotlin.math.round(ratio)
                    if (abs(ratio - rounded) < 1e-12) MathExpr.NumberLiteral(rounded)
                    else MathExpr.BinaryOp(BinaryOperator.DIV, left, right)
                }
                else -> MathExpr.BinaryOp(BinaryOperator.DIV, left, right)
            }

            BinaryOperator.POW -> when {
                isZero(right) -> MathExpr.NumberLiteral(1.0)
                isOne(right) -> left
                isZero(left) -> MathExpr.NumberLiteral(0.0)
                isOne(left) -> MathExpr.NumberLiteral(1.0)
                left is MathExpr.NumberLiteral && right is MathExpr.NumberLiteral -> {
                    val result = left.value.pow(right.value)
                    if (result.isNaN()) MathExpr.BinaryOp(BinaryOperator.POW, left, right)
                    else MathExpr.NumberLiteral(result)
                }
                left is MathExpr.BinaryOp && left.op == BinaryOperator.POW ->
                    simplifyBinary(
                        BinaryOperator.POW,
                        left.left,
                        simplifyBinary(BinaryOperator.MUL, left.right, right)
                    )
                else -> MathExpr.BinaryOp(BinaryOperator.POW, left, right)
            }
        }
    }

    private fun combineLikeTerms(expr: MathExpr): MathExpr {
        if (expr !is MathExpr.BinaryOp || (expr.op != BinaryOperator.ADD && expr.op != BinaryOperator.SUB)) {
            return expr
        }
        val terms = mutableListOf<Pair<Double, MathExpr?>>() // (coeff, baseExpr or null for constant)
        collectAdditiveTerms(expr, sign = 1.0, out = terms)
        if (terms.size <= 1) return expr

        var constantSum = 0.0
        val grouped = LinkedHashMap<String, Pair<MathExpr, Double>>()
        for ((coeff, base) in terms) {
            if (base == null) {
                constantSum += coeff
            } else {
                val key = base.toDisplayString()
                val existing = grouped[key]
                if (existing == null) {
                    grouped[key] = base to coeff
                } else {
                    grouped[key] = existing.first to (existing.second + coeff)
                }
            }
        }

        val rebuilt = mutableListOf<Pair<Double, MathExpr?>>()
        for ((_, pair) in grouped) {
            val (base, coeff) = pair
            if (abs(coeff) > 1e-12) {
                rebuilt.add(coeff to base)
            }
        }
        if (abs(constantSum) > 1e-12) {
            rebuilt.add(constantSum to null)
        }
        if (rebuilt.isEmpty()) return MathExpr.NumberLiteral(0.0)

        fun buildTerm(coeff: Double, base: MathExpr?): MathExpr {
            if (base == null) return MathExpr.NumberLiteral(coeff)
            return when {
                abs(coeff - 1.0) < 1e-12 -> base
                abs(coeff + 1.0) < 1e-12 -> MathExpr.UnaryOp(UnaryFunction.NEG, base)
                else -> MathExpr.BinaryOp(BinaryOperator.MUL, MathExpr.NumberLiteral(coeff), base)
            }
        }

        val first = rebuilt.first()
        var acc = buildTerm(first.first, first.second)
        for (i in 1 until rebuilt.size) {
            val (coeff, base) = rebuilt[i]
            acc = if (coeff < 0.0) {
                MathExpr.BinaryOp(BinaryOperator.SUB, acc, buildTerm(-coeff, base))
            } else {
                MathExpr.BinaryOp(BinaryOperator.ADD, acc, buildTerm(coeff, base))
            }
        }
        return acc
    }

    private fun collectAdditiveTerms(expr: MathExpr, sign: Double, out: MutableList<Pair<Double, MathExpr?>>) {
        when {
            expr is MathExpr.BinaryOp && expr.op == BinaryOperator.ADD -> {
                collectAdditiveTerms(expr.left, sign, out)
                collectAdditiveTerms(expr.right, sign, out)
            }
            expr is MathExpr.BinaryOp && expr.op == BinaryOperator.SUB -> {
                collectAdditiveTerms(expr.left, sign, out)
                collectAdditiveTerms(expr.right, -sign, out)
            }
            expr is MathExpr.UnaryOp && expr.op == UnaryFunction.NEG -> {
                collectAdditiveTerms(expr.operand, -sign, out)
            }
            expr is MathExpr.NumberLiteral -> {
                out.add((sign * expr.value) to null)
            }
            expr is MathExpr.BinaryOp && expr.op == BinaryOperator.MUL && expr.left is MathExpr.NumberLiteral -> {
                out.add((sign * expr.left.value) to expr.right)
            }
            else -> {
                out.add(sign to expr)
            }
        }
    }

    private fun isZero(expr: MathExpr): Boolean =
        expr is MathExpr.NumberLiteral && abs(expr.value) < 1e-12

    private fun isOne(expr: MathExpr): Boolean =
        expr is MathExpr.NumberLiteral && abs(expr.value - 1.0) < 1e-12

    private fun isMinusOne(expr: MathExpr): Boolean =
        expr is MathExpr.NumberLiteral && abs(expr.value + 1.0) < 1e-12
}
