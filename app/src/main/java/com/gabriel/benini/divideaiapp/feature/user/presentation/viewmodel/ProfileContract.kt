package com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel

object ProfileContract {
    data class State(
        val busy: Boolean = false,
        val error: String? = null,
        val name: String = "",
        val loaded: Boolean = false,
        val saved: Boolean = false
    )

    sealed interface Event {
        data class Load(val id: Long) : Event;
        data class Name(val value: String) : Event;
        data class Save(val id: Long) : Event;
        data object Logout : Event
    }
}
