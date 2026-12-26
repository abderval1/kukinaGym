package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExerciseItem
import com.example.data.ExerciseVisual
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.ui.AppScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LeanCoachImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }

    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun LeanCoachBottomBar(
    currentScreen: AppScreen,
    strings: AppStrings,
    onNavigate: (AppScreen) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        val itemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
        )

        NavigationBarItem(
            selected = currentScreen == AppScreen.DASHBOARD,
            onClick = { onNavigate(AppScreen.DASHBOARD) },
            icon = { Icon(if (currentScreen == AppScreen.DASHBOARD) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = strings.navToday) },
            label = { Text(strings.navToday, style = MaterialTheme.typography.labelSmall) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_home")
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.WORKOUT_PLAYER,
            onClick = { onNavigate(AppScreen.WORKOUT_PLAYER) },
            icon = { Icon(if (currentScreen == AppScreen.WORKOUT_PLAYER) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter, contentDescription = strings.navWorkout) },
            label = { Text(strings.navWorkout, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_workout")
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.OUTDOOR_TRACKER,
            onClick = { onNavigate(AppScreen.OUTDOOR_TRACKER) },
            icon = { Icon(if (currentScreen == AppScreen.OUTDOOR_TRACKER) Icons.AutoMirrored.Filled.DirectionsRun else Icons.AutoMirrored.Outlined.DirectionsRun, contentDescription = "GPS") },
            label = { Text("GPS", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_outdoor")
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.MEAL_PLAN,
            onClick = { onNavigate(AppScreen.MEAL_PLAN) },
            icon = { Icon(if (currentScreen == AppScreen.MEAL_PLAN) Icons.Filled.Restaurant else Icons.Outlined.Restaurant, contentDescription = strings.navMeals) },
            label = { Text(strings.navMeals, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_meals")
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.PROGRESS,
            onClick = { onNavigate(AppScreen.PROGRESS) },
            icon = { Icon(if (currentScreen == AppScreen.PROGRESS) Icons.Filled.Timeline else Icons.Outlined.Timeline, contentDescription = strings.navProgress) },
            label = { Text(strings.navProgress, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_progress")
        )
    }
}

@Composable
fun ExerciseVideoGuidePlayer(
    exercise: ExerciseItem,
    isPlaying: Boolean,
    elapsedSeconds: Int,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageRes = when (exercise.visual) {
        ExerciseVisual.SQUAT -> R.drawable.img_exercise_squat
        ExerciseVisual.PLANK -> R.drawable.img_exercise_plank
        ExerciseVisual.FLOW -> R.drawable.img_hero_workout
    }

    val totalSeconds = exercise.tempoSeconds.coerceAtLeast(10)
    val progress = (elapsedSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)

    val infiniteTransition = rememberInfiniteTransition(label = "exercise_motion")
    val animScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val animOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    val cues = if (exercise.cues.isNotEmpty()) exercise.cues else listOf("Core firme", "Respira fundo")
    var cueIndex by remember(exercise.id) { mutableIntStateOf(0) }
    LaunchedEffect(isPlaying, exercise.id) {
        while (isPlaying) {
            delay(3200L)
            cueIndex = (cueIndex + 1) % cues.size
        }
    }

    val phaseText = when {
        !isPlaying -> "Pausado"
        exercise.visual == ExerciseVisual.PLANK -> if ((elapsedSeconds / 3) % 2 == 0) "Mantém • Core firme" else "Inspira • Linha reta"
        exercise.visual == ExerciseVisual.SQUAT -> when (elapsedSeconds % 5) {
            0, 1 -> "Desce devagar"
            2 -> "Segura firme"
            else -> "Sobe expirando"
        }
        else -> if ((elapsedSeconds / 2) % 2 == 0) "Ritmo constante" else "Respira leve"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onTogglePlay)
            .testTag("exercise_video_player")
    ) {
        LeanCoachImage(
            resId = imageRes,
            contentDescription = exercise.name,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (isPlaying) animScale else 1f
                    scaleY = if (isPlaying) animScale else 1f
                    translationY = if (isPlaying) animOffsetY else 0f
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.24f), Color.Transparent, Color.Black.copy(alpha = 0.72f))
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.52f)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) MaterialTheme.colorScheme.secondary else Color.White.copy(alpha = 0.6f))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlaying) "LOOP" else "PAUSA",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                onClick = {
                    val query = Uri.encode(exercise.videoSearchQuery.ifBlank { "${exercise.name} execucao correta" })
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$query"))
                    runCatching { context.startActivity(intent) }
                },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.52f),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("HD", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.OpenInNew, contentDescription = "Abrir vídeo", tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }
        }

        if (!isPlaying) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = cues[cueIndex],
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "cue_ticker"
                    ) { cue ->
                        Text(text = cue, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(text = phaseText, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                }
                Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.45f)) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${elapsedSeconds}s / ${totalSeconds}s", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = Color.White.copy(alpha = 0.30f)
            )
        }
    }
}

