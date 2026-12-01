package com.gabriel.benini.divideaiapp.feature.group.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource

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
        title = { Text(stringResource(R.string.ui_edit_group)) },
        text = {
            DivideAiTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.ui_group_name)
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    editing = false; onRename(name)
                }) { Text(stringResource(R.string.ui_save)) }
        },
        dismissButton = {
            TextButton(onClick = {
                editing = false
            }) { Text(stringResource(R.string.ui_cancel)) }
        }
    )
    if (deleting) DivideAiDialog(
        title = stringResource(R.string.ui_delete_group),
        message = stringResource(R.string.ui_this_action_cannot_be_undone_and_may_delete_associated_expenses_and_participants),
        confirmLabel = stringResource(R.string.ui_delete),
        onConfirm = { deleting = false; onDelete() },
        onDismiss = { deleting = false },
        isDestructive = true
    )
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DivideAiTopAppBar(
                title = stringResource(R.string.ui_group_details),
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
                            text = { Text(stringResource(R.string.ui_edit_group)) },
                            onClick = { menu = false; name = state.groupName; editing = true })
                        DropdownMenuItem(text = {
                            Text(
                                stringResource(R.string.ui_delete_group_alt),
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
                    stringResource(R.string.ui_loading_group)
                )

                error != null -> DivideAiErrorState(
                    title = stringResource(R.string.ui_could_not_load_group),
                    description = stringResource(error),
                    modifier = Modifier.align(Alignment.Center),
                    actionLabel = stringResource(R.string.ui_try_again), onAction = onRetry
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
                            stringResource(it),
                            color = MaterialTheme.colorScheme.error
                        ); TextButton(onClick = onRetry) { Text(stringResource(R.string.ui_refresh)) }
                    }
                    Text(state.groupName, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        pluralStringResource(
                            R.plurals.participants,
                            state.participantCount.toInt(),
                            state.participantCount
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DivideAiDashboard {
                        Column(
                            Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                        ) {
                            Text(
                                stringResource(R.string.ui_your_balance_in_this_group),
                                style = MaterialTheme.typography.titleMedium
                            )
                            DivideAiDashboardMoney(state.balanceInCents)
                            Text(
                                if (state.balanceInCents > 0) stringResource(R.string.ui_you_are_owed_money) else if (state.balanceInCents < 0) stringResource(
                                    R.string.ui_you_owe_money
                                ) else stringResource(R.string.ui_balanced)
                            )
                            HorizontalDivider()
                            Text(stringResource(R.string.ui_total_expenses))
                            DivideAiDashboardMoney(state.totalAmountInCents, false)
                        }
                    }
                    Text(
                        stringResource(R.string.ui_manage_group),
                        style = MaterialTheme.typography.titleLarge
                    )
                    DivideAiCard(modifier = Modifier.fillMaxWidth()) {
                        DivideAiListItem(
                            title = stringResource(R.string.ui_participants),
                            subtitle = pluralStringResource(
                                R.plurals.members,
                                state.participantCount.toInt(),
                                state.participantCount
                            ),
                            onClick = onNavigateToMembers
                        )
                        HorizontalDivider()
                        DivideAiListItem(
                            title = stringResource(R.string.ui_expenses),
                            subtitle = pluralStringResource(
                                R.plurals.expenses,
                                state.expenseCount.toInt(),
                                state.expenseCount
                            ),
                            onClick = onNavigateToExpenses
                        )
                        HorizontalDivider()
                        DivideAiListItem(
                            title = stringResource(R.string.ui_settle_up),
                            subtitle = stringResource(R.string.ui_calculate_transfers),
                            onClick = onNavigateToSettlement
                        )
                    }
                    DivideAiButton(
                        text = stringResource(R.string.ui_add_expense),
                        onClick = onNavigateToAddExpenses,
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
    GroupDetailsContract.State(isLoading = false, errorMessage = R.string.ui_check_your_connection)
)
