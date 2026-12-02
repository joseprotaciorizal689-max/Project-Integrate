package com.example.integrate.domain.curriculum

enum class MathStrand(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String
) {
    FOUNDATIONS("strand_a", "A", "Mathematical Foundations", "Arithmetic, algebra, functions, and geometric reasoning"),
    PRECALCULUS("strand_b", "B", "Pre-Calculus", "Polynomials, exponentials, trigonometry, polar & conics"),
    CALCULUS_1("strand_c", "C", "Calculus I: Differential", "Limits, continuity, derivatives, and optimization"),
    CALCULUS_2("strand_d", "D", "Calculus II: Integral", "Riemann sums, FTC, integration techniques, and applications"),
    CALCULUS_3("strand_e", "E", "Calculus III: Multivariable", "Vectors, partial derivatives, gradients, and multiple integrals"),
    VECTOR_CALCULUS("strand_f", "F", "Vector Calculus", "Fields, line & surface integrals, Green's, Stokes' & Divergence"),
    SERIES("strand_g", "G", "Series & Advanced Calculus", "Convergence tests, power series, Taylor & Maclaurin series"),
    REAL_ANALYSIS("strand_h", "H", "Real Analysis", "Completeness, metric spaces, epsilon-delta rigor, uniform convergence"),
    COMPLEX_ANALYSIS("strand_i", "I", "Complex Analysis", "Holomorphic functions, Cauchy-Riemann, contour integrals & residues")
}

enum class LabMode {
    FUNCTION_EXPLORER,
    DERIVATIVE_LAB,
    INTEGRAL_LAB,
    LIMIT_LAB,
    SERIES_LAB,
    VECTOR_COMPLEX_LAB,
    MULTIVARIABLE_3D_LAB
}

enum class QuestionType(val label: String) {
    MULTIPLE_CHOICE("Multiple Choice"),
    NUMERICAL("Numerical"),
    SYMBOLIC("Symbolic"),
    HANDWRITTEN("Handwritten"),
    CONCEPTUAL("Conceptual / Proof")
}

data class IntuitiveContent(
    val hook: String,
    val explanation: String,
    val analogy: String,
    val realWorldExample: String
)

data class VisualContent(
    val summary: String,
    val defaultExpression: String,
    val secondaryExpression: String? = null,
    val recommendedLab: LabMode,
    val defaultX: Double = 1.0,
    val boundA: Double = 0.0,
    val boundB: Double = 2.0,
    val experimentPrompt: String
)

data class WorkedExample(
    val title: String,
    val problemLatex: String,
    val steps: List<String>,
    val solutionLatex: String
)

data class FormalContent(
    val formalSummary: String,
    val keyDefinitionsLatex: List<String>,
    val keyRules: List<String>,
    val derivation: String,
    val misconceptions: List<String>
)

data class RigorContent(
    val formalDefinition: String,
    val theoremStatementLatex: String,
    val proofOutline: String,
    val edgeCases: List<String>,
    val counterexample: String
)

data class LessonExercise(
    val id: String,
    val topicId: String,
    val prompt: String,
    val promptLatex: String? = null,
    val type: QuestionType,
    val difficulty: Int, // 1..7
    val expectedAnswer: String,
    val choices: List<String> = emptyList(),
    val hints: List<String>,
    val fullSolution: String,
    val checkUpToConstant: Boolean = false,
    val concepts: List<String> = emptyList()
)

data class CurriculumTopic(
    val id: String,
    val strand: MathStrand,
    val moduleName: String,
    val title: String,
    val description: String,
    val difficulty: Int, // 1..7
    val learningObjectives: List<String>,
    val prerequisiteIds: List<String>,
    val relatedTopicIds: List<String>,
    val level1Intuitive: IntuitiveContent,
    val level2Visual: VisualContent,
    val level3Formal: FormalContent,
    val level4Rigor: RigorContent,
    val workedExamples: List<WorkedExample>,
    val exercises: List<LessonExercise>,
    val masteryCriteria: String,
    val summaryPoints: List<String>
)
