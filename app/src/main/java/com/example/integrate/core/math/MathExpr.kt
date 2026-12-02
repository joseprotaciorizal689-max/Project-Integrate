package com.example.integrate.core.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.E
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class MathConstant(val symbol: String, val latex: String, val numericValue: Double) {
    PI_CONST("pi", "\\pi", PI),
    E_CONST("e", "e", E)
}

enum class UnaryFunction(val symbol: String, val latexName: String) {
    NEG("-", "-"),
    SIN("sin", "\\sin"),
    COS("cos", "\\cos"),
    TAN("tan", "\\tan"),
    SEC("sec", "\\sec"),
    CSC("csc", "\\csc"),
    COT("cot", "\\cot"),
    ASIN("asin", "\\arcsin"),
    ACOS("acos", "\\arccos"),
    ATAN("atan", "\\arctan"),
    SINH("sinh", "\\sinh"),
    COSH("cosh", "\\cosh"),
    TANH("tanh", "\\tanh"),
    LN("ln", "\\ln"),
    LOG10("log", "\\log_{10}"),
    EXP("exp", "e^"),
    SQRT("sqrt", "\\sqrt"),
    ABS("abs", "|")
}

enum class BinaryOperator(val symbol: String, val precedence: Int) {
    ADD("+", 1),
    SUB("-", 1),
    MUL("*", 2),
    DIV("/", 2),
    POW("^", 3)
}

sealed interface MathExpr {
    data class NumberLiteral(val value: Double) : MathExpr
    data class ConstantSymbol(val constant: MathConstant) : MathExpr
    data class Variable(val name: String) : MathExpr
    data class UnaryOp(val op: UnaryFunction, val operand: MathExpr) : MathExpr
    data class BinaryOp(val op: BinaryOperator, val left: MathExpr, val right: MathExpr) : MathExpr

    fun variables(): Set<String> = when (this) {
        is NumberLiteral, is ConstantSymbol -> emptySet()
        is Variable -> setOf(name)
        is UnaryOp -> operand.variables()
        is BinaryOp -> left.variables() + right.variables()
    }

    fun evaluate(bindings: Map<String, Double> = emptyMap()): Double {
        return when (this) {
            is NumberLiteral -> value
            is ConstantSymbol -> constant.numericValue
            is Variable -> bindings[name]
                ?: throw MathEvaluationException("Unbound variable '$name'")
            is UnaryOp -> {
                val v = operand.evaluate(bindings)
                if (v.isNaN()) return Double.NaN
                when (op) {
                    UnaryFunction.NEG -> -v
                    UnaryFunction.SIN -> sin(v)
                    UnaryFunction.COS -> cos(v)
                    UnaryFunction.TAN -> {
                        val c = cos(v)
                        if (abs(c) < 1e-12) Double.NaN else tan(v)
                    }
                    UnaryFunction.SEC -> {
                        val c = cos(v)
                        if (abs(c) < 1e-12) Double.NaN else 1.0 / c
                    }
                    UnaryFunction.CSC -> {
                        val s = sin(v)
                        if (abs(s) < 1e-12) Double.NaN else 1.0 / s
                    }
                    UnaryFunction.COT -> {
                        val s = sin(v)
                        if (abs(s) < 1e-12) Double.NaN else cos(v) / s
                    }
                    UnaryFunction.ASIN -> if (v < -1.0 || v > 1.0) Double.NaN else asin(v)
                    UnaryFunction.ACOS -> if (v < -1.0 || v > 1.0) Double.NaN else acos(v)
                    UnaryFunction.ATAN -> atan(v)
                    UnaryFunction.SINH -> sinh(v)
                    UnaryFunction.COSH -> cosh(v)
                    UnaryFunction.TANH -> tanh(v)
                    UnaryFunction.LN -> if (v <= 0.0) Double.NaN else ln(v)
                    UnaryFunction.LOG10 -> if (v <= 0.0) Double.NaN else log10(v)
                    UnaryFunction.EXP -> exp(v)
                    UnaryFunction.SQRT -> if (v < 0.0) Double.NaN else sqrt(v)
                    UnaryFunction.ABS -> abs(v)
                }
            }
            is BinaryOp -> {
                val l = left.evaluate(bindings)
                val r = right.evaluate(bindings)
                if (l.isNaN() || r.isNaN()) return Double.NaN
                when (op) {
                    BinaryOperator.ADD -> l + r
                    BinaryOperator.SUB -> l - r
                    BinaryOperator.MUL -> l * r
                    BinaryOperator.DIV -> if (abs(r) < 1e-15) Double.NaN else l / r
                    BinaryOperator.POW -> {
                        if (l < 0.0 && abs(r - r.toLong()) > 1e-12) {
                            Double.NaN
                        } else if (abs(l) < 1e-15 && r <= 0.0) {
                            Double.NaN
                        } else {
                            l.pow(r)
                        }
                    }
                }
            }
        }
    }

