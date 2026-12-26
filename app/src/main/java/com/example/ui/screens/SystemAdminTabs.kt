package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.RevenueModel
import com.example.data.TrainerAccountStatus
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.MinimalPill

@Composable
fun SystemAdminContent(
    viewModel: LeanCoachViewModel,
    selectedTab: Int
) {
    val trainers by viewModel.trainers.collectAsState()
    val coupons by viewModel.coupons.collectAsState()
    val officialExercises by viewModel.officialExercises.collectAsState()
    val officialPrograms by viewModel.officialPrograms.collectAsState()
    val planLimits by viewModel.planLimits.collectAsState()
    val tickets by viewModel.tickets.collectAsState()
    val activityLogs by viewModel.activityLogs.collectAsState()
    val clients by viewModel.clients.collectAsState()
    val transactions by viewModel.billingTransactions.collectAsState()
    val funnel by viewModel.funnelSnapshot.collectAsState()
    val trialDay by viewModel.trialDayNumber.collectAsState()

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showAddCouponDialog by remember { mutableStateOf(false) }
    var showAddProgramDialog by remember { mutableStateOf(false) }
    var showBroadcastDialog by remember { mutableStateOf(false) }

    when (selectedTab) {
        // 0: Métricas SaaS + Funil de Conversão + Planos/Limites
        0 -> {
            val mrr = transactions.sumOf { it.amountUsd } + trainers.count { it.status == TrainerAccountStatus.ACTIVE } * 39.99
            val conversionRate = if (funnel.onboardingCompleted > 0) {
                (funnel.subscriptionConverted * 100) / funnel.onboardingCompleted
            } else 0
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Métricas SaaS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminStatTile("Alunos / Registos", "${clients.size} / ${funnel.onboardingCompleted}", Modifier.weight(1f))
                        AdminStatTile("MRR", "$${String.format("%.0f", mrr)}", Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminStatTile("Trainers", "${trainers.size} ativos", Modifier.weight(1f))
                        AdminStatTile("Conversão", "$conversionRate%", Modifier.weight(1f))
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Funil de Conversão (7 dias grátis)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("• onboarding_completed: ${funnel.onboardingCompleted}", style = MaterialTheme.typography.bodySmall)
                            Text("• trial_started: ${funnel.trialStarted}", style = MaterialTheme.typography.bodySmall)
                            Text("• first_workout_completed: ${funnel.firstWorkoutCompleted}", style = MaterialTheme.typography.bodySmall)
                            Text("• subscription_converted: ${funnel.subscriptionConverted}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("• limited_access_selected: ${funnel.limitedAccessSelected}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Pré-visualizar dia do teste (atual: Dia $trialDay)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(0, 2, 5, 6, 8, 10).forEach { d ->
                                    val sel = trialDay == d
                                    Surface(
                                        onClick = { viewModel.setSimulatedTrialDay(d) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "D$d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Modelo de Receita & Limites", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(planLimits.revenueModel.descriptionPt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                RevenueModel.entries.forEach { mode ->
                                    val sel = planLimits.revenueModel == mode
                                    Surface(
                                        onClick = { viewModel.updatePlanLimits(planLimits.freeTrainerMaxStudents, planLimits.proTrainerMaxStudents, planLimits.studioUnlimited, mode) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = mode.labelPt.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                        )
                                    }
                                }
                            }
                            Text("• Plano Grátis (Personal): até ${planLimits.freeTrainerMaxStudents} alunos", style = MaterialTheme.typography.bodySmall)
                            Text("• Plano Pro (Personal): até ${planLimits.proTrainerMaxStudents} alunos", style = MaterialTheme.typography.bodySmall)
                            Text("• Plano Studio: ${if (planLimits.studioUnlimited) "Ilimitado" else "150 alunos"}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Cupons Promocionais", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FilledTonalButton(onClick = { showAddCouponDialog = true }) { Text("+ Cupão") }
                    }
                }
                if (coupons.isEmpty()) {
                    item {
                        Text("Sem cupões criados. Toca em + Cupão para criar o primeiro.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(coupons, key = { it.id }) { coupon ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("${coupon.code} (-${coupon.discountPercent}%)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${coupon.usesCount} utilizações", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = coupon.active, onCheckedChange = { viewModel.toggleCoupon(coupon.id, it) })
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        // 1: Gestão de Personal Trainers (Aprovar / Suspender)
        1 -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Text("Contas de Personal Trainers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                if (trainers.isEmpty()) {
                    item {
                        Text("Ainda não existem Personal Trainers registados.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(trainers, key = { it.id }) { trainer ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(trainer.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${trainer.trainerCode} • ${trainer.credentialCode} • ${trainer.activeStudents} alunos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                MinimalPill(text = trainer.status.labelPt)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { viewModel.setTrainerStatus(trainer.id, TrainerAccountStatus.ACTIVE) }, modifier = Modifier.weight(1f)) {
                                    Text("Aprovar")
                                }
                                OutlinedButton(onClick = { viewModel.setTrainerStatus(trainer.id, TrainerAccountStatus.SUSPENDED) }, modifier = Modifier.weight(1f)) {
                                    Text("Suspender", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        // 2: Curadoria Global & Programas Oficiais
        2 -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Treinos Oficiais do App", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FilledTonalButton(onClick = { showAddProgramDialog = true }) { Text("+ Programa") }
                    }
                }
                if (officialPrograms.isEmpty()) {
                    item {
                        Text("Sem programas oficiais publicados. Toca em + Programa para adicionar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(officialPrograms, key = { it.id }) { prog ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(prog.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${prog.goalLabel} • ${prog.weeks} sem. • ${prog.daysPerWeek}x/sem.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            MinimalPill(text = "Oficial")
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Biblioteca Global", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FilledTonalButton(onClick = { showAddExerciseDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Exercício")
                        }
                    }
                }
                if (officialExercises.isEmpty()) {
                    item {
                        Text("Sem exercícios oficiais personalizados.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(officialExercises, key = { it.id }) { ex ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${ex.primaryMuscle} • ${ex.equipment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { viewModel.deleteOfficialExercise(ex.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        // 3: Avisos Globais, Tickets de Suporte & Registos
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = { showBroadcastDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enviar Notificação Global / Reengajamento")
                    }
                }
                item { Text("Tickets de Suporte", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                if (tickets.isEmpty()) {
                    item {
                        Text("Sem tickets de suporte abertos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(tickets, key = { it.id }) { ticket ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(ticket.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                MinimalPill(text = if (ticket.status == "RESOLVED") "Resolvido" else "Aberto")
                            }
                            Text("${ticket.authorName}: ${ticket.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (ticket.status != "RESOLVED") {
                                TextButton(onClick = { viewModel.resolveTicket(ticket.id) }) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Marcar como resolvido")
                                }
                            }
                        }
                    }
                }
                item { Text("Registo Completo de Atividades", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                if (activityLogs.isEmpty()) {
                    item {
                        Text("Sem atividade registada ainda.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(activityLogs.take(25), key = { it.id }) { log ->
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(log.action, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(log.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(log.dateTimeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showAddExerciseDialog) {
        var name by remember { mutableStateOf("") }
        var primary by remember { mutableStateOf("Pernas") }
        var equipment by remember { mutableStateOf("Halteres") }
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text("Novo Exercício Oficial") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, singleLine = true)
                    OutlinedTextField(value = primary, onValueChange = { primary = it }, label = { Text("Músculo principal") }, singleLine = true)
                    OutlinedTextField(value = equipment, onValueChange = { equipment = it }, label = { Text("Equipamento") }, singleLine = true)
                }
            },
            confirmButton = { Button(onClick = { viewModel.addOfficialExercise(name, primary, "", equipment, "", ""); showAddExerciseDialog = false }) { Text("Adicionar") } },
            dismissButton = { TextButton(onClick = { showAddExerciseDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showAddCouponDialog) {
        var code by remember { mutableStateOf("") }
        var discount by remember { mutableStateOf("20") }
        AlertDialog(
            onDismissRequest = { showAddCouponDialog = false },
            title = { Text("Criar Cupão") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Código") }, singleLine = true)
                    OutlinedTextField(value = discount, onValueChange = { discount = it }, label = { Text("Desconto (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = { Button(onClick = { viewModel.addCoupon(code, discount.toIntOrNull() ?: 15); showAddCouponDialog = false }) { Text("Criar") } },
            dismissButton = { TextButton(onClick = { showAddCouponDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showAddProgramDialog) {
        var title by remember { mutableStateOf("") }
        var goal by remember { mutableStateOf("Hipertrofia") }
        var weeks by remember { mutableStateOf("8") }
        AlertDialog(
            onDismissRequest = { showAddProgramDialog = false },
            title = { Text("Novo Treino Oficial") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true)
                    OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("Objetivo") }, singleLine = true)
                    OutlinedTextField(value = weeks, onValueChange = { weeks = it }, label = { Text("Semanas") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = { Button(onClick = { viewModel.addOfficialProgram(title, goal, weeks.toIntOrNull() ?: 8, 4); showAddProgramDialog = false }) { Text("Publicar") } },
            dismissButton = { TextButton(onClick = { showAddProgramDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showBroadcastDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("ALL") }
        AlertDialog(
            onDismissRequest = { showBroadcastDialog = false },
            title = { Text("Aviso Global Push") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ALL" to "Todos", "STUDENT" to "Alunos", "TRAINER" to "Personal").forEach { (k, label) ->
                            val sel = target == k
                            Surface(onClick = { target = k }, shape = RoundedCornerShape(10.dp), color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp))
                            }
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Mensagem") }, minLines = 2)
                }
            },
            confirmButton = { Button(onClick = { viewModel.sendGlobalAnnouncement(title, body, target); showBroadcastDialog = false }) { Text("Enviar") } },
            dismissButton = { TextButton(onClick = { showBroadcastDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun AdminStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
