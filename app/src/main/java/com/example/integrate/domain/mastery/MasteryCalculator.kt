package com.example.integrate.domain.mastery

import com.example.integrate.core.database.ExerciseAttemptEntity
import com.example.integrate.core.database.TopicMasteryEntity
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.CurriculumTopic
import kotlin.math.exp

data class AdaptiveRecommendations(
    val nextLessons: List<CurriculumTopic>,
    val prerequisiteReviews: List<CurriculumTopic>,
    val weakTopics: List<CurriculumTopic>,
    val challengeTopics: List<CurriculumTopic>
)

object MasteryCalculator {

    /**
     * Computes holistic topic mastery [0f..1f] using:
     * - Weighted accuracy & partial credit
     * - Difficulty multiplier (harder problems raise ceiling)
     * - Hint dependence penalty
     * - Lesson completion bonus
     * - Recency decay factor
     */
    fun computeMasteryScore(
        existing: TopicMasteryEntity?,
        lessonCompleted: Boolean,
        attemptsForTopic: List<ExerciseAttemptEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Float {
        val baseLesson = if (lessonCompleted) 0.25f else ((existing?.highestLevelRead ?: 1) - 1) * 0.05f
        if (attemptsForTopic.isEmpty()) {
            return baseLesson.coerceIn(0f, 0.35f)
        }

        var weightedScoreSum = 0f
        var weightSum = 0f
        attemptsForTopic.take(15).forEachIndexed { idx, attempt ->
            val recencyWeight = exp(-0.12 * idx).toFloat()
            val difficultyFactor = (0.7f + attempt.difficulty * 0.08f).coerceAtMost(1.25f)
            val hintPenalty = (1.0f - attempt.hintsUsed * 0.12f).coerceAtLeast(0.55f)
            val attemptScore = attempt.partialCredit * difficultyFactor * hintPenalty
            weightedScoreSum += attemptScore * recencyWeight
            weightSum += recencyWeight
        }

        val performanceComponent = if (weightSum > 0f) (weightedScoreSum / weightSum).coerceIn(0f, 1f) else 0f
        val coverageBonus = (attemptsForTopic.size.coerceAtMost(5) / 5f) * 0.15f
        val total = baseLesson + performanceComponent * 0.65f + coverageBonus

        // Slight long-term retention decay after 14 days
        val lastAt = attemptsForTopic.firstOrNull()?.timestamp ?: existing?.lastStudiedAt ?: nowMillis
        val daysSince = ((nowMillis - lastAt).coerceAtLeast(0L) / (1000L * 60 * 60 * 24)).toInt()
        val retentionFactor = if (daysSince > 14) (1f - (daysSince - 14) * 0.01f).coerceAtLeast(0.8f) else 1f

        return (total * retentionFactor).coerceIn(0f, 1f)
    }

    fun buildRecommendations(
        masteryList: List<TopicMasteryEntity>,
        recentAttempts: List<ExerciseAttemptEntity>
    ): AdaptiveRecommendations {
        val masteryMap = masteryList.associateBy { it.topicId }
        val completedIds = masteryList.filter { it.lessonCompleted || it.masteryScore >= 0.7f }
            .map { it.topicId }.toSet()

        val weak = masteryList
            .filter { it.exercisesAttempted > 0 && it.masteryScore < 0.6f }
            .sortedBy { it.masteryScore }
            .mapNotNull { CurriculumRepository.getTopicById(it.topicId) }

        val prereqReviews = weak.flatMap { it.prerequisiteIds }
            .distinct()
            .filter { (masteryMap[it]?.masteryScore ?: 0f) < 0.75f }
            .mapNotNull { CurriculumRepository.getTopicById(it) }

        val nextLessons = CurriculumRepository.getUnlockedNextTopics(completedIds).take(4)

        val challengeTopics = CurriculumRepository.allTopics
            .filter { it.difficulty >= 5 && (masteryMap[it.id]?.masteryScore ?: 0f) < 0.8f }
            .take(3)

        return AdaptiveRecommendations(
            nextLessons = nextLessons.ifEmpty { CurriculumRepository.allTopics.take(3) },
            prerequisiteReviews = prereqReviews.distinct(),
            weakTopics = weak,
            challengeTopics = challengeTopics
        )
    }
}
