package com.example.integrate

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.integrate.core.ai.AiTutorRepository
import com.example.integrate.core.ai.HybridAiTutorRepository
import com.example.integrate.core.ai.TutorMode
import com.example.integrate.core.ai.TutorRequest
import com.example.integrate.core.database.ExerciseAttemptEntity
import com.example.integrate.core.database.IntegrateDatabase
import com.example.integrate.core.database.NotebookEntryEntity
import com.example.integrate.core.database.TopicMasteryEntity
import com.example.integrate.core.database.TutorMessageEntity
import com.example.integrate.core.datastore.AiProviderType
import com.example.integrate.core.datastore.PreferencesRepository
import com.example.integrate.core.datastore.UserPreferences
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.CurriculumTopic
import com.example.integrate.domain.curriculum.LabMode
import com.example.integrate.domain.curriculum.LessonExercise
import com.example.integrate.domain.evaluation.AnswerEvaluator
import com.example.integrate.domain.evaluation.EvaluationResult
import com.example.integrate.domain.exercise.ExerciseGenerator
import com.example.integrate.domain.mastery.AdaptiveRecommendations
import com.example.integrate.domain.mastery.MasteryCalculator
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LabLaunchConfig(
    val mode: LabMode = LabMode.DERIVATIVE_LAB,
    val primaryExpression: String = "x^2",
    val secondaryExpression: String? = null,
    val x0: Double = 1.0,
    val boundA: Double = 0.0,
    val boundB: Double = 2.0
)

class IntegrateViewModel(application: Application) : AndroidViewModel(application) {

    private val db = IntegrateDatabase.getInstance(application)
    private val masteryDao = db.masteryDao()
    private val attemptDao = db.exerciseAttemptDao()
    private val notebookDao = db.notebookDao()
    private val tutorDao = db.tutorDao()
    private val prefsRepo = PreferencesRepository(application)
    private val tutorRepo: AiTutorRepository = HybridAiTutorRepository()

    val userPreferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val allMastery: StateFlow<List<TopicMasteryEntity>> = masteryDao.observeAllMastery()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttempts: StateFlow<List<ExerciseAttemptEntity>> = attemptDao.observeAllAttempts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notebookEntries: StateFlow<List<NotebookEntryEntity>> = notebookDao.observeAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendations: StateFlow<AdaptiveRecommendations> = combine(allMastery, allAttempts) { m, a ->
        MasteryCalculator.buildRecommendations(m, a)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MasteryCalculator.buildRecommendations(emptyList(), emptyList())
    )

    private val _activeTopicId = MutableStateFlow("calc1_derivative_intuition")
    val activeTopicId: StateFlow<String> = _activeTopicId.asStateFlow()

    private val _labConfig = MutableStateFlow(LabLaunchConfig())
    val labConfig: StateFlow<LabLaunchConfig> = _labConfig.asStateFlow()

    private val _activePracticeExercise = MutableStateFlow<LessonExercise?>(null)
    val activePracticeExercise: StateFlow<LessonExercise?> = _activePracticeExercise.asStateFlow()

    private val _tutorLoading = MutableStateFlow(false)
    val tutorLoading: StateFlow<Boolean> = _tutorLoading.asStateFlow()

