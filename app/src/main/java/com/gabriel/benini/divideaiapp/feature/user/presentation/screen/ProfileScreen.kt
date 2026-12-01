package com.gabriel.benini.divideaiapp.feature.user.presentation.screen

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
            title = "Meu perfil",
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
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                DivideAiAvatar(state.name, large = true)
                Text(state.name, style = MaterialTheme.typography.headlineSmall)
                Text("Seu perfil no DivideAí", style = MaterialTheme.typography.bodyMedium)
            }
            Text("Informações pessoais", style = MaterialTheme.typography.titleLarge)
            DivideAiTextField(
                state.name,
                { onEvent(Event.Name(it)) },
                "Seu nome",
                modifier = Modifier.fillMaxWidth(),
                enabled = state.loaded && !state.busy
            )
            DivideAiButton(
                "Salvar alterações",
                onClick = { userId?.let { onEvent(Event.Save(it)) } },
                modifier = Modifier.fillMaxWidth(), enabled = state.loaded && !state.busy
            )
            if (state.saved) Text("Perfil atualizado.")
            Text("Conta", style = MaterialTheme.typography.titleLarge)
            var confirm by remember { mutableStateOf(false) }
            DivideAiButton(
                "Encerrar sessão",
                onClick = { confirm = true },
                modifier = Modifier.fillMaxWidth(), variant = ButtonVariant.Outlined,
                enabled = !state.busy
            )
            if (confirm) DivideAiDialog(
                "Encerrar sessão?",
                "O MVP não permite recuperar o perfil após sair. Seus dados continuam no servidor.",
                "Sair",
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
