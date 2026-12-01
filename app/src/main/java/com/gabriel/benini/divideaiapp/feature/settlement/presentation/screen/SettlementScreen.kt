package com.gabriel.benini.divideaiapp.feature.settlement.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import android.content.res.Configuration
import com.gabriel.benini.divideaiapp.core.ui.components.*
import com.gabriel.benini.divideaiapp.core.ui.theme.*
import com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel.SettlementContract
import com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel.SettlementContract.Event

@Composable
fun SettlementScreen(
    state: SettlementContract.State,
    onEvent: (Event) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    BackHandler(enabled = state.busy) { }
    Scaffold(topBar = {
        DivideAiTopAppBar(
            title = "Fechar conta",
            onNavigateBack = { if (!state.busy) onBack() })
    }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
        ) {
            if (state.busy) DivideAiLoading(message = "Aguarde...")
            state.error?.let {
                DivideAiErrorState(
                    title = "Algo deu errado",
                    description = it,
                    actionLabel = "Atualizar dados",
                    onAction = onRetry
                )
            }
            state.settlement?.let { result ->
                val context = androidx.compose.ui.platform.LocalContext.current
                val shareText = buildString {
                    appendLine("DivideAí · ${result.groupName}")
                    appendLine("Total: ${divideAiCurrency(result.totalAmountInCents)}")
                    result.transfers.forEach {
                        appendLine(
                            "${it.fromUserName} paga ${
                                divideAiCurrency(
                                    it.amountInCents
                                )
                            } a ${it.toUserName}"
                        )
                    }
                    append("Sugestões de acerto; nenhum pagamento realizado.")
                }
                Text("Vamos acertar as contas!", style = MaterialTheme.typography.headlineMedium)
                Text(result.groupName, style = MaterialTheme.typography.bodyLarge)
                DivideAiDashboard {
                    Text("Total compartilhado")
                    DivideAiDashboardMoney(result.totalAmountInCents)
                    HorizontalDivider()
                    Text("${result.participants.size} participantes · ${result.transfers.size} transferências sugeridas")
                }
                Text("Quem paga para quem?", style = MaterialTheme.typography.titleLarge)
                if (result.transfers.isEmpty()) DivideAiEmptyState(
                    "Tudo em dia!",
                    "Não há transferências necessárias."
                )
                result.transfers.forEach { transfer ->
                    DivideAiCard(
                        modifier = Modifier.fillMaxWidth(),
                        variant = CardVariant.Outlined
                    ) {
                        Column(
                            Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                DivideAiAvatar(transfer.fromUserName)
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = MaterialTheme.spacing.small)
                                ) {
                                    Text(transfer.fromUserName); Text(
                                    "Paga",
                                    color = MaterialTheme.colorScheme.error
                                )
                                }
                            }
                            Text(
                                "↓  ${divideAiCurrency(transfer.amountInCents)}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                DivideAiAvatar(transfer.toUserName)
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = MaterialTheme.spacing.small)
                                ) {
                                    Text(transfer.toUserName); Text(
                                    "Recebe",
                                    color = MaterialTheme.colorScheme.primary
                                )
                                }
                            }
                            HorizontalDivider()
                            TextButton(onClick = {
                                val clipboard =
                                    context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(
                                    android.content.ClipData.newPlainText(
                                        "DivideAí",
                                        "${transfer.fromUserName} paga ${divideAiCurrency(transfer.amountInCents)} a ${transfer.toUserName}"
                                    )
                                )
                            }) { Text("Copiar transferência") }
                        }
                    }
                }
                Text("Resumo dos participantes", style = MaterialTheme.typography.titleLarge)
                result.participants.forEach { participant ->
                    DivideAiCard(
                        modifier = Modifier.fillMaxWidth(),
                        variant = CardVariant.Outlined
                    ) {
                        Column(
                            Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                        ) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                DivideAiAvatar(participant.userName)
                                Text(
                                    participant.userName,
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = MaterialTheme.spacing.small),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            DivideAiMoneyText(
                                participant.balanceInCents, tone = when {
                                    participant.balanceInCents > 0 -> MoneyTone.Positive; participant.balanceInCents < 0 -> MoneyTone.Negative; else -> MoneyTone.Neutral
                                }
                            )
                            Text(if (participant.balanceInCents > 0) "Tem a receber" else if (participant.balanceInCents < 0) "Tem a pagar" else "Saldo equilibrado")
                            HorizontalDivider()
                            Text("Total pago: ${divideAiCurrency(participant.totalPaidInCents)}")
                            Text("Parte individual: ${divideAiCurrency(participant.shareAmountInCents)}")
                        }
                    }
                }
                DivideAiInfoCard("As transferências são sugestões de acerto. Nenhum pagamento é realizado pelo aplicativo.")
                DivideAiButton("Compartilhar resumo", onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"; putExtra(
                        android.content.Intent.EXTRA_TEXT,
                        shareText
                    )
                    }
                    context.startActivity(
                        android.content.Intent.createChooser(
                            intent,
                            "Compartilhar resumo"
                        )
                    )
                }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewSettlement() {
    DivideAiAppTheme { SettlementScreen(SettlementContract.State(), {}, {}, {}) }
}
