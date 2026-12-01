package com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.benini.divideaiapp.feature.settlement.domain.usecase.GetGroupBalanceUseCase
import com.gabriel.benini.divideaiapp.feature.expense.domain.usecase.GetGroupExpensesSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class GroupDetailsViewModel @Inject constructor(
    private val getGroupBalance: GetGroupBalanceUseCase,
    private val getGroupExpensesSummary: GetGroupExpensesSummaryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(GroupDetailsContract.State())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    fun onEvent(event: GroupDetailsContract.Event) {
        when (event) {
            is GroupDetailsContract.Event.Load -> load(event.groupId, event.userId)
        }
    }

    private fun load(groupId: Long, userId: Long) {
        loadJob?.cancel()
        _uiState.value = GroupDetailsContract.State()
        loadJob = viewModelScope.launch {
            try {
                val result = coroutineScope {
                    val balanceRequest = async { getGroupBalance(groupId) }
                    val summaryRequest = async { getGroupExpensesSummary(groupId) }
                    val balance = balanceRequest.await()
                    val summary = summaryRequest.await()
                    val participant = balance.participants.firstOrNull { it.userId == userId }
                        ?: error("Participante não encontrado")
                    GroupDetailsContract.State(
                        isLoading = false,
                        groupName = balance.groupName,
                        participantCount = balance.participantCount,
                        expenseCount = summary.expenseCount,
                        totalAmountInCents = balance.totalAmountInCents,
                        balanceInCents = participant.balanceInCents
                    )
                }
                ensureActive()
                _uiState.value = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                _uiState.value = GroupDetailsContract.State(isLoading = false,
                    errorMessage = "Não foi possível carregar o grupo. Tente novamente.")
            }
        }
    }
}
