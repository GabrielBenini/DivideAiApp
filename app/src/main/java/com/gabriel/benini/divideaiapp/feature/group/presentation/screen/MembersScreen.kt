package com.gabriel.benini.divideaiapp.feature.group.presentation.screen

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
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.MembersContract
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.MembersContract.Event

@Composable
fun MembersScreen(
    state: MembersContract.State,
    onEvent: (Event) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    groupId: Long = 0L,
    userId: Long? = null
) {
    BackHandler(enabled = state.busy) { }
    Scaffold(topBar = {
        DivideAiTopAppBar(
            title = "Participantes",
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
            val available = state.users.filter { u -> state.members.none { it.userId == u.id } }
            DivideAiDashboard {
                Text("Pessoas do grupo")

                val count = state.members.size

                Text(
                    text = if (count == 1) {
                        "1 participante"
                    } else {
                        "$count participantes"
                    },
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            var query by remember { mutableStateOf("") }
            DivideAiTextField(
                query,
                { query = it },
                "Buscar usuário",
                modifier = Modifier.fillMaxWidth()
            )
            DivideAiDropdown(
                options = available.filter {
                    it.name.contains(
                        query,
                        ignoreCase = true
                    ) || it.id.toString() == query
                },
                selectedOption = available.firstOrNull { it.id == state.selected },
                onOptionSelected = { onEvent(Event.Select(it.id)) },
                optionLabel = { it.name },
                label = "Adicionar participante",
                enabled = !state.busy
            )
            DivideAiButton(
                "Adicionar",
                onClick = { onEvent(Event.Add(groupId)) },
                modifier = Modifier.fillMaxWidth(), enabled = !state.busy && state.selected != null
            )
            if (state.loaded && state.members.isEmpty()) DivideAiEmptyState(
                "Sem participantes",
                "Adicione participantes ao grupo."
            )
            Text("Membros", style = MaterialTheme.typography.titleLarge)
            var removeId by remember { mutableStateOf<Long?>(null) }
            state.members.forEach { member ->
                DivideAiListItem(
                    title = member.userName,
                    subtitle = if (member.userId == userId) "Você" else "Participante",
                    leadingContent = { DivideAiAvatar(member.userName) },
                    trailingContent = {
                        TextButton(
                            onClick = { removeId = member.userId },
                            enabled = !state.busy && member.userId != userId
                        ) {
                            Text(
                                "Remover",
                                color = if (member.userId == userId || state.busy) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                            )
                        }
                    })
            }
            removeId?.let { id ->
                DivideAiDialog(
                    "Remover participante?",
                    "Confirme a remoção do grupo.",
                    "Remover",
                    { removeId = null; onEvent(Event.Remove(groupId, id)) },
                    { removeId = null },
                    isDestructive = true
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewMembers() {
    DivideAiAppTheme { MembersScreen(MembersContract.State(), {}, {}, {}) }
}
