package com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel

object EditExpenseContract {
    data class State(
        val busy: Boolean = false,
        val error: String? = null,
        val description: String = "",
        val amount: String = "",
        val payer: Long? = null,
        val members: List<com.gabriel.benini.divideaiapp.feature.group.domain.model.GroupMember> = emptyList(),
        val loaded: Boolean = false,
        val completed: Boolean = false
    )

    sealed interface Event {
        data class Load(val id: Long) : Event;
        data class Description(val value: String) : Event;
        data class Amount(val value: String) : Event;
        data class Payer(val id: Long) : Event;
        data class Submit(val id: Long) : Event
    }
}
