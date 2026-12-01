package com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.CreateGroupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateGroupViewModel @Inject constructor(
    private val createGroupUseCase: CreateGroupUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreateGroupContract.State())
    val uiState = _uiState.asStateFlow()

    fun onEvent(event: CreateGroupContract.Event) {
        when (event) {
            is CreateGroupContract.Event.NameChanged -> _uiState.update {
                if (it.isLoading || it.isCompleted) it
                else it.copy(name = event.name, nameError = null, errorMessage = null)
            }
            is CreateGroupContract.Event.Submit -> submit(event.userId)
        }
    }

    private fun submit(userId: Long?) {
        val state = _uiState.value
        if (state.isLoading || state.isCompleted) return
        val name = state.name.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(nameError = "Informe o nome do grupo.") }
            return
        }
        if (userId == null) {
            _uiState.update { it.copy(errorMessage = "Sessão indisponível. Volte e tente novamente.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, nameError = null, errorMessage = null) }
        viewModelScope.launch {
            try {
                createGroupUseCase(name, userId)
                _uiState.update { it.copy(isCompleted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Não foi possível confirmar a criação do grupo. Verifique seus grupos antes de tentar novamente.") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
