package com.example.data

object ExerciseCatalog {
    val allExercises: List<ExerciseItem> = listOf(
        // LEGS & GLUTES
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
            swapIds = listOf("ex_goblet_squat", "ex_lunge", "ex_leg_press", "ex_bulgarian_squat"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CALISTHENICS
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
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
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
            equipmentHint = EquipmentLocation.FULL_GYM,
            modality = WorkoutModality.STRENGTH_GYM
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
            swapIds = listOf("ex_squat", "ex_glute_bridge", "ex_bulgarian_squat"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.GLUTES_CORE
        ),
        ExerciseItem(
            id = "ex_bulgarian_squat",
            name = "Agachamento Búlgaro",
            muscleGroup = MuscleGroup.LEGS,
            sets = 3, reps = "10", restSeconds = 60,
            description = "Com o pé de trás apoiado num banco, desce verticalmente focando quadríceps e glúteos.",
            cues = listOf("Tronco firme", "Joelho alinhado", "Empurra com o calcanhar"),
            commonError = "Deixar o joelho da frente rodar para dentro.",
            tempoSeconds = 50, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "agachamento bulgaro execucao",
            swapIds = listOf("ex_lunge", "ex_goblet_squat", "ex_squat"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.GLUTES_CORE
        ),
        ExerciseItem(
            id = "ex_rdl",
            name = "Stiff / Peso Morto Romeno",
            muscleGroup = MuscleGroup.LEGS,
            sets = 4, reps = "10", restSeconds = 75,
            description = "Empurra a anca para trás com joelhos semiflecionados sentindo alongar os posteriores.",
            cues = listOf("Barra/halter rente às coxas", "Coluna neutra", "Contrai glúteo ao subir"),
            commonError = "Arredondar as costas ao descer demais.",
            tempoSeconds = 50, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "stiff peso morto romeno halteres",
            swapIds = listOf("ex_glute_bridge", "ex_hip_thrust", "ex_sumo_squat"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_hip_thrust",
            name = "Elevação Pélvica (Hip Thrust)",
            muscleGroup = MuscleGroup.LEGS,
            sets = 4, reps = "12", restSeconds = 65,
            description = "Apoia as escápulas no banco e eleva a anca com pausa de 1s no pico de contração.",
            cues = listOf("Queixo recolhido", "Canelas verticais no topo", "Glúteos contraídos"),
            commonError = "Empurrar com a lombar hiperestendendo a coluna.",
            tempoSeconds = 45, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "hip thrust elevacao pelvica correta",
            swapIds = listOf("ex_glute_bridge", "ex_rdl", "ex_sumo_squat"),
            equipmentHint = EquipmentLocation.FULL_GYM,
            modality = WorkoutModality.GLUTES_CORE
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
            swapIds = listOf("ex_hip_thrust", "ex_lunge", "ex_squat"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.GLUTES_CORE
        ),
        ExerciseItem(
            id = "ex_sumo_squat",
            name = "Agachamento Sumo",
            muscleGroup = MuscleGroup.LEGS,
            sets = 3, reps = "14", restSeconds = 55,
            description = "Pés mais afastados e pontas rodadas para fora, ativando adutores e glúteos.",
            cues = listOf("Joelhos seguem a ponta do pé", "Tronco direito", "Controlo em baixo"),
            commonError = "Fechar os joelhos para dentro na subida.",
            tempoSeconds = 45, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "agachamento sumo postura",
            swapIds = listOf("ex_goblet_squat", "ex_squat", "ex_glute_bridge"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.GLUTES_CORE
        ),
        ExerciseItem(
            id = "ex_calf_raise",
            name = "Elevação de Gémeos em Pé",
            muscleGroup = MuscleGroup.LEGS,
            sets = 3, reps = "18", restSeconds = 35,
            description = "Sobe até à ponta dos pés segurando 1 segundo no topo e desce alongando.",
            cues = listOf("Amplitude total", "Sem saltitar", "Tornozelos firmes"),
            commonError = "Fazer repetições curtas e rápidas demais.",
            tempoSeconds = 35, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "elevacao de gemeos panturrilha",
            swapIds = listOf("ex_squat", "ex_glute_bridge"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.RUNNING_CARDIO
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
            swapIds = listOf("ex_side_plank", "ex_dead_bug", "ex_shoulder_tap"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.GLUTES_CORE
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
            swapIds = listOf("ex_plank", "ex_dead_bug", "ex_russian_twist"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.PILATES_YOGA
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
            swapIds = listOf("ex_plank", "ex_side_plank", "ex_pilates_hundred"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.PILATES_YOGA
        ),
        ExerciseItem(
            id = "ex_bicycle_crunch",
            name = "Bicicleta Abdominal",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "20", restSeconds = 35,
            description = "Roda o tronco levando o cotovelo em direção ao joelho oposto sem puxar o pescoço.",
            cues = listOf("Roda pelos ombros", "Perna oposta esticada", "Ritmo controlado"),
            commonError = "Puxar a nuca com as mãos em vez de rodar o tronco.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "abdominal bicicleta execucao",
            swapIds = listOf("ex_russian_twist", "ex_dead_bug", "ex_leg_raise"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.GLUTES_CORE
        ),
        ExerciseItem(
            id = "ex_leg_raise",
            name = "Elevação de Pernas",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "12", restSeconds = 40,
            description = "Deitado de costas, eleva as pernas esticadas e desce devagar sem tirar a lombar do chão.",
            cues = listOf("Mãos ao lado da anca", "Descida lenta 3s", "Abdómen travado"),
            commonError = "Arquear a lombar ao aproximar os pés do chão.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "elevacao de pernas abdominal",
            swapIds = listOf("ex_dead_bug", "ex_hollow_hold", "ex_plank"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CALISTHENICS
        ),
        ExerciseItem(
            id = "ex_shoulder_tap",
            name = "Prancha Toca-Ombros",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "16", restSeconds = 35,
            description = "Em prancha alta, toca o ombro oposto mantendo a bacia imóvel como uma mesa.",
            cues = listOf("Pés ligeiramente afastados", "Anca sem balançar", "Braço de apoio firme"),
            commonError = "Rodar os quadris para os lados a cada toque.",
            tempoSeconds = 35, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "prancha toca ombros shoulder taps",
            swapIds = listOf("ex_plank", "ex_mountain_climber"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CROSS_TRAINING
        ),
        ExerciseItem(
            id = "ex_russian_twist",
            name = "Rotação Russa (Oblíquos)",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "20", restSeconds = 35,
            description = "Sentado com tronco levemente inclinado, gira o peito lado a lado com controlo.",
            cues = listOf("Coluna alongada", "Olhar acompanha o tronco", "Abdómen ativo"),
            commonError = "Mover apenas os braços sem rodar o tronco.",
            tempoSeconds = 35, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "russian twist rotacao russa",
            swapIds = listOf("ex_side_plank", "ex_bicycle_crunch"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.COMBAT_BOXING
        ),
        ExerciseItem(
            id = "ex_hollow_hold",
            name = "Hollow Body Hold (Canoa)",
            muscleGroup = MuscleGroup.CORE,
            sets = 3, reps = "30", restSeconds = 45,
            description = "Posição ginástica com lombar pressionada no tapete, ombros elevados e pernas estendidas.",
            cues = listOf("Zero espaço sob a lombar", "Braços esticados", "Respiração curta e firme"),
            commonError = "Subir demais o tronco ou perder contacto lombar.",
            tempoSeconds = 30, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "hollow body hold calistenia",
            swapIds = listOf("ex_plank", "ex_dead_bug", "ex_leg_raise"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CALISTHENICS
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
            swapIds = listOf("ex_db_press", "ex_bench_press", "ex_diamond_pushup"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CALISTHENICS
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
            swapIds = listOf("ex_pushup", "ex_bench_press", "ex_incline_db_press"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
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
            swapIds = listOf("ex_db_press", "ex_pushup", "ex_incline_db_press"),
            equipmentHint = EquipmentLocation.FULL_GYM,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_incline_db_press",
            name = "Supino Inclinado Halteres",
            muscleGroup = MuscleGroup.CHEST,
            sets = 3, reps = "10", restSeconds = 65,
            description = "Banco a 30°–45° para enfatizar a parte superior do peitoral e estabilidade.",
            cues = listOf("Ombros encaixados no banco", "Antebraços verticais", "Subida firme"),
            commonError = "Elevar os ombros para as orelhas ao empurrar.",
            tempoSeconds = 45, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "supino inclinado halteres",
            swapIds = listOf("ex_db_press", "ex_chest_fly", "ex_pushup"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_chest_fly",
            name = "Crucifixo com Halteres",
            muscleGroup = MuscleGroup.CHEST,
            sets = 3, reps = "12", restSeconds = 50,
            description = "Abre os braços em arco amplo sentindo o alongamento do peito antes de fechar.",
            cues = listOf("Leve flexão nos cotovelos", "Movimento de abraço", "Controla a abertura"),
            commonError = "Descer além da linha do ombro forçando a articulação.",
            tempoSeconds = 45, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "crucifixo reto halteres",
            swapIds = listOf("ex_db_press", "ex_incline_db_press"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_diamond_pushup",
            name = "Flexões Diamante / Fechadas",
            muscleGroup = MuscleGroup.CHEST,
            sets = 3, reps = "10", restSeconds = 55,
            description = "Mãos próximas formando um triângulo para ativar peitoral interno e tríceps.",
            cues = listOf("Cotovelos para trás", "Corpo alinhado", "Sobe explosivo"),
            commonError = "Abrir os cotovelos para fora ou curvar a lombar.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "flexao diamante triceps peito",
            swapIds = listOf("ex_pushup", "ex_bench_dips"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CALISTHENICS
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
            swapIds = listOf("ex_lat_pulldown", "ex_one_arm_row", "ex_superman"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_one_arm_row",
            name = "Remada Unilateral (Serrote)",
            muscleGroup = MuscleGroup.BACK,
            sets = 3, reps = "12", restSeconds = 50,
            description = "Apoia uma mão no banco e puxa o haltere em direção à cintura de forma unilateral.",
            cues = listOf("Coluna paralela ao chão", "Não rodar o tronco", "Alongar no fundo"),
            commonError = "Puxar em linha reta para o peito em vez de para a anca.",
            tempoSeconds = 45, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "remada serrote unilateral",
            swapIds = listOf("ex_db_row", "ex_lat_pulldown", "ex_face_pull"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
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
            swapIds = listOf("ex_db_row", "ex_pullup", "ex_superman"),
            equipmentHint = EquipmentLocation.FULL_GYM,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_pullup",
            name = "Barra Fixa / Australiana",
            muscleGroup = MuscleGroup.BACK,
            sets = 3, reps = "8", restSeconds = 75,
            description = "Eleva o peito até à barra ativando dorsais e bíceps com controlo total.",
            cues = listOf("Deprime os ombros", "Core firme", "Desce quase completo"),
            commonError = "Balançar as pernas (kipping) sem controlo.",
            tempoSeconds = 45, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "barra fixa australiana calistenia",
            swapIds = listOf("ex_lat_pulldown", "ex_db_row", "ex_superman"),
            equipmentHint = EquipmentLocation.OUTDOOR,
            modality = WorkoutModality.CALISTHENICS
        ),
        ExerciseItem(
            id = "ex_face_pull",
            name = "Face Pull Postural",
            muscleGroup = MuscleGroup.BACK,
            sets = 3, reps = "15", restSeconds = 45,
            description = "Puxa a corda ou elástico em direção à testa abrindo os cotovelos para melhorar postura.",
            cues = listOf("Cotovelos altos", "Aperto entre escápulas", "Pescoço relaxado"),
            commonError = "Usar peso excessivo e compensar com a lombar.",
            tempoSeconds = 40, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "face pull postura ombros",
            swapIds = listOf("ex_reverse_fly", "ex_superman"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.PILATES_YOGA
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
            swapIds = listOf("ex_db_row", "ex_face_pull", "ex_cat_cow"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.PILATES_YOGA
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
            swapIds = listOf("ex_lateral_raise", "ex_pike_pushup", "ex_front_raise"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_pike_pushup",
            name = "Pike Push-Up (Ombros)",
            muscleGroup = MuscleGroup.SHOULDERS,
            sets = 3, reps = "10", restSeconds = 55,
            description = "Com a anca elevada em V invertido, desce a cabeça à frente das mãos trabalhando deltóides.",
            cues = listOf("Corpo em V invertido", "Cotovelos fechados", "Olhar para os pés"),
            commonError = "Descer a cabeça diretamente entre as mãos como flexão comum.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "pike push up ombros calistenia",
            swapIds = listOf("ex_shoulder_press", "ex_pushup"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CALISTHENICS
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
            swapIds = listOf("ex_shoulder_press", "ex_front_raise", "ex_reverse_fly"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_front_raise",
            name = "Elevação Frontal",
            muscleGroup = MuscleGroup.SHOULDERS,
            sets = 3, reps = "12", restSeconds = 45,
            description = "Eleva os halteres à frente até à altura dos ombros alternada ou simultaneamente.",
            cues = listOf("Tronco parado", "Controlo na descida", "Punhos neutros"),
            commonError = "Usar impulso da anca para levantar a carga.",
            tempoSeconds = 40, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "elevacao frontal halteres",
            swapIds = listOf("ex_lateral_raise", "ex_shoulder_press"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_reverse_fly",
            name = "Crucifixo Inverso",
            muscleGroup = MuscleGroup.SHOULDERS,
            sets = 3, reps = "14", restSeconds = 45,
            description = "Com tronco inclinado, abre os braços para trás fortalecendo deltóide posterior e postura.",
            cues = listOf("Coluna reta", "Pescoço alinhado", "Sente a parte de trás do ombro"),
            commonError = "Levantar o tronco a cada repetição.",
            tempoSeconds = 40, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "crucifixo inverso halteres",
            swapIds = listOf("ex_face_pull", "ex_lateral_raise"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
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
            swapIds = listOf("ex_hammer_curl", "ex_bench_dips"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_hammer_curl",
            name = "Rosca Martelo",
            muscleGroup = MuscleGroup.ARMS,
            sets = 3, reps = "12", restSeconds = 45,
            description = "Pegada neutra (palmas viradas uma para a outra) trabalhando bíceps e antebraço.",
            cues = listOf("Sem balanço", "Aperto no topo", "Controlo na descida"),
            commonError = "Abrir os cotovelos para fora durante a subida.",
            tempoSeconds = 35, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "rosca martelo halteres",
            swapIds = listOf("ex_bicep_curl", "ex_triceps_extension"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),
        ExerciseItem(
            id = "ex_bench_dips",
            name = "Fundos no Banco (Tríceps)",
            muscleGroup = MuscleGroup.ARMS,
            sets = 3, reps = "12", restSeconds = 45,
            description = "Mãos apoiadas na borda de um banco ou cadeira firme, desce fletindo os cotovelos para trás.",
            cues = listOf("Costas rente ao banco", "Cotovelos apontam para trás", "Ombros longe das orelhas"),
            commonError = "Afastar o quadril do banco sobrecarregando o ombro.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "mergulho no banco triceps",
            swapIds = listOf("ex_triceps_extension", "ex_diamond_pushup"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CALISTHENICS
        ),
        ExerciseItem(
            id = "ex_triceps_extension",
            name = "Tríceps Francês / Polia",
            muscleGroup = MuscleGroup.ARMS,
            sets = 3, reps = "12", restSeconds = 45,
            description = "Estende os cotovelos acima da cabeça ou na polia isolando o tríceps.",
            cues = listOf("Cotovelos apontam para a frente", "Alongamento completo", "Sem mexer os ombros"),
            commonError = "Abrir os cotovelos para os lados.",
            tempoSeconds = 40, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "triceps frances halter execucao",
            swapIds = listOf("ex_bench_dips", "ex_bicep_curl"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.STRENGTH_GYM
        ),

        // CARDIO, HIIT, CROSS & BOXE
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
            swapIds = listOf("ex_jumping_jack", "ex_burpee", "ex_high_knees"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.HIIT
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
            swapIds = listOf("ex_mountain_climber", "ex_high_knees", "ex_skater_jump"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.HIIT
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
            swapIds = listOf("ex_jumping_jack", "ex_mountain_climber", "ex_jump_rope"),
            equipmentHint = EquipmentLocation.OUTDOOR,
            modality = WorkoutModality.RUNNING_CARDIO
        ),
        ExerciseItem(
            id = "ex_burpee",
            name = "Burpees Controlados",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 4, reps = "10", restSeconds = 40,
            description = "Agacha, apoia as mãos, passa à prancha (ou flexão) e retorna com salto leve.",
            cues = listOf("Core firme na prancha", "Respiração contínua", "Pés firmes ao subir"),
            commonError = "Deixar a anca cair na descida para prancha.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "burpee adaptado correto",
            swapIds = listOf("ex_mountain_climber", "ex_thruster", "ex_skater_jump"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.CROSS_TRAINING
        ),
        ExerciseItem(
            id = "ex_thruster",
            name = "Thruster (Agacha & Empurra)",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 4, reps = "12", restSeconds = 45,
            description = "Agacha com halteres nos ombros e usa o impulso da subida para empurrar acima da cabeça.",
            cues = listOf("Movimento fluido", "Core travado", "Calcanhares firmes"),
            commonError = "Empurrar a carga antes de estender as pernas.",
            tempoSeconds = 45, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "thruster halteres cross training",
            swapIds = listOf("ex_goblet_squat", "ex_burpee", "ex_shoulder_press"),
            equipmentHint = EquipmentLocation.DUMBBELLS_BANDS,
            modality = WorkoutModality.CROSS_TRAINING
        ),
        ExerciseItem(
            id = "ex_shadow_boxing",
            name = "Shadow Boxing (Jab-Cross-Hook)",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 4, reps = "60", restSeconds = 30,
            description = "Combinações rápidas de jab, direto e gancho com movimentação leve de pés e guarda alta.",
            cues = listOf("Queixo protegido", "Roda a anca no direto", "Expira a cada golpe"),
            commonError = "Baixar a mão da guarda ao lançar o golpe.",
            tempoSeconds = 60, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "treino shadow boxing iniciante",
            swapIds = listOf("ex_jump_rope", "ex_skater_jump", "ex_high_knees"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.COMBAT_BOXING
        ),
        ExerciseItem(
            id = "ex_jump_rope",
            name = "Salto à Corda (ou Simulado)",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 4, reps = "50", restSeconds = 30,
            description = "Saltos curtos na ponta dos pés mantendo os cotovelos perto das costelas.",
            cues = listOf("Punhos rápidos", "Saltos baixos (2-3cm)", "Joelhos macios"),
            commonError = "Saltar muito alto fatigando rápido as panturrilhas.",
            tempoSeconds = 50, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "pular corda tecnica correta",
            swapIds = listOf("ex_jumping_jack", "ex_high_knees", "ex_shadow_boxing"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.COMBAT_BOXING
        ),
        ExerciseItem(
            id = "ex_skater_jump",
            name = "Skater Jumps (Patinador)",
            muscleGroup = MuscleGroup.CARDIO,
            sets = 3, reps = "30", restSeconds = 30,
            description = "Salto lateral de uma perna para a outra trabalhando potência, glúteo médio e cardio.",
            cues = listOf("Aterragem suave", "Joelho estável", "Braços equilibram"),
            commonError = "Aterrar com o joelho esticado e rígido.",
            tempoSeconds = 35, visual = ExerciseVisual.SQUAT,
            videoSearchQuery = "skater jump patinador exercicio",
            swapIds = listOf("ex_lunge", "ex_jumping_jack"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.HIIT
        ),

        // MOBILITY, PILATES & YOGA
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
            swapIds = listOf("ex_cat_cow", "ex_sun_salutation", "ex_dead_bug"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.PILATES_YOGA
        ),
        ExerciseItem(
            id = "ex_cat_cow",
            name = "Gato-Vaca & Torção Torácica",
            muscleGroup = MuscleGroup.MOBILITY,
            sets = 3, reps = "40", restSeconds = 20,
            description = "Em quatro apoios, alterna flexão e extensão suave da coluna acompanhando a respiração.",
            cues = listOf("Inspira abrindo o peito", "Expira arredondando", "Ombros afastados das orelhas"),
            commonError = "Bloquear a respiração durante as transições.",
            tempoSeconds = 40, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "yoga gato vaca mobilidade coluna",
            swapIds = listOf("ex_mobility_flow", "ex_superman"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.PILATES_YOGA
        ),
        ExerciseItem(
            id = "ex_sun_salutation",
            name = "Saudação ao Sol (Yoga Flow)",
            muscleGroup = MuscleGroup.MOBILITY,
            sets = 3, reps = "50", restSeconds = 25,
            description = "Sequência fluida de extensão, prancha suave, cobra e cão olhando para baixo.",
            cues = listOf("Transição lenta", "Calcanhares rumo ao tapete", "Respire profundo"),
            commonError = "Deixar os ombros colapsarem na postura da cobra.",
            tempoSeconds = 50, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "saudacao ao sol yoga iniciante",
            swapIds = listOf("ex_mobility_flow", "ex_cat_cow"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.PILATES_YOGA
        ),
        ExerciseItem(
            id = "ex_pilates_hundred",
            name = "The Hundred (Pilates Core)",
            muscleGroup = MuscleGroup.MOBILITY,
            sets = 2, reps = "45", restSeconds = 25,
            description = "Sustentação abdominal de Pilates com bombeamento rítmico dos braços e respiração 5-5.",
            cues = listOf("Inspira 5 tempos", "Expira 5 tempos", "Umbigo para dentro"),
            commonError = "Tensionar o pescoço em vez do abdómen.",
            tempoSeconds = 45, visual = ExerciseVisual.PLANK,
            videoSearchQuery = "pilates the hundred execucao",
            swapIds = listOf("ex_dead_bug", "ex_hollow_hold"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.PILATES_YOGA
        ),
        ExerciseItem(
            id = "ex_hamstring_stretch",
            name = "Alongamento Posteriores & Piriforme",
            muscleGroup = MuscleGroup.MOBILITY,
            sets = 2, reps = "45", restSeconds = 15,
            description = "Liberta tensão de glúteos, isquiotibiais e lombar após corrida ou treino de pernas.",
            cues = listOf("Sem dor aguda", "Expira aprofundando", "30-45s cada lado"),
            commonError = "Forçar balanços bruscos (efeito mola).",
            tempoSeconds = 45, visual = ExerciseVisual.FLOW,
            videoSearchQuery = "alongamento piriforme posteriores",
            swapIds = listOf("ex_mobility_flow", "ex_cat_cow"),
            equipmentHint = EquipmentLocation.HOME_BODYWEIGHT,
            modality = WorkoutModality.RUNNING_CARDIO
        )
    )

    val workoutPlans: List<WorkoutPlanPreset>
        get() = WorkoutProgramCatalog.workoutPlans

    fun byId(id: String): ExerciseItem? = allExercises.firstOrNull { it.id == id }

    fun equivalentsFor(exercise: ExerciseItem): List<ExerciseItem> {
        val explicit = exercise.swapIds.mapNotNull { byId(it) }
        val sameGroup = allExercises.filter { it.muscleGroup == exercise.muscleGroup && it.id != exercise.id }
        return (explicit + sameGroup).distinctBy { it.id }
    }

    fun generateProgram(state: OnboardingState): List<WorkoutDay> =
        WorkoutProgramCatalog.generateProgram(state)

    fun calculateMacros(state: OnboardingState): MacroTarget {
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
        return weightKg * (1f + reps / 30f)
    }
}
