package com.gabriel.benini.divideaiapp.feature.group.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import android.content.res.Configuration
import com.gabriel.benini.divideaiapp.core.ui.components.*
import com.gabriel.benini.divideaiapp.core.ui.theme.*
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.MembersContract

@Composable
fun MembersScreen(
    state: MembersContract.State,
    onEvent: (MembersContract.Event) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    groupId: Long = 0L,
    userId: Long? = null
) {
    BackHandler(enabled = state.busy) { }
    Scaffold(topBar = {
        DivideAiTopAppBar(
            title = stringResource(R.string.ui_participants),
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
            val available = state.users.filter { u -> state.members.none { it.userId == u.id } }
            DivideAiDashboard {
                Text(stringResource(R.string.ui_people_in_the_group))

                val count = state.members.size

                Text(
                    text = pluralStringResource(R.plurals.participants, count.toInt(), count),
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            var query by remember { mutableStateOf("") }
            DivideAiTextField(
                query,
                { query = it },
                stringResource(R.string.ui_search_users),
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
                onOptionSelected = { onEvent(MembersContract.Event.Select(it.id)) },
                optionLabel = { it.name },
                label = stringResource(R.string.ui_add_participant),
                enabled = !state.busy
            )
            DivideAiButton(
                stringResource(R.string.ui_add),
                onClick = { onEvent(MembersContract.Event.Add(groupId)) },
                modifier = Modifier.fillMaxWidth(), enabled = !state.busy && state.selected != null
            )
            if (state.loaded && state.members.isEmpty()) DivideAiEmptyState(
                stringResource(R.string.ui_no_participants),
                stringResource(R.string.ui_add_participants_to_the_group)
            )
            Text(stringResource(R.string.ui_members), style = MaterialTheme.typography.titleLarge)
            var removeId by remember { mutableStateOf<Long?>(null) }
            state.members.forEach { member ->
                DivideAiListItem(
                    title = member.userName,
                    subtitle = if (member.userId == userId) stringResource(R.string.ui_you) else stringResource(
                        R.string.ui_participant
                    ),
                    leadingContent = { DivideAiAvatar(member.userName) },
                    trailingContent = {
                        TextButton(
                            onClick = { removeId = member.userId },
                            enabled = !state.busy && member.userId != userId
                        ) {
                            Text(
                                stringResource(R.string.ui_remove),
                                color = if (member.userId == userId || state.busy) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                            )
                        }
                    })
            }
            removeId?.let { id ->
                DivideAiDialog(
                    stringResource(R.string.ui_remove_participant),
                    stringResource(R.string.ui_confirm_removal_from_the_group),
                    stringResource(R.string.ui_remove),
                    { removeId = null; onEvent(MembersContract.Event.Remove(groupId, id)) },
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
