package com.example.integrate

import com.example.integrate.core.database.ExerciseAttemptEntity
import com.example.integrate.core.database.TopicMasteryEntity
import com.example.integrate.core.handwriting.LocalGeometricStrokeRecognizer
import com.example.integrate.core.handwriting.MathStroke
import com.example.integrate.core.handwriting.StrokePoint
import com.example.integrate.core.latex.LatexParser
import com.example.integrate.core.math.EquivalenceChecker
import com.example.integrate.core.math.MathParser
import com.example.integrate.core.math.NumericalCalculus
import com.example.integrate.core.math.ParseResult
import com.example.integrate.core.math.RiemannMethod
import com.example.integrate.core.math.SymbolicDifferentiator
import com.example.integrate.core.math.SymbolicIntegrator
import com.example.integrate.core.math.VerificationMethod
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.evaluation.AnswerEvaluator
import com.example.integrate.domain.evaluation.ErrorCategory
import com.example.integrate.domain.exercise.ExerciseGenerator
import com.example.integrate.domain.mastery.MasteryCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

class MathEngineTest {

    @Test
    fun `parser supports implicit multiplication latex fractions and unicode`() {
        val p1 = MathParser.parse("2x^3 + 3sin(x) - π/2")
        assertTrue(p1 is ParseResult.Success)
        val expr1 = (p1 as ParseResult.Success).expr
        val val1 = expr1.evaluate(mapOf("x" to 0.0))
        assertEquals(-PI / 2.0, val1, 1e-6)

        val p2 = MathParser.parse("\\frac{x^2 + 1}{2}")
        assertTrue(p2 is ParseResult.Success)
        val val2 = (p2 as ParseResult.Success).expr.evaluate(mapOf("x" to 3.0))
        assertEquals(5.0, val2, 1e-6)

        val bad = MathParser.parse("2x + * 3")
        assertTrue(bad is ParseResult.Error)
    }

    @Test
    fun `symbolic differentiation covers polynomials product quotient and chain rule`() {
        val poly = (MathParser.parse("x^3 + 4x - 7") as ParseResult.Success).expr
        val dPoly = SymbolicDifferentiator.differentiate(poly, "x")
        val checkPoly = EquivalenceChecker.checkEquivalence(
            dPoly.derivative,
            (MathParser.parse("3x^2 + 4") as ParseResult.Success).expr
        )
        assertTrue(checkPoly.isEquivalent)
        assertTrue(dPoly.steps.isNotEmpty())

        val prod = (MathParser.parse("x^2 * sin(x)") as ParseResult.Success).expr
        val dProd = SymbolicDifferentiator.differentiate(prod, "x")
        val expectedProd = (MathParser.parse("2x*sin(x) + x^2*cos(x)") as ParseResult.Success).expr
        assertTrue(EquivalenceChecker.checkEquivalence(dProd.derivative, expectedProd).isEquivalent)

        val chain = (MathParser.parse("exp(3x) + ln(x^2 + 1)") as ParseResult.Success).expr
        val dChain = SymbolicDifferentiator.differentiate(chain, "x")
        val expectedChain = (MathParser.parse("3*exp(3x) + (2x)/(x^2 + 1)") as ParseResult.Success).expr
        assertTrue(EquivalenceChecker.checkEquivalence(dChain.derivative, expectedChain).isEquivalent)
    }

    @Test
    fun `symbolic integration and numerical calculus agree via FTC`() {
        val expr = (MathParser.parse("3x^2 + 2x") as ParseResult.Success).expr
        val anti = SymbolicIntegrator.integrate(expr, "x")
        assertNotNull(anti)
        val exactDefinite = anti!!.evaluate(mapOf("x" to 2.0)) - anti.evaluate(mapOf("x" to 0.0))
        assertEquals(12.0, exactDefinite, 1e-6)

        val simpson = NumericalCalculus.definiteIntegralSimpson(expr, 0.0, 2.0, subIntervals = 100)
        assertEquals(12.0, simpson, 1e-6)

        val midpoint = NumericalCalculus.riemannSum(expr, 0.0, 2.0, 50, RiemannMethod.MIDPOINT)
        assertTrue(abs(midpoint - 12.0) < 0.02)
    }

    @Test
    fun `numerical root finding and removable discontinuity limit`() {
        val f = (MathParser.parse("x^2 - 2") as ParseResult.Success).expr
        val root = NumericalCalculus.findRootNewton(f, initialGuess = 1.5)
        assertNotNull(root)
        assertEquals(kotlin.math.sqrt(2.0), root!!, 1e-7)

        val limExpr = (MathParser.parse("(x^2 - 9)/(x - 3)") as ParseResult.Success).expr
        val lim = NumericalCalculus.estimateLimit(limExpr, target = 3.0)
        assertTrue(lim.twoSidedExists)
        assertEquals(6.0, lim.rightEstimate, 1e-2)
    }

    @Test
    fun `equivalence checker handles algebraic reordering and domain mismatch`() {
        val eq = EquivalenceChecker.checkStrings("4 + 3*x^2", "3x^2 + 4")
        assertTrue(eq.isEquivalent)
        assertEquals(VerificationMethod.SYMBOLIC_EXACT, eq.method)

        val domainErr = EquivalenceChecker.checkStrings("ln(x)", "ln(abs(x))")
        assertFalse(domainErr.isEquivalent)
        assertEquals(VerificationMethod.DOMAIN_MISMATCH, domainErr.method)
    }

