package com.keyfather.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class RowPositionTest {
    @Test
    fun onlyTheEndsOfAGroupHaveLargeCorners() {
        fun positions(count: Int) = List(count) { RowPosition.of(it, count) }
        assertEquals(listOf(RowPosition.ONLY), positions(1))
        assertEquals(listOf(RowPosition.FIRST, RowPosition.LAST), positions(2))
        assertEquals(listOf(RowPosition.FIRST, RowPosition.MIDDLE, RowPosition.LAST), positions(3))
    }
}
