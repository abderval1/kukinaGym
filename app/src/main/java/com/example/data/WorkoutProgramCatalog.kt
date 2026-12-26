package com.example.data

object WorkoutProgramCatalog {
    val workoutPlans: List<WorkoutPlanPreset> = listOf(
        WorkoutPlanPreset(
            id = "plan_secar_hiit",
            title = "Secar & Definir (HIIT + Força)",
            subtitle = "Treinos dinâmicos de alta queima calórica preservando massa magra.",
            modality = WorkoutModality.HIIT,
            goal = TrainingGoal.FAT_LOSS,
            recommendedDays = 4,
            durationMinutes = 30,
            level = ExperienceLevel.INTERMEDIATE,
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            tags = listOf("Queima de Gordura", "HIIT", "30 min")
        ),
        WorkoutPlanPreset(
            id = "plan_hipertrofia_abcd",
            title = "Hipertrofia Completa ABCD",
            subtitle = "Divisão clássica para ganho de volume muscular com progressão de carga.",
            modality = WorkoutModality.STRENGTH_GYM,
            goal = TrainingGoal.HYPERTROPHY,
            recommendedDays = 4,
            durationMinutes = 45,
            level = ExperienceLevel.INTERMEDIATE,
            equipmentHint = EquipmentLocation.FULL_GYM,
            tags = listOf("Massa Muscular", "Musculação", "45 min")
        ),
        WorkoutPlanPreset(
            id = "plan_calistenia_pro",
            title = "Calistenia & Controlo Corporal",
            subtitle = "Domina o peso do teu corpo com flexões, barras, pranchas e core ginástico.",
            modality = WorkoutModality.CALISTHENICS,
            goal = TrainingGoal.STRENGTH,
            recommendedDays = 4,
            durationMinutes = 35,
            level = ExperienceLevel.INTERMEDIATE,
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            tags = listOf("Sem Pesos", "Calistenia", "Core Forte")
        ),
        WorkoutPlanPreset(
            id = "plan_cross_funcional",
            title = "Funcional & Cross Conditioning",
            subtitle = "Circuitos metabólicos explosivos com thrusters, burpees e potência total.",
            modality = WorkoutModality.CROSS_TRAINING,
            goal = TrainingGoal.CONDITIONING,
            recommendedDays = 5,
            durationMinutes = 35,
            level = ExperienceLevel.ADVANCED,
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            tags = listOf("Metabólico", "Funcional", "Alta Energia")
        ),
        WorkoutPlanPreset(
            id = "plan_gluteos_core",
            title = "Glúteos, Pernas & Cintura Firme",
            subtitle = "Ênfase em hip thrust, búlgaro, stiff e estabilidade profunda do abdómen.",
            modality = WorkoutModality.GLUTES_CORE,
            goal = TrainingGoal.HYPERTROPHY,
            recommendedDays = 4,
            durationMinutes = 35,
            level = ExperienceLevel.BEGINNER,
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            tags = listOf("Glúteos", "Pernas", "Core")
        ),
        WorkoutPlanPreset(
            id = "plan_pilates_yoga",
            title = "Pilates, Yoga & Mobilidade",
            subtitle = "Alivia dores nas costas, melhora a postura e ganha flexibilidade real.",
            modality = WorkoutModality.PILATES_YOGA,
            goal = TrainingGoal.MOBILITY,
            recommendedDays = 3,
            durationMinutes = 25,
            level = ExperienceLevel.BEGINNER,
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            tags = listOf("Postura", "Baixo Impacto", "25 min")
        ),
        WorkoutPlanPreset(
            id = "plan_forca_pura",
            title = "Força Pura & 1RM",
            subtitle = "Séries mais pesadas, descansos maiores e foco nos grandes levantamentos.",
            modality = WorkoutModality.STRENGTH_GYM,
            goal = TrainingGoal.STRENGTH,
            recommendedDays = 4,
            durationMinutes = 50,
            level = ExperienceLevel.ADVANCED,
            equipmentHint = EquipmentLocation.FULL_GYM,
            tags = listOf("Cargas Altas", "Power", "50 min")
        ),
        WorkoutPlanPreset(
            id = "plan_boxe_fitness",
            title = "Boxe Fitness & Agilidade",
            subtitle = "Combinações de shadow boxing, salto à corda, reflexos e core rotacional.",
            modality = WorkoutModality.COMBAT_BOXING,
            goal = TrainingGoal.CONDITIONING,
            recommendedDays = 4,
            durationMinutes = 30,
            level = ExperienceLevel.INTERMEDIATE,
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            tags = listOf("Cardio Combate", "Agilidade", "30 min")
        ),
        WorkoutPlanPreset(
            id = "plan_corrida_reforco",
            title = "Corrida + Reforço Muscular",
            subtitle = "Fôlego cardiovascular aliado a fortalecimento de joelhos, gémeos e anca.",
            modality = WorkoutModality.RUNNING_CARDIO,
            goal = TrainingGoal.CONDITIONING,
            recommendedDays = 4,
            durationMinutes = 35,
            level = ExperienceLevel.BEGINNER,
            equipmentHint = EquipmentLocation.OUTDOOR,
            tags = listOf("Corrida", "Prevenção", "Ar Livre")
        ),
        WorkoutPlanPreset(
            id = "plan_iniciante_express",
            title = "Start Rápido 20 min em Casa",
            subtitle = "Ideal para começar sem equipamento e criar consistência nos primeiros dias.",
            modality = WorkoutModality.CALISTHENICS,
            goal = TrainingGoal.FAT_LOSS,
            recommendedDays = 3,
            durationMinutes = 20,
            level = ExperienceLevel.BEGINNER,
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            tags = listOf("Iniciante", "Casa", "20 min")
        )
    )

