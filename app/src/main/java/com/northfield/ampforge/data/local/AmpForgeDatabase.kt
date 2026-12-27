package com.northfield.ampforge.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.CustomWirePreset
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.PhaseSystem
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.SavedFeederRun
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.domain.model.WireGauge
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "conduit_jobs")
data class ConduitJobEntity(
    @PrimaryKey val id: String,
    val name: String,
    val locationTag: String,
    val racewayType: String,
    val tradeSize: String,
    val ambientTempC: Int,
    val isNipple: Boolean,
    val bundleJson: String,
    val fillPercent: Double,
    val totalConductors: Int,
    val isOverfilled: Boolean,
    val jamRatio: Double?,
    val updatedAtEpochMs: Long,
    val isPinnedWidget: Boolean,
)

@Entity(tableName = "feeder_runs")
data class FeederRunEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phaseSystem: String,
    val systemVoltage: Double,
    val loadAmps: Double,
    val lengthFeet: Double,
    val powerFactor: Double,
    val material: String,
    val gauge: String,
    val racewayType: String,
    val parallelSets: Int,
    val voltageDropVolts: Double,
    val voltageDropPercent: Double,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "custom_wire_presets")
data class CustomWirePresetEntity(
    @PrimaryKey val id: String,
    val label: String,
    val gauge: String,
    val insulation: String,
    val material: String,
    val diameterIn: Double,
    val areaSqIn: Double,
    val createdAtEpochMs: Long,
)

