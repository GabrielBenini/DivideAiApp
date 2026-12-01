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
                Text(result.groupName, style = MaterialTheme.typography.headlineSmall)
                Text("Total de despesas"); DivideAiMoneyText(result.totalAmountInCents)
                Text("Saldos dos participantes", style = MaterialTheme.typography.titleLarge)
                result.participants.forEach { participant ->
                    DivideAiListItem(
                        title = participant.userName,
                        trailingContent = {
                            DivideAiMoneyText(
                                participant.balanceInCents,
                                tone = if (participant.balanceInCents > 0) MoneyTone.Positive else if (participant.balanceInCents < 0) MoneyTone.Negative else MoneyTone.Neutral
                            )
                        })
                }
                Text("Transferências sugeridas", style = MaterialTheme.typography.titleLarge)
                if (result.transfers.isEmpty()) DivideAiEmptyState(
                    "Tudo acertado",
                    "Não há transferências necessárias."
                )
                result.transfers.forEach { transfer ->
                    DivideAiCard {
                        Column(
                            Modifier.padding(
                                MaterialTheme.spacing.large
                            )
                        ) {
                            Text("${transfer.fromUserName} → ${transfer.toUserName}"); DivideAiMoneyText(
                            transfer.amountInCents
                        )
                        }
                    }
                }
                Text("As transferências são apenas sugestões. Nenhum pagamento é realizado pelo aplicativo.")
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
