package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ClientProfile
import com.example.data.PaymentStatus
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.AnamnesisDialog
import com.example.ui.components.MinimalPill
import com.example.ui.components.WorkoutBuilderDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: LeanCoachViewModel) {
    val context = LocalContext.current
    val clients by viewModel.clients.collectAsState()
    val templates by viewModel.templates.collectAsState()
    val anamnesisList by viewModel.anamnesisList.collectAsState()
    val onboarding by viewModel.onboardingState.collectAsState()
    val unreadCount by viewModel.unreadNotificationCount.collectAsState()
    val isSystemAdmin by viewModel.isSystemAdmin.collectAsState()

    var isSystemAdminMode by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddClientDialog by remember { mutableStateOf(false) }
    var showBuilderDialog by remember { mutableStateOf(false) }
    var showAnamnesisDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<ClientProfile?>(null) }
    var remindingClient by remember { mutableStateOf<ClientProfile?>(null) }

    // Strict exclusive guard: ONLY gugurai923@gmail.com can ever view System Admin
    val effectiveSystemAdmin = isSystemAdmin && isSystemAdminMode

    BackHandler { viewModel.navigateTo(AppScreen.DASHBOARD) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (effectiveSystemAdmin) "Admin do Sistema" else "Personal Trainer",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Código: ${onboarding.trainerCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.NOTIFICATIONS) }) {
                        BadgedBox(badge = { if (unreadCount > 0) Badge { Text(if (unreadCount > 9) "9+" else "$unreadCount") } }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notificações", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Terminar Sessão",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Mode Switcher ONLY visible to the exclusive system administrator
            if (isSystemAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { isSystemAdminMode = false; selectedTab = 0 },
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isSystemAdminMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (!isSystemAdminMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mode_trainer_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                "Personal Trainer",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (!isSystemAdminMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        onClick = { isSystemAdminMode = true; selectedTab = 0 },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSystemAdminMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isSystemAdminMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mode_system_admin_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                "Admin Sistema",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSystemAdminMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (effectiveSystemAdmin) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("SaaS", maxLines = 1) })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Trainers", maxLines = 1) })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Global", maxLines = 1) })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Suporte", maxLines = 1) })
                }
                Spacer(modifier = Modifier.height(10.dp))
                SystemAdminContent(viewModel = viewModel, selectedTab = selectedTab)
            } else {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Alunos", maxLines = 1) })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Fichas", maxLines = 1) })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Anamnese", maxLines = 1) })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Pagos", maxLines = 1) })
                }
                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = { showAddClientDialog = true },
                                        modifier = Modifier.weight(1f).testTag("add_client_button")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Aluno")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, viewModel.getWhatsAppInviteText())
                                            }
                                            runCatching { context.startActivity(Intent.createChooser(intent, "Convidar aluno")) }
                                        },
                                        modifier = Modifier.weight(1f).testTag("whatsapp_invite_button")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Convite")
                                    }
                                }
                            }
                            if (clients.isEmpty()) {
                                item {
                                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Ainda não tens alunos adicionados. Toca em + Aluno ou partilha o teu código de convite.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            }
                            items(clients, key = { it.id }) { client ->
                                val isInactiveAlert = client.daysSinceLastWorkout > 3
                                Surface(
                                    onClick = { editingClient = client },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (isInactiveAlert) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(client.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text("${client.studentCode} • ${client.goal}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                            MinimalPill(text = client.paymentStatus.labelPt)
                                        }
                                        if (isInactiveAlert) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Há ${client.daysSinceLastWorkout} dias sem treinar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                                }
                                                TextButton(
                                                    onClick = {
                                                        viewModel.sendTrainerCustomReminder(
                                                            client,
                                                            "Sentimos a tua falta, ${client.name}! Bora retomar hoje com 20 minutos leves?"
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("rescue_client_${client.id}")
                                                ) {
                                                    Text("Enviar resgate", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Text("${client.currentWeight} kg → ${client.targetWeight} kg • Adesão ${client.adherencePercent}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        OutlinedButton(
                                            onClick = { remindingClient = client },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("remind_client_${client.id}")
                                        ) {
                                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Enviar Lembrete / Incentivo", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }

                    1 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Button(
                                    onClick = { showBuilderDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("open_workout_builder_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Criar Nova Ficha / Template")
                                }
                            }
                            if (templates.isEmpty()) {
                                item {
                                    Text("Ainda não criaste modelos de treino.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            items(templates, key = { it.id }) { tpl ->
                                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(tpl.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            MinimalPill(text = tpl.methodLabel)
                                        }
                                        Text("${tpl.exercisesSummary} • ${tpl.setsCount}×${tpl.repsTarget} • Cadência ${tpl.cadence}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        OutlinedButton(onClick = { viewModel.cloneTemplateToToday(tpl) }, modifier = Modifier.fillMaxWidth()) {
                                            Text("Clonar e Aplicar Hoje")
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }

                    2 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Button(onClick = { showAnamnesisDialog = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text("Nova Anamnese / Avaliação")
                                }
                            }
                            if (anamnesisList.isEmpty()) {
                                item {
                                    Text("Ainda não existem fichas de anamnese registadas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            items(anamnesisList, key = { it.id }) { item ->
                                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(item.clientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(item.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("Restrições: ${item.medicalRestrictions} • Lesões: ${item.injuries}", style = MaterialTheme.typography.bodySmall)
                                        Text("% Gordura: ${item.bodyFatPercent}% • ${item.skinfoldNotes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item { Text("Mensalidades dos Alunos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                            if (clients.isEmpty()) {
                                item {
                                    Text("Adiciona alunos para gerir mensalidades.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            items(clients, key = { "pay_${it.id}" }) { client ->
                                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(client.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text("$${String.format("%.2f", client.monthlyFeeUsd)} • Vence ${client.planExpiresLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            MinimalPill(text = client.paymentStatus.labelPt)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            PaymentStatus.entries.forEach { st ->
                                                val sel = client.paymentStatus == st
                                                Surface(
                                                    onClick = { viewModel.updateClientPaymentStatus(client.id, st) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                                        Text(st.labelPt, style = MaterialTheme.typography.labelSmall, color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                        }
                                        if (client.paymentStatus != PaymentStatus.PAID) {
                                            OutlinedButton(onClick = { viewModel.sendPaymentReminder(client) }, modifier = Modifier.fillMaxWidth()) {
                                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Enviar Lembrete de Pagamento")
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }
    }

    if (showBuilderDialog) {
        WorkoutBuilderDialog(
            onSave = { name, goal, method, cadence, exName, sets, reps, rest, weight, videoUri, apply ->
                viewModel.saveWorkoutTemplate(name, goal, method, cadence, exName, sets, reps, rest, weight, videoUri, apply)
            },
            onDismiss = { showBuilderDialog = false }
        )
    }

    if (showAnamnesisDialog) {
        AnamnesisDialog(
            defaultClientName = clients.firstOrNull()?.name ?: "Aluno",
            submittedByRole = "TRAINER",
            onSave = { name, rest, inj, bf, folds, perim ->
                viewModel.submitAnamnesis(name, rest, inj, bf, folds, perim, "TRAINER")
            },
            onDismiss = { showAnamnesisDialog = false }
        )
    }

    if (showAddClientDialog) {
        var name by remember { mutableStateOf("") }
        var goal by remember { mutableStateOf("Perda de Peso / Definição") }
        var weight by remember { mutableStateOf("70.0") }
        var targetWeight by remember { mutableStateOf("64.0") }
        AlertDialog(
            onDismissRequest = { showAddClientDialog = false },
            title = { Text("Adicionar Aluno") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, singleLine = true)
                    OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("Objetivo") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Peso") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = targetWeight, onValueChange = { targetWeight = it }, label = { Text("Meta") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        viewModel.addClient(name, goal, weight.replace(',', '.').toFloatOrNull() ?: 70f, targetWeight.replace(',', '.').toFloatOrNull() ?: 64f, "Pro ($17.99)")
                        showAddClientDialog = false
                    }
                }, enabled = name.isNotBlank()) { Text("Adicionar") }
            },
            dismissButton = { TextButton(onClick = { showAddClientDialog = false }) { Text("Cancelar") } }
        )
    }

    editingClient?.let { client ->
        var noteText by remember(client.id) { mutableStateOf(client.trainerNotes) }
        var targetText by remember(client.id) { mutableStateOf(client.targetWeight.toString()) }
        AlertDialog(
            onDismissRequest = { editingClient = null },
            title = { Text("${client.name} (${client.studentCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = targetText, onValueChange = { targetText = it }, label = { Text("Meta de peso (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("Nota / orientação") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateClientNote(client.id, noteText, targetText.replace(',', '.').toFloatOrNull() ?: client.targetWeight)
                    editingClient = null
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editingClient = null }) { Text("Cancelar") } }
        )
    }

    remindingClient?.let { client ->
        var message by remember(client.id) { mutableStateOf("") }
        val quickShortcuts = listOf(
            "Bora treinar hoje! Não falha no treino de pernas",
            "Lembra-te de beber água e bater a meta de proteína hoje!",
            "Vi que concluíste o treino de ontem com carga nova, parabéns!"
        )
        AlertDialog(
            onDismissRequest = { remindingClient = null },
            title = { Text("Enviar Lembrete / Incentivo", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Para: ${client.name} (${client.studentCode})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Atalhos rápidos (1 toque):", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    quickShortcuts.forEach { preset ->
                        Surface(
                            onClick = {
                                viewModel.sendTrainerCustomReminder(client, preset)
                                remindingClient = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Mensagem personalizada") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.sendTrainerCustomReminder(client, message)
                        remindingClient = null
                    },
                    enabled = message.isNotBlank(),
                    modifier = Modifier.testTag("send_custom_reminder_confirm")
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                TextButton(onClick = { remindingClient = null }) { Text("Cancelar") }
            }
        )
    }
}
