package com.example.data

enum class AccountType {
    STUDENT,
    TRAINER,
    ADMIN
}

enum class TrainingGoal(val labelPt: String) {
    HYPERTROPHY("Hipertrofia"),
    FAT_LOSS("Perda de Peso / Definição"),
    CONDITIONING("Condicionamento / Resistência"),
    STRENGTH("Força Pura"),
    MOBILITY("Mobilidade e Saúde")
}

enum class WorkoutModality(val labelPt: String, val subtitlePt: String) {
    STRENGTH_GYM("Musculação", "Força, hipertrofia e carga progressiva"),
    HIIT("HIIT / Queima", "Intervalos intensos e gasto calórico alto"),
    CALISTHENICS("Calistenia", "Controlo corporal, barras e força relativa"),
    CROSS_TRAINING("Funcional / Cross", "Circuitos metabólicos e potência total"),
    GLUTES_CORE("Glúteos & Core", "Foco em cadeia posterior e abdómen"),
    PILATES_YOGA("Pilates & Yoga", "Postura, respiração e mobilidade profunda"),
    RUNNING_CARDIO("Corrida & Cardio", "Resistência aeróbica e reforço articular"),
    COMBAT_BOXING("Boxe & Agilidade", "Coordenação, velocidade e guarda")
}

enum class FoodCategory(val labelPt: String) {
    BREAKFAST("Pequeno-Almoço"),
    LUNCH_DINNER("Almoço & Jantar"),
    SNACKS("Snacks"),
    SMOOTHIES("Batidos & Shakes"),
    FRUITS("Frutas & Bowls"),
    PRE_POST_WORKOUT("Pré & Pós-Treino")
}

enum class EquipmentLocation(val labelPt: String) {
    FULL_GYM("Ginásio completo"),
    HOME_BODYWEIGHT("Casa (só peso corporal)"),
    DUMBBELLS_BANDS("Halteres / Elásticos"),
    OUTDOOR("Ar livre")
}

enum class ExperienceLevel(val labelPt: String) {
    BEGINNER("Iniciante"),
    INTERMEDIATE("Intermediário"),
    ADVANCED("Avançado")
}

enum class PositioningMode(val labelPt: String) {
    GUIDED("Guiado"),
    LOGBOOK("Avançado"),
    BOTH("Ambos")
}

enum class MuscleGroup(val labelPt: String) {
    LEGS("Pernas"),
    CORE("Core"),
    CHEST("Peito"),
    BACK("Costas"),
    SHOULDERS("Ombros"),
    ARMS("Braços"),
    CARDIO("Cardio"),
    MOBILITY("Mobilidade")
}

enum class ExerciseVisual {
    SQUAT,
    PLANK,
    FLOW
}

enum class SubscriptionTier {
    FREE,
    PRO,
    TRAINER
}

enum class SubscriptionStatus(val key: String, val labelPt: String) {
    TRIAL_ACTIVE("trial_active", "Teste grátis ativo"),
    PRO_ACTIVE("pro_active", "Pro ativo"),
    FREE_LIMITED("free_limited", "Acesso limitado"),
    FREE_EXPIRED("free_expired", "Teste expirado")
}

enum class PaywallMode {
    ENTRY_DAY0,
    DAY6_LOSS_AVERSION,
    EXPIRED_LOCK,
    WINBACK_50,
    MANAGE
}

data class FunnelSnapshot(
    val onboardingCompleted: Int = 0,
    val trialStarted: Int = 0,
    val firstWorkoutCompleted: Int = 0,
    val subscriptionConverted: Int = 0,
    val limitedAccessSelected: Int = 0
)

const val SYSTEM_ADMIN_EMAIL = "gugurai923@gmail.com"

enum class AppAccent(val code: String, val labelPt: String, val colorHex: Long, val onColorHex: Long) {
    ORANGE("#F97316", "Laranja Energia", 0xFFF97316, 0xFFFFFFFF),
    BLUE("#2563EB", "Azul Elétrico", 0xFF2563EB, 0xFFFFFFFF),
    PURPLE("#7C3AED", "Roxo Performance", 0xFF7C3AED, 0xFFFFFFFF),
    CORAL("#F43F5E", "Rosa Coral", 0xFFF43F5E, 0xFFFFFFFF),
    LIME("#CCFF00", "Verde-Lima", 0xFFCCFF00, 0xFF142000);

    companion object {
        fun fromCode(hex: String?): AppAccent =
            entries.firstOrNull { it.code.equals(hex, ignoreCase = true) } ?: ORANGE
    }
}

data class UserProfilePrefs(
    val themeMode: String = "light", // "dark" or "light"
    val accentHex: String = AppAccent.ORANGE.code,
    val photoPath: String? = null,
    val sex: String = "Outro",
    val dietaryRestrictions: String = "Nenhuma",
    val injuries: String = "Nenhuma",
    val commitmentDays: List<String> = listOf("MON", "WED", "FRI"),
    val commitmentTime: String = "18:00",
    val sharePhotosWithTrainer: Boolean = true,
    val shareWeightWithTrainer: Boolean = true,
    val dailyWorkoutDone: Boolean = false,
    val dailyDietDone: Boolean = false,
    val dailyWaterDone: Boolean = false,
    val parqCompleted: Boolean = false,
    val parqNeedsMedicalClearance: Boolean = false,
    val healthConnectLinked: Boolean = false,
    val showRankingOptIn: Boolean = false
)

