package com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel

import com.gabriel.benini.divideaiapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.benini.divideaiapp.feature.user.domain.usecase.CreateUserUseCase
import com.gabriel.benini.divideaiapp.core.session.domain.usecase.SaveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val createUserUseCase: CreateUserUseCase,
    private val saveSessionUseCase: SaveSessionUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(WelcomeContract.State())
    val uiState = _uiState.asStateFlow()

    fun onEvent(event: WelcomeContract.Event) {
        when (event) {
            is WelcomeContract.Event.NameChanged -> {
                _uiState.update {
                    if (it.isLoading || it.pendingUserId != null || it.isCompleted) it
                    else it.copy(name = event.name, nameError = null, errorMessage = null)
                }
            }

            WelcomeContract.Event.Submit -> submit()
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading || state.isCompleted) return
        val name = state.name.trim()
        if (state.pendingUserId == null && name.isBlank()) {
            _uiState.update { it.copy(nameError = R.string.ui_enter_your_name) }
            return
        }
        _uiState.update { it.copy(isLoading = true, nameError = null, errorMessage = null) }
        viewModelScope.launch {
            try {
                val userId = state.pendingUserId ?: createUserUseCase(name).id
                _uiState.update { it.copy(pendingUserId = userId) }
                saveSessionUseCase(userId)
                _uiState.update { it.copy(isCompleted = true, pendingUserId = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = if (it.pendingUserId != null)
                            R.string.ui_profile_created_but_the_session_could_not_be_saved_try_again
                        else R.string.ui_could_not_create_your_profile_try_again
                    )
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
