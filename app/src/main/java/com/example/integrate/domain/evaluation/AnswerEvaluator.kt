package com.example.integrate.domain.evaluation

import com.example.integrate.core.math.EquivalenceChecker
import com.example.integrate.core.math.MathExpr
import com.example.integrate.core.math.MathParser
import com.example.integrate.core.math.ParseResult
import com.example.integrate.core.math.VerificationMethod
import kotlin.math.abs

enum class ErrorCategory(val label: String) {
    CORRECT("Correct"),
    CORRECT_DIFFERENT_NOTATION("Correct (Equivalent Notation)"),
    MISSING_INTEGRATION_CONSTANT("Missing Constant of Integration (+ C)"),
    SIGN_ERROR("Sign Error"),
    POWER_RULE_EXPONENT_ERROR("Power / Exponent Error"),
    ALGEBRAIC_ERROR("Algebraic / Numeric Error"),
    DOMAIN_ERROR("Domain Mismatch"),
    SYNTAX_ERROR("Mathematical Syntax Error"),
    INCOMPLETE("Incomplete Solution"),
    INCORRECT("Incorrect Result")
}

data class EvaluationResult(
    val isCorrect: Boolean,
    val partialCredit: Float, // 0f..1f
    val errorCategory: ErrorCategory,
    val verificationMethod: VerificationMethod,
    val feedback: String,
    val recognizedLatex: String? = null
)

data class StepLineResult(
    val lineIndex: Int,
    val rawLine: String,
    val isValidStep: Boolean,
    val verificationLabel: String,
    val diagnostic: String
)

data class MultiLineAnalysisResult(
    val overallCredit: Float,
    val firstInvalidLineIndex: Int?,
    val lineResults: List<StepLineResult>,
    val summary: String
)

object AnswerEvaluator {

    fun evaluate(
        userAnswerRaw: String,
        expectedAnswerRaw: String,
        checkUpToConstant: Boolean = false
    ): EvaluationResult {
        val trimmed = userAnswerRaw.trim()
        if (trimmed.isEmpty()) {
            return EvaluationResult(
                isCorrect = false,
                partialCredit = 0f,
                errorCategory = ErrorCategory.INCOMPLETE,
                verificationMethod = VerificationMethod.PARSE_ERROR,
                feedback = "Please enter or write an answer before checking."
            )
        }

        // Handle multiple-choice or exact textual choice
        if (trimmed.equals(expectedAnswerRaw.trim(), ignoreCase = true)) {
            return EvaluationResult(
                isCorrect = true,
                partialCredit = 1.0f,
                errorCategory = ErrorCategory.CORRECT,
                verificationMethod = VerificationMethod.SYMBOLIC_EXACT,
                feedback = "Exact match!"
            )
        }

        val hasStudentConstant = trimmed.contains("+c", ignoreCase = true) ||
            trimmed.contains("+ c", ignoreCase = true)

        val eq = EquivalenceChecker.checkStrings(
            studentInput = trimmed,
            expectedInput = expectedAnswerRaw,
            upToAdditiveConstant = checkUpToConstant
        )

        if (eq.verificationMethodOrNull() == VerificationMethod.PARSE_ERROR) {
            return EvaluationResult(
                isCorrect = false,
                partialCredit = 0f,
                errorCategory = ErrorCategory.SYNTAX_ERROR,
                verificationMethod = VerificationMethod.PARSE_ERROR,
                feedback = eq.explanation
            )
        }

        val parsedStudent = (MathParser.parse(trimmed.replace("+ C", "", true).replace("+C", "", true)) as? ParseResult.Success)?.expr
        val parsedExpected = (MathParser.parse(expectedAnswerRaw.replace("+ C", "", true).replace("+C", "", true)) as? ParseResult.Success)?.expr

        if (eq.isEquivalent) {
            if (checkUpToConstant && !hasStudentConstant) {
                return EvaluationResult(
                    isCorrect = false,
                    partialCredit = 0.85f,
                    errorCategory = ErrorCategory.MISSING_INTEGRATION_CONSTANT,
                    verificationMethod = eq.method,
                    feedback = "Your antiderivative matches the function family, but remember to include '+ C' for indefinite integrals.",
                    recognizedLatex = parsedStudent?.toLatex()
                )
            }
            val exactString = trimmed.replace(" ", "") == expectedAnswerRaw.replace(" ", "")
            return EvaluationResult(
                isCorrect = true,
                partialCredit = 1.0f,
                errorCategory = if (exactString) ErrorCategory.CORRECT else ErrorCategory.CORRECT_DIFFERENT_NOTATION,
                verificationMethod = eq.method,
                feedback = if (exactString) {
                    "Correct! ${eq.explanation}"
                } else {
                    "Correct in equivalent mathematical notation! (${eq.explanation})"
                },
                recognizedLatex = parsedStudent?.toLatex()
            )
        }

        // Check for pure sign flip error: student == -expected
        if (parsedStudent != null && parsedExpected != null) {
            val negExpected = MathExpr.UnaryOp(com.example.integrate.core.math.UnaryFunction.NEG, parsedExpected)
            val signCheck = EquivalenceChecker.checkEquivalence(parsedStudent, negExpected, checkUpToConstant)
            if (signCheck.isEquivalent) {
                return EvaluationResult(
                    isCorrect = false,
                    partialCredit = 0.5f,
                    errorCategory = ErrorCategory.SIGN_ERROR,
                    verificationMethod = signCheck.method,
                    feedback = "Sign error: your expression equals the negative of the expected answer.",
                    recognizedLatex = parsedStudent.toLatex()
                )
            }
        }

        if (eq.method == VerificationMethod.DOMAIN_MISMATCH) {
            return EvaluationResult(
                isCorrect = false,
                partialCredit = 0.35f,
                errorCategory = ErrorCategory.DOMAIN_ERROR,
                verificationMethod = eq.method,
                feedback = eq.explanation,
                recognizedLatex = parsedStudent?.toLatex()
            )
        }

        // Check if constant-coefficient multiple error (e.g., forgot chain rule factor)
        if (parsedStudent != null && parsedExpected != null) {
            val vars = parsedExpected.variables()
            if (vars.isNotEmpty()) {
                val testBind = vars.associateWith { 1.37 }
                val sV = parsedStudent.evaluate(testBind)
                val eV = parsedExpected.evaluate(testBind)
                if (!sV.isNaN() && !eV.isNaN() && abs(sV) > 1e-9) {
                    val ratio = eV / sV
                    val testBind2 = vars.associateWith { 2.41 }
                    val sV2 = parsedStudent.evaluate(testBind2)
                    val eV2 = parsedExpected.evaluate(testBind2)
                    if (!sV2.isNaN() && !eV2.isNaN() && abs(sV2) > 1e-9 && abs((eV2 / sV2) - ratio) < 1e-4) {
                        return EvaluationResult(
                            isCorrect = false,
                            partialCredit = 0.6f,
                            errorCategory = ErrorCategory.ALGEBRAIC_ERROR,
                            verificationMethod = VerificationMethod.NUMERICALLY_VERIFIED,
                            feedback = "Close! Your expression differs by a constant scale factor of ${MathExpr.formatNumber(ratio)} (check constant multiples or Chain Rule factors).",
                            recognizedLatex = parsedStudent.toLatex()
                        )
                    }
                }
            }
        }

        return EvaluationResult(
            isCorrect = false,
            partialCredit = 0f,
            errorCategory = ErrorCategory.INCORRECT,
            verificationMethod = eq.method,
            feedback = "Not equivalent to the expected expression. ${eq.explanation}",
            recognizedLatex = parsedStudent?.toLatex()
        )
    }

