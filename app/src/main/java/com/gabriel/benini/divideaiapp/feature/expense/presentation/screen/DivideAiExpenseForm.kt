package com.gabriel.benini.divideaiapp.feature.expense.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource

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
        Text(
            stringResource(R.string.ui_expense_amount),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            if (amount.isBlank()) "R$ 0,00" else "R$ $amount",
            style = MaterialTheme.typography.headlineLarge
        )
    }
    DivideAiTextField(
        amount,
        onAmount,
        stringResource(R.string.ui_amount_brl),
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
    Text(stringResource(R.string.ui_expense_details), style = MaterialTheme.typography.titleLarge)
    DivideAiTextField(
        description,
        onDescription,
        stringResource(R.string.ui_description),
        modifier = Modifier.fillMaxWidth(),
        placeholder = stringResource(R.string.ui_e_g_dinner),
        enabled = enabled
    )
    DivideAiDropdown(
        options = members,
        selectedOption = members.firstOrNull { it.userId == payer },
        onOptionSelected = { onPayer(it.userId) },
        optionLabel = { it.userName },
        label = stringResource(R.string.ui_who_paid),
        enabled = enabled
    )
    DivideAiInfoCard(stringResource(R.string.ui_the_expense_will_be_split_equally_among_group_participants))
    DivideAiButton(
        if (editing) stringResource(R.string.ui_save_changes) else stringResource(R.string.ui_save_expense),
        onSave,
        modifier = Modifier.fillMaxWidth(),
        enabled = canSave,
        isLoading = busy
    )
}