    @Test
    fun `answer evaluator detects equivalent notation sign error and missing constant C`() {
        val equiv = AnswerEvaluator.evaluate("4 + 3x^2", "3*x^2 + 4")
        assertTrue(equiv.isCorrect)
        assertEquals(ErrorCategory.CORRECT_DIFFERENT_NOTATION, equiv.errorCategory)

        val signErr = AnswerEvaluator.evaluate("-cos(x)", "cos(x)")
        assertFalse(signErr.isCorrect)
        assertEquals(ErrorCategory.SIGN_ERROR, signErr.errorCategory)
        assertEquals(0.5f, signErr.partialCredit, 0.01f)

        val missingC = AnswerEvaluator.evaluate("x^3", "x^3 + C", checkUpToConstant = true)
        assertFalse(missingC.isCorrect)
        assertEquals(ErrorCategory.MISSING_INTEGRATION_CONSTANT, missingC.errorCategory)
        assertEquals(0.85f, missingC.partialCredit, 0.01f)

        val withC = AnswerEvaluator.evaluate("x^3 + C", "x^3 + C", checkUpToConstant = true)
        assertTrue(withC.isCorrect)
    }

    @Test
    fun `multi line derivation analyzer flags first invalid algebraic step`() {
        val derivation = """
            (x + 2)^2 - 4
            x^2 + 4*x + 4 - 4
            x^2 + 2*x
        """.trimIndent()
        val analysis = AnswerEvaluator.analyzeMultiLineSolution(derivation, "x^2 + 4*x")
        assertEquals(2, analysis.firstInvalidLineIndex)
        assertTrue(analysis.lineResults[0].isValidStep)
        assertTrue(analysis.lineResults[1].isValidStep)
        assertFalse(analysis.lineResults[2].isValidStep)
    }

    @Test
    fun `parametric exercise generator creates solvable verified exercises`() {
        listOf("calc1_deriv_rules", "calc2_ftc", "calc1_limits").forEach { topicId ->
            val ex = ExerciseGenerator.generateForTopic(topicId, difficulty = 2, seed = 42)
            val selfCheck = AnswerEvaluator.evaluate(ex.expectedAnswer, ex.expectedAnswer, ex.checkUpToConstant)
            assertTrue("Generated answer for $topicId should self-verify", selfCheck.isCorrect)
        }
    }

    @Test
    fun `mastery calculator weights difficulty hints and prerequisites`() {
        val attempts = listOf(
            ExerciseAttemptEntity(
                topicId = "calc1_deriv_rules",
                strandId = "strand_c",
                questionPrompt = "d/dx(x^3)",
                difficulty = 4,
                questionType = "SYMBOLIC",
                userAnswer = "3x^2",
                expectedAnswer = "3x^2",
                isCorrect = true,
                partialCredit = 1f,
                errorCategory = "CORRECT",
                verificationMethod = "SYMBOLIC_EXACT",
                hintsUsed = 0
            )
        )
        val score = MasteryCalculator.computeMasteryScore(null, lessonCompleted = true, attemptsForTopic = attempts)
        assertTrue(score > 0.7f)

        val weakMastery = listOf(
            TopicMasteryEntity(
                topicId = "calc1_limits",
                strandId = "strand_c",
                exercisesAttempted = 3,
                exercisesCorrect = 0,
                masteryScore = 0.15f
            )
        )
        val recs = MasteryCalculator.buildRecommendations(weakMastery, emptyList())
        assertTrue(recs.weakTopics.any { it.id == "calc1_limits" })
        assertTrue(CurriculumRepository.getPrerequisitesFor("calc1_limits").isNotEmpty())
    }

    @Test
    fun `latex parser parses fractions integrals and powers`() {
        val node = LatexParser.parse("\\int_0^1 \\frac{x^2}{2} dx")
        assertTrue(node is com.example.integrate.core.latex.LatexNode.Sequence)
        val seq = node as com.example.integrate.core.latex.LatexNode.Sequence
        assertTrue(seq.nodes.any { it is com.example.integrate.core.latex.LatexNode.BigOperator })
        assertTrue(seq.nodes.any { it is com.example.integrate.core.latex.LatexNode.Fraction })
    }

    @Test
    fun `experimental geometric stroke recognizer classifies basic plus and minus strokes`() {
        val recognizer = LocalGeometricStrokeRecognizer()
        val horiz = MathStroke(
            id = 1,
            points = listOf(StrokePoint(10f, 50f), StrokePoint(90f, 50f))
        )
        val vert = MathStroke(
            id = 2,
            points = listOf(StrokePoint(50f, 10f), StrokePoint(50f, 90f))
        )
        val plusRes = recognizer.recognize(listOf(horiz, vert))
        assertEquals("+", plusRes.rawExpression)

        val minusRes = recognizer.recognize(listOf(horiz))
        assertEquals("-", minusRes.rawExpression)
    }
}