    private val _tutorErrorNotice = MutableStateFlow<String?>(null)
    val tutorErrorNotice: StateFlow<String?> = _tutorErrorNotice.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = prefsRepo.preferencesFlow.first()
            _activeTopicId.value = prefs.lastTopicId
        }
    }

    fun selectActiveTopic(topicId: String) {
        _activeTopicId.value = topicId
        viewModelScope.launch {
            prefsRepo.setLastTopicId(topicId)
        }
    }

    fun configureLabFromTopic(topic: CurriculumTopic) {
        _labConfig.value = LabLaunchConfig(
            mode = topic.level2Visual.recommendedLab,
            primaryExpression = topic.level2Visual.defaultExpression,
            secondaryExpression = topic.level2Visual.secondaryExpression,
            x0 = topic.level2Visual.defaultX,
            boundA = topic.level2Visual.boundA,
            boundB = topic.level2Visual.boundB
        )
    }

    fun updateLabConfig(config: LabLaunchConfig) {
        _labConfig.value = config
    }

    fun setActivePracticeExercise(exercise: LessonExercise?) {
        _activePracticeExercise.value = exercise
    }

    fun observeTutorMessages(topicId: String) = tutorDao.observeMessagesForTopic(topicId)

    fun recordLessonLevelViewed(topic: CurriculumTopic, level: Int) {
        viewModelScope.launch {
            val existing = masteryDao.getTopicMasteryOnce(topic.id)
            val attempts = attemptDao.observeAttemptsForTopic(topic.id).first()
            val newHighest = maxOf(existing?.highestLevelRead ?: 1, level)
            val score = MasteryCalculator.computeMasteryScore(
                existing = existing?.copy(highestLevelRead = newHighest),
                lessonCompleted = existing?.lessonCompleted ?: false,
                attemptsForTopic = attempts
            )
            masteryDao.upsertMastery(
                (existing ?: TopicMasteryEntity(topicId = topic.id, strandId = topic.strand.id)).copy(
                    highestLevelRead = newHighest,
                    masteryScore = score,
                    lastStudiedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun markLessonCompleted(topic: CurriculumTopic) {
        viewModelScope.launch {
            val existing = masteryDao.getTopicMasteryOnce(topic.id)
            val attempts = attemptDao.observeAttemptsForTopic(topic.id).first()
            val score = MasteryCalculator.computeMasteryScore(
                existing = existing,
                lessonCompleted = true,
                attemptsForTopic = attempts
            )
            masteryDao.upsertMastery(
                (existing ?: TopicMasteryEntity(topicId = topic.id, strandId = topic.strand.id)).copy(
                    lessonCompleted = true,
                    masteryScore = score,
                    lastStudiedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun recordExerciseAttempt(
        exercise: LessonExercise,
        userAnswer: String,
        hintsUsed: Int,
        result: EvaluationResult
    ) {
        viewModelScope.launch {
            val topic = CurriculumRepository.getTopicById(exercise.topicId)
            val strandId = topic?.strand?.id ?: "strand_c"
            attemptDao.insertAttempt(
                ExerciseAttemptEntity(
                    topicId = exercise.topicId,
                    strandId = strandId,
                    questionPrompt = exercise.prompt,
                    difficulty = exercise.difficulty,
                    questionType = exercise.type.name,
                    userAnswer = userAnswer,
                    expectedAnswer = exercise.expectedAnswer,
                    isCorrect = result.isCorrect,
                    partialCredit = result.partialCredit,
                    errorCategory = result.errorCategory.name,
                    verificationMethod = result.verificationMethod.name,
                    hintsUsed = hintsUsed
                )
            )

            val existing = masteryDao.getTopicMasteryOnce(exercise.topicId)
            val topicAttempts = attemptDao.observeAttemptsForTopic(exercise.topicId).first()
            val newAttempted = (existing?.exercisesAttempted ?: 0) + 1
            val newCorrect = (existing?.exercisesCorrect ?: 0) + if (result.isCorrect) 1 else 0
            val newHints = (existing?.totalHintsUsed ?: 0) + hintsUsed
            val newMaxDiff = if (result.isCorrect) maxOf(existing?.maxDifficultySolved ?: 0, exercise.difficulty) else (existing?.maxDifficultySolved ?: 0)
            val weakNote = if (!result.isCorrect) result.errorCategory.label else (existing?.weakConceptNotes ?: "")
            val score = MasteryCalculator.computeMasteryScore(
                existing = existing,
                lessonCompleted = existing?.lessonCompleted ?: false,
                attemptsForTopic = topicAttempts
            )
            masteryDao.upsertMastery(
                (existing ?: TopicMasteryEntity(topicId = exercise.topicId, strandId = strandId)).copy(
                    exercisesAttempted = newAttempted,
                    exercisesCorrect = newCorrect,
                    totalHintsUsed = newHints,
                    maxDifficultySolved = newMaxDiff,
                    masteryScore = score,
                    weakConceptNotes = weakNote,
                    lastStudiedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun saveNotebookEntry(
        id: Long = 0,
        title: String,
        bodyText: String,
        latexFormula: String = "",
        topicId: String? = null,
        tags: String = "",
        handwritingJson: String? = null
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            notebookDao.upsertEntry(
                NotebookEntryEntity(
                    id = id,
                    title = title.ifBlank { "Untitled Math Note" },
                    bodyText = bodyText,
                    latexFormula = latexFormula,
                    topicId = topicId,
                    tags = tags,
                    handwritingStrokesJson = handwritingJson,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    fun deleteNotebookEntry(id: Long) {
        viewModelScope.launch {
            notebookDao.deleteEntry(id)
        }
    }

    fun sendTutorMessage(
        topicId: String,
        mode: TutorMode,
        userPrompt: String
    ) {
        if (userPrompt.isBlank()) return
        viewModelScope.launch {
            val topic = CurriculumRepository.getTopicById(topicId)
            val ex = _activePracticeExercise.value
            val prefs = userPreferences.value

            tutorDao.insertMessage(
                TutorMessageEntity(
                    topicId = topicId,
                    mode = mode.title,
                    isUser = true,
                    content = userPrompt,
                    isVerifiedMath = false,
                    providerLabel = "Student"
                )
            )

            _tutorLoading.value = true
            val response = tutorRepo.respond(
                TutorRequest(
                    userPrompt = userPrompt,
                    mode = mode,
                    topic = topic,
                    activeExercisePrompt = ex?.prompt,
                    activeExpectedAnswer = ex?.expectedAnswer
                ),
                prefs
            )
            _tutorLoading.value = false
            _tutorErrorNotice.value = response.errorNotice

            tutorDao.insertMessage(
                TutorMessageEntity(
                    topicId = topicId,
                    mode = mode.title,
                    isUser = false,
                    content = response.text,
                    isVerifiedMath = response.isDeterministicallyVerified,
                    providerLabel = response.providerLabel
                )
            )
        }
    }

    fun clearTutorChat(topicId: String) {
        viewModelScope.launch {
            tutorDao.clearMessagesForTopic(topicId)
            _tutorErrorNotice.value = null
        }
    }

    fun updateTheme(theme: ThemePreference) {
        viewModelScope.launch { prefsRepo.setTheme(theme) }
    }

    fun updateDefaultDepth(level: Int) {
        viewModelScope.launch { prefsRepo.setPreferredDepthLevel(level) }
    }

    fun updateAiConfiguration(
        provider: AiProviderType,
        endpoint: String,
        model: String,
        apiKey: String
    ) {
        viewModelScope.launch {
            prefsRepo.setAiConfiguration(provider, endpoint, model, apiKey)
        }
    }

    fun updatePrivacyLocalOnly(localOnly: Boolean) {
        viewModelScope.launch { prefsRepo.setKeepLocalOnly(localOnly) }
    }

    fun resetAllProgressAndData() {
        viewModelScope.launch {
            masteryDao.clearAllMastery()
            attemptDao.clearAllAttempts()
            tutorDao.clearAllMessages()
        }
    }

    fun generateExercise(topicId: String, difficulty: Int): LessonExercise {
        val ex = ExerciseGenerator.generateForTopic(topicId, difficulty)
        _activePracticeExercise.value = ex
        return ex
    }

    fun evaluateAnswer(ex: LessonExercise, answer: String): EvaluationResult {
        return AnswerEvaluator.evaluate(answer, ex.expectedAnswer, ex.checkUpToConstant)
    }
}
