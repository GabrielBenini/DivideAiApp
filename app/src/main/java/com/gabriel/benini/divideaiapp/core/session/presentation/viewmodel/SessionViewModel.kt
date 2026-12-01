package com.gabriel.benini.divideaiapp.core.session.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.benini.divideaiapp.core.session.domain.usecase.ObserveSessionUseCase
import com.gabriel.benini.divideaiapp.core.session.domain.usecase.ClearSessionUseCase
import com.gabriel.benini.divideaiapp.feature.user.domain.usecase.GetUserByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import retrofit2.HttpException

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val clearSessionUseCase: ClearSessionUseCase,
    private val getUserByIdUseCase: GetUserByIdUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SessionContract.State())
    val uiState = _uiState.asStateFlow()
    private var job: Job? = null

    init {
        observe()
    }

    fun retry() {
        if (_uiState.value.errorMessage != null) observe()
    }

    private fun observe() {
        job?.cancel()
        _uiState.value = SessionContract.State()
        job = viewModelScope.launch {
            try {
                observeSessionUseCase().collect { id ->
                    if (id == null) {
                        _uiState.value = SessionContract.State(isLoading = false)
                    } else {
                        _uiState.value = SessionContract.State()
                        try {
                            getUserByIdUseCase(id)
                            _uiState.value = SessionContract.State(isLoading = false, userId = id)
                        } catch (e: HttpException) {
                            if (e.code() == 404) clearSessionUseCase() else throw e
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SessionContract.State(
                    isLoading = false,
                    errorMessage = "Não foi possível validar a sessão. Tente novamente."
                )
            }
        }
    }
}
