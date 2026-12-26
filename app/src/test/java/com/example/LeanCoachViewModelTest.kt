package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.BmiResult
import com.example.data.EquipmentLocation
import com.example.data.ExerciseCatalog
import com.example.data.OnboardingState
import com.example.data.PaymentStatus
import com.example.data.RevenueModel
import com.example.data.SubscriptionTier
import com.example.data.TrainerAccountStatus
import com.example.data.TrainingGoal
import com.example.data.TrainingMethod
import com.example.i18n.AppLanguage
import com.example.i18n.Strings
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    fun trainerBuilderPaymentStatusAndAdminControls_workCorrectly() {
        val vm = LeanCoachViewModel(app)
        val firstClient = vm.clients.value.first()
        vm.updateClientPaymentStatus(firstClient.id, PaymentStatus.OVERDUE)
        assertEquals(PaymentStatus.OVERDUE, vm.clients.value.first().paymentStatus)

        vm.saveWorkoutTemplate(
            name = "Força Superior", goalLabel = "Força", method = TrainingMethod.DROP_SET,
            cadence = "3-1-1", exerciseName = "Supino Reto", sets = 4, reps = "8",
            restSeconds = 90, suggestedWeightKg = 60f, customVideoUri = null, applyToToday = true
        )
        assertEquals("Força Superior", vm.workouts.value.first().title)

        val trainerId = vm.trainers.value.first().id
        vm.setTrainerStatus(trainerId, TrainerAccountStatus.SUSPENDED)
        assertEquals(TrainerAccountStatus.SUSPENDED, vm.trainers.value.first().status)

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

        vm.registerNormalAccount("sofia@example.com", "Sofia")
        assertEquals(AppScreen.ONBOARDING, vm.currentScreen.value)

        vm.updateOnboarding { it.copy(userName = "Sofia", daysPerWeek = 3) }
        vm.completeOnboardingAndBuildPlan()
        assertEquals(AppScreen.SUBSCRIPTION, vm.currentScreen.value)
        assertEquals(com.example.data.PaywallMode.ENTRY_DAY0, vm.paywallMode.value)

        vm.startSevenDayTrial(annual = true)
        assertEquals(AppScreen.DASHBOARD, vm.currentScreen.value)
        assertEquals(com.example.data.SubscriptionStatus.TRIAL_ACTIVE, vm.subscriptionStatus.value)

        vm.addClient("Inês Rocha", "Perder barriga", 65.5f, 60.0f, "Treinador ($59)")
        val added = vm.clients.value.first()
        assertNotNull(added.studentCode)
        vm.updateClientNote(added.id, "Excelente evolução!", 59.5f)
        assertEquals(59.5f, vm.clients.value.first().targetWeight, 0.01f)

        vm.confirmSecureCheckout("trainer")
        assertTrue(vm.isSubscribed)
        assertEquals(SubscriptionTier.TRAINER, vm.subscriptionTier.value)
        assertEquals(com.example.data.SubscriptionStatus.PRO_ACTIVE, vm.subscriptionStatus.value)

        vm.cancelSubscription()
        assertFalse(vm.isSubscribed)
        assertEquals(SubscriptionTier.FREE, vm.subscriptionTier.value)
    }

    @Test
    fun trialLifecycleFunnel_progressesAcrossDays0To10() {
        val vm = LeanCoachViewModel(app)
        vm.completeOnboardingAndBuildPlan()
        assertTrue(vm.funnelSnapshot.value.onboardingCompleted >= 1)

        vm.continueWithLimitedAccess()
        assertEquals(com.example.data.SubscriptionStatus.FREE_LIMITED, vm.subscriptionStatus.value)
        assertTrue(vm.funnelSnapshot.value.limitedAccessSelected >= 1)

        vm.setSimulatedTrialDay(5)
        assertEquals(2, vm.trialDaysRemaining.value)
        assertTrue(vm.canAccessProFeature())

        vm.setSimulatedTrialDay(6)
        assertTrue(vm.showDay6Modal.value)
        vm.dismissDay6Modal()
        assertFalse(vm.showDay6Modal.value)

        vm.setSimulatedTrialDay(8)
        assertEquals(com.example.data.SubscriptionStatus.FREE_EXPIRED, vm.subscriptionStatus.value)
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

        vm.loginWithGoogleAccount("gugurai923@gmail.com", "Admin")
        assertTrue(vm.isSystemAdmin.value)

        vm.logout()
        assertFalse(vm.isSystemAdmin.value)
    }

    @Test
    fun profileThemeHabitsReminderAndDelete_workCorrectly() {
        val vm = LeanCoachViewModel(app)
        vm.setThemeMode("dark")
        assertEquals("dark", vm.profilePrefs.value.themeMode)

        vm.setAccentColor(com.example.data.AppAccent.ORANGE)
        assertEquals(com.example.data.AppAccent.ORANGE.code, vm.profilePrefs.value.accentHex)

        assertFalse(vm.profilePrefs.value.dailyWorkoutDone)
        vm.toggleDailyHabit("workout")
        assertTrue(vm.profilePrefs.value.dailyWorkoutDone)

        vm.toggleDailyHabit("diet")
        assertTrue(vm.profilePrefs.value.dailyDietDone)
        assertTrue(vm.planBannerMessage.value?.contains("alimentação", ignoreCase = true) == true)

        vm.toggleDailyHabit("water")
        assertTrue(vm.profilePrefs.value.dailyWaterDone)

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
        assertEquals(null, staleVm.userEmail.value)

        staleVm.registerNormalAccount("novo@example.com", "Novo")
        assertTrue(staleVm.isLoggedIn.value)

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
        assertEquals(null, okErr)
        assertTrue(vm.isLoggedIn.value)
        assertTrue(vm.isSystemAdmin.value)
        assertEquals(SubscriptionTier.TRAINER, vm.subscriptionTier.value)
        assertEquals(com.example.data.SubscriptionStatus.PRO_ACTIVE, vm.subscriptionStatus.value)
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
        relaunched.registerNormalAccount("cliente@example.com", "Cliente", "segredo123")
        relaunched.logout()
        assertNotNull(relaunched.loginWithEmailPassword("cliente@example.com", "errada"))
        assertEquals(null, relaunched.loginWithEmailPassword("cliente@example.com", "segredo123"))
        assertFalse(relaunched.isSystemAdmin.value)
    }
}
