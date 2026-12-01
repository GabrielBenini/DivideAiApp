package com.gabriel.benini.divideaiapp.feature.group.presentation.screen

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.activity.compose.BackHandler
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
    modifier: Modifier = Modifier,
    onRename: (String) -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var menu by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    BackHandler(enabled = state.busy) {}
    if (editing) AlertDialog(
        onDismissRequest = { editing = false },
        title = { Text("Editar grupo") },
        text = {
            DivideAiTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nome do grupo"
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { editing = false; onRename(name) }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancelar") } }
    )
    if (deleting) DivideAiDialog(
        title = "Excluir grupo?",
        message = "Esta ação é irreversível e pode excluir as despesas e participantes associados.",
        confirmLabel = "Excluir",
        onConfirm = { deleting = false; onDelete() },
        onDismiss = { deleting = false },
        isDestructive = true
    )
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DivideAiTopAppBar(
                title = "Detalhes do grupo",
                onNavigateBack = { if (!state.busy) onNavigateBack() }, actions = {
                    Box {
                        TextButton(
                            onClick = { menu = true },
                            enabled = !state.busy && !state.isLoading && state.errorMessage == null
                        ) {
                            Text(
                                "⋮",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }; DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text("Editar grupo") },
                            onClick = { menu = false; name = state.groupName; editing = true })
                        DropdownMenuItem(text = {
                            Text(
                                "Excluir grupo",
                                color = MaterialTheme.colorScheme.error
                            )
                        }, onClick = { menu = false; deleting = true })
                    }
                    }
                })
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val error = state.errorMessage
            when {
                state.isLoading || state.busy -> DivideAiLoading(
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
                    state.mutationError?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.error
                        ); TextButton(onClick = onRetry) { Text("Atualizar") }
                    }
                    Text(state.groupName, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "${state.participantCount} ${if (state.participantCount == 1) "participante" else "participantes"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DivideAiDashboard {
                        Column(
                            Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                        ) {
                            Text(
                                "Seu saldo neste grupo",
                                style = MaterialTheme.typography.titleMedium
                            )
                            DivideAiDashboardMoney(state.balanceInCents)
                            Text(if (state.balanceInCents > 0) "Você tem a receber" else if (state.balanceInCents < 0) "Você tem a pagar" else "Saldo equilibrado")
                            HorizontalDivider()
                            Text("Total de despesas")
                            DivideAiDashboardMoney(state.totalAmountInCents, false)
                        }
                    }
                    Text("Gerenciar grupo", style = MaterialTheme.typography.titleLarge)
                    DivideAiCard(modifier = Modifier.fillMaxWidth()) {
                        DivideAiListItem(
                            title = "Participantes",
                            subtitle = "${state.participantCount} ${if (state.participantCount == 1) "membro" else "membros"}",
                            onClick = onNavigateToMembers
                        )
                        HorizontalDivider()
                        DivideAiListItem(
                            title = "Despesas",
                            subtitle = "${state.expenseCount} ${if (state.expenseCount.toLong() == 1L) "despesa" else "despesas"}",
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
