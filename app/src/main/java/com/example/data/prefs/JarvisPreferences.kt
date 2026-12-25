package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LanguageChoice
import com.example.data.model.PowerMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "jarvis_prefs")

data class PrefsSnapshot(
    val onboardingDone: Boolean = false,
    val languageChoice: LanguageChoice = LanguageChoice.AUTO,
    val themeMode: String = "SYSTEM",
    val powerMode: PowerMode = PowerMode.ACTIVE,
    val quietHoursEnabled: Boolean = false,
    val speechRate: Float = 1.0f,
    val speechPitch: Float = 1.0f,
    val sdCardUri: String? = null,
    val sdCardFolderName: String? = null,
    val installationId: String = ""
)

class JarvisPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LANGUAGE = stringPreferencesKey("language_choice")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val POWER_MODE = stringPreferencesKey("power_mode")
        val QUIET_HOURS = booleanPreferencesKey("quiet_hours")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SPEECH_PITCH = floatPreferencesKey("speech_pitch")
        val SD_CARD_URI = stringPreferencesKey("sd_card_uri")
        val SD_CARD_NAME = stringPreferencesKey("sd_card_name")
        val INSTALL_UUID = stringPreferencesKey("install_uuid")
    }

    val flow: Flow<PrefsSnapshot> = context.dataStore.data.map { p ->
        val lang = runCatching {
            LanguageChoice.valueOf(p[Keys.LANGUAGE] ?: LanguageChoice.AUTO.name)
        }.getOrDefault(LanguageChoice.AUTO)
        val power = runCatching {
            PowerMode.valueOf(p[Keys.POWER_MODE] ?: PowerMode.ACTIVE.name)
        }.getOrDefault(PowerMode.ACTIVE)
        PrefsSnapshot(
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
            languageChoice = lang,
            themeMode = p[Keys.THEME_MODE] ?: "SYSTEM",
            powerMode = power,
            quietHoursEnabled = p[Keys.QUIET_HOURS] ?: false,
            speechRate = p[Keys.SPEECH_RATE] ?: 1.0f,
            speechPitch = p[Keys.SPEECH_PITCH] ?: 1.0f,
            sdCardUri = p[Keys.SD_CARD_URI],
            sdCardFolderName = p[Keys.SD_CARD_NAME],
            installationId = p[Keys.INSTALL_UUID] ?: ""
        )
    }

    suspend fun ensureInstallationId(): String {
        var result = ""
        context.dataStore.edit { p ->
            val existing = p[Keys.INSTALL_UUID]
            if (existing.isNullOrBlank()) {
                val created = "JRV-${UUID.randomUUID().toString().take(12).uppercase()}"
                p[Keys.INSTALL_UUID] = created
                result = created
            } else {
                result = existing
            }
        }
        return result
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setLanguage(choice: LanguageChoice) {
        context.dataStore.edit { it[Keys.LANGUAGE] = choice.name }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setPowerMode(mode: PowerMode) {
        context.dataStore.edit { it[Keys.POWER_MODE] = mode.name }
    }

    suspend fun setQuietHours(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QUIET_HOURS] = enabled }
    }

    suspend fun setSpeechParams(rate: Float, pitch: Float) {
        context.dataStore.edit {
            it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.6f)
            it[Keys.SPEECH_PITCH] = pitch.coerceIn(0.7f, 1.4f)
        }
    }

    suspend fun setSdCardFolder(uri: String?, name: String?) {
        context.dataStore.edit {
            if (uri == null) {
                it.remove(Keys.SD_CARD_URI)
                it.remove(Keys.SD_CARD_NAME)
            } else {
                it[Keys.SD_CARD_URI] = uri
                it[Keys.SD_CARD_NAME] = name ?: "Selected Folder"
            }
        }
    }
}
