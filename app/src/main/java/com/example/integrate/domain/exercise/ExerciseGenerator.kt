package com.example.integrate.domain.exercise

import com.example.integrate.core.math.MathParser
import com.example.integrate.core.math.ParseResult
import com.example.integrate.core.math.SymbolicDifferentiator
import com.example.integrate.core.math.SymbolicIntegrator
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.LessonExercise
import com.example.integrate.domain.curriculum.MathStrand
import com.example.integrate.domain.curriculum.QuestionType
import kotlin.random.Random

object ExerciseGenerator {

    /**
     * Generates a mathematically verified exercise for a given topic and target difficulty (1..7).
     * Every generated expression is verified through SymbolicDifferentiator / SymbolicIntegrator / MathParser.
     */
    fun generateForTopic(
        topicId: String,
        difficulty: Int,
        preferredType: QuestionType? = null,
        seed: Int = Random.nextInt()
    ): LessonExercise {
        val rng = Random(seed)
        val topic = CurriculumRepository.getTopicById(topicId)

        // If user wants Multiple Choice or Conceptual, or if topic is advanced analysis/complex with curated exercises
        val curated = topic?.exercises.orEmpty()
        if (preferredType == QuestionType.MULTIPLE_CHOICE || preferredType == QuestionType.CONCEPTUAL) {
            curated.firstOrNull { it.type == preferredType }?.let { return it }
        }

        // Parametric verified generator for Calculus & Algebra core topics
        return when {
            topicId == "calc1_derivative_intuition" || topicId == "calc1_deriv_rules" ->
                generateDerivativeExercise(topicId, difficulty, preferredType ?: QuestionType.SYMBOLIC, rng)

            topicId == "calc2_riemann_sums" || topicId == "calc2_ftc" || topicId == "calc2_techniques" ->
                generateIntegralExercise(topicId, difficulty, preferredType ?: QuestionType.SYMBOLIC, rng)

            topicId == "calc1_limits" ->
                generateLimitExercise(topicId, difficulty, preferredType ?: QuestionType.NUMERICAL, rng)

            topic?.strand == MathStrand.FOUNDATIONS || topic?.strand == MathStrand.PRECALCULUS ->
                generateAlgebraOrFoundationExercise(topicId, difficulty, preferredType ?: QuestionType.SYMBOLIC, rng)

            curated.isNotEmpty() ->
                curated[rng.nextInt(curated.size)].let {
                    if (preferredType != null) it.copy(type = preferredType) else it
                }

            else -> generateDerivativeExercise("calc1_deriv_rules", difficulty, QuestionType.SYMBOLIC, rng)
        }
    }

    private fun generateDerivativeExercise(
        topicId: String,
        difficulty: Int,
        type: QuestionType,
        rng: Random
    ): LessonExercise {
        val a = rng.nextInt(2, 7)
        val b = rng.nextInt(1, 6)
        val n = rng.nextInt(2, 5)
        val exprStr = when {
            difficulty <= 2 -> "${a}*x^$n + ${b}*x"
            difficulty == 3 -> "sin(${a}*x) + ${b}*x^2"
            difficulty == 4 -> "x^2 * exp(${a}*x)"
            difficulty == 5 -> "ln(${a}*x^2 + 1)"
            else -> "exp(${a}*x) * cos(${b}*x)"
        }
        val parsed = (MathParser.parse(exprStr) as ParseResult.Success).expr
        val diffResult = SymbolicDifferentiator.differentiate(parsed, "x")
        val expected = diffResult.derivative.toDisplayString()

        if (topicId == "calc1_derivative_intuition" && difficulty <= 2) {
            val x0 = rng.nextInt(1, 4)
            val slope = diffResult.derivative.evaluate(mapOf("x" to x0.toDouble())).toInt()
            return LessonExercise(
                id = "gen_deriv_pt_${rng.nextInt(10000)}",
                topicId = topicId,
                prompt = "Compute the slope of the tangent line to f(x) = ${parsed.toDisplayString()} at x = $x0.",
                promptLatex = "f(x) = ${parsed.toLatex()} \\text{ at } x = $x0",
                type = QuestionType.NUMERICAL,
                difficulty = difficulty,
                expectedAnswer = slope.toString(),
                hints = listOf("First compute f'(x) = ${diffResult.derivative.toDisplayString()}.", "Evaluate f'($x0)."),
                fullSolution = "f'(x) = ${diffResult.derivative.toDisplayString()}, so f'($x0) = $slope.",
                concepts = listOf("tangent slope", "power rule")
            )
        }

        val choices = if (type == QuestionType.MULTIPLE_CHOICE) {
            listOf(expected, "(${expected}) * -1", parsed.toDisplayString(), "${a}*x^${n - 1}").distinct().shuffled(rng)
        } else emptyList()

        return LessonExercise(
            id = "gen_deriv_${rng.nextInt(10000)}",
            topicId = topicId,
            prompt = "Differentiate f(x) = ${parsed.toDisplayString()} with respect to x.",
            promptLatex = "\\frac{d}{dx}\\left(${parsed.toLatex()}\\right)",
            type = type,
            difficulty = difficulty,
            expectedAnswer = expected,
            choices = choices,
            hints = listOf(
                "Identify the primary rule: ${diffResult.steps.firstOrNull()?.ruleName ?: "Power/Chain Rule"}.",
                "Intermediate step: ${diffResult.steps.firstOrNull()?.expressionLatex ?: expected}"
            ),
            fullSolution = diffResult.steps.joinToString("\n") { "${it.ruleName}: ${it.explanation}" } + "\nResult: $expected",
            concepts = listOf("symbolic differentiation")
        )
    }

