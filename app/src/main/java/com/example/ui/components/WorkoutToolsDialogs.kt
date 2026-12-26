package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseCatalog
import com.example.data.ExerciseItem
import com.example.data.MuscleGroup
import com.example.data.WorkoutModality
import com.example.data.WorkoutPlanPreset
import com.example.data.WorkoutProgramCatalog
import com.example.i18n.AppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutCalculatorsDialog(
    strings: AppStrings,
    defaultWeightKg: Float,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var targetWeightText by remember { mutableStateOf(if (defaultWeightKg > 20f) defaultWeightKg.toInt().toString() else "60") }
    var barWeightKg by remember { mutableFloatStateOf(20f) }

    var rmWeightText by remember { mutableStateOf("60") }
    var rmRepsText by remember { mutableStateOf("8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.toolsCalculator, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TabRow(selectedTabIndex = activeTab) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text(strings.plateCalcTab) })
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text(strings.oneRmTab) })
                }

                if (activeTab == 0) {
                    OutlinedTextField(
                        value = targetWeightText,
                        onValueChange = { targetWeightText = it },
                        label = { Text("Peso total desejado (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Barra (kg)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20f, 15f, 10f).forEach { b ->
                            val selected = barWeightKg == b
                            Surface(
                                onClick = { barWeightKg = b },
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text("${b.toInt()} kg", color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    val target = targetWeightText.replace(',', '.').toFloatOrNull() ?: 0f
                    val plates = ExerciseCatalog.calculatePlatesPerSide(target, barWeightKg)
                    val perSide = ((target - barWeightKg) / 2f).coerceAtLeast(0f)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Cada lado: ${String.format("%.2f", perSide).trimEnd('0').trimEnd('.')} kg",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (plates.isEmpty()) {
                                Text("Apenas a barra.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    plates.forEach { plate ->
                                        val plateColor = when (plate) {
                                            25f -> Color(0xFFC62828)
                                            20f -> Color(0xFF1565C0)
                                            15f -> Color(0xFFF9A825)
                                            10f -> Color(0xFF2E7D32)
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                        Surface(shape = CircleShape, color = plateColor) {
                                            Text(
                                                text = "${if (plate % 1f == 0f) plate.toInt() else plate} kg",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = rmWeightText,
                            onValueChange = { rmWeightText = it },
                            label = { Text(strings.weightKg) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = rmRepsText,
                            onValueChange = { rmRepsText = it },
                            label = { Text(strings.repsLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    val w = rmWeightText.replace(',', '.').toFloatOrNull() ?: 0f
                    val r = rmRepsText.toIntOrNull() ?: 1
                    val est1rm = ExerciseCatalog.estimateOneRepMax(w, r)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "1RM Estimado: ${String.format("%.1f", est1rm)} kg",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            listOf(90, 80, 70, 60).forEach { pct ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$pct% da máxima", style = MaterialTheme.typography.bodySmall)
                                    Text("${String.format("%.1f", est1rm * pct / 100f)} kg", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text(strings.doneBtn) }
        }
    )
}

@Composable
fun SwapExerciseDialog(
    current: ExerciseItem,
    strings: AppStrings,
    onSelect: (ExerciseItem) -> Unit,
    onDismiss: () -> Unit
) {
    val alternatives = remember(current.id) { ExerciseCatalog.equivalentsFor(current) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("${strings.swapExercise}: ${current.muscleGroup.labelPt}", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alternatives, key = { it.id }) { alt ->
                    Surface(
                        onClick = {
                            onSelect(alt)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(alt.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                MinimalPill(text = alt.equipmentHint.labelPt.substringBefore(" "))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(alt.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@Composable
fun ExerciseLibraryDialog(
    strings: AppStrings,
    onAddExercise: ((ExerciseItem) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(selectedGroup, searchQuery) {
        ExerciseCatalog.allExercises.filter { ex ->
            val groupMatch = selectedGroup == null || ex.muscleGroup == selectedGroup
            val q = searchQuery.trim()
            val textMatch = q.isBlank() ||
                ex.name.contains(q, ignoreCase = true) ||
                ex.description.contains(q, ignoreCase = true) ||
                ex.modality.labelPt.contains(q, ignoreCase = true)
            groupMatch && textMatch
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("${strings.libraryTitle} (${ExerciseCatalog.allExercises.size})", fontWeight = FontWeight.Bold)
                Text("Filtra por grupo ou pesquisa exercícios", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Pesquisar exercício ou modalidade") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { selectedGroup = null },
                        shape = CircleShape,
                        color = if (selectedGroup == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            "Todos",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selectedGroup == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    MuscleGroup.entries.forEach { group ->
                        val active = selectedGroup == group
                        Surface(
                            onClick = { selectedGroup = group },
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                group.labelPt,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ex.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    MinimalPill(text = ex.muscleGroup.labelPt)
                                }
                                Text("${ex.modality.labelPt} • ${ex.sets}x ${ex.reps} • ${ex.equipmentHint.labelPt}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(ex.cues.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Evitar: ${ex.commonError}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                if (onAddExercise != null) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { onAddExercise(ex) }) {
                                            Text("+ Adicionar ao treino", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text(strings.doneBtn) }
        }
    )
}

@Composable
fun WorkoutPlansAndModalitiesDialog(
    currentModality: WorkoutModality,
    currentPlanId: String,
    onSelectModality: (WorkoutModality) -> Unit,
    onSelectPlan: (WorkoutPlanPreset) -> Unit,
    onDismiss: () -> Unit
) {
    var filterModality by remember { mutableStateOf<WorkoutModality?>(null) }
    val plans = remember(filterModality) {
        if (filterModality == null) WorkoutProgramCatalog.workoutPlans
        else WorkoutProgramCatalog.workoutPlans.filter { it.modality == filterModality }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Planos & Modalidades", fontWeight = FontWeight.Bold)
                Text("Escolhe uma modalidade ou ativa um programa completo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Modalidades de Treino", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkoutModality.entries.forEach { mod ->
                        val active = currentModality == mod || filterModality == mod
                        Surface(
                            onClick = {
                                filterModality = if (filterModality == mod) null else mod
                                onSelectModality(mod)
                            },
                            shape = CircleShape,
                            color = if (currentModality == mod) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = mod.labelPt,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (currentModality == mod) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Text("Planos Prontos (${plans.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyColumn(
                    modifier = Modifier.heightIn(max = 330.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(plans, key = { it.id }) { plan ->
                        val isCurrent = currentPlanId == plan.id
                        Surface(
                            onClick = {
                                onSelectPlan(plan)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(plan.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    MinimalPill(text = "${plan.recommendedDays}x/sem • ${plan.durationMinutes}m")
                                }
                                Text("${plan.modality.labelPt} • ${plan.level.labelPt}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Fechar") }
        }
    )
}

@Composable
fun BodyMeasurementDialog(
    defaultWeightKg: Float,
    strings: AppStrings,
    onSave: (weight: Float, waist: Float, chest: Float, arm: Float, hip: Float, thigh: Float) -> Unit,
    onDismiss: () -> Unit
) {
    var weight by remember { mutableStateOf(String.format("%.1f", defaultWeightKg).replace(',', '.')) }
    var waist by remember { mutableStateOf("82") }
    var chest by remember { mutableStateOf("96") }
    var arm by remember { mutableStateOf("33") }
    var hip by remember { mutableStateOf("97") }
    var thigh by remember { mutableStateOf("57") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.bodyMeasurements, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Peso (kg)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = waist, onValueChange = { waist = it }, label = { Text("Cintura (cm)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = chest, onValueChange = { chest = it }, label = { Text("Peito (cm)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = arm, onValueChange = { arm = it }, label = { Text("Braço (cm)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = hip, onValueChange = { hip = it }, label = { Text("Anca (cm)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = thigh, onValueChange = { thigh = it }, label = { Text("Coxa (cm)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        weight.replace(',', '.').toFloatOrNull() ?: defaultWeightKg,
                        waist.replace(',', '.').toFloatOrNull() ?: 82f,
                        chest.replace(',', '.').toFloatOrNull() ?: 96f,
                        arm.replace(',', '.').toFloatOrNull() ?: 33f,
                        hip.replace(',', '.').toFloatOrNull() ?: 97f,
                        thigh.replace(',', '.').toFloatOrNull() ?: 57f
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}
