package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.OutdoorActivityType
import com.example.data.OutdoorSession
import com.example.i18n.Strings
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.LeanCoachBottomBar
import com.example.ui.components.MinimalPill
import com.example.ui.theme.SemanticColors
import com.example.util.OutdoorTrackVideoExporter
import com.example.util.Track3DProjector
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutdoorTrackerScreen(viewModel: LeanCoachViewModel) {
    val context = LocalContext.current
    val lang by viewModel.language.collectAsState()
    val strings = remember(lang) { Strings.forLanguage(lang) }
    val live by viewModel.liveOutdoor.collectAsState()
    val sessions by viewModel.outdoorSessions.collectAsState()
    val accentColorArgb = MaterialTheme.colorScheme.primary.toArgb()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedNote by remember { mutableStateOf(false) }
    var selectedReplaySession by remember { mutableStateOf<OutdoorSession?>(null) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var customRunTitle by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        permissionDeniedNote = !granted
        if (granted && !live.isTracking) {
            viewModel.startOutdoorTracking(live.activityType)
        }
    }

    // 1-second stopwatch while tracking
    LaunchedEffect(live.isTracking, live.isPaused) {
        while (live.isTracking && !live.isPaused) {
            delay(1000L)
            viewModel.tickOutdoorTimer()
        }
    }

    // Bind real Android LocationManager only while actively tracking & permitted
    DisposableEffect(live.isTracking, live.isPaused, hasLocationPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        var listener: LocationListener? = null
        if (live.isTracking && !live.isPaused && hasLocationPermission && locationManager != null) {
            val locListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    viewModel.onOutdoorLocationFix(
                        lat = location.latitude,
                        lng = location.longitude,
                        altitudeM = location.altitude,
                        speedMps = if (location.hasSpeed()) location.speed else 0f
                    )
                }
                @Deprecated("Deprecated in Android API")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }
            listener = locListener
            @SuppressLint("MissingPermission")
            fun bindProviders() {
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    runCatching {
                        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1500L, 2f, locListener)
                    }
                }
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    runCatching {
                        locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2500L, 4f, locListener)
                    }
                }
            }
            bindProviders()
        }
        onDispose {
            if (listener != null && locationManager != null) {
                runCatching { locationManager.removeUpdates(listener) }
            }
        }
    }

    BackHandler { viewModel.navigateTo(AppScreen.DASHBOARD) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Corrida & Caminhada GPS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Track em tempo real e vídeo 3D do percurso", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backBtn)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            LeanCoachBottomBar(currentScreen = AppScreen.OUTDOOR_TRACKER, strings = strings, onNavigate = { viewModel.navigateTo(it) })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Activity selector chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutdoorActivityType.entries.forEach { act ->
                        val selected = live.activityType == act
                        val icon = when (act) {
                            OutdoorActivityType.RUN -> Icons.AutoMirrored.Filled.DirectionsRun
                            OutdoorActivityType.WALK, OutdoorActivityType.HIKE -> Icons.AutoMirrored.Filled.DirectionsWalk
                            OutdoorActivityType.TRAIL -> Icons.Default.Terrain
                            OutdoorActivityType.CYCLING -> Icons.AutoMirrored.Filled.DirectionsBike
                        }
                        Surface(
                            onClick = { viewModel.selectOutdoorActivityType(act) },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("outdoor_type_${act.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    act.labelPt,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Live Tracker & 3D Preview Card
            item {
                val previewSession = remember(live) {
                    OutdoorSession(
                        activityType = live.activityType,
                        title = "${live.activityType.labelPt} ao Vivo",
                        distanceMeters = live.distanceMeters,
                        durationSeconds = live.elapsedSeconds,
                        avgPaceSecPerKm = if (live.distanceMeters >= 20f) (live.elapsedSeconds / (live.distanceMeters / 1000f)).toInt() else 0,
                        elevationGainM = live.elevationGainM,
                        calories = ((live.activityType.metValue * 70f * (live.elapsedSeconds / 3600f))).toInt(),
                        dateLabel = "Agora",
                        points = live.points
                    )
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (live.hasGpsSignal) Icons.Default.GpsFixed else Icons.Default.GpsNotFixed,
                                    contentDescription = null,
                                    tint = if (live.hasGpsSignal) SemanticColors.NutritionEmerald else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        !live.isTracking -> "GPS Pronto para ${live.activityType.labelPt}"
                                        live.hasGpsSignal -> "GPS Ativo (${live.points.size} pts)"
                                        else -> "A procurar sinal GPS..."
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            MinimalPill(
                                text = live.activityType.labelPt,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Live 3D terrain canvas
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .clip(RoundedCornerShape(18.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawIntoCanvas { canvas ->
                                    Track3DProjector.draw3DTrackOnAndroidCanvas(
                                        canvas = canvas.nativeCanvas,
                                        width = size.width,
                                        height = size.height,
                                        session = previewSession,
                                        progress = 1f,
                                        yawRad = 0.35f,
                                        pitchRad = 0.90f,
                                        accentColor = accentColorArgb,
                                        includeHud = false
                                    )
                                }
                            }
                            if (!live.isTracking || live.points.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = if (!live.isTracking) "Inicia para desenhar o trajecto 3D ao vivo" else "Move-te ao ar livre para traçar a rota 3D",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        // Live metrics
                        val mins = live.elapsedSeconds / 60
                        val secs = live.elapsedSeconds % 60
                        val paceStr = if (live.distanceMeters >= 30f) {
                            val p = (live.elapsedSeconds / (live.distanceMeters / 1000f)).toInt()
                            String.format("%d'%02d\"", p / 60, p % 60)
                        } else "--'--\""

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutdoorMetricItem("Distância", String.format("%.2f km", live.distanceMeters / 1000f), MaterialTheme.colorScheme.primary)
                            OutdoorMetricItem("Tempo", String.format("%02d:%02d", mins, secs), MaterialTheme.colorScheme.onSurface)
                            OutdoorMetricItem("Ritmo", paceStr, MaterialTheme.colorScheme.secondary)
                            OutdoorMetricItem("Elevação", "+${live.elevationGainM.toInt()} m", SemanticColors.HydrationCyan)
                        }

                        AnimatedVisibility(visible = permissionDeniedNote) {
                            Text(
                                text = "Permissão de localização necessária para registar corrida ou caminhada por GPS.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (!live.isTracking) {
                            Button(
                                onClick = {
                                    if (hasLocationPermission) {
                                        viewModel.startOutdoorTracking(live.activityType)
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("start_outdoor_tracking_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Iniciar ${live.activityType.labelPt}", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { if (live.isPaused) viewModel.resumeOutdoorTracking() else viewModel.pauseOutdoorTracking() },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(if (live.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (live.isPaused) "Retomar" else "Pausar")
                                }
                                Button(
                                    onClick = {
                                        customRunTitle = ""
                                        showFinishDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("finish_outdoor_tracking_button")
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Terminar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Histórico de Tracks & Vídeo 3D (${sessions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (sessions.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Ainda sem percursos guardados", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Inicia uma corrida, caminhada ou trilho acima para gerar o teu percurso no mapa em 3D e partilhar em vídeo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(sessions, key = { it.id }) { session ->
                    Surface(
                        onClick = { selectedReplaySession = session },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().testTag("outdoor_session_card_${session.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${session.activityType.labelPt} • ${session.dateLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(session.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MinimalPill(text = "3D Vídeo", containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                    IconButton(onClick = { viewModel.deleteOutdoorSession(session.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Apagar", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                OutdoorMetricItem("Distância", String.format("%.2f km", session.distanceKm), MaterialTheme.colorScheme.primary)
                                OutdoorMetricItem("Duração", session.formattedDuration(), MaterialTheme.colorScheme.onSurface)
                                OutdoorMetricItem("Ritmo", session.formattedPace(), MaterialTheme.colorScheme.secondary)
                                OutdoorMetricItem("Kcal", "${session.calories}", SemanticColors.NutritionEmerald)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Guardar ${live.activityType.labelPt}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Distância: ${String.format("%.2f", live.distanceMeters / 1000f)} km • ${live.points.size} pontos GPS",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = customRunTitle,
                        onValueChange = { customRunTitle = it },
                        label = { Text("Nome do percurso (opcional)") },
                        placeholder = { Text("Ex: Corrida Parque da Cidade") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showFinishDialog = false
                    val saved = viewModel.finishOutdoorTracking(customRunTitle)
                    if (saved != null) selectedReplaySession = saved
                }) {
                    Text("Guardar & Ver 3D")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFinishDialog = false
                    viewModel.discardOutdoorTracking()
                }) {
                    Text("Descartar", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    selectedReplaySession?.let { replaySession ->
        Outdoor3DFlyoverDialog(
            session = replaySession,
            accentColorArgb = accentColorArgb,
            onDismiss = { selectedReplaySession = null }
        )
    }
}

@Composable
private fun OutdoorMetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Outdoor3DFlyoverDialog(
    session: OutdoorSession,
    accentColorArgb: Int,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) }
    var is3DTilt by remember { mutableStateOf(true) }
    var isExportingVideo by remember { mutableStateOf(false) }

    // Smooth 3D flyover animation loop
    LaunchedEffect(isPlaying, session.id) {
        while (isPlaying) {
            delay(33L) // ~30fps UI flyover animation
            progress = if (progress >= 1f) 0f else (progress + 0.0065f).coerceAtMost(1f)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${session.activityType.labelPt} • ${String.format("%.2f", session.distanceKm)} km", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val yaw = -0.35f + progress * 1.15f
                        val pitch = if (is3DTilt) 0.90f else 0.08f
                        drawIntoCanvas { canvas ->
                            Track3DProjector.draw3DTrackOnAndroidCanvas(
                                canvas = canvas.nativeCanvas,
                                width = size.width,
                                height = size.height,
                                session = session,
                                progress = progress,
                                yawRad = yaw,
                                pitchRad = pitch,
                                accentColor = accentColorArgb,
                                includeHud = true
                            )
                        }
                    }
                }

                Slider(
                    value = progress,
                    onValueChange = { isPlaying = false; progress = it },
                    valueRange = 0f..1f
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { isPlaying = !isPlaying },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPlaying) "Pausar" else "Animar")
                    }
                    OutlinedButton(
                        onClick = { progress = 0f; isPlaying = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = "Reiniciar", modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(
                        onClick = { is3DTilt = !is3DTilt },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Terrain, contentDescription = "Vista 3D/2D", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (is3DTilt) "3D" else "2D")
                    }
                }

                Button(
                    onClick = {
                        if (isExportingVideo) return@Button
                        isExportingVideo = true
                        scope.launch {
                            OutdoorTrackVideoExporter.exportAndShare3DTrackVideo(context, session, accentColorArgb)
                            isExportingVideo = false
                        }
                    },
                    enabled = !isExportingVideo,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_3d_track_video_button")
                ) {
                    if (isExportingVideo) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("A gerar vídeo 3D MP4...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.VideoFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Partilhar Vídeo 3D (MP4)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                scope.launch {
                    val file = OutdoorTrackVideoExporter.generate3DTrackSnapshotPng(context, session, accentColorArgb)
                    val uri = file?.let { OutdoorTrackVideoExporter.safeFileProviderUri(context, it) }
                    if (uri != null) {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(android.content.Intent.EXTRA_STREAM, uri)
                            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching { context.startActivity(android.content.Intent.createChooser(intent, "Partilhar Mapa 3D")) }
                    }
                }
            }) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Imagem 3D")
            }
        }
    )
}
