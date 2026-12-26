package com.example.ui

import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppAccent
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GeneratingPlanScreen
import com.example.ui.screens.MealPlanScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OutdoorTrackerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.LeanCoachTheme

@Composable
fun LeanCoachAppRoot(
    viewModel: LeanCoachViewModel = viewModel(),
    pendingDeepLinkUri: Uri? = null,
    onDeepLinkConsumed: () -> Unit = {}
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val profilePrefs by viewModel.profilePrefs.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentUid by viewModel.currentUserUid.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()

    LaunchedEffect(pendingDeepLinkUri) {
        if (pendingDeepLinkUri != null) {
            viewModel.handleStripeReturnUri(pendingDeepLinkUri)
            onDeepLinkConsumed()
        }
    }

    val isDark = profilePrefs.themeMode == "dark"
    val accent = AppAccent.fromCode(profilePrefs.accentHex)
    val effectiveScreen = if (!isLoggedIn) AppScreen.AUTH_GATE else currentScreen

    LeanCoachTheme(darkTheme = isDark, accent = accent) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            key(currentUid ?: userEmail ?: "signed_out") {
                Crossfade(
                    targetState = effectiveScreen,
                    animationSpec = tween(durationMillis = 200),
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.AUTH_GATE -> AuthGateScreen(viewModel)
                        AppScreen.ONBOARDING -> OnboardingScreen(viewModel)
                        AppScreen.GENERATING_PLAN -> GeneratingPlanScreen()
                        AppScreen.DASHBOARD -> DashboardScreen(viewModel)
                        AppScreen.WORKOUT_PLAYER -> WorkoutScreen(viewModel)
                        AppScreen.OUTDOOR_TRACKER -> OutdoorTrackerScreen(viewModel)
                        AppScreen.MEAL_PLAN -> MealPlanScreen(viewModel)
                        AppScreen.PROGRESS -> ProgressScreen(viewModel)
                        AppScreen.PROFILE -> ProfileScreen(viewModel)
                        AppScreen.NOTIFICATIONS -> NotificationsScreen(viewModel)
                        AppScreen.SUBSCRIPTION -> SubscriptionScreen(viewModel)
                        AppScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(viewModel)
                    }
                }
            }
        }
    }
}
