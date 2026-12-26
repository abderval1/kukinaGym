package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountType
import com.example.data.EquipmentLocation
import com.example.data.ExperienceLevel
import com.example.data.PositioningMode
import com.example.data.TrainingGoal
import com.example.data.WorkoutModality
import com.example.i18n.Strings
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.AccountAuthDialog
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.LeanCoachImage
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.TermsOfUseDialog
import com.example.ui.theme.SemanticColors

private val PARQ_QUESTIONS = listOf(
    "Algum médico já disse que tens problema cardíaco ou recomendou exercício apenas sob supervisão?",
    "Sentes dor no peito durante a prática de atividade física?",
    "Costumas sentir tonturas, vertigens ou perda de equilíbrio?",
    "Tens algum problema ósseo ou articular que possa piorar com o exercício?",
    "Tomas atualmente algum medicamento para a pressão arterial ou coração?"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(viewModel: LeanCoachViewModel) {
    val state by viewModel.onboardingState.collectAsState()
    val language by viewModel.language.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val strings = remember(language) { Strings.forLanguage(language) }

    var step by remember { mutableIntStateOf(1) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var parqAnswers by remember { mutableStateOf(List(5) { false }) }

    var currentWeightInput by remember { mutableStateOf(formatWeightInput(state.currentWeightKg)) }
    var targetWeightInput by remember { mutableStateOf(formatWeightInput(state.targetWeightKg)) }
    var heightInput by remember { mutableStateOf(state.heightCm.toString()) }
    var ageInput by remember { mutableStateOf(state.age.toString()) }

    BackHandler(enabled = step > 1) { step-- }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (step > 1) {
                        IconButton(
                            onClick = { step-- },
                            modifier = Modifier.testTag("onboarding_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backBtn)
                        }
                    }
                    LeanCoachImage(
                        resId = R.drawable.ic_kukina_logo,
                        contentDescription = "Logótipo Kukina Gym",
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kukina Gym",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showLanguageDialog = true },
                        modifier = Modifier.testTag("onboarding_language_button")
                    ) {
                        Icon(
                            Icons.Default.Language,
                            contentDescription = strings.languageTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showAuthDialog = true },
                        modifier = Modifier.testTag("onboarding_account_button")
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = strings.myAccountBtn,
                            tint = if (userEmail != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "$step / 4",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { step / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_step"
            ) { activeStep ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (activeStep) {
                        1 -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(136.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            ) {
                                LeanCoachImage(
                                    resId = R.drawable.img_hero_workout,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "${strings.trialActive} • ${strings.offlineReady}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Text(
                                text = strings.onboardingTitleAccount,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedButton(
                                onClick = { showAuthDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("onboarding_auth_cta")
                            ) {
                                Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (userEmail != null) userEmail!! else "${strings.signInGoogle} / ${strings.createAccount}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedTextField(
                                value = state.userName,
                                onValueChange = { name -> viewModel.updateOnboarding { it.copy(userName = name) } },
                                label = { Text("Nome") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SelectOptionCard(
                                    title = strings.accountStudent,
                                    subtitle = state.studentCode,
                                    selected = state.accountType == AccountType.STUDENT,
                                    icon = Icons.Default.FitnessCenter,
                                    onClick = { viewModel.updateOnboarding { it.copy(accountType = AccountType.STUDENT) } },
                                    modifier = Modifier.weight(1f)
                                )
                                SelectOptionCard(
                                    title = strings.accountTrainer,
                                    subtitle = state.trainerCode,
                                    selected = state.accountType == AccountType.TRAINER,
                                    icon = Icons.Default.SupervisorAccount,
                                    onClick = { viewModel.updateOnboarding { it.copy(accountType = AccountType.TRAINER) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (state.accountType == AccountType.STUDENT) {
                                OutlinedTextField(
                                    value = state.linkedTrainerCode,
                                    onValueChange = { code -> viewModel.updateOnboarding { it.copy(linkedTrainerCode = code) } },
                                    label = { Text(strings.trainerCodeOptional) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Text(
                                text = strings.editModeLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PositioningMode.entries.forEach { mode ->
                                    val selected = state.positioningMode == mode
                                    Surface(
                                        onClick = { viewModel.updateOnboarding { it.copy(positioningMode = mode) } },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                        ) {
                                            Text(
                                                text = mode.labelPt,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Text(
                                text = strings.onboardingTitleGoal,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            TrainingGoal.entries.forEach { goal ->
                                val subtitle = when (goal) {
                                    TrainingGoal.HYPERTROPHY -> "Ganho de massa e volume muscular"
                                    TrainingGoal.FAT_LOSS -> "Perda de gordura e definição"
                                    TrainingGoal.CONDITIONING -> "Resistência, fôlego e ritmo"
                                    TrainingGoal.STRENGTH -> "Progressão de cargas e força máxima"
                                    TrainingGoal.MOBILITY -> "Saúde articular, postura e leveza"
                                }
                                SelectOptionCard(
                                    title = goal.labelPt,
                                    subtitle = subtitle,
                                    selected = state.trainingGoal == goal,
                                    onClick = {
                                        viewModel.updateOnboarding {
                                            it.copy(
                                                trainingGoal = goal,
                                                goal = goal.labelPt,
                                                niche = "${goal.labelPt} • ${it.daysPerWeek}x/semana"
                                            )
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = currentWeightInput,
                                    onValueChange = { raw ->
                                        currentWeightInput = raw
                                        raw.replace(',', '.').toFloatOrNull()?.let { w ->
                                            viewModel.updateOnboarding { it.copy(currentWeightKg = w) }
                                        }
                                    },
                                    label = { Text("Peso (kg)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = targetWeightInput,
                                    onValueChange = { raw ->
                                        targetWeightInput = raw
                                        raw.replace(',', '.').toFloatOrNull()?.let { w ->
                                            viewModel.updateOnboarding { it.copy(targetWeightKg = w) }
                                        }
                                    },
                                    label = { Text("Meta (kg)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = heightInput,
                                    onValueChange = { raw ->
                                        heightInput = raw
                                        raw.toIntOrNull()?.takeIf { it in 120..230 }?.let { h ->
                                            viewModel.updateOnboarding { it.copy(heightCm = h) }
                                        }
                                    },
                                    label = { Text("Altura (cm)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = ageInput,
                                    onValueChange = { raw ->
                                        ageInput = raw
                                        raw.toIntOrNull()?.takeIf { it in 14..99 }?.let { a ->
                                            viewModel.updateOnboarding { it.copy(age = a) }
                                        }
                                    },
                                    label = { Text("Idade") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        3 -> {
                            Text(
                                text = strings.onboardingTitleSetup,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = strings.equipmentLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            EquipmentLocation.entries.forEach { location ->
                                ChoiceCard(
                                    title = location.labelPt,
                                    selected = state.equipmentLocation == location,
                                    onClick = {
                                        viewModel.updateOnboarding {
                                            it.copy(equipmentLocation = location, equipment = location.labelPt)
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = strings.levelLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExperienceLevel.entries.forEach { level ->
                                    val selected = state.experienceLevel == level
                                    Surface(
                                        onClick = {
                                            viewModel.updateOnboarding {
                                                it.copy(experienceLevel = level, level = level.labelPt)
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                        ) {
                                            Text(
                                                text = level.labelPt,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${strings.daysPerWeek}: ${state.daysPerWeek}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                (2..6).forEach { days ->
                                    val selected = state.daysPerWeek == days
                                    Surface(
                                        onClick = {
                                            viewModel.updateOnboarding {
                                                it.copy(
                                                    daysPerWeek = days,
                                                    niche = "${it.trainingGoal.labelPt} • ${days}x/semana"
                                                )
                                            }
                                        },
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("days_chip_$days")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "$days d",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Duração média", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(text = "${state.availableTimeMinutes} min", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = state.availableTimeMinutes.toFloat(),
                                onValueChange = { v -> viewModel.updateOnboarding { it.copy(availableTimeMinutes = v.toInt()) } },
                                valueRange = 15f..60f,
                                steps = 8
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Modalidade preferida",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WorkoutModality.entries.forEach { modality ->
                                    val selected = state.modality == modality
                                    Surface(
                                        onClick = {
                                            viewModel.updateOnboarding { it.copy(modality = modality) }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("onboarding_modality_${modality.name}")
                                    ) {
                                        Text(
                                            text = modality.labelPt,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = "Segurança Física (PAR-Q)",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "5 perguntas rápidas para garantir que treinas em segurança antes da primeira sessão.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PARQ_QUESTIONS.forEachIndexed { idx, question ->
                                val isYes = parqAnswers[idx]
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (isYes) SemanticColors.AlertAmber else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("${idx + 1}. $question", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                onClick = { parqAnswers = parqAnswers.toMutableList().also { it[idx] = false } },
                                                shape = CircleShape,
                                                color = if (!isYes) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("parq_no_$idx")
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                                    Text("Não", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (!isYes) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Surface(
                                                onClick = { parqAnswers = parqAnswers.toMutableList().also { it[idx] = true } },
                                                shape = CircleShape,
                                                color = if (isYes) SemanticColors.AlertAmber else MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("parq_yes_$idx")
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                                    Text("Sim", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isYes) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (parqAnswers.any { it }) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SemanticColors.AlertAmber.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, SemanticColors.AlertAmber),
                                    modifier = Modifier.fillMaxWidth().testTag("parq_medical_warning")
                                ) {
                                    Text(
                                        text = "Atenção: Como respondeste \"Sim\" a pelo menos uma questão, recomendamos consultar um médico para liberação antes de treinos intensos.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(
                onClick = {
                    if (step < 4) {
                        step++
                    } else {
                        viewModel.saveParqAnswers(parqAnswers)
                        viewModel.completeOnboardingAndBuildPlan()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_next_button")
            ) {
                if (step == 4) {
                    Text(
                        text = if (state.accountType == AccountType.TRAINER) strings.adminTitle else strings.createPlanBtn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(strings.continueBtn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TextButton(onClick = { showPrivacy = true }) {
                    Text("Privacidade", style = MaterialTheme.typography.labelSmall)
                }
                TextButton(onClick = { showTerms = true }) {
                    Text("Termos de Uso", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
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
    if (showPrivacy) {
        PrivacyPolicyDialog(onDismiss = { showPrivacy = false })
    }
    if (showTerms) {
        TermsOfUseDialog(onDismiss = { showTerms = false })
    }
}

@Composable
private fun SelectOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ChoiceCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun formatWeightInput(value: Float): String =
    if (value % 1f == 0f) value.toInt().toString() else String.format("%.1f", value).replace(',', '.')
