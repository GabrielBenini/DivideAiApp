package com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel

object ExpensesContract {
    data class State(
        val busy: Boolean = false,
        val error: String? = null,
        val expenses: List<com.gabriel.benini.divideaiapp.feature.expense.domain.model.Expense> = emptyList(),
        val loaded: Boolean = false
    )

    sealed interface Event {
        data class Load(val groupId: Long) : Event;
        data class Delete(val groupId: Long, val id: Long) : Event
    }
}
