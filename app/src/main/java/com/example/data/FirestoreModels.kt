package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class FirestoreUserAccount(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val accountType: String = "STUDENT",
    val subscriptionTier: String = "FREE",
    val subscriptionStatus: String = "TRIAL_ACTIVE",
    val onboarded: Boolean = false,
    val trainingGoal: String = "FAT_LOSS",
    val equipmentLocation: String = "HOME_BODYWEIGHT",
    val experienceLevel: String = "BEGINNER",
    val daysPerWeek: Int = 4,
    val currentWeightKg: Double = 72.0,
    val targetWeightKg: Double = 64.0,
    val heightCm: Int = 170,
    val age: Int = 34,
    val accentHex: String = AppAccent.ORANGE.code,
    val themeMode: String = "light",
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreWorkoutLog(
    @DocumentId val id: String = "",
    val uid: String = "",
    val dayTitle: String = "",
    val durationMinutes: Int = 0,
    val completedAtLabel: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCheckIn(
    @DocumentId val id: String = "",
    val uid: String = "",
    val dateLabel: String = "",
    val weightKg: Double = 0.0,
    val waterGlasses: Int = 0,
    val sleepHours: Double = 7.0,
    val energyLevel: Int = 3,
    val adheredToPlan: Boolean = true,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreTrainerClient(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val name: String = "",
    val studentCode: String = "",
    val goal: String = "",
    val currentWeightKg: Double = 70.0,
    val targetWeightKg: Double = 65.0,
    val adherencePercent: Int = 100,
    val createdAt: Timestamp? = null
)
