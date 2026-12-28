package com.keyfather.app.vault

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle

private const val CLEAR_JOB_ID = 1

/**
 * Copies passwords and has them cleared again, in two ways. The timer is on time, but stops when Android
 * freezes or closes the app. The job still runs then, but Android may start it late.
 */
class PasswordClipboard(
    private val scheduleJob: (delayMillis: Long) -> Boolean,
    private val startTimer: (delayMillis: Long) -> Unit,
    private val put: (password: String) -> Unit,
) {
    /** False if the clearing could not be arranged. Nothing is copied then. */
    fun copy(
        password: String,
        clearAfterMillis: Long,
    ): Boolean {
        if (!scheduleJob(clearAfterMillis)) return false
        startTimer(clearAfterMillis)
        put(password)
        return true
    }
}

/** Copies [password] and has the clipboard cleared after [clearAfterMillis]. False if it was not copied. */
fun copyPassword(
    context: Context,
    password: String,
    clearAfterMillis: Long,
): Boolean {
    // The timer can outlive the screen, so it must not hold on to it.
    val app = context.applicationContext
    return PasswordClipboard(
        scheduleJob = { scheduleClearJob(app, it) },
        startTimer = { ClearTimer.start(app, it) },
        put = { putOnClipboard(app, it) },
    ).copy(password, clearAfterMillis)
}

/** Replaces any earlier job. A deadline would not help: Android ignores it for a job with only a delay. */
private fun scheduleClearJob(
    context: Context,
    delayMillis: Long,
): Boolean {
    val job =
        JobInfo
            .Builder(CLEAR_JOB_ID, ComponentName(context, ClearClipboardService::class.java))
            .setMinimumLatency(delayMillis)
            .build()
    return context.getSystemService(JobScheduler::class.java).schedule(job) == JobScheduler.RESULT_SUCCESS
}

/** Account IDs are not secret, so they stay until something else is copied. */
fun copyUsername(
    context: Context,
    username: String,
) = context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Account ID", username))

private fun putOnClipboard(
    context: Context,
    password: String,
) {
    val clip = ClipData.newPlainText("Password", password)
    // Keeps the password out of the preview Android shows after copying.
    clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
}

/** One for the whole app, so that copying again restarts it. */
private object ClearTimer {
    private val handler by lazy { Handler(Looper.getMainLooper()) }

    fun start(
        context: Context,
        delayMillis: Long,
    ) {
        cancel()
        handler.postDelayed(
            {
                context.getSystemService(ClipboardManager::class.java).clearPrimaryClip()
                // Otherwise it would later clear something the user copied since.
                context.getSystemService(JobScheduler::class.java).cancel(CLEAR_JOB_ID)
            },
            delayMillis,
        )
    }

    fun cancel() = handler.removeCallbacksAndMessages(null)
}

/**
 * Empties the clipboard. It cannot check first that the password is still there, because
 * Android does not let an app read the clipboard while another app is in use.
 */
class ClearClipboardService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        ClearTimer.cancel()
        getSystemService(ClipboardManager::class.java).clearPrimaryClip()
        return false
    }

    override fun onStopJob(params: JobParameters): Boolean = true
}
