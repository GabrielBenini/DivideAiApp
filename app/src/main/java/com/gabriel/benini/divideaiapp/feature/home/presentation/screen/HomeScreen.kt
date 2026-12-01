package com.gabriel.benini.divideaiapp.feature.home.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gabriel.benini.divideaiapp.core.ui.components.*
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing
import com.gabriel.benini.divideaiapp.feature.home.presentation.viewmodel.HomeContract

@Composable
fun HomeScreen(
    state: HomeContract.State,
    onRetry: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCreateGroup: () -> Unit,
    onNavigateToGroupDetails: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DivideAiTopAppBar(
                title = stringResource(R.string.ui_divideai), actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        DivideAiAvatar(state.userName)
                    }
                })
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                DivideAiButton(
                    text = stringResource(R.string.ui_create_group),
                    onClick = onNavigateToCreateGroup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(spacing.large)
                )
            }
        }
    ) { padding ->
        when {
            state.isLoading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                DivideAiLoading(message = stringResource(R.string.ui_loading_your_groups))
            }

            state.errorMessage != null -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                DivideAiErrorState(
                    title = stringResource(R.string.ui_could_not_load_home),
                    description = stringResource(state.errorMessage),
                    actionLabel = stringResource(R.string.ui_try_again),
                    onAction = onRetry
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                        Text(
                            stringResource(R.string.greeting, state.userName),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            stringResource(R.string.ui_organize_your_shared_expenses),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item { HomeBalance(state) }
                item {
                    Row(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.ui_my_groups),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            pluralStringResource(
                                R.plurals.groups,
                                state.groups.size.toInt(),
                                state.groups.size
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                if (state.groups.isEmpty()) {
                    item {
                        DivideAiEmptyState(
                            title = stringResource(R.string.ui_no_groups_found),
                            description = stringResource(R.string.ui_create_a_group_to_get_started)
                        )
                    }
                }
                items(state.groups, key = { it.id }) { group ->
                    DivideAiCard(
                        modifier = Modifier.fillMaxWidth(),
                        variant = CardVariant.Outlined
                    ) {
                        DivideAiListItem(
                            title = group.name, subtitle = when {
                                group.balanceInCents > 0 -> stringResource(R.string.ui_to_receive); group.balanceInCents < 0 -> stringResource(
                                    R.string.ui_to_pay
                                ); else -> stringResource(R.string.ui_no_outstanding_balance)
                            },
                            leadingContent = { DivideAiAvatar(group.name) },
                            onClick = { onNavigateToGroupDetails(group.id) },
                            trailingContent = {
                                DivideAiMoneyText(
                                    group.balanceInCents,
                                    tone = tone(group.balanceInCents),
                                    size = MoneySize.Compact
                                )
                            })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBalance(state: HomeContract.State) {
    val spacing = MaterialTheme.spacing
    DivideAiDashboard {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            Text(
                stringResource(R.string.ui_your_overall_balance),
                style = MaterialTheme.typography.titleMedium
            )
            DivideAiDashboardMoney(state.totalBalance)
            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.ui_to_receive),
                        style = MaterialTheme.typography.labelMedium
                    )
                    DivideAiDashboardMoney(state.totalToReceive, false)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.ui_to_pay),
                        style = MaterialTheme.typography.labelMedium
                    )
                    DivideAiDashboardMoney(state.totalToPay, false)
                }
            }
        }
    }
}

private fun tone(amount: Long) = when {
    amount > 0 -> MoneyTone.Positive
    amount < 0 -> MoneyTone.Negative
    else -> MoneyTone.Neutral
}

@Composable
private fun HomePreviewContent(state: HomeContract.State) {
    DivideAiAppTheme { HomeScreen(state, {}, {}, {}, {}) }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomePreview() = HomePreviewContent(
    HomeContract.State(
        false, "Gabriel", listOf(
            HomeContract.GroupItem(1, "Praia com a galera", 15000),
            HomeContract.GroupItem(2, "Churrasco", -6450),
            HomeContract.GroupItem(3, "Viagem de férias", 10000)
        )
    )
)

@Preview(showBackground = true)
@Composable
private fun HomeEmptyPreview() = HomePreviewContent(HomeContract.State(false, "Gabriel"))

@Preview(showBackground = true)
@Composable
private fun HomeLoadingPreview() = HomePreviewContent(HomeContract.State())

@Preview(showBackground = true)
@Composable
private fun HomeErrorPreview() =
    HomePreviewContent(HomeContract.State(false, errorMessage = R.string.ui_check_your_connection))
