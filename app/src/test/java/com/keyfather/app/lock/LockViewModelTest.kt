package com.keyfather.app.lock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockViewModelTest {
    @Test
    fun startsLocked() {
        assertTrue(LockViewModel().isLocked)
    }

    @Test
    fun blankPasswordStaysLocked() {
        val viewModel = LockViewModel()
        viewModel.unlock("   ")
        assertTrue(viewModel.isLocked)
    }

    @Test
    fun unlockThenLock() {
        val viewModel = LockViewModel()
        viewModel.unlock("example")
        assertFalse(viewModel.isLocked)
        viewModel.lock()
        assertTrue(viewModel.isLocked)
    }
}
