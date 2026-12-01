package com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel

import com.gabriel.benini.divideaiapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.gabriel.benini.divideaiapp.feature.expense.domain.usecase.GetExpenseByGroupIdUseCase
import com.gabriel.benini.divideaiapp.feature.expense.domain.usecase.DeleteExpenseUseCase
import com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel.ExpensesContract.Event

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val getExpenseByGroupIdUseCase: GetExpenseByGroupIdUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpensesContract.State())
    val uiState = _uiState.asStateFlow()
    private fun update(block: (ExpensesContract.State) -> ExpensesContract.State) =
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
        when (event) {
            is Event.Load -> runTask {
                val items = getExpenseByGroupIdUseCase(event.groupId); update {
                it.copy(
                    expenses = items,
                    loaded = true
                )
            }
            }; is Event.Delete -> runTask {
            deleteExpenseUseCase(event.id); update {
            it.copy(
                expenses = it.expenses.filterNot { item -> item.id == event.id })
        }
        }
        }
    }
}
