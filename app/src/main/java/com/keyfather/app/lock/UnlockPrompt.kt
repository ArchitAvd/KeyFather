package com.keyfather.app.lock

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG
import android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal
import android.os.PowerManager
import com.keyfather.app.vault.storage.UnlockRequest

// Android only lets biometrics it rates as strong release a key, with the screen lock as backup.
private const val AUTHENTICATORS = BIOMETRIC_STRONG or DEVICE_CREDENTIAL

fun hasScreenLock(context: Context): Boolean =
    context.getSystemService(BiometricManager::class.java).canAuthenticate(AUTHENTICATORS) ==
        BiometricManager.BIOMETRIC_SUCCESS

fun isScreenOn(context: Context): Boolean = context.getSystemService(PowerManager::class.java).isInteractive

/**
 * Asks for the fingerprint, face or screen lock. The answer can arrive after a rotation, so the callbacks must
 * not depend on the screen that asked. [onClosed] tells whether the user closed the prompt or the phone did.
 */
fun showUnlockPrompt(
    context: Context,
    request: UnlockRequest,
    onAuthenticated: () -> Unit,
    onClosed: (byUser: Boolean) -> Unit,
) {
    val app = context.applicationContext
    BiometricPrompt
        .Builder(context)
        .setTitle("Unlock Keyfather")
        .setAllowedAuthenticators(AUTHENTICATORS)
        .build()
        .authenticate(
            BiometricPrompt.CryptoObject(request.cipher),
            CancellationSignal(),
            context.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onAuthenticated()

                override fun onAuthenticationError(
                    errorCode: Int,
                    message: CharSequence,
                ) {
                    // The screen going off is reported as if the user had cancelled.
                    onClosed(errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED && isScreenOn(app))
                }
            },
        )
}
