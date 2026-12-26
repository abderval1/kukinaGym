package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BmiResult
import com.example.i18n.Strings
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.AnamnesisDialog
import com.example.ui.components.BodyMeasurementDialog
import com.example.ui.components.DailyCheckInDialog
import com.example.ui.components.LeanCoachBottomBar
import com.example.ui.components.MinimalPill
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(viewModel: LeanCoachViewModel) {
    val lang by viewModel.language.collectAsState()
    val strings = remember(lang) { Strings.forLanguage(lang) }
    val checkIns by viewModel.checkIns.collectAsState()
    val onboarding by viewModel.onboardingState.collectAsState()
    val volumeByMuscle by viewModel.volumeByMuscle.collectAsState()
    val personalRecords by viewModel.personalRecords.collectAsState()
    val workoutHistory by viewModel.workoutHistory.collectAsState()
    val measurements by viewModel.measurements.collectAsState()
    val progressPhotos by viewModel.progressPhotos.collectAsState()
    val achievements by viewModel.achievements.collectAsState()

    var showCheckInDialog by remember { mutableStateOf(false) }
    var showMeasurementDialog by remember { mutableStateOf(false) }
    var showAnamnesisDialog by remember { mutableStateOf(false) }
    var pendingPhotoLabel by remember { mutableStateOf("Antes") }

    // Zero-permission Android Photo Picker (Play Policy compliant!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.savePrivateProgressPhoto(pendingPhotoLabel, uri)
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    val weightsChronological = remember(checkIns) { checkIns.map { it.weightKg }.reversed() }
    val latestWeight = weightsChronological.lastOrNull() ?: onboarding.currentWeightKg
    val startWeight = weightsChronological.firstOrNull() ?: latestWeight
    val weightDelta = latestWeight - startWeight
    val maxVolume = (volumeByMuscle.values.maxOrNull() ?: 1f).coerceAtLeast(1f)

    val beforePhoto = progressPhotos.firstOrNull { it.label == "Antes" }
    val afterPhoto = progressPhotos.firstOrNull { it.label == "Depois" }

    BackHandler { viewModel.navigateTo(AppScreen.DASHBOARD) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(strings.navProgress, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backBtn)
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { showCheckInDialog = true },
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("progress_add_checkin_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Check-in")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            LeanCoachBottomBar(currentScreen = AppScreen.PROGRESS, strings = strings, onNavigate = { viewModel.navigateTo(it) })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Summary Row with automatic BMI (IMC)
            item {
                val bmi = remember(latestWeight, onboarding.heightCm) { BmiResult.calculate(latestWeight, onboarding.heightCm) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryStatCard("Atual", "${String.format("%.1f", latestWeight)} kg", Modifier.weight(1f))
                        SummaryStatCard(
                            "Variação",
                            "${if (weightDelta <= 0) "" else "+"}${String.format("%.1f", weightDelta)} kg",
                            Modifier.weight(1f),
                            highlightColor = if (weightDelta <= 0) primaryColor else secondaryColor
                        )
                        SummaryStatCard("IMC", String.format("%.1f", bmi.value), Modifier.weight(1f), highlightColor = primaryColor)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("IMC: ${String.format("%.1f", bmi.value)} • ${bmi.categoryPt}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            FilledTonalButton(onClick = { showAnamnesisDialog = true }) {
                                Text("Anamnese")
                            }
                        }
                    }
                }
            }

            // Weight Evolution Curve
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Evolução de peso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            MinimalPill(text = "Meta: ${onboarding.targetWeightKg.toInt()} kg")
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        if (weightsChronological.isNotEmpty()) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp)
                            ) {
                                val minVal = (weightsChronological.minOrNull() ?: 60f) - 0.8f
                                val maxVal = (weightsChronological.maxOrNull() ?: 80f) + 0.8f
                                val range = (maxVal - minVal).coerceAtLeast(1f)
                                val topPad = 14f
                                val drawHeight = size.height - 28f
                                for (i in 0..2) {
                                    val y = topPad + (drawHeight / 2f) * i
                                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                                }
                                val stepX = if (weightsChronological.size > 1) size.width / (weightsChronological.size - 1) else 0f
                                val pts = weightsChronological.mapIndexed { idx, w ->
                                    val x = if (weightsChronological.size > 1) idx * stepX else size.width / 2f
                                    val y = topPad + drawHeight - ((w - minVal) / range) * drawHeight
                                    Offset(x, y)
                                }
                                if (pts.size > 1) {
                                    val line = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) {
                                            val midX = (pts[i - 1].x + pts[i].x) / 2f
                                            cubicTo(midX, pts[i - 1].y, midX, pts[i].y, pts[i].x, pts[i].y)
                                        }
                                    }
                                    val fill = Path().apply {
                                        addPath(line)
                                        lineTo(pts.last().x, size.height)
                                        lineTo(pts.first().x, size.height)
                                        close()
                                    }
                                    drawPath(fill, Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent)))
                                    drawPath(line, primaryColor, style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                }
                                pts.forEachIndexed { idx, p ->
                                    drawCircle(Color.White, radius = if (idx == pts.lastIndex) 10f else 7f, center = p)
                                    drawCircle(if (idx == pts.lastIndex) secondaryColor else primaryColor, radius = if (idx == pts.lastIndex) 6f else 4f, center = p)
                                }
                            }
                        } else {
                            Text(
                                text = "Regista o teu primeiro check-in diário para acompanhar o gráfico de evolução.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Weekly Consistency Calendar (28-day grid)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.consistencyCalendar, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val activeCount = workoutHistory.size.coerceAtMost(28)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (week in 0 until 4) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    for (day in 0 until 7) {
                                        val index = week * 7 + day
                                        val isCompleted = index < activeCount
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isCompleted) primaryColor else MaterialTheme.colorScheme.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Volume by Muscle Group
            if (volumeByMuscle.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(strings.volumeByMuscle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            volumeByMuscle.entries.sortedByDescending { it.value }.forEach { (group, vol) ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(group.labelPt, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                        Text("${vol.toInt()} kg", style = MaterialTheme.typography.bodySmall, color = primaryColor, fontWeight = FontWeight.Bold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (vol / maxVolume).coerceIn(0.05f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape),
                                        color = primaryColor,
                                        trackColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Personal Records (PRs)
            if (personalRecords.isNotEmpty()) {
                item {
                    Text(strings.personalRecords, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(personalRecords.take(4), key = { it.exerciseName }) { pr ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(pr.exerciseName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${pr.bestWeightKg} kg × ${pr.bestReps} reps", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            MinimalPill(text = "1RM ${String.format("%.1f", pr.estimated1RmKg)} kg")
                        }
                    }
                }
            }

            // Private Before & After Photos (Zero-permission Android Photo Picker)
            item {
                Text(strings.beforeAfterPhotos, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PhotoComparisonCard(
                        label = "Antes",
                        filePath = beforePhoto?.filePath,
                        dateLabel = beforePhoto?.date,
                        onPick = {
                            pendingPhotoLabel = "Antes"
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PhotoComparisonCard(
                        label = "Depois",
                        filePath = afterPhoto?.filePath,
                        dateLabel = afterPhoto?.date,
                        onPick = {
                            pendingPhotoLabel = "Depois"
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Body Measurements Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Straighten, contentDescription = null, tint = primaryColor, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.bodyMeasurements, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(onClick = { showMeasurementDialog = true }) {
                                Text("+ Medida")
                            }
                        }
                        val latestM = measurements.firstOrNull()
                        if (latestM != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                MeasurePill("Cintura", "${latestM.waistCm} cm")
                                MeasurePill("Peito", "${latestM.chestCm} cm")
                                MeasurePill("Braço", "${latestM.armCm} cm")
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                MeasurePill("Anca", "${latestM.hipCm} cm")
                                MeasurePill("Coxa", "${latestM.thighCm} cm")
                                MeasurePill("Data", latestM.date)
                            }
                        }
                    }
                }
            }

            // Achievements & Streaks
            item {
                Text(strings.achievementsTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    achievements.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (badge.unlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (badge.unlocked) primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.EmojiEvents,
                                                contentDescription = null,
                                                tint = if (badge.unlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(badge.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(badge.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                MinimalPill(
                                    text = badge.progressText,
                                    containerColor = if (badge.unlocked) primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (badge.unlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCheckInDialog) {
        DailyCheckInDialog(
            initialWeightKg = latestWeight,
            strings = strings,
            onDismiss = { showCheckInDialog = false },
            onSave = { weight, water, sleep, energy, adhered ->
                viewModel.addCheckIn(weight, water, sleep, energy, adhered)
                showCheckInDialog = false
            }
        )
    }

    if (showMeasurementDialog) {
        BodyMeasurementDialog(
            defaultWeightKg = latestWeight,
            strings = strings,
            onSave = { w, wa, ch, arm, hip, thigh ->
                viewModel.addBodyMeasurement(w, wa, ch, arm, hip, thigh)
            },
            onDismiss = { showMeasurementDialog = false }
        )
    }

    if (showAnamnesisDialog) {
        AnamnesisDialog(
            defaultClientName = onboarding.userName.ifBlank { "Aluno" },
            submittedByRole = "STUDENT",
            onSave = { client, rest, inj, bf, folds, perim ->
                viewModel.submitAnamnesis(client, rest, inj, bf, folds, perim, "STUDENT")
            },
            onDismiss = { showAnamnesisDialog = false }
        )
    }
}

@Composable
private fun PhotoComparisonCard(
    label: String,
    filePath: String?,
    dateLabel: String?,
    onPick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .aspectRatio(0.85f)
            .clickable(onClick = onPick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (filePath != null && File(filePath).exists()) {
                AsyncImage(
                    model = File(filePath),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(label, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    if (dateLabel != null) Text(dateLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Tocar para adicionar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun MeasurePill(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlightColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = highlightColor)
        }
    }
}