enum class TrainingMethod(val labelPt: String) {
    NORMAL("Normal"),
    BI_SET("Bi-set"),
    DROP_SET("Drop-set"),
    REST_PAUSE("Rest-pause")
}

enum class PaymentStatus(val labelPt: String) {
    PAID("Pago"),
    PENDING("Pendente"),
    OVERDUE("Atrasado")
}

enum class TrainerAccountStatus(val labelPt: String) {
    ACTIVE("Ativo"),
    PENDING("Pendente"),
    SUSPENDED("Suspenso")
}

enum class RevenueModel(val labelPt: String, val descriptionPt: String) {
    HYBRID("Híbrido", "Alunos sem treinador pagam plano Pro; Personal Trainers pagam por alunos geridos."),
    B2B2C("B2B2C (Personal)", "O Personal Trainer subscreve o plano e o app é gratuito para os seus alunos."),
    B2C("B2C (Aluno)", "Foco em planos prontos vendidos diretamente ao aluno final.")
}

data class OnboardingState(
    val userName: String = "",
    val accountType: AccountType = AccountType.STUDENT,
    val studentCode: String = "ALU-4821",
    val trainerCode: String = "PT-9034",
    val linkedTrainerCode: String = "",
    val trainingGoal: TrainingGoal = TrainingGoal.FAT_LOSS,
    val goal: String = "Perda de Peso / Definição",
    val niche: String = "Perda de Peso • 4x/semana",
    val equipmentLocation: EquipmentLocation = EquipmentLocation.HOME_BODYWEIGHT,
    val equipment: String = "Casa (só peso corporal)",
    val experienceLevel: ExperienceLevel = ExperienceLevel.BEGINNER,
    val level: String = "Iniciante",
    val daysPerWeek: Int = 4,
    val positioningMode: PositioningMode = PositioningMode.BOTH,
    val currentWeightKg: Float = 72f,
    val targetWeightKg: Float = 64f,
    val heightCm: Int = 170,
    val age: Int = 34,
    val limitations: String = "Nenhuma",
    val availableTimeMinutes: Int = 30,
    val selectedPeriodizationWeek: Int = 1,
    val programWeeks: Int = 12,
    val modality: WorkoutModality = WorkoutModality.STRENGTH_GYM,
    val selectedPlanId: String = "plan_custom"
)

data class WorkoutPlanPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val modality: WorkoutModality,
    val goal: TrainingGoal,
    val recommendedDays: Int,
    val durationMinutes: Int,
    val level: ExperienceLevel,
    val equipmentHint: EquipmentLocation,
    val tags: List<String> = emptyList()
)

data class ExerciseItem(
    val id: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val description: String,
    val cues: List<String> = listOf("Core firme", "Postura alinhada", "Respire devagar"),
    val commonError: String = "Evitar balançar o tronco ou perder o controlo na descida.",
    val tempoSeconds: Int = 40,
    val visual: ExerciseVisual = ExerciseVisual.FLOW,
    val videoSearchQuery: String = "",
    val swapIds: List<String> = emptyList(),
    val equipmentHint: EquipmentLocation = EquipmentLocation.HOME_BODYWEIGHT,
    val suggestedWeightKg: Float = 0f,
    val cadence: String = "3-1-2",
    val method: TrainingMethod = TrainingMethod.NORMAL,
    val customVideoUri: String? = null,
    val modality: WorkoutModality = WorkoutModality.STRENGTH_GYM
)

data class WorkoutDay(
    val dayNumber: Int,
    val title: String,
    val focusArea: String,
    val durationMinutes: Int,
    val exercises: List<ExerciseItem>
)

data class MealItem(
    val id: String,
    val mealType: String,
    val title: String,
    val calories: Int,
    val proteinGrams: Int = 24,
    val carbsGrams: Int = 35,
    val fatGrams: Int = 12,
    val prepMinutes: Int = 10,
    val ingredients: List<String>,
    val instructions: String,
    val isCompleted: Boolean = false,
    val category: FoodCategory = FoodCategory.LUNCH_DINNER,
    val tags: List<String> = emptyList()
)

data class FoodSuggestionItem(
    val name: String,
    val portion: String,
    val benefit: String,
    val timing: String
)

data class FoodSuggestionGroup(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<FoodSuggestionItem>
)

data class MacroTarget(
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val waterLiters: Float
)

data class DailyCheckIn(
    val date: String,
    val weightKg: Float,
    val waterGlasses: Int,
    val sleepHours: Float,
    val energyLevel: Int,
    val adheredToPlan: Boolean
)

data class ReminderItem(
    val id: String,
    val title: String,
    val time: String,
    val enabled: Boolean
)

