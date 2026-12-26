package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.TrainingMethod

@Composable
fun WorkoutBuilderDialog(
    onSave: (
        name: String, goalLabel: String, method: TrainingMethod, cadence: String,
        exerciseName: String, sets: Int, reps: String, restSeconds: Int,
        suggestedWeightKg: Float, customVideoUri: String?, applyToToday: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("Ficha Hipertrofia A") }
    var goalLabel by remember { mutableStateOf("Hipertrofia") }
    var exerciseName by remember { mutableStateOf("Supino Inclinado com Halteres") }
    var setsText by remember { mutableStateOf("4") }
    var repsText by remember { mutableStateOf("10-12") }
    var restText by remember { mutableStateOf("60") }
    var weightText by remember { mutableStateOf("20") }
    var cadence by remember { mutableStateOf("3-1-2") }
    var method by remember { mutableStateOf(TrainingMethod.NORMAL) }
    var customVideoUri by remember { mutableStateOf<String?>(null) }
    var applyToToday by remember { mutableStateOf(true) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) customVideoUri = uri.toString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Construtor de Treinos", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da rotina / template") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = goalLabel, onValueChange = { goalLabel = it }, label = { Text("Objetivo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = exerciseName, onValueChange = { exerciseName = it }, label = { Text("Exercício principal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = setsText, onValueChange = { setsText = it }, label = { Text("Séries") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = repsText, onValueChange = { repsText = it }, label = { Text("Reps") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Carga (kg)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = restText, onValueChange = { restText = it }, label = { Text("Descanso (s)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = cadence, onValueChange = { cadence = it }, label = { Text("Cadência (ex: 3-1-2)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Método avançado", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TrainingMethod.entries.forEach { m ->
                        val sel = method == m
                        Surface(
                            onClick = { method = m },
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = m.labelPt,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (customVideoUri == null) "Anexar vídeo próprio" else "Vídeo anexado")
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Aplicar já ao treino de hoje", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = applyToToday, onCheckedChange = { applyToToday = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    name, goalLabel, method, cadence, exerciseName,
                    setsText.toIntOrNull() ?: 3,
                    repsText,
                    restText.toIntOrNull() ?: 60,
                    weightText.replace(',', '.').toFloatOrNull() ?: 0f,
                    customVideoUri,
                    applyToToday
                )
                onDismiss()
            }) {
                Text("Guardar Template")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun AnamnesisDialog(
    defaultClientName: String,
    submittedByRole: String,
    onSave: (clientName: String, restrictions: String, injuries: String, bodyFat: Float, skinfolds: String, perimeters: String) -> Unit,
    onDismiss: () -> Unit
) {
    var clientName by remember { mutableStateOf(defaultClientName) }
    var restrictions by remember { mutableStateOf("Nenhuma") }
    var injuries by remember { mutableStateOf("Nenhuma") }
    var bodyFat by remember { mutableStateOf("22.0") }
    var skinfolds by remember { mutableStateOf("Tríceps 12mm • Abdómen 18mm") }
    var perimeters by remember { mutableStateOf("Cintura 78cm • Peito 96cm") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Anamnese & Avaliação Física", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Aluno") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = restrictions, onValueChange = { restrictions = it }, label = { Text("Restrições médicas") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = injuries, onValueChange = { injuries = it }, label = { Text("Lesões / dores anteriores") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bodyFat, onValueChange = { bodyFat = it }, label = { Text("% Gordura estimada") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skinfolds, onValueChange = { skinfolds = it }, label = { Text("Dobras cutâneas") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = perimeters, onValueChange = { perimeters = it }, label = { Text("Perimetria") }, modifier = Modifier.fillMaxWidth())
                Text("Enviado por: ${if (submittedByRole == "TRAINER") "Personal Trainer" else "Aluno"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(clientName, restrictions, injuries, bodyFat.replace(',', '.').toFloatOrNull() ?: 20f, skinfolds, perimeters)
                onDismiss()
            }) {
                Text("Guardar Ficha")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun SupportTicketDialog(
    defaultName: String,
    defaultRole: String,
    onSubmit: (author: String, role: String, subject: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Suporte & Feedback", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Assunto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descreve o problema ou sugestão") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(2.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subject.isNotBlank()) {
                        onSubmit(defaultName, defaultRole, subject, description)
                        onDismiss()
                    }
                },
                enabled = subject.isNotBlank()
            ) { Text("Enviar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
