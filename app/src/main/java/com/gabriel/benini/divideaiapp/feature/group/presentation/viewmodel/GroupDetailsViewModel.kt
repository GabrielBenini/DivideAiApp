package com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel

import com.gabriel.benini.divideaiapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabriel.benini.divideaiapp.feature.settlement.domain.usecase.GetGroupBalanceUseCase
import com.gabriel.benini.divideaiapp.feature.expense.domain.usecase.GetGroupExpensesSummaryUseCase
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.UpdateGroupUseCase
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.DeleteGroupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class GroupDetailsViewModel @Inject constructor(
    private val updateGroup: UpdateGroupUseCase,
    private val deleteGroup: DeleteGroupUseCase,
    private val getGroupBalance: GetGroupBalanceUseCase,
    private val getGroupExpensesSummary: GetGroupExpensesSummaryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(GroupDetailsContract.State())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    fun onEvent(event: GroupDetailsContract.Event) {
        if (_uiState.value.busy || _uiState.value.deleted) return
        when (event) {
            is GroupDetailsContract.Event.Rename -> mutate(event.groupId, event.name.trim())
            is GroupDetailsContract.Event.Delete -> mutate(event.groupId, null)
            is GroupDetailsContract.Event.Load -> load(event.groupId, event.userId)
        }
    }

    private fun mutate(id: Long, name: String?) {
        val current = _uiState.value
        if (current.isLoading || current.errorMessage != null) return
        if (name != null && name.isBlank()) return
        _uiState.value = current.copy(busy = true, mutationError = null)
        viewModelScope.launch {
            try {
                if (name == null) {
                    deleteGroup(id)
                    _uiState.value = current.copy(deleted = true)
                } else {
                    updateGroup(id, name)
                    _uiState.value = current.copy(groupName = name)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value =
                    current.copy(mutationError = R.string.ui_could_not_confirm_the_change_refresh_before_trying_again)
            } finally {
                _uiState.value = _uiState.value.copy(busy = false)
            }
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
                _uiState.value = GroupDetailsContract.State(
                    isLoading = false,
                    errorMessage = R.string.ui_could_not_load_the_group_try_again
                )
            }
        }
    }
}
