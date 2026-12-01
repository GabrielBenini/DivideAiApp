package com.gabriel.benini.divideaiapp

import com.gabriel.benini.divideaiapp.feature.user.data.mapper.toDomain
import com.gabriel.benini.divideaiapp.feature.expense.data.mapper.toDomain
import com.gabriel.benini.divideaiapp.feature.settlement.data.mapper.toDomain
import com.gabriel.benini.divideaiapp.feature.user.data.remote.dto.response.UserResponseDto
import com.gabriel.benini.divideaiapp.feature.expense.data.remote.dto.response.ExpenseResponseDto
import com.gabriel.benini.divideaiapp.feature.settlement.data.remote.dto.response.*
import java.time.LocalDateTime
import org.junit.Assert.*
import org.junit.Test

class MapperTest {
    @Test
    fun userPreservesIdentityAndDate() {
        val user = UserResponseDto(1L, "Ana", "2026-12-01T12:00:00").toDomain()
        assertEquals(1L, user.id)
        assertEquals("Ana", user.name)
        assertEquals(LocalDateTime.of(2026, 12, 1, 12, 0), user.createdAt)
    }

    @Test
    fun expensePreservesCentsAndPayer() {
        val expense =
            ExpenseResponseDto(1L, "Lunch", 12345L, "Ana", 2L, "2026-12-01T12:00:00", 3L).toDomain()
        assertEquals(12345L, expense.amountInCents)
        assertEquals(3L, expense.paidByUserId)
        assertEquals(2L, expense.groupId)
        assertEquals("Lunch", expense.description)
    }

    @Test
    fun settlementPreservesNestedBalancesAndTransfers() {
        val result = GroupSettlementResponseDto(
            1L, "Trip", 1000L, 2,
            listOf(
                ParticipantBalanceResponseDto(1L, "Ana", 1000L, 500L, 500L),
                ParticipantBalanceResponseDto(2L, "Leo", 0L, 500L, -500L)
            ),
            listOf(TransferResponseDto(2L, "Leo", 1L, "Ana", 500L))
        ).toDomain()
        assertEquals(listOf(500L, -500L), result.participants.map { it.balanceInCents })
        assertEquals(500L, result.transfers.single().amountInCents)
        assertEquals(2L, result.transfers.single().fromUserId)
        assertEquals(1L, result.transfers.single().toUserId)
    }
}
