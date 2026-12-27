package com.northfield.ampforge.data.remote

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.ampforge.BuildConfig
import com.northfield.ampforge.domain.model.CustomWirePreset
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.SavedFeederRun
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val signedInUid: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val statusMessage: String? = null,
    val isSyncing: Boolean = false,
)

/**
 * Strictly optional Google Credential Manager + Identity Platform tenant-scoped Firebase Auth
 * (`ampforge-xeet9`) + named Cloud Firestore (`ampforge`) sync repository.
 * Degrades cleanly when offline or when `google-services.json` is absent in untrusted PR CI.
 */
class CloudSyncRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudAccountState())
    val state: StateFlow<CloudAccountState> = _state.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val available = isFirebaseAvailable()
        if (!available) {
            _state.value = CloudAccountState(isFirebaseConfigured = false)
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.value = _state.value.copy(
            isFirebaseConfigured = true,
            signedInUid = user?.uid,
            email = user?.email,
            displayName = user?.displayName,
        )
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<Unit> = withContext(Dispatchers.Main) {
        runCatching {
            val auth = getTenantAuth()
                ?: error("Firebase is not configured in this build.")
            val webClientIdRes = appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
            if (webClientIdRes == 0) {
                error("Google Web Client ID not provisioned in google-services.json.")
            }
            val webClientId = appContext.getString(webClientIdRes)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activityContext)
            val response = credentialManager.getCredential(activityContext, request)
            val googleCred = GoogleIdTokenCredential.createFrom(response.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            refreshAuthSnapshot()
            _state.update { it.copy(statusMessage = "Signed in for crew cloud sync.") }
        }.onFailure { err ->
            if (err is CancellationException) throw err
            _state.update { it.copy(statusMessage = err.message ?: "Sign-in cancelled.") }
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        _state.value = CloudAccountState(
            isFirebaseConfigured = isFirebaseAvailable(),
            statusMessage = "Signed out. Local Room clipboard remains intact.",
        )
    }

    suspend fun deleteAccountAndData(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val auth = getTenantAuth() ?: error("Firebase is not configured.")
            val user = auth.currentUser ?: error("No signed-in cloud account.")
            val db = getNamedFirestore()
            if (db != null) {
                val userDoc = db.collection("users").document(user.uid)
                val collections = listOf("conduit_jobs", "feeder_runs", "custom_wire_presets")
                collections.forEach { col ->
                    val docs = userDoc.collection("records").document(col).collection("items").get().await()
                    docs.documents.forEach { it.reference.delete().await() }
                }
                userDoc.delete().await()
            }
            user.delete().await()
            _state.value = CloudAccountState(
                isFirebaseConfigured = isFirebaseAvailable(),
                statusMessage = "Cloud account & synced records deleted.",
            )
        }.onFailure { err ->
            if (err is CancellationException) throw err
            _state.update { it.copy(statusMessage = err.message ?: "Account deletion failed.") }
        }
    }

    suspend fun syncJobsAndPresets(
        jobs: List<SavedConduitJob>,
        runs: List<SavedFeederRun>,
        presets: List<CustomWirePreset>,
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val uid = getTenantAuth()?.currentUser?.uid
                ?: error("Sign in from Settings before syncing to cloud.")
            val db = getNamedFirestore()
                ?: error("Cloud Firestore unavailable.")

            _state.update { it.copy(isSyncing = true, statusMessage = "Syncing to AmpForge cloud...") }
            var syncedCount = 0

            val userDoc = db.collection("users").document(uid)
            jobs.forEach { job ->
                userDoc.collection("records")
                    .document("conduit_jobs")
                    .collection("items")
                    .document(job.id)
                    .set(
                        mapOf(
                            "id" to job.id,
                            "name" to job.name,
                            "locationTag" to job.locationTag,
                            "racewayType" to job.racewayType.name,
                            "tradeSize" to job.tradeSize.name,
                            "fillPercent" to job.fillPercent,
                            "totalConductors" to job.totalConductors,
                            "isOverfilled" to job.isOverfilled,
                            "updatedAtEpochMs" to job.updatedAtEpochMs,
                        ),
                    )
                    .await()
                syncedCount++
            }

            runs.forEach { run ->
                userDoc.collection("records")
                    .document("feeder_runs")
                    .collection("items")
                    .document(run.id)
                    .set(
                        mapOf(
                            "id" to run.id,
                            "name" to run.name,
                            "phaseSystem" to run.phaseSystem.name,
                            "systemVoltage" to run.systemVoltage,
                            "loadAmps" to run.loadAmps,
                            "lengthFeet" to run.lengthFeet,
                            "gauge" to run.gauge.name,
                            "voltageDropPercent" to run.voltageDropPercent,
                            "updatedAtEpochMs" to run.updatedAtEpochMs,
                        ),
                    )
                    .await()
                syncedCount++
            }

            presets.forEach { preset ->
                userDoc.collection("records")
                    .document("custom_wire_presets")
                    .collection("items")
                    .document(preset.id)
                    .set(
                        mapOf(
                            "id" to preset.id,
                            "label" to preset.label,
                            "gauge" to preset.gauge.name,
                            "insulation" to preset.insulation.name,
                            "material" to preset.material.name,
                            "diameterIn" to preset.diameterIn,
                        ),
                    )
                    .await()
                syncedCount++
            }

            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Synced $syncedCount items to Firestore (${BuildConfig.FIRESTORE_DATABASE_ID}).",
                )
            }
            syncedCount
        }.onFailure { err ->
            if (err is CancellationException) throw err
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = err.message ?: "Cloud sync failed.",
                )
            }
        }
    }

    private fun isFirebaseAvailable(): Boolean =
        runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        if (!isFirebaseAvailable()) return null
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun getNamedFirestore(): FirebaseFirestore? = runCatching {
        if (!isFirebaseAvailable()) return null
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }.getOrNull()
}