@Composable
fun DailyCheckInDialog(
    initialWeightKg: Float,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (weight: Float, water: Int, sleep: Float, energy: Int, adhered: Boolean) -> Unit
) {
    var weightText by remember { mutableStateOf(String.format("%.1f", initialWeightKg).replace(',', '.')) }
    var waterGlasses by remember { mutableIntStateOf(7) }
    var sleepHours by remember { mutableFloatStateOf(7.5f) }
    var energyLevel by remember { mutableIntStateOf(4) }
    var adhered by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.dailyCheckIn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Peso (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Água (copos)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (waterGlasses > 0) waterGlasses-- }) { Icon(Icons.Default.Remove, contentDescription = "-") }
                        Text("$waterGlasses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (waterGlasses < 20) waterGlasses++ }) { Icon(Icons.Default.Add, contentDescription = "+") }
                    }
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sono", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("${String.format("%.1f", sleepHours)} h", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(value = sleepHours, onValueChange = { sleepHours = (it * 2).toInt() / 2f }, valueRange = 4f..10f, steps = 11)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { level ->
                        val selected = energyLevel == level
                        Surface(
                            onClick = { energyLevel = level },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text("$level", color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Plano cumprido", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Switch(checked = adhered, onCheckedChange = { adhered = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = weightText.replace(',', '.').toFloatOrNull() ?: initialWeightKg
                    onSave(parsed, waterGlasses, sleepHours, energyLevel, adhered)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@Composable
fun LanguagePickerDialog(
    currentLanguage: AppLanguage,
    title: String,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(AppLanguage.entries) { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        onClick = {
                            onSelect(lang)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${lang.nativeName} (${lang.shortLabel})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        }
    )
}

@Composable
fun AccountAuthDialog(
    strings: AppStrings,
    currentEmail: String?,
    onGoogleSuccess: (email: String, name: String?, uid: String) -> Unit,
    onRegisterNormal: (email: String, name: String) -> String?,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(currentEmail.orEmpty()) }
    var isRegisterMode by remember { mutableStateOf(true) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (currentEmail != null) strings.myAccountBtn else strings.createAccount, fontWeight = FontWeight.Bold) },
        text = {
            if (currentEmail != null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Sessão ativa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(currentEmail, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onLogout()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.logoutBtn, color = MaterialTheme.colorScheme.error)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (isGoogleLoading) return@OutlinedButton
                            isGoogleLoading = true
                            errorMsg = null
                            scope.launch {
                                when (val res = com.example.auth.GoogleAuthHelper.signInWithGoogle(context)) {
                                    is com.example.auth.GoogleAuthResult.Success -> {
                                        isGoogleLoading = false
                                        onGoogleSuccess(res.email, res.displayName, res.uid)
                                        onDismiss()
                                    }
                                    is com.example.auth.GoogleAuthResult.Cancelled -> {
                                        isGoogleLoading = false
                                    }
                                    is com.example.auth.GoogleAuthResult.Error -> {
                                        isGoogleLoading = false
                                        errorMsg = res.message
                                    }
                                }
                            }
                        },
                        enabled = !isGoogleLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_signin_button")
                    ) {
                        Text(if (isGoogleLoading) "A autenticar..." else strings.signInGoogle, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "ou com email",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; errorMsg = null },
                            label = { Text("Nome") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMsg = null },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    TextButton(onClick = { isRegisterMode = !isRegisterMode }) {
                        Text(if (isRegisterMode) "Já tenho conta" else "Criar conta nova")
                    }
                }
            }
        },
        confirmButton = {
            if (currentEmail == null) {
                Button(
                    onClick = {
                        if (email.contains("@")) {
                            val err = onRegisterNormal(email.trim(), name.trim())
                            if (err == null) onDismiss() else errorMsg = err
                        }
                    },
                    enabled = email.contains("@") && !isGoogleLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.continueBtn)
                }
            } else {
                TextButton(onClick = onDismiss) { Text("OK") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@Composable
fun MinimalPill(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    border: BorderStroke? = null
) {
    Surface(shape = CircleShape, color = containerColor, border = border) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

fun triggerRestCompleteAlert(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(350L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(350L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(350L)
            }
        }
    }
    runCatching {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
    }
}
