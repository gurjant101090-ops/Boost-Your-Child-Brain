package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.Difficulty
import com.example.model.GameSettings
import com.example.model.MathOperation
import com.example.model.SpellingCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.bubbleSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bubble_math_settings"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val OPERATION = stringPreferencesKey("operation")
        val SELECTED_TABLE = intPreferencesKey("selected_table")
        val SPELLING_CATEGORY = stringPreferencesKey("spelling_category")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val settingsFlow: Flow<GameSettings> = context.bubbleSettingsDataStore.data
        .catch {
            emit(emptyPreferences())
        }
        .map { prefs ->
            val language = prefs[Keys.LANGUAGE]?.let { name ->
                runCatching { AppLanguage.valueOf(name) }.getOrNull()
            } ?: AppLanguage.ENGLISH

            val difficulty = prefs[Keys.DIFFICULTY]?.let { name ->
                runCatching { Difficulty.valueOf(name) }.getOrNull()
            } ?: Difficulty.EASY

            val operation = prefs[Keys.OPERATION]?.let { name ->
                runCatching { MathOperation.valueOf(name) }.getOrNull()
            } ?: MathOperation.MIXED

            val table = (prefs[Keys.SELECTED_TABLE] ?: 2).let { value ->
                if (value == 0 || value in 2..20) value else 2
            }

            val spellingCategory = prefs[Keys.SPELLING_CATEGORY]?.let { name ->
                runCatching { SpellingCategory.valueOf(name) }.getOrNull()
            } ?: SpellingCategory.ALL_MIX

            GameSettings(
                language = language,
                difficulty = difficulty,
                operation = operation,
                selectedTable = table,
                selectedSpellingCategory = spellingCategory,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
            )
        }

    suspend fun setLanguage(language: AppLanguage) {
        runCatching {
            context.bubbleSettingsDataStore.edit { prefs ->
                prefs[Keys.LANGUAGE] = language.name
            }
        }
    }

    suspend fun setDifficulty(difficulty: Difficulty) {
        runCatching {
            context.bubbleSettingsDataStore.edit { prefs ->
                prefs[Keys.DIFFICULTY] = difficulty.name
            }
        }
    }

    suspend fun setOperation(operation: MathOperation) {
        runCatching {
            context.bubbleSettingsDataStore.edit { prefs ->
                prefs[Keys.OPERATION] = operation.name
            }
        }
    }

    suspend fun setSelectedTable(table: Int) {
        runCatching {
            context.bubbleSettingsDataStore.edit { prefs ->
                prefs[Keys.SELECTED_TABLE] = table
            }
        }
    }

    suspend fun setSpellingCategory(category: SpellingCategory) {
        runCatching {
            context.bubbleSettingsDataStore.edit { prefs ->
                prefs[Keys.SPELLING_CATEGORY] = category.name
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        runCatching {
            context.bubbleSettingsDataStore.edit { prefs ->
                prefs[Keys.SOUND_ENABLED] = enabled
            }
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        runCatching {
            context.bubbleSettingsDataStore.edit { prefs ->
                prefs[Keys.HAPTICS_ENABLED] = enabled
            }
        }
    }
}
