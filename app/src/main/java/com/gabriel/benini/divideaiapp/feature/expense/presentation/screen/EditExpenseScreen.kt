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
import com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel.EditExpenseContract
import com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel.EditExpenseContract.Event

@Composable
fun EditExpenseScreen(
    state: EditExpenseContract.State,
    onEvent: (Event) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    id: Long = 0L
) {
    BackHandler(enabled = state.busy) { }
    Scaffold(topBar = {
        DivideAiTopAppBar(
            title = "Editar despesa",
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
            DivideAiTextField(
                state.description,
                { onEvent(Event.Description(it)) },
                "Descrição",
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.busy
            )
            DivideAiTextField(
                state.amount,
                { onEvent(Event.Amount(it)) },
                "Valor (R$)",
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            DivideAiDropdown(
                options = state.members,
                selectedOption = state.members.firstOrNull { it.userId == state.payer },
                onOptionSelected = { onEvent(Event.Payer(it.userId)) },
                optionLabel = { it.userName },
                label = "Pago por",
                enabled = !state.busy
            )
            DivideAiButton(
                "Salvar despesa",
                onClick = { onEvent(Event.Submit(id)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.loaded && !state.busy && !state.completed,
                isLoading = state.busy
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewEditExpense() {
    DivideAiAppTheme { EditExpenseScreen(EditExpenseContract.State(), {}, {}, {}) }
}
