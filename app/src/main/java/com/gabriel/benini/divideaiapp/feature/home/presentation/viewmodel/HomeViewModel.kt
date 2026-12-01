package com.gabriel.benini.divideaiapp.feature.home.presentation.viewmodel

import com.gabriel.benini.divideaiapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.benini.divideaiapp.feature.user.domain.usecase.GetUserByIdUseCase
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.GetGroupsByUserIdUseCase
import com.gabriel.benini.divideaiapp.feature.settlement.domain.usecase.GetGroupBalanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getUserById: GetUserByIdUseCase,
    private val getGroupsByUserId: GetGroupsByUserIdUseCase,
    private val getGroupBalance: GetGroupBalanceUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeContract.State())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    fun onEvent(event: HomeContract.Event) {
        when (event) {
            is HomeContract.Event.Load -> load(event.userId)
        }
    }

    private fun load(userId: Long) {
        loadJob?.cancel()
        _uiState.value = HomeContract.State()
        loadJob = viewModelScope.launch {
            try {
                val result = coroutineScope {
                    val user = async { getUserById(userId) }
                    val groups = getGroupsByUserId(userId)
                    val semaphore = Semaphore(4)
                    val items = groups.map { group ->
                        async {
                            semaphore.withPermit {
                                val balance = getGroupBalance(group.id)
                                val participant =
                                    balance.participants.firstOrNull { it.userId == userId }
                                        ?: error("Participante não encontrado no grupo")
                                HomeContract.GroupItem(
                                    group.id,
                                    group.name,
                                    participant.balanceInCents
                                )
                            }
                        }
                    }.awaitAll()
                    HomeContract.State(
                        isLoading = false,
                        userName = user.await().name,
                        groups = items
                    )
                }
                ensureActive()
                _uiState.value = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                _uiState.value = HomeContract.State(
                    isLoading = false,
                    errorMessage = R.string.ui_could_not_load_your_data_try_again
                )
            }
        }
    }
}
