package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "FirestoreRepo"

enum class FirestoreOperationType {
    GET, LIST, CREATE, UPDATE, DELETE
}

class FirestoreRepository(context: Context) {
    private val appContext = context.applicationContext

    private val db: FirebaseFirestore? by lazy {
        runCatching {
            val databaseId = appContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(databaseId)
        }.onFailure {
            Log.e(TAG, "Failed initializing named Firestore instance", it)
        }.getOrNull()
    }

    private fun handleFirestoreError(
        error: Throwable,
        operationType: FirestoreOperationType,
        path: String
    ) {
        val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        val payload = """{"error":${error.message.orEmpty().jsonQuoted()},"operationType":"${operationType.name.lowercase()}","path":${path.jsonQuoted()},"uid":${currentUser?.uid.orEmpty().jsonQuoted()}}"""
        Log.e(TAG, payload, error)
    }

    private fun String.jsonQuoted(): String =
        "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    suspend fun fetchUserProfile(uid: String): FirestoreUserAccount? {
        val firestore = db ?: return null
        val path = "users/$uid"
        return try {
            withContext(Dispatchers.IO) {
                val snap = firestore.collection("users").document(uid).get().await()
                if (!snap.exists()) null
                else snap.toObject(
                    FirestoreUserAccount::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.GET, path)
            null
        }
    }

    suspend fun upsertUserProfile(
        uid: String,
        email: String,
        displayName: String,
        accountType: AccountType,
        subscriptionTier: SubscriptionTier,
        subscriptionStatus: SubscriptionStatus,
        onboarded: Boolean,
        onboarding: OnboardingState,
        profilePrefs: UserProfilePrefs
    ) {
        val firestore = db ?: return
        val path = "users/$uid"
        val effectiveAccountType = if (
            accountType == AccountType.ADMIN &&
            !email.trim().equals(SYSTEM_ADMIN_EMAIL, ignoreCase = true)
        ) {
            AccountType.STUDENT.name
        } else {
            accountType.name
        }
        val payload = mapOf<String, Any?>(
            "uid" to uid,
            "email" to email.trim(),
            "displayName" to displayName.trim().ifBlank { email.substringBefore("@") },
            "accountType" to effectiveAccountType,
            "subscriptionTier" to subscriptionTier.name,
            "subscriptionStatus" to subscriptionStatus.name,
            "onboarded" to onboarded,
            "trainingGoal" to onboarding.trainingGoal.name,
            "equipmentLocation" to onboarding.equipmentLocation.name,
            "experienceLevel" to onboarding.experienceLevel.name,
            "daysPerWeek" to onboarding.daysPerWeek,
            "currentWeightKg" to onboarding.currentWeightKg.toDouble(),
            "targetWeightKg" to onboarding.targetWeightKg.toDouble(),
            "heightCm" to onboarding.heightCm,
            "age" to onboarding.age,
            "accentHex" to profilePrefs.accentHex,
            "themeMode" to profilePrefs.themeMode,
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }

        try {
            withContext(Dispatchers.IO) {
                firestore.collection("users").document(uid)
                    .set(payload, SetOptions.merge())
                    .await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.UPDATE, path)
        }
    }

    suspend fun saveWorkoutLog(uid: String, dayTitle: String, durationMinutes: Int, completedAtLabel: String) {
        val firestore = db ?: return
        val path = "users/$uid/workouts"
        val payload = mapOf<String, Any?>(
            "uid" to uid,
            "dayTitle" to dayTitle.take(120),
            "durationMinutes" to durationMinutes.coerceIn(0, 600),
            "completedAtLabel" to completedAtLabel,
            "createdAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        try {
            withContext(Dispatchers.IO) {
                firestore.collection("users").document(uid).collection("workouts")
                    .add(payload)
                    .await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.CREATE, path)
        }
    }

    suspend fun saveCheckIn(uid: String, checkIn: DailyCheckIn) {
        val firestore = db ?: return
        val path = "users/$uid/checkins"
        val payload = mapOf<String, Any?>(
            "uid" to uid,
            "dateLabel" to checkIn.date.take(40),
            "weightKg" to checkIn.weightKg.toDouble().coerceIn(20.0, 400.0),
            "waterGlasses" to checkIn.waterGlasses,
            "sleepHours" to checkIn.sleepHours.toDouble(),
            "energyLevel" to checkIn.energyLevel,
            "adheredToPlan" to checkIn.adheredToPlan,
            "createdAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        try {
            withContext(Dispatchers.IO) {
                firestore.collection("users").document(uid).collection("checkins")
                    .add(payload)
                    .await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.CREATE, path)
        }
    }

    suspend fun saveTrainerClient(uid: String, client: ClientProfile) {
        val firestore = db ?: return
        val path = "users/$uid/clients/${client.id}"
        val payload = mapOf<String, Any?>(
            "ownerUid" to uid,
            "name" to client.name.take(100),
            "studentCode" to client.studentCode.take(32),
            "goal" to client.goal,
            "currentWeightKg" to client.currentWeight.toDouble(),
            "targetWeightKg" to client.targetWeight.toDouble(),
            "adherencePercent" to client.adherencePercent,
            "createdAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        try {
            withContext(Dispatchers.IO) {
                firestore.collection("users").document(uid).collection("clients")
                    .document(client.id)
                    .set(payload, SetOptions.merge())
                    .await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.CREATE, path)
        }
    }

    fun observeTrainerClients(uid: String): Flow<List<FirestoreTrainerClient>> = callbackFlow {
        val firestore = db
        if (firestore == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val path = "users/$uid/clients"
        val registration = firestore.collection("users").document(uid)
            .collection("clients")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        handleFirestoreError(error, FirestoreOperationType.LIST, path)
                    } else {
                        Log.w(TAG, "Client listener warning for $path", error)
                    }
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(
                        FirestoreTrainerClient::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun deleteUserAccountDocument(uid: String) {
        val firestore = db ?: return
        val path = "users/$uid"
        try {
            withContext(Dispatchers.IO) {
                firestore.collection("users").document(uid).delete().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, path)
        }
    }
}