    fun substitute(varName: String, replacement: MathExpr): MathExpr = when (this) {
        is NumberLiteral, is ConstantSymbol -> this
        is Variable -> if (name == varName) replacement else this
        is UnaryOp -> UnaryOp(op, operand.substitute(varName, replacement))
        is BinaryOp -> BinaryOp(op, left.substitute(varName, replacement), right.substitute(varName, replacement))
    }

    fun toDisplayString(): String = formatPlain(parentPrecedence = 0)

    private fun formatPlain(parentPrecedence: Int): String = when (this) {
        is NumberLiteral -> formatNumber(value)
        is ConstantSymbol -> constant.symbol
        is Variable -> name
        is UnaryOp -> when (op) {
            UnaryFunction.NEG -> {
                val inner = operand.formatPlain(2)
                if (operand is BinaryOp && operand.op.precedence < 2) "-($inner)" else "-$inner"
            }
            UnaryFunction.EXP -> "e^(${operand.formatPlain(0)})"
            UnaryFunction.ABS -> "|${operand.formatPlain(0)}|"
            else -> "${op.symbol}(${operand.formatPlain(0)})"
        }
        is BinaryOp -> {
            val leftStr = left.formatPlain(op.precedence)
            val rightStr = right.formatPlain(op.precedence + if (op == BinaryOperator.SUB || op == BinaryOperator.DIV) 1 else 0)
            val body = when (op) {
                BinaryOperator.MUL -> when {
                    left is NumberLiteral && right is Variable -> "${formatNumber(left.value)}${right.name}"
                    left is NumberLiteral && right is BinaryOp && right.op == BinaryOperator.POW && right.left is Variable ->
                        "${formatNumber(left.value)}${right.formatPlain(op.precedence)}"
                    left is NumberLiteral && right is UnaryOp && right.op != UnaryFunction.NEG ->
                        "${formatNumber(left.value)}${right.formatPlain(op.precedence)}"
                    else -> "$leftStr * $rightStr"
                }
                BinaryOperator.POW -> "$leftStr^$rightStr"
                BinaryOperator.DIV -> "$leftStr / $rightStr"
                BinaryOperator.ADD -> "$leftStr + $rightStr"
                BinaryOperator.SUB -> "$leftStr - $rightStr"
            }
            if (op.precedence < parentPrecedence) "($body)" else body
        }
    }

    fun toLatex(parentPrecedence: Int = 0): String = when (this) {
        is NumberLiteral -> formatNumber(value)
        is ConstantSymbol -> constant.latex
        is Variable -> name
        is UnaryOp -> when (op) {
            UnaryFunction.NEG -> {
                val inner = operand.toLatex(2)
                if (operand is BinaryOp && operand.op.precedence < 2) "-($inner)" else "-$inner"
            }
            UnaryFunction.SQRT -> "\\sqrt{${operand.toLatex(0)}}"
            UnaryFunction.ABS -> "\\left|${operand.toLatex(0)}\\right|"
            UnaryFunction.EXP -> "e^{${operand.toLatex(0)}}"
            else -> "${op.latexName}\\left(${operand.toLatex(0)}\\right)"
        }
        is BinaryOp -> when (op) {
            BinaryOperator.DIV -> "\\frac{${left.toLatex(0)}}{${right.toLatex(0)}}"
            BinaryOperator.POW -> {
                val base = if (left is BinaryOp || (left is UnaryOp && left.op == UnaryFunction.NEG)) {
                    "\\left(${left.toLatex(0)}\\right)"
                } else {
                    left.toLatex(3)
                }
                "$base^{${right.toLatex(0)}}"
            }
            BinaryOperator.MUL -> {
                val body = when {
                    left is NumberLiteral && (right is Variable || (right is BinaryOp && right.op == BinaryOperator.POW) || (right is UnaryOp && right.op != UnaryFunction.NEG)) ->
                        "${formatNumber(left.value)}${right.toLatex(2)}"
                    else -> "${left.toLatex(2)} \\cdot ${right.toLatex(2)}"
                }
                if (2 < parentPrecedence) "\\left($body\\right)" else body
            }
            BinaryOperator.ADD -> {
                val body = "${left.toLatex(1)} + ${right.toLatex(1)}"
                if (1 < parentPrecedence) "\\left($body\\right)" else body
            }
            BinaryOperator.SUB -> {
                val body = "${left.toLatex(1)} - ${right.toLatex(2)}"
                if (1 < parentPrecedence) "\\left($body\\right)" else body
            }
        }
    }

    companion object {
        fun formatNumber(value: Double): String {
            if (value.isNaN()) return "undefined"
            if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
            val rounded = kotlin.math.round(value)
            return if (abs(value - rounded) < 1e-10 && abs(rounded) < 1e12) {
                val asLong = rounded.toLong()
                if (asLong == 0L) "0" else asLong.toString()
            } else {
                String.format(java.util.Locale.US, "%.6f", value)
                    .trimEnd('0')
                    .trimEnd('.')
            }
        }
    }
}

class MathEvaluationException(message: String) : RuntimeException(message)