    fun planById(id: String): WorkoutPlanPreset? = workoutPlans.firstOrNull { it.id == id }

    fun generateProgram(state: OnboardingState): List<WorkoutDay> {
        val selectedPreset = planById(state.selectedPlanId)
        val effectiveModality = selectedPreset?.modality ?: state.modality
        val effectiveGoal = selectedPreset?.goal ?: state.trainingGoal
        val effectiveMinutes = selectedPreset?.durationMinutes ?: state.availableTimeMinutes

        val isGym = state.equipmentLocation == EquipmentLocation.FULL_GYM
        val isDumbbells = state.equipmentLocation == EquipmentLocation.DUMBBELLS_BANDS
        val isStrength = effectiveGoal == TrainingGoal.STRENGTH
        val isHypertrophy = effectiveGoal == TrainingGoal.HYPERTROPHY

        val setBoost = when {
            state.experienceLevel == ExperienceLevel.ADVANCED -> 1
            state.selectedPeriodizationWeek in 9..11 -> 1
            else -> 0
        }
        val repsTarget = when {
            isStrength -> "6"
            isHypertrophy -> "10"
            effectiveGoal == TrainingGoal.CONDITIONING -> "15"
            else -> "12"
        }

        fun adapt(id: String, customReps: String = repsTarget): ExerciseItem {
            val base = ExerciseCatalog.byId(id) ?: ExerciseCatalog.allExercises.first()
            return base.copy(
                sets = (base.sets + setBoost).coerceIn(2, 5),
                reps = if (base.muscleGroup == MuscleGroup.CORE || base.muscleGroup == MuscleGroup.CARDIO || base.muscleGroup == MuscleGroup.MOBILITY) base.reps else customReps,
                restSeconds = if (isStrength) (base.restSeconds + 25).coerceAtMost(120) else base.restSeconds
            )
        }

        val chestMain = if (isGym) "ex_bench_press" else if (isDumbbells) "ex_db_press" else "ex_pushup"
        val chestSec = if (isDumbbells || isGym) "ex_incline_db_press" else "ex_diamond_pushup"
        val legsMain = if (isGym) "ex_leg_press" else if (isDumbbells) "ex_goblet_squat" else "ex_squat"
        val legsPost = if (isGym) "ex_hip_thrust" else if (isDumbbells) "ex_rdl" else "ex_glute_bridge"
        val backMain = if (isGym) "ex_lat_pulldown" else if (isDumbbells) "ex_db_row" else "ex_pullup"
        val backSec = if (isDumbbells || isGym) "ex_one_arm_row" else "ex_superman"
        val shouldersMain = if (isDumbbells || isGym) "ex_shoulder_press" else "ex_pike_pushup"
        val armsMain = if (isDumbbells || isGym) "ex_bicep_curl" else "ex_bench_dips"
        val armsSec = if (isDumbbells || isGym) "ex_hammer_curl" else "ex_diamond_pushup"

        val templates = when (effectiveModality) {
            WorkoutModality.PILATES_YOGA -> listOf(
                WorkoutDay(1, "Pilates Core & Respiração", "Core Profundo & Coluna", effectiveMinutes, listOf(adapt("ex_pilates_hundred"), adapt("ex_dead_bug"), adapt("ex_cat_cow"), adapt("ex_glute_bridge"))),
                WorkoutDay(2, "Yoga Flow & Postura", "Flexibilidade & Ombros", effectiveMinutes, listOf(adapt("ex_sun_salutation"), adapt("ex_mobility_flow"), adapt("ex_side_plank"), adapt("ex_hamstring_stretch"))),
                WorkoutDay(3, "Estabilidade & Leveza", "Anca, Costas & Equilíbrio", effectiveMinutes, listOf(adapt("ex_cat_cow"), adapt("ex_superman"), adapt("ex_lunge"), adapt("ex_mobility_flow"))),
                WorkoutDay(4, "Recuperação Ativa Total", "Corpo Inteiro Suave", effectiveMinutes, listOf(adapt("ex_sun_salutation"), adapt("ex_plank"), adapt("ex_glute_bridge"), adapt("ex_hamstring_stretch")))
            )
            WorkoutModality.HIIT -> listOf(
                WorkoutDay(1, "HIIT Queima Total", "Cardio & Pernas", effectiveMinutes, listOf(adapt("ex_burpee"), adapt("ex_squat"), adapt("ex_mountain_climber"), adapt("ex_skater_jump"), adapt("ex_plank"))),
                WorkoutDay(2, "Circuito Metabólico Superior", "Peito, Ombros & Fôlego", effectiveMinutes, listOf(adapt("ex_pushup"), adapt("ex_shoulder_tap"), adapt("ex_jumping_jack"), adapt("ex_bench_dips"), adapt("ex_high_knees"))),
                WorkoutDay(3, "Tabata Pernas & Core", "Glúteos & Abdómen", effectiveMinutes, listOf(adapt("ex_lunge"), adapt("ex_skater_jump"), adapt("ex_bicycle_crunch"), adapt("ex_glute_bridge"), adapt("ex_mountain_climber"))),
                WorkoutDay(4, "Cardio Explosivo 30'", "Corpo Inteiro", effectiveMinutes, listOf(adapt("ex_burpee"), adapt("ex_jumping_jack"), adapt("ex_russian_twist"), adapt("ex_high_knees"), adapt("ex_plank"))),
                WorkoutDay(5, "Finalizador & Mobilidade", "Core & Recuperação", effectiveMinutes, listOf(adapt("ex_mountain_climber"), adapt("ex_leg_raise"), adapt("ex_superman"), adapt("ex_mobility_flow")))
            )
            WorkoutModality.CALISTHENICS -> listOf(
                WorkoutDay(1, "Empurrar Calisténico", "Peito, Ombros & Tríceps", effectiveMinutes, listOf(adapt("ex_pushup"), adapt("ex_pike_pushup"), adapt("ex_diamond_pushup"), adapt("ex_bench_dips"), adapt("ex_hollow_hold"))),
                WorkoutDay(2, "Puxar & Core Ginástico", "Costas & Abdómen", effectiveMinutes, listOf(adapt("ex_pullup"), adapt("ex_superman"), adapt("ex_leg_raise"), adapt("ex_plank"), adapt("ex_hollow_hold"))),
                WorkoutDay(3, "Pernas & Equilíbrio", "Força Unilateral", effectiveMinutes, listOf(adapt("ex_bulgarian_squat"), adapt("ex_squat"), adapt("ex_lunge"), adapt("ex_glute_bridge"), adapt("ex_calf_raise"))),
                WorkoutDay(4, "Flow & Controlo Total", "Full Body Calistenia", effectiveMinutes, listOf(adapt("ex_pushup"), adapt("ex_pullup"), adapt("ex_shoulder_tap"), adapt("ex_squat"), adapt("ex_side_plank")))
            )
            WorkoutModality.CROSS_TRAINING -> listOf(
                WorkoutDay(1, "WOD Potência & Força", "Full Body Explosivo", effectiveMinutes, listOf(adapt("ex_thruster"), adapt("ex_burpee"), adapt(backMain), adapt("ex_shoulder_tap"))),
                WorkoutDay(2, "Motor Aeróbico & Core", "Cardio & Estabilidade", effectiveMinutes, listOf(adapt("ex_jump_rope"), adapt("ex_mountain_climber"), adapt("ex_russian_twist"), adapt("ex_goblet_squat".takeIf { isDumbbells || isGym } ?: "ex_squat"))),
                WorkoutDay(3, "Cadeia Posterior & Empurrar", "Força Funcional", effectiveMinutes, listOf(adapt(legsPost), adapt(chestMain), adapt("ex_one_arm_row".takeIf { isDumbbells || isGym } ?: "ex_pullup"), adapt("ex_plank"))),
                WorkoutDay(4, "Circuito Atléticos", "Agilidade & Potência", effectiveMinutes, listOf(adapt("ex_skater_jump"), adapt("ex_thruster"), adapt("ex_burpee"), adapt("ex_leg_raise"))),
                WorkoutDay(5, "Resistência & Mobilidade", "Fôlego & Recuperação", effectiveMinutes, listOf(adapt("ex_high_knees"), adapt("ex_face_pull".takeIf { isDumbbells || isGym } ?: "ex_superman"), adapt("ex_mobility_flow"), adapt("ex_cat_cow")))
            )
            WorkoutModality.GLUTES_CORE -> listOf(
                WorkoutDay(1, "Glúteos Máximo & Anca", "Foco Cadeia Posterior", effectiveMinutes, listOf(adapt(legsPost), adapt("ex_bulgarian_squat"), adapt("ex_sumo_squat"), adapt("ex_glute_bridge"))),
                WorkoutDay(2, "Core Esculpido & Postura", "Abdómen & Costas", effectiveMinutes, listOf(adapt("ex_plank"), adapt("ex_side_plank"), adapt("ex_bicycle_crunch"), adapt("ex_leg_raise"), adapt("ex_superman"))),
                WorkoutDay(3, "Pernas Completas", "Quadríceps & Glúteos", effectiveMinutes, listOf(adapt(legsMain), adapt("ex_lunge"), adapt("ex_sumo_squat"), adapt("ex_calf_raise"), adapt("ex_dead_bug"))),
                WorkoutDay(4, "Modelação & Queima", "Glúteo Médio & Cardio", effectiveMinutes, listOf(adapt("ex_glute_bridge"), adapt("ex_skater_jump"), adapt("ex_russian_twist"), adapt("ex_hamstring_stretch")))
            )
            WorkoutModality.COMBAT_BOXING -> listOf(
                WorkoutDay(1, "Boxe Técnico & Fôlego", "Guarda, Ombros & Cardio", effectiveMinutes, listOf(adapt("ex_shadow_boxing"), adapt("ex_jump_rope"), adapt("ex_pushup"), adapt("ex_russian_twist"))),
                WorkoutDay(2, "Velocidade de Pés & Pernas", "Agilidade & Base", effectiveMinutes, listOf(adapt("ex_skater_jump"), adapt("ex_high_knees"), adapt("ex_lunge"), adapt("ex_calf_raise"), adapt("ex_plank"))),
                WorkoutDay(3, "Potência de Golpe & Core", "Tronco, Ombros & Rotação", effectiveMinutes, listOf(adapt("ex_shadow_boxing"), adapt("ex_shoulder_tap"), adapt("ex_bicycle_crunch"), adapt(shouldersMain))),
                WorkoutDay(4, "Sparring Cardio 30'", "Resistência Total", effectiveMinutes, listOf(adapt("ex_jump_rope"), adapt("ex_shadow_boxing"), adapt("ex_burpee"), adapt("ex_mobility_flow")))
            )
            WorkoutModality.RUNNING_CARDIO -> listOf(
                WorkoutDay(1, "Base Cardiovascular & Joelho", "Resistência & Estabilidade", effectiveMinutes, listOf(adapt("ex_high_knees"), adapt("ex_lunge"), adapt("ex_calf_raise"), adapt("ex_plank"))),
                WorkoutDay(2, "Força de Corredor", "Glúteos, Posteriores & Core", effectiveMinutes, listOf(adapt("ex_bulgarian_squat"), adapt("ex_glute_bridge"), adapt("ex_dead_bug"), adapt("ex_hamstring_stretch"))),
                WorkoutDay(3, "Intervalado & Potência", "Fôlego & Passada", effectiveMinutes, listOf(adapt("ex_skater_jump"), adapt("ex_jumping_jack"), adapt("ex_squat"), adapt("ex_side_plank"))),
                WorkoutDay(4, "Recuperação & Mobilidade", "Tornozelo, Anca & Coluna", effectiveMinutes, listOf(adapt("ex_hamstring_stretch"), adapt("ex_mobility_flow"), adapt("ex_superman"), adapt("ex_calf_raise")))
            )
            WorkoutModality.STRENGTH_GYM -> {
                if (effectiveGoal == TrainingGoal.MOBILITY) {
                    listOf(
                        WorkoutDay(1, "Mobilidade & Postura", "Coluna & Anca", effectiveMinutes, listOf(adapt("ex_mobility_flow"), adapt("ex_dead_bug"), adapt("ex_glute_bridge"), adapt("ex_superman"))),
                        WorkoutDay(2, "Estabilidade & Força Leve", "Core & Pernas", effectiveMinutes, listOf(adapt("ex_squat"), adapt("ex_plank"), adapt("ex_side_plank"), adapt("ex_high_knees"))),
                        WorkoutDay(3, "Respiração & Fluxo", "Corpo Inteiro", effectiveMinutes, listOf(adapt("ex_cat_cow"), adapt("ex_lunge"), adapt("ex_pushup"), adapt("ex_hamstring_stretch")))
                    )
                } else {
                    listOf(
                        WorkoutDay(1, "Empurrar (Peito & Ombros)", "Peitoral, Deltóides & Tríceps", effectiveMinutes, listOf(adapt(chestMain), adapt(chestSec), adapt(shouldersMain), adapt("ex_lateral_raise"), adapt("ex_triceps_extension"))),
                        WorkoutDay(2, "Pernas & Cadeia Posterior", "Quadríceps, Glúteos & Posteriores", effectiveMinutes, listOf(adapt(legsMain), adapt(legsPost), adapt("ex_bulgarian_squat"), adapt("ex_calf_raise"), adapt("ex_plank"))),
                        WorkoutDay(3, "Puxar (Costas & Bíceps)", "Dorsais, Postura & Braços", effectiveMinutes, listOf(adapt(backMain), adapt(backSec), adapt("ex_reverse_fly".takeIf { isDumbbells || isGym } ?: "ex_superman"), adapt(armsMain), adapt(armsSec))),
                        WorkoutDay(4, "Corpo Inteiro & Core", "Full Body Equilibrado", effectiveMinutes, listOf(adapt(legsMain), adapt(chestMain), adapt(backMain), adapt("ex_dead_bug"), adapt("ex_mountain_climber"))),
                        WorkoutDay(5, "Ombros, Braços & Estabilidade", "Membros Superiores & Core", effectiveMinutes, listOf(adapt(shouldersMain), adapt("ex_lateral_raise"), adapt(armsMain), adapt("ex_bench_dips"), adapt("ex_side_plank"))),
                        WorkoutDay(6, "Cardio & Mobilidade", "Resistência & Recuperação", effectiveMinutes, listOf(adapt("ex_jumping_jack"), adapt("ex_high_knees"), adapt("ex_mobility_flow"), adapt("ex_hamstring_stretch")))
                    )
                }
            }
        }

        val count = state.daysPerWeek.coerceIn(2, 6)
        return (0 until count).map { idx ->
            val t = templates[idx % templates.size]
            t.copy(dayNumber = idx + 1)
        }
    }
}