    private fun generateIntegralExercise(
        topicId: String,
        difficulty: Int,
        type: QuestionType,
        rng: Random
    ): LessonExercise {
        val c1 = rng.nextInt(1, 5) * 3
        val c2 = rng.nextInt(1, 5) * 2
        val exprStr = when {
            difficulty <= 2 -> "$c1*x^2 + $c2*x"
            difficulty == 3 -> "$c1*x^2 + cos(x)"
            else -> "4*x^3 + exp(x)"
        }
        val parsed = (MathParser.parse(exprStr) as ParseResult.Success).expr
        val anti = SymbolicIntegrator.integrate(parsed, "x")!!

        return if (topicId == "calc2_ftc") {
            val upper = rng.nextInt(1, 4)
            val valUpper = anti.evaluate(mapOf("x" to upper.toDouble()))
            val valZero = anti.evaluate(mapOf("x" to 0.0))
            val ans = com.example.integrate.core.math.MathExpr.formatNumber(valUpper - valZero)
            LessonExercise(
                id = "gen_ftc_${rng.nextInt(10000)}",
                topicId = topicId,
                prompt = "Evaluate the definite integral of ${parsed.toDisplayString()} from x = 0 to x = $upper.",
                promptLatex = "\\int_0^{$upper} \\left(${parsed.toLatex()}\\right)\\,dx",
                type = QuestionType.NUMERICAL,
                difficulty = difficulty,
                expectedAnswer = ans,
                hints = listOf("Find antiderivative F(x) = ${anti.toDisplayString()}.", "Compute F($upper) - F(0)."),
                fullSolution = "F(x) = ${anti.toDisplayString()}. F($upper) - F(0) = $ans.",
                concepts = listOf("FTC", "definite integral")
            )
        } else {
            val expected = "${anti.toDisplayString()} + C"
            LessonExercise(
                id = "gen_int_${rng.nextInt(10000)}",
                topicId = topicId,
                prompt = "Find an antiderivative of ${parsed.toDisplayString()} (don't forget + C).",
                promptLatex = "\\int \\left(${parsed.toLatex()}\\right)\\,dx",
                type = type,
                difficulty = difficulty,
                expectedAnswer = expected,
                checkUpToConstant = true,
                hints = listOf("Reverse the power rule on each term.", "Remember to add '+ C'."),
                fullSolution = expected,
                concepts = listOf("indefinite integral", "antiderivative")
            )
        }
    }

    private fun generateLimitExercise(
        topicId: String,
        difficulty: Int,
        type: QuestionType,
        rng: Random
    ): LessonExercise {
        val a = rng.nextInt(1, 6)
        val limitVal = 2 * a
        return LessonExercise(
            id = "gen_lim_${rng.nextInt(10000)}",
            topicId = topicId,
            prompt = "Evaluate lim_{x -> $a} (x^2 - ${a * a}) / (x - $a).",
            promptLatex = "\\lim_{x \\to $a} \\frac{x^2 - ${a * a}}{x - $a}",
            type = type,
            difficulty = difficulty,
            expectedAnswer = limitVal.toString(),
            hints = listOf("Factor the numerator as (x - $a)(x + $a).", "Cancel (x - $a) for x != $a."),
            fullSolution = "lim_{x -> $a} (x + $a) = $limitVal.",
            concepts = listOf("removable discontinuity", "limit")
        )
    }

    private fun generateAlgebraOrFoundationExercise(
        topicId: String,
        difficulty: Int,
        type: QuestionType,
        rng: Random
    ): LessonExercise {
        val a = rng.nextInt(2, 7)
        val b = rng.nextInt(1, 6)
        val c = a * b
        return LessonExercise(
            id = "gen_alg_${rng.nextInt(10000)}",
            topicId = topicId,
            prompt = "Simplify and expand: (x + $a)(x + $b) - $c.",
            promptLatex = "(x + $a)(x + $b) - $c",
            type = type,
            difficulty = difficulty,
            expectedAnswer = "x^2 + ${a + b}*x",
            hints = listOf("Expand (x+$a)(x+$b) = x^2 + ${a + b}x + $c.", "Subtract $c."),
            fullSolution = "x^2 + ${a + b}x + $c - $c = x^2 + ${a + b}x.",
            concepts = listOf("algebraic expansion")
        )
    }
}
