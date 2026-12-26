package com.example.data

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "set_logs")
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val exerciseName: String,
    val muscleGroup: String,
    val weightKg: Float,
    val reps: Int,
    val volumeKg: Float,
    val workoutDayNumber: Int,
    val timestampMs: Long
)

@Entity(tableName = "workout_history")
data class WorkoutHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayNumber: Int,
    val title: String,
    val totalVolumeKg: Float,
    val totalSets: Int,
    val durationMinutes: Int,
    val fatigueRating: Int,
    val dateLabel: String,
    val timestampMs: Long
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateLabel: String,
    val weightKg: Float,
    val waistCm: Float,
    val chestCm: Float,
    val armCm: Float,
    val hipCm: Float,
    val thighCm: Float,
    val timestampMs: Long
)

@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val filePath: String,
    val dateLabel: String,
    val timestampMs: Long
)

@Entity(tableName = "check_ins")
data class CheckInEntity(
    @PrimaryKey val dateLabel: String,
    val weightKg: Float,
    val waterGlasses: Int,
    val sleepHours: Float,
    val energyLevel: Int,
    val adheredToPlan: Boolean,
    val timestampMs: Long
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val action: String,
    val detail: String,
    val dateTimeLabel: String,
    val timestampMs: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipientRole: String, // "STUDENT", "TRAINER", "ADMIN", "ALL"
    val title: String,
    val message: String,
    val category: String, // "WORKOUT", "PAIN", "CHAT", "PAYMENT", "SYSTEM"
    val isRead: Boolean = false,
    val dateTimeLabel: String,
    val timestampMs: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadId: String = "default_student_trainer",
    val senderRole: String, // "STUDENT" or "TRAINER"
    val senderName: String,
    val text: String,
    val videoUri: String? = null,
    val dateTimeLabel: String,
    val timestampMs: Long
)

@Entity(tableName = "workout_templates")
data class WorkoutTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val goalLabel: String,
    val methodLabel: String,
    val cadence: String,
    val exercisesSummary: String,
    val setsCount: Int,
    val repsTarget: String,
    val restSeconds: Int,
    val suggestedWeightKg: Float,
    val customVideoUri: String? = null,
    val timestampMs: Long
)

@Entity(tableName = "anamnesis")
data class AnamnesisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientName: String,
    val medicalRestrictions: String,
    val injuries: String,
    val bodyFatPercent: Float,
    val skinfoldNotes: String,
    val perimeterNotes: String,
    val submittedByRole: String,
    val dateLabel: String,
    val timestampMs: Long
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorRole: String,
    val subject: String,
    val description: String,
    val status: String, // "OPEN" or "RESOLVED"
    val dateLabel: String,
    val timestampMs: Long
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val discountPercent: Int,
    val active: Boolean = true,
    val usesCount: Int = 0
)

@Entity(tableName = "official_exercises")
data class OfficialExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val primaryMuscle: String,
    val secondaryMuscle: String,
    val equipment: String,
    val videoUrl: String,
    val cues: String
)

@Dao
interface LeanCoachDao {
    @Insert
    suspend fun insertSetLog(log: SetLogEntity)

    @Query("SELECT * FROM set_logs ORDER BY timestampMs DESC")
    fun observeAllSetLogs(): Flow<List<SetLogEntity>>

    @Insert
    suspend fun insertWorkoutHistory(history: WorkoutHistoryEntity)

    @Query("SELECT * FROM workout_history ORDER BY timestampMs DESC")
    fun observeWorkoutHistory(): Flow<List<WorkoutHistoryEntity>>