@Dao
interface ConduitJobDao {
    @Query("SELECT * FROM conduit_jobs ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<ConduitJobEntity>>

    @Query("SELECT * FROM conduit_jobs ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<ConduitJobEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(job: ConduitJobEntity)

    @Query("UPDATE conduit_jobs SET isPinnedWidget = (id = :jobId)")
    suspend fun setPinnedWidget(jobId: String)

    @Query("DELETE FROM conduit_jobs WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface FeederRunDao {
    @Query("SELECT * FROM feeder_runs ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<FeederRunEntity>>

    @Query("SELECT * FROM feeder_runs ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<FeederRunEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(run: FeederRunEntity)

    @Query("DELETE FROM feeder_runs WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomWirePresetDao {
    @Query("SELECT * FROM custom_wire_presets ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<CustomWirePresetEntity>>

    @Query("SELECT * FROM custom_wire_presets ORDER BY createdAtEpochMs DESC")
    suspend fun getAllOnce(): List<CustomWirePresetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(preset: CustomWirePresetEntity)

    @Query("DELETE FROM custom_wire_presets WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(
    entities = [
        ConduitJobEntity::class,
        FeederRunEntity::class,
        CustomWirePresetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AmpForgeDatabase : RoomDatabase() {
    abstract fun conduitJobDao(): ConduitJobDao
    abstract fun feederRunDao(): FeederRunDao
    abstract fun customWirePresetDao(): CustomWirePresetDao

    companion object {
        @Volatile
        private var instance: AmpForgeDatabase? = null

        fun getInstance(context: Context): AmpForgeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AmpForgeDatabase::class.java,
                    "ampforge.db",
                ).build().also { instance = it }
            }
    }
}

object EntityMapper {
    private val json = Json { ignoreUnknownKeys = true }

    fun toDomain(entity: ConduitJobEntity): SavedConduitJob {
        val bundle = runCatching {
            json.decodeFromString<List<ConductorBundleItem>>(entity.bundleJson)
        }.getOrDefault(emptyList())
        return SavedConduitJob(
            id = entity.id,
            name = entity.name,
            locationTag = entity.locationTag,
            racewayType = runCatching { RacewayType.valueOf(entity.racewayType) }.getOrDefault(RacewayType.EMT),
            tradeSize = runCatching { TradeSize.valueOf(entity.tradeSize) }.getOrDefault(TradeSize.SIZE_1),
            ambientTempC = entity.ambientTempC,
            isNipple = entity.isNipple,
            bundle = bundle,
            fillPercent = entity.fillPercent,
            totalConductors = entity.totalConductors,
            isOverfilled = entity.isOverfilled,
            jamRatio = entity.jamRatio,
            updatedAtEpochMs = entity.updatedAtEpochMs,
            isPinnedWidget = entity.isPinnedWidget,
        )
    }

    fun toEntity(model: SavedConduitJob): ConduitJobEntity = ConduitJobEntity(
        id = model.id,
        name = model.name,
        locationTag = model.locationTag,
        racewayType = model.racewayType.name,
        tradeSize = model.tradeSize.name,
        ambientTempC = model.ambientTempC,
        isNipple = model.isNipple,
        bundleJson = json.encodeToString(model.bundle),
        fillPercent = model.fillPercent,
        totalConductors = model.totalConductors,
        isOverfilled = model.isOverfilled,
        jamRatio = model.jamRatio,
        updatedAtEpochMs = model.updatedAtEpochMs,
        isPinnedWidget = model.isPinnedWidget,
    )

    fun toDomain(entity: FeederRunEntity): SavedFeederRun = SavedFeederRun(
        id = entity.id,
        name = entity.name,
        phaseSystem = runCatching { PhaseSystem.valueOf(entity.phaseSystem) }.getOrDefault(PhaseSystem.THREE_PHASE),
        systemVoltage = entity.systemVoltage,
        loadAmps = entity.loadAmps,
        lengthFeet = entity.lengthFeet,
        powerFactor = entity.powerFactor,
        material = runCatching { ConductorMaterial.valueOf(entity.material) }.getOrDefault(ConductorMaterial.COPPER),
        gauge = runCatching { WireGauge.valueOf(entity.gauge) }.getOrDefault(WireGauge.AWG_2),
        racewayType = runCatching { RacewayType.valueOf(entity.racewayType) }.getOrDefault(RacewayType.EMT),
        parallelSets = entity.parallelSets,
        voltageDropVolts = entity.voltageDropVolts,
        voltageDropPercent = entity.voltageDropPercent,
        updatedAtEpochMs = entity.updatedAtEpochMs,
    )

    fun toEntity(model: SavedFeederRun): FeederRunEntity = FeederRunEntity(
        id = model.id,
        name = model.name,
        phaseSystem = model.phaseSystem.name,
        systemVoltage = model.systemVoltage,
        loadAmps = model.loadAmps,
        lengthFeet = model.lengthFeet,
        powerFactor = model.powerFactor,
        material = model.material.name,
        gauge = model.gauge.name,
        racewayType = model.racewayType.name,
        parallelSets = model.parallelSets,
        voltageDropVolts = model.voltageDropVolts,
        voltageDropPercent = model.voltageDropPercent,
        updatedAtEpochMs = model.updatedAtEpochMs,
    )

    fun toDomain(entity: CustomWirePresetEntity): CustomWirePreset = CustomWirePreset(
        id = entity.id,
        label = entity.label,
        gauge = runCatching { WireGauge.valueOf(entity.gauge) }.getOrDefault(WireGauge.AWG_12),
        insulation = runCatching { InsulationType.valueOf(entity.insulation) }.getOrDefault(InsulationType.THHN),
        material = runCatching { ConductorMaterial.valueOf(entity.material) }.getOrDefault(ConductorMaterial.COPPER),
        diameterIn = entity.diameterIn,
        areaSqIn = entity.areaSqIn,
    )

    fun toEntity(model: CustomWirePreset, createdAtEpochMs: Long): CustomWirePresetEntity =
        CustomWirePresetEntity(
            id = model.id,
            label = model.label,
            gauge = model.gauge.name,
            insulation = model.insulation.name,
            material = model.material.name,
            diameterIn = model.diameterIn,
            areaSqIn = model.areaSqIn,
            createdAtEpochMs = createdAtEpochMs,
        )
}
