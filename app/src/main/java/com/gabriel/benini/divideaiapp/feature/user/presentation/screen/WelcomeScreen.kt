package com.gabriel.benini.divideaiapp.feature.user.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource

import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiLogo
import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiButton
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiTextField
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.WelcomeContract

@Composable
fun WelcomeScreen(
    state: WelcomeContract.State,
    onEvent: (WelcomeContract.Event) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    val canSubmit = !state.isLoading && !state.isCompleted
    val submit = { onEvent(WelcomeContract.Event.Submit) }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            DivideAiLogo()
            Spacer(Modifier.height(spacing.medium))
            Text(
                stringResource(R.string.ui_divideai),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(spacing.xxLarge))
            Column(
                Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.large)
            ) {
                Text(
                    stringResource(R.string.ui_splitting_expenses_made_easy),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    stringResource(R.string.ui_split_expenses_with_friends_quickly_and_easily),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DivideAiTextField(
                    value = state.name,
                    onValueChange = { onEvent(WelcomeContract.Event.NameChanged(it)) },
                    label = stringResource(R.string.ui_your_name),
                    placeholder = stringResource(R.string.ui_what_should_we_call_you),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit && state.pendingUserId == null,
                    isError = state.nameError != null,
                    supportingText = state.nameError?.let { stringResource(it) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canSubmit) submit() })
                )
                state.errorMessage?.let {
                    Text(
                        stringResource(it),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                DivideAiButton(
                    text = if (state.pendingUserId != null) stringResource(R.string.ui_try_again) else stringResource(
                        R.string.ui_get_started
                    ),
                    onClick = submit,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit,
                    isLoading = state.isLoading
                )
            }
            Spacer(Modifier.height(spacing.xxLarge))
            Text(
                stringResource(R.string.ui_share_moments_split_expenses),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WelcomePreview() {
    DivideAiAppTheme { WelcomeScreen(WelcomeContract.State(), {}) }
}

@Preview(name = "Erro", showBackground = true)
@Composable
private fun WelcomeErrorPreview() {
    DivideAiAppTheme {
        WelcomeScreen(
            WelcomeContract.State(nameError = R.string.ui_enter_your_name),
            {})
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun WelcomeLoadingPreview() {
    DivideAiAppTheme {
        WelcomeScreen(
            WelcomeContract.State(name = "Mariana", isLoading = true), {})
    }
}

@Preview(name = "Retry", showBackground = true)
@Composable
private fun WelcomeRetryPreview() {
    DivideAiAppTheme {
        WelcomeScreen(
            WelcomeContract.State(
                name = "Mariana",
                pendingUserId = 1L,
                errorMessage = R.string.ui_could_not_save_the_session
            ), {})
    }
}
