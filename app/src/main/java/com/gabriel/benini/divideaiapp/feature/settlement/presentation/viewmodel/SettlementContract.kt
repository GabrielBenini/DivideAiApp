package com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel

object SettlementContract {
    data class State(
        val busy: Boolean = false,
        val error: String? = null,
        val settlement: com.gabriel.benini.divideaiapp.feature.settlement.domain.model.GroupSettlement? = null
    )

    sealed interface Event {
        data class Load(val id: Long) : Event
    }
}
