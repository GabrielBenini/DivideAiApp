package com.gabriel.benini.divideaiapp.feature.home.presentation.viewmodel

object HomeContract {
    data class GroupItem(val id: Long, val name: String, val balanceInCents: Long)
    data class State(
        val isLoading: Boolean = true,
        val userName: String = "",
        val groups: List<GroupItem> = emptyList(),
        val errorMessage: String? = null
    ) {
        val totalToReceive get() = groups.sumOf { it.balanceInCents.coerceAtLeast(0L) }
        val totalToPay get() = groups.sumOf { -it.balanceInCents.coerceAtMost(0L) }
        val totalBalance get() = totalToReceive - totalToPay
    }
    sealed interface Event {
        data class Load(val userId: Long) : Event
    }
}
