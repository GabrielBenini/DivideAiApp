package com.gabriel.benini.divideaiapp.feature.group.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource

import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiLogo
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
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
            DivideAiTopAppBar(title = stringResource(R.string.ui_create_group), onNavigateBack = {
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
            DivideAiLogo()
            Spacer(Modifier.height(spacing.xxLarge))
            Column(
                Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.large)
            ) {
                Text(
                    stringResource(R.string.ui_new_group),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    stringResource(R.string.ui_organize_and_share_expenses_with_others),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DivideAiTextField(
                    value = state.name,
                    onValueChange = onNameChanged,
                    label = stringResource(R.string.ui_group_name),
                    placeholder = stringResource(R.string.ui_e_g_holiday_trip),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit,
                    isError = state.nameError != null,
                    supportingText = state.nameError?.let { stringResource(it) }
                        ?: stringResource(R.string.ui_choose_a_name_for_your_group),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canSubmit) onSubmit() })
                )
                state.errorMessage?.let {
                    Text(
                        stringResource(it),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                DivideAiButton(
                    text = stringResource(R.string.ui_create_group),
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
            CreateGroupContract.State(nameError = R.string.ui_enter_the_group_name),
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
