package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Política de Privacidade", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Dados que recolhemos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Nome, e-mail da conta, medidas corporais, histórico de treinos, respostas do questionário PAR-Q e fotos de evolução escolhidas por ti.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("2. Como protegemos as fotos e dados de saúde", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "As fotos de evolução (Antes/Depois) e a foto de perfil ficam guardadas exclusivamente na pasta privada do aplicativo no teu dispositivo, sem acesso público. Podes revogar a partilha com o Personal Trainer a qualquer momento nas definições do perfil.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("3. Google Health Connect", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "A ligação ao Google Health Connect é totalmente opcional e usada apenas com a tua autorização para acompanhar passos, calorias gastas e peso.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("4. Exclusão definitiva", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Podes apagar a tua conta, todas as fotos, histórico de treinos e registos de saúde diretamente em Perfil → Eliminar Conta.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fechar") }
        }
    )
}

@Composable
fun TermsOfUseDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Termos de Uso", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Responsabilidade Física", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Os treinos e orientações oferecidos pelo Kukina Gym têm carácter informativo e de acompanhamento físico. Caso tenhas respondido \"Sim\" a alguma pergunta do questionário PAR-Q, consulta um médico antes de iniciar exercícios intensos.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("2. Conta e Segurança", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "O acesso completo requer uma conta ativa. Cada utilizador é responsável por manter os seus dados de início de sessão seguros.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("3. Assinaturas e Cancelamento", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Os planos pagos podem ser geridos ou cancelados a qualquer momento através da área de assinaturas da Google Play Store ou dentro do próprio app.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fechar") }
        }
    )
}
