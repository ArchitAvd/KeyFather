package com.keyfather.app.autofill

import android.app.assist.AssistStructure
import android.content.Intent
import android.os.Bundle
import android.service.autofill.Dataset
import android.service.autofill.Field
import android.view.View
import android.view.WindowManager
import android.view.autofill.AutofillManager
import android.view.autofill.AutofillValue
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.architavd.designsystem.theme.AppTheme
import com.architavd.designsystem.theme.PreferencesThemeStore
import com.keyfather.app.lock.PrivacyCover
import com.keyfather.app.lock.showUnlockPrompt
import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.storage.KeystorePhoneKey
import com.keyfather.app.vault.storage.PrivateVaultFile
import com.keyfather.app.vault.storage.VaultStore

/** Opens over another app to unlock the vault and choose the login that goes into its fields. */
class AutofillActivity : ComponentActivity() {
    private val viewModel: AutofillViewModel by viewModels {
        viewModelFactory {
            initializer { AutofillViewModel(VaultStore(PrivateVaultFile(this@AutofillActivity), KeystorePhoneKey())) }
        }
    }
    private var hasFocus by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // What the other app gets unless a login is chosen.
        setResult(RESULT_CANCELED)
        val structure = intent.getParcelableExtra(AutofillManager.EXTRA_ASSIST_STRUCTURE, AssistStructure::class.java)
        val place = structure?.let { readFillPlace(this, it) }
        if (place == null) {
            finish()
            return
        }
        // The same protections as in MainActivity.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
        window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        enableEdgeToEdge()
        val theme = PreferencesThemeStore(this).load()
        setContent {
            if (viewModel.isDone) {
                LaunchedEffect(Unit) { finish() }
            }
            AppTheme(theme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    ChooseLoginScreen(
                        logins = viewModel.logins?.filter { valuesFor(it, place).isNotEmpty() },
                        problem = viewModel.problem,
                        target = place.target,
                        name = place.name,
                        onChoose = { login, isNew ->
                            if (isNew) viewModel.remember(login, place.target)
                            fill(login, place)
                        },
                        onCancel = ::finish,
                        modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
                    )
                }
                if (!hasFocus) {
                    PrivacyCover()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (isFinishing) return
        val request = viewModel.prepareUnlock() ?: return
        // Not the activity itself, because a rotation replaces it while the prompt stays open.
        val vault = viewModel
        showUnlockPrompt(
            context = this,
            request = request,
            onAuthenticated = { vault.open(request) },
            onClosed = { vault.close() },
        )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        this.hasFocus = hasFocus
    }

    override fun onStop() {
        super.onStop()
        // There is no delay here: once it is off the screen, the user has to start again from the other app.
        if (!isChangingConfigurations) {
            viewModel.close()
            finish()
        }
    }

    private fun valuesFor(
        login: Credential,
        place: FillPlace,
    ) = listOfNotNull(
        place.fields.username
            ?.takeIf { login.username.isNotEmpty() }
            ?.let { it to login.username },
        place.fields.password
            ?.takeIf { login.password.isNotEmpty() }
            ?.let { it to login.password },
    )

    private fun fill(
        login: Credential,
        place: FillPlace,
    ) {
        val dataset = Dataset.Builder()
        valuesFor(login, place).forEach { (id, value) ->
            dataset.setField(id, Field.Builder().setValue(AutofillValue.forText(value)).build())
        }
        val result =
            Intent()
                .putExtra(AutofillManager.EXTRA_AUTHENTICATION_RESULT, dataset.build())
                // Used once and then forgotten, so that filling again needs unlocking again.
                .putExtra(AutofillManager.EXTRA_AUTHENTICATION_RESULT_EPHEMERAL_DATASET, true)
        setResult(RESULT_OK, result)
        finish()
    }
}
