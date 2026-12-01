package com.gabriel.benini.divideaiapp.feature.expense.presentation.screen

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gabriel.benini.divideaiapp.core.ui.components.*
import com.gabriel.benini.divideaiapp.core.ui.theme.*
import com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel.ExpensesContract
import com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel.ExpensesContract.Event

@Composable
fun ExpensesScreen(
    state: ExpensesContract.State,
    onEvent: (Event) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAdd: () -> Unit = {},
    onEdit: (Long) -> Unit = {},
    groupId: Long = 0L
) {
    val spacing = MaterialTheme.spacing

    var deleteId by rememberSaveable(groupId) {
        mutableStateOf<Long?>(null)
    }

    BackHandler(enabled = state.busy) {}

    Scaffold(
        topBar = {
            DivideAiTopAppBar(
                title = "Despesas",
                onNavigateBack = {
                    if (!state.busy) onBack()
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(
                spacing.large
            )
        ) {
            if (state.busy) {
                DivideAiLoading(
                    message = "Aguarde..."
                )
            }

            state.error?.let { error ->
                DivideAiErrorState(
                    title = "Algo deu errado",
                    description = error,
                    actionLabel = "Atualizar dados",
                    onAction = onRetry
                )
            }

            if (state.loaded) {
                val count = state.expenses.size

                DivideAiDashboard {
                    Text("Total de despesas")

                    DivideAiDashboardMoney(
                        state.expenses.sumOf {
                            it.amountInCents
                        }
                    )

                    Text(
                        text = if (count == 1) {
                            "1 despesa registrada"
                        } else {
                            "$count despesas registradas"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            DivideAiButton(
                text = "Adicionar despesa",
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.busy,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                }
            )

            Text(
                text = "Histórico de despesas",
                style = MaterialTheme.typography.titleLarge
            )

            if (state.loaded && state.expenses.isEmpty()) {
                DivideAiEmptyState(
                    "Sem despesas",
                    "Registre a primeira despesa."
                )
            }

            state.expenses
                .sortedByDescending { it.createdAt }
                .forEach { expense ->

                    key(expense.id) {
                        DivideAiCard(
                            modifier = Modifier.fillMaxWidth(),
                            variant = CardVariant.Outlined
                        ) {
                            DivideAiExpenseItem(
                                description = expense.description,
                                paidByUserName = expense.paidByUserName,
                                amountInCents = expense.amountInCents,
                                date = expense.createdAt.toLocalDate(),
                                onClick = {
                                    onEdit(expense.id)
                                },
                                enabled = !state.busy
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    horizontal = spacing.large
                                ),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = spacing.small,
                                        vertical = spacing.extraSmall
                                    ),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        onEdit(expense.id)
                                    },
                                    enabled = !state.busy
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(
                                            spacing.large
                                        )
                                    )

                                    Spacer(
                                        Modifier.width(spacing.small)
                                    )

                                    Text("Editar")
                                }

                                TextButton(
                                    onClick = {
                                        deleteId = expense.id
                                    },
                                    enabled = !state.busy,
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(
                                            spacing.large
                                        )
                                    )

                                    Spacer(
                                        Modifier.width(spacing.small)
                                    )

                                    Text("Excluir")
                                }
                            }
                        }
                    }
                }
        }
    }

    deleteId?.let { id ->
        DivideAiDialog(
            "Excluir despesa?",
            "Esta ação não pode ser desfeita.",
            "Excluir",
            {
                deleteId = null

                if (!state.busy) {
                    onEvent(Event.Delete(groupId, id))
                }
            },
            {
                deleteId = null
            },
            isDestructive = true
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewExpenses() {
    DivideAiAppTheme {
        ExpensesScreen(
            state = ExpensesContract.State(),
            onEvent = {},
            onBack = {},
            onRetry = {}
        )
    }
}