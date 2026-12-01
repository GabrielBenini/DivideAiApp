package com.gabriel.benini.divideaiapp.feature.home.presentation.screen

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
                title = "DivideAí", actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Meu perfil")
                    }
                })
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                DivideAiButton(
                    text = "Criar grupo", onClick = onNavigateToCreateGroup,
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
                DivideAiLoading(message = "Carregando seus grupos...")
            }

            state.errorMessage != null -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                DivideAiErrorState(
                    title = "Não foi possível carregar a Home", description = state.errorMessage,
                    actionLabel = "Tentar novamente", onAction = onRetry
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
                            "Olá, ${state.userName}!",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            "Organize suas despesas compartilhadas.",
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
                        Text("Meus grupos", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${state.groups.size} grupo(s)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                if (state.groups.isEmpty()) {
                    item {
                        DivideAiEmptyState(
                            title = "Nenhum grupo encontrado",
                            description = "Crie um grupo para começar."
                        )
                    }
                }
                items(state.groups, key = { it.id }) { group ->
                    DivideAiCard(
                        modifier = Modifier.fillMaxWidth(),
                        variant = CardVariant.Outlined
                    ) {
                        DivideAiListItem(
                            title = group.name, subtitle = "Ver detalhes",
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
    DivideAiCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Filled) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            Text("Seu saldo geral", style = MaterialTheme.typography.titleMedium)
            DivideAiMoneyText(
                state.totalBalance,
                tone = tone(state.totalBalance),
                size = MoneySize.Large
            )
            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                Column(Modifier.weight(1f)) {
                    Text("A receber", style = MaterialTheme.typography.labelMedium)
                    DivideAiMoneyText(
                        state.totalToReceive,
                        tone = MoneyTone.Positive,
                        size = MoneySize.Compact
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text("A pagar", style = MaterialTheme.typography.labelMedium)
                    DivideAiMoneyText(
                        state.totalToPay,
                        tone = MoneyTone.Negative,
                        size = MoneySize.Compact
                    )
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
    HomePreviewContent(HomeContract.State(false, errorMessage = "Verifique sua conexão."))
