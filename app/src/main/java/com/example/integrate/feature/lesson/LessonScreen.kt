package com.example.integrate.feature.lesson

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.integrate.core.database.TopicMasteryEntity
import com.example.integrate.core.graph.GraphViewport
import com.example.integrate.core.graph.InteractiveGraph2DCanvas
import com.example.integrate.core.graph.PlottedFunction
import com.example.integrate.core.latex.MathDisplayCard
import com.example.integrate.core.latex.MathRichText
import com.example.integrate.core.math.MathParser
import com.example.integrate.core.ui.MasteryProgressBar
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.SectionHeader
import com.example.integrate.core.ui.StatusPill
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.CurriculumTopic
import com.example.integrate.domain.curriculum.LabMode
import com.example.integrate.domain.evaluation.AnswerEvaluator
import com.example.integrate.domain.evaluation.EvaluationResult

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(
    topic: CurriculumTopic,
    initialLevel: Int,
    mastery: TopicMasteryEntity?,
    onBack: () -> Unit,
    onSelectTopic: (String) -> Unit,
    onLevelChanged: (Int) -> Unit,
    onMarkCompleted: () -> Unit,
    onLaunchLab: (CurriculumTopic) -> Unit,
    onOpenPractice: (String) -> Unit,
    onOpenTutor: (String) -> Unit,
    onSaveToNotebook: (title: String, body: String, latex: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentLevel by remember(topic.id) { mutableIntStateOf(initialLevel.coerceIn(1, 4)) }
    var noteSavedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(topic.id, currentLevel) {
        onLevelChanged(currentLevel)
    }

    Scaffold(
        modifier = modifier.testTag("lesson_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(topic.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            "Strand ${topic.strand.code} · Level $currentLevel/4",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_btn")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            onSaveToNotebook(
                                "Lesson Notes: ${topic.title}",
                                "${topic.level1Intuitive.explanation}\n\nKey Summary:\n${topic.summaryPoints.joinToString("\n• ", prefix = "• ")}",
                                topic.level3Formal.keyDefinitionsLatex.firstOrNull().orEmpty()
                            )
                            noteSavedBanner = true
                        },
                        modifier = Modifier.testTag("lesson_save_notebook_btn")
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save lesson to notebook")
                    }
                    IconButton(
                        onClick = { onOpenTutor(topic.id) },
                        modifier = Modifier.testTag("lesson_open_tutor_btn")
                    ) {
                        Icon(Icons.Outlined.Psychology, contentDescription = "Ask AI Tutor")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (noteSavedBanner) {
                item {
                    StatusPill(
                        label = "Saved lesson summary & formulas to Notebook",
                        color = MaterialTheme.colorScheme.primary,
                        icon = Icons.Outlined.CheckCircle
                    )
                }
            }

            // 4-Level Depth Switcher
            item {
                ScientificCard {
                    Text(
                        text = "Pedagogical Depth Level",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val labels = listOf(
                            1 to "1 · Intuitive",
                            2 to "2 · Visual Lab",
                            3 to "3 · Formal Math",
                            4 to "4 · Rigor & Proof"
                        )
                        labels.forEach { (lvl, label) ->
                            FilterChip(
                                selected = currentLevel == lvl,
                                onClick = { currentLevel = lvl },
                                label = { Text(label) },
                                modifier = Modifier.testTag("lesson_level_chip_$lvl")
                            )
                        }
                    }
                    if (mastery != null) {
                        Spacer(Modifier.height(10.dp))
                        MasteryProgressBar(score = mastery.masteryScore, label = "Current Mastery")
                    }
                }
            }

            // Objectives & Prerequisites
            item {
                ScientificCard {
                    SectionHeader(title = "Objectives & Context")
                    Spacer(Modifier.height(6.dp))
                    topic.learningObjectives.forEach { obj ->
                        MathRichText("• $obj")
                    }
                    if (topic.prerequisiteIds.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Prerequisite Concepts (optional jump-back):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            topic.prerequisiteIds.forEach { pid ->
                                val prereq = CurriculumRepository.getTopicById(pid)
                                if (prereq != null) {
                                    OutlinedButton(onClick = { onSelectTopic(prereq.id) }) {
                                        Text(prereq.title)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Level-Specific Deep Content
            when (currentLevel) {
                1 -> {
                    item {
                        ScientificCard {
                            StatusPill("LEVEL 1 — INTUITIVE UNDERSTANDING", MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = topic.level1Intuitive.hook,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            MathRichText(topic.level1Intuitive.explanation)
                            Spacer(Modifier.height(12.dp))
                            Text("Everyday Analogy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MathRichText(topic.level1Intuitive.analogy)
                            Spacer(Modifier.height(12.dp))
                            Text("Real-World Connection", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MathRichText(topic.level1Intuitive.realWorldExample)
                        }
                    }
                }
                2 -> {
                    item {
                        VisualLessonSection(topic = topic, onLaunchLab = { onLaunchLab(topic) })
                    }
                }
                3 -> {
                    item {
                        ScientificCard {
                            StatusPill("LEVEL 3 — FORMAL MATHEMATICS", MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.height(10.dp))
                            MathRichText(topic.level3Formal.formalSummary)
                            Spacer(Modifier.height(10.dp))
                            topic.level3Formal.keyDefinitionsLatex.forEachIndexed { idx, latex ->
                                MathDisplayCard(latex = latex, label = "Key Formula ${idx + 1}")
                                Spacer(Modifier.height(8.dp))
                            }
                            Text("Derivation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MathRichText(topic.level3Formal.derivation)
                            Spacer(Modifier.height(10.dp))
                            Text("Rules & Properties", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            topic.level3Formal.keyRules.forEach { rule ->
                                Text("• $rule", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                    item {
                        ScientificCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text("Common Misconceptions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            topic.level3Formal.misconceptions.forEach { m ->
                                MathRichText("• $m")
                            }
                        }
                    }
                }
                4 -> {
                    item {
                        ScientificCard {
                            StatusPill("LEVEL 4 — RIGOR & PROOF", MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.height(10.dp))
                            Text("Formal Definition", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MathRichText(topic.level4Rigor.formalDefinition)
                            Spacer(Modifier.height(10.dp))
                            MathDisplayCard(
                                latex = topic.level4Rigor.theoremStatementLatex,
                                label = "Core Theorem",
                                accentColor = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(Modifier.height(10.dp))
                            Text("Proof Structure", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MathRichText(topic.level4Rigor.proofOutline)
                            Spacer(Modifier.height(10.dp))
                            Text("Edge Cases & Counterexample", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            topic.level4Rigor.edgeCases.forEach { ec ->
                                MathRichText("• $ec")
                            }
                            Spacer(Modifier.height(6.dp))
                            MathRichText("Counterexample: ${topic.level4Rigor.counterexample}")
                        }
                    }
                }
            }

            // Worked Examples (accessible at any level)
            if (topic.workedExamples.isNotEmpty()) {
                item {
                    ScientificCard {
                        SectionHeader(title = "Worked Examples")
                        Spacer(Modifier.height(10.dp))
                        topic.workedExamples.forEach { ex ->
                            Text(ex.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            MathDisplayCard(latex = ex.problemLatex, label = "Problem")
                            Spacer(Modifier.height(6.dp))
                            ex.steps.forEachIndexed { idx, step ->
                                MathRichText("${idx + 1}. $step")
                            }
                            Spacer(Modifier.height(6.dp))
                            MathDisplayCard(latex = ex.solutionLatex, label = "Solution")
                        }
                    }
                }
            }

            // Inline Guided Check Exercise
            topic.exercises.firstOrNull()?.let { firstEx ->
                item {
                    InlineLessonCheckCard(
                        prompt = firstEx.prompt,
                        promptLatex = firstEx.promptLatex,
                        expectedAnswer = firstEx.expectedAnswer,
                        checkUpToConstant = firstEx.checkUpToConstant,
                        onOpenFullPractice = { onOpenPractice(topic.id) }
                    )
                }
            }

            // Summary & Completion Footer
            item {
                ScientificCard {
                    SectionHeader(title = "Lesson Summary & Checkpoint")
                    Spacer(Modifier.height(6.dp))
                    topic.summaryPoints.forEach { pt ->
                        Text("✓ $pt", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onMarkCompleted,
                            modifier = Modifier.weight(1f).testTag("lesson_complete_btn")
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (mastery?.lessonCompleted == true) "Completed" else "Complete Lesson")
                        }
                        OutlinedButton(
                            onClick = { onOpenPractice(topic.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Practice Set")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualLessonSection(
    topic: CurriculumTopic,
    onLaunchLab: () -> Unit
) {
    val exprPrimary = remember(topic.id) { MathParser.parseOrNull(topic.level2Visual.defaultExpression) }
    val exprSecondary = remember(topic.id) { topic.level2Visual.secondaryExpression?.let { MathParser.parseOrNull(it) } }
    var viewport by remember(topic.id) { mutableStateOf(GraphViewport(centerX = 0.5, centerY = 0.5, scalePxPerUnit = 55f)) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    ScientificCard {
        StatusPill("LEVEL 2 — VISUAL UNDERSTANDING", MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        MathRichText(topic.level2Visual.summary)
        Spacer(Modifier.height(10.dp))

        if (exprPrimary != null) {
            val plotted = buildList {
                add(PlottedFunction(exprPrimary, topic.level2Visual.defaultExpression, primaryColor))
                if (exprSecondary != null) {
                    add(PlottedFunction(exprSecondary, topic.level2Visual.secondaryExpression.orEmpty(), secondaryColor, isDashed = true))
                }
            }
            InteractiveGraph2DCanvas(
                functions = plotted,
                viewport = viewport,
                onViewportChange = { viewport = it },
                tangentAtX = if (topic.level2Visual.recommendedLab == LabMode.DERIVATIVE_LAB) topic.level2Visual.defaultX else null,
                riemannExpr = if (topic.level2Visual.recommendedLab == LabMode.INTEGRAL_LAB) exprPrimary else null,
                riemannBounds = if (topic.level2Visual.recommendedLab == LabMode.INTEGRAL_LAB) topic.level2Visual.boundA to topic.level2Visual.boundB else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            )
            Spacer(Modifier.height(10.dp))
        }

        MathRichText(topic.level2Visual.experimentPrompt)
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onLaunchLab,
            modifier = Modifier.fillMaxWidth().testTag("lesson_launch_lab_btn")
        ) {
            Icon(Icons.Outlined.AutoGraph, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open Interactive ${topic.level2Visual.recommendedLab.name.replace("_", " ")}")
        }
    }
}

@Composable
private fun InlineLessonCheckCard(
    prompt: String,
    promptLatex: String?,
    expectedAnswer: String,
    checkUpToConstant: Boolean,
    onOpenFullPractice: () -> Unit
) {
    var answer by remember { mutableStateOf("") }
    var evalResult by remember { mutableStateOf<EvaluationResult?>(null) }

    ScientificCard {
        SectionHeader(title = "Mastery Checkpoint")
        Spacer(Modifier.height(6.dp))
        Text(prompt, style = MaterialTheme.typography.bodyMedium)
        if (!promptLatex.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            MathDisplayCard(latex = promptLatex)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it },
            label = { Text("Enter mathematical expression or number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {
                evalResult = AnswerEvaluator.evaluate(answer, expectedAnswer, checkUpToConstant)
            }) {
                Text("Check Answer")
            }
            OutlinedButton(onClick = onOpenFullPractice) {
                Text("Open Full Practice")
            }
        }
        evalResult?.let { res ->
            Spacer(Modifier.height(8.dp))
            StatusPill(
                label = "${res.errorCategory.label} · ${res.verificationMethod.name}",
                color = if (res.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(4.dp))
            Text(res.feedback, style = MaterialTheme.typography.bodySmall)
        }
    }
}
