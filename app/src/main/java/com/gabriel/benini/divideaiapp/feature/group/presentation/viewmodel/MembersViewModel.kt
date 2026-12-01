package com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel

import com.gabriel.benini.divideaiapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.GetGroupMembersUseCase
import com.gabriel.benini.divideaiapp.feature.user.domain.usecase.GetUsersUseCase
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.AddGroupMemberUseCase
import com.gabriel.benini.divideaiapp.feature.group.domain.usecase.DeleteGroupMemberUseCase
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.MembersContract.Event

@HiltViewModel
class MembersViewModel @Inject constructor(
    private val getGroupMembersUseCase: GetGroupMembersUseCase,
    private val getUsersUseCase: GetUsersUseCase,
    private val addGroupMemberUseCase: AddGroupMemberUseCase,
    private val deleteGroupMemberUseCase: DeleteGroupMemberUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(MembersContract.State())
    val uiState = _uiState.asStateFlow()
    private fun update(block: (MembersContract.State) -> MembersContract.State) =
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
                val members = getGroupMembersUseCase(event.groupId);
                val users = getUsersUseCase(); update {
                it.copy(
                    members = members,
                    users = users,
                    loaded = true
                )
            }
            }

            is Event.Select -> update { if (it.busy) it else it.copy(selected = event.id) }
            is Event.Add -> {
                val id = _uiState.value.selected ?: return; runTask {
                    addGroupMemberUseCase(event.groupId, id); update {
                    it.copy(
                        selected = null
                    )
                };
                    val members =
                        getGroupMembersUseCase(event.groupId); update { it.copy(members = members) }
                }
            }

            is Event.Remove -> runTask {
                deleteGroupMemberUseCase(event.groupId, event.id);
                val members =
                    getGroupMembersUseCase(event.groupId); update { it.copy(members = members) }
            }
        }
    }
}
