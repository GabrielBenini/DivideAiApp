package com.gabriel.benini.divideaiapp.feature.group.presentation.screen

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiButton
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiTextField
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiTopAppBar
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.CreateGroupContract

@Composable
fun CreateGroupScreen(
    state: CreateGroupContract.State,
    onNameChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    val canSubmit = !state.isLoading && !state.isCompleted
    BackHandler(enabled = state.isLoading || state.isCompleted) {}
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DivideAiTopAppBar(title = "Criar grupo", onNavigateBack = {
                if (canSubmit) onNavigateBack()
            })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Spacer(Modifier.height(spacing.xxLarge))
            Column(
                Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.large)
            ) {
                Text("Novo grupo", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Organize e compartilhe despesas com outras pessoas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DivideAiTextField(
                    value = state.name,
                    onValueChange = onNameChanged,
                    label = "Nome do grupo",
                    placeholder = "Ex.: Viagem de férias",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit,
                    isError = state.nameError != null,
                    supportingText = state.nameError
                        ?: "Escolha um nome para identificar seu grupo.",
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canSubmit) onSubmit() })
                )
                state.errorMessage?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                DivideAiButton(
                    text = "Criar grupo",
                    onClick = onSubmit,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit,
                    isLoading = state.isLoading
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CreateGroupPreview() {
    DivideAiAppTheme { CreateGroupScreen(CreateGroupContract.State(), {}, {}, {}) }
}

@Preview(name = "Erro", showBackground = true)
@Composable
private fun CreateGroupErrorPreview() {
    DivideAiAppTheme {
        CreateGroupScreen(
            CreateGroupContract.State(nameError = "Informe o nome do grupo."),
            {},
            {},
            {})
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun CreateGroupLoadingPreview() {
    DivideAiAppTheme {
        CreateGroupScreen(
            CreateGroupContract.State(
                name = "Viagem de férias",
                isLoading = true
            ), {}, {}, {})
    }
}
