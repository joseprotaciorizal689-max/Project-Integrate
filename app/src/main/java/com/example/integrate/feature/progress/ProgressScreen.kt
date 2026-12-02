package com.example.integrate.feature.progress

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.integrate.core.database.ExerciseAttemptEntity
import com.example.integrate.core.database.TopicMasteryEntity
import com.example.integrate.core.ui.MasteryProgressBar
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.SectionHeader
import com.example.integrate.core.ui.StatusPill
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.MathStrand
import com.example.integrate.domain.mastery.AdaptiveRecommendations
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    masteryList: List<TopicMasteryEntity>,
    attempts: List<ExerciseAttemptEntity>,
    recommendations: AdaptiveRecommendations,
    onOpenLesson: (String) -> Unit,
    onOpenPractice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTopics = CurriculumRepository.allTopics
    val masteryMap = remember(masteryList) { masteryList.associateBy { it.topicId } }
    val completedLessons = masteryList.count { it.lessonCompleted }
    val totalAttempts = attempts.size
    val correctAttempts = attempts.count { it.isCorrect }
    val accuracyRate = if (totalAttempts == 0) 0f else correctAttempts.toFloat() / totalAttempts.toFloat()
    val overallMastery = if (allTopics.isEmpty()) 0f else {
        (masteryList.sumOf { it.masteryScore.toDouble() } / allTopics.size).toFloat()
    }

    val strongTopics = remember(masteryList) {
        masteryList
            .filter { it.masteryScore >= 0.65f }
            .sortedByDescending { it.masteryScore }
            .mapNotNull { m -> CurriculumRepository.getTopicById(m.topicId)?.let { it to m } }
    }

    val errorBreakdown = remember(attempts) {
        attempts
            .filter { !it.isCorrect && it.errorCategory != "NONE" }
            .groupingBy { it.errorCategory }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("progress_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Mastery & Analytics",
                subtitle = "Computed locally from verified exercise attempts, hints, difficulty, and lesson progress"
            )
        }

        // Overall KPI Summary Card
        item {
            ScientificCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = "Real Room Data",
                        color = MaterialTheme.colorScheme.primary,
                        icon = Icons.Outlined.Insights
                    )
                    Text(
                        text = "$completedLessons / ${allTopics.size} modules completed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))

                if (masteryList.isEmpty() && attempts.isEmpty()) {
                    Text(
                        text = "No mathematical activity logged yet.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Every metric on this dashboard reflects real lessons read and exercises verified. Start a lesson or solve an exercise to generate your mastery profile.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onOpenLesson(allTopics.first().id) }) {
                            Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Start First Lesson")
                        }
                        OutlinedButton(onClick = { onOpenPractice(allTopics.first().id) }) {
                            Icon(Icons.Outlined.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Try Practice")
                        }
                    }
                } else {
                    MasteryProgressBar(
                        score = overallMastery,
                        label = "Overall Curriculum Mastery"
                    )
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(
                            label = "Attempts: $totalAttempts",
                            color = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Outlined.School
                        )
                        StatusPill(
                            label = "Accuracy: ${(accuracyRate * 100).toInt()}%",
                            color = MaterialTheme.colorScheme.primary,
                            icon = Icons.Outlined.CheckCircle
                        )
                        StatusPill(
                            label = "Studied Topics: ${masteryList.size}",
                            color = MaterialTheme.colorScheme.tertiary,
                            icon = Icons.Outlined.TrendingUp
                        )
                    }
                }
            }
        }

        // Weak Concepts & Prerequisite Reviews (only when relevant data exists)
        if (recommendations.weakTopics.isNotEmpty() || recommendations.prerequisiteReviews.isNotEmpty() || errorBreakdown.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Focus Areas & Misconception Diagnostics",
                    subtitle = "Topics and algebraic error patterns detected in your solutions"
                )
                Spacer(Modifier.height(8.dp))
                ScientificCard {
                    if (errorBreakdown.isNotEmpty()) {
                        Text(
                            text = "Detected Error Patterns",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            errorBreakdown.forEach { (category, count) ->
                                StatusPill(
                                    label = "${category.replace('_', ' ')} ($count)",
                                    color = MaterialTheme.colorScheme.error,
                                    icon = Icons.Outlined.ErrorOutline
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    recommendations.weakTopics.forEach { topic ->
                        val score = masteryMap[topic.id]?.masteryScore ?: 0f
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Mastery ${(score * 100).toInt()}% · Needs targeted practice",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { onOpenPractice(topic.id) }) {
                                Text("Practice")
                            }
                        }
                    }

                    if (recommendations.prerequisiteReviews.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Suggested Prerequisite Refreshers",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        recommendations.prerequisiteReviews.forEach { prereq ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${prereq.strand.code}: ${prereq.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(onClick = { onOpenLesson(prereq.id) }) {
                                    Text("Review")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Strong Topics
        if (strongTopics.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Strongest Concepts",
                    subtitle = "Topics where your verified performance is 65% or higher"
                )
                Spacer(Modifier.height(8.dp))
                ScientificCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        strongTopics.take(5).forEach { (topic, mastery) ->
                            MasteryProgressBar(
                                score = mastery.masteryScore,
                                label = "${topic.title} (${mastery.exercisesCorrect}/${mastery.exercisesAttempted} correct)"
                            )
                        }
                    }
                }
            }
        }

        // Strand-by-Strand Progress (A - I)
        item {
            SectionHeader(
                title = "Progress by Curriculum Strand",
                subtitle = "Foundations (A) through Complex Analysis (I)"
            )
        }

        items(MathStrand.entries) { strand ->
            val strandTopics = CurriculumRepository.getTopicsByStrand(strand)
            val strandMasteries = strandTopics.mapNotNull { masteryMap[it.id] }
            val completedInStrand = strandMasteries.count { it.lessonCompleted }
            val avgStrandScore = if (strandTopics.isEmpty()) 0f else {
                (strandTopics.sumOf { (masteryMap[it.id]?.masteryScore ?: 0f).toDouble() } / strandTopics.size).toFloat()
            }
            ScientificCard(
                onClick = { strandTopics.firstOrNull()?.let { onOpenLesson(it.id) } }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = "Strand ${strand.code}",
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "$completedInStrand / ${strandTopics.size} completed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strand.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strand.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                MasteryProgressBar(score = avgStrandScore, label = "Strand Mastery")
            }
        }

        // Recent Exercise History
        item {
            SectionHeader(
                title = "Recent Exercise History",
                subtitle = if (attempts.isEmpty()) "Solve practice exercises to inspect step verification logs" else "Latest ${minOf(attempts.size, 15)} verified submissions"
            )
        }

        if (attempts.isNotEmpty()) {
            items(attempts.take(15)) { attempt ->
                val formatter = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
                val topicTitle = CurriculumRepository.getTopicById(attempt.topicId)?.title ?: attempt.topicId
                ScientificCard(onClick = { onOpenPractice(attempt.topicId) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = if (attempt.isCorrect) "Correct" else "Needs Review",
                            color = if (attempt.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            icon = if (attempt.isCorrect) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber
                        )
                        Text(
                            text = formatter.format(Date(attempt.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = topicTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = attempt.questionPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Your answer: ${attempt.userAnswer}  |  Expected: ${attempt.expectedAnswer}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusPill(
                            label = "Difficulty ${attempt.difficulty}/7",
                            color = MaterialTheme.colorScheme.secondary
                        )
                        StatusPill(
                            label = attempt.verificationMethod.replace('_', ' '),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        if (!attempt.isCorrect && attempt.errorCategory != "NONE") {
                            StatusPill(
                                label = attempt.errorCategory.replace('_', ' '),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
