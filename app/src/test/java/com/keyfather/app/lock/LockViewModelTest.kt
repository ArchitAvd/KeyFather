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
        viewModel.lockOnLeave()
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
    fun cancellingThePromptClosesTheApp() {
        val viewModel = LockViewModel()
        viewModel.consumeUnlockPrompt()
        assertFalse(viewModel.shouldClose)
        viewModel.promptClosed(byUser = true)
        assertTrue(viewModel.shouldClose)
        assertTrue(viewModel.isLocked)
        assertFalse(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun aPromptThePhoneTookAwayOpensAgainOnce() {
        val viewModel = LockViewModel()
        viewModel.consumeUnlockPrompt()
        viewModel.promptClosed(byUser = false)
        assertFalse(viewModel.shouldClose)
        assertTrue(viewModel.isLocked)
        assertTrue(viewModel.consumeUnlockPrompt())
        assertFalse(viewModel.consumeUnlockPrompt())
    }

    private fun unlocked() =
        LockViewModel().apply {
            consumeUnlockPrompt()
            unlock()
        }

    @Test
    fun withoutADelayLeavingLocksAtOnce() {
        val viewModel = unlocked()
        viewModel.leave(now = 1_000, delayMillis = 0)
        assertTrue(viewModel.isLocked)
        assertTrue(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun comingBackWithinTheDelayStaysUnlocked() {
        val viewModel = unlocked()
        viewModel.leave(now = 1_000, delayMillis = 30_000)
        assertFalse(viewModel.isLocked)
        viewModel.comeBack(now = 30_999, delayMillis = 30_000)
        assertFalse(viewModel.isLocked)
        // The earlier absence no longer counts.
        viewModel.comeBack(now = 90_000, delayMillis = 30_000)
        assertFalse(viewModel.isLocked)
    }

    @Test
    fun comingBackAfterTheDelayLocksAndPrompts() {
        val viewModel = unlocked()
        viewModel.leave(now = 1_000, delayMillis = 30_000)
        viewModel.comeBack(now = 31_000, delayMillis = 30_000)
        assertTrue(viewModel.isLocked)
        assertTrue(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun leavingWhileLockedStaysLockedAndPromptsAgain() {
        val viewModel = LockViewModel()
        viewModel.consumeUnlockPrompt()
        viewModel.leave(now = 1_000, delayMillis = 30_000)
        assertTrue(viewModel.isLocked)
        assertTrue(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun theScreenGoingOffLocksWithinTheDelay() {
        val viewModel = unlocked()
        viewModel.leave(now = 1_000, delayMillis = 300_000)
        viewModel.screenWentOff()
        assertTrue(viewModel.isLocked)

        viewModel.comeBack(now = 2_000, delayMillis = 300_000)
        assertTrue(viewModel.isLocked)
        assertTrue(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun aLateScreenMessageStillLocksAfterComingBack() {
        val viewModel = unlocked()
        viewModel.leave(now = 1_000, delayMillis = 300_000)
        viewModel.comeBack(now = 2_000, delayMillis = 300_000)
        viewModel.screenWentOff()
        assertTrue(viewModel.isLocked)
        assertTrue(viewModel.consumeUnlockPrompt())
    }

    @Test
    fun theScreenGoingOffWhileLockedDoesNotOpenASecondPrompt() {
        val viewModel = LockViewModel()
        viewModel.consumeUnlockPrompt()
        viewModel.screenWentOff()
        assertTrue(viewModel.isLocked)
        assertFalse(viewModel.consumeUnlockPrompt())
    }
}
