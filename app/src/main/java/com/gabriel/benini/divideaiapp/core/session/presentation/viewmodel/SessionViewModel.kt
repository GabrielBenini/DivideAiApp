package com.gabriel.benini.divideaiapp.core.session.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.benini.divideaiapp.core.session.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SessionContract.State()
    )

    val uiState = _uiState.asStateFlow()

    private var sessionJob: Job? = null

    init {
        observeSession()
    }

    fun retry() {
        if (_uiState.value.errorMessage != null) {
            observeSession()
        }
    }

    private fun observeSession() {

        sessionJob?.cancel()

        _uiState.update {
            it.copy(
                userId = null,
                isLoading = true,
                errorMessage = null
            )
        }

        sessionJob = viewModelScope.launch {

            try {

                observeSessionUseCase().collect { id ->

                    _uiState.update {
                        it.copy(
                            userId = id,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        userId = null,
                        isLoading = false,
                        errorMessage = "Não foi possível recuperar a sessão."
                    )
                }
            }
        }
    }
}