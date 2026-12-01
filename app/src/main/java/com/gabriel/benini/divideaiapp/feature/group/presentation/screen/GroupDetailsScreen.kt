package com.gabriel.benini.divideaiapp.feature.group.presentation.screen

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gabriel.benini.divideaiapp.core.ui.components.*
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.GroupDetailsContract

@Composable
fun GroupDetailsScreen(
    state: GroupDetailsContract.State,
    onRetry: () -> Unit,
    onNavigateToMembers: () -> Unit,
    onNavigateToExpenses: () -> Unit,
    onNavigateToAddExpenses: () -> Unit,
    onNavigateToSettlement: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DivideAiTopAppBar(title = "Detalhes do grupo", onNavigateBack = onNavigateBack) }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val error = state.errorMessage
            when {
                state.isLoading -> DivideAiLoading(
                    Modifier.align(Alignment.Center),
                    "Carregando grupo..."
                )

                error != null -> DivideAiErrorState(
                    title = "Não foi possível carregar o grupo",
                    description = error,
                    modifier = Modifier.align(Alignment.Center),
                    actionLabel = "Tentar novamente", onAction = onRetry
                )

                else -> Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(MaterialTheme.spacing.large),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                ) {
                    Text(state.groupName, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "${state.participantCount} participante(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DivideAiCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                        ) {
                            Text("Total de despesas", style = MaterialTheme.typography.titleMedium)
                            DivideAiMoneyText(state.totalAmountInCents, size = MoneySize.Large)
                        }
                    }
                    DivideAiBalanceCard(state.balanceInCents)
                    Text("Gerenciar grupo", style = MaterialTheme.typography.titleLarge)
                    DivideAiCard(modifier = Modifier.fillMaxWidth()) {
                        DivideAiListItem(
                            title = "Participantes",
                            subtitle = "${state.participantCount} membro(s)",
                            onClick = onNavigateToMembers
                        )
                        HorizontalDivider()
                        DivideAiListItem(
                            title = "Despesas",
                            subtitle = "${state.expenseCount} despesa(s)",
                            onClick = onNavigateToExpenses
                        )
                        HorizontalDivider()
                        DivideAiListItem(
                            title = "Fechar conta",
                            subtitle = "Calcular transferências",
                            onClick = onNavigateToSettlement
                        )
                    }
                    DivideAiButton(
                        text = "Adicionar despesa", onClick = onNavigateToAddExpenses,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupDetailsPreviewContent(state: GroupDetailsContract.State) {
    DivideAiAppTheme {
        GroupDetailsScreen(state, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupDetailsPreview() = GroupDetailsPreviewContent(
    GroupDetailsContract.State(
        isLoading = false, groupName = "Praia com a galera",
        participantCount = 4, expenseCount = 8, totalAmountInCents = 124000, balanceInCents = 15000
    )
)

@Preview(showBackground = true)
@Composable
private fun GroupDetailsLoadingPreview() = GroupDetailsPreviewContent(GroupDetailsContract.State())

@Preview(showBackground = true)
@Composable
private fun GroupDetailsErrorPreview() = GroupDetailsPreviewContent(
    GroupDetailsContract.State(isLoading = false, errorMessage = "Verifique sua conexão.")
)
