package com.example.integrate.core.ai

import com.example.integrate.core.datastore.AiProviderType
import com.example.integrate.core.datastore.UserPreferences
import com.example.integrate.core.math.EquivalenceChecker
import com.example.integrate.core.math.MathParser
import com.example.integrate.core.math.MathSimplifier
import com.example.integrate.core.math.ParseResult
import com.example.integrate.core.math.SymbolicDifferentiator
import com.example.integrate.core.math.SymbolicIntegrator
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.CurriculumTopic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class TutorMode(val title: String, val subtitle: String) {
    EXPLAIN("Explain", "Clear conceptual breakdown"),
    SOCRATIC("Socratic", "Guided discovery questions"),
    HINT("Hint", "Progressive step-by-step nudges"),
    SOLVE("Solve", "Complete worked derivation"),
    CHECK_WORK("Check Work", "Analyze your attempted answer"),
    SIMPLIFY("Simplify", "Plain-language intuition"),
    RIGOROUS("Rigorous", "Formal definitions & proofs"),
    EXPLORE("Explore", "Open mathematical inquiry")
}

data class TutorRequest(
    val userPrompt: String,
    val mode: TutorMode,
    val topic: CurriculumTopic?,
    val activeExercisePrompt: String? = null,
    val activeExpectedAnswer: String? = null,
    val hintStepIndex: Int = 0
)

data class TutorResponse(
    val text: String,
    val isDeterministicallyVerified: Boolean,
    val providerLabel: String,
    val recommendedPrerequisiteIds: List<String> = emptyList(),
    val errorNotice: String? = null
)

interface AiTutorRepository {
    suspend fun respond(request: TutorRequest, prefs: UserPreferences): TutorResponse
}

class HybridAiTutorRepository : AiTutorRepository {

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    override suspend fun respond(request: TutorRequest, prefs: UserPreferences): TutorResponse {
        // Respect privacy setting: if keepAllDataLocalOnly or offline symbolic selected, use local engine
        if (prefs.keepAllDataLocalOnly || prefs.aiProviderType == AiProviderType.OFFLINE_SYMBOLIC) {
            return OfflineSymbolicTutorEngine.generate(request)
        }

        if (prefs.aiProviderType == AiProviderType.FIREBASE_AI_LOGIC) {
            val offline = OfflineSymbolicTutorEngine.generate(request)
            return offline.copy(
                providerLabel = "Offline Fallback (Firebase AI Logic Not Provisioned)",
                errorNotice = "Firebase AI Logic was not provisioned for this build. Showing deterministic offline tutor analysis."
            )
        }

        // Custom OpenAI-Compatible Endpoint configured by user
        if (prefs.customAiEndpoint.isBlank() || prefs.customAiApiKey.isBlank()) {
            val offline = OfflineSymbolicTutorEngine.generate(request)
            return offline.copy(
                providerLabel = "Offline Fallback (Missing Endpoint/Key)",
                errorNotice = "Configure both endpoint URL and API key in Settings to use a custom remote LLM."
            )
        }

        return callCustomOpenAiEndpoint(request, prefs)
    }

    private suspend fun callCustomOpenAiEndpoint(
        request: TutorRequest,
        prefs: UserPreferences
    ): TutorResponse = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = buildString {
                append("You are INTEGRATE, a rigorous mathematics tutor. Use LaTeX with $...$ or $$...$$. ")
                append("Mode: ${request.mode.title} (${request.mode.subtitle}). ")
                if (request.topic != null) {
                    append("Current topic: ${request.topic.title}. ")
                }
                if (!request.activeExercisePrompt.isNullOrBlank()) {
                    append("Active exercise: ${request.activeExercisePrompt}. ")
                }
                append("Never fabricate mathematical truths. Clearly distinguish verified derivations.")
            }

            val payload = JSONObject().apply {
                put("model", prefs.customAiModel.ifBlank { "gpt-4o-mini" })
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemPrompt))
                    put(JSONObject().put("role", "user").put("content", request.userPrompt))
                })
                put("temperature", 0.3)
            }

            val httpReq = Request.Builder()
                .url(prefs.customAiEndpoint)
                .addHeader("Authorization", "Bearer ${prefs.customAiApiKey}")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(httpReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val offline = OfflineSymbolicTutorEngine.generate(request)
                    return@withContext offline.copy(
                        providerLabel = "Offline Fallback (HTTP ${resp.code})",
                        errorNotice = "Remote endpoint returned HTTP ${resp.code}; switched to offline symbolic tutor."
                    )
                }
                val body = resp.body?.string().orEmpty()
                val json = JSONObject(body)
                val choices = json.optJSONArray("choices")
                val content = choices?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    ?.takeIf { it.isNotBlank() }

                if (content != null) {
                    TutorResponse(
                        text = content,
                        isDeterministicallyVerified = false,
                        providerLabel = "Custom LLM (${prefs.customAiModel})"
                    )
                } else {
                    val offline = OfflineSymbolicTutorEngine.generate(request)
                    offline.copy(
                        providerLabel = "Offline Fallback (Empty Response)",
                        errorNotice = "Remote model returned an empty response."
                    )
                }
            }
        } catch (e: Exception) {
            val offline = OfflineSymbolicTutorEngine.generate(request)
            offline.copy(
                providerLabel = "Offline Fallback (Network Error)",
                errorNotice = "Could not reach custom endpoint (${e.localizedMessage ?: "offline"}). Using local symbolic engine."
            )
        }
    }
}

