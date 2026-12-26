package com.example.data

object NutritionCatalog {
    val allRecipes: List<MealItem> = listOf(
        // PEQUENO-ALMOÇO
        MealItem(
            id = "m1", mealType = "Pequeno-Almoço", title = "Panqueca de Aveia & Banana",
            calories = 320, proteinGrams = 20, carbsGrams = 42, fatGrams = 8, prepMinutes = 7,
            ingredients = listOf("1 ovo inteiro + 2 claras", "35g aveia em flocos", "1/2 banana madura", "Canela a gosto"),
            instructions = "Esmaga a banana, mistura bem com ovo, claras, aveia e canela. Cozinha em frigideira antiaderente 2 min de cada lado.",
            category = FoodCategory.BREAKFAST, tags = listOf("Energia", "Rápido", "Rico em Fibra")
        ),
        MealItem(
            id = "rec_porridge", mealType = "Pequeno-Almoço", title = "Papas de Aveia Proteicas com Maçã & Canela",
            calories = 360, proteinGrams = 28, carbsGrams = 46, fatGrams = 7, prepMinutes = 6,
            ingredients = listOf("45g flocos de aveia", "200ml leite ou bebida vegetal", "25g whey baunilha", "1/2 maçã em cubos", "Canela"),
            instructions = "Cozinha a aveia no leite 4 min até engrossar. Retira do lume, envolve a proteína e finaliza com maçã e canela.",
            category = FoodCategory.BREAKFAST, tags = listOf("Saciedade", "Alta Proteína")
        ),
        MealItem(
            id = "rec_eggs_spinach", mealType = "Pequeno-Almoço", title = "Ovos Mexidos com Espinafres & Tosta Integral",
            calories = 340, proteinGrams = 24, carbsGrams = 24, fatGrams = 15, prepMinutes = 8,
            ingredients = listOf("3 ovos inteiros", "60g espinafres frescos", "1 fatia de pão integral", "1 colher café de azeite", "Tomate cherry"),
            instructions = "Salteia os espinafres no azeite 1 min, junta os ovos batidos em lume brando e serve sobre a tosta crocante.",
            category = FoodCategory.BREAKFAST, tags = listOf("Low Carb", "Rico em Proteína")
        ),
        MealItem(
            id = "rec_crepioca", mealType = "Pequeno-Almoço", title = "Crepioca Proteica de Queijo Fresco & Orégãos",
            calories = 295, proteinGrams = 23, carbsGrams = 28, fatGrams = 9, prepMinutes = 5,
            ingredients = listOf("2 ovos", "2 colheres de sopa de goma de tapioca", "60g queijo fresco ligeiro", "Tomate em rodelas", "Orégãos"),
            instructions = "Bate os ovos com a tapioca, doura dos dois lados na frigideira e recheia com queijo fresco, tomate e orégãos.",
            category = FoodCategory.BREAKFAST, tags = listOf("Sem Glúten", "5 Minutos")
        ),
        MealItem(
            id = "rec_chia_mango", mealType = "Pequeno-Almoço", title = "Pudim de Chia com Manga & Coco",
            calories = 310, proteinGrams = 16, carbsGrams = 34, fatGrams = 12, prepMinutes = 5,
            ingredients = listOf("20g sementes de chia", "150g iogurte natural/skyr", "100g manga em cubos", "1 colher chá coco ralado"),
            instructions = "Mistura a chia no iogurte e deixa hidratar (15 min ou durante a noite). Finaliza com manga fresca e coco.",
            category = FoodCategory.BREAKFAST, tags = listOf("Ómega-3", "Meal Prep")
        ),

        // ALMOÇO & JANTAR
        MealItem(
            id = "m2", mealType = "Almoço", title = "Bowl de Frango, Quinoa & Abacate",
            calories = 480, proteinGrams = 40, carbsGrams = 44, fatGrams = 14, prepMinutes = 15,
            ingredients = listOf("150g peito de frango", "80g quinoa cozida", "1/4 abacate", "120g brócolos cozidos", "Limão e ervas"),
            instructions = "Grelha o frango temperado com limão, alho e ervas. Monta o bowl com quinoa morna, brócolos e fatias de abacate.",
            category = FoodCategory.LUNCH_DINNER, tags = listOf("Equilibrado", "Alto em Proteína")
        ),
        MealItem(
            id = "m4", mealType = "Jantar", title = "Salmão ao Forno com Espinafres & Batata-Doce",
            calories = 460, proteinGrams = 35, carbsGrams = 28, fatGrams = 22, prepMinutes = 18,
            ingredients = listOf("150g lombo de salmão", "120g batata-doce assada", "200g espinafres", "Alho e raspa de limão"),
            instructions = "Assa o salmão e a batata-doce 15 min a 180°C. Salteia os espinafres rapidamente com alho.",
            category = FoodCategory.LUNCH_DINNER, tags = listOf("Ómega-3", "Recuperação")
        ),
        MealItem(
            id = "rec_turkey_wrap", mealType = "Almoço", title = "Wrap Integral de Peru, Rúcula & Guacamole",
            calories = 410, proteinGrams = 34, carbsGrams = 38, fatGrams = 12, prepMinutes = 8,
            ingredients = listOf("1 tortilha integral grande", "130g peito de peru grelhado em tiras", "40g abacate esmagado com limão", "Rúcula e tomate"),
            instructions = "Espalha o guacamole na tortilha, distribui o peru grelhado e os vegetais, enrola firme e grelha 1 min.",
            category = FoodCategory.LUNCH_DINNER, tags = listOf("Prático", "Marmita")
        ),
        MealItem(
            id = "rec_beef_rice", mealType = "Almoço", title = "Carne Magra Salteada com Arroz Basmati & Feijão Preto",
            calories = 520, proteinGrams = 42, carbsGrams = 54, fatGrams = 13, prepMinutes = 15,
            ingredients = listOf("150g carne picada magra (5%)", "110g arroz basmati cozido", "70g feijão preto cozido", "Pimento e cebola"),
            instructions = "Salteia cebola e pimento, junta a carne com cominhos e paprika. Serve com arroz e feijão preto.",
            category = FoodCategory.LUNCH_DINNER, tags = listOf("Hipertrofia", "Energia")
        ),
        MealItem(
            id = "rec_cod_veggies", mealType = "Jantar", title = "Bacalhau Assado com Grão-de-Bico & Legumes",
            calories = 405, proteinGrams = 38, carbsGrams = 32, fatGrams = 12, prepMinutes = 20,
            ingredients = listOf("160g lombo de bacalhau", "90g grão-de-bico cozido", "Courgette e tomate", "1 colher sopa azeite", "Coentros"),
            instructions = "Leva o bacalhau com legumes ao forno 18 min a 190°C. Junta o grão-de-bico e finaliza com azeite e coentros.",
            category = FoodCategory.LUNCH_DINNER, tags = listOf("Mediterrânico", "Jantar Leve")
        ),
        MealItem(
            id = "rec_tuna_salad", mealType = "Jantar", title = "Salada Proteica de Atum, Ovo & Abacate",
            calories = 370, proteinGrams = 36, carbsGrams = 16, fatGrams = 17, prepMinutes = 7,
            ingredients = listOf("1 lata atum ao natural (120g)", "1 ovo cozido", "1/4 abacate", "Alface, pepino e milho", "Vinagrete de limão"),
            instructions = "Escorre o atum e mistura com os vegetais frescos, o ovo cozido em quartos e o abacate temperado com limão.",
            category = FoodCategory.LUNCH_DINNER, tags = listOf("Sem Fogão", "Low Carb")
        ),
        MealItem(
            id = "rec_tofu_wok", mealType = "Jantar", title = "Wok Vegetariano de Tofu, Brócolos & Sésamo",
            calories = 390, proteinGrams = 26, carbsGrams = 36, fatGrams = 15, prepMinutes = 12,
            ingredients = listOf("160g tofu firme em cubos", "150g brócolos e cenoura", "80g arroz integral", "1 colher sopa molho de soja", "Sementes de sésamo"),
            instructions = "Doura o tofu em frigideira quente, junta legumes e molho de soja por 4 min e serve sobre o arroz com sésamo.",
            category = FoodCategory.LUNCH_DINNER, tags = listOf("Vegetariano", "Rico em Fibra")
        ),

        // BATIDOS & SHAKES
        MealItem(
            id = "rec_shake_choc_banana", mealType = "Batido Pós-Treino", title = "Shake Pós-Treino Chocolate, Banana & Aveia",
            calories = 340, proteinGrams = 32, carbsGrams = 40, fatGrams = 5, prepMinutes = 3,
            ingredients = listOf("1 banana congelada", "30g proteína whey chocolate", "20g aveia fina", "250ml leite magro ou soja", "1 colher chá cacau puro"),
            instructions = "Bate tudo no liquidificador durante 30 segundos até ficar cremoso. Ideal até 60 min após o treino.",
            category = FoodCategory.SMOOTHIES, tags = listOf("Pós-Treino", "Recuperação", "3 min")
        ),
        MealItem(
            id = "rec_smoothie_green", mealType = "Batido Detox", title = "Batido Verde Refrescante (Espinafres, Maçã & Gengibre)",
            calories = 165, proteinGrams = 5, carbsGrams = 34, fatGrams = 1, prepMinutes = 3,
            ingredients = listOf("1 mão cheia de espinafres", "1 maçã verde", "1 rodela de abacaxi", "Gengibre fresco", "Sumo de 1/2 limão + 200ml água fresca"),
            instructions = "Tritura tudo com gelo para um batido leve, antioxidante e hidratante.",
            category = FoodCategory.SMOOTHIES, tags = listOf("Baixa Caloria", "Vitaminas", "Detox")
        ),
        MealItem(
            id = "rec_shake_berries", mealType = "Batido Lanche", title = "Smoothie Cremoso de Frutos Vermelhos & Skyr",
            calories = 255, proteinGrams = 24, carbsGrams = 28, fatGrams = 4, prepMinutes = 3,
            ingredients = listOf("120g frutos vermelhos congelados", "150g iogurte Skyr natural", "1 colher chá sementes de chia", "100ml água ou bebida de amêndoa"),
            instructions = "Bate tudo até obter consistência de gelado cremoso rico em antioxidantes e proteína.",
            category = FoodCategory.SMOOTHIES, tags = listOf("Antioxidante", "Saciedade")
        ),
        MealItem(
            id = "rec_shake_coffee", mealType = "Batido Pré-Treino", title = "Shake Energético de Café, Banana & Manteiga de Amendoim",
            calories = 310, proteinGrams = 22, carbsGrams = 32, fatGrams = 10, prepMinutes = 3,
            ingredients = listOf("1 espresso frio", "1 banana média", "1 colher sobremesa manteiga de amendoim 100%", "20g proteína baunilha", "180ml leite + gelo"),
            instructions = "Mistura no liquidificador 30-45 min antes de treinar para energia sustentada e foco.",
            category = FoodCategory.SMOOTHIES, tags = listOf("Pré-Treino", "Cafeína Natural")
        ),
        MealItem(
            id = "rec_smoothie_tropical", mealType = "Batido", title = "Batido Tropical de Manga, Maracujá & Coco",
            calories = 230, proteinGrams = 18, carbsGrams = 30, fatGrams = 4, prepMinutes = 3,
            ingredients = listOf("120g manga madura", "Polpa de 1 maracujá", "150g iogurte grego ligeiro", "150ml água de coco"),
            instructions = "Tritura a manga com o iogurte e água de coco; mistura a polpa de maracujá por cima.",
            category = FoodCategory.SMOOTHIES, tags = listOf("Hidratante", "Tropical")
        ),

        // FRUTAS & BOWLS
        MealItem(
            id = "rec_fruit_preworkout", mealType = "Fruta Pré-Treino", title = "Banana com Pasta de Amendoim & Canela",
            calories = 205, proteinGrams = 5, carbsGrams = 29, fatGrams = 8, prepMinutes = 2,
            ingredients = listOf("1 banana média", "1 colher sobremesa manteiga de amendoim natural", "Canela em pó"),
            instructions = "Corta a banana às rodelas, adiciona um fio de pasta de amendoim e polvilha canela. Energia rápida sem pesar.",
            category = FoodCategory.FRUITS, tags = listOf("Pré-Treino", "Potássio", "2 min")
        ),
        MealItem(
            id = "rec_fruit_antioxidant", mealType = "Taça de Frutas", title = "Bowl Antioxidante de Kiwi, Mirtilos & Morangos",
            calories = 175, proteinGrams = 4, carbsGrams = 30, fatGrams = 5, prepMinutes = 4,
            ingredients = listOf("1 kiwi fatiado", "60g mirtilos", "80g morangos", "10g sementes de abóbora", "Folhas de hortelã"),
            instructions = "Combina todas as frutas frescas bem lavadas e finaliza com sementes crocantes e hortelã.",
            category = FoodCategory.FRUITS, tags = listOf("Vitamina C", "Imunidade")
        ),
        MealItem(
            id = "rec_fruit_watermelon", mealType = "Fruta Pós-Corrida", title = "Salada Hidratante de Melancia, Lima & Hortelã",
            calories = 120, proteinGrams = 3, carbsGrams = 26, fatGrams = 1, prepMinutes = 3,
            ingredients = listOf("250g melancia em cubos fria", "Sumo de 1/2 lima", "Hortelã picada", "1 pitada leve de sal marinho"),
            instructions = "Mistura tudo bem fresco. Excelente para repor água e eletrólitos após corrida ou caminhada ao sol.",
            category = FoodCategory.FRUITS, tags = listOf("Pós-Corrida", "Hidratação")
        ),
        MealItem(
            id = "rec_fruit_apple", mealType = "Snack de Fruta", title = "Maçã Assada com Canela, Nozes & Iogurte",
            calories = 220, proteinGrams = 11, carbsGrams = 26, fatGrams = 8, prepMinutes = 8,
            ingredients = listOf("1 maçã média em fatias", "Canela a gosto", "100g iogurte natural", "10g nozes picadas"),
            instructions = "Aquece a maçã com canela 3 min no micro-ondas ou frigideira até amaciar; serve com iogurte frio e nozes.",
            category = FoodCategory.FRUITS, tags = listOf("Doce Saudável", "Saciedade")
        ),
        MealItem(
            id = "rec_fruit_papaya", mealType = "Fruta Digestiva", title = "Papaia Fresca com Lima, Linhaça & Granola",
            calories = 215, proteinGrams = 6, carbsGrams = 34, fatGrams = 6, prepMinutes = 3,
            ingredients = listOf("1/2 papaia madura", "Sumo de lima", "1 colher sopa granola sem açúcar", "1 colher chá linhaça moída"),
            instructions = "Corta a papaia, rega com lima para realçar o sabor e polvilha linhaça e granola crocante.",
            category = FoodCategory.FRUITS, tags = listOf("Digestão", "Fibras")
        ),

        // SNACKS & PRÉ/PÓS-TREINO
        MealItem(
            id = "m3", mealType = "Snack", title = "Iogurte Grego com Frutos Vermelhos & Nozes",
            calories = 210, proteinGrams = 18, carbsGrams = 18, fatGrams = 6, prepMinutes = 2,
            ingredients = listOf("150g iogurte grego ligeiro", "60g morangos e mirtilos", "10g nozes"),
            instructions = "Mistura tudo numa taça e serve fresco.",
            category = FoodCategory.SNACKS, tags = listOf("Proteico", "2 min")
        ),
        MealItem(
            id = "rec_energy_balls", mealType = "Pré-Treino", title = "Bolinhas Energéticas de Tâmaras, Aveia & Cacau",
            calories = 190, proteinGrams = 6, carbsGrams = 28, fatGrams = 6, prepMinutes = 10,
            ingredients = listOf("4 tâmaras sem caroço", "30g aveia", "1 colher chá cacau", "1 colher chá manteiga de amêndoa"),
            instructions = "Tritura tudo até formar massa moldável, faz 3 bolinhas e conserva no frigorífico para antes dos treinos.",
            category = FoodCategory.PRE_POST_WORKOUT, tags = listOf("Pré-Treino", "Sem Açúcar")
        ),
        MealItem(
            id = "rec_hummus", mealType = "Snack Salgado", title = "Húmus de Grão com Palitos de Cenoura & Pepino",
            calories = 185, proteinGrams = 8, carbsGrams = 22, fatGrams = 7, prepMinutes = 5,
            ingredients = listOf("70g húmus de grão-de-bico", "1 cenoura em palitos", "1/2 pepino em tiras", "Pimenta e pimentão doce"),
            instructions = "Dispõe os vegetais crocantes para mergulhar no húmus. Excelente snack leve entre refeições.",
            category = FoodCategory.SNACKS, tags = listOf("Vegetal", "Crocante")
        ),
        MealItem(
            id = "rec_avocado_egg_toast", mealType = "Pós-Treino", title = "Tosta Integral de Abacate & Ovo Escalfado",
            calories = 310, proteinGrams = 15, carbsGrams = 24, fatGrams = 17, prepMinutes = 7,
            ingredients = listOf("1 fatia pão integral ou centeio", "1/3 abacate maduro", "1 ovo", "Limão e pimenta preta"),
            instructions = "Tosta o pão, esmaga o abacate com limão e coloca o ovo escalfado ou estrelado com pouca gordura por cima.",
            category = FoodCategory.PRE_POST_WORKOUT, tags = listOf("Pós-Treino", "Gorduras Boas")
        ),
        MealItem(
            id = "rec_skyr_peach", mealType = "Ceia / Snack", title = "Taça de Skyr com Pêssego, Mel & Amêndoas",
            calories = 225, proteinGrams = 21, carbsGrams = 21, fatGrams = 6, prepMinutes = 3,
            ingredients = listOf("170g Skyr ou queijo quark", "1 pêssego ou pera fatiada", "1 colher café de mel", "8g amêndoas laminadas"),
            instructions = "Serve o Skyr bem frio com fruta laminada, fio de mel e amêndoas para saciedade noturna.",
            category = FoodCategory.SNACKS, tags = listOf("Ceia Leve", "21g Proteína")
        )
    )

