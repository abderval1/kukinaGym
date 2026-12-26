package com.example.data

object ExerciseCatalog {
    val allExercises: List<ExerciseItem> = listOf(
        // LEGS
        ExerciseItem(
            id = "ex_squat",
            name = "Agachamento Livre",
            muscleGroup = MuscleGroup.LEGS,
            sets = 4, reps = "12", restSeconds = 60,
            description = "Desce como se fosses sentar numa cadeira mantendo os calcanhares firmes no chão.",
            cues = listOf("Peito aberto", "Joelhos alinhados aos pés", "Sobe expirando"),
            commonError = "Deixar os joelhos cair para dentro ou arredondar a lombar.",
            tempoSeconds = 45, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "agachamento livre execucao correta",
            swapIds = listOf("ex_goblet_squat", "ex_lunge", "ex_leg_press"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        ExerciseItem(
            id = "ex_goblet_squat",
            name = "Agachamento Goblet",
            muscleGroup = MuscleGroup.LEGS,
            sets = 3, reps = "12", restSeconds = 60,
            description = "Segura um haltere junto ao peito e mantém a coluna neutra durante toda a descida.",
            cues = listOf("Cotovelos para dentro", "Base estável", "Pausa 1s em baixo"),
            commonError = "Inclinar demasiado o tronco para a frente.",
            tempoSeconds = 45, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "agachamento goblet halter",
            swapIds = listOf("ex_squat", "ex_lunge", "ex_leg_press"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS
        ),
        ExerciseItem(
            id = "ex_leg_press",
            name = "Leg Press 45°",
            muscleGroup = MuscleGroup.LEGS,
            sets = 4, reps = "10", restSeconds = 75,
            description = "Empurra a plataforma com toda a sola do pé sem bloquear os joelhos no topo.",
            cues = listOf("Lombar apoiada", "Descida controlada", "Não travar joelhos"),
            commonError = "Descolar a bacia do banco na descida.",
            tempoSeconds = 50, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "leg press 45 execucao correta",
            swapIds = listOf("ex_squat", "ex_goblet_squat", "ex_lunge"),
            equipmentHint = EquipmentLocation.FULL_GYM
        ),
        ExerciseItem(
            id = "ex_lunge",
            name = "Afundo Alternado",
            muscleGroup = MuscleGroup.LEGS,
            sets = 3, reps = "10", restSeconds = 50,
            description = "Passo confortável para trás descendo o joelho de trás em direção ao chão.",
            cues = listOf("Tronco vertical", "Força no calcanhar da frente", "Equilíbrio firme"),
            commonError = "Dar passo muito curto colocando pressão no joelho da frente.",
            tempoSeconds = 45, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "afundo reverso postura correta",
            swapIds = listOf("ex_squat", "ex_glute_bridge", "ex_goblet_squat"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        ExerciseItem(
            id = "ex_glute_bridge",
            name = "Ponte de Glúteos",
            muscleGroup = MuscleGroup.LEGS,
            sets = 3, reps = "15", restSeconds = 45,
            description = "Deitado de costas, eleva a bacia contraindo forte os glúteos no topo.",
            cues = listOf("Aperto 1s no topo", "Queixo neutro", "Desce devagar"),
            commonError = "Arquear demais a lombar em vez de ativar os glúteos.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "ponte de gluteos execucao correta",
            swapIds = listOf("ex_lunge", "ex_squat"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        // CORE
        ExerciseItem(
            id = "ex_plank",
            name = "Prancha no Antebraço",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "40", restSeconds = 40,
            description = "Corpo em linha reta dos ombros aos calcanhares com respiração controlada.",
            cues = listOf("Abdómen firme", "Anca alinhada", "Olhar entre as mãos"),
            commonError = "Deixar a bacia cair ou subir o quadril demasiado.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "prancha abdominal postura correta",
            swapIds = listOf("ex_side_plank", "ex_dead_bug", "ex_mountain_climber"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        ExerciseItem(
            id = "ex_side_plank",
            name = "Prancha Lateral",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "30", restSeconds = 35,
            description = "Estabiliza oblíquos e lombar mantendo o corpo completamente lateralizado.",
            cues = listOf("Cotovelo sob o ombro", "Anca alta", "Respira constante"),
            commonError = "Rodar o tronco para a frente durante a sustentação.",
            tempoSeconds = 30, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "prancha lateral iniciante",
            swapIds = listOf("ex_plank", "ex_dead_bug"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        ExerciseItem(
            id = "ex_dead_bug",
            name = "Dead Bug Controlado",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "12", restSeconds = 35,
            description = "Alterna braço e perna opostos mantendo a lombar totalmente colada ao tapete.",
            cues = listOf("Lombar firme no chão", "Movimento lento", "Expira ao esticar"),
            commonError = "Perder contacto da lombar com o chão ao baixar a perna.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "dead bug abdominal execucao",
            swapIds = listOf("ex_plank", "ex_side_plank"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        // CHEST
        ExerciseItem(
            id = "ex_pushup",
            name = "Flexões de Braços",
            muscleGroup = MuscleGroup.CHEST,
            sets = 3, reps = "12", restSeconds = 50,
            description = "Desce o peito em direção ao chão com cotovelos a 45° do tronco.",
            cues = listOf("Core contraído", "Cotovelos a 45°", "Amplitude completa"),
            commonError = "Abrir demasiado os cotovelos formando um T.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "flexao de bracos correta",
            swapIds = listOf("ex_db_press", "ex_bench_press"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        ExerciseItem(
            id = "ex_db_press",
            name = "Supino com Halteres",
            muscleGroup = MuscleGroup.CHEST,
            sets = 4, reps = "10", restSeconds = 60,
            description = "Empurra os halteres para cima controlando a descida até a linha do peito.",
            cues = listOf("Omoplatas retraídas", "Pés firmes", "Controlo na descida"),
            commonError = "Bater os halteres com força no topo.",
            tempoSeconds = 45, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "supino reto com halteres",
            swapIds = listOf("ex_pushup", "ex_bench_press"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS
        ),
        ExerciseItem(
            id = "ex_bench_press",
            name = "Supino com Barra",
            muscleGroup = MuscleGroup.CHEST,
            sets = 4, reps = "8", restSeconds = 90,
            description = "Desce a barra até ao meio do peito e empurra com estabilidade total.",
            cues = listOf("Pegada simétrica", "Punhos alinhados", "Pausa suave"),
            commonError = "Ressaltar a barra no peito para subir.",
            tempoSeconds = 50, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "supino reto barra execucao",
            swapIds = listOf("ex_db_press", "ex_pushup"),
            equipmentHint = EquipmentLocation.FULL_GYM
        ),
        // BACK
        ExerciseItem(
            id = "ex_db_row",
            name = "Remada com Halteres",
            muscleGroup = MuscleGroup.BACK,
            sets = 4, reps = "12", restSeconds = 60,
            description = "Puxa os cotovelos junto ao corpo apertando as omoplatas no final.",
            cues = listOf("Costas retas", "Puxa pelo cotovelo", "Pescoço alinhado"),
            commonError = "Dar impulso com a lombar para puxar a carga.",
            tempoSeconds = 45, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "remada curvada halteres",
            swapIds = listOf("ex_lat_pulldown", "ex_superman"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS
        ),
        ExerciseItem(
            id = "ex_lat_pulldown",
            name = "Puxada Frontal",
            muscleGroup = MuscleGroup.BACK,
            sets = 4, reps = "10", restSeconds = 65,
            description = "Puxa a barra até à parte superior do peito mantendo o peito elevado.",
            cues = listOf("Ombros para baixo", "Cotovelos apontam ao chão", "Retorno lento"),
            commonError = "Inclinar o corpo excessivamente para trás.",
            tempoSeconds = 45, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "puxada frontal polia execucao",
            swapIds = listOf("ex_db_row", "ex_superman"),
            equipmentHint = EquipmentLocation.FULL_GYM
        ),
        ExerciseItem(
            id = "ex_superman",
            name = "Elevação Lombar Superman",
            muscleGroup = MuscleGroup.BACK,
            sets = 3, reps = "12", restSeconds = 40,
            description = "Deitado de barriga para baixo, eleva peito e pernas de forma suave.",
            cues = listOf("Ativa costas e glúteos", "Olhar no chão", "Segura 2 seg"),
            commonError = "Forçar o pescoço olhando muito para cima.",
            tempoSeconds = 35, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "exercicio superman lombar",
            swapIds = listOf("ex_db_row", "ex_lat_pulldown"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        // SHOULDERS & ARMS
        ExerciseItem(
            id = "ex_shoulder_press",
            name = "Desenvolvimento Ombros",
            muscleGroup = MuscleGroup.SHOULDERS,
            sets = 3, reps = "10", restSeconds = 60,
            description = "Empurra a carga acima da cabeça mantendo abdómen estável.",
            cues = listOf("Core travado", "Não arquear lombar", "Descida suave"),
            commonError = "Projetar a cabeça à frente no topo do movimento.",
            tempoSeconds = 40, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "desenvolvimento halteres ombro",
            swapIds = listOf("ex_lateral_raise", "ex_bicep_curl"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS
        ),
        ExerciseItem(
            id = "ex_lateral_raise",
            name = "Elevação Lateral",
            muscleGroup = MuscleGroup.SHOULDERS,
            sets = 3, reps = "14", restSeconds = 45,
            description = "Eleva os braços até à linha dos ombros com leve flexão dos cotovelos.",
            cues = listOf("Sem balanço", "Ombros relaxados", "Descida controlada"),
            commonError = "Encolher os ombros para as orelhas.",
            tempoSeconds = 40, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "elevacao lateral ombros",
            swapIds = listOf("ex_shoulder_press", "ex_bicep_curl"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS
        ),
        ExerciseItem(
            id = "ex_bicep_curl",
            name = "Rosca Bíceps",
            muscleGroup = MuscleGroup.ARMS,
            sets = 3, reps = "12", restSeconds = 45,
            description = "Flexiona os cotovelos mantendo os braços colados ao tronco.",
            cues = listOf("Cotovelo parado", "Subida firme", "Desce devagar"),
            commonError = "Usar o balanço das costas para subir o peso.",
            tempoSeconds = 35, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "rosca direta biceps halteres",
            swapIds = listOf("ex_shoulder_press", "ex_lateral_raise"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS
        ),
        // CARDIO & MOBILITY
        ExerciseItem(
            id = "ex_mountain_climber",
            name = "Mountain Climbers",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 3, reps = "35", restSeconds = 30,
            description = "Em posição de prancha alta, alterna os joelhos em direção ao peito.",
            cues = listOf("Mãos sob os ombros", "Anca estável", "Ritmo constante"),
            commonError = "Subir demasiado o quadril perdendo o trabalho abdominal.",
            tempoSeconds = 35, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "mountain climber execucao",
            swapIds = listOf("ex_jumping_jack", "ex_high_knees"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        ExerciseItem(
            id = "ex_jumping_jack",
            name = "Polichinelos Suaves",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 3, reps = "45", restSeconds = 25,
            description = "Cadência leve para elevar a frequência cardíaca sem impacto forte.",
            cues = listOf("Aterragem suave", "Ombros soltos", "Respira ritmado"),
            commonError = "Bater com os calcanhares no chão.",
            tempoSeconds = 45, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "polichinelo sem impacto",
            swapIds = listOf("ex_mountain_climber", "ex_high_knees"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        ),
        ExerciseItem(
            id = "ex_high_knees",
            name = "Marcha Alta no Lugar",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 3, reps = "40", restSeconds = 25,
            description = "Eleva um joelho de cada vez acompanhado pelo movimento dos braços.",
            cues = listOf("Postura alta", "Core ativo", "Ritmo firme"),
            commonError = "Inclinar o tronco para trás ao subir o joelho.",
            tempoSeconds = 40, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "corrida estacionaria leve",
            swapIds = listOf("ex_jumping_jack", "ex_mountain_climber"),
            equipmentHint = EquipmentLocation.OUTDOOR
        ),
        ExerciseItem(
            id = "ex_mobility_flow",
            name = "Mobilidade Anca & Coluna",
            muscleGroup = MuscleGroup.MOBILITY,
            sets = 2, reps = "45", restSeconds = 20,
            description = "Transição fluida para soltar quadris, coluna torácica e ombros.",
            cues = listOf("Respiração nasal lenta", "Sem forçar dor", "Movimento amplo"),
            commonError = "Apressar as repetições sem sentir o alongamento.",
            tempoSeconds = 45, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "mobilidade quadril e coluna rotina",
            swapIds = listOf("ex_dead_bug", "ex_superman"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT
        )
    )

    fun byId(id: String): ExerciseItem? = allExercises.firstOrNull { it.id == id }

    fun equivalentsFor(exercise: ExerciseItem): List<ExerciseItem> {
        val explicit = exercise.swapIds.mapNotNull { byId(it) }
        val sameGroup = allExercises.filter { it.muscleGroup == exercise.muscleGroup && it.id != exercise.id }
        return (explicit + sameGroup).distinctBy { it.id }
    }

    fun generateProgram(state: OnboardingState): List<WorkoutDay> {
        val isGym = state.equipmentLocation == EquipmentLocation.FULL_GYM
        val isDumbbells = state.equipmentLocation == EquipmentLocation.DUMBBELLS_BANDS
        val isStrength = state.trainingGoal == TrainingGoal.STRENGTH
        val isMobility = state.trainingGoal == TrainingGoal.MOBILITY
        val isHypertrophy = state.trainingGoal == TrainingGoal.HYPERTROPHY

        val setBoost = when {
            state.experienceLevel == ExperienceLevel.ADVANCED -> 1
            state.selectedPeriodizationWeek in 9..11 -> 1
            else -> 0
        }
        val repsTarget = when {
            isStrength -> "6"
            isHypertrophy -> "10"
            state.trainingGoal == TrainingGoal.CONDITIONING -> "15"
            else -> "12"
        }

        fun adapt(id: String, customReps: String = repsTarget): ExerciseItem {
            val base = byId(id) ?: allExercises.first()
            return base.copy(
                sets = (base.sets + setBoost).coerceIn(2, 5),
                reps = if (base.muscleGroup == MuscleGroup.CORE || base.muscleGroup == MuscleGroup.CARDIO || base.muscleGroup == MuscleGroup.MOBILITY) base.reps else customReps,
                restSeconds = if (isStrength) (base.restSeconds + 25).coerceAtMost(120) else base.restSeconds
            )
        }

        val chestMain = if (isGym) "ex_bench_press" else if (isDumbbells) "ex_db_press" else "ex_pushup"
        val legsMain = if (isGym) "ex_leg_press" else if (isDumbbells) "ex_goblet_squat" else "ex_squat"
        val backMain = if (isGym) "ex_lat_pulldown" else if (isDumbbells) "ex_db_row" else "ex_superman"
        val shouldersMain = if (isDumbbells || isGym) "ex_shoulder_press" else "ex_mobility_flow"
        val armsOrCore = if (isDumbbells || isGym) "ex_bicep_curl" else "ex_side_plank"

        val baseTemplates = if (isMobility) {
            listOf(
                WorkoutDay(1, "Mobilidade & Postura", "Coluna & Anca", state.availableTimeMinutes, listOf(adapt("ex_mobility_flow"), adapt("ex_dead_bug"), adapt("ex_glute_bridge"), adapt("ex_superman"))),
                WorkoutDay(2, "Estabilidade & Força Leve", "Core & Pernas", state.availableTimeMinutes, listOf(adapt("ex_squat"), adapt("ex_plank"), adapt("ex_side_plank"), adapt("ex_high_knees"))),
                WorkoutDay(3, "Respiração & Fluxo", "Corpo Inteiro", state.availableTimeMinutes, listOf(adapt("ex_mobility_flow"), adapt("ex_lunge"), adapt("ex_pushup"), adapt("ex_superman")))
            )
        } else {
            listOf(
                WorkoutDay(1, "Empurrar & Core", "Peito, Ombros & Core", state.availableTimeMinutes, listOf(adapt(chestMain), adapt(shouldersMain), adapt("ex_plank"), adapt("ex_mountain_climber"))),
                WorkoutDay(2, "Pernas & Glúteos", "Membros Inferiores", state.availableTimeMinutes, listOf(adapt(legsMain), adapt("ex_lunge"), adapt("ex_glute_bridge"), adapt("ex_dead_bug"))),
                WorkoutDay(3, "Puxar & Condicionamento", "Costas, Braços & Cardio", state.availableTimeMinutes, listOf(adapt(backMain), adapt(armsOrCore), adapt("ex_jumping_jack"), adapt("ex_side_plank"))),
                WorkoutDay(4, "Corpo Inteiro", "Full Body", state.availableTimeMinutes, listOf(adapt(legsMain), adapt(chestMain), adapt(backMain), adapt("ex_high_knees"))),
                WorkoutDay(5, "Força & Estabilidade", "Ombros, Pernas & Core", state.availableTimeMinutes, listOf(adapt(shouldersMain), adapt("ex_goblet_squat".takeIf { isDumbbells || isGym } ?: "ex_squat"), adapt("ex_plank"), adapt("ex_mountain_climber"))),
                WorkoutDay(6, "Cardio & Mobilidade", "Resistência & Recuperação", state.availableTimeMinutes, listOf(adapt("ex_jumping_jack"), adapt("ex_high_knees"), adapt("ex_dead_bug"), adapt("ex_mobility_flow")))
            )
        }

        val count = state.daysPerWeek.coerceIn(2, 6)
        return (0 until count).map { idx ->
            val t = baseTemplates[idx % baseTemplates.size]
            t.copy(dayNumber = idx + 1)
        }
    }

    fun calculateMacros(state: OnboardingState): MacroTarget {
        // Mifflin-St Jeor balanced estimation
        val bmr = (10f * state.currentWeightKg) + (6.25f * state.heightCm) - (5f * state.age) - 40f
        val activityFactor = 1.25f + (state.daysPerWeek * 0.08f)
        val tdee = bmr * activityFactor
        val targetCalories = when (state.trainingGoal) {
            TrainingGoal.FAT_LOSS -> (tdee - 380f).coerceAtLeast(1350f)
            TrainingGoal.HYPERTROPHY -> tdee + 260f
            TrainingGoal.STRENGTH -> tdee + 180f
            TrainingGoal.CONDITIONING -> tdee
            TrainingGoal.MOBILITY -> tdee - 100f
        }.toInt()

        val proteinPerKg = when (state.trainingGoal) {
            TrainingGoal.HYPERTROPHY, TrainingGoal.STRENGTH -> 2.0f
            TrainingGoal.FAT_LOSS -> 1.8f
            else -> 1.5f
        }
        val protein = (state.currentWeightKg * proteinPerKg).toInt().coerceAtLeast(70)
        val fat = ((targetCalories * 0.27f) / 9f).toInt().coerceAtLeast(40)
        val carbs = ((targetCalories - (protein * 4) - (fat * 9)) / 4).coerceAtLeast(80)
        val waterLiters = ((state.currentWeightKg * 0.035f) + if (state.daysPerWeek >= 4) 0.4f else 0.2f)
            .coerceIn(1.8f, 4.5f)
        return MacroTarget(targetCalories, protein, carbs, fat, waterLiters)
    }

    fun calculatePlatesPerSide(targetWeightKg: Float, barWeightKg: Float): List<Float> {
        val perSide = (targetWeightKg - barWeightKg) / 2f
        if (perSide <= 0f) return emptyList()
        val plateSizes = listOf(25f, 20f, 15f, 10f, 5f, 2.5f, 1.25f)
        var remaining = perSide
        val result = mutableListOf<Float>()
        for (plate in plateSizes) {
            while (remaining + 0.01f >= plate) {
                result.add(plate)
                remaining -= plate
            }
        }
        return result
    }

    fun estimateOneRepMax(weightKg: Float, reps: Int): Float {
        if (weightKg <= 0f || reps <= 0) return 0f
        if (reps == 1) return weightKg
        // Epley formula
        return weightKg * (1f + reps / 30f)
    }
}
