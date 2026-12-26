package com.example.data

object LeanCoachSeeds {
    fun defaultMeals(): List<MealItem> = listOf(
        MealItem("m1", "Pequeno-Almoço", "Panqueca de Aveia & Banana", 320, 20, 42, 8, 7, listOf("1 ovo", "30g aveia", "1/2 banana", "Canela"), "Esmaga a banana, mistura com ovo e aveia e cozinha 2 min de cada lado."),
        MealItem("m2", "Almoço", "Bowl de Frango, Quinoa & Abacate", 480, 40, 44, 14, 15, listOf("150g peito de frango", "80g quinoa cozida", "1/4 abacate", "Brócolos"), "Grelha o frango com limão e ervas. Junta quinoa, brócolos e azeite."),
        MealItem("m3", "Snack", "Iogurte Grego com Frutos Vermelhos", 210, 18, 18, 6, 2, listOf("150g iogurte grego ligeiro", "5 morangos", "10g nozes"), "Mistura tudo numa taça e serve fresco."),
        MealItem("m4", "Jantar", "Salmão ao Forno com Espinafres", 430, 35, 16, 24, 15, listOf("150g salmão", "200g espinafres", "Alho e limão"), "Asse o salmão 12 min a 180°C e salteie os espinafres em alho.")
    )

    fun defaultClients(): List<ClientProfile> = listOf(
        ClientProfile(
            id = "1", name = "Ana Silva", studentCode = "ALU-8412", goal = "Perda de Peso / Definição",
            currentWeight = 68.5f, targetWeight = 62f, adherencePercent = 92, streakDays = 14,
            planType = "Pro ($17.99)", lastCheckInDate = "Hoje",
            trainerNotes = "Excelente consistência nos agachamentos.",
            paymentStatus = PaymentStatus.PAID, daysSinceLastWorkout = 0, planExpiresLabel = "24 Jan 2027", monthlyFeeUsd = 49.0
        ),
        ClientProfile(
            id = "2", name = "Carlos Mendes", studentCode = "ALU-3921", goal = "Hipertrofia",
            currentWeight = 78.0f, targetWeight = 84f, adherencePercent = 76, streakDays = 2,
            planType = "Pro ($17.99)", lastCheckInDate = "Há 4 dias",
            trainerNotes = "Verificar execução no supino e mobilidade do ombro.",
            paymentStatus = PaymentStatus.PENDING, daysSinceLastWorkout = 4, planExpiresLabel = "28 Dez 2026", monthlyFeeUsd = 39.99
        ),
        ClientProfile(
            id = "3", name = "Beatriz Costa", studentCode = "ALU-5520", goal = "Condicionamento",
            currentWeight = 61.2f, targetWeight = 59f, adherencePercent = 64, streakDays = 0,
            planType = "Treinador ($39.99)", lastCheckInDate = "Há 6 dias",
            trainerNotes = "Enviar lembrete de reativação e rever mensalidade.",
            paymentStatus = PaymentStatus.OVERDUE, daysSinceLastWorkout = 6, planExpiresLabel = "20 Dez 2026", monthlyFeeUsd = 39.99
        )
    )

    fun defaultBilling(): List<BillingTransaction> = listOf(
        BillingTransaction("tx_1", "Ana Silva", "Pro Mensal", 17.99, "24 Dez 2026", "Pago"),
        BillingTransaction("tx_2", "Carlos Mendes", "Pro Mensal", 17.99, "23 Dez 2026", "Pendente"),
        BillingTransaction("tx_3", "Beatriz Costa", "Personal Trainer", 39.99, "20 Dez 2026", "Atrasado")
    )

    fun defaultTrainers(): List<TrainerAccountSummary> = listOf(
        TrainerAccountSummary("pt_1", "Miguel Sousa", "PT-9034", 18, "Pro (até 50 alunos)", "CREF-04912", TrainerAccountStatus.ACTIVE),
        TrainerAccountSummary("pt_2", "Inês Ferreira", "PT-3318", 3, "Grátis (até 3 alunos)", "CREF-08231", TrainerAccountStatus.PENDING),
        TrainerAccountSummary("pt_3", "Bruno Tavares", "PT-7740", 42, "Studio (Ilimitado)", "CREF-02109", TrainerAccountStatus.ACTIVE)
    )

    fun defaultOfficialPrograms(): List<OfficialProgram> = listOf(
        OfficialProgram("off_1", "Secar em 8 Semanas", "Perda de Peso / Definição", 8, 4),
        OfficialProgram("off_2", "Hipertrofia ABC", "Hipertrofia", 12, 3),
        OfficialProgram("off_3", "Força & Base Total", "Força Pura", 10, 4)
    )

    fun defaultReminders(): List<ReminderItem> = listOf(
        ReminderItem("workout", "Treino do dia", "07:30", true),
        ReminderItem("water", "Beber água", "10:30", true),
        ReminderItem("meal", "Jantar equilibrado", "19:30", false)
    )

    fun buildWhatsAppInviteText(trainerName: String, trainerCode: String): String {
        val label = trainerName.ifBlank { "o teu Personal Trainer" }
        return "Olá! Convido-te a treinar comigo no Kukina Gym. Usa o meu código $trainerCode ao criar conta para ligarmos o teu plano e acompanhamento: https://kukinagym.app/convite/$trainerCode (por $label)"
    }
}
