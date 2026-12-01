package com.gabriel.benini.divideaiapp

import com.gabriel.benini.divideaiapp.core.ui.components.divideAiCurrency
import org.junit.Assert.*
import org.junit.Test

class CurrencyTest {
    private fun format(cents: Long) = divideAiCurrency(cents).replace(Regex("[\\s\\p{Zs}]"), "")
    @Test
    fun zero() = assertEquals("R$0,00", format(0L))
    @Test
    fun oneCent() = assertEquals("R$0,01", format(1L))
    @Test
    fun thousands() = assertEquals("R$1.234,56", format(123456L))
    @Test
    fun negative() = assertEquals("-R$12,34", format(-1234L))
}
