package com.northfield.ampforge.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.ampforge.domain.model.NecEdition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.ampForgeDataStore: DataStore<Preferences> by preferencesDataStore(name = "ampforge_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Daylight Blueprint"),
    DARK("Midnight Panel"),
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val necEdition: NecEdition = NecEdition.NEC_2026,
    val proPreviewEnabled: Boolean = false,
    val pinnedJobTitle: String = "Main Panel Feeder",
    val pinnedRacewayLabel: String = "1\" EMT",
    val pinnedFillPercent: Double = 24.1,
    val pinnedStatusLabel: String = "NEC COMPLIANT",
    val lastSyncEpochMs: Long = 0L,
)

class AppPreferencesDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val NEC_EDITION = stringPreferencesKey("nec_edition")
        val PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val PINNED_JOB_TITLE = stringPreferencesKey("pinned_job_title")
        val PINNED_RACEWAY_LABEL = stringPreferencesKey("pinned_raceway_label")
        val PINNED_FILL_PERCENT = doublePreferencesKey("pinned_fill_percent")
        val PINNED_STATUS_LABEL = stringPreferencesKey("pinned_status_label")
        val LAST_SYNC_EPOCH = stringPreferencesKey("last_sync_epoch")
    }

    val preferencesFlow: Flow<UserPreferences> = context.ampForgeDataStore.data.map { prefs ->
        mapPrefs(prefs)
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        mapPrefs(context.ampForgeDataStore.data.first())
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.ampForgeDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.ampForgeDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setNecEdition(edition: NecEdition) {
        withContext(Dispatchers.IO) {
            context.ampForgeDataStore.edit { it[Keys.NEC_EDITION] = edition.name }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.ampForgeDataStore.edit { it[Keys.PRO_PREVIEW] = enabled }
        }
    }

    suspend fun updatePinnedWidgetState(
        jobTitle: String,
        racewayLabel: String,
        fillPercent: Double,
        statusLabel: String,
    ) {
        withContext(Dispatchers.IO) {
            context.ampForgeDataStore.edit { prefs ->
                prefs[Keys.PINNED_JOB_TITLE] = jobTitle
                prefs[Keys.PINNED_RACEWAY_LABEL] = racewayLabel
                prefs[Keys.PINNED_FILL_PERCENT] = fillPercent
                prefs[Keys.PINNED_STATUS_LABEL] = statusLabel
            }
        }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.ampForgeDataStore.edit { it[Keys.LAST_SYNC_EPOCH] = epochMs.toString() }
        }
    }

    private fun mapPrefs(prefs: Preferences): UserPreferences = UserPreferences(
        themeMode = runCatching {
            ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM),
        useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
        necEdition = runCatching {
            NecEdition.valueOf(prefs[Keys.NEC_EDITION] ?: NecEdition.NEC_2026.name)
        }.getOrDefault(NecEdition.NEC_2026),
        proPreviewEnabled = prefs[Keys.PRO_PREVIEW] ?: false,
        pinnedJobTitle = prefs[Keys.PINNED_JOB_TITLE] ?: "Main Panel Feeder",
        pinnedRacewayLabel = prefs[Keys.PINNED_RACEWAY_LABEL] ?: "1\" EMT",
        pinnedFillPercent = prefs[Keys.PINNED_FILL_PERCENT] ?: 24.1,
        pinnedStatusLabel = prefs[Keys.PINNED_STATUS_LABEL] ?: "NEC COMPLIANT",
        lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH]?.toLongOrNull() ?: 0L,
    )
}
