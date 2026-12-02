package com.example.integrate.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.integrate.domain.curriculum.CurriculumTopic
import com.example.integrate.domain.curriculum.MathStrand
import com.example.integrate.domain.mastery.AdaptiveRecommendations

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    activeTopicId: String,
    masteryList: List<TopicMasteryEntity>,
    attempts: List<ExerciseAttemptEntity>,
    recommendations: AdaptiveRecommendations,
    onOpenLesson: (String) -> Unit,
    onOpenPractice: (String) -> Unit,
    onOpenLab: () -> Unit,
    onOpenTutor: () -> Unit,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTopic = CurriculumRepository.getTopicById(activeTopicId)
        ?: CurriculumRepository.allTopics.first()
    val masteryMap = masteryList.associateBy { it.topicId }
    val completedCount = masteryList.count { it.lessonCompleted }
    val totalTopics = CurriculumRepository.allTopics.size
    val avgMastery = if (masteryList.isEmpty()) 0f else {
        (masteryList.sumOf { it.masteryScore.toDouble() } / totalTopics).toFloat()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = "Offline Engine Active",
                            color = MaterialTheme.colorScheme.primary,
                            icon = Icons.Outlined.OfflineBolt
                        )
                        Text(
                            text = "${MathStrand.entries.size} Strands · $totalTopics Modules",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "Resume: ${activeTopic.title}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = activeTopic.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenLesson(activeTopic.id) },
                            modifier = Modifier.testTag("home_resume_lesson_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Continue Lesson")
                        }
                        FilledTonalButton(
                            onClick = { onOpenPractice(activeTopic.id) },
                            modifier = Modifier.testTag("home_practice_active_btn")
                        ) {
                            Icon(Icons.Outlined.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Practice")
                        }
                    }
                }
            }
        }

        // Quick Tools Grid
        item {
            SectionHeader(
                title = "Mathematical Workbench",
                subtitle = "Jump directly into symbolic solving, graphing, or tutoring"
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 2
            ) {
                QuickToolCard(
                    title = "Calculus Labs",
                    subtitle = "2D, 3D, Riemann, Taylor",
                    icon = Icons.Outlined.AutoGraph,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenLab,
                    modifier = Modifier.weight(1f).testTag("home_quick_lab")
                )
                QuickToolCard(
                    title = "Practice & Ink",
                    subtitle = "Symbolic + Handwriting",
                    icon = Icons.Outlined.Calculate,
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = { onOpenPractice(activeTopic.id) },
                    modifier = Modifier.weight(1f).testTag("home_quick_practice")
                )
                QuickToolCard(
                    title = "AI & Symbolic Tutor",
                    subtitle = "8 pedagogical modes",
                    icon = Icons.Outlined.Psychology,
                    accent = MaterialTheme.colorScheme.tertiary,
                    onClick = onOpenTutor,
                    modifier = Modifier.weight(1f).testTag("home_quick_tutor")
                )
                QuickToolCard(
                    title = "Progress Analytics",
                    subtitle = "$completedCount/$totalTopics completed",
                    icon = Icons.Outlined.School,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenProgress,
                    modifier = Modifier.weight(1f).testTag("home_quick_progress")
                )
            }
        }

        // Real Progress Snapshot
        item {
            ScientificCard(onClick = onOpenProgress) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Learning Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${attempts.size} exercises logged",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (masteryList.isEmpty() && attempts.isEmpty()) {
                    Text(
                        text = "No activity recorded yet. Open any lesson or solve a practice exercise to build your real mastery profile.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    MasteryProgressBar(
                        score = avgMastery,
                        label = "Overall Curriculum Mastery ($completedCount of $totalTopics lessons completed)"
                    )
                }
            }
        }

        // Adaptive Recommendations
        item {
            SectionHeader(
                title = "Recommended Next",
                subtitle = if (recommendations.weakTopics.isNotEmpty()) {
                    "Adaptive suggestions based on your recent accuracy and prerequisites"
                } else {
                    "Prerequisite-aware path across Foundations, Calculus, and Analysis"
                }
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (recommendations.prerequisiteReviews.isNotEmpty()) {
                    recommendations.prerequisiteReviews.forEach { topic ->
                        RecommendationTopicCard(
                            topic = topic,
                            badge = "Review Prerequisite",
                            badgeColor = MaterialTheme.colorScheme.tertiary,
                            mastery = masteryMap[topic.id]?.masteryScore ?: 0f,
                            onClick = { onOpenLesson(topic.id) }
                        )
                    }
                }
                recommendations.nextLessons.forEach { topic ->
                    RecommendationTopicCard(
                        topic = topic,
                        badge = "Strand ${topic.strand.code}",
                        badgeColor = MaterialTheme.colorScheme.primary,
                        mastery = masteryMap[topic.id]?.masteryScore ?: 0f,
                        onClick = { onOpenLesson(topic.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScientificCard(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(26.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RecommendationTopicCard(
    topic: CurriculumTopic,
    badge: String,
    badgeColor: Color,
    mastery: Float,
    onClick: () -> Unit
) {
    ScientificCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(label = badge, color = badgeColor, icon = Icons.Outlined.Bolt)
            Text(
                text = "Level ${topic.difficulty}/7",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = topic.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (mastery > 0f) {
            Spacer(Modifier.height(8.dp))
            MasteryProgressBar(score = mastery)
        }
    }
}
