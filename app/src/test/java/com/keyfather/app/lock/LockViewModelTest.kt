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
    fun unlockThenLock() {
        val viewModel = LockViewModel()
        viewModel.unlock()
        assertFalse(viewModel.isLocked)
        viewModel.lock()
        assertTrue(viewModel.isLocked)
    }

    @Test
    fun promptsOnceOnLaunch() {
        val viewModel = LockViewModel()
        assertTrue(viewModel.consumeUnlockPrompt())
        assertFalse(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun promptsAgainAfterLeaving() {
        val viewModel = LockViewModel()
        viewModel.consumeUnlockPrompt()
        viewModel.unlock()
        viewModel.lockOnLeave()
        assertTrue(viewModel.isLocked)
        assertTrue(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun lockButtonDoesNotPrompt() {
        val viewModel = LockViewModel()
        viewModel.consumeUnlockPrompt()
        viewModel.unlock()
        viewModel.lock()
        assertFalse(viewModel.consumeUnlockPrompt())
    }
}
