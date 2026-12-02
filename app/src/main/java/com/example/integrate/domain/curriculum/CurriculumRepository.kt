package com.example.integrate.domain.curriculum

object CurriculumRepository {

    val allTopics: List<CurriculumTopic> =
        CurriculumFoundationsAndPreCalc.topics +
            CurriculumCalculus.topics +
            CurriculumAdvanced.topics

    private val topicMap: Map<String, CurriculumTopic> = allTopics.associateBy { it.id }

    fun getTopicById(id: String): CurriculumTopic? = topicMap[id]

    fun getTopicsByStrand(strand: MathStrand): List<CurriculumTopic> =
        allTopics.filter { it.strand == strand }

    fun searchTopics(query: String): List<CurriculumTopic> {
        if (query.isBlank()) return allTopics
        val q = query.trim().lowercase()
        return allTopics.filter { topic ->
            topic.title.lowercase().contains(q) ||
                topic.description.lowercase().contains(q) ||
                topic.moduleName.lowercase().contains(q) ||
                topic.strand.title.lowercase().contains(q)
        }
    }

    fun getPrerequisitesFor(topicId: String): List<CurriculumTopic> =
        getTopicById(topicId)?.prerequisiteIds?.mapNotNull { getTopicById(it) }.orEmpty()

    fun getUnlockedNextTopics(completedTopicIds: Set<String>): List<CurriculumTopic> {
        return allTopics.filter { topic ->
            topic.id !in completedTopicIds &&
                topic.prerequisiteIds.all { it in completedTopicIds }
        }
    }
}