data class BodyMeasurement(
    val id: Long = 0,
    val date: String,
    val weightKg: Float,
    val waistCm: Float,
    val chestCm: Float,
    val armCm: Float,
    val hipCm: Float,
    val thighCm: Float
)

data class ProgressPhoto(
    val id: Long = 0,
    val label: String,
    val filePath: String,
    val date: String
)

data class PersonalRecord(
    val exerciseName: String,
    val muscleGroup: MuscleGroup,
    val bestWeightKg: Float,
    val bestReps: Int,
    val estimated1RmKg: Float
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val progressText: String
)

data class ClientProfile(
    val id: String,
    val name: String,
    val studentCode: String,
    val goal: String,
    val currentWeight: Float,
    val targetWeight: Float = 65f,
    val adherencePercent: Int,
    val streakDays: Int,
    val planType: String = "Pro ($17.99)",
    val lastCheckInDate: String = "Hoje",
    val trainerNotes: String = "",
    val paymentStatus: PaymentStatus = PaymentStatus.PAID,
    val daysSinceLastWorkout: Int = 0,
    val planExpiresLabel: String = "24 Jan 2027",
    val monthlyFeeUsd: Double = 49.0
)

data class TrainerAccountSummary(
    val id: String,
    val name: String,
    val trainerCode: String,
    val activeStudents: Int,
    val planLabel: String,
    val credentialCode: String,
    val status: TrainerAccountStatus
)

data class PlanLimitsConfig(
    val freeTrainerMaxStudents: Int = 3,
    val proTrainerMaxStudents: Int = 50,
    val studioUnlimited: Boolean = true,
    val revenueModel: RevenueModel = RevenueModel.HYBRID
)

data class OfficialProgram(
    val id: String,
    val title: String,
    val goalLabel: String,
    val weeks: Int,
    val daysPerWeek: Int
)

data class BillingTransaction(
    val id: String,
    val customerName: String,
    val planName: String,
    val amountUsd: Double,
    val date: String,
    val status: String = "Pago"
)

data class BmiResult(
    val value: Float,
    val categoryPt: String
) {
    companion object {
        fun calculate(weightKg: Float, heightCm: Int): BmiResult {
            val h = (heightCm.coerceAtLeast(100)) / 100f
            val bmi = weightKg / (h * h)
            val category = when {
                bmi < 18.5f -> "Abaixo do peso"
                bmi < 25f -> "Peso saudável"
                bmi < 30f -> "Excesso de peso"
                else -> "Obesidade"
            }
            return BmiResult(bmi, category)
        }
    }
}

enum class OutdoorActivityType(val labelPt: String, val metValue: Float) {
    RUN("Corrida", 9.8f),
    WALK("Caminhada", 3.8f),
    HIKE("Caminhada Rápida", 5.2f),
    TRAIL("Trilho / Montanha", 7.5f),
    CYCLING("Ciclismo", 7.5f)
}

data class TrackPoint(
    val lat: Double,
    val lng: Double,
    val altitudeM: Double = 0.0,
    val timestampMs: Long = 0L,
    val speedMps: Float = 0f
)

data class OutdoorSession(
    val id: Long = 0L,
    val activityType: OutdoorActivityType,
    val title: String,
    val distanceMeters: Float,
    val durationSeconds: Int,
    val avgPaceSecPerKm: Int,
    val elevationGainM: Float,
    val calories: Int,
    val dateLabel: String,
    val points: List<TrackPoint>,
    val timestampMs: Long = System.currentTimeMillis()
) {
    val distanceKm: Float get() = distanceMeters / 1000f

    fun formattedDuration(): String {
        val h = durationSeconds / 3600
        val m = (durationSeconds % 3600) / 60
        val s = durationSeconds % 60
        return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
    }

    fun formattedPace(): String {
        if (avgPaceSecPerKm <= 0 || distanceMeters < 50f) return "--'--\""
        val min = avgPaceSecPerKm / 60
        val sec = avgPaceSecPerKm % 60
        return String.format("%d'%02d\"/km", min, sec)
    }

    companion object {
        fun serializePoints(points: List<TrackPoint>): String =
            points.joinToString(";") { p ->
                "${p.lat},${p.lng},${p.altitudeM},${p.timestampMs},${p.speedMps}"
            }

        fun deserializePoints(raw: String): List<TrackPoint> =
            raw.split(";")
                .mapNotNull { token ->
                    val parts = token.split(",")
                    if (parts.size < 2) return@mapNotNull null
                    val lat = parts[0].toDoubleOrNull() ?: return@mapNotNull null
                    val lng = parts[1].toDoubleOrNull() ?: return@mapNotNull null
                    val alt = parts.getOrNull(2)?.toDoubleOrNull() ?: 0.0
                    val ts = parts.getOrNull(3)?.toLongOrNull() ?: 0L
                    val spd = parts.getOrNull(4)?.toFloatOrNull() ?: 0f
                    TrackPoint(lat, lng, alt, ts, spd)
                }
    }
}

