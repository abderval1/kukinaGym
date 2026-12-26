package com.example

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.AccountType
import com.example.data.AppAccent
import com.example.data.BmiResult
import com.example.data.EquipmentLocation
import com.example.data.ExerciseCatalog
import com.example.data.FoodCategory
import com.example.data.NutritionCatalog
import com.example.data.OnboardingState
import com.example.data.OutdoorActivityType
import com.example.data.OutdoorSession
import com.example.data.PaymentStatus
import com.example.data.PaywallMode
import com.example.data.RevenueModel
import com.example.data.SubscriptionStatus
import com.example.data.SubscriptionTier
import com.example.data.TrackPoint
import com.example.data.TrainingGoal
import com.example.data.TrainingMethod
import com.example.data.WorkoutModality
import com.example.data.WorkoutProgramCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.Strings
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import com.example.util.OutdoorTrackVideoExporter
import com.example.util.Track3DProjector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LeanCoachViewModelTest {

    private lateinit var app: Application

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("leancoach_prefs", Application.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun allThirteenLanguages_provideCleanStrings() {
        assertEquals(13, AppLanguage.entries.size)
        AppLanguage.entries.forEach { lang ->
            val s = Strings.forLanguage(lang)
            assertTrue(s.navToday.isNotBlank())
            assertTrue(s.securePayment.isNotBlank())
            assertFalse(s.securePayment.contains("Stripe", ignoreCase = true))
        }
    }

    @Test
    fun cleanProductionStartup_hasZeroMockData_andNonGreenDefaultAccent() {
        val vm = LeanCoachViewModel(app)
        assertEquals(AppAccent.ORANGE.code, vm.profilePrefs.value.accentHex)
        assertTrue(vm.clients.value.isEmpty())
        assertTrue(vm.trainers.value.isEmpty())
        assertTrue(vm.officialPrograms.value.isEmpty())
        assertTrue(vm.billingTransactions.value.isEmpty())
        assertTrue(vm.workoutHistory.value.isEmpty())
        assertTrue(vm.checkIns.value.isEmpty())
        assertEquals(0, vm.funnelSnapshot.value.onboardingCompleted)
        assertEquals(0, vm.funnelSnapshot.value.trialStarted)
        assertEquals(0, vm.funnelSnapshot.value.firstWorkoutCompleted)
    }

    @Test
    fun bmiAndExerciseCatalog_workAccurately() {
        val bmi = BmiResult.calculate(70f, 175)
        assertEquals(22.86f, bmi.value, 0.1f)
        assertEquals("Peso saudável", bmi.categoryPt)

        (2..6).forEach { days ->
            val program = ExerciseCatalog.generateProgram(
                OnboardingState(trainingGoal = TrainingGoal.HYPERTROPHY, equipmentLocation = EquipmentLocation.FULL_GYM, daysPerWeek = days)
            )
            assertEquals(days, program.size)
        }
        assertEquals(133.3f, ExerciseCatalog.estimateOneRepMax(100f, 10), 0.5f)
        assertTrue(ExerciseCatalog.calculatePlatesPerSide(100f, 20f).isNotEmpty())
    }

    @Test
    fun offlineWeekCacheAndWhatsAppInvite_workCorrectly() {
        val vm = LeanCoachViewModel(app)
        assertFalse(vm.offlineWeekCached.value)
        vm.downloadWeeklyWorkoutOffline()
        assertTrue(vm.offlineWeekCached.value)

        val invite = vm.getWhatsAppInviteText()
        assertTrue(invite.contains(vm.onboardingState.value.trainerCode))
        assertTrue(invite.contains("Kukina Gym"))
    }

    @Test
    fun trainerBuilderRealClientAndAdminControls_workWithoutSeeds() {
        val vm = LeanCoachViewModel(app)
        assertTrue(vm.clients.value.isEmpty())

        vm.addClient("Sofia Martins", "Hipertrofia", 63f, 67f, "Pro ($17.99)")
        val firstClient = vm.clients.value.first()
        vm.updateClientPaymentStatus(firstClient.id, PaymentStatus.OVERDUE)
        assertEquals(PaymentStatus.OVERDUE, vm.clients.value.first().paymentStatus)

        vm.saveWorkoutTemplate(
            name = "Força Superior", goalLabel = "Força", method = TrainingMethod.DROP_SET,
            cadence = "3-1-1", exerciseName = "Supino Reto", sets = 4, reps = "8",
            restSeconds = 90, suggestedWeightKg = 60f, customVideoUri = null, applyToToday = true
        )
        assertEquals("Força Superior", vm.workouts.value.first().title)

        vm.updatePlanLimits(5, 80, true, RevenueModel.B2B2C)
        assertEquals(5, vm.planLimits.value.freeTrainerMaxStudents)
        assertEquals(RevenueModel.B2B2C, vm.planLimits.value.revenueModel)

        val programsBefore = vm.officialPrograms.value.size
        vm.addOfficialProgram("Resistência 6 Semanas", "Condicionamento", 6, 3)
        assertEquals(programsBefore + 1, vm.officialPrograms.value.size)
    }

    @Test
    fun onboardingClientNoteCheckoutAndCancel_workCorrectly() {
        val vm = LeanCoachViewModel(app)
        assertEquals(AppScreen.AUTH_GATE, vm.currentScreen.value)
        vm.navigateTo(AppScreen.DASHBOARD)
        assertEquals(AppScreen.AUTH_GATE, vm.currentScreen.value)

        assertNull(vm.registerNormalAccount("sofia@example.com", "Sofia", "senha123"))
        assertEquals(AppScreen.ONBOARDING, vm.currentScreen.value)

        // Duplicate registration must be rejected
        assertNotNull(vm.registerNormalAccount("sofia@example.com", "Sofia 2", "senha123"))

        vm.updateOnboarding { it.copy(userName = "Sofia", daysPerWeek = 3) }
        vm.completeOnboardingAndBuildPlan()
        assertEquals(AppScreen.SUBSCRIPTION, vm.currentScreen.value)
        assertEquals(PaywallMode.ENTRY_DAY0, vm.paywallMode.value)

        vm.startSevenDayTrial(annual = true)
        assertEquals(AppScreen.DASHBOARD, vm.currentScreen.value)
        assertEquals(SubscriptionStatus.TRIAL_ACTIVE, vm.subscriptionStatus.value)

        vm.addClient("Inês Rocha", "Perder barriga", 65.5f, 60.0f, "Treinador ($39.99)")
        val added = vm.clients.value.first()
        assertNotNull(added.studentCode)
        vm.updateClientNote(added.id, "Excelente evolução!", 59.5f)
        assertEquals(59.5f, vm.clients.value.first().targetWeight, 0.01f)

        // Stripe cancel deep link must never unlock subscription
        vm.handleStripeReturnUri(Uri.parse("kukinagym://stripe-return?status=cancel&plan=trainer"))
        assertFalse(vm.isSubscribed)

        vm.confirmSecureCheckout("trainer")
        assertTrue(vm.isSubscribed)
        assertEquals(SubscriptionTier.TRAINER, vm.subscriptionTier.value)
        assertEquals(SubscriptionStatus.PRO_ACTIVE, vm.subscriptionStatus.value)
        assertEquals(39.99, vm.billingTransactions.value.first().amountUsd, 0.01)

        vm.cancelSubscription()
        assertFalse(vm.isSubscribed)
        assertEquals(SubscriptionTier.FREE, vm.subscriptionTier.value)
    }

    @Test
    fun trialLifecycleFunnel_progressesAcrossDays0To10() {
        val vm = LeanCoachViewModel(app)
        assertNull(vm.registerNormalAccount("funil@example.com", "Funil", "senha123"))
        vm.completeOnboardingAndBuildPlan()
        assertTrue(vm.funnelSnapshot.value.onboardingCompleted >= 1)

        vm.continueWithLimitedAccess()
        assertEquals(SubscriptionStatus.FREE_LIMITED, vm.subscriptionStatus.value)
        assertTrue(vm.funnelSnapshot.value.limitedAccessSelected >= 1)

        vm.setSimulatedTrialDay(5)
        assertEquals(2, vm.trialDaysRemaining.value)
        assertTrue(vm.canAccessProFeature())

        vm.setSimulatedTrialDay(6)
        assertTrue(vm.showDay6Modal.value)
        vm.dismissDay6Modal()
        assertFalse(vm.showDay6Modal.value)

        vm.setSimulatedTrialDay(8)
        assertEquals(SubscriptionStatus.FREE_EXPIRED, vm.subscriptionStatus.value)
        assertFalse(vm.canAccessProFeature())

        vm.setSimulatedTrialDay(10)
        assertEquals(10, vm.trialDayNumber.value)
    }

    @Test
    fun exclusiveSystemAdmin_allowsOnlyGugurai923() {
        val vm = LeanCoachViewModel(app)
        assertFalse(vm.isSystemAdmin.value)
        assertFalse(vm.checkIsSystemAdmin(null))
        assertFalse(vm.checkIsSystemAdmin(""))
        assertFalse(vm.checkIsSystemAdmin("other@gmail.com"))
        assertFalse(vm.checkIsSystemAdmin("rosarioabderval@gmail.com"))
        assertTrue(vm.checkIsSystemAdmin("gugurai923@gmail.com"))
        assertTrue(vm.checkIsSystemAdmin("  GUGURAI923@GMAIL.COM  "))

        vm.loginWithGoogleAccount("outro@gmail.com", "Outro")
        assertFalse(vm.isSystemAdmin.value)
        assertTrue(vm.clients.value.isEmpty())

        vm.loginWithGoogleAccount("gugurai923@gmail.com", "Admin")
        assertTrue(vm.isSystemAdmin.value)
        assertTrue(vm.clients.value.isEmpty())

        vm.logout()
        assertFalse(vm.isSystemAdmin.value)
    }

    @Test
    fun profileThemeHabitsReminderAndDelete_workCorrectly() {
        val vm = LeanCoachViewModel(app)
        assertEquals(AppAccent.ORANGE.code, vm.profilePrefs.value.accentHex)
        vm.setThemeMode("dark")
        assertEquals("dark", vm.profilePrefs.value.themeMode)

        vm.setAccentColor(AppAccent.BLUE)
        assertEquals(AppAccent.BLUE.code, vm.profilePrefs.value.accentHex)

        assertFalse(vm.profilePrefs.value.dailyWorkoutDone)
        vm.toggleDailyHabit("workout")
        assertTrue(vm.profilePrefs.value.dailyWorkoutDone)

        vm.toggleDailyHabit("diet")
        assertTrue(vm.profilePrefs.value.dailyDietDone)
        assertTrue(vm.planBannerMessage.value?.contains("alimentação", ignoreCase = true) == true)

        vm.toggleDailyHabit("water")
        assertTrue(vm.profilePrefs.value.dailyWaterDone)

        vm.addClient("Pedro Leal", "Força", 80f, 82f, "Pro ($17.99)")
        val client = vm.clients.value.first()
        vm.sendTrainerCustomReminder(client, "Bora treinar hoje!")
        assertTrue(vm.planBannerMessage.value?.contains(client.name) == true)

        vm.loginWithGoogleAccount("gugurai923@gmail.com", "Admin")
        assertTrue(vm.isSystemAdmin.value)
        vm.deleteAccountAndResetData()
        assertFalse(vm.isSystemAdmin.value)
        assertFalse(vm.isLoggedIn.value)
        assertEquals(AppScreen.AUTH_GATE, vm.currentScreen.value)
        assertEquals("light", vm.profilePrefs.value.themeMode)
        assertEquals(AppAccent.ORANGE.code, vm.profilePrefs.value.accentHex)
    }

    @Test
    fun parqHealthConnectAndRankingOptIn_workCorrectly() {
        val vm = LeanCoachViewModel(app)
        vm.saveParqAnswers(listOf(false, false, false, false, false))
        assertTrue(vm.profilePrefs.value.parqCompleted)
        assertFalse(vm.profilePrefs.value.parqNeedsMedicalClearance)

        vm.saveParqAnswers(listOf(true, false, false, false, false))
        assertTrue(vm.profilePrefs.value.parqNeedsMedicalClearance)

        vm.setHealthConnectLinked(true)
        assertTrue(vm.profilePrefs.value.healthConnectLinked)

        vm.setShowRankingOptIn(true)
        assertTrue(vm.profilePrefs.value.showRankingOptIn)
    }

    @Test
    fun staleUnverifiedSession_forcesAuthGate_andVerifiedLoginPersistsUntilLogout() {
        val prefs = app.getSharedPreferences("leancoach_prefs", Application.MODE_PRIVATE)
        prefs.edit().putString("user_email", "old@example.com").putBoolean("onboarded", true).commit()

        val staleVm = LeanCoachViewModel(app)
        assertFalse(staleVm.isLoggedIn.value)
        assertEquals(AppScreen.AUTH_GATE, staleVm.currentScreen.value)
        assertNull(staleVm.userEmail.value)

        assertNull(staleVm.registerNormalAccount("novo@example.com", "Novo", "senha123"))
        assertTrue(staleVm.isLoggedIn.value)
        assertEquals(AppScreen.ONBOARDING, staleVm.currentScreen.value)
        staleVm.completeOnboardingAndBuildPlan()
        staleVm.startSevenDayTrial(annual = true)

        val persistedVm = LeanCoachViewModel(app)
        assertTrue(persistedVm.isLoggedIn.value)
        assertEquals("novo@example.com", persistedVm.userEmail.value)
        assertEquals(AppScreen.DASHBOARD, persistedVm.currentScreen.value)

        persistedVm.logout()
        assertFalse(persistedVm.isLoggedIn.value)
        assertEquals(AppScreen.AUTH_GATE, persistedVm.currentScreen.value)

        val afterLogoutVm = LeanCoachViewModel(app)
        assertFalse(afterLogoutVm.isLoggedIn.value)
        assertEquals(AppScreen.AUTH_GATE, afterLogoutVm.currentScreen.value)
    }

    @Test
    fun reviewerTestAccount_requiresPasswordAndUnlocksAllFeatures() {
        val vm = LeanCoachViewModel(app)

        // Wrong password must fail
        val wrongErr = vm.loginWithEmailPassword("usuario@email.com", "errada")
        assertNotNull(wrongErr)
        assertFalse(vm.isLoggedIn.value)
        assertFalse(vm.isSystemAdmin.value)

        // Google login with reviewer email must NOT grant admin privileges
        vm.loginWithGoogleAccount("usuario@email.com", "Test")
        assertFalse(vm.isSystemAdmin.value)
        vm.logout()

        // Valid reviewer credentials unlock all features + Trainer + System Admin
        val okErr = vm.loginWithEmailPassword("usuario@email.com", "usuario123")
        assertNull(okErr)
        assertTrue(vm.isLoggedIn.value)
        assertTrue(vm.isSystemAdmin.value)
        assertEquals(SubscriptionTier.TRAINER, vm.subscriptionTier.value)
        assertEquals(SubscriptionStatus.PRO_ACTIVE, vm.subscriptionStatus.value)
        assertEquals(AppScreen.DASHBOARD, vm.currentScreen.value)

        // Persists across relaunch until logout
        val relaunched = LeanCoachViewModel(app)
        assertTrue(relaunched.isLoggedIn.value)
        assertTrue(relaunched.isSystemAdmin.value)
        assertEquals(SubscriptionTier.TRAINER, relaunched.subscriptionTier.value)

        relaunched.logout()
        assertFalse(relaunched.isSystemAdmin.value)
        assertEquals(AppScreen.AUTH_GATE, relaunched.currentScreen.value)

        // Normal account registration + password login
        assertNull(relaunched.registerNormalAccount("cliente@example.com", "Cliente", "segredo123"))
        relaunched.logout()
        assertNotNull(relaunched.loginWithEmailPassword("cliente@example.com", "errada"))
        assertNull(relaunched.loginWithEmailPassword("cliente@example.com", "segredo123"))
        assertFalse(relaunched.isSystemAdmin.value)
    }

    @Test
    fun studentRoleIsolation_andEarlyPaymentDuringTrial_workCorrectly() {
        val vm = LeanCoachViewModel(app)
        assertNull(vm.registerNormalAccount("trainer@example.com", "Treinador", "senha123"))
        vm.updateOnboarding { it.copy(accountType = AccountType.TRAINER) }
        vm.completeOnboardingAndBuildPlan()
        vm.startSevenDayTrial(annual = false)
        assertEquals(AppScreen.ADMIN_DASHBOARD, vm.currentScreen.value)
        vm.logout()

        // New student login must NOT inherit trainer accountType or access ADMIN_DASHBOARD
        assertNull(vm.registerNormalAccount("aluno@example.com", "Aluno", "senha123"))
        assertEquals(AccountType.STUDENT, vm.onboardingState.value.accountType)
        vm.updateOnboarding { it.copy(accountType = AccountType.STUDENT) }
        vm.completeOnboardingAndBuildPlan()
        assertEquals(PaywallMode.ENTRY_DAY0, vm.paywallMode.value)

        // Starting 7-day trial must switch paywallMode to MANAGE so user can pay anytime before day 7
        vm.startSevenDayTrial(annual = true)
        assertEquals(AppScreen.DASHBOARD, vm.currentScreen.value)
        assertEquals(PaywallMode.MANAGE, vm.paywallMode.value)

        vm.navigateTo(AppScreen.ADMIN_DASHBOARD)
        assertEquals(AppScreen.DASHBOARD, vm.currentScreen.value)

        vm.openPaywall(PaywallMode.MANAGE)
        assertEquals(AppScreen.SUBSCRIPTION, vm.currentScreen.value)
        assertEquals(PaywallMode.MANAGE, vm.paywallMode.value)
    }

    @Test
    fun expandedWorkoutModalitiesPlansExercisesAndNutrition_workCorrectly() {
        assertTrue(ExerciseCatalog.allExercises.size >= 40)
        assertEquals(8, WorkoutModality.entries.size)
        assertTrue(WorkoutProgramCatalog.workoutPlans.size >= 10)
        assertTrue(NutritionCatalog.allRecipes.size >= 25)
        assertTrue(NutritionCatalog.foodSuggestionGroups.size >= 5)
        assertTrue(NutritionCatalog.allRecipes.any { it.category == FoodCategory.SMOOTHIES })
        assertTrue(NutritionCatalog.allRecipes.any { it.category == FoodCategory.FRUITS })

        val vm = LeanCoachViewModel(app)
        vm.selectWorkoutModality(WorkoutModality.CALISTHENICS)
        assertEquals(WorkoutModality.CALISTHENICS, vm.onboardingState.value.modality)
        assertTrue(vm.workouts.value.isNotEmpty())

        val preset = WorkoutProgramCatalog.workoutPlans.first { it.modality == WorkoutModality.COMBAT_BOXING }
        vm.applyWorkoutPlanPreset(preset)
        assertEquals(preset.id, vm.onboardingState.value.selectedPlanId)
        assertEquals(WorkoutModality.COMBAT_BOXING, vm.onboardingState.value.modality)
        assertEquals(preset.recommendedDays, vm.workouts.value.size)

        val mealsBefore = vm.meals.value.size
        val smoothie = NutritionCatalog.allRecipes.first { it.category == FoodCategory.SMOOTHIES }
        vm.addMealToTodayPlan(smoothie)
        assertEquals(mealsBefore + 1, vm.meals.value.size)
        assertEquals(smoothie.title, vm.meals.value.last().title)
    }

    @Test
    fun outdoorGpsTrackingAnd3DSerialization_workCorrectly() {
        val samplePoints = listOf(
            TrackPoint(38.7071, -9.1365, 12.0, 0L, 3.2f),
            TrackPoint(38.7095, -9.1332, 18.0, 45_000L, 3.3f),
            TrackPoint(38.7120, -9.1298, 25.0, 90_000L, 3.4f)
        )
        val encoded = OutdoorSession.serializePoints(samplePoints)
        val decoded = OutdoorSession.deserializePoints(encoded)
        assertEquals(samplePoints.size, decoded.size)
        assertEquals(samplePoints[1].lat, decoded[1].lat, 0.00001)
        assertEquals(samplePoints[2].altitudeM, decoded[2].altitudeM, 0.1)

        val dist = Track3DProjector.haversineMeters(samplePoints[0], samplePoints[1])
        assertTrue(dist in 350f..450f)

        val vm = LeanCoachViewModel(app)
        assertTrue(vm.outdoorSessions.value.isEmpty())
        vm.selectOutdoorActivityType(OutdoorActivityType.WALK)
        assertEquals(OutdoorActivityType.WALK, vm.liveOutdoor.value.activityType)

        vm.startOutdoorTracking(OutdoorActivityType.WALK)
        assertTrue(vm.liveOutdoor.value.isTracking)
        vm.onOutdoorLocationFix(38.7071, -9.1365, 10.0, 2.0f)
        vm.onOutdoorLocationFix(38.7077, -9.1359, 13.0, 2.1f)
        vm.onOutdoorLocationFix(38.7083, -9.1353, 16.0, 2.2f)
        vm.onOutdoorLocationFix(38.7089, -9.1347, 19.0, 2.2f)
        vm.onOutdoorLocationFix(38.7095, -9.1341, 22.0, 2.1f)
        vm.onOutdoorLocationFix(38.7101, -9.1335, 25.0, 2.2f)
        vm.tickOutdoorTimer()
        vm.tickOutdoorTimer()
        assertEquals(6, vm.liveOutdoor.value.points.size)
        assertTrue(vm.liveOutdoor.value.distanceMeters > 350f)

        val saved = vm.finishOutdoorTracking()
        assertNotNull(saved)
        assertFalse(vm.liveOutdoor.value.isTracking)
        assertEquals(OutdoorActivityType.WALK, saved!!.activityType)

        val pngFile = OutdoorTrackVideoExporter.generate3DTrackSnapshotPng(app, saved, 0xFFF97316.toInt())
        assertNotNull(pngFile)
        val uri = OutdoorTrackVideoExporter.safeFileProviderUri(app, pngFile!!)
        assertNotNull(uri)
        assertTrue(uri.toString().contains("fileprovider"))
    }
}
