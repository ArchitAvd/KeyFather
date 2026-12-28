package com.keyfather.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.view.autofill.AutofillManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.architavd.designsystem.theme.AppTheme
import com.architavd.designsystem.theme.PreferencesThemeStore
import com.architavd.designsystem.theme.ThemeViewModel
import com.architavd.designsystem.theme.isDark
import com.keyfather.app.backup.BackupViewModel
import com.keyfather.app.backup.UriBackupDocument
import com.keyfather.app.lock.LockScreen
import com.keyfather.app.lock.LockViewModel
import com.keyfather.app.lock.PrivacyCover
import com.keyfather.app.lock.hasScreenLock
import com.keyfather.app.lock.showUnlockPrompt
import com.keyfather.app.settings.PreferencesSettingsStore
import com.keyfather.app.settings.SettingsViewModel
import com.keyfather.app.vault.VaultOwner
import com.keyfather.app.vault.VaultScreen
import com.keyfather.app.vault.VaultViewModel
import com.keyfather.app.vault.storage.KeystorePhoneKey
import com.keyfather.app.vault.storage.PrivateVaultFile
import com.keyfather.app.vault.storage.VaultStore
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val lockViewModel: LockViewModel by viewModels()
    private val vaultViewModel: VaultViewModel by viewModels {
        viewModelFactory {
            initializer { VaultViewModel(VaultStore(PrivateVaultFile(this@MainActivity), KeystorePhoneKey())) }
        }
    }
    private val backupViewModel: BackupViewModel by viewModels {
        viewModelFactory {
            initializer { BackupViewModel() }
        }
    }
    private val themeViewModel: ThemeViewModel by viewModels {
        viewModelFactory {
            initializer { ThemeViewModel(PreferencesThemeStore(this@MainActivity)) }
        }
    }
    private val settingsViewModel: SettingsViewModel by viewModels {
        viewModelFactory {
            initializer { SettingsViewModel(PreferencesSettingsStore(this@MainActivity)) }
        }
    }

    private var hasScreenLock by mutableStateOf(true)
    private var autofillOn by mutableStateOf(false)
    private var hasFocus by mutableStateOf(true)

    private val placeForExport =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            backupViewModel.finishExport(uri?.let { UriBackupDocument(this, it) })
        }
    private val fileToImport =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            backupViewModel.choose(uri?.let { UriBackupDocument(this, it) })
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Blocks screenshots and hides the app's preview in the recent-apps list.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
        // Keeps what is on screen from the phone's autofill service. AppTextField does the same for typing.
        window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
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
            // Done here because after a rotation the prompt still answers to the activity that opened it.
            if (lockViewModel.shouldClose) {
                LaunchedEffect(Unit) { finishAndRemoveTask() }
            }
            if (backupViewModel.needsPlace) {
                LaunchedEffect(Unit) {
                    backupViewModel.placeRequested()
                    openPicker(placeForExport, "keyfather-${LocalDate.now()}.keyfather")
                }
            }
            AppTheme(theme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    if (lockViewModel.isLocked) {
                        LockScreen(
                            hasScreenLock = hasScreenLock,
                            problem = vaultViewModel.problem,
                            onSetUpScreenLock = ::openSecuritySettings,
                            onStartOver = {
                                vaultViewModel.startOver()
                                unlock()
                            },
                            modifier = Modifier.padding(padding),
                        )
                    } else {
                        VaultScreen(
                            viewModel = vaultViewModel,
                            backup = backupViewModel,
                            onChooseImportFile = { openPicker(fileToImport, arrayOf("*/*")) },
                            autofillOn = autofillOn,
                            onAutofillChange = ::changeAutofill,
                            settings = settingsViewModel.settings,
                            onSettingsChange = settingsViewModel::update,
                            theme = theme,
                            onThemeChange = themeViewModel::update,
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
        // The phone may have taken the prompt away without the app ever leaving the screen.
        if (hasFocus) promptIfNeeded()
    }

    override fun onResume() {
        super.onResume()
        // Checked on every resume: the user may have just added or removed a screen lock.
        hasScreenLock = hasScreenLock(this)
        autofillOn = getSystemService(AutofillManager::class.java)?.hasEnabledAutofillServices() == true
        promptIfNeeded()
    }

    override fun onStop() {
        super.onStop()
        // Lock when the app leaves the screen, but not for a screen rotation.
        if (!isChangingConfigurations) {
            lockViewModel.lockOnLeave()
            closeVault()
        }
    }

    private fun closeVault() {
        vaultViewModel.close()
        backupViewModel.lock()
    }

    private fun promptIfNeeded() {
        if (hasScreenLock && lockViewModel.consumeUnlockPrompt()) unlock()
    }

    private fun unlock() {
        // Null when the vault cannot be opened. The lock screen then says why.
        val request = vaultViewModel.prepareUnlock() ?: return
        // Held by the callbacks so that a result arriving after a rotation still counts.
        val lock = lockViewModel
        val vault = vaultViewModel
        val backup = backupViewModel
        showUnlockPrompt(
            context = this,
            request = request,
            onAuthenticated = {
                VaultOwner.take(vault) {
                    lock.lockOnLeave()
                    vault.close()
                    backup.lock()
                }
                // The success alone is not trusted: the logins have to decrypt too.
                if (vault.open(request)) lock.unlock()
            },
            onClosed = lock::promptClosed,
        )
    }

    private fun <T> openPicker(
        picker: ActivityResultLauncher<T>,
        input: T,
    ) {
        try {
            picker.launch(input)
        } catch (_: ActivityNotFoundException) {
            backupViewModel.pickerMissing()
        }
    }

    /** Only Android can turn autofill on, and it asks the user on a screen of its own. Turning it off needs no screen. */
    private fun changeAutofill(on: Boolean) {
        if (on) {
            openAutofillChoice()
        } else {
            getSystemService(AutofillManager::class.java)?.disableAutofillServices()
            autofillOn = false
        }
    }

    private fun openAutofillChoice() {
        val choice = Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE, "package:$packageName".toUri())
        try {
            startActivity(choice)
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun openSecuritySettings() {
        startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
    }
}
