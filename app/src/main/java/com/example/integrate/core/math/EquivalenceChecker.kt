package com.example.integrate.core.math

import kotlin.math.abs

enum class VerificationMethod {
    SYMBOLIC_EXACT,
    NUMERICALLY_VERIFIED,
    ANTIDERIVATIVE_UP_TO_CONSTANT,
    NOT_EQUIVALENT,
    DOMAIN_MISMATCH,
    PARSE_ERROR
}

data class EquivalenceResult(
    val isEquivalent: Boolean,
    val method: VerificationMethod,
    val confidence: Double,
    val explanation: String
)

object EquivalenceChecker {

    private val testPoints = listOf(-2.73, -1.41, -0.53, 0.37, 0.89, 1.63, 2.47, 3.81)

    fun checkEquivalence(
        studentExpr: MathExpr,
        expectedExpr: MathExpr,
        upToAdditiveConstant: Boolean = false
    ): EquivalenceResult {
        val diff = MathSimplifier.simplify(
            MathExpr.BinaryOp(BinaryOperator.SUB, studentExpr, expectedExpr)
        )
        if (diff is MathExpr.NumberLiteral && abs(diff.value) < 1e-10) {
            return EquivalenceResult(
                isEquivalent = true,
                method = VerificationMethod.SYMBOLIC_EXACT,
                confidence = 1.0,
                explanation = "Symbolically identical after algebraic simplification."
            )
        }

        val vars = (studentExpr.variables() + expectedExpr.variables()).toList()
        if (vars.isEmpty()) {
            val sVal = studentExpr.evaluate()
            val eVal = expectedExpr.evaluate()
            if (sVal.isNaN() || eVal.isNaN()) {
                return EquivalenceResult(
                    isEquivalent = false,
                    method = VerificationMethod.DOMAIN_MISMATCH,
                    confidence = 0.9,
                    explanation = "One of the expressions is undefined on its domain."
                )
            }
            val eq = abs(sVal - eVal) < 1e-6 * (1.0 + abs(eVal))
            return EquivalenceResult(
                isEquivalent = eq,
                method = if (eq) VerificationMethod.SYMBOLIC_EXACT else VerificationMethod.NOT_EQUIVALENT,
                confidence = 1.0,
                explanation = if (eq) "Numerically equal constants." else "Evaluates to ${MathExpr.formatNumber(sVal)} instead of ${MathExpr.formatNumber(eVal)}."
            )
        }

        val diffs = mutableListOf<Double>()
        var validSamples = 0
        var domainMismatchCount = 0

        for (i in testPoints.indices) {
            val bindings = vars.mapIndexed { vIdx, name ->
                val shift = (vIdx * 0.41)
                name to (testPoints[i] + shift)
            }.toMap()

            val sVal = studentExpr.evaluate(bindings)
            val eVal = expectedExpr.evaluate(bindings)
            val sValid = !sVal.isNaN() && !sVal.isInfinite()
            val eValid = !eVal.isNaN() && !eVal.isInfinite()

            if (sValid != eValid) {
                domainMismatchCount++
            } else if (sValid && eValid) {
                validSamples++
                diffs.add(sVal - eVal)
            }
        }

        if (validSamples < 3) {
            return EquivalenceResult(
                isEquivalent = false,
                method = VerificationMethod.DOMAIN_MISMATCH,
                confidence = 0.5,
                explanation = "Insufficient shared domain points to verify equivalence safely."
            )
        }

        if (upToAdditiveConstant) {
            val firstDiff = diffs.first()
            val maxSpread = diffs.maxOf { abs(it - firstDiff) }
            val scale = 1.0 + diffs.maxOf { abs(it) }
            val match = maxSpread < 1e-4 * scale && domainMismatchCount == 0
            return EquivalenceResult(
                isEquivalent = match,
                method = if (match) VerificationMethod.ANTIDERIVATIVE_UP_TO_CONSTANT else VerificationMethod.NOT_EQUIVALENT,
                confidence = if (match) 0.95 else 0.95,
                explanation = if (match) {
                    "Matches antiderivative up to an additive constant (${MathExpr.formatNumber(firstDiff)})."
                } else {
                    "Difference is not constant across the domain."
                }
            )
        }

        val allClose = diffs.all { d -> abs(d) < 1e-5 }
        if (allClose && domainMismatchCount == 0) {
            return EquivalenceResult(
                isEquivalent = true,
                method = VerificationMethod.NUMERICALLY_VERIFIED,
                confidence = 0.96,
                explanation = "Verified equivalent across $validSamples domain test points (numerical verification)."
            )
        }

        if (allClose && domainMismatchCount > 0) {
            return EquivalenceResult(
                isEquivalent = false,
                method = VerificationMethod.DOMAIN_MISMATCH,
                confidence = 0.85,
                explanation = "Matches on overlapping points, but domains differ at $domainMismatchCount test points."
            )
        }

        return EquivalenceResult(
            isEquivalent = false,
            method = VerificationMethod.NOT_EQUIVALENT,
            confidence = 0.98,
            explanation = "Expressions produce distinct values on shared domain points."
        )
    }

    fun checkStrings(
        studentInput: String,
        expectedInput: String,
        upToAdditiveConstant: Boolean = false
    ): EquivalenceResult {
        val cleanedStudent = studentInput.replace("+ C", "", ignoreCase = true)
            .replace("+C", "", ignoreCase = true).trim()
        val cleanedExpected = expectedInput.replace("+ C", "", ignoreCase = true)
            .replace("+C", "", ignoreCase = true).trim()

        val pStudent = MathParser.parse(cleanedStudent)
        val pExpected = MathParser.parse(cleanedExpected)
        if (pStudent is ParseResult.Error) {
            return EquivalenceResult(false, VerificationMethod.PARSE_ERROR, 1.0, "Syntax error in your answer: ${pStudent.message}")
        }
        if (pExpected is ParseResult.Error) {
            return EquivalenceResult(false, VerificationMethod.PARSE_ERROR, 1.0, "Internal reference syntax error: ${pExpected.message}")
        }
        val sExpr = (pStudent as ParseResult.Success).expr
        val eExpr = (pExpected as ParseResult.Success).expr
        return checkEquivalence(sExpr, eExpr, upToAdditiveConstant)
    }
}
