package com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel

object MembersContract {
    data class State(
        val busy: Boolean = false,
        val error: String? = null,
        val members: List<com.gabriel.benini.divideaiapp.feature.group.domain.model.GroupMember> = emptyList(),
        val users: List<com.gabriel.benini.divideaiapp.feature.user.domain.model.User> = emptyList(),
        val selected: Long? = null,
        val loaded: Boolean = false
    )

    sealed interface Event {
        data class Load(val groupId: Long) : Event;
        data class Select(val id: Long) : Event;
        data class Add(val groupId: Long) : Event;
        data class Remove(val groupId: Long, val id: Long) : Event
    }
}