    /**
     * Evaluates a multi-line mathematical derivation where consecutive lines should remain equivalent
     * (or the final line should match [expectedFinalAnswer]).
     */
    fun analyzeMultiLineSolution(
        multiLineInput: String,
        expectedFinalAnswer: String,
        checkUpToConstant: Boolean = false
    ): MultiLineAnalysisResult {
        val lines = multiLineInput.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) {
            return MultiLineAnalysisResult(0f, null, emptyList(), "Enter at least one step.")
        }

        val results = mutableListOf<StepLineResult>()
        var prevExpr: MathExpr? = null
        var firstInvalid: Int? = null
        var validCount = 0

        lines.forEachIndexed { idx, raw ->
            val cleaned = raw.substringAfter("=").replace("+ C", "", true).replace("+C", "", true).trim()
            when (val parsed = MathParser.parse(cleaned)) {
                is ParseResult.Error -> {
                    if (firstInvalid == null) firstInvalid = idx
                    results.add(
                        StepLineResult(
                            lineIndex = idx,
                            rawLine = raw,
                            isValidStep = false,
                            verificationLabel = "Syntax Error",
                            diagnostic = "Could not parse step: ${parsed.message}"
                        )
                    )
                }
                is ParseResult.Success -> {
                    val expr = parsed.expr
                    if (idx == 0) {
                        validCount++
                        results.add(
                            StepLineResult(
                                lineIndex = idx,
                                rawLine = raw,
                                isValidStep = true,
                                verificationLabel = "Parsed Initial Step",
                                diagnostic = "Parsed cleanly as ${expr.toDisplayString()}."
                            )
                        )
                    } else {
                        val prev = prevExpr
                        if (prev != null) {
                            val eq = EquivalenceChecker.checkEquivalence(expr, prev, checkUpToConstant)
                            if (eq.isEquivalent) {
                                validCount++
                                results.add(
                                    StepLineResult(
                                        lineIndex = idx,
                                        rawLine = raw,
                                        isValidStep = true,
                                        verificationLabel = if (eq.method == VerificationMethod.SYMBOLIC_EXACT) "Symbolically Verified" else "Numerically Verified",
                                        diagnostic = "Valid algebraic equivalence from previous line."
                                    )
                                )
                            } else {
                                if (firstInvalid == null) firstInvalid = idx
                                results.add(
                                    StepLineResult(
                                        lineIndex = idx,
                                        rawLine = raw,
                                        isValidStep = false,
                                        verificationLabel = "Transformation Mismatch",
                                        diagnostic = "Step ${idx + 1} is NOT equivalent to step $idx (${eq.explanation})."
                                    )
                                )
                            }
                        }
                    }
                    prevExpr = expr
                }
            }
        }

        val finalCheck = evaluate(lines.last().substringAfter("="), expectedFinalAnswer, checkUpToConstant)
        val credit = if (finalCheck.isCorrect) 1.0f else (validCount.toFloat() / lines.size).coerceAtMost(0.8f)

        val summary = when {
            finalCheck.isCorrect && firstInvalid == null ->
                "All ${lines.size} steps verified and final answer is correct!"
            firstInvalid != null ->
                "First discrepancy detected at Step ${firstInvalid + 1}. Earlier valid steps preserved (${(credit * 100).toInt()}% partial credit)."
            else ->
                finalCheck.feedback
        }

        return MultiLineAnalysisResult(credit, firstInvalid, results, summary)
    }

    private fun com.example.integrate.core.math.EquivalenceResult.verificationMethodOrNull(): VerificationMethod = method
}
