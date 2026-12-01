package com.gabriel.benini.divideaiapp.feature.expense.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource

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
            title = stringResource(R.string.ui_edit_expense),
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
            if (state.busy) DivideAiLoading(message = stringResource(R.string.ui_please_wait))
            state.error?.let {
                DivideAiErrorState(
                    title = stringResource(R.string.ui_something_went_wrong),
                    description = stringResource(it),
                    actionLabel = stringResource(R.string.ui_refresh_data),
                    onAction = onRetry
                )
            }
            DivideAiExpenseForm(
                state.description,
                state.amount,
                state.members,
                state.payer,
                enabled = state.loaded && !state.busy,
                canSave = state.loaded && !state.busy && !state.completed,
                busy = state.busy,
                editing = true,
                onDescription = { onEvent(Event.Description(it)) },
                onAmount = { onEvent(Event.Amount(it)) },
                onPayer = { onEvent(Event.Payer(it)) },
                onSave = { onEvent(Event.Submit(id)) })
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewEditExpense() {
    DivideAiAppTheme { EditExpenseScreen(EditExpenseContract.State(), {}, {}, {}) }
}
