package com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.gabriel.benini.divideaiapp.feature.settlement.domain.usecase.GetGroupSettlementUseCase
import com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel.SettlementContract.Event

@HiltViewModel
class SettlementViewModel @Inject constructor(private val getGroupSettlementUseCase: GetGroupSettlementUseCase) :
    ViewModel() {
    private val _uiState = MutableStateFlow(SettlementContract.State())
    val uiState = _uiState.asStateFlow()
    private fun update(block: (SettlementContract.State) -> SettlementContract.State) =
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
                update { it.copy(error = "Não foi possível concluir a operação. Verifique a conexão e os dados.") }
            } finally {
                update { it.copy(busy = false) }
            }
        }
    }

    fun onEvent(event: Event) {
        when (event) {
            is Event.Load -> runTask {
                val result =
                    getGroupSettlementUseCase(event.id); update { it.copy(settlement = result) }
            }
        }
    }
}
