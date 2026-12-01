package com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel

import com.gabriel.benini.divideaiapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.GetGroupMembersUseCase
import com.gabriel.benini.divideaiapp.feature.expense.domain.usecase.UpdateExpenseUseCase
import com.gabriel.benini.divideaiapp.feature.expense.domain.usecase.GetExpenseByIdUseCase
import com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel.EditExpenseContract.Event

@HiltViewModel
class EditExpenseViewModel @Inject constructor(
    private val getGroupMembersUseCase: GetGroupMembersUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val getExpenseByIdUseCase: GetExpenseByIdUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditExpenseContract.State())
    val uiState = _uiState.asStateFlow()
    private fun update(block: (EditExpenseContract.State) -> EditExpenseContract.State) =
        _uiState.update(block)

    private fun runTask(block: suspend () -> Unit) {
        if (_uiState.value.busy) return
        update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(error = R.string.ui_could_not_complete_the_operation_check_your_connection_and_data) }
            } finally {
                update { it.copy(busy = false) }
            }
        }
    }

    fun onEvent(event: Event) {
        if (_uiState.value.busy || _uiState.value.completed) return
        when (event) {
            is Event.Load -> runTask {
                val expense = getExpenseByIdUseCase(event.id);
                val members = getGroupMembersUseCase(expense.groupId); update {
                it.copy(
                    description = expense.description,
                    amount = java.math.BigDecimal.valueOf(expense.amountInCents, 2).toPlainString()
                        .replace('.', ','),
                    payer = expense.paidByUserId,
                    members = members,
                    loaded = true
                )
            }
            }

            is Event.Description -> update { it.copy(description = event.value) }
            is Event.Amount -> update { it.copy(amount = event.value) }
            is Event.Payer -> update { it.copy(payer = event.id) }
            is Event.Submit -> {
                val s = _uiState.value;
                val cents = runCatching {
                    s.amount.trim().replace(',', '.').toBigDecimal().movePointRight(2)
                        .longValueExact()
                }.getOrNull();
                val payer =
                    s.payer; if (!s.loaded || s.description.isBlank() || cents == null || cents <= 0 || payer == null || s.members.none { it.userId == payer }) {
                    update { it.copy(error = R.string.ui_enter_a_description_positive_amount_and_valid_payer) }; return
                }; runTask {
                    updateExpenseUseCase(
                        event.id,
                        s.description.trim(),
                        cents,
                        payer
                    ); update { it.copy(completed = true) }
                }
            }
        }
    }
}