    val foodSuggestionGroups: List<FoodSuggestionGroup> = listOf(
        FoodSuggestionGroup(
            id = "fg_proteins",
            title = "Proteínas Magras Essenciais",
            subtitle = "Base para recuperação muscular e saciedade ao longo do dia.",
            items = listOf(
                FoodSuggestionItem("Peito de Frango / Peru", "120g–150g", "30g+ proteína limpa e versátil", "Almoço / Jantar"),
                FoodSuggestionItem("Ovos Inteiros & Claras", "2 ovos + 2 claras", "Aminoácidos completos e colina", "Pequeno-Almoço / Lanche"),
                FoodSuggestionItem("Salmão, Atum & Cavala", "130g–150g", "Proteína + Ómega-3 anti-inflamatório", "Jantar / Pós-Treino"),
                FoodSuggestionItem("Iogurte Skyr / Grego 0%", "150g–170g", "16g–20g proteína prática sem cozinhar", "Snack / Ceia"),
                FoodSuggestionItem("Tofu Firme / Grão-de-Bico", "150g", "Alternativa vegetal rica em fibra e ferro", "Almoço / Jantar")
            )
        ),
        FoodSuggestionGroup(
            id = "fg_fruits",
            title = "Frutas & Melhor Horário",
            subtitle = "Quando escolher cada fruta para energia, vitaminas e hidratação.",
            items = listOf(
                FoodSuggestionItem("Banana & Tâmaras", "1 banana ou 2 tâmaras", "Energia rápida e potássio anti-cãibras", "30–45 min Pré-Treino"),
                FoodSuggestionItem("Mirtilos, Morangos & Framboesas", "80g–100g", "Baixa caloria e altíssimo poder antioxidante", "Manhã / Batidos"),
                FoodSuggestionItem("Melancia & Meloa", "200g–250g", "90% água + citrulina para recuperação", "Pós-Corrida / Verão"),
                FoodSuggestionItem("Maçã, Pera & Pêssego", "1 unidade média", "Fibra solúvel (pectina) que segura a fome", "Lanche da Tarde"),
                FoodSuggestionItem("Kiwi, Laranja & Papaia", "1 unidade", "Vitamina C (absorção de ferro) e digestão", "Após Almoço")
            )
        ),
        FoodSuggestionGroup(
            id = "fg_carbs",
            title = "Hidratos de Energia Limpa",
            subtitle = "Combustível constante sem picos de cansaço.",
            items = listOf(
                FoodSuggestionItem("Aveia em Flocos", "35g–50g", "Libertação gradual + beta-glucanos", "Pequeno-Almoço / Batido"),
                FoodSuggestionItem("Batata-Doce", "120g–160g", "Índice glicémico moderado e vitamina A", "Almoço / Pré-Treino"),
                FoodSuggestionItem("Quinoa & Arroz Basmati", "80g–120g cozidos", "Fácil digestão para treinos intensos", "Almoço / Pós-Treino"),
                FoodSuggestionItem("Pão Integral / Centeio", "1–2 fatias", "Fibras e praticidade em tostas", "Pequeno-Almoço / Lanche")
            )
        ),
        FoodSuggestionGroup(
            id = "fg_fats",
            title = "Gorduras Saudáveis & Sementes",
            subtitle = "Equilíbrio hormonal, absorção de vitaminas e saciedade.",
            items = listOf(
                FoodSuggestionItem("Abacate", "1/4 a 1/2 unidade", "Gordura monoinsaturada e potássio", "Bowls / Tostas"),
                FoodSuggestionItem("Azeite Virgem Extra", "1 colher sopa (cru)", "Polifenóis protetores do coração", "Finalizar Pratos"),
                FoodSuggestionItem("Nozes & Amêndoas", "10g–15g (1 punhado leve)", "Magnésio, zinco e vitamina E", "Snacks / Frutas"),
                FoodSuggestionItem("Chia & Linhaça Moída", "1 colher sopa", "Ómega-3 vegetal e trânsito intestinal", "Iogurtes / Batidos")
            )
        ),
        FoodSuggestionGroup(
            id = "fg_hydration",
            title = "Hidratação, Batidos & Infusões",
            subtitle = "Estratégia diária para performance, foco e menos retenção.",
            items = listOf(
                FoodSuggestionItem("Água com Limão & Hortelã", "500ml ao acordar", "Ativa hidratação logo após o sono", "Ao Acordar"),
                FoodSuggestionItem("Chá Verde ou Café Simples", "1 chávena (sem açúcar)", "Aumenta estado de alerta pré-treino", "30 min Antes do Treino"),
                FoodSuggestionItem("Água de Coco Natural", "200ml–250ml", "Reposição natural de potássio e sódio leve", "Pós-Corrida / Calor"),
                FoodSuggestionItem("Infusão de Camomila / Cidreira", "1 chávena morna", "Ajuda o relaxamento antes de dormir", "30 min Antes de Deitar")
            )
        )
    )

    fun dailyPlanForGoal(goal: TrainingGoal): List<MealItem> = when (goal) {
        TrainingGoal.HYPERTROPHY, TrainingGoal.STRENGTH -> listOf(
            byId("rec_porridge"),
            byId("rec_fruit_preworkout"),
            byId("rec_beef_rice"),
            byId("rec_shake_choc_banana"),
            byId("m4")
        )
        TrainingGoal.FAT_LOSS -> listOf(
            byId("rec_eggs_spinach"),
            byId("rec_smoothie_green"),
            byId("m2"),
            byId("m3"),
            byId("rec_cod_veggies")
        )
        TrainingGoal.CONDITIONING -> listOf(
            byId("m1"),
            byId("rec_energy_balls"),
            byId("rec_turkey_wrap"),
            byId("rec_fruit_watermelon"),
            byId("m4")
        )
        TrainingGoal.MOBILITY -> listOf(
            byId("rec_chia_mango"),
            byId("rec_fruit_antioxidant"),
            byId("m2"),
            byId("rec_shake_berries"),
            byId("rec_tofu_wok")
        )
    }

    private fun byId(id: String): MealItem =
        allRecipes.firstOrNull { it.id == id } ?: allRecipes.first()
}
