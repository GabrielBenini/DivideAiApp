package com.gabriel.benini.divideaiapp.feature.user.presentation.screen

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
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.ProfileContract
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.ProfileContract.Event

@Composable
fun ProfileScreen(
    state: ProfileContract.State,
    onEvent: (Event) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    userId: Long? = null
) {
    BackHandler(enabled = state.busy) { }
    Scaffold(topBar = {
        DivideAiTopAppBar(
            title = stringResource(R.string.ui_my_profile),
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
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                DivideAiAvatar(state.name, large = true)
                Text(state.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(R.string.ui_your_divideai_profile),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                stringResource(R.string.ui_personal_information),
                style = MaterialTheme.typography.titleLarge
            )
            DivideAiTextField(
                state.name,
                { onEvent(Event.Name(it)) },
                stringResource(R.string.ui_your_name),
                modifier = Modifier.fillMaxWidth(),
                enabled = state.loaded && !state.busy
            )
            DivideAiButton(
                stringResource(R.string.ui_save_changes),
                onClick = { userId?.let { onEvent(Event.Save(it)) } },
                modifier = Modifier.fillMaxWidth(), enabled = state.loaded && !state.busy
            )
            if (state.saved) Text(stringResource(R.string.ui_profile_updated))
            Text(stringResource(R.string.ui_account), style = MaterialTheme.typography.titleLarge)
            var confirm by remember { mutableStateOf(false) }
            DivideAiButton(
                stringResource(R.string.ui_sign_out),
                onClick = { confirm = true },
                modifier = Modifier.fillMaxWidth(), variant = ButtonVariant.Outlined,
                enabled = !state.busy
            )
            if (confirm) DivideAiDialog(
                stringResource(R.string.ui_sign_out_alt),
                stringResource(R.string.ui_this_mvp_cannot_recover_your_profile_after_signing_out_your_data_remains_on_the_server),
                stringResource(R.string.ui_sign_out_confirm),
                { confirm = false; onEvent(Event.Logout) },
                { confirm = false },
                isDestructive = true
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewProfile() {
    DivideAiAppTheme { ProfileScreen(ProfileContract.State(), {}, {}, {}) }
}