    @Insert
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity)

    @Query("SELECT * FROM body_measurements ORDER BY timestampMs DESC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert
    suspend fun insertProgressPhoto(photo: ProgressPhotoEntity)

    @Query("SELECT * FROM progress_photos ORDER BY timestampMs DESC")
    fun observeProgressPhotos(): Flow<List<ProgressPhotoEntity>>

    @Query("DELETE FROM progress_photos WHERE label = :label")
    suspend fun deletePhotosByLabel(label: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckIn(checkIn: CheckInEntity)

    @Query("SELECT * FROM check_ins ORDER BY timestampMs DESC")
    fun observeCheckIns(): Flow<List<CheckInEntity>>

    @Insert
    suspend fun insertActivityLog(log: ActivityLogEntity)

    @Query("SELECT * FROM activity_logs ORDER BY timestampMs DESC LIMIT 200")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    // Notifications
    @Insert
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("SELECT * FROM notifications ORDER BY timestampMs DESC LIMIT 120")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun countNotifications(): Int

    // Chat
    @Insert
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("SELECT * FROM chat_messages ORDER BY timestampMs ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun countChatMessages(): Int

    // Templates
    @Insert
    suspend fun insertTemplate(template: WorkoutTemplateEntity)

    @Query("SELECT * FROM workout_templates ORDER BY timestampMs DESC")
    fun observeTemplates(): Flow<List<WorkoutTemplateEntity>>

    @Query("SELECT COUNT(*) FROM workout_templates")
    suspend fun countTemplates(): Int

    // Anamnesis
    @Insert
    suspend fun insertAnamnesis(item: AnamnesisEntity)

    @Query("SELECT * FROM anamnesis ORDER BY timestampMs DESC")
    fun observeAnamnesis(): Flow<List<AnamnesisEntity>>

    @Query("SELECT COUNT(*) FROM anamnesis")
    suspend fun countAnamnesis(): Int

    // Support Tickets
    @Insert
    suspend fun insertTicket(ticket: SupportTicketEntity)

    @Query("SELECT * FROM support_tickets ORDER BY timestampMs DESC")
    fun observeTickets(): Flow<List<SupportTicketEntity>>

    @Query("UPDATE support_tickets SET status = :status WHERE id = :id")
    suspend fun updateTicketStatus(id: Long, status: String)

    @Query("SELECT COUNT(*) FROM support_tickets")
    suspend fun countTickets(): Int

    // Coupons
    @Insert
    suspend fun insertCoupon(coupon: CouponEntity)

    @Query("SELECT * FROM coupons ORDER BY id DESC")
    fun observeCoupons(): Flow<List<CouponEntity>>

    @Query("UPDATE coupons SET active = :active WHERE id = :id")
    suspend fun setCouponActive(id: Long, active: Boolean)

    @Query("SELECT COUNT(*) FROM coupons")
    suspend fun countCoupons(): Int

    // Official Exercises
    @Insert
    suspend fun insertOfficialExercise(exercise: OfficialExerciseEntity)

    @Query("SELECT * FROM official_exercises ORDER BY id DESC")
    fun observeOfficialExercises(): Flow<List<OfficialExerciseEntity>>

    @Query("DELETE FROM official_exercises WHERE id = :id")
    suspend fun deleteOfficialExercise(id: Long)

    @Query("SELECT COUNT(*) FROM official_exercises")
    suspend fun countOfficialExercises(): Int

    @Query("SELECT COUNT(*) FROM workout_history")
    suspend fun countWorkouts(): Int

    @Query("SELECT COUNT(*) FROM check_ins")
    suspend fun countCheckIns(): Int
}

@Database(
    entities = [
        SetLogEntity::class,
        WorkoutHistoryEntity::class,
        BodyMeasurementEntity::class,
        ProgressPhotoEntity::class,
        CheckInEntity::class,
        ActivityLogEntity::class,
        NotificationEntity::class,
        ChatMessageEntity::class,
        WorkoutTemplateEntity::class,
        AnamnesisEntity::class,
        SupportTicketEntity::class,
        CouponEntity::class,
        OfficialExerciseEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LeanCoachDatabase : RoomDatabase() {
    abstract fun dao(): LeanCoachDao

    companion object {
        @Volatile
        private var INSTANCE: LeanCoachDatabase? = null

        fun getInstance(context: Context): LeanCoachDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LeanCoachDatabase::class.java,
                    "leancoach_offline.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
    }
}
