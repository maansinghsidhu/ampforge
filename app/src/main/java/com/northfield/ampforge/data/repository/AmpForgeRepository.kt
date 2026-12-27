package com.northfield.ampforge.data.repository

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.northfield.ampforge.data.local.AmpForgeDatabase
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import com.northfield.ampforge.data.local.EntityMapper
import com.northfield.ampforge.domain.export.AmpForgeBackupPayload
import com.northfield.ampforge.domain.export.SubmittalExporter
import com.northfield.ampforge.domain.model.CustomWirePreset
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.SavedFeederRun
import com.northfield.ampforge.widget.AmpForgeGlanceWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AmpForgeRepository(
    private val context: Context,
    private val database: AmpForgeDatabase,
    private val prefs: AppPreferencesDataStore,
) {
    val conduitJobs: Flow<List<SavedConduitJob>> = database.conduitJobDao().observeAll()
        .map { list -> list.map(EntityMapper::toDomain) }

    val feederRuns: Flow<List<SavedFeederRun>> = database.feederRunDao().observeAll()
        .map { list -> list.map(EntityMapper::toDomain) }

    val customPresets: Flow<List<CustomWirePreset>> = database.customWirePresetDao().observeAll()
        .map { list -> list.map(EntityMapper::toDomain) }

    suspend fun saveConduitJob(job: SavedConduitJob, pinToWidget: Boolean = false) {
        val finalJob = job.copy(isPinnedWidget = pinToWidget)
        database.conduitJobDao().upsert(EntityMapper.toEntity(finalJob))
        if (pinToWidget) {
            database.conduitJobDao().setPinnedWidget(finalJob.id)
            updatePinnedWidget(finalJob)
        }
    }

    suspend fun pinJobToWidget(job: SavedConduitJob) {
        database.conduitJobDao().setPinnedWidget(job.id)
        updatePinnedWidget(job)
    }

    suspend fun deleteConduitJob(id: String) {
        database.conduitJobDao().deleteById(id)
    }

    suspend fun saveFeederRun(run: SavedFeederRun) {
        database.feederRunDao().upsert(EntityMapper.toEntity(run))
    }

    suspend fun deleteFeederRun(id: String) {
        database.feederRunDao().deleteById(id)
    }

    suspend fun saveCustomPreset(preset: CustomWirePreset) {
        database.customWirePresetDao().upsert(
            EntityMapper.toEntity(preset, createdAtEpochMs = System.currentTimeMillis()),
        )
    }

    suspend fun deleteCustomPreset(id: String) {
        database.customWirePresetDao().deleteById(id)
    }

    suspend fun exportAllBackupJson(): String {
        val payload = AmpForgeBackupPayload(
            exportedAtEpochMs = System.currentTimeMillis(),
            conduitJobs = database.conduitJobDao().getAllOnce().map(EntityMapper::toDomain),
            feederRuns = database.feederRunDao().getAllOnce().map(EntityMapper::toDomain),
            customPresets = database.customWirePresetDao().getAllOnce().map(EntityMapper::toDomain),
        )
        return SubmittalExporter.encodeBackup(payload)
    }

    suspend fun importBackupJson(rawJson: String): Result<Int> {
        val decoded = SubmittalExporter.decodeBackup(rawJson)
        return decoded.map { payload ->
            payload.conduitJobs.forEach { database.conduitJobDao().upsert(EntityMapper.toEntity(it)) }
            payload.feederRuns.forEach { database.feederRunDao().upsert(EntityMapper.toEntity(it)) }
            payload.customPresets.forEach {
                database.customWirePresetDao().upsert(EntityMapper.toEntity(it, System.currentTimeMillis()))
            }
            payload.conduitJobs.size + payload.feederRuns.size + payload.customPresets.size
        }
    }

    private suspend fun updatePinnedWidget(job: SavedConduitJob) {
        val status = if (job.isOverfilled) "OVERFILLED" else "NEC COMPLIANT"
        prefs.updatePinnedWidgetState(
            jobTitle = job.name,
            racewayLabel = "${job.tradeSize.label} ${job.racewayType.shortName}",
            fillPercent = job.fillPercent,
            statusLabel = status,
        )
        runCatching { AmpForgeGlanceWidget().updateAll(context) }
    }
}
