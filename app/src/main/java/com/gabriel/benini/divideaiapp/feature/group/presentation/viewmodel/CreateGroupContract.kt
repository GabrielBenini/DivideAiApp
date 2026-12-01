package com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel

object CreateGroupContract {
    data class State(
        val name: String = "",
        val nameError: String? = null,
        val errorMessage: String? = null,
        val isLoading: Boolean = false,
        val isCompleted: Boolean = false
    )

    sealed interface Event {
        data class NameChanged(val name: String) : Event
        data class Submit(val userId: Long?) : Event
    }
}
