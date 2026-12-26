package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.view.KeyEvent
import com.example.data.ExerciseItem
import com.example.i18n.Strings
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.ExerciseLibraryDialog
import com.example.ui.components.ExerciseVideoGuidePlayer
import com.example.ui.components.LeanCoachBottomBar
import com.example.ui.components.MinimalPill
import com.example.ui.components.SwapExerciseDialog
import com.example.ui.components.WorkoutCalculatorsDialog
import com.example.ui.components.WorkoutPlansAndModalitiesDialog
import com.example.ui.components.triggerRestCompleteAlert
import com.example.ui.theme.SemanticColors
import com.example.util.MediaAndHealthHelper
import com.example.util.WorkoutShareHelper
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(viewModel: LeanCoachViewModel) {
    val context = LocalContext.current
    val lang by viewModel.language.collectAsState()
    val strings = remember(lang) { Strings.forLanguage(lang) }
    val onboarding by viewModel.onboardingState.collectAsState()
    val workouts by viewModel.workouts.collectAsState()
    val selectedDayIndex by viewModel.selectedWorkoutIndex.collectAsState()
    val completedDays by viewModel.completedDaysSet.collectAsState()
    val allSetLogs by viewModel.setLogs.collectAsState()
    val profile by viewModel.profilePrefs.collectAsState()
    val prBanner by viewModel.latestPrBanner.collectAsState()

    val baseWorkout = workouts.getOrNull(selectedDayIndex) ?: workouts.firstOrNull()
    var isExpressMode by remember(selectedDayIndex) { mutableStateOf(false) }
    var warmupDone by remember(selectedDayIndex) { mutableStateOf(false) }
    var cooldownDone by remember(selectedDayIndex) { mutableStateOf(false) }

    val workout = remember(baseWorkout, isExpressMode) {
        if (baseWorkout == null || !isExpressMode) baseWorkout
        else baseWorkout.copy(
            durationMinutes = 25,
            exercises = baseWorkout.exercises.take(4).map { ex ->
                ex.copy(sets = ex.sets.coerceAtMost(2), restSeconds = 35)
            }
        )
    }

    var currentExerciseIndex by remember(selectedDayIndex) { mutableIntStateOf(0) }
    var currentSet by remember(selectedDayIndex) { mutableIntStateOf(1) }
    var isResting by remember(selectedDayIndex) { mutableStateOf(false) }
    var isCompleted by remember(selectedDayIndex) { mutableStateOf(false) }
    var isPlaying by remember(selectedDayIndex) { mutableStateOf(true) }
    var exerciseElapsedSeconds by remember(selectedDayIndex) { mutableIntStateOf(0) }

    // Wall-clock accurate rest timer (works even if screen locks!)
    var restEndTimeMs by remember(selectedDayIndex) { mutableLongStateOf(0L) }
    var restTimeRemaining by remember(selectedDayIndex) { mutableIntStateOf(30) }
    var restTotalSeconds by remember(selectedDayIndex) { mutableIntStateOf(30) }

    // Session totals for volume & fatigue feedback
    var sessionVolumeKg by remember(selectedDayIndex) { mutableFloatStateOf(0f) }
    var sessionSetsDone by remember(selectedDayIndex) { mutableIntStateOf(0) }
    var sessionStartMs by remember(selectedDayIndex) { mutableLongStateOf(System.currentTimeMillis()) }
    var fatigueRating by remember(selectedDayIndex) { mutableIntStateOf(3) }
    var feedbackNote by remember(selectedDayIndex) { mutableStateOf("") }

    // Tool dialogs
    var showCalculators by remember { mutableStateOf(false) }
    var showLibrary by remember { mutableStateOf(false) }
    var showPlansModalities by remember { mutableStateOf(false) }
    var swapTargetIndex by remember { mutableStateOf<Int?>(null) }

    val exercise = workout?.exercises?.getOrNull(currentExerciseIndex)
    val previousLog = remember(exercise?.id, allSetLogs) {
        exercise?.let { viewModel.getLastLoggedSet(it.id) }
    }

    var inputWeightKg by remember(exercise?.id, previousLog?.id) {
        mutableFloatStateOf(previousLog?.weightKg ?: 20f)
    }
    var inputReps by remember(exercise?.id, previousLog?.id) {
        mutableIntStateOf(previousLog?.reps ?: (exercise?.reps?.toIntOrNull() ?: 12))
    }

    BackHandler { viewModel.navigateTo(AppScreen.DASHBOARD) }

    LaunchedEffect(isPlaying, isResting, isCompleted, currentExerciseIndex, currentSet, workout?.dayNumber) {
        while (isPlaying && !isResting && !isCompleted && exercise != null) {
            delay(1000L)
            exerciseElapsedSeconds = (exerciseElapsedSeconds + 1) % (exercise.tempoSeconds.coerceAtLeast(10) + 1)
        }
    }

    // Accurate wall-clock rest timer with vibration & audio beep
    LaunchedEffect(isResting, restEndTimeMs) {
        while (isResting && restEndTimeMs > 0L) {
            val remainingMs = restEndTimeMs - System.currentTimeMillis()
            if (remainingMs <= 0L) {
                restTimeRemaining = 0
                isResting = false
                exerciseElapsedSeconds = 0
                isPlaying = true
                triggerRestCompleteAlert(context)
                break
            } else {
                restTimeRemaining = ((remainingMs + 999L) / 1000L).toInt()
                delay(250L)
            }
        }
    }

    fun startRest(seconds: Int) {
        val safeSec = seconds.coerceAtLeast(10)
        restTotalSeconds = safeSec
        restTimeRemaining = safeSec
        restEndTimeMs = System.currentTimeMillis() + safeSec * 1000L
        isResting = true
        isPlaying = false
    }

    fun logSetAndAdvance() {
        val w = workout ?: return
        val ex = exercise ?: return
        viewModel.logCompletedSet(ex, inputWeightKg, inputReps, w.dayNumber)
        sessionVolumeKg += inputWeightKg * inputReps
        sessionSetsDone++

        if (currentSet < ex.sets) {
            currentSet++
            startRest(ex.restSeconds)
        } else if (currentExerciseIndex < w.exercises.size - 1) {
            currentExerciseIndex++
            currentSet = 1
            startRest(ex.restSeconds)
        } else {
            isCompleted = true
            isResting = false
            isPlaying = false
            triggerRestCompleteAlert(context)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(workout?.title ?: strings.navWorkout, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (workout != null) {
                            Text(
                                "${workout.focusArea} • ${strings.phaseLabel} S${onboarding.selectedPeriodizationWeek}/${onboarding.programWeeks}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backBtn)
                    }
                },
                actions = {
                    IconButton(onClick = { showLibrary = true }, modifier = Modifier.testTag("open_library_button")) {
                        Icon(Icons.Default.MenuBook, contentDescription = strings.libraryTitle)
                    }
                    IconButton(onClick = { showCalculators = true }, modifier = Modifier.testTag("open_calculator_button")) {
                        Icon(Icons.Default.Calculate, contentDescription = strings.toolsCalculator)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            LeanCoachBottomBar(currentScreen = AppScreen.WORKOUT_PLAYER, strings = strings, onNavigate = { viewModel.navigateTo(it) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Day Selector Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                workouts.forEachIndexed { idx, day ->
                    val selected = idx == selectedDayIndex
                    val done = completedDays.contains(day.dayNumber)
                    Surface(
                        onClick = { viewModel.selectWorkoutDay(idx) },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (done) {
                                Icon(
                                    Icons.Default.Check, contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "Dia ${day.dayNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (workout == null) return@Column

            // Active Modality & Ready-to-Use Workout Plans Switcher
            Surface(
                onClick = { showPlansModalities = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().testTag("open_plans_modalities_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Modalidade: ${onboarding.modality.labelPt}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Toca para trocar modalidade ou escolher entre 10 planos prontos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    MinimalPill(text = "Planos", containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                }
            }

            // Celebratory Personal Record (PR) Banner
            if (prBanner != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SemanticColors.AlertAmber.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, SemanticColors.AlertAmber),
                    modifier = Modifier.fillMaxWidth().testTag("pr_celebration_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SemanticColors.AlertAmber, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(prBanner.orEmpty(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { viewModel.clearPrBanner() }) {
                            Icon(Icons.Default.Close, contentDescription = "Fechar", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Express "Sem Tempo" (25 min) & Integrated Music Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        isExpressMode = !isExpressMode
                        currentExerciseIndex = 0
                        currentSet = 1
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isExpressMode) SemanticColors.WorkoutOrange else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isExpressMode) SemanticColors.WorkoutOrange else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("express_mode_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Timer,
                            contentDescription = null,
                            tint = if (isExpressMode) Color.White else SemanticColors.WorkoutOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isExpressMode) "Express 25m ON" else "Sem Tempo (25m)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isExpressMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Inline Music Player Controls (Spotify / YouTube Music)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                        Icon(Icons.Default.MusicNote, contentDescription = "Música", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 6.dp).size(15.dp))
                        IconButton(onClick = { MediaAndHealthHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { MediaAndHealthHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }, modifier = Modifier.testTag("music_play_pause_button")) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Tocar/Pausar", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { MediaAndHealthHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Próxima", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Built-in Warm-up Block (3-5 min)
            if (!isCompleted && !warmupDone) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SemanticColors.HydrationCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SemanticColors.HydrationCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().testTag("warmup_block_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Aquecimento Integrado (4 min)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SemanticColors.HydrationCyan)
                            Text("Rotação de ombros • Mobilidade de anca • 20 polichinelos leves", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { warmupDone = true }, modifier = Modifier.testTag("complete_warmup_button")) {
                            Text("Feito", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = when {
                    isCompleted -> "completed"
                    isResting -> "resting"
                    else -> "active"
                },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "workout_phase"
            ) { phase ->
                when (phase) {
                    "completed" -> {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(58.dp))
                                Text("Treino concluído!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "$sessionSetsDone séries • ${sessionVolumeKg.toInt()} kg de volume total",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(strings.fatigueQuestion, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    (1..5).forEach { r ->
                                        val sel = fatigueRating == r
                                        Surface(
                                            onClick = { fatigueRating = r },
                                            shape = CircleShape,
                                            color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                                                Text("$r", fontWeight = FontWeight.Bold, color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                }
                                // Quick feedback chips for Personal Trainer real-time alert
                                val quickFeedbacks = listOf("Fácil", "Equilibrado", "Treino muito pesado", "Senti dor no ombro", "Senti dor no joelho")
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    quickFeedbacks.forEach { fb ->
                                        val selected = feedbackNote == fb
                                        Surface(
                                            onClick = { feedbackNote = fb },
                                            shape = CircleShape,
                                            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = fb,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                                // Cool-down / stretching block
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SemanticColors.HydrationCyan.copy(alpha = 0.16f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Alongamento final (3 min)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text("Peito, lombar e pernas • 30s cada lado", style = MaterialTheme.typography.bodySmall)
                                        }
                                        TextButton(onClick = { cooldownDone = true }) {
                                            Text(if (cooldownDone) "Concluído ✓" else "Marcar", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                // Share Card Button (Instagram Stories / WhatsApp)
                                val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
                                val isDark = profile.themeMode == "dark"
                                Button(
                                    onClick = {
                                        val durationMin = (((System.currentTimeMillis() - sessionStartMs) / 60_000L).toInt()).coerceAtLeast(1)
                                        WorkoutShareHelper.shareWorkoutCard(
                                            context = context,
                                            workoutTitle = workout.title,
                                            durationMinutes = durationMin,
                                            totalVolumeKg = sessionVolumeKg,
                                            setsCount = sessionSetsDone,
                                            userName = onboarding.userName,
                                            accentColorArgb = primaryArgb,
                                            isDarkTheme = isDark
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_workout_card_button")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Partilhar Cartão (Stories / WhatsApp)", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        val durationMin = (((System.currentTimeMillis() - sessionStartMs) / 60_000L).toInt()).coerceAtLeast(1)
                                        viewModel.finishWorkoutSession(workout, sessionVolumeKg, sessionSetsDone, durationMin, fatigueRating, feedbackNote)
                                        viewModel.navigateTo(AppScreen.DASHBOARD)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    Text(strings.saveBtn)
                                }
                                OutlinedButton(
                                    onClick = {
                                        currentExerciseIndex = 0
                                        currentSet = 1
                                        isCompleted = false
                                        sessionVolumeKg = 0f
                                        sessionSetsDone = 0
                                        sessionStartMs = System.currentTimeMillis()
                                        isPlaying = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Repetir treino")
                                }
                            }
                        }
                    }

                    "resting" -> {
                        val progress = (restTimeRemaining.toFloat() / restTotalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                MinimalPill(
                                    text = strings.restTimerTitle,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(152.dp)) {
                                    CircularProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxSize(),
                                        strokeWidth = 10.dp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text("${restTimeRemaining}s", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "${exercise?.name.orEmpty()} • Série $currentSet/${exercise?.sets ?: 1}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { restEndTimeMs += 15_000L; restTotalSeconds += 15 },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text("+15s")
                                    }
                                    Button(
                                        onClick = {
                                            isResting = false
                                            exerciseElapsedSeconds = 0
                                            isPlaying = true
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("skip_rest_button")
                                    ) {
                                        Text(strings.skipRest)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (exercise != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                ExerciseVideoGuidePlayer(
                                    exercise = exercise,
                                    isPlaying = isPlaying,
                                    elapsedSeconds = exerciseElapsedSeconds,
                                    onTogglePlay = { isPlaying = !isPlaying }
                                )

                                // Exercise card with Swap button & quick tips
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                MinimalPill(text = "Série $currentSet/${exercise.sets}")
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(exercise.muscleGroup.labelPt, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            TextButton(
                                                onClick = { swapTargetIndex = currentExerciseIndex },
                                                modifier = Modifier.testTag("swap_exercise_button")
                                            ) {
                                                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(strings.swapExercise)
                                            }
                                        }

                                        Text(exercise.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                        Text(exercise.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "Evitar: ${exercise.commonError}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }

                                // Fast Progressive Overload Set Logger
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Registo rápido", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            if (previousLog != null) {
                                                Text(
                                                    "${strings.previousLabel}: ${String.format("%.1f", previousLog.weightKg)} kg × ${previousLog.reps}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            // Weight stepper
                                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(strings.weightKg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    FilledTonalIconButton(onClick = { if (inputWeightKg >= 2.5f) inputWeightKg -= 2.5f }) {
                                                        Icon(Icons.Default.Remove, contentDescription = "-2.5 kg")
                                                    }
                                                    Text(
                                                        text = if (inputWeightKg % 1f == 0f) "${inputWeightKg.toInt()}" else String.format("%.1f", inputWeightKg),
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp)
                                                    )
                                                    FilledTonalIconButton(onClick = { inputWeightKg += 2.5f }) {
                                                        Icon(Icons.Default.Add, contentDescription = "+2.5 kg")
                                                    }
                                                }
                                            }
                                            // Reps stepper
                                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(strings.repsLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    FilledTonalIconButton(onClick = { if (inputReps > 1) inputReps-- }) {
                                                        Icon(Icons.Default.Remove, contentDescription = "-1 rep")
                                                    }
                                                    Text(
                                                        text = "$inputReps",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 10.dp)
                                                    )
                                                    FilledTonalIconButton(onClick = { inputReps++ }) {
                                                        Icon(Icons.Default.Add, contentDescription = "+1 rep")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Primary Action Bar
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { isPlaying = !isPlaying },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.height(54.dp)
                                    ) {
                                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                                    }
                                    Button(
                                        onClick = { logSetAndAdvance() },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .testTag("complete_set_button")
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        val isLast = currentExerciseIndex == workout.exercises.size - 1 && currentSet == exercise.sets
                                        Text(
                                            text = if (isLast) strings.finishWorkout else strings.completeSet,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Full Workout List with Swap icons
            if (!isCompleted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Exercícios do dia", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${sessionVolumeKg.toInt()} kg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    workout.exercises.forEachIndexed { idx, item ->
                        val active = idx == currentExerciseIndex
                        val done = idx < currentExerciseIndex
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentExerciseIndex = idx
                                    currentSet = 1
                                    isResting = false
                                    exerciseElapsedSeconds = 0
                                    isPlaying = true
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            done -> MaterialTheme.colorScheme.primary
                                            active -> MaterialTheme.colorScheme.secondary
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (done) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                            } else {
                                                Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                                        Text("${item.sets}x ${item.reps} • ${item.restSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { swapTargetIndex = idx }) {
                                    Icon(Icons.Default.SwapHoriz, contentDescription = strings.swapExercise, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showCalculators) {
        WorkoutCalculatorsDialog(
            strings = strings,
            defaultWeightKg = inputWeightKg.coerceAtLeast(20f),
            onDismiss = { showCalculators = false }
        )
    }

    if (showLibrary) {
        ExerciseLibraryDialog(
            strings = strings,
            onAddExercise = { ex ->
                viewModel.addExerciseToTodayWorkout(ex)
                showLibrary = false
            },
            onDismiss = { showLibrary = false }
        )
    }

    if (showPlansModalities) {
        WorkoutPlansAndModalitiesDialog(
            currentModality = onboarding.modality,
            currentPlanId = onboarding.selectedPlanId,
            onSelectModality = { mod ->
                viewModel.selectWorkoutModality(mod)
                currentExerciseIndex = 0
                currentSet = 1
            },
            onSelectPlan = { plan ->
                viewModel.applyWorkoutPlanPreset(plan)
                currentExerciseIndex = 0
                currentSet = 1
            },
            onDismiss = { showPlansModalities = false }
        )
    }

    val swapIdx = swapTargetIndex
    if (swapIdx != null && workout != null) {
        val currentEx = workout.exercises.getOrNull(swapIdx)
        if (currentEx != null) {
            SwapExerciseDialog(
                current = currentEx,
                strings = strings,
                onSelect = { replacement -> viewModel.swapExerciseInWorkout(selectedDayIndex, swapIdx, replacement) },
                onDismiss = { swapTargetIndex = null }
            )
        }
    }
}
