package com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel

object GroupDetailsContract {
    data class State(
        val isLoading: Boolean = true,
        val groupName: String = "",
        val participantCount: Int = 0,
        val expenseCount: Long = 0,
        val totalAmountInCents: Long = 0,
        val balanceInCents: Long = 0,
        val errorMessage: String? = null
    )
    sealed interface Event {
        data class Load(val groupId: Long, val userId: Long) : Event
    }
}