object OfflineSymbolicTutorEngine {

    fun generate(request: TutorRequest): TutorResponse {
        val topic = request.topic
        val prompt = request.userPrompt.trim()
        val lower = prompt.lowercase()
        val prereqs = topic?.prerequisiteIds ?: emptyList()

        // Check if user pasted a math expression to differentiate, integrate, simplify, or verify
        val diffMatch = Regex("""(?:d/dx|differentiate|derivative of)\s*\(?\s*([^?]+)""", RegexOption.IGNORE_CASE).find(prompt)
        val intMatch = Regex("""(?:integrate|integral of|antiderivative of)\s*\(?\s*([^?]+)""", RegexOption.IGNORE_CASE).find(prompt)
        val simpMatch = Regex("""(?:simplify|evaluate)\s+([^?]+)""", RegexOption.IGNORE_CASE).find(prompt)

        if (request.mode == TutorMode.CHECK_WORK && !request.activeExpectedAnswer.isNullOrBlank()) {
            val eq = EquivalenceChecker.checkStrings(
                studentInput = prompt,
                expectedInput = request.activeExpectedAnswer,
                upToAdditiveConstant = request.activeExercisePrompt?.contains("integral", true) == true ||
                    request.activeExercisePrompt?.contains("antiderivative", true) == true
            )
            val text = if (eq.isEquivalent) {
                "Your expression $$ $prompt $$ is mathematically equivalent to the expected result! (${eq.explanation})"
            } else {
                "Let's inspect $$ $prompt $$ against the problem carefully. ${eq.explanation}\n\n" +
                    "Check each algebraic sign, exponent, or chain-rule factor step by step. " +
                    if (prereqs.isNotEmpty()) "Reviewing ${prereqs.joinToString(", ") { CurriculumRepository.getTopicById(it)?.title ?: it }} may help." else ""
            }
            return TutorResponse(
                text = text,
                isDeterministicallyVerified = true,
                providerLabel = "Offline Symbolic Engine",
                recommendedPrerequisiteIds = if (!eq.isEquivalent) prereqs else emptyList()
            )
        }

        if (diffMatch != null) {
            val rawExpr = diffMatch.groupValues[1].trim().trimEnd(')')
            when (val parsed = MathParser.parse(rawExpr)) {
                is ParseResult.Success -> {
                    val result = SymbolicDifferentiator.differentiate(parsed.expr, "x")
                    val body = when (request.mode) {
                        TutorMode.HINT -> "To differentiate $$ ${parsed.expr.toLatex()} $$, start by identifying its outer structure. Try applying: **${result.steps.firstOrNull()?.ruleName ?: "Power/Chain Rule"}**."
                        TutorMode.SOCRATIC -> "Look at $$ ${parsed.expr.toLatex()} $$. Which operation happens last if you evaluate it at a number—addition, multiplication, power, or a composite function? Which differentiation rule matches that outer structure?"
                        else -> buildString {
                            append("Symbolic differentiation of $$ \\frac{d}{dx}\\left(${parsed.expr.toLatex()}\\right) $$:\n\n")
                            result.steps.takeLast(4).forEachIndexed { i, step ->
                                append("${i + 1}. **${step.ruleName}**: ${step.explanation} -> $${step.expressionLatex}$\n")
                            }
                            append("\nFinal simplified derivative:\n$$ ${result.derivative.toLatex()} $$")
                        }
                    }
                    return TutorResponse(
                        text = body,
                        isDeterministicallyVerified = true,
                        providerLabel = "Offline Symbolic Engine"
                    )
                }
                is ParseResult.Error -> Unit
            }
        }

        if (intMatch != null) {
            val rawExpr = intMatch.groupValues[1].trim().trimEnd(')')
            when (val parsed = MathParser.parse(rawExpr)) {
                is ParseResult.Success -> {
                    val antideriv = SymbolicIntegrator.integrate(parsed.expr, "x")
                    if (antideriv != null) {
                        val body = if (request.mode == TutorMode.SOCRATIC) {
                            "What function has derivative equal to $$ ${parsed.expr.toLatex()} $$? Remember to check the exponent + 1 and don't forget $+ C$!"
                        } else {
                            "Elementary antiderivative:\n$$ \\int ${parsed.expr.toLatex()} \\, dx = ${antideriv.toLatex()} + C $$\nNotice that differentiating $${antideriv.toLatex()} + C$ recovers the integrand."
                        }
                        return TutorResponse(
                            text = body,
                            isDeterministicallyVerified = true,
                            providerLabel = "Offline Symbolic Engine"
                        )
                    }
                }
                is ParseResult.Error -> Unit
            }
        }

        if (simpMatch != null) {
            val rawExpr = simpMatch.groupValues[1].trim()
            if (MathParser.parse(rawExpr) is ParseResult.Success) {
                val parsed = (MathParser.parse(rawExpr) as ParseResult.Success).expr
                val simp = MathSimplifier.simplify(parsed)
                val valueStr = if (simp.variables().isEmpty()) {
                    " = ${com.example.integrate.core.math.MathExpr.formatNumber(simp.evaluate())}"
                } else ""
                return TutorResponse(
                    text = "Simplified form:\n$$ ${simp.toLatex()}$valueStr $$",
                    isDeterministicallyVerified = true,
                    providerLabel = "Offline Symbolic Engine"
                )
            }
        }

        // Pedagogical context-aware guidance from the structured curriculum lesson
        if (topic != null) {
            val responseText = when (request.mode) {
                TutorMode.SIMPLIFY, TutorMode.EXPLAIN -> buildString {
                    append("**${topic.title}** — Intuitive Core:\n\n")
                    append(topic.level1Intuitive.explanation)
                    append("\n\n**Analogy:** ${topic.level1Intuitive.analogy}")
                }
                TutorMode.RIGOROUS -> buildString {
                    append("**${topic.title}** — Formal & Rigorous View:\n\n")
                    append(topic.level4Rigor.formalDefinition)
                    append("\n\n**Key Theorem / Proof Outline:**\n${topic.level4Rigor.proofOutline}")
                    if (topic.level4Rigor.edgeCases.isNotEmpty()) {
                        append("\n\n**Edge Cases:** ${topic.level4Rigor.edgeCases.joinToString("; ")}")
                    }
                }
                TutorMode.SOCRATIC -> buildString {
                    append("Let's explore **${topic.title}** together:\n\n")
                    append("1. Looking at the objective (*${topic.learningObjectives.firstOrNull() ?: topic.description}*), what quantities are changing?\n")
                    append("2. Before applying a shortcut formula, can you predict what happens for a small input like \$x = 1\$ or \$x = 2\$?\n")
                    if (prereqs.isNotEmpty()) {
                        append("3. How does **${CurriculumRepository.getTopicById(prereqs.first())?.title ?: prereqs.first()}** connect here?")
                    }
                }
                TutorMode.HINT -> {
                    val ex = topic.exercises.firstOrNull()
                    val hints = ex?.hints ?: listOf(topic.level3Formal.keyRules.firstOrNull() ?: topic.level1Intuitive.analogy)
                    val hint = hints[request.hintStepIndex.coerceIn(0, hints.lastIndex)]
                    "**Hint ${request.hintStepIndex + 1} for ${topic.title}:**\n$hint"
                }
                TutorMode.SOLVE -> {
                    val ex = topic.workedExamples.firstOrNull()
                    if (ex != null) {
                        "**Worked Derivation (${topic.title}):**\n${ex.problemLatex}\n\n${ex.steps.joinToString("\n")}\n\n**Result:** ${ex.solutionLatex}"
                    } else {
                        topic.level3Formal.derivation
                    }
                }
                TutorMode.CHECK_WORK -> {
                    val parsed = MathParser.parse(prompt)
                    if (parsed is ParseResult.Success) {
                        val deriv = SymbolicDifferentiator.differentiate(parsed.expr, "x")
                        "Parsed expression: $$ ${parsed.expr.toLatex()} $$\nIts derivative with respect to \$x\$ is $$ ${deriv.derivative.toLatex()} $$."
                    } else {
                        "Enter a mathematical expression (for example `3x^2 + sin(x)`) or select an active Practice exercise to verify equivalence deterministically."
                    }
                }
                TutorMode.EXPLORE -> buildString {
                    if (lower.contains("why") || lower.contains("proof")) {
                        append("**Why it works (${topic.title}):**\n${topic.level3Formal.derivation}\n\n${topic.level4Rigor.proofOutline}")
                    } else {
                        append("**${topic.title} Lab Notes:**\n${topic.level3Formal.formalSummary}\n\nTip: You can ask me `differentiate x^3 * sin(x)` or `integrate 3x^2 + cos(x)` offline and I will compute verified symbolic steps.")
                    }
                }
            }
            return TutorResponse(
                text = responseText,
                isDeterministicallyVerified = false,
                providerLabel = "Offline Pedagogical & Symbolic Tutor",
                recommendedPrerequisiteIds = prereqs
            )
        }

        return TutorResponse(
            text = "Try asking me `differentiate x^2 * sin(x)`, `integrate 4x^3 + cos(x)`, `simplify 3x + 2x - 5`, or open any Curriculum lesson for context-aware tutoring.\n\n*Note: Cloud LLM responses require enabling Firebase AI Logic or configuring a custom OpenAI-compatible endpoint in Settings.*",
            isDeterministicallyVerified = false,
            providerLabel = "Offline Symbolic Engine"
        )
    }
}
