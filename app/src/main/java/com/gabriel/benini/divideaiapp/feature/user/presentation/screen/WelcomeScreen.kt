package com.gabriel.benini.divideaiapp.feature.user.presentation.screen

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
            Surface(
                modifier = Modifier.size(80.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.AccountBox,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Spacer(Modifier.height(spacing.medium))
            Text(
                "DivideAí",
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
                Text("Boas-vindas!", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Divida despesas com amigos de forma simples, rápida e organizada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DivideAiTextField(
                    value = state.name,
                    onValueChange = { onEvent(WelcomeContract.Event.NameChanged(it)) },
                    label = "Seu nome",
                    placeholder = "Como podemos te chamar?",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit && state.pendingUserId == null,
                    isError = state.nameError != null,
                    supportingText = state.nameError,
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canSubmit) submit() })
                )
                state.errorMessage?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                DivideAiButton(
                    text = if (state.pendingUserId != null) "Tentar novamente" else "Começar",
                    onClick = submit,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit,
                    isLoading = state.isLoading
                )
            }
            Spacer(Modifier.height(spacing.xxLarge))
            Text(
                "Compartilhe momentos, divida gastos.",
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
    DivideAiAppTheme { WelcomeScreen(WelcomeContract.State(nameError = "Informe seu nome."), {}) }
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
                errorMessage = "Não foi possível salvar a sessão."
            ), {})
    }
}
