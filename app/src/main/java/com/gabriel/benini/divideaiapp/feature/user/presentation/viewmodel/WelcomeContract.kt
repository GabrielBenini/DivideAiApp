package com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel

object WelcomeContract {
    data class State(
        val name: String = "",
        val nameError: String? = null,
        val errorMessage: String? = null,
        val isLoading: Boolean = false,
        val pendingUserId: Long? = null,
        val isCompleted: Boolean = false
    )

    sealed interface Event {
        data class NameChanged(val name: String) : Event
        data object Submit : Event
    }
}
