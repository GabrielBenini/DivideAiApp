package com.gabriel.benini.divideaiapp.feature.expense.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource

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
                title = stringResource(R.string.ui_expenses),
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
                    message = stringResource(R.string.ui_please_wait)
                )
            }

            state.error?.let { error ->
                DivideAiErrorState(
                    title = stringResource(R.string.ui_something_went_wrong),
                    description = stringResource(error),
                    actionLabel = stringResource(R.string.ui_refresh_data),
                    onAction = onRetry
                )
            }

            if (state.loaded) {
                val count = state.expenses.size

                DivideAiDashboard {
                    Text(stringResource(R.string.ui_total_expenses))

                    DivideAiDashboardMoney(
                        state.expenses.sumOf {
                            it.amountInCents
                        }
                    )

                    Text(
                        text = pluralStringResource(
                            R.plurals.registered_expenses,
                            count.toInt(),
                            count
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            DivideAiButton(
                text = stringResource(R.string.ui_add_expense),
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
                text = stringResource(R.string.ui_expense_history),
                style = MaterialTheme.typography.titleLarge
            )

            if (state.loaded && state.expenses.isEmpty()) {
                DivideAiEmptyState(
                    stringResource(R.string.ui_no_expenses),
                    stringResource(R.string.ui_record_your_first_expense)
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

                                    Text(stringResource(R.string.ui_edit))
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

                                    Text(stringResource(R.string.ui_delete))
                                }
                            }
                        }
                    }
                }
        }
    }

    deleteId?.let { id ->
        DivideAiDialog(
            stringResource(R.string.ui_delete_expense),
            stringResource(R.string.ui_this_action_cannot_be_undone),
            stringResource(R.string.ui_delete),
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