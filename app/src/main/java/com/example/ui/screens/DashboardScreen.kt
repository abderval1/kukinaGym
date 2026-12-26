package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AccountType
import com.example.data.PaywallMode
import com.example.data.SubscriptionStatus
import com.example.data.SubscriptionTier
import com.example.i18n.Strings
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.AccountAuthDialog
import com.example.ui.components.DailyCheckInDialog
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.LeanCoachBottomBar
import com.example.ui.components.LeanCoachImage
import com.example.ui.components.MinimalPill
import com.example.ui.components.SupportTicketDialog
import com.example.ui.theme.SemanticColors
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: LeanCoachViewModel) {
    val workouts by viewModel.workouts.collectAsState()
    val selectedDayIndex by viewModel.selectedWorkoutIndex.collectAsState()
    val completedDays by viewModel.completedDaysSet.collectAsState()
    val workoutHistory by viewModel.workoutHistory.collectAsState()
    val meals by viewModel.meals.collectAsState()
    val macroTarget by viewModel.macroTarget.collectAsState()
    val onboarding by viewModel.onboardingState.collectAsState()
    val checkIns by viewModel.checkIns.collectAsState()
    val reminders by viewModel.reminders.collectAsState()
    val bannerMessage by viewModel.planBannerMessage.collectAsState()
    val language by viewModel.language.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val subscriptionTier by viewModel.subscriptionTier.collectAsState()
    val trialDays by viewModel.trialDaysRemaining.collectAsState()
    val trialDayNumber by viewModel.trialDayNumber.collectAsState()
    val subscriptionStatus by viewModel.subscriptionStatus.collectAsState()
    val showDay6Modal by viewModel.showDay6Modal.collectAsState()
    val totalVolumeKg by viewModel.totalVolumeLiftedKg.collectAsState()
    val progressPhotos by viewModel.progressPhotos.collectAsState()
    val unreadCount by viewModel.unreadNotificationCount.collectAsState()
    val offlineCached by viewModel.offlineWeekCached.collectAsState()
    val profile by viewModel.profilePrefs.collectAsState()
    val isSystemAdmin by viewModel.isSystemAdmin.collectAsState()
    val canOpenTrainerAdminPanel = isSystemAdmin ||
        onboarding.accountType == AccountType.TRAINER ||
        onboarding.accountType == AccountType.ADMIN

    val strings = remember(language) { Strings.forLanguage(language) }

    var showCheckInDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    val latestCheckIn = checkIns.firstOrNull()
    val todayWorkout = workouts.getOrNull(selectedDayIndex) ?: workouts.firstOrNull()
    val nextMeal = meals.firstOrNull { !it.isCompleted } ?: meals.firstOrNull()
    val greeting = if (onboarding.userName.isNotBlank()) "Olá, ${onboarding.userName}" else strings.greetingDefault
    val avatarFile = remember(profile.photoPath) { profile.photoPath?.let { File(it) }?.takeIf { it.exists() } }
    val missedCommitmentNudge = remember(profile, workoutHistory.size, onboarding.userName) { viewModel.getMissedCommitmentNudge() }
    val adaptiveSuggestion = remember(latestCheckIn) { viewModel.getAdaptiveWorkoutSuggestion() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${onboarding.trainingGoal.labelPt} • ${completedDays.size + 1} ${strings.daysOf28}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.NOTIFICATIONS) },
                        modifier = Modifier.testTag("dashboard_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(if (unreadCount > 9) "9+" else "$unreadCount") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notificações", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (canOpenTrainerAdminPanel) {
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD) },
                            modifier = Modifier.testTag("open_admin_button")
                        ) {
                            Icon(
                                Icons.Default.SupervisorAccount,
                                contentDescription = strings.adminTitle,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { showLanguageDialog = true },
                        modifier = Modifier.testTag("dashboard_language_button")
                    ) {
                        Icon(
                            Icons.Default.Language,
                            contentDescription = strings.languageTitle,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.PROFILE) },
                        modifier = Modifier.testTag("open_profile_button")
                    ) {
                        if (avatarFile != null) {
                            AsyncImage(
                                model = avatarFile,
                                contentDescription = "Perfil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(28.dp).clip(CircleShape)
                            )
                        } else {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = "Perfil",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            LeanCoachBottomBar(
                currentScreen = AppScreen.DASHBOARD,
                strings = strings,
                onNavigate = { viewModel.navigateTo(it) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Subtle offline download + plan status + direct logout row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { viewModel.downloadWeeklyWorkoutOffline() },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("download_offline_week_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (offlineCached) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (offlineCached) strings.offlineReady else "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                val tierLabel = when (subscriptionTier) {
                    SubscriptionTier.TRAINER -> strings.planTrainer
                    SubscriptionTier.PRO -> strings.planPro
                    SubscriptionTier.FREE -> when (subscriptionStatus) {
                        SubscriptionStatus.TRIAL_ACTIVE -> "Teste ${trialDays}d • Assinar"
                        SubscriptionStatus.FREE_LIMITED -> "Acesso limitado • Assinar"
                        else -> "Assinar Pro"
                    }
                }
                Surface(
                    onClick = { viewModel.openPaywall(PaywallMode.MANAGE) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("dashboard_subscription_pill")
                ) {
                    Text(
                        text = tierLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    onClick = { viewModel.logout() },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dashboard_logout_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Terminar Sessão",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Sair",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            AnimatedVisibility(visible = bannerMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = bannerMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.clearBannerMessage() }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Fechar aviso",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 3-Tap Daily Habit Check-In Bar (Layer 2 fixed semantic colors)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitQuickChip(
                    label = "Treino",
                    checked = profile.dailyWorkoutDone,
                    color = SemanticColors.WorkoutOrange,
                    icon = Icons.Default.FitnessCenter,
                    modifier = Modifier.weight(1f).testTag("habit_workout_chip"),
                    onClick = { viewModel.toggleDailyHabit("workout") }
                )
                HabitQuickChip(
                    label = "Dieta",
                    checked = profile.dailyDietDone,
                    color = SemanticColors.NutritionEmerald,
                    icon = Icons.Default.Restaurant,
                    modifier = Modifier.weight(1f).testTag("habit_diet_chip"),
                    onClick = { viewModel.toggleDailyHabit("diet") }
                )
                HabitQuickChip(
                    label = "Água 2L",
                    checked = profile.dailyWaterDone,
                    color = SemanticColors.HydrationCyan,
                    icon = Icons.Default.WaterDrop,
                    modifier = Modifier.weight(1f).testTag("habit_water_chip"),
                    onClick = { viewModel.toggleDailyHabit("water") }
                )
            }

            // Smart Friendly Nudge Cards (Sugestões do Plano)
            if (missedCommitmentNudge != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SemanticColors.AlertAmber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SemanticColors.AlertAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().testTag("missed_commitment_nudge")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = SemanticColors.AlertAmber, modifier = Modifier.size(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Compromisso de Hoje", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SemanticColors.AlertAmber)
                            Text(missedCommitmentNudge, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SemanticColors.NutritionEmerald.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, SemanticColors.NutritionEmerald.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        if (profile.dailyDietDone) Icons.Default.CheckCircle else Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = SemanticColors.NutritionEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (profile.dailyDietDone) {
                            "Excelente! Alimentação em dia rumo à sua meta de ${String.format("%.1f", onboarding.targetWeightKg)} kg."
                        } else {
                            "Toque em \"Dieta\" acima assim que fechar o plano alimentar de hoje."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (adaptiveSuggestion != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SemanticColors.HydrationCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SemanticColors.HydrationCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().testTag("adaptive_suggestion_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = SemanticColors.HydrationCyan, modifier = Modifier.size(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Sugestão do Plano", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SemanticColors.HydrationCyan)
                            Text(adaptiveSuggestion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // Day 5 Value Banner (Aha! moment before trial ends)
            if (subscriptionStatus == SubscriptionStatus.TRIAL_ACTIVE && trialDayNumber in 4..5) {
                Surface(
                    onClick = { viewModel.openPaywall(PaywallMode.DAY6_LOSS_AVERSION) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth().testTag("day5_value_banner")
                ) {
                    Text(
                        text = "Restam $trialDays dias do seu passe livre Pro. Você já completou ${workoutHistory.size} treinos e levantou ${totalVolumeKg.toInt()} kg!",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Expired Soft-Lock Banner
            if (subscriptionStatus == SubscriptionStatus.FREE_EXPIRED) {
                Surface(
                    onClick = { viewModel.openPaywall(PaywallMode.EXPIRED_LOCK) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth().testTag("expired_lock_banner")
                ) {
                    Text(
                        text = "O seu teste de 7 dias terminou — o seu progresso está salvo. Toque para destravar o Plano Pro.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Days 1-3 Investment Checklist
            if (trialDayNumber in 0..3 && workoutHistory.size < 2) {
                val hasWeight = checkIns.isNotEmpty()
                val hasBeforePhoto = progressPhotos.any { it.label == "Antes" }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Primeiros passos (Dias 1–3)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${if (hasWeight) "✓" else "○"} Registar peso atual", style = MaterialTheme.typography.bodySmall)
                        Text("${if (hasBeforePhoto) "✓" else "○"} Guardar foto de Antes", style = MaterialTheme.typography.bodySmall)
                        Text("${if (workoutHistory.size >= 1) "✓" else "○"} Concluir Treino 1 (${workoutHistory.size}/2)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Hero Today's Workout Card (soft-locks to Paywall when expired)
            if (todayWorkout != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            if (subscriptionStatus == SubscriptionStatus.FREE_EXPIRED) {
                                viewModel.openPaywall(PaywallMode.EXPIRED_LOCK)
                            } else {
                                viewModel.navigateTo(AppScreen.WORKOUT_PLAYER)
                            }
                        }
                        .testTag("today_workout_card")
                ) {
                    LeanCoachImage(
                        resId = R.drawable.img_hero_workout,
                        contentDescription = strings.startWorkout,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.15f),
                                        Color.Black.copy(alpha = 0.74f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MinimalPill(
                            text = "${todayWorkout.durationMinutes} min",
                            containerColor = Color.Black.copy(alpha = 0.45f),
                            contentColor = Color.White
                        )
                        MinimalPill(
                            text = "S${onboarding.selectedPeriodizationWeek} • D${todayWorkout.dayNumber}",
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = todayWorkout.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${todayWorkout.focusArea} • ${onboarding.modality.labelPt} • ${todayWorkout.exercises.size} exercícios",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = strings.startWorkout,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Periodization selector (8-12 weeks)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.phaseLabel} • ${onboarding.programWeeks} sem.",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "S${onboarding.selectedPeriodizationWeek}/${onboarding.programWeeks}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..onboarding.programWeeks).forEach { week ->
                        val selected = onboarding.selectedPeriodizationWeek == week
                        Surface(
                            onClick = { viewModel.setPeriodizationWeek(week) },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("period_week_$week")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "S$week",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 3 Light Metric Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Peso",
                    value = "${String.format("%.1f", latestCheckIn?.weightKg ?: onboarding.currentWeightKg)} kg",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = strings.waterGoal,
                    value = "${String.format("%.1f", macroTarget.waterLiters)} L",
                    icon = {
                        Icon(
                            Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Treinos",
                    value = "${workoutHistory.size}",
                    icon = {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // 30-Second Daily Check-In Strip
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dailyCheckIn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "30 s • ${macroTarget.calories} kcal • ${macroTarget.proteinGrams}g P",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { showCheckInDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("open_checkin_button")
                    ) {
                        Text(strings.registerBtn, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Next Meal Preview
            if (nextMeal != null) {
                Text(
                    text = strings.nextMeal,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    onClick = { viewModel.navigateTo(AppScreen.MEAL_PLAN) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("next_meal_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LeanCoachImage(
                            resId = R.drawable.img_healthy_meal,
                            contentDescription = nextMeal.title,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${nextMeal.mealType} • ${nextMeal.prepMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = nextMeal.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${nextMeal.calories} kcal • ${nextMeal.proteinGrams}g P",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Outdoor GPS Run / Walk & 3D Video Track Card
            Surface(
                onClick = { viewModel.navigateTo(AppScreen.OUTDOOR_TRACKER) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_outdoor_gps_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsRun,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Corrida, Caminhada & Mapa 3D",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Monitoriza o percurso por GPS e partilha em vídeo 3D",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Abrir rastreador GPS",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Reminders Card
            Text(
                text = strings.remindersTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    reminders.forEach { reminder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsNone,
                                    contentDescription = null,
                                    tint = if (reminder.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = reminder.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = reminder.time,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = reminder.enabled,
                                onCheckedChange = { viewModel.toggleReminder(reminder.id) }
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { showAuthDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(strings.myAccountBtn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = { showSupportDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                        Text("Suporte", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Surface(
                onClick = { viewModel.logout() },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_bottom_logout_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Terminar Sessão (Sair)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showCheckInDialog) {
        DailyCheckInDialog(
            initialWeightKg = latestCheckIn?.weightKg ?: onboarding.currentWeightKg,
            strings = strings,
            onDismiss = { showCheckInDialog = false },
            onSave = { weight, water, sleep, energy, adhered ->
                viewModel.addCheckIn(weight, water, sleep, energy, adhered)
                showCheckInDialog = false
            }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = language,
            title = strings.languageTitle,
            onSelect = { viewModel.setLanguage(it) },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showAuthDialog) {
        AccountAuthDialog(
            strings = strings,
            currentEmail = userEmail,
            onGoogleSuccess = { email, name, uid -> viewModel.loginWithGoogleAccount(email, name, uid) },
            onRegisterNormal = { email, name -> viewModel.registerNormalAccount(email, name) },
            onLogout = { viewModel.logout() },
            onDismiss = { showAuthDialog = false }
        )
    }

    if (showSupportDialog) {
        SupportTicketDialog(
            defaultName = onboarding.userName.ifBlank { "Utilizador" },
            defaultRole = onboarding.accountType.name,
            onSubmit = { author, role, subject, desc ->
                viewModel.submitSupportTicket(author, role, subject, desc)
            },
            onDismiss = { showSupportDialog = false }
        )
    }

    // Day 6 Loss-Aversion Conversion Modal
    if (showDay6Modal) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { viewModel.dismissDay6Modal() },
            title = {
                Text("Não perca o ritmo que você construiu esta semana!", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Amanhã os seguintes recursos ficam bloqueados:", style = MaterialTheme.typography.bodyMedium)
                    Text("• Plano completo de 12 semanas", style = MaterialTheme.typography.bodySmall)
                    Text("• Histórico de cargas e gráficos de evolução", style = MaterialTheme.typography.bodySmall)
                    Text("• Modo Offline no ginásio", style = MaterialTheme.typography.bodySmall)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Economize 40% no plano anual ($129.00 USD/ano) ou mantenha o mensal ($17.99 USD/mês).",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.dismissDay6Modal()
                    viewModel.openPaywall(PaywallMode.DAY6_LOSS_AVERSION)
                }) {
                    Text("Manter meu acesso Pro")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { viewModel.dismissDay6Modal() }) {
                    Text("Agora não")
                }
            }
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    icon()
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HabitQuickChip(
    label: String,
    checked: Boolean,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (checked) color else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (checked) color else color.copy(alpha = 0.45f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else icon,
                contentDescription = label,
                tint = if (checked) Color.White else color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (checked) Color.White else color,
                maxLines = 1
            )
        }
    }
}
