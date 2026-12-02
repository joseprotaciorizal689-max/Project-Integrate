package com.example.integrate.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "integrate_prefs")

enum class AiProviderType(val displayName: String, val requiresInternet: Boolean) {
    OFFLINE_SYMBOLIC("Offline Symbolic Engine", false),
    CUSTOM_OPENAI_COMPATIBLE("Custom OpenAI-Compatible Endpoint", true),
    FIREBASE_AI_LOGIC("Firebase AI Logic (Not Provisioned)", true)
}

data class UserPreferences(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val preferredDepthLevel: Int = 1,
    val lastTopicId: String = "calc1_derivative_intuition",
    val aiProviderType: AiProviderType = AiProviderType.OFFLINE_SYMBOLIC,
    val customAiEndpoint: String = "",
    val customAiModel: String = "gpt-4o-mini",
    val customAiApiKey: String = "",
    val keepAllDataLocalOnly: Boolean = true,
    val showLatexSourceHints: Boolean = true
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_pref")
        val DEPTH_LEVEL = intPreferencesKey("preferred_depth_level")
        val LAST_TOPIC = stringPreferencesKey("last_topic_id")
        val AI_PROVIDER = stringPreferencesKey("ai_provider_type")
        val CUSTOM_ENDPOINT = stringPreferencesKey("custom_ai_endpoint")
        val CUSTOM_MODEL = stringPreferencesKey("custom_ai_model")
        val CUSTOM_API_KEY = stringPreferencesKey("custom_ai_api_key")
        val LOCAL_ONLY = booleanPreferencesKey("keep_all_data_local")
        val SHOW_LATEX_HINTS = booleanPreferencesKey("show_latex_hints")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themePreference = runCatching {
                ThemePreference.valueOf(prefs[Keys.THEME] ?: ThemePreference.SYSTEM.name)
            }.getOrDefault(ThemePreference.SYSTEM),
            preferredDepthLevel = (prefs[Keys.DEPTH_LEVEL] ?: 1).coerceIn(1, 4),
            lastTopicId = prefs[Keys.LAST_TOPIC] ?: "calc1_derivative_intuition",
            aiProviderType = runCatching {
                AiProviderType.valueOf(prefs[Keys.AI_PROVIDER] ?: AiProviderType.OFFLINE_SYMBOLIC.name)
            }.getOrDefault(AiProviderType.OFFLINE_SYMBOLIC),
            customAiEndpoint = prefs[Keys.CUSTOM_ENDPOINT] ?: "",
            customAiModel = prefs[Keys.CUSTOM_MODEL] ?: "gpt-4o-mini",
            customAiApiKey = prefs[Keys.CUSTOM_API_KEY] ?: "",
            keepAllDataLocalOnly = prefs[Keys.LOCAL_ONLY] ?: true,
            showLatexSourceHints = prefs[Keys.SHOW_LATEX_HINTS] ?: true
        )
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setPreferredDepthLevel(level: Int) {
        context.dataStore.edit { it[Keys.DEPTH_LEVEL] = level.coerceIn(1, 4) }
    }

    suspend fun setLastTopicId(topicId: String) {
        context.dataStore.edit { it[Keys.LAST_TOPIC] = topicId }
    }

    suspend fun setAiConfiguration(
        provider: AiProviderType,
        endpoint: String,
        model: String,
        apiKey: String
    ) {
        context.dataStore.edit {
            it[Keys.AI_PROVIDER] = provider.name
            it[Keys.CUSTOM_ENDPOINT] = endpoint.trim()
            it[Keys.CUSTOM_MODEL] = model.trim()
            it[Keys.CUSTOM_API_KEY] = apiKey.trim()
        }
    }

    suspend fun setKeepLocalOnly(localOnly: Boolean) {
        context.dataStore.edit { it[Keys.LOCAL_ONLY] = localOnly }
    }

    suspend fun setShowLatexHints(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_LATEX_HINTS] = show }
    }
}
