package com.gabriel.benini.divideaiapp.feature.expense.presentation.screen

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
    BackHandler(enabled = state.busy) { }
    Scaffold(topBar = {
        DivideAiTopAppBar(
            title = "Despesas",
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
            DivideAiButton("Adicionar despesa", onClick = onAdd, enabled = !state.busy)
            if (state.loaded && state.expenses.isEmpty()) DivideAiEmptyState(
                "Sem despesas",
                "Registre a primeira despesa."
            )
            var deleteId by remember { mutableStateOf<Long?>(null) }
            state.expenses.forEach { expense ->
                DivideAiCard {
                    DivideAiExpenseItem(
                        expense.description,
                        expense.paidByUserName,
                        expense.amountInCents,
                        onClick = { onEdit(expense.id) },
                        enabled = !state.busy
                    ); TextButton(
                    onClick = { deleteId = expense.id },
                    enabled = !state.busy
                ) { Text("Excluir") }
                }
            }
            deleteId?.let { id ->
                DivideAiDialog(
                    "Excluir despesa?",
                    "Esta ação não pode ser desfeita.",
                    "Excluir",
                    { deleteId = null; onEvent(Event.Delete(groupId, id)) },
                    { deleteId = null },
                    isDestructive = true
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewExpenses() {
    DivideAiAppTheme { ExpensesScreen(ExpensesContract.State(), {}, {}, {}) }
}
