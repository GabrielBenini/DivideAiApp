package com.gabriel.benini.divideaiapp.feature.expense.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.gabriel.benini.divideaiapp.core.ui.components.*
import com.gabriel.benini.divideaiapp.feature.group.domain.model.GroupMember

@Composable
internal fun DivideAiExpenseForm(
    description: String,
    amount: String,
    members: List<GroupMember>,
    payer: Long?,
    enabled: Boolean,
    canSave: Boolean,
    busy: Boolean,
    editing: Boolean,
    onDescription: (String) -> Unit,
    onAmount: (String) -> Unit,
    onPayer: (Long) -> Unit,
    onSave: () -> Unit
) {
    DivideAiDashboard {
        Text("Valor da despesa", style = MaterialTheme.typography.titleMedium)
        Text(
            if (amount.isBlank()) "R$ 0,00" else "R$ $amount",
            style = MaterialTheme.typography.headlineLarge
        )
    }
    DivideAiTextField(
        amount,
        onAmount,
        "Valor (R$)",
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
    Text("Detalhes da despesa", style = MaterialTheme.typography.titleLarge)
    DivideAiTextField(
        description,
        onDescription,
        "Descrição",
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Ex.: Jantar",
        enabled = enabled
    )
    DivideAiDropdown(
        options = members,
        selectedOption = members.firstOrNull { it.userId == payer },
        onOptionSelected = { onPayer(it.userId) },
        optionLabel = { it.userName },
        label = "Quem pagou?",
        enabled = enabled
    )
    DivideAiInfoCard("A despesa será dividida igualmente entre os participantes do grupo.")
    DivideAiButton(
        if (editing) "Salvar alterações" else "Salvar despesa",
        onSave,
        modifier = Modifier.fillMaxWidth(),
        enabled = canSave,
        isLoading = busy
    )
}
