package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.GoogleAuthHelper
import com.example.data.AccountType
import com.example.data.AchievementBadge
import com.example.data.ActivityLogEntity
import com.example.data.AnamnesisEntity
import com.example.data.AppAccent
import com.example.data.BillingTransaction
import com.example.data.BillingTransactionEntity
import com.example.data.BmiResult
import com.example.data.BodyMeasurement
import com.example.data.BodyMeasurementEntity
import com.example.data.CheckInEntity
import com.example.data.ClientEntity
import com.example.data.ClientProfile
import com.example.data.CouponEntity
import com.example.data.DailyCheckIn
import com.example.data.EquipmentLocation
import com.example.data.ExerciseCatalog
import com.example.data.ExerciseItem
import com.example.data.ExperienceLevel
import com.example.data.FirestoreRepository
import com.example.data.FunnelSnapshot
import com.example.data.LeanCoachDatabase
import com.example.data.LeanCoachSeeds
import com.example.data.MacroTarget
import com.example.data.MealItem
import com.example.data.MuscleGroup
import com.example.data.NotificationEntity
import com.example.data.NutritionCatalog
import com.example.data.OfficialExerciseEntity
import com.example.data.OfficialProgram
import com.example.data.OfficialProgramEntity
import com.example.data.OnboardingState
import com.example.data.OutdoorActivityType
import com.example.data.OutdoorSession
import com.example.data.OutdoorSessionEntity
import com.example.data.PaymentStatus
import com.example.data.PaywallMode
import com.example.data.PersonalRecord
import com.example.data.PlanLimitsConfig
import com.example.data.PositioningMode
import com.example.data.ProgressPhoto
import com.example.data.ProgressPhotoEntity
import com.example.data.ReminderItem
import com.example.data.RevenueModel
import com.example.data.SYSTEM_ADMIN_EMAIL
import com.example.data.SetLogEntity
import com.example.data.StripeCheckoutLaunchResult
import com.example.data.StripeCheckoutRepository
import com.example.data.StripeVerificationResult
import com.example.data.SubscriptionStatus
import com.example.data.SubscriptionTier
import com.example.data.SupportTicketEntity
import com.example.data.TrackPoint
import com.example.data.TrainerAccountStatus
import com.example.data.TrainerAccountSummary
import com.example.data.TrainerEntity
import com.example.data.TrainingGoal
import com.example.data.TrainingMethod
import com.example.data.UserProfilePrefs
import com.example.data.WorkoutDay
import com.example.data.WorkoutHistoryEntity
import com.example.data.WorkoutModality
import com.example.data.WorkoutPlanPreset
import com.example.data.WorkoutProgramCatalog
import com.example.data.WorkoutTemplateEntity
import com.example.i18n.AppLanguage
import com.example.util.NotificationHelper
import com.example.util.Track3DProjector
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "LeanCoachVM"
private const val PREFS_NAME = "leancoach_prefs"
private const val KEY_ONBOARDED = "onboarded"
private const val KEY_OFFLINE_WEEK = "offline_week_cached"
private const val KEY_SESSION_VERIFIED = "session_verified_v2"
private const val KEY_REVIEWER_VERIFIED = "reviewer_session_verified"
private const val KEY_FIREBASE_UID = "firebase_uid"
private const val KEY_DEMO_DATA_PRESENT = "reviewer_demo_seeded"
private const val KEY_PENDING_STRIPE_SESSION = "pending_stripe_session_id"
private const val KEY_PENDING_STRIPE_PLAN = "pending_stripe_plan"
private const val KEY_PENDING_STRIPE_ANNUAL = "pending_stripe_annual"
private const val REVIEW_TEST_EMAIL = "usuario@email.com"
private const val PASSWORD_SALT = "LeanCoachReviewV1:"
private const val REVIEW_PASS_SHA256 = "665646371b8164d6e119ac51d14037a2e00906046f6d434e643b13098b05a403"

enum class AppScreen {
    AUTH_GATE,
    ONBOARDING,
    GENERATING_PLAN,
    DASHBOARD,
    WORKOUT_PLAYER,
    OUTDOOR_TRACKER,
    MEAL_PLAN,
    PROGRESS,
    PROFILE,
    NOTIFICATIONS,
    SUBSCRIPTION,
    ADMIN_DASHBOARD
}

data class LiveOutdoorTrackingState(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val activityType: OutdoorActivityType = OutdoorActivityType.RUN,
    val points: List<TrackPoint> = emptyList(),
    val distanceMeters: Float = 0f,
    val elapsedSeconds: Int = 0,
    val elevationGainM: Float = 0f,
    val currentSpeedKmh: Float = 0f,
    val hasGpsSignal: Boolean = false,
    val lastAltitudeM: Double? = null
)

data class StripeUiState(
    val isLoading: Boolean = false,
    val isConfigured: Boolean = false,
    val hasPublishableKey: Boolean = false,
    val launchUrl: String? = null,
    val pendingSessionId: String? = null,
    val pendingPlanKey: String = "pro",
    val pendingAnnual: Boolean = true,
    val statusMessage: String? = null
)

class LeanCoachViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val db = LeanCoachDatabase.getInstance(application)
    private val dao = db.dao()
    private val firestoreRepo = FirestoreRepository(application)
    private val stripeRepo = StripeCheckoutRepository()
    private var firestoreClientsJob: Job? = null

    private val _language = MutableStateFlow(AppLanguage.fromCode(prefs.getString("app_lang", "pt")))
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val initialVerifiedEmail: String? = run {
        val savedEmail = prefs.getString("user_email", null)
        val verified = prefs.getBoolean(KEY_SESSION_VERIFIED, false)
        if (!savedEmail.isNullOrBlank() && verified) {
            savedEmail.trim()
        } else {
            if (!savedEmail.isNullOrBlank()) {
                prefs.edit().remove("user_email").remove(KEY_SESSION_VERIFIED).apply()
            }
            null
        }
    }

    private val initialUid: String? = prefs.getString(KEY_FIREBASE_UID, null)?.takeIf { it.isNotBlank() }

    private val _currentUserUid = MutableStateFlow(initialUid)
    val currentUserUid: StateFlow<String?> = _currentUserUid.asStateFlow()

    private val _currentScreen = MutableStateFlow(
        when {
            initialVerifiedEmail.isNullOrBlank() -> AppScreen.AUTH_GATE
            prefs.getBoolean(KEY_ONBOARDED, false) -> {
                val acc = runCatching { AccountType.valueOf(prefs.getString("account_type", "STUDENT") ?: "STUDENT") }
                    .getOrDefault(AccountType.STUDENT)
                if (acc == AccountType.TRAINER) AppScreen.ADMIN_DASHBOARD else AppScreen.DASHBOARD
            }
            else -> AppScreen.ONBOARDING
        }
    )
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _onboardingState = MutableStateFlow(loadOnboardingFromPrefs())
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    private val _planBannerMessage = MutableStateFlow<String?>(null)
    val planBannerMessage: StateFlow<String?> = _planBannerMessage.asStateFlow()

    private val _offlineWeekCached = MutableStateFlow(prefs.getBoolean(KEY_OFFLINE_WEEK, false))
    val offlineWeekCached: StateFlow<Boolean> = _offlineWeekCached.asStateFlow()

    // Account & Auth (gugurai923@gmail.com + Google Play reviewer credentials)
    private val _userEmail = MutableStateFlow(initialVerifiedEmail)
    val userEmail: StateFlow<String?> = _userEmail.asStateFlow()
    private val _isLoggedIn = MutableStateFlow(!initialVerifiedEmail.isNullOrBlank())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    private val _isSystemAdmin = MutableStateFlow(
        checkIsSystemAdmin(initialVerifiedEmail) ||
            (initialVerifiedEmail?.equals(REVIEW_TEST_EMAIL, ignoreCase = true) == true &&
                prefs.getBoolean(KEY_REVIEWER_VERIFIED, false))
    )
    val isSystemAdmin: StateFlow<Boolean> = _isSystemAdmin.asStateFlow()

    // Profile, Theme & Commitments (default accent = ORANGE, not green)
    private val _profilePrefs = MutableStateFlow(loadProfilePrefs())
    val profilePrefs: StateFlow<UserProfilePrefs> = _profilePrefs.asStateFlow()

    private val _latestPrBanner = MutableStateFlow<String?>(null)
    val latestPrBanner: StateFlow<String?> = _latestPrBanner.asStateFlow()

    // Stripe Checkout UI State (persisted pending session survives external browser switch)
    private val _stripeUiState = MutableStateFlow(
        StripeUiState(
            isConfigured = stripeRepo.isPaymentReady(),
            hasPublishableKey = stripeRepo.hasValidPublishableKey(),
            pendingSessionId = prefs.getString(KEY_PENDING_STRIPE_SESSION, null)?.takeIf { it.isNotBlank() },
            pendingPlanKey = prefs.getString(KEY_PENDING_STRIPE_PLAN, "pro") ?: "pro",
            pendingAnnual = prefs.getBoolean(KEY_PENDING_STRIPE_ANNUAL, true)
        )
    )
    val stripeUiState: StateFlow<StripeUiState> = _stripeUiState.asStateFlow()

    // Trial & Subscription Lifecycle (Day 0 -> Day 10 funnel)
    private val _createdAtMs = MutableStateFlow(ensureCreatedAtMs())
    private val _simulatedDayOverride = MutableStateFlow(-1)
    private val _trialDayNumber = MutableStateFlow(computeTrialDayNumber())
    val trialDayNumber: StateFlow<Int> = _trialDayNumber.asStateFlow()
    private val _trialDaysRemaining = MutableStateFlow(computeTrialDaysRemaining())
    val trialDaysRemaining: StateFlow<Int> = _trialDaysRemaining.asStateFlow()
    private val _subscriptionTier = MutableStateFlow(
        runCatching { SubscriptionTier.valueOf(prefs.getString("sub_tier", "FREE") ?: "FREE") }.getOrDefault(SubscriptionTier.FREE)
    )
    val subscriptionTier: StateFlow<SubscriptionTier> = _subscriptionTier.asStateFlow()
    private val _subscriptionStatus = MutableStateFlow(loadSubscriptionStatus())
    val subscriptionStatus: StateFlow<SubscriptionStatus> = _subscriptionStatus.asStateFlow()
    private val _paywallMode = MutableStateFlow(PaywallMode.MANAGE)
    val paywallMode: StateFlow<PaywallMode> = _paywallMode.asStateFlow()
    private val _showDay6Modal = MutableStateFlow(false)
    val showDay6Modal: StateFlow<Boolean> = _showDay6Modal.asStateFlow()
    private val _totalVolumeLiftedKg = MutableStateFlow(0f)
    val totalVolumeLiftedKg: StateFlow<Float> = _totalVolumeLiftedKg.asStateFlow()
    private val _funnelSnapshot = MutableStateFlow(loadFunnelSnapshot())
    val funnelSnapshot: StateFlow<FunnelSnapshot> = _funnelSnapshot.asStateFlow()
    val isSubscribed: Boolean get() = _subscriptionTier.value != SubscriptionTier.FREE

    // Workouts, Meals & Outdoor GPS
    private val _workouts = MutableStateFlow(ExerciseCatalog.generateProgram(_onboardingState.value))
    val workouts: StateFlow<List<WorkoutDay>> = _workouts.asStateFlow()
    private val _selectedWorkoutIndex = MutableStateFlow(0)
    val selectedWorkoutIndex: StateFlow<Int> = _selectedWorkoutIndex.asStateFlow()
    private val _meals = MutableStateFlow(NutritionCatalog.dailyPlanForGoal(_onboardingState.value.trainingGoal))
    val meals: StateFlow<List<MealItem>> = _meals.asStateFlow()
    private val _macroTarget = MutableStateFlow(ExerciseCatalog.calculateMacros(_onboardingState.value))
    val macroTarget: StateFlow<MacroTarget> = _macroTarget.asStateFlow()
    private val _reminders = MutableStateFlow(LeanCoachSeeds.defaultReminders())
    val reminders: StateFlow<List<ReminderItem>> = _reminders.asStateFlow()
    private val _outdoorSessions = MutableStateFlow<List<OutdoorSession>>(emptyList())
    val outdoorSessions: StateFlow<List<OutdoorSession>> = _outdoorSessions.asStateFlow()
    private val _liveOutdoor = MutableStateFlow(LiveOutdoorTrackingState())
    val liveOutdoor: StateFlow<LiveOutdoorTrackingState> = _liveOutdoor.asStateFlow()

    // Room-persisted streams (clean empty start for all real accounts)
    private val _setLogs = MutableStateFlow<List<SetLogEntity>>(emptyList())
    val setLogs: StateFlow<List<SetLogEntity>> = _setLogs.asStateFlow()
    private val _workoutHistory = MutableStateFlow<List<WorkoutHistoryEntity>>(emptyList())
    val workoutHistory: StateFlow<List<WorkoutHistoryEntity>> = _workoutHistory.asStateFlow()
    private val _checkIns = MutableStateFlow<List<DailyCheckIn>>(emptyList())
    val checkIns: StateFlow<List<DailyCheckIn>> = _checkIns.asStateFlow()
    private val _measurements = MutableStateFlow<List<BodyMeasurement>>(emptyList())
    val measurements: StateFlow<List<BodyMeasurement>> = _measurements.asStateFlow()
    private val _progressPhotos = MutableStateFlow<List<ProgressPhoto>>(emptyList())
    val progressPhotos: StateFlow<List<ProgressPhoto>> = _progressPhotos.asStateFlow()
    private val _activityLogs = MutableStateFlow<List<ActivityLogEntity>>(emptyList())
    val activityLogs: StateFlow<List<ActivityLogEntity>> = _activityLogs.asStateFlow()
    private val _notifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
    val notifications: StateFlow<List<NotificationEntity>> = _notifications.asStateFlow()
    private val _unreadNotificationCount = MutableStateFlow(0)
    val unreadNotificationCount: StateFlow<Int> = _unreadNotificationCount.asStateFlow()
    private val _templates = MutableStateFlow<List<WorkoutTemplateEntity>>(emptyList())
    val templates: StateFlow<List<WorkoutTemplateEntity>> = _templates.asStateFlow()
    private val _anamnesisList = MutableStateFlow<List<AnamnesisEntity>>(emptyList())
    val anamnesisList: StateFlow<List<AnamnesisEntity>> = _anamnesisList.asStateFlow()
    private val _tickets = MutableStateFlow<List<SupportTicketEntity>>(emptyList())
    val tickets: StateFlow<List<SupportTicketEntity>> = _tickets.asStateFlow()
    private val _coupons = MutableStateFlow<List<CouponEntity>>(emptyList())
    val coupons: StateFlow<List<CouponEntity>> = _coupons.asStateFlow()
    private val _officialExercises = MutableStateFlow<List<OfficialExerciseEntity>>(emptyList())
    val officialExercises: StateFlow<List<OfficialExerciseEntity>> = _officialExercises.asStateFlow()

    // Persisted Trainer & Admin collections (EMPTY for real accounts, populated strictly by user creation or reviewer account)
    private val _clients = MutableStateFlow<List<ClientProfile>>(emptyList())
    val clients: StateFlow<List<ClientProfile>> = _clients.asStateFlow()
    private val _billingTransactions = MutableStateFlow<List<BillingTransaction>>(emptyList())
    val billingTransactions: StateFlow<List<BillingTransaction>> = _billingTransactions.asStateFlow()
    private val _trainers = MutableStateFlow<List<TrainerAccountSummary>>(emptyList())
    val trainers: StateFlow<List<TrainerAccountSummary>> = _trainers.asStateFlow()
    private val _officialPrograms = MutableStateFlow<List<OfficialProgram>>(emptyList())
    val officialPrograms: StateFlow<List<OfficialProgram>> = _officialPrograms.asStateFlow()
    private val _planLimits = MutableStateFlow(PlanLimitsConfig())
    val planLimits: StateFlow<PlanLimitsConfig> = _planLimits.asStateFlow()

    // Derived analytics
    private val _volumeByMuscle = MutableStateFlow<Map<MuscleGroup, Float>>(emptyMap())
    val volumeByMuscle: StateFlow<Map<MuscleGroup, Float>> = _volumeByMuscle.asStateFlow()
    private val _personalRecords = MutableStateFlow<List<PersonalRecord>>(emptyList())
    val personalRecords: StateFlow<List<PersonalRecord>> = _personalRecords.asStateFlow()
    private val _achievements = MutableStateFlow<List<AchievementBadge>>(emptyList())
    val achievements: StateFlow<List<AchievementBadge>> = _achievements.asStateFlow()
    private val _completedDaysSet = MutableStateFlow<Set<Int>>(emptySet())
    val completedDaysSet: StateFlow<Set<Int>> = _completedDaysSet.asStateFlow()

    val currentBmi: BmiResult
        get() {
            val weight = _checkIns.value.firstOrNull()?.weightKg ?: _onboardingState.value.currentWeightKg
            return BmiResult.calculate(weight, _onboardingState.value.heightCm)
        }

    init {
        NotificationHelper.ensureChannel(application)
        observeRoomStreams()
        if (isReviewerSessionActive()) {
            seedReviewerDemoDataIfNeeded()
        } else {
            clearReviewerDemoDataIfPresent()
        }
        initialUid?.let { uid -> startFirestoreClientSync(uid) }
        evaluateTrialLifecycleNotifications()
    }

    private fun isReviewerSessionActive(): Boolean =
        _userEmail.value?.equals(REVIEW_TEST_EMAIL, ignoreCase = true) == true &&
            prefs.getBoolean(KEY_REVIEWER_VERIFIED, false)

    private fun ensureCreatedAtMs(): Long {
        var created = prefs.getLong("created_at_ms", 0L)
        if (created == 0L) {
            created = prefs.getLong("trial_start_ms", 0L).takeIf { it > 0L } ?: System.currentTimeMillis()
            prefs.edit().putLong("created_at_ms", created).putLong("trial_start_ms", created).apply()
        }
        return created
    }

    private fun computeTrialDayNumber(): Int {
        val override = prefs.getInt("sim_day_override", -1)
        if (override >= 0) return override
        val created = ensureCreatedAtMs()
        return TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - created).toInt().coerceAtLeast(0)
    }

    private fun computeTrialDaysRemaining(): Int = (7 - computeTrialDayNumber()).coerceIn(0, 7)

    private fun loadSubscriptionStatus(): SubscriptionStatus {
        val saved = prefs.getString("sub_status", null)
        val tier = runCatching { SubscriptionTier.valueOf(prefs.getString("sub_tier", "FREE") ?: "FREE") }.getOrDefault(SubscriptionTier.FREE)
        if (tier != SubscriptionTier.FREE) return SubscriptionStatus.PRO_ACTIVE
        val day = computeTrialDayNumber()
        return when {
            saved == SubscriptionStatus.PRO_ACTIVE.key -> SubscriptionStatus.PRO_ACTIVE
            saved == SubscriptionStatus.FREE_LIMITED.key && day < 7 -> SubscriptionStatus.FREE_LIMITED
            day >= 7 && saved != SubscriptionStatus.PRO_ACTIVE.key -> SubscriptionStatus.FREE_EXPIRED
            saved == SubscriptionStatus.TRIAL_ACTIVE.key -> SubscriptionStatus.TRIAL_ACTIVE
            else -> SubscriptionStatus.TRIAL_ACTIVE
        }
    }

    private fun loadFunnelSnapshot(): FunnelSnapshot = FunnelSnapshot(
        onboardingCompleted = prefs.getInt("funnel_onboarding", 0),
        trialStarted = prefs.getInt("funnel_trial", 0),
        firstWorkoutCompleted = prefs.getInt("funnel_first_workout", 0),
        subscriptionConverted = prefs.getInt("funnel_converted", 0),
        limitedAccessSelected = prefs.getInt("funnel_limited", 0)
    )

    private fun incrementFunnelEvent(prefKey: String, eventName: String, detail: String) {
        val next = prefs.getInt(prefKey, 0) + 1
        prefs.edit().putInt(prefKey, next).apply()
        _funnelSnapshot.value = loadFunnelSnapshot()
        logAction("Funil: $eventName", detail)
    }

    fun canAccessProFeature(): Boolean {
        val st = _subscriptionStatus.value
        return st == SubscriptionStatus.PRO_ACTIVE || st == SubscriptionStatus.TRIAL_ACTIVE
    }

    fun openPaywall(mode: PaywallMode) {
        _paywallMode.value = mode
        _currentScreen.value = AppScreen.SUBSCRIPTION
    }

    fun dismissDay6Modal() {
        _showDay6Modal.value = false
    }

    fun startSevenDayTrial(annual: Boolean) {
        val now = System.currentTimeMillis()
        _createdAtMs.value = now
        prefs.edit()
            .putLong("created_at_ms", now)
            .putLong("trial_start_ms", now)
            .putInt("sim_day_override", -1)
            .putString("sub_status", SubscriptionStatus.TRIAL_ACTIVE.key)
            .putBoolean("trial_annual_choice", annual)
            .apply()
        _simulatedDayOverride.value = -1
        _trialDayNumber.value = 0
        _trialDaysRemaining.value = 7
        _subscriptionStatus.value = SubscriptionStatus.TRIAL_ACTIVE
        _paywallMode.value = PaywallMode.MANAGE
        incrementFunnelEvent("funnel_trial", "trial_started", if (annual) "Oferta Anual (7 dias grátis)" else "Oferta Mensal (7 dias grátis)")
        pushNotification("STUDENT", "7 dias grátis iniciados!", "Hoje: $0.00 USD. Podes pagar antecipadamente quando quiseres; enviaremos um lembrete no Dia 5.", "PAYMENT")
        _planBannerMessage.value = "Acesso Pro libertado por 7 dias grátis! Podes assinar a qualquer momento."
        syncCurrentProfileToFirestore(onboarded = prefs.getBoolean(KEY_ONBOARDED, false))
        _currentScreen.value = if (_onboardingState.value.accountType == AccountType.TRAINER) AppScreen.ADMIN_DASHBOARD else AppScreen.DASHBOARD
    }

    fun continueWithLimitedAccess() {
        prefs.edit().putString("sub_status", SubscriptionStatus.FREE_LIMITED.key).apply()
        _subscriptionStatus.value = SubscriptionStatus.FREE_LIMITED
        _paywallMode.value = PaywallMode.MANAGE
        incrementFunnelEvent("funnel_limited", "limited_access_selected", "Utilizador optou por acesso limitado no Dia 0")
        _planBannerMessage.value = "Estás no modo de acesso limitado."
        syncCurrentProfileToFirestore(onboarded = prefs.getBoolean(KEY_ONBOARDED, false))
        _currentScreen.value = if (_onboardingState.value.accountType == AccountType.TRAINER) AppScreen.ADMIN_DASHBOARD else AppScreen.DASHBOARD
    }

    // Real Stripe Payment Checkout Flow (no fake URLs, no instant unverified unlock)
    fun initiateStripeCheckout(planKey: String, annual: Boolean) {
        viewModelScope.launch {
            _stripeUiState.update {
                it.copy(
                    isLoading = true,
                    statusMessage = null,
                    pendingPlanKey = planKey,
                    pendingAnnual = annual,
                    launchUrl = null
                )
            }
            val refId = _currentUserUid.value ?: _userEmail.value ?: "kukina_user"
            when (val res = stripeRepo.startCheckout(planKey, annual, _userEmail.value, refId)) {
                is StripeCheckoutLaunchResult.ReadyUrl -> {
                    prefs.edit().apply {
                        if (!res.sessionId.isNullOrBlank()) putString(KEY_PENDING_STRIPE_SESSION, res.sessionId)
                        else remove(KEY_PENDING_STRIPE_SESSION)
                        putString(KEY_PENDING_STRIPE_PLAN, planKey)
                        putBoolean(KEY_PENDING_STRIPE_ANNUAL, annual)
                    }.apply()
                    _stripeUiState.update {
                        it.copy(
                            isLoading = false,
                            launchUrl = res.url,
                            pendingSessionId = res.sessionId,
                            pendingPlanKey = planKey,
                            pendingAnnual = annual,
                            statusMessage = "Checkout externo da Stripe aberto. Após pagar, serás redirecionado de volta para a app."
                        )
                    }
                    logAction("Stripe", "Sessão iniciada para plano $planKey")
                }
                is StripeCheckoutLaunchResult.ConfigurationRequired -> {
                    _stripeUiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = res.reasonPt
                        )
                    }
                    _planBannerMessage.value = res.reasonPt
                }
                is StripeCheckoutLaunchResult.Error -> {
                    _stripeUiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = res.messagePt
                        )
                    }
                }
            }
        }
    }

    fun consumeStripeLaunchUrl() {
        _stripeUiState.update { it.copy(launchUrl = null) }
    }

    fun dismissStripeMessage() {
        _stripeUiState.update { it.copy(statusMessage = null) }
    }

    fun handleStripeReturnUri(uri: Uri?) {
        if (uri == null) return
        if (uri.scheme != "kukinagym" || uri.host != "stripe-return") return
        val status = uri.getQueryParameter("status").orEmpty().lowercase()
        val planKey = uri.getQueryParameter("plan")?.takeIf { it.isNotBlank() } ?: _stripeUiState.value.pendingPlanKey
        val sessionId = uri.getQueryParameter("session_id")?.takeIf { it.isNotBlank() } ?: _stripeUiState.value.pendingSessionId

        if (status == "cancel") {
            prefs.edit().remove(KEY_PENDING_STRIPE_SESSION).apply()
            _stripeUiState.update {
                it.copy(
                    isLoading = false,
                    pendingSessionId = null,
                    statusMessage = "Pagamento cancelado. Nenhuma cobrança foi efetuada."
                )
            }
            return
        }
        if (status == "success" && !sessionId.isNullOrBlank()) {
            verifyAndUnlockStripeSession(sessionId, planKey)
        } else if (status == "success") {
            _stripeUiState.update {
                it.copy(
                    isLoading = false,
                    statusMessage = "Retorno recebido da Stripe. A aguardar confirmação do endpoint (STRIPE_CHECKOUT_API_URL)."
                )
            }
        }
    }

    fun verifyPendingStripeSession() {
        val state = _stripeUiState.value
        val sessionId = state.pendingSessionId
        if (sessionId.isNullOrBlank()) {
            _stripeUiState.update {
                it.copy(statusMessage = "Nenhuma sessão Stripe pendente para verificar.")
            }
            return
        }
        verifyAndUnlockStripeSession(sessionId, state.pendingPlanKey)
    }

    private fun verifyAndUnlockStripeSession(sessionId: String, planKey: String) {
        viewModelScope.launch {
            _stripeUiState.update { it.copy(isLoading = true, statusMessage = "A validar pagamento com a Stripe...") }
            when (val res = stripeRepo.verifyCheckoutSession(sessionId, planKey)) {
                is StripeVerificationResult.Verified -> {
                    _stripeUiState.update {
                        it.copy(
                            isLoading = false,
                            pendingSessionId = null,
                            statusMessage = "Pagamento confirmado com sucesso!"
                        )
                    }
                    confirmSecureCheckout(res.planKey)
                }
                is StripeVerificationResult.Pending -> {
                    _stripeUiState.update { it.copy(isLoading = false, statusMessage = res.messagePt) }
                }
                is StripeVerificationResult.Cancelled -> {
                    _stripeUiState.update { it.copy(isLoading = false, statusMessage = "Pagamento cancelado.") }
                }
                is StripeVerificationResult.Failed -> {
                    _stripeUiState.update { it.copy(isLoading = false, statusMessage = res.messagePt) }
                }
            }
        }
    }

    fun setSimulatedTrialDay(day: Int) {
        val safeDay = day.coerceIn(0, 14)
        prefs.edit().putInt("sim_day_override", safeDay).apply()
        _simulatedDayOverride.value = safeDay
        _trialDayNumber.value = safeDay
        _trialDaysRemaining.value = (7 - safeDay).coerceIn(0, 7)
        if (_subscriptionTier.value == SubscriptionTier.FREE) {
            _subscriptionStatus.value = if (safeDay >= 7) SubscriptionStatus.FREE_EXPIRED else SubscriptionStatus.TRIAL_ACTIVE
            prefs.edit().putString("sub_status", _subscriptionStatus.value.key).apply()
        }
        evaluateTrialLifecycleNotifications(forceDay = safeDay)
        if (safeDay == 6 && _subscriptionTier.value == SubscriptionTier.FREE) {
            _showDay6Modal.value = true
        }
    }

    fun evaluateTrialLifecycleNotifications(forceDay: Int? = null) {
        if (_subscriptionTier.value != SubscriptionTier.FREE) return
        val day = forceDay ?: computeTrialDayNumber()
        val goal = _onboardingState.value.trainingGoal.labelPt
        if (day == 2 && (forceDay != null || !prefs.getBoolean("push_day2_sent", false))) {
            prefs.edit().putBoolean("push_day2_sent", true).apply()
            pushNotification(
                "STUDENT",
                "Dia 2 do seu desafio!",
                "O seu plano de $goal já está preparado. Registe a sua carga de hoje para desbloquear o seu primeiro gráfico de evolução.",
                "WORKOUT"
            )
        }
        if (day == 5 && (forceDay != null || !prefs.getBoolean("push_day5_sent", false))) {
            prefs.edit().putBoolean("push_day5_sent", true).apply()
            pushNotification(
                "STUDENT",
                "Faltam 48h no seu teste grátis",
                "Você já deu os primeiros passos. Continue com acesso ilimitado aos seus treinos, gráficos e cronómetro automático sem interrupções.",
                "PAYMENT"
            )
        }
        if (day == 6 && forceDay == null && !prefs.getBoolean("modal_day6_shown", false)) {
            prefs.edit().putBoolean("modal_day6_shown", true).apply()
            _showDay6Modal.value = true
        }
        if (day >= 7 && _subscriptionStatus.value != SubscriptionStatus.FREE_EXPIRED) {
            _subscriptionStatus.value = SubscriptionStatus.FREE_EXPIRED
            prefs.edit().putString("sub_status", SubscriptionStatus.FREE_EXPIRED.key).apply()
        }
        if (day >= 10 && (forceDay != null || !prefs.getBoolean("push_day10_sent", false))) {
            prefs.edit().putBoolean("push_day10_sent", true).apply()
            pushNotification(
                "STUDENT",
                "Última chance: 50% de desconto no 1.º mês",
                "Retome os treinos de onde parou com uma oferta exclusiva de regresso.",
                "PAYMENT"
            )
        }
    }

    private fun loadOnboardingFromPrefs(): OnboardingState {
        val goal = runCatching { TrainingGoal.valueOf(prefs.getString("goal", "FAT_LOSS") ?: "FAT_LOSS") }.getOrDefault(TrainingGoal.FAT_LOSS)
        val equip = runCatching { EquipmentLocation.valueOf(prefs.getString("equipment", "HOME_BODYWEIGHT") ?: "HOME_BODYWEIGHT") }.getOrDefault(EquipmentLocation.HOME_BODYWEIGHT)
        val level = runCatching { ExperienceLevel.valueOf(prefs.getString("level", "BEGINNER") ?: "BEGINNER") }.getOrDefault(ExperienceLevel.BEGINNER)
        val pos = runCatching { PositioningMode.valueOf(prefs.getString("positioning", "BOTH") ?: "BOTH") }.getOrDefault(PositioningMode.BOTH)
        val acc = runCatching { AccountType.valueOf(prefs.getString("account_type", "STUDENT") ?: "STUDENT") }.getOrDefault(AccountType.STUDENT)
        val modality = runCatching { WorkoutModality.valueOf(prefs.getString("modality", "STRENGTH_GYM") ?: "STRENGTH_GYM") }.getOrDefault(WorkoutModality.STRENGTH_GYM)
        val selectedPlanId = prefs.getString("selected_plan_id", "plan_custom") ?: "plan_custom"
        return OnboardingState(
            userName = prefs.getString("user_name", "") ?: "",
            accountType = acc,
            studentCode = prefs.getString("student_code", null) ?: "ALU-${(1000..9999).random()}",
            trainerCode = prefs.getString("trainer_code", null) ?: "PT-${(1000..9999).random()}",
            linkedTrainerCode = prefs.getString("linked_trainer", "") ?: "",
            trainingGoal = goal, goal = goal.labelPt,
            niche = "${goal.labelPt} • ${prefs.getInt("days_per_week", 4)}x/semana",
            equipmentLocation = equip, equipment = equip.labelPt,
            experienceLevel = level, level = level.labelPt,
            daysPerWeek = prefs.getInt("days_per_week", 4),
            positioningMode = pos,
            currentWeightKg = prefs.getFloat("weight_kg", 72f),
            targetWeightKg = prefs.getFloat("target_weight_kg", 64f),
            heightCm = prefs.getInt("height_cm", 170),
            age = prefs.getInt("age", 34),
            availableTimeMinutes = prefs.getInt("time_min", 30),
            selectedPeriodizationWeek = prefs.getInt("period_week", 1),
            programWeeks = prefs.getInt("program_weeks", 12),
            modality = modality,
            selectedPlanId = selectedPlanId
        )
    }

    private fun saveOnboardingToPrefs(s: OnboardingState, markOnboarded: Boolean = false) {
        prefs.edit().apply {
            if (markOnboarded) {
                putBoolean(KEY_ONBOARDED, true)
                _userEmail.value?.let { putBoolean(accountOnboardedKey(it), true) }
            }
            _userEmail.value?.let { putString(accountTypeKey(it), s.accountType.name) }
            putString("user_name", s.userName)
            putString("account_type", s.accountType.name)
            putString("student_code", s.studentCode)
            putString("trainer_code", s.trainerCode)
            putString("linked_trainer", s.linkedTrainerCode)
            putString("goal", s.trainingGoal.name)
            putString("equipment", s.equipmentLocation.name)
            putString("level", s.experienceLevel.name)
            putInt("days_per_week", s.daysPerWeek)
            putString("positioning", s.positioningMode.name)
            putFloat("weight_kg", s.currentWeightKg)
            putFloat("target_weight_kg", s.targetWeightKg)
            putInt("height_cm", s.heightCm)
            putInt("age", s.age)
            putInt("time_min", s.availableTimeMinutes)
            putInt("period_week", s.selectedPeriodizationWeek)
            putInt("program_weeks", s.programWeeks)
            putString("modality", s.modality.name)
            putString("selected_plan_id", s.selectedPlanId)
            apply()
        }
    }

    // Seed demo data STRICTLY for the Google Play reviewer test account (usuario@email.com / usuario123).
    // Real accounts and gugurai923@gmail.com start 100% clean with zero fictitious records!
    private fun seedReviewerDemoDataIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            prefs.edit().putBoolean(KEY_DEMO_DATA_PRESENT, true).apply()
            val now = System.currentTimeMillis()
            if (dao.countCheckIns() == 0) {
                dao.upsertCheckIn(CheckInEntity("22 Dez", 72.8f, 7, 7.0f, 4, true, now - 3 * 86400_000L))
                dao.upsertCheckIn(CheckInEntity("23 Dez", 72.5f, 8, 7.5f, 4, true, now - 2 * 86400_000L))
                dao.upsertCheckIn(CheckInEntity("24 Dez", 72.1f, 8, 8.0f, 5, true, now - 86400_000L))
                dao.insertMeasurement(BodyMeasurementEntity(dateLabel = "24 Dez", weightKg = 72.1f, waistCm = 82.5f, chestCm = 96.5f, armCm = 33.4f, hipCm = 97f, thighCm = 57.2f, timestampMs = now - 86400_000L))
                dao.insertActivityLog(ActivityLogEntity(action = "Início", detail = "Ambiente de avaliação Google Play pronto", dateTimeLabel = nowLabel(), timestampMs = now))
            }
            if (dao.countWorkouts() == 0) {
                dao.insertSetLog(SetLogEntity(exerciseId = "ex_squat", exerciseName = "Agachamento Livre", muscleGroup = MuscleGroup.LEGS.name, weightKg = 20f, reps = 12, volumeKg = 240f, workoutDayNumber = 1, timestampMs = now - 2 * 86400_000L))
                dao.insertSetLog(SetLogEntity(exerciseId = "ex_pushup", exerciseName = "Flexões de Braços", muscleGroup = MuscleGroup.CHEST.name, weightKg = 10f, reps = 12, volumeKg = 120f, workoutDayNumber = 1, timestampMs = now - 2 * 86400_000L))
                dao.insertWorkoutHistory(WorkoutHistoryEntity(dayNumber = 1, title = "Empurrar & Core", totalVolumeKg = 1480f, totalSets = 12, durationMinutes = 28, fatigueRating = 3, dateLabel = "22 Dez", timestampMs = now - 3 * 86400_000L))
                dao.insertWorkoutHistory(WorkoutHistoryEntity(dayNumber = 2, title = "Pernas & Glúteos", totalVolumeKg = 2120f, totalSets = 14, durationMinutes = 32, fatigueRating = 4, dateLabel = "24 Dez", timestampMs = now - 86400_000L))
            }
            if (dao.countNotifications() == 0) {
                dao.insertNotification(NotificationEntity(recipientRole = "STUDENT", title = "Treino de hoje pronto", message = "A tua sessão diária já está disponível offline. Bom treino!", category = "WORKOUT", dateTimeLabel = "Hoje 08:00", timestampMs = now - 3600_000L))
                dao.insertNotification(NotificationEntity(recipientRole = "TRAINER", title = "Alerta de inatividade", message = "Carlos Mendes está há 4 dias sem treinar e Beatriz Costa há 6 dias.", category = "PAYMENT", dateTimeLabel = "Hoje 09:15", timestampMs = now - 1800_000L))
            }
            if (dao.countTemplates() == 0) {
                dao.insertTemplate(WorkoutTemplateEntity(name = "Hipertrofia ABC", goalLabel = "Hipertrofia", methodLabel = "Bi-set", cadence = "3-1-2", exercisesSummary = "Agachamento, Supino, Remada", setsCount = 4, repsTarget = "10-12", restSeconds = 60, suggestedWeightKg = 20f, timestampMs = now - 7200_000L))
                dao.insertTemplate(WorkoutTemplateEntity(name = "Emagrecimento Iniciante", goalLabel = "Perda de Peso", methodLabel = "Normal", cadence = "2-0-2", exercisesSummary = "Polichinelo, Prancha, Avanço", setsCount = 3, repsTarget = "12-15", restSeconds = 45, suggestedWeightKg = 0f, timestampMs = now - 6000_000L))
            }
            if (dao.countAnamnesis() == 0) {
                dao.insertAnamnesis(AnamnesisEntity(clientName = "Ana Silva", medicalRestrictions = "Nenhuma", injuries = "Leve desconforto lombar em 2023", bodyFatPercent = 24.5f, skinfoldNotes = "Tríceps 14mm • Suprailíaca 16mm", perimeterNotes = "Cintura 74cm • Anca 96cm", submittedByRole = "TRAINER", dateLabel = "20 Dez", timestampMs = now - 4 * 86400_000L))
            }
            if (dao.countTickets() == 0) {
                dao.insertTicket(SupportTicketEntity(authorName = "Carlos Mendes", authorRole = "STUDENT", subject = "Dúvida no temporizador", description = "O alerta sonoro funciona com o telemóvel em modo silêncio?", status = "OPEN", dateLabel = "24 Dez", timestampMs = now - 86400_000L))
            }
            if (dao.countCoupons() == 0) {
                dao.insertCoupon(CouponEntity(code = "BEMVINDO20", discountPercent = 20, active = true, usesCount = 14))
                dao.insertCoupon(CouponEntity(code = "TRAINER30", discountPercent = 30, active = true, usesCount = 6))
            }
            if (dao.countOfficialExercises() == 0) {
                dao.insertOfficialExercise(OfficialExerciseEntity(name = "Agachamento Búlgaro", primaryMuscle = "Pernas", secondaryMuscle = "Glúteos / Core", equipment = "Halteres / Banco", videoUrl = "https://www.youtube.com/results?search_query=agachamento+bulgaro", cues = "Tronco firme • Joelho alinhado"))
                dao.insertOfficialExercise(OfficialExerciseEntity(name = "Remada Curvada", primaryMuscle = "Costas", secondaryMuscle = "Bíceps", equipment = "Barra / Halteres", videoUrl = "https://www.youtube.com/results?search_query=remada+curvada", cues = "Coluna neutra • Puxar ao umbigo"))
            }
            if (dao.countClients() == 0) {
                LeanCoachSeeds.defaultClients().forEachIndexed { idx, c ->
                    dao.upsertClient(
                        ClientEntity(
                            id = c.id, name = c.name, studentCode = c.studentCode, goal = c.goal,
                            currentWeight = c.currentWeight, targetWeight = c.targetWeight,
                            adherencePercent = c.adherencePercent, streakDays = c.streakDays,
                            planType = c.planType, lastCheckInDate = c.lastCheckInDate,
                            trainerNotes = c.trainerNotes, paymentStatus = c.paymentStatus.name,
                            daysSinceLastWorkout = c.daysSinceLastWorkout, planExpiresLabel = c.planExpiresLabel,
                            monthlyFeeUsd = c.monthlyFeeUsd, timestampMs = now - idx * 1000L
                        )
                    )
                }
            }
            if (dao.countTrainers() == 0) {
                LeanCoachSeeds.defaultTrainers().forEach { t ->
                    dao.upsertTrainer(
                        TrainerEntity(
                            id = t.id, name = t.name, trainerCode = t.trainerCode,
                            activeStudents = t.activeStudents, planLabel = t.planLabel,
                            credentialCode = t.credentialCode, status = t.status.name
                        )
                    )
                }
            }
            if (dao.countOfficialPrograms() == 0) {
                LeanCoachSeeds.defaultOfficialPrograms().forEachIndexed { idx, p ->
                    dao.upsertOfficialProgram(
                        OfficialProgramEntity(
                            id = p.id, title = p.title, goalLabel = p.goalLabel,
                            weeks = p.weeks, daysPerWeek = p.daysPerWeek, timestampMs = now - idx * 1000L
                        )
                    )
                }
            }
            if (dao.countBillingTransactions() == 0) {
                LeanCoachSeeds.defaultBilling().forEachIndexed { idx, b ->
                    dao.upsertBillingTransaction(
                        BillingTransactionEntity(
                            id = b.id, customerName = b.customerName, planName = b.planName,
                            amountUsd = b.amountUsd, dateLabel = b.date, status = b.status,
                            timestampMs = now - idx * 1000L
                        )
                    )
                }
            }
            if (dao.countOutdoorSessions() == 0) {
                val demoPoints = listOf(
                    TrackPoint(38.7072, -9.1365, 14.0, now - 1800_000L, 3.1f),
                    TrackPoint(38.7089, -9.1340, 22.0, now - 1560_000L, 3.3f),
                    TrackPoint(38.7115, -9.1322, 34.0, now - 1320_000L, 3.0f),
                    TrackPoint(38.7138, -9.1348, 46.0, now - 1080_000L, 2.9f),
                    TrackPoint(38.7145, -9.1386, 40.0, now - 840_000L, 3.2f),
                    TrackPoint(38.7120, -9.1412, 28.0, now - 600_000L, 3.4f),
                    TrackPoint(38.7091, -9.1395, 18.0, now - 360_000L, 3.5f),
                    TrackPoint(38.7075, -9.1369, 15.0, now - 120_000L, 3.3f)
                )
                dao.insertOutdoorSession(
                    OutdoorSessionEntity(
                        activityType = OutdoorActivityType.RUN.name,
                        title = "Corrida Matinal à Beira-Rio",
                        distanceMeters = 4850f,
                        durationSeconds = 1680,
                        avgPaceSecPerKm = 346,
                        elevationGainM = 48f,
                        calories = 378,
                        dateLabel = "24 Dez",
                        routeSerialized = OutdoorSession.serializePoints(demoPoints),
                        timestampMs = now - 86400_000L
                    )
                )
            }
        }
    }

    private fun clearReviewerDemoDataIfPresent() {
        if (!prefs.getBoolean(KEY_DEMO_DATA_PRESENT, false)) return
        prefs.edit().putBoolean(KEY_DEMO_DATA_PRESENT, false).apply()
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { db.clearAllTables() }
        }
    }

    private fun observeRoomStreams() {
        viewModelScope.launch { dao.observeAllSetLogs().collect { logs -> _setLogs.value = logs; recomputeStats(logs, _workoutHistory.value, _checkIns.value) } }
        viewModelScope.launch { dao.observeWorkoutHistory().collect { h -> _workoutHistory.value = h; _completedDaysSet.value = h.map { it.dayNumber }.toSet(); recomputeStats(_setLogs.value, h, _checkIns.value) } }
        viewModelScope.launch { dao.observeCheckIns().collect { e -> val m = e.map { DailyCheckIn(it.dateLabel, it.weightKg, it.waterGlasses, it.sleepHours, it.energyLevel, it.adheredToPlan) }; _checkIns.value = m; recomputeStats(_setLogs.value, _workoutHistory.value, m) } }
        viewModelScope.launch { dao.observeMeasurements().collect { e -> _measurements.value = e.map { BodyMeasurement(it.id, it.dateLabel, it.weightKg, it.waistCm, it.chestCm, it.armCm, it.hipCm, it.thighCm) } } }
        viewModelScope.launch { dao.observeProgressPhotos().collect { e -> _progressPhotos.value = e.map { ProgressPhoto(it.id, it.label, it.filePath, it.dateLabel) } } }
        viewModelScope.launch { dao.observeActivityLogs().collect { _activityLogs.value = it } }
        viewModelScope.launch { dao.observeNotifications().collect { list -> _notifications.value = list; _unreadNotificationCount.value = list.count { !it.isRead } } }
        viewModelScope.launch { dao.observeTemplates().collect { _templates.value = it } }
        viewModelScope.launch { dao.observeAnamnesis().collect { _anamnesisList.value = it } }
        viewModelScope.launch { dao.observeTickets().collect { _tickets.value = it } }
        viewModelScope.launch { dao.observeCoupons().collect { _coupons.value = it } }
        viewModelScope.launch { dao.observeOfficialExercises().collect { _officialExercises.value = it } }
        viewModelScope.launch {
            dao.observeClients().collect { rows ->
                _clients.value = rows.map { e ->
                    ClientProfile(
                        id = e.id, name = e.name, studentCode = e.studentCode, goal = e.goal,
                        currentWeight = e.currentWeight, targetWeight = e.targetWeight,
                        adherencePercent = e.adherencePercent, streakDays = e.streakDays,
                        planType = e.planType, lastCheckInDate = e.lastCheckInDate,
                        trainerNotes = e.trainerNotes,
                        paymentStatus = runCatching { PaymentStatus.valueOf(e.paymentStatus) }.getOrDefault(PaymentStatus.PAID),
                        daysSinceLastWorkout = e.daysSinceLastWorkout, planExpiresLabel = e.planExpiresLabel,
                        monthlyFeeUsd = e.monthlyFeeUsd
                    )
                }
            }
        }
        viewModelScope.launch {
            dao.observeTrainers().collect { rows ->
                _trainers.value = rows.map { e ->
                    TrainerAccountSummary(
                        id = e.id, name = e.name, trainerCode = e.trainerCode,
                        activeStudents = e.activeStudents, planLabel = e.planLabel,
                        credentialCode = e.credentialCode,
                        status = runCatching { TrainerAccountStatus.valueOf(e.status) }.getOrDefault(TrainerAccountStatus.PENDING)
                    )
                }
            }
        }
        viewModelScope.launch {
            dao.observeOfficialPrograms().collect { rows ->
                _officialPrograms.value = rows.map { e ->
                    OfficialProgram(e.id, e.title, e.goalLabel, e.weeks, e.daysPerWeek)
                }
            }
        }
        viewModelScope.launch {
            dao.observeBillingTransactions().collect { rows ->
                _billingTransactions.value = rows.map { e ->
                    BillingTransaction(e.id, e.customerName, e.planName, e.amountUsd, e.dateLabel, e.status)
                }
            }
        }
        viewModelScope.launch {
            dao.observeOutdoorSessions().collect { rows ->
                _outdoorSessions.value = rows.map { e ->
                    OutdoorSession(
                        id = e.id,
                        activityType = runCatching { OutdoorActivityType.valueOf(e.activityType) }.getOrDefault(OutdoorActivityType.RUN),
                        title = e.title,
                        distanceMeters = e.distanceMeters,
                        durationSeconds = e.durationSeconds,
                        avgPaceSecPerKm = e.avgPaceSecPerKm,
                        elevationGainM = e.elevationGainM,
                        calories = e.calories,
                        dateLabel = e.dateLabel,
                        points = OutdoorSession.deserializePoints(e.routeSerialized),
                        timestampMs = e.timestampMs
                    )
                }
            }
        }
    }

    private fun startFirestoreClientSync(uid: String) {
        firestoreClientsJob?.cancel()
        if (uid.isBlank()) return
        firestoreClientsJob = viewModelScope.launch {
            firestoreRepo.observeTrainerClients(uid)
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.w(TAG, "Stopped observing Firestore clients cleanly", e)
                }
                .collect { remoteClients ->
                    remoteClients.forEach { rc ->
                        dao.upsertClient(
                            ClientEntity(
                                id = rc.id,
                                name = rc.name,
                                studentCode = rc.studentCode,
                                goal = rc.goal,
                                currentWeight = rc.currentWeightKg.toFloat(),
                                targetWeight = rc.targetWeightKg.toFloat(),
                                adherencePercent = rc.adherencePercent,
                                streakDays = 1,
                                planType = "Pro",
                                lastCheckInDate = "Hoje",
                                trainerNotes = "",
                                paymentStatus = PaymentStatus.PAID.name,
                                daysSinceLastWorkout = 0,
                                planExpiresLabel = "Mensal",
                                monthlyFeeUsd = 17.99,
                                timestampMs = rc.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        )
                    }
                }
        }
    }

    private fun recomputeStats(logs: List<SetLogEntity>, history: List<WorkoutHistoryEntity>, checkIns: List<DailyCheckIn>) {
        val muscleMap = mutableMapOf<MuscleGroup, Float>()
        logs.forEach { log ->
            val g = runCatching { MuscleGroup.valueOf(log.muscleGroup) }.getOrDefault(MuscleGroup.LEGS)
            muscleMap[g] = (muscleMap[g] ?: 0f) + log.volumeKg
        }
        _volumeByMuscle.value = muscleMap
        _personalRecords.value = logs.groupBy { it.exerciseName }.map { (name, exLogs) ->
            val best = exLogs.maxByOrNull { ExerciseCatalog.estimateOneRepMax(it.weightKg, it.reps) } ?: exLogs.first()
            PersonalRecord(name, runCatching { MuscleGroup.valueOf(best.muscleGroup) }.getOrDefault(MuscleGroup.LEGS), best.weightKg, best.reps, ExerciseCatalog.estimateOneRepMax(best.weightKg, best.reps))
        }.sortedByDescending { it.estimated1RmKg }
        val tw = history.size
        val tv = history.sumOf { it.totalVolumeKg.toDouble() }.toFloat() + logs.sumOf { it.volumeKg.toDouble() }.toFloat()
        _totalVolumeLiftedKg.value = tv
        val tc = checkIns.size
        _achievements.value = listOf(
            AchievementBadge("first_workout", "Primeiro Passo", "Conclui o 1.º treino", tw >= 1, "${tw.coerceAtMost(1)}/1"),
            AchievementBadge("streak_3", "Ritmo Constante", "3 treinos registados", tw >= 3, "${tw.coerceAtMost(3)}/3"),
            AchievementBadge("streak_10", "10 Treinos", "10 treinos concluídos", tw >= 10, "${tw.coerceAtMost(10)}/10"),
            AchievementBadge("vol_1k", "1.000 kg Movidos", "Volume de 1 tonelada", tv >= 1000f, "${tv.toInt()}/1000 kg"),
            AchievementBadge("vol_10k", "10.000 kg no Mês", "Força consistente", tv >= 10000f, "${tv.toInt()}/10000 kg"),
            AchievementBadge("checkin_7", "Hábito de Ferro", "7 check-ins diários", tc >= 7, "${tc.coerceAtMost(7)}/7")
        )
    }

    // Core Notification Dispatcher (saves to Room AND triggers Android system notification)
    fun pushNotification(recipientRole: String, title: String, message: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertNotification(
                NotificationEntity(
                    recipientRole = recipientRole,
                    title = title,
                    message = message,
                    category = category,
                    dateTimeLabel = nowLabel(),
                    timestampMs = System.currentTimeMillis()
                )
            )
            dao.insertActivityLog(ActivityLogEntity(action = "Notificação [$recipientRole]", detail = "$title — $message", dateTimeLabel = nowLabel(), timestampMs = System.currentTimeMillis()))
        }
        NotificationHelper.showNotification(getApplication(), title, message)
    }

    fun markNotificationRead(id: Long) { viewModelScope.launch(Dispatchers.IO) { dao.markNotificationRead(id) } }
    fun markAllNotificationsRead() { viewModelScope.launch(Dispatchers.IO) { dao.markAllNotificationsRead() } }

    // Offline week cache
    fun downloadWeeklyWorkoutOffline() {
        prefs.edit().putBoolean(KEY_OFFLINE_WEEK, true).apply()
        _offlineWeekCached.value = true
        pushNotification("STUDENT", "Treino offline disponível", "Os treinos desta semana foram guardados no dispositivo.", "SYSTEM")
        _planBannerMessage.value = "Treino da semana disponível offline."
    }

    // Workout Builder & Templates (Personal Trainer)
    fun saveWorkoutTemplate(
        name: String, goalLabel: String, method: TrainingMethod, cadence: String,
        exerciseName: String, sets: Int, reps: String, restSeconds: Int,
        suggestedWeightKg: Float, customVideoUri: String?, applyToToday: Boolean
    ) {
        val cleanName = name.trim().ifBlank { "Ficha Personalizada" }
        val cleanEx = exerciseName.trim().ifBlank { "Agachamento Guiado" }
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTemplate(
                WorkoutTemplateEntity(
                    name = cleanName, goalLabel = goalLabel, methodLabel = method.labelPt,
                    cadence = cadence.ifBlank { "3-1-2" }, exercisesSummary = cleanEx,
                    setsCount = sets.coerceIn(1, 10), repsTarget = reps.ifBlank { "10-12" },
                    restSeconds = restSeconds.coerceIn(15, 240), suggestedWeightKg = suggestedWeightKg,
                    customVideoUri = customVideoUri, timestampMs = System.currentTimeMillis()
                )
            )
        }
        if (applyToToday) {
            val newEx = ExerciseItem(
                id = "custom_${System.currentTimeMillis()}", name = cleanEx, muscleGroup = MuscleGroup.LEGS,
                sets = sets.coerceIn(1, 10), reps = reps.ifBlank { "10-12" }, restSeconds = restSeconds.coerceIn(15, 240),
                description = "Método ${method.labelPt} • Cadência $cadence",
                suggestedWeightKg = suggestedWeightKg, cadence = cadence, method = method, customVideoUri = customVideoUri
            )
            _workouts.update { list ->
                list.mapIndexed { idx, day ->
                    if (idx == _selectedWorkoutIndex.value) day.copy(title = cleanName, exercises = listOf(newEx) + day.exercises) else day
                }
            }
        }
        pushNotification("STUDENT", "Novo treino do Personal", "$cleanName foi criado ($method • cadência $cadence).", "WORKOUT")
        logAction("Construtor", "Template '$cleanName' criado (${method.labelPt})")
    }

    fun cloneTemplateToToday(template: WorkoutTemplateEntity) {
        val method = TrainingMethod.entries.firstOrNull { it.labelPt == template.methodLabel } ?: TrainingMethod.NORMAL
        val ex = ExerciseItem(
            id = "tpl_${template.id}_${System.currentTimeMillis()}",
            name = template.exercisesSummary,
            muscleGroup = MuscleGroup.LEGS,
            sets = template.setsCount,
            reps = template.repsTarget,
            restSeconds = template.restSeconds,
            description = "Template ${template.name} • ${template.methodLabel} • Cadência ${template.cadence}",
            suggestedWeightKg = template.suggestedWeightKg,
            cadence = template.cadence,
            method = method,
            customVideoUri = template.customVideoUri
        )
        _workouts.update { list ->
            list.mapIndexed { idx, day ->
                if (idx == _selectedWorkoutIndex.value) day.copy(title = template.name, exercises = listOf(ex) + day.exercises) else day
            }
        }
        pushNotification("STUDENT", "Treino atualizado", "O modelo '${template.name}' foi aplicado ao teu dia.", "WORKOUT")
        _planBannerMessage.value = "Modelo '${template.name}' clonado para o treino de hoje."
    }

    // Anamnesis & Physical Evaluation
    fun submitAnamnesis(
        clientName: String, medicalRestrictions: String, injuries: String,
        bodyFatPercent: Float, skinfoldNotes: String, perimeterNotes: String, submittedByRole: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertAnamnesis(
                AnamnesisEntity(
                    clientName = clientName.ifBlank { _onboardingState.value.userName.ifBlank { "Aluno" } },
                    medicalRestrictions = medicalRestrictions.ifBlank { "Nenhuma" },
                    injuries = injuries.ifBlank { "Nenhuma" },
                    bodyFatPercent = bodyFatPercent,
                    skinfoldNotes = skinfoldNotes,
                    perimeterNotes = perimeterNotes,
                    submittedByRole = submittedByRole,
                    dateLabel = todayDateLabel(),
                    timestampMs = System.currentTimeMillis()
                )
            )
        }
        val target = if (submittedByRole == "TRAINER") "STUDENT" else "TRAINER"
        pushNotification(target, "Avaliação Física / Anamnese", "Nova ficha registada para ${clientName.ifBlank { "Aluno" }}.", "SYSTEM")
    }

    // Trainer CRM & Billing
    fun updateClientPaymentStatus(clientId: String, status: PaymentStatus) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateClientPaymentStatus(clientId, status.name)
        }
        _clients.update { list -> list.map { if (it.id == clientId) it.copy(paymentStatus = status) else it } }
        logAction("Financeiro", "Status de pagamento atualizado para ${status.labelPt}")
    }

    fun sendPaymentReminder(client: ClientProfile) {
        pushNotification("STUDENT", "Lembrete de mensalidade", "${client.name}, a tua mensalidade (${client.paymentStatus.labelPt}) vence em ${client.planExpiresLabel}.", "PAYMENT")
        _planBannerMessage.value = "Lembrete de pagamento enviado para ${client.name}."
    }

    fun getWhatsAppInviteText(): String =
        LeanCoachSeeds.buildWhatsAppInviteText(_onboardingState.value.userName, _onboardingState.value.trainerCode)

    // Admin Controls
    fun setTrainerStatus(trainerId: String, status: TrainerAccountStatus) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateTrainerStatus(trainerId, status.name)
        }
        _trainers.update { list -> list.map { if (it.id == trainerId) it.copy(status = status) else it } }
        pushNotification("TRAINER", "Estado da conta atualizado", "A tua conta de Personal Trainer está agora: ${status.labelPt}.", "SYSTEM")
    }

    fun addOfficialExercise(name: String, primary: String, secondary: String, equipment: String, videoUrl: String, cues: String) {
        if (name.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertOfficialExercise(OfficialExerciseEntity(name = name.trim(), primaryMuscle = primary.ifBlank { "Geral" }, secondaryMuscle = secondary, equipment = equipment.ifBlank { "Livre" }, videoUrl = videoUrl, cues = cues))
        }
        logAction("Biblioteca Global", "Exercício oficial adicionado: $name")
    }

    fun deleteOfficialExercise(id: Long) { viewModelScope.launch(Dispatchers.IO) { dao.deleteOfficialExercise(id) } }

    fun addOfficialProgram(title: String, goalLabel: String, weeks: Int, daysPerWeek: Int) {
        if (title.isBlank()) return
        val prog = OfficialProgram("off_${System.currentTimeMillis()}", title.trim(), goalLabel.ifBlank { "Condicionamento" }, weeks.coerceIn(4, 16), daysPerWeek.coerceIn(2, 6))
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertOfficialProgram(OfficialProgramEntity(prog.id, prog.title, prog.goalLabel, prog.weeks, prog.daysPerWeek, System.currentTimeMillis()))
        }
        _officialPrograms.update { listOf(prog) + it }
        pushNotification("STUDENT", "Novo programa oficial", "Já disponível: $title ($weeks semanas).", "SYSTEM")
    }

    fun updatePlanLimits(freeMax: Int, proMax: Int, studioUnlimited: Boolean, revenueModel: RevenueModel) {
        _planLimits.value = PlanLimitsConfig(freeMax.coerceIn(1, 50), proMax.coerceIn(5, 500), studioUnlimited, revenueModel)
        logAction("Planos", "Limites atualizados (${revenueModel.labelPt}: grátis $freeMax / pro $proMax)")
    }

    fun addCoupon(code: String, discountPercent: Int) {
        if (code.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) { dao.insertCoupon(CouponEntity(code = code.trim().uppercase(), discountPercent = discountPercent.coerceIn(5, 90))) }
        logAction("Cupão", "Criado cupão ${code.trim().uppercase()} (-$discountPercent%)")
    }

    fun toggleCoupon(id: Long, active: Boolean) { viewModelScope.launch(Dispatchers.IO) { dao.setCouponActive(id, active) } }

    fun submitSupportTicket(authorName: String, authorRole: String, subject: String, description: String) {
        if (subject.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTicket(SupportTicketEntity(authorName = authorName.ifBlank { "Utilizador" }, authorRole = authorRole, subject = subject.trim(), description = description.trim(), status = "OPEN", dateLabel = todayDateLabel(), timestampMs = System.currentTimeMillis()))
        }
        pushNotification("ADMIN", "Novo ticket de suporte", "$authorName: $subject", "SYSTEM")
    }

    fun resolveTicket(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { dao.updateTicketStatus(id, "RESOLVED") }
        logAction("Suporte", "Ticket #$id marcado como resolvido")
    }

    fun sendGlobalAnnouncement(title: String, message: String, targetRole: String) {
        if (title.isBlank() || message.isBlank()) return
        pushNotification(targetRole, title.trim(), message.trim(), "SYSTEM")
        _planBannerMessage.value = "Aviso enviado para $targetRole."
    }

    // Core actions & Logging
    private fun logAction(action: String, detail: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertActivityLog(ActivityLogEntity(action = action, detail = detail, dateTimeLabel = nowLabel(), timestampMs = System.currentTimeMillis()))
        }
    }

    private fun nowLabel(): String = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
    private fun todayDateLabel(): String = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())

    fun setLanguage(lang: AppLanguage) { _language.value = lang; prefs.edit().putString("app_lang", lang.code).apply(); logAction("Idioma", "Alterado para ${lang.nativeName}") }

    fun updateOnboarding(update: (OnboardingState) -> OnboardingState) {
        _onboardingState.update { current ->
            val updated = update(current)
            saveOnboardingToPrefs(updated)
            _macroTarget.value = ExerciseCatalog.calculateMacros(updated)
            updated
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (!_isLoggedIn.value && screen != AppScreen.AUTH_GATE) {
            _currentScreen.value = AppScreen.AUTH_GATE
            return
        }
        val canAccessTrainerPanel = _isSystemAdmin.value ||
            _onboardingState.value.accountType == AccountType.TRAINER ||
            _onboardingState.value.accountType == AccountType.ADMIN
        if (screen == AppScreen.ADMIN_DASHBOARD && !canAccessTrainerPanel) {
            _currentScreen.value = AppScreen.DASHBOARD
            return
        }
        if (screen == AppScreen.SUBSCRIPTION && prefs.getBoolean(KEY_ONBOARDED, false) && _paywallMode.value == PaywallMode.ENTRY_DAY0) {
            _paywallMode.value = PaywallMode.MANAGE
        }
        _currentScreen.value = screen
    }
    fun clearBannerMessage() { _planBannerMessage.value = null }
    fun clearPrBanner() { _latestPrBanner.value = null }
    fun selectWorkoutDay(index: Int) { if (index in _workouts.value.indices) _selectedWorkoutIndex.value = index }

    fun setPeriodizationWeek(week: Int) {
        updateOnboarding { it.copy(selectedPeriodizationWeek = week.coerceIn(1, it.programWeeks)) }
        _workouts.value = ExerciseCatalog.generateProgram(_onboardingState.value)
        logAction("Periodização", "Semana $week selecionada")
    }

    fun completeOnboardingAndBuildPlan() {
        if (!_isLoggedIn.value) {
            _currentScreen.value = AppScreen.AUTH_GATE
            return
        }
        val state = _onboardingState.value
        saveOnboardingToPrefs(state, markOnboarded = true)
        _workouts.value = ExerciseCatalog.generateProgram(state)
        _meals.value = NutritionCatalog.dailyPlanForGoal(state.trainingGoal)
        _macroTarget.value = ExerciseCatalog.calculateMacros(state)
        _selectedWorkoutIndex.value = 0
        incrementFunnelEvent("funnel_onboarding", "onboarding_completed", "${state.trainingGoal.labelPt} • ${state.daysPerWeek} dias/semana")
        _planBannerMessage.value = "O teu plano de ${state.daysPerWeek} dias/semana (${state.modality.labelPt}) está pronto."
        syncCurrentProfileToFirestore(onboarded = true)
        if (!isSubscribed && _subscriptionStatus.value != SubscriptionStatus.FREE_LIMITED) {
            _paywallMode.value = PaywallMode.ENTRY_DAY0
            _currentScreen.value = AppScreen.SUBSCRIPTION
        } else {
            _currentScreen.value = if (state.accountType == AccountType.TRAINER || state.accountType == AccountType.ADMIN) AppScreen.ADMIN_DASHBOARD else AppScreen.DASHBOARD
        }
    }

    fun selectWorkoutModality(modality: WorkoutModality) {
        updateOnboarding {
            it.copy(
                modality = modality,
                selectedPlanId = "plan_custom"
            )
        }
        _workouts.value = ExerciseCatalog.generateProgram(_onboardingState.value)
        _selectedWorkoutIndex.value = 0
        _planBannerMessage.value = "Modalidade alterada para ${modality.labelPt}."
        logAction("Modalidade", "Alterada para ${modality.labelPt}")
    }

    fun applyWorkoutPlanPreset(preset: WorkoutPlanPreset) {
        updateOnboarding {
            it.copy(
                selectedPlanId = preset.id,
                modality = preset.modality,
                trainingGoal = preset.goal,
                goal = preset.goal.labelPt,
                daysPerWeek = preset.recommendedDays,
                availableTimeMinutes = preset.durationMinutes,
                niche = "${preset.title} • ${preset.recommendedDays}x/sem"
            )
        }
        _workouts.value = ExerciseCatalog.generateProgram(_onboardingState.value)
        _meals.value = NutritionCatalog.dailyPlanForGoal(preset.goal)
        _selectedWorkoutIndex.value = 0
        _planBannerMessage.value = "Plano '${preset.title}' ativado!"
        logAction("Plano Ativado", preset.title)
    }

    fun addExerciseToTodayWorkout(exercise: ExerciseItem) {
        val targetIdx = _selectedWorkoutIndex.value
        _workouts.update { list ->
            list.mapIndexed { idx, day ->
                if (idx != targetIdx) day
                else if (day.exercises.any { it.id == exercise.id }) day
                else day.copy(exercises = day.exercises + exercise)
            }
        }
        _planBannerMessage.value = "${exercise.name} adicionado ao treino de hoje."
        logAction("Biblioteca", "Exercício adicionado: ${exercise.name}")
    }

    fun swapExerciseInWorkout(dayIndex: Int, exerciseIndex: Int, replacement: ExerciseItem) {
        _workouts.update { list ->
            list.mapIndexed { dIdx, day ->
                if (dIdx != dayIndex) day else day.copy(exercises = day.exercises.mapIndexed { eIdx, ex -> if (eIdx == exerciseIndex) replacement.copy(sets = ex.sets, restSeconds = ex.restSeconds) else ex })
            }
        }
        logAction("Troca de Exercício", "Alterado para ${replacement.name}")
    }

    fun getLastLoggedSet(exerciseId: String): SetLogEntity? = _setLogs.value.firstOrNull { it.exerciseId == exerciseId }

    fun logCompletedSet(exercise: ExerciseItem, weightKg: Float, reps: Int, workoutDayNumber: Int) {
        val safeW = weightKg.coerceAtLeast(0f); val safeR = reps.coerceAtLeast(1)
        val previousBest = _setLogs.value
            .filter { it.exerciseId == exercise.id }
            .maxOfOrNull { it.weightKg } ?: 0f
        if (safeW > 0f && previousBest > 0f && safeW > previousBest) {
            val weightText = if (safeW % 1f == 0f) "${safeW.toInt()}" else String.format("%.1f", safeW)
            val prMsg = "🏆 Novo Recorde! Você nunca levantou tanto peso no ${exercise.name}: $weightText kg!"
            _latestPrBanner.value = prMsg
            pushNotification("STUDENT", "Novo Recorde Pessoal!", prMsg, "WORKOUT")
        }
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertSetLog(SetLogEntity(exerciseId = exercise.id, exerciseName = exercise.name, muscleGroup = exercise.muscleGroup.name, weightKg = safeW, reps = safeR, volumeKg = safeW * safeR, workoutDayNumber = workoutDayNumber, timestampMs = System.currentTimeMillis()))
            dao.insertActivityLog(ActivityLogEntity(action = "Série Registada", detail = "${exercise.name}: $safeW kg × $safeR", dateTimeLabel = nowLabel(), timestampMs = System.currentTimeMillis()))
        }
    }

    fun finishWorkoutSession(
        day: WorkoutDay, totalVolumeKg: Float, totalSets: Int,
        durationMinutes: Int, fatigueRating: Int, feedbackNote: String = ""
    ) {
        val studentName = _onboardingState.value.userName.ifBlank { "Aluno" }
        val safeDuration = durationMinutes.coerceAtLeast(1)
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertWorkoutHistory(WorkoutHistoryEntity(dayNumber = day.dayNumber, title = day.title, totalVolumeKg = totalVolumeKg, totalSets = totalSets, durationMinutes = safeDuration, fatigueRating = fatigueRating, dateLabel = todayDateLabel(), timestampMs = System.currentTimeMillis()))
            dao.insertActivityLog(ActivityLogEntity(action = "Treino Concluído", detail = "${day.title} • ${totalVolumeKg.toInt()} kg • ${feedbackNote.ifBlank { "esforço $fatigueRating/5" }}", dateTimeLabel = nowLabel(), timestampMs = System.currentTimeMillis()))
            _currentUserUid.value?.let { uid ->
                firestoreRepo.saveWorkoutLog(uid, day.title, safeDuration, nowLabel())
            }
        }
        if (!prefs.getBoolean("first_workout_logged", false)) {
            prefs.edit().putBoolean("first_workout_logged", true).apply()
            incrementFunnelEvent("funnel_first_workout", "first_workout_completed", "${day.title} • ${totalVolumeKg.toInt()} kg")
        }
        val isPain = feedbackNote.contains("dor", ignoreCase = true) || feedbackNote.contains("pesado", ignoreCase = true)
        val hasTrainerLink = _onboardingState.value.linkedTrainerCode.isNotBlank() ||
            _onboardingState.value.accountType == AccountType.TRAINER
        if (hasTrainerLink) {
            pushNotification(
                recipientRole = "TRAINER",
                title = if (isPain) "Alerta de treino: $studentName" else "$studentName concluiu o treino",
                message = "${day.title} • ${totalVolumeKg.toInt()} kg${if (feedbackNote.isNotBlank()) " • \"$feedbackNote\"" else ""}",
                category = if (isPain) "PAIN" else "WORKOUT"
            )
            _planBannerMessage.value = if (isPain) "Feedback enviado ao teu Personal Trainer." else "Treino concluído e notificado ao treinador!"
        } else {
            pushNotification(
                recipientRole = "STUDENT",
                title = "Treino concluído!",
                message = "${day.title} • ${totalVolumeKg.toInt()} kg registados no teu histórico.",
                category = "WORKOUT"
            )
            _planBannerMessage.value = "Treino concluído e registado no teu histórico!"
        }
    }

    fun addCheckIn(weight: Float, water: Int, sleep: Float, energy: Int, adhered: Boolean) {
        updateOnboarding { it.copy(currentWeightKg = weight) }
        val entry = DailyCheckIn("Hoje", weight, water, sleep, energy, adhered)
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertCheckIn(CheckInEntity("Hoje", weight, water, sleep, energy, adhered, System.currentTimeMillis()))
            dao.insertActivityLog(ActivityLogEntity(action = "Check-in Diário", detail = "$weight kg • $water copos • ${sleep}h sono", dateTimeLabel = nowLabel(), timestampMs = System.currentTimeMillis()))
            _currentUserUid.value?.let { uid ->
                firestoreRepo.saveCheckIn(uid, entry)
            }
        }
    }

    fun addBodyMeasurement(weightKg: Float, waistCm: Float, chestCm: Float, armCm: Float, hipCm: Float, thighCm: Float) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertMeasurement(BodyMeasurementEntity(dateLabel = todayDateLabel(), weightKg = weightKg, waistCm = waistCm, chestCm = chestCm, armCm = armCm, hipCm = hipCm, thighCm = thighCm, timestampMs = System.currentTimeMillis()))
            dao.insertActivityLog(ActivityLogEntity(action = "Medidas Corporais", detail = "Peso $weightKg kg • Cintura $waistCm cm", dateTimeLabel = nowLabel(), timestampMs = System.currentTimeMillis()))
        }
    }

    fun savePrivateProgressPhoto(label: String, sourceUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val photosDir = File(context.filesDir, "progress_photos").apply { mkdirs() }
                val destFile = File(photosDir, "${label.lowercase()}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input -> destFile.outputStream().use { out -> input.copyTo(out) } }
                if (destFile.exists() && destFile.length() > 0L) {
                    dao.deletePhotosByLabel(label)
                    dao.insertProgressPhoto(ProgressPhotoEntity(label = label, filePath = destFile.absolutePath, dateLabel = todayDateLabel(), timestampMs = System.currentTimeMillis()))
                    dao.insertActivityLog(ActivityLogEntity(action = "Foto Privada", detail = "Foto '$label' guardada localmente", dateTimeLabel = nowLabel(), timestampMs = System.currentTimeMillis()))
                }
            } catch (e: Exception) { Log.e(TAG, "Failed saving photo", e) }
        }
    }

    fun toggleMealCompleted(mealId: String) {
        _meals.update { list -> list.map { if (it.id == mealId) it.copy(isCompleted = !it.isCompleted) else it } }
        _meals.value.firstOrNull { it.id == mealId }?.let { logAction("Nutrição", "${it.title} ${if (it.isCompleted) "marcada" else "desmarcada"}") }
    }

    fun addMealToTodayPlan(recipe: MealItem) {
        val uniqueId = "${recipe.id}_${System.currentTimeMillis()}"
        _meals.update { list ->
            if (list.any { it.title == recipe.title }) list
            else list + recipe.copy(id = uniqueId, isCompleted = false)
        }
        _planBannerMessage.value = "'${recipe.title}' adicionado ao teu plano de hoje!"
        logAction("Nutrição", "Receita adicionada: ${recipe.title}")
    }

    // Outdoor GPS Run / Walk / Trail / Cycling Tracking
    fun selectOutdoorActivityType(type: OutdoorActivityType) {
        _liveOutdoor.update { cur ->
            if (cur.isTracking) cur else cur.copy(activityType = type)
        }
    }

    fun startOutdoorTracking(type: OutdoorActivityType) {
        _liveOutdoor.value = LiveOutdoorTrackingState(
            isTracking = true,
            isPaused = false,
            activityType = type,
            points = emptyList(),
            distanceMeters = 0f,
            elapsedSeconds = 0,
            elevationGainM = 0f,
            currentSpeedKmh = 0f,
            hasGpsSignal = false
        )
        logAction("GPS", "Iniciada monitorização: ${type.labelPt}")
    }

    fun pauseOutdoorTracking() {
        _liveOutdoor.update { if (it.isTracking) it.copy(isPaused = true) else it }
    }

    fun resumeOutdoorTracking() {
        _liveOutdoor.update { if (it.isTracking) it.copy(isPaused = false) else it }
    }

    fun tickOutdoorTimer() {
        _liveOutdoor.update { cur ->
            if (cur.isTracking && !cur.isPaused) cur.copy(elapsedSeconds = cur.elapsedSeconds + 1) else cur
        }
    }

    fun onOutdoorLocationFix(lat: Double, lng: Double, altitudeM: Double, speedMps: Float) {
        _liveOutdoor.update { cur ->
            if (!cur.isTracking || cur.isPaused) return@update cur
            val newPt = TrackPoint(lat = lat, lng = lng, altitudeM = altitudeM, timestampMs = System.currentTimeMillis(), speedMps = speedMps)
            val prev = cur.points.lastOrNull()
            val deltaMeters = if (prev != null) Track3DProjector.haversineMeters(prev, newPt) else 0f
            // Filter GPS jitter (< 2m) or impossible jumps (> 120m per tick)
            if (prev != null && (deltaMeters < 2.0f || deltaMeters > 120f)) {
                return@update cur.copy(hasGpsSignal = true, currentSpeedKmh = (speedMps * 3.6f).coerceAtLeast(0f))
            }
            val elevDelta = if (cur.lastAltitudeM != null && altitudeM > cur.lastAltitudeM) {
                (altitudeM - cur.lastAltitudeM).toFloat().coerceAtMost(25f)
            } else 0f

            cur.copy(
                points = cur.points + newPt,
                distanceMeters = cur.distanceMeters + deltaMeters,
                elevationGainM = cur.elevationGainM + elevDelta,
                currentSpeedKmh = (speedMps * 3.6f).coerceAtLeast(0f),
                hasGpsSignal = true,
                lastAltitudeM = altitudeM
            )
        }
    }

    fun finishOutdoorTracking(customTitle: String = ""): OutdoorSession? {
        val cur = _liveOutdoor.value
        if (!cur.isTracking) return null
        val safeDuration = cur.elapsedSeconds.coerceAtLeast(1)
        val distM = cur.distanceMeters
        val paceSec = if (distM >= 20f) ((safeDuration / (distM / 1000f)).toInt()).coerceIn(90, 3600) else 0
        val weight = _onboardingState.value.currentWeightKg.coerceIn(40f, 180f)
        val kcal = ((cur.activityType.metValue * weight * (safeDuration / 3600f))).toInt().coerceAtLeast(1)
        val title = customTitle.trim().ifBlank { "${cur.activityType.labelPt} ${todayDateLabel()}" }
        val now = System.currentTimeMillis()
        val session = OutdoorSession(
            activityType = cur.activityType,
            title = title,
            distanceMeters = distM,
            durationSeconds = safeDuration,
            avgPaceSecPerKm = paceSec,
            elevationGainM = cur.elevationGainM,
            calories = kcal,
            dateLabel = todayDateLabel(),
            points = cur.points,
            timestampMs = now
        )
        _liveOutdoor.value = LiveOutdoorTrackingState(activityType = cur.activityType)
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertOutdoorSession(
                OutdoorSessionEntity(
                    activityType = session.activityType.name,
                    title = session.title,
                    distanceMeters = session.distanceMeters,
                    durationSeconds = session.durationSeconds,
                    avgPaceSecPerKm = session.avgPaceSecPerKm,
                    elevationGainM = session.elevationGainM,
                    calories = session.calories,
                    dateLabel = session.dateLabel,
                    routeSerialized = OutdoorSession.serializePoints(session.points),
                    timestampMs = now
                )
            )
            dao.insertActivityLog(
                ActivityLogEntity(
                    action = session.activityType.labelPt,
                    detail = "${String.format("%.2f", session.distanceKm)} km • ${session.formattedDuration()}",
                    dateTimeLabel = nowLabel(),
                    timestampMs = now
                )
            )
        }
        _planBannerMessage.value = "${session.activityType.labelPt} guardada (${String.format("%.2f", session.distanceKm)} km)!"
        return session
    }

    fun discardOutdoorTracking() {
        val act = _liveOutdoor.value.activityType
        _liveOutdoor.value = LiveOutdoorTrackingState(activityType = act)
    }

    fun deleteOutdoorSession(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteOutdoorSession(id) }
    }

    fun toggleReminder(reminderId: String) {
        _reminders.update { list -> list.map { if (it.id == reminderId) it.copy(enabled = !it.enabled) else it } }
        _reminders.value.firstOrNull { it.id == reminderId }?.let { logAction("Lembrete", "${it.title}: ${if (it.enabled) "ativo" else "inativo"}") }
    }

    // Google Sign-In & Google Sign-Up (via CredentialManager + Firebase Auth)
    fun loginWithGoogleAccount(email: String, displayName: String?, uid: String = "") {
        clearReviewerDemoDataIfPresent()
        val cleanEmail = email.trim()
        val cleanUid = uid.trim()
        val admin = checkIsSystemAdmin(cleanEmail)
        _userEmail.value = cleanEmail
        _currentUserUid.value = cleanUid.ifBlank { null }
        _isLoggedIn.value = true
        _isSystemAdmin.value = admin
        val previouslyOnboarded = prefs.getBoolean(accountOnboardedKey(cleanEmail), false)
        prefs.edit()
            .putString("user_email", cleanEmail)
            .apply {
                if (cleanUid.isNotBlank()) putString(KEY_FIREBASE_UID, cleanUid) else remove(KEY_FIREBASE_UID)
            }
            .putBoolean(KEY_SESSION_VERIFIED, true)
            .putBoolean(KEY_ONBOARDED, previouslyOnboarded)
            .remove(KEY_REVIEWER_VERIFIED)
            .apply()
        val resolvedAccountType = if (admin) {
            AccountType.ADMIN
        } else {
            runCatching {
                AccountType.valueOf(prefs.getString(accountTypeKey(cleanEmail), AccountType.STUDENT.name) ?: AccountType.STUDENT.name)
            }.getOrDefault(AccountType.STUDENT).let { if (it == AccountType.ADMIN) AccountType.STUDENT else it }
        }
        val resolvedName = displayName?.takeIf { it.isNotBlank() }
            ?: prefs.getString(accountNameKey(cleanEmail), null)
            ?: cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        prefs.edit().putString(accountNameKey(cleanEmail), resolvedName).apply()
        updateOnboarding { cur ->
            cur.copy(
                userName = resolvedName,
                accountType = resolvedAccountType
            )
        }
        logAction("Sessão Google", "Entrada como $cleanEmail")
        _planBannerMessage.value = if (admin) "Sessão de Administrador ($cleanEmail) iniciada." else "Sessão Google iniciada."
        if (cleanUid.isNotBlank()) {
            startFirestoreClientSync(cleanUid)
            hydrateOrCreateGoogleUserProfile(cleanUid, cleanEmail, resolvedName, previouslyOnboarded)
        } else {
            routeAfterAuthentication(forceOnboarded = previouslyOnboarded)
        }
    }

    private fun hydrateOrCreateGoogleUserProfile(
        uid: String,
        email: String,
        resolvedName: String,
        localOnboarded: Boolean
    ) {
        viewModelScope.launch {
            val remote = firestoreRepo.fetchUserProfile(uid)
            if (remote != null) {
                val remoteOnboarded = remote.onboarded || localOnboarded
                val goal = runCatching { TrainingGoal.valueOf(remote.trainingGoal) }.getOrDefault(_onboardingState.value.trainingGoal)
                val equip = runCatching { EquipmentLocation.valueOf(remote.equipmentLocation) }.getOrDefault(_onboardingState.value.equipmentLocation)
                val level = runCatching { ExperienceLevel.valueOf(remote.experienceLevel) }.getOrDefault(_onboardingState.value.experienceLevel)
                val remoteAcc = runCatching { AccountType.valueOf(remote.accountType) }.getOrDefault(AccountType.STUDENT)
                val safeAcc = if (remoteAcc == AccountType.ADMIN && !checkIsSystemAdmin(email)) AccountType.STUDENT else remoteAcc

                updateOnboarding { cur ->
                    cur.copy(
                        userName = remote.displayName.ifBlank { resolvedName },
                        accountType = safeAcc,
                        trainingGoal = goal,
                        goal = goal.labelPt,
                        equipmentLocation = equip,
                        equipment = equip.labelPt,
                        experienceLevel = level,
                        level = level.labelPt,
                        daysPerWeek = remote.daysPerWeek.coerceIn(2, 6),
                        currentWeightKg = remote.currentWeightKg.toFloat(),
                        targetWeightKg = remote.targetWeightKg.toFloat(),
                        heightCm = remote.heightCm,
                        age = remote.age
                    )
                }
                val accent = AppAccent.fromCode(remote.accentHex)
                updateProfilePrefs { it.copy(accentHex = accent.code, themeMode = if (remote.themeMode == "dark") "dark" else "light") }
                val remoteTier = runCatching { SubscriptionTier.valueOf(remote.subscriptionTier) }.getOrDefault(SubscriptionTier.FREE)
                if (remoteTier != SubscriptionTier.FREE) {
                    _subscriptionTier.value = remoteTier
                    _subscriptionStatus.value = SubscriptionStatus.PRO_ACTIVE
                    prefs.edit().putString("sub_tier", remoteTier.name).putString("sub_status", SubscriptionStatus.PRO_ACTIVE.key).apply()
                }
                prefs.edit().putBoolean(KEY_ONBOARDED, remoteOnboarded).putBoolean(accountOnboardedKey(email), remoteOnboarded).apply()
                _workouts.value = ExerciseCatalog.generateProgram(_onboardingState.value)
                routeAfterAuthentication(forceOnboarded = remoteOnboarded)
            } else {
                syncCurrentProfileToFirestore(onboarded = localOnboarded)
                routeAfterAuthentication(forceOnboarded = localOnboarded)
            }
        }
    }

    private fun syncCurrentProfileToFirestore(onboarded: Boolean) {
        val uid = _currentUserUid.value ?: return
        val email = _userEmail.value ?: return
        val state = _onboardingState.value
        val p = _profilePrefs.value
        viewModelScope.launch(Dispatchers.IO) {
            firestoreRepo.upsertUserProfile(
                uid = uid,
                email = email,
                displayName = state.userName,
                accountType = state.accountType,
                subscriptionTier = _subscriptionTier.value,
                subscriptionStatus = _subscriptionStatus.value,
                onboarded = onboarded,
                onboarding = state,
                profilePrefs = p
            )
        }
    }

    fun registerNormalAccount(email: String, name: String, password: String = ""): String? {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return "Introduz um e-mail válido para continuar."
        }
        if (cleanEmail.equals(REVIEW_TEST_EMAIL, ignoreCase = true) || prefs.contains(passwordHashKey(cleanEmail))) {
            return "Este e-mail já está registado. Usa o separador Entrar."
        }
        clearReviewerDemoDataIfPresent()
        val admin = checkIsSystemAdmin(cleanEmail)
        _userEmail.value = cleanEmail
        _currentUserUid.value = null
        _isLoggedIn.value = true
        _isSystemAdmin.value = admin
        val editor = prefs.edit()
            .putString("user_email", cleanEmail)
            .remove(KEY_FIREBASE_UID)
            .putBoolean(KEY_SESSION_VERIFIED, true)
            .putBoolean(KEY_ONBOARDED, false)
            .putBoolean(accountOnboardedKey(cleanEmail), false)
            .remove(KEY_REVIEWER_VERIFIED)
        if (password.isNotEmpty()) {
            editor.putString(passwordHashKey(cleanEmail), sha256Hex("$PASSWORD_SALT${cleanEmail.lowercase()}:$password"))
        }
        val cleanName = name.trim().ifBlank { cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() } }
        editor.putString(accountNameKey(cleanEmail), cleanName)
        editor.apply()
        updateOnboarding {
            it.copy(
                userName = cleanName,
                accountType = if (admin) AccountType.ADMIN else AccountType.STUDENT
            )
        }
        logAction("Conta Criada", cleanEmail)
        _planBannerMessage.value = "Conta registada com sucesso."
        routeAfterAuthentication(forceOnboarded = false)
        return null
    }

    fun loginWithEmailPassword(email: String, password: String): String? {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return "Introduz um e-mail válido para continuar."
        }
        if (password.isBlank()) {
            return "Introduz a palavra-passe para entrar."
        }
        // Full-access Google Play review account verified via salted SHA-256 digest
        if (cleanEmail.equals(REVIEW_TEST_EMAIL, ignoreCase = true)) {
            if (!matchesConstantTimeHex(sha256Hex("$PASSWORD_SALT$password"), REVIEW_PASS_SHA256)) {
                return "Palavra-passe incorreta."
            }
            _userEmail.value = REVIEW_TEST_EMAIL
            _currentUserUid.value = null
            _isLoggedIn.value = true
            _isSystemAdmin.value = true
            _subscriptionTier.value = SubscriptionTier.TRAINER
            _subscriptionStatus.value = SubscriptionStatus.PRO_ACTIVE
            _showDay6Modal.value = false
            prefs.edit()
                .putString("user_email", REVIEW_TEST_EMAIL)
                .remove(KEY_FIREBASE_UID)
                .putBoolean(KEY_SESSION_VERIFIED, true)
                .putBoolean(KEY_REVIEWER_VERIFIED, true)
                .putBoolean(KEY_ONBOARDED, true)
                .putString("sub_tier", SubscriptionTier.TRAINER.name)
                .putString("sub_status", SubscriptionStatus.PRO_ACTIVE.key)
                .apply()
            seedReviewerDemoDataIfNeeded()
            updateOnboarding { it.copy(userName = "Avaliador", accountType = AccountType.STUDENT) }
            updateProfilePrefs { it.copy(parqCompleted = true, parqNeedsMedicalClearance = false) }
            logAction("Sessão Iniciada", "Conta de avaliação Google Play com acesso completo")
            _planBannerMessage.value = "Acesso completo ativado (Aluno, Personal Trainer e Admin)."
            _currentScreen.value = AppScreen.DASHBOARD
            return null
        }

        val savedHash = prefs.getString(passwordHashKey(cleanEmail), null)
            ?: return "Conta não encontrada neste dispositivo. Cria uma conta primeiro."
        val enteredHash = sha256Hex("$PASSWORD_SALT${cleanEmail.lowercase()}:$password")
        if (!matchesConstantTimeHex(enteredHash, savedHash)) {
            return "Palavra-passe incorreta."
        }

        clearReviewerDemoDataIfPresent()
        val admin = checkIsSystemAdmin(cleanEmail)
        val accountOnboarded = prefs.getBoolean(accountOnboardedKey(cleanEmail), prefs.getBoolean(KEY_ONBOARDED, false))
        val savedName = prefs.getString(accountNameKey(cleanEmail), null)
            ?: cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

        _userEmail.value = cleanEmail
        _currentUserUid.value = null
        _isLoggedIn.value = true
        _isSystemAdmin.value = admin
        prefs.edit()
            .putString("user_email", cleanEmail)
            .remove(KEY_FIREBASE_UID)
            .putBoolean(KEY_SESSION_VERIFIED, true)
            .putBoolean(KEY_ONBOARDED, accountOnboarded)
            .remove(KEY_REVIEWER_VERIFIED)
            .apply()
        val savedAccountType = if (admin) {
            AccountType.ADMIN
        } else {
            runCatching {
                AccountType.valueOf(prefs.getString(accountTypeKey(cleanEmail), AccountType.STUDENT.name) ?: AccountType.STUDENT.name)
            }.getOrDefault(AccountType.STUDENT).let { if (it == AccountType.ADMIN) AccountType.STUDENT else it }
        }
        updateOnboarding { cur ->
            cur.copy(
                userName = savedName,
                accountType = savedAccountType
            )
        }
        logAction("Sessão Iniciada", "Entrada como $cleanEmail")
        _planBannerMessage.value = if (admin) "Sessão de Administrador iniciada." else "Sessão iniciada com sucesso."
        routeAfterAuthentication(forceOnboarded = accountOnboarded)
        return null
    }

    private fun passwordHashKey(email: String): String =
        "pwd_hash_${sha256Hex(email.trim().lowercase()).take(16)}"

    private fun accountOnboardedKey(email: String): String =
        "account_onboarded_${sha256Hex(email.trim().lowercase()).take(16)}"

    private fun accountNameKey(email: String): String =
        "account_name_${sha256Hex(email.trim().lowercase()).take(16)}"

    private fun accountTypeKey(email: String): String =
        "account_type_${sha256Hex(email.trim().lowercase()).take(16)}"

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun matchesConstantTimeHex(actual: String, expected: String): Boolean =
        MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expected.toByteArray(Charsets.UTF_8)
        )

    private fun routeAfterAuthentication(forceOnboarded: Boolean? = null) {
        if (_currentScreen.value == AppScreen.AUTH_GATE) {
            val onboarded = forceOnboarded ?: prefs.getBoolean(KEY_ONBOARDED, false)
            _currentScreen.value = if (onboarded) {
                if (_onboardingState.value.accountType == AccountType.TRAINER) AppScreen.ADMIN_DASHBOARD else AppScreen.DASHBOARD
            } else {
                AppScreen.ONBOARDING
            }
        }
    }

    fun logout() {
        val wasReviewer = isReviewerSessionActive()
        firestoreClientsJob?.cancel()
        firestoreClientsJob = null
        _userEmail.value = null
        _currentUserUid.value = null
        _isLoggedIn.value = false
        _isSystemAdmin.value = false
        _onboardingState.update { it.copy(accountType = AccountType.STUDENT) }
        if (wasReviewer) {
            clearReviewerDemoDataIfPresent()
            _subscriptionTier.value = SubscriptionTier.FREE
            _subscriptionStatus.value = SubscriptionStatus.TRIAL_ACTIVE
            prefs.edit().remove("sub_tier").remove("sub_status").apply()
        }
        _stripeUiState.update {
            it.copy(isLoading = false, launchUrl = null, pendingSessionId = null, statusMessage = null)
        }
        prefs.edit()
            .remove("user_email")
            .remove(KEY_FIREBASE_UID)
            .remove(KEY_SESSION_VERIFIED)
            .remove(KEY_REVIEWER_VERIFIED)
            .remove(KEY_ONBOARDED)
            .remove("account_type")
            .remove(KEY_PENDING_STRIPE_SESSION)
            .remove(KEY_PENDING_STRIPE_PLAN)
            .remove(KEY_PENDING_STRIPE_ANNUAL)
            .apply()
        viewModelScope.launch {
            GoogleAuthHelper.signOutGoogle(getApplication())
        }
        logAction("Sessão Terminada", "Utilizador saiu da conta")
        _currentScreen.value = AppScreen.AUTH_GATE
    }

    // Exclusive System Admin verification
    fun checkIsSystemAdmin(email: String?): Boolean =
        email?.trim()?.equals(SYSTEM_ADMIN_EMAIL, ignoreCase = true) == true

    private fun loadProfilePrefs(): UserProfilePrefs {
        val daysCsv = prefs.getString("commitment_days", "MON,WED,FRI") ?: "MON,WED,FRI"
        val days = daysCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
        return UserProfilePrefs(
            themeMode = prefs.getString("theme_mode", "light") ?: "light",
            accentHex = prefs.getString("accent_color", AppAccent.ORANGE.code) ?: AppAccent.ORANGE.code,
            photoPath = prefs.getString("photo_path", null),
            sex = prefs.getString("profile_sex", "Outro") ?: "Outro",
            dietaryRestrictions = prefs.getString("diet_restrictions", "Nenhuma") ?: "Nenhuma",
            injuries = prefs.getString("profile_injuries", "Nenhuma") ?: "Nenhuma",
            commitmentDays = days.ifEmpty { listOf("MON", "WED", "FRI") },
            commitmentTime = prefs.getString("commitment_time", "18:00") ?: "18:00",
            sharePhotosWithTrainer = prefs.getBoolean("share_photos_trainer", true),
            shareWeightWithTrainer = prefs.getBoolean("share_weight_trainer", true),
            dailyWorkoutDone = prefs.getBoolean("daily_workout_${todayDateLabel()}", false),
            dailyDietDone = prefs.getBoolean("daily_diet_${todayDateLabel()}", false),
            dailyWaterDone = prefs.getBoolean("daily_water_${todayDateLabel()}", false),
            parqCompleted = prefs.getBoolean("parq_completed", false),
            parqNeedsMedicalClearance = prefs.getBoolean("parq_medical_clearance", false),
            healthConnectLinked = prefs.getBoolean("health_connect_linked", false),
            showRankingOptIn = prefs.getBoolean("show_ranking_opt_in", false)
        )
    }

    private fun saveProfilePrefs(p: UserProfilePrefs) {
        prefs.edit().apply {
            putString("theme_mode", p.themeMode)
            putString("accent_color", p.accentHex)
            if (p.photoPath != null) putString("photo_path", p.photoPath) else remove("photo_path")
            putString("profile_sex", p.sex)
            putString("diet_restrictions", p.dietaryRestrictions)
            putString("profile_injuries", p.injuries)
            putString("commitment_days", p.commitmentDays.joinToString(","))
            putString("commitment_time", p.commitmentTime)
            putBoolean("share_photos_trainer", p.sharePhotosWithTrainer)
            putBoolean("share_weight_trainer", p.shareWeightWithTrainer)
            putBoolean("daily_workout_${todayDateLabel()}", p.dailyWorkoutDone)
            putBoolean("daily_diet_${todayDateLabel()}", p.dailyDietDone)
            putBoolean("daily_water_${todayDateLabel()}", p.dailyWaterDone)
            putBoolean("parq_completed", p.parqCompleted)
            putBoolean("parq_medical_clearance", p.parqNeedsMedicalClearance)
            putBoolean("health_connect_linked", p.healthConnectLinked)
            putBoolean("show_ranking_opt_in", p.showRankingOptIn)
            apply()
        }
    }

    fun setThemeMode(mode: String) {
        _profilePrefs.update { cur -> cur.copy(themeMode = if (mode == "dark") "dark" else "light").also { saveProfilePrefs(it) } }
        syncCurrentProfileToFirestore(onboarded = prefs.getBoolean(KEY_ONBOARDED, false))
        logAction("Tema", "Modo alterado para $mode")
    }

    fun setAccentColor(accent: AppAccent) {
        _profilePrefs.update { cur -> cur.copy(accentHex = accent.code).also { saveProfilePrefs(it) } }
        syncCurrentProfileToFirestore(onboarded = prefs.getBoolean(KEY_ONBOARDED, false))
        logAction("Cor", "Destaque alterado para ${accent.labelPt}")
    }

    fun updateProfilePrefs(update: (UserProfilePrefs) -> UserProfilePrefs) {
        _profilePrefs.update { cur -> update(cur).also { saveProfilePrefs(it) } }
    }

    fun saveProfilePhoto(sourceUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val dir = File(context.filesDir, "profile").apply { mkdirs() }
                val dest = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input -> dest.outputStream().use { out -> input.copyTo(out) } }
                if (dest.exists() && dest.length() > 0L) {
                    updateProfilePrefs { it.copy(photoPath = dest.absolutePath) }
                    logAction("Perfil", "Foto de perfil atualizada")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed saving photo", e)
            }
        }
    }

    fun toggleDailyHabit(habit: String) {
        val target = _onboardingState.value.targetWeightKg.toInt()
        updateProfilePrefs { p ->
            when (habit) {
                "workout" -> p.copy(dailyWorkoutDone = !p.dailyWorkoutDone)
                "diet" -> {
                    val next = !p.dailyDietDone
                    if (next) _planBannerMessage.value = "Mandou bem na alimentação hoje! Mais perto da sua meta de $target kg."
                    p.copy(dailyDietDone = next)
                }
                "water" -> p.copy(dailyWaterDone = !p.dailyWaterDone)
                else -> p
            }
        }
        logAction("Hábito Diário", "$habit alternado")
    }

    fun getMissedCommitmentNudge(): String? {
        val p = _profilePrefs.value
        if (p.dailyWorkoutDone) return null
        val cal = java.util.Calendar.getInstance()
        val dayKey = when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
            java.util.Calendar.MONDAY -> "MON"
            java.util.Calendar.TUESDAY -> "TUE"
            java.util.Calendar.WEDNESDAY -> "WED"
            java.util.Calendar.THURSDAY -> "THU"
            java.util.Calendar.FRIDAY -> "FRI"
            java.util.Calendar.SATURDAY -> "SAT"
            else -> "SUN"
        }
        if (dayKey !in p.commitmentDays) return null
        val parts = p.commitmentTime.split(":")
        val targetHour = parts.getOrNull(0)?.toIntOrNull() ?: 18
        val currentHour = cal.get(java.util.Calendar.HOUR_OF_DAY)
        return if (currentHour >= targetHour + 2) {
            val name = _onboardingState.value.userName.ifBlank { "campeão" }
            "Ei $name, você prometeu treinar hoje às ${p.commitmentTime}! Ainda dá tempo de fazer 20 minutos para manter a sequência de ${_workoutHistory.value.size} treinos."
        } else null
    }

    fun getAdaptiveWorkoutSuggestion(): String? {
        val latest = _checkIns.value.firstOrNull() ?: return null
        return if (latest.sleepHours < 6.5f || latest.energyLevel <= 2) {
            "Dia corrido ou pouco sono? Que tal trocar o treino pesado por um treino rápido de 25 minutos ou mobilidade?"
        } else null
    }

    fun sendTrainerCustomReminder(client: ClientProfile, message: String) {
        val clean = message.trim()
        if (clean.isBlank()) return
        pushNotification("STUDENT", "Incentivo do Personal Trainer", "${client.name}: $clean", "WORKOUT")
        _planBannerMessage.value = "Lembrete enviado para ${client.name}!"
    }

    fun saveParqAnswers(answers: List<Boolean>) {
        val needsClearance = answers.any { it }
        updateProfilePrefs { it.copy(parqCompleted = true, parqNeedsMedicalClearance = needsClearance) }
        logAction("PAR-Q", if (needsClearance) "Concluído (recomendada avaliação médica)" else "Concluído (apto para iniciar)")
        if (needsClearance) {
            pushNotification(
                "STUDENT",
                "Atenção à sua segurança física",
                "Recomendamos avaliação ou liberação médica antes de realizar treinos de alta intensidade.",
                "SYSTEM"
            )
        }
    }

    fun setHealthConnectLinked(linked: Boolean) {
        updateProfilePrefs { it.copy(healthConnectLinked = linked) }
        logAction("Saúde", if (linked) "Google Health Connect conectado" else "Google Health Connect desconectado")
    }

    fun setShowRankingOptIn(optIn: Boolean) {
        updateProfilePrefs { it.copy(showRankingOptIn = optIn) }
    }

    fun deleteAccountAndResetData() {
        val context = getApplication<Application>()
        val uidToDelete = _currentUserUid.value
        firestoreClientsJob?.cancel()
        firestoreClientsJob = null
        prefs.edit().clear().apply()
        viewModelScope.launch(Dispatchers.IO) {
            if (!uidToDelete.isNullOrBlank()) {
                runCatching { firestoreRepo.deleteUserAccountDocument(uidToDelete) }
            }
            GoogleAuthHelper.signOutGoogle(context)
            runCatching { db.clearAllTables() }
            runCatching { File(context.filesDir, "profile").deleteRecursively() }
            runCatching { File(context.filesDir, "progress_photos").deleteRecursively() }
        }
        _userEmail.value = null
        _currentUserUid.value = null
        _isLoggedIn.value = false
        _isSystemAdmin.value = false
        _subscriptionTier.value = SubscriptionTier.FREE
        _subscriptionStatus.value = SubscriptionStatus.TRIAL_ACTIVE
        _profilePrefs.value = UserProfilePrefs()
        _onboardingState.value = OnboardingState()
        _funnelSnapshot.value = FunnelSnapshot()
        _clients.value = emptyList()
        _trainers.value = emptyList()
        _officialPrograms.value = emptyList()
        _billingTransactions.value = emptyList()
        _latestPrBanner.value = null
        _currentScreen.value = AppScreen.AUTH_GATE
        _planBannerMessage.value = "Conta e todos os dados foram eliminados deste dispositivo."
    }

    fun confirmSecureCheckout(planKey: String) {
        val tier = if (planKey == "trainer") SubscriptionTier.TRAINER else SubscriptionTier.PRO
        val annual = _stripeUiState.value.pendingAnnual
        val amount = when {
            tier == SubscriptionTier.TRAINER -> 39.99
            annual -> 129.0
            else -> 17.99
        }
        val planLabel = when {
            tier == SubscriptionTier.TRAINER -> "Personal Trainer"
            annual -> "Pro Anual"
            else -> "Pro Mensal"
        }
        _subscriptionTier.value = tier
        _subscriptionStatus.value = SubscriptionStatus.PRO_ACTIVE
        _paywallMode.value = PaywallMode.MANAGE
        _showDay6Modal.value = false
        prefs.edit()
            .putString("sub_tier", tier.name)
            .putString("sub_status", SubscriptionStatus.PRO_ACTIVE.key)
            .remove(KEY_PENDING_STRIPE_SESSION)
            .remove(KEY_PENDING_STRIPE_PLAN)
            .remove(KEY_PENDING_STRIPE_ANNUAL)
            .apply()
        val now = System.currentTimeMillis()
        val customerName = _onboardingState.value.userName.ifBlank { _userEmail.value ?: "Utilizador" }
        val tx = BillingTransaction("stripe_$now", customerName, planLabel, amount, todayDateLabel(), "Pago")
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertBillingTransaction(
                BillingTransactionEntity(
                    id = tx.id,
                    customerName = tx.customerName,
                    planName = tx.planName,
                    amountUsd = tx.amountUsd,
                    dateLabel = tx.date,
                    status = tx.status,
                    timestampMs = now
                )
            )
        }
        _billingTransactions.update { listOf(tx) + it }
        incrementFunnelEvent("funnel_converted", "subscription_converted", "Plano $planKey ativado")
        syncCurrentProfileToFirestore(onboarded = prefs.getBoolean(KEY_ONBOARDED, false))
        if (tier == SubscriptionTier.TRAINER) {
            updateOnboarding { it.copy(accountType = AccountType.TRAINER) }
            pushNotification("TRAINER", "Plano Personal Trainer ativo", "Já podes gerir alunos, fichas e avaliações.", "PAYMENT")
            _currentScreen.value = AppScreen.ADMIN_DASHBOARD
        } else {
            pushNotification("STUDENT", "Plano Pro ativado", "Acesso completo desbloqueado.", "PAYMENT")
            _currentScreen.value = AppScreen.DASHBOARD
        }
    }

    fun cancelSubscription() {
        _subscriptionTier.value = SubscriptionTier.FREE
        _subscriptionStatus.value = SubscriptionStatus.FREE_LIMITED
        prefs.edit().putString("sub_tier", SubscriptionTier.FREE.name).putString("sub_status", SubscriptionStatus.FREE_LIMITED.key).apply()
        syncCurrentProfileToFirestore(onboarded = prefs.getBoolean(KEY_ONBOARDED, false))
        pushNotification("STUDENT", "Assinatura cancelada", "Continuas com acesso ao modo gratuito.", "PAYMENT")
        _planBannerMessage.value = "Assinatura recorrente cancelada. Continuas com acesso ao modo gratuito."
    }

    fun addClient(name: String, goal: String, weightKg: Float, targetWeightKg: Float, planType: String) {
        val now = System.currentTimeMillis()
        val newClient = ClientProfile(
            id = "client_$now", name = name.trim(), studentCode = "ALU-${(1000..9999).random()}",
            goal = goal.trim().ifBlank { "Perda de Peso / Definição" }, currentWeight = weightKg, targetWeight = targetWeightKg,
            adherencePercent = 100, streakDays = 1, planType = planType, lastCheckInDate = "Hoje", paymentStatus = PaymentStatus.PAID, daysSinceLastWorkout = 0
        )
        val isTrainerPlan = planType.contains("39.99") || planType.contains("59") || planType.contains("Treinador", ignoreCase = true) || planType.contains("Trainer", ignoreCase = true)
        val amount = if (isTrainerPlan) 39.99 else 17.99
        val tx = BillingTransaction("tx_$now", newClient.name, if (isTrainerPlan) "Personal Trainer" else "Pro Mensal", amount, todayDateLabel())
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertClient(
                ClientEntity(
                    id = newClient.id, name = newClient.name, studentCode = newClient.studentCode,
                    goal = newClient.goal, currentWeight = newClient.currentWeight, targetWeight = newClient.targetWeight,
                    adherencePercent = newClient.adherencePercent, streakDays = newClient.streakDays,
                    planType = newClient.planType, lastCheckInDate = newClient.lastCheckInDate,
                    trainerNotes = newClient.trainerNotes, paymentStatus = newClient.paymentStatus.name,
                    daysSinceLastWorkout = newClient.daysSinceLastWorkout, planExpiresLabel = newClient.planExpiresLabel,
                    monthlyFeeUsd = amount, timestampMs = now
                )
            )
            dao.upsertBillingTransaction(
                BillingTransactionEntity(
                    id = tx.id, customerName = tx.customerName, planName = tx.planName,
                    amountUsd = tx.amountUsd, dateLabel = tx.date, status = tx.status, timestampMs = now
                )
            )
            _currentUserUid.value?.let { uid ->
                firestoreRepo.saveTrainerClient(uid, newClient)
            }
        }
        _clients.update { listOf(newClient) + it }
        _billingTransactions.update { listOf(tx) + it }
        pushNotification("TRAINER", "Novo aluno vinculado", "${newClient.name} (${newClient.studentCode}) entrou na tua lista.", "SYSTEM")
    }

    fun updateClientNote(clientId: String, note: String, newTargetKg: Float) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateClientNote(clientId, note.trim(), newTargetKg)
        }
        _clients.update { list -> list.map { if (it.id == clientId) it.copy(trainerNotes = note.trim(), targetWeight = newTargetKg) else it } }
        pushNotification("STUDENT", "Meta atualizada pelo treinador", "Nova meta: $newTargetKg kg. $note", "WORKOUT")
    }
}
