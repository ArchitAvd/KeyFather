package com.keyfather.app

import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK
import android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import android.hardware.biometrics.BiometricPrompt
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.keyfather.app.lock.LockScreen
import com.keyfather.app.lock.LockViewModel
import com.keyfather.app.lock.PrivacyCover
import com.keyfather.app.theme.KeyfatherTheme
import com.keyfather.app.theme.PreferencesThemeStore
import com.keyfather.app.theme.ThemeViewModel
import com.keyfather.app.theme.isDark
import com.keyfather.app.vault.VaultScreen
import com.keyfather.app.vault.VaultViewModel

// Fingerprint or face (whichever the phone offers to apps), with the screen lock as backup.
private const val AUTHENTICATORS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

class MainActivity : ComponentActivity() {
    private val lockViewModel: LockViewModel by viewModels()
    private val vaultViewModel: VaultViewModel by viewModels()
    private val themeViewModel: ThemeViewModel by viewModels {
        viewModelFactory {
            initializer { ThemeViewModel(PreferencesThemeStore(this@MainActivity)) }
        }
    }
    private var hasScreenLock by mutableStateOf(true)
    private var hasFocus by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Blocks screenshots and hides the app's preview in the recent-apps list.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
        enableEdgeToEdge()
        setContent {
            val theme = themeViewModel.settings
            val dark = theme.mode.isDark()
            // The app's mode can differ from the phone's, so the system bar icons have to follow it.
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            KeyfatherTheme(theme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    if (lockViewModel.isLocked) {
                        LockScreen(
                            hasScreenLock = hasScreenLock,
                            onUnlock = ::showUnlockPrompt,
                            onSetUpScreenLock = ::openSecuritySettings,
                            modifier = Modifier.padding(padding),
                        )
                    } else {
                        VaultScreen(
                            viewModel = vaultViewModel,
                            theme = theme,
                            onThemeChange = themeViewModel::update,
                            onLock = lockViewModel::lock,
                            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
                        )
                    }
                }
                if (!hasFocus) {
                    PrivacyCover()
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // FLAG_SECURE does not hide the live window during the swipe-up gesture, so cover it.
        this.hasFocus = hasFocus
    }

    override fun onResume() {
        super.onResume()
        // Checked on every resume: the user may have just added or removed a screen lock.
        hasScreenLock =
            getSystemService(BiometricManager::class.java).canAuthenticate(AUTHENTICATORS) ==
            BiometricManager.BIOMETRIC_SUCCESS
        if (lockViewModel.consumeUnlockPrompt() && hasScreenLock) {
            showUnlockPrompt()
        }
    }

    override fun onStop() {
        super.onStop()
        // Lock when the app leaves the screen, but not for a screen rotation.
        if (!isChangingConfigurations) {
            lockViewModel.lockOnLeave()
        }
    }

    private fun showUnlockPrompt() {
        // Held by the callback so that a result arriving after a rotation still counts.
        val viewModel = lockViewModel
        BiometricPrompt
            .Builder(this)
            .setTitle("Unlock Keyfather")
            .setAllowedAuthenticators(AUTHENTICATORS)
            .build()
            .authenticate(
                CancellationSignal(),
                mainExecutor,
                // Errors and cancels need no handling: the lock screen is already underneath.
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        viewModel.unlock()
                    }
                },
            )
    }

    private fun openSecuritySettings() {
        startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
    }
}
