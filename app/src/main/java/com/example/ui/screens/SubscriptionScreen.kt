package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AccountType
import com.example.data.PaywallMode
import com.example.data.SubscriptionStatus
import com.example.data.SubscriptionTier
import com.example.i18n.Strings
import com.example.ui.AppScreen
import com.example.ui.LeanCoachViewModel
import com.example.ui.components.MinimalPill
import com.example.util.MediaAndHealthHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(viewModel: LeanCoachViewModel) {
    val context = LocalContext.current
    val subscriptionTier by viewModel.subscriptionTier.collectAsState()
    val subscriptionStatus by viewModel.subscriptionStatus.collectAsState()
    val paywallMode by viewModel.paywallMode.collectAsState()
    val trialDays by viewModel.trialDaysRemaining.collectAsState()
    val onboarding by viewModel.onboardingState.collectAsState()
    val stripeState by viewModel.stripeUiState.collectAsState()
    val isSystemAdmin by viewModel.isSystemAdmin.collectAsState()
    val language by viewModel.language.collectAsState()
    val strings = remember(language) { Strings.forLanguage(language) }

    val canSeeTrainerPlan = isSystemAdmin ||
        onboarding.accountType == AccountType.TRAINER ||
        onboarding.accountType == AccountType.ADMIN
    val isSubscribed = subscriptionTier != SubscriptionTier.FREE
    var annualBilling by remember { mutableStateOf(true) }
    var selectedPlan by remember(canSeeTrainerPlan, onboarding.accountType) {
        mutableStateOf(if (onboarding.accountType == AccountType.TRAINER && canSeeTrainerPlan) "trainer" else "pro")
    }
    val effectivePlan = if (canSeeTrainerPlan) selectedPlan else "pro"

    LaunchedEffect(stripeState.launchUrl) {
        val url = stripeState.launchUrl ?: return@LaunchedEffect
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
        viewModel.consumeStripeLaunchUrl()
    }

    BackHandler {
        if (paywallMode == PaywallMode.ENTRY_DAY0) viewModel.continueWithLimitedAccess()
        else viewModel.navigateTo(AppScreen.DASHBOARD)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (paywallMode) {
                            PaywallMode.ENTRY_DAY0 -> "Oferta de Teste"
                            PaywallMode.DAY6_LOSS_AVERSION -> "Mantém o teu ritmo"
                            PaywallMode.EXPIRED_LOCK -> "Teste concluído"
                            PaywallMode.WINBACK_50 -> "Oferta de regresso"
                            PaywallMode.MANAGE -> strings.securePayment
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (paywallMode != PaywallMode.ENTRY_DAY0) {
                        IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backBtn)
                        }
                    }
                },
                actions = {
                    if (paywallMode == PaywallMode.ENTRY_DAY0 && !isSubscribed) {
                        TextButton(
                            onClick = { viewModel.continueWithLimitedAccess() },
                            modifier = Modifier.testTag("continue_limited_access_button")
                        ) {
                            Text(
                                text = "Acesso limitado",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (paywallMode == PaywallMode.WINBACK_50) {
                    MinimalPill(
                        text = "-50% no 1.º mês",
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White
                    )
                }
                Text(
                    text = when (paywallMode) {
                        PaywallMode.ENTRY_DAY0 -> "O seu plano personalizado de ${onboarding.trainingGoal.labelPt} está pronto!"
                        PaywallMode.DAY6_LOSS_AVERSION -> "Não perca o ritmo que você construiu esta semana!"
                        PaywallMode.EXPIRED_LOCK -> "O seu teste de 7 dias terminou, mas o seu progresso está salvo."
                        PaywallMode.WINBACK_50 -> "Última chance: retome os treinos com 50% de desconto."
                        PaywallMode.MANAGE -> if (isSubscribed) "Assinatura ativa" else "Escolhe o teu plano Pro"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when (paywallMode) {
                        PaywallMode.EXPIRED_LOCK -> "Ative o Plano Pro para destravar a sua ficha de hoje, gráficos e modo offline."
                        else -> "Checkout seguro com encriptação. Cancele quando quiser."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (paywallMode == PaywallMode.ENTRY_DAY0 || (!isSubscribed && subscriptionStatus == SubscriptionStatus.TRIAL_ACTIVE)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        TimelineStep(
                            icon = Icons.Default.CheckCircle,
                            title = if (paywallMode == PaywallMode.ENTRY_DAY0) "Hoje: Acesso total libertado" else "Teste grátis ativo ($trialDays dias restantes)",
                            subtitle = if (paywallMode == PaywallMode.ENTRY_DAY0) "$0.00 USD • Treinos, gráficos e modo offline." else "Podes pagar já para ativar a assinatura ou aguardar o fim dos 7 dias.",
                            highlight = true
                        )
                        TimelineStep(
                            icon = Icons.Default.NotificationsActive,
                            title = "Dia 5: Enviamos um lembrete",
                            subtitle = "Aviso transparente 48h antes do fim do teste grátis.",
                            highlight = false
                        )
                        TimelineStep(
                            icon = Icons.Default.Star,
                            title = "Dia 7: Início da assinatura",
                            subtitle = "Cobrança só após o teste, a menos que escolhas pagar já.",
                            highlight = false
                        )
                    }
                }
            }

            if (paywallMode == PaywallMode.DAY6_LOSS_AVERSION || paywallMode == PaywallMode.EXPIRED_LOCK) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (paywallMode == PaywallMode.EXPIRED_LOCK) "Recursos bloqueados no plano limitado:" else "O que será bloqueado amanhã:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        LockedItemRow("Acesso ao seu plano completo de 12 semanas")
                        LockedItemRow("Histórico de cargas e gráficos de evolução")
                        LockedItemRow("Modo Offline no ginásio e anamnese")
                    }
                }
            }

            if (stripeState.statusMessage != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stripeState.statusMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (stripeState.pendingSessionId != null) {
                            OutlinedButton(
                                onClick = { viewModel.verifyPendingStripeSession() },
                                enabled = !stripeState.isLoading,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("verify_stripe_session_button")
                            ) {
                                Text("Já paguei — Verificar agora", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (isSubscribed) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Plano ativo: ${if (subscriptionTier == SubscriptionTier.TRAINER) strings.planTrainer else strings.planPro}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Assinatura recorrente ativa. Tens acesso total.", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(
                            onClick = { viewModel.cancelSubscription() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("cancel_subscription_button")
                        ) {
                            Text(strings.cancelRecurring, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { annualBilling = true },
                        shape = RoundedCornerShape(12.dp),
                        color = if (annualBilling) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (annualBilling) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                            Text(
                                text = "Anual (-40%)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (annualBilling) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        onClick = { annualBilling = false },
                        shape = RoundedCornerShape(12.dp),
                        color = if (!annualBilling) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (!annualBilling) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                            Text(
                                text = if (paywallMode == PaywallMode.WINBACK_50) "1.º mês (-50%)" else "Mensal",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (!annualBilling) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                val proPrice = when {
                    paywallMode == PaywallMode.WINBACK_50 && !annualBilling -> "$8.99"
                    annualBilling -> "$129.00"
                    else -> "$17.99"
                }

                PlanCard(
                    title = "Kukina Gym ${strings.planPro}",
                    price = proPrice,
                    period = if (annualBilling) "/ano (USD)" else "/mês (USD)",
                    badge = if (annualBilling) "Economize 40%" else "Flexível",
                    selected = effectivePlan == "pro",
                    features = listOf(
                        "Treinos adaptativos e periodização 12 semanas",
                        "Gráficos de volume, PRs e macros/água",
                        "Modo offline completo no ginásio"
                    ),
                    onClick = { selectedPlan = "pro" }
                )

                if (canSeeTrainerPlan) {
                    PlanCard(
                        title = strings.planTrainer,
                        price = "$39.99",
                        period = "/mês (USD)",
                        badge = "Profissional",
                        selected = effectivePlan == "trainer",
                        features = listOf(
                            "Gestão completa de alunos com códigos",
                            "Construtor de fichas, templates e anamnese",
                            "Notificações em tempo real e financeiro"
                        ),
                        onClick = { selectedPlan = "trainer" }
                    )
                }

                val selectedPriceLabel = if (effectivePlan == "trainer") "$39.99 USD/mês" else "$proPrice USD"

                if (paywallMode == PaywallMode.ENTRY_DAY0) {
                    Button(
                        onClick = { viewModel.startSevenDayTrial(annualBilling) },
                        enabled = !stripeState.isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_trial_button")
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Começar meus 7 dias grátis", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.initiateStripeCheckout(effectivePlan, annualBilling) },
                        enabled = !stripeState.isLoading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("secure_checkout_button")
                    ) {
                        if (stripeState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("A gerar link da Stripe...", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pagar e assinar agora • $selectedPriceLabel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = "Podes iniciar os 7 dias grátis ou pagar já via Stripe. Continua com acesso limitado no topo do ecrã se preferires.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Button(
                        onClick = { viewModel.initiateStripeCheckout(effectivePlan, annualBilling) },
                        enabled = !stripeState.isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("secure_checkout_button")
                    ) {
                        if (stripeState.isLoading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("A gerar link da Stripe...", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            val ctaLabel = when (paywallMode) {
                                PaywallMode.DAY6_LOSS_AVERSION -> "Pagar e manter meu acesso • $selectedPriceLabel"
                                PaywallMode.WINBACK_50 -> "Ativar oferta de 50% OFF • $selectedPriceLabel"
                                else -> "Pagar agora com Stripe • $selectedPriceLabel"
                            }
                            Text(ctaLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { MediaAndHealthHelper.openPlayStoreSubscriptions(context) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("manage_play_subscriptions_button")
            ) {
                Text("Gerir ou Cancelar Assinatura (Play Store)", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TimelineStep(icon: ImageVector, title: String, subtitle: String, highlight: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (highlight) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LockedItemRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PlanCard(
    title: String, price: String, period: String, badge: String,
    selected: Boolean, features: List<String>, onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                MinimalPill(
                    text = badge,
                    containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(price, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(period, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp, start = 2.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            features.forEach { feat ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(feat, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
