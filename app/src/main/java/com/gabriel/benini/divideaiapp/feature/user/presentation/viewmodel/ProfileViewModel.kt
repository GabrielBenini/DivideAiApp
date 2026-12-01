package com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel

import com.gabriel.benini.divideaiapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.gabriel.benini.divideaiapp.feature.user.domain.usecase.GetUserByIdUseCase
import com.gabriel.benini.divideaiapp.feature.user.domain.usecase.UpdateUserUseCase
import com.gabriel.benini.divideaiapp.core.session.domain.usecase.ClearSessionUseCase
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.ProfileContract.Event

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserByIdUseCase: GetUserByIdUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val clearSessionUseCase: ClearSessionUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileContract.State())
    val uiState = _uiState.asStateFlow()
    private fun update(block: (ProfileContract.State) -> ProfileContract.State) =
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
        if (_uiState.value.busy) return
        when (event) {
            is Event.Load -> runTask {
                val user = getUserByIdUseCase(event.id); update {
                it.copy(
                    name = user.name,
                    loaded = true
                )
            }
            }; is Event.Name -> update {
            it.copy(
                name = event.value,
                saved = false
            )
        }; is Event.Save -> {
            val name = _uiState.value.name.trim(); if (name.isBlank()) {
                update { it.copy(error = R.string.ui_enter_your_name) }; return
            }; runTask {
                updateUserUseCase(event.id, name); update {
                it.copy(
                    name = name,
                    saved = true
                )
            }
            }
        }; Event.Logout -> runTask { clearSessionUseCase() }
        }
    }
}
