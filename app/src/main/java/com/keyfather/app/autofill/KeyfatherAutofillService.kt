package com.keyfather.app.autofill

import android.app.PendingIntent
import android.content.Intent
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.Field
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.Presentations
import android.service.autofill.SaveCallback
import android.service.autofill.SaveRequest
import android.widget.RemoteViews

/**
 * Android asks this for suggestions when a login field is tapped in another app. It cannot open the vault, so it
 * only offers to: the suggestion leads to [AutofillActivity], where the user unlocks and chooses.
 */
class KeyfatherAutofillService : AutofillService() {
    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback,
    ) {
        val structure = request.fillContexts.lastOrNull()?.structure
        val place = structure?.let { readFillPlace(this, it) }
        callback.onSuccess(place?.let { suggestion(it) })
    }

    /** Never asked for, because no response says that anything should be saved. */
    override fun onSaveRequest(
        request: SaveRequest,
        callback: SaveCallback,
    ) = callback.onSuccess()

    private fun suggestion(place: FillPlace): FillResponse {
        // Drawn by Android inside the other app, so it says nothing about what is saved.
        val label =
            RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
                setTextViewText(android.R.id.text1, "Fill from Keyfather")
            }
        val dataset =
            Dataset
                .Builder(Presentations.Builder().setMenuPresentation(label).build())
                .setAuthentication(openChooser().intentSender)
        // Empty: the values follow only once the user has unlocked and chosen.
        listOfNotNull(place.fields.username, place.fields.password).forEach {
            dataset.setField(it, Field.Builder().build())
        }
        return FillResponse.Builder().addDataset(dataset.build()).build()
    }

    /** Mutable because Android adds the other app's screen to it. It can open only this one screen. */
    private fun openChooser() =
        PendingIntent.getActivity(
            this,
            0,
            Intent(this, AutofillActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )
}
