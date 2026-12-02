package com.example.integrate.feature.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.integrate.core.handwriting.AnnotationStatus
import com.example.integrate.core.handwriting.HandwritingRecognitionResult
import com.example.integrate.core.handwriting.LocalGeometricStrokeRecognizer
import com.example.integrate.core.handwriting.MathHandwritingWorkspace
import com.example.integrate.core.handwriting.MathStroke
import com.example.integrate.core.handwriting.SpatialAnnotation
import com.example.integrate.core.handwriting.StrokeSerializer
import com.example.integrate.core.latex.MathDisplayCard
import com.example.integrate.core.latex.MathRichText
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.SectionHeader
import com.example.integrate.core.ui.StatusPill
import com.example.integrate.core.ui.VerifiedMathBadge
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.LessonExercise
import com.example.integrate.domain.curriculum.QuestionType
import com.example.integrate.domain.evaluation.AnswerEvaluator
import com.example.integrate.domain.evaluation.EvaluationResult
import com.example.integrate.domain.evaluation.MultiLineAnalysisResult
import com.example.integrate.domain.exercise.ExerciseGenerator
import kotlin.math.roundToInt

enum class InputWorkspaceMode { SYMBOLIC_INPUT, MULTI_STEP, HANDWRITING }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    initialTopicId: String,
    onSelectTopic: (String) -> Unit,
    onRecordAttempt: (LessonExercise, String, Int, EvaluationResult) -> Unit,
    onAskTutorAboutExercise: (LessonExercise) -> Unit,
    onSaveWorkToNotebook: (title: String, body: String, latex: String, strokesJson: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTopicId by remember(initialTopicId) { mutableStateOf(initialTopicId) }
    var targetDifficulty by remember { mutableIntStateOf(3) }
    var preferredType by remember { mutableStateOf<QuestionType?>(null) }
    var seedCounter by remember { mutableIntStateOf(1) }

    var exercise by remember(selectedTopicId, targetDifficulty, preferredType, seedCounter) {
        mutableStateOf(
            ExerciseGenerator.generateForTopic(
                topicId = selectedTopicId,
                difficulty = targetDifficulty,
                preferredType = preferredType,
                seed = seedCounter * 97 + targetDifficulty
            )
        )
    }

    var workspaceMode by remember { mutableStateOf(InputWorkspaceMode.SYMBOLIC_INPUT) }
    var userInput by remember(exercise.id) { mutableStateOf("") }
    var multiLineInput by remember(exercise.id) { mutableStateOf("") }
    var strokes by remember(exercise.id) { mutableStateOf<List<MathStroke>>(emptyList()) }
    var recognitionResult by remember(exercise.id) { mutableStateOf<HandwritingRecognitionResult?>(null) }
    var annotations by remember(exercise.id) { mutableStateOf<List<SpatialAnnotation>>(emptyList()) }

    var hintsRevealed by remember(exercise.id) { mutableIntStateOf(0) }
    var showFullSolution by remember(exercise.id) { mutableStateOf(false) }
    var evalResult by remember(exercise.id) { mutableStateOf<EvaluationResult?>(null) }
    var stepAnalysis by remember(exercise.id) { mutableStateOf<MultiLineAnalysisResult?>(null) }
    var savedNotice by remember(exercise.id) { mutableStateOf(false) }

    val recognizer = remember { LocalGeometricStrokeRecognizer() }

    fun evaluateCurrentAnswer() {
        val candidate = when (workspaceMode) {
            InputWorkspaceMode.SYMBOLIC_INPUT -> userInput
            InputWorkspaceMode.MULTI_STEP -> {
                val analysis = AnswerEvaluator.analyzeMultiLineSolution(
                    multiLineInput = multiLineInput,
                    expectedFinalAnswer = exercise.expectedAnswer,
                    checkUpToConstant = exercise.checkUpToConstant
                )
                stepAnalysis = analysis
                multiLineInput.lines().lastOrNull { it.isNotBlank() }?.substringAfter("=")?.trim() ?: ""
            }
            InputWorkspaceMode.HANDWRITING -> {
                if (userInput.isBlank() && strokes.isNotEmpty()) {
                    val rec = recognizer.recognize(strokes)
                    recognitionResult = rec
                    userInput = rec.rawExpression
                }
                userInput
            }
        }

        val res = AnswerEvaluator.evaluate(candidate, exercise.expectedAnswer, exercise.checkUpToConstant)
        evalResult = res
        onRecordAttempt(exercise, candidate, hintsRevealed, res)

        // Bind spatial annotations strictly to real recognized stroke bounding boxes
        val rec = recognitionResult
        if (workspaceMode == InputWorkspaceMode.HANDWRITING && rec != null && rec.symbols.isNotEmpty()) {
            val status = when {
                res.isCorrect -> AnnotationStatus.CORRECT
                res.partialCredit > 0.4f -> AnnotationStatus.WARNING
                else -> AnnotationStatus.ERROR
            }
            annotations = rec.symbols.map { sym ->
                SpatialAnnotation(sym.boundingBox, status, res.errorCategory.label)
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("practice_screen")
    ) {
        val isTablet = maxWidth >= 750.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Topic & Difficulty Generator Controls
            item {
                ScientificCard {
                    SectionHeader(
                        title = "Practice & Evaluation Studio",
                        subtitle = "Parametric verified exercises · Symbolic equivalence · Handwriting workspace"
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CurriculumRepository.allTopics) { t ->
                            FilterChip(
                                selected = t.id == selectedTopicId,
                                onClick = {
                                    selectedTopicId = t.id
                                    onSelectTopic(t.id)
                                },
                                label = { Text(t.title.substringBefore(",")) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Difficulty Level: $targetDifficulty / 7",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Button(
                            onClick = { seedCounter++ },
                            modifier = Modifier.testTag("practice_new_problem_btn")
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New Problem")
                        }
                    }
                    Slider(
                        value = targetDifficulty.toFloat(),
                        onValueChange = { targetDifficulty = it.roundToInt().coerceIn(1, 7) },
                        valueRange = 1f..7f,
                        steps = 5
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = preferredType == null,
                            onClick = { preferredType = null },
                            label = { Text("Auto Type") }
                        )
                        listOf(QuestionType.SYMBOLIC, QuestionType.NUMERICAL, QuestionType.MULTIPLE_CHOICE).forEach { qt ->
                            FilterChip(
                                selected = preferredType == qt,
                                onClick = { preferredType = qt },
                                label = { Text(qt.label) }
                            )
                        }
                    }
                }
            }

            // Active Exercise Card
            item {
                ScientificCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill("Level ${exercise.difficulty} · ${exercise.type.label}", MaterialTheme.colorScheme.secondary)
                        VerifiedMathBadge("Validated Template")
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = exercise.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    exercise.promptLatex?.let {
                        Spacer(Modifier.height(8.dp))
                        MathDisplayCard(latex = it)
                    }
                }
            }

            // Input Mode & Workspace (Symbolic, Multi-Line Step Analysis, or Handwriting Canvas)
            item {
                ScientificCard {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = workspaceMode == InputWorkspaceMode.SYMBOLIC_INPUT,
                            onClick = { workspaceMode = InputWorkspaceMode.SYMBOLIC_INPUT },
                            label = { Text("Symbolic Input") },
                            leadingIcon = { Icon(Icons.Outlined.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        FilterChip(
                            selected = workspaceMode == InputWorkspaceMode.MULTI_STEP,
                            onClick = { workspaceMode = InputWorkspaceMode.MULTI_STEP },
                            label = { Text("Step-by-Step") }
                        )
                        FilterChip(
                            selected = workspaceMode == InputWorkspaceMode.HANDWRITING,
                            onClick = { workspaceMode = InputWorkspaceMode.HANDWRITING },
                            label = { Text("Handwriting Canvas") },
                            leadingIcon = { Icon(Icons.Outlined.Draw, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    if (exercise.choices.isNotEmpty() && workspaceMode == InputWorkspaceMode.SYMBOLIC_INPUT) {
                        exercise.choices.forEach { choice ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = userInput == choice,
                                    onClick = { userInput = choice }
                                )
                                Text(choice, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        when (workspaceMode) {
                            InputWorkspaceMode.SYMBOLIC_INPUT -> {
                                OutlinedTextField(
                                    value = userInput,
                                    onValueChange = { userInput = it },
                                    label = { Text("Your Answer (e.g. 12*x^3 - 2, sin(x^2) + C)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_answer_input")
                                )
                            }
                            InputWorkspaceMode.MULTI_STEP -> {
                                OutlinedTextField(
                                    value = multiLineInput,
                                    onValueChange = { multiLineInput = it },
                                    label = { Text("Enter one algebraic step per line") },
                                    placeholder = { Text("Line 1: 3x^2 + 2x\nLine 2: x(3x + 2)") },
                                    minLines = 4,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_multiline_input")
                                )
                            }
                            InputWorkspaceMode.HANDWRITING -> {
                                StatusPill(
                                    label = "Experimental Local Geometric Recognizer · Always verify recognized text",
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(Modifier.height(8.dp))
                                MathHandwritingWorkspace(
                                    strokes = strokes,
                                    onStrokesChanged = {
                                        strokes = it
                                        annotations = emptyList()
                                    },
                                    annotations = annotations,
                                    onRecognizeRequested = {
                                        val rec = recognizer.recognize(strokes)
                                        recognitionResult = rec
                                        if (rec.rawExpression.isNotBlank()) {
                                            userInput = rec.rawExpression
                                        }
                                    },
                                    canvasHeight = if (isTablet) 360.dp else 260.dp
                                )

                                recognitionResult?.let { rec ->
                                    Spacer(Modifier.height(8.dp))
                                    val confPct = (rec.confidence * 100).roundToInt()
                                    StatusPill(
                                        label = "${rec.methodLabel} · Confidence $confPct%" +
                                            if (rec.isAmbiguous) " (Low confidence — review below)" else "",
                                        color = if (rec.isAmbiguous) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                    )
                                    if (rec.latex.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        MathDisplayCard(latex = rec.latex, label = "Recognized Math Preview")
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = userInput,
                                    onValueChange = { userInput = it },
                                    label = { Text("Recognized / Corrected Expression") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_handwriting_correction_input")
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { evaluateCurrentAnswer() },
                            modifier = Modifier.testTag("practice_check_btn")
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Evaluate")
                        }
                        OutlinedButton(
                            onClick = {
                                if (hintsRevealed < exercise.hints.size) hintsRevealed++
                            },
                            enabled = hintsRevealed < exercise.hints.size,
                            modifier = Modifier.testTag("practice_hint_btn")
                        ) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hint ($hintsRevealed/${exercise.hints.size})")
                        }
                        OutlinedButton(
                            onClick = { showFullSolution = !showFullSolution },
                            modifier = Modifier.testTag("practice_solution_btn")
                        ) {
                            Text(if (showFullSolution) "Hide Solution" else "Full Solution")
                        }
                        OutlinedButton(
                            onClick = { onAskTutorAboutExercise(exercise) },
                            modifier = Modifier.testTag("practice_tutor_btn")
                        ) {
                            Icon(Icons.Outlined.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ask Tutor")
                        }
                        OutlinedButton(
                            onClick = {
                                val strokesJson = if (strokes.isNotEmpty()) StrokeSerializer.toJson(strokes) else null
                                onSaveWorkToNotebook(
                                    "Practice: ${exercise.prompt.take(40)}",
                                    "Question: ${exercise.prompt}\nMy Answer: $userInput\nSolution:\n${exercise.fullSolution}",
                                    exercise.promptLatex ?: exercise.expectedAnswer,
                                    strokesJson
                                )
                                savedNotice = true
                            }
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save")
                        }
                    }

                    if (savedNotice) {
                        Spacer(Modifier.height(8.dp))
                        StatusPill("Saved exercise & workspace to Notebook", MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Evaluation Feedback
            evalResult?.let { res ->
                item {
                    ScientificCard {
                        val color = when {
                            res.isCorrect -> MaterialTheme.colorScheme.primary
                            res.partialCredit > 0f -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.error
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(res.errorCategory.label, color)
                            Text(
                                text = "Credit ${(res.partialCredit * 100).roundToInt()}% · ${res.verificationMethod.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(res.feedback, style = MaterialTheme.typography.bodyMedium)
                        res.recognizedLatex?.let {
                            Spacer(Modifier.height(8.dp))
                            MathDisplayCard(latex = it, label = "Parsed Expression")
                        }
                    }
                }
            }

            // Step-by-Step Analysis Results
            stepAnalysis?.let { analysis ->
                item {
                    ScientificCard {
                        SectionHeader(title = "Step-by-Step Verification", subtitle = analysis.summary)
                        Spacer(Modifier.height(8.dp))
                        analysis.lineResults.forEach { step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Step ${step.lineIndex + 1}: ${step.rawLine}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(step.diagnostic, style = MaterialTheme.typography.bodySmall)
                                }
                                StatusPill(
                                    label = step.verificationLabel,
                                    color = if (step.isValidStep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Revealed Hints & Full Solution
            if (hintsRevealed > 0) {
                item {
                    ScientificCard {
                        Text("Progressive Hints", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        exercise.hints.take(hintsRevealed).forEachIndexed { i, h ->
                            MathRichText("${i + 1}. $h")
                        }
                    }
                }
            }

            if (showFullSolution) {
                item {
                    ScientificCard {
                        Text("Verified Full Solution", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        MathRichText(exercise.fullSolution)
                    }
                }
            }
        }
    }
}
