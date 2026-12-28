package com.keyfather.app.autofill

import android.app.assist.AssistStructure
import android.app.assist.AssistStructure.ViewNode
import android.content.Context
import android.content.pm.PackageManager
import android.view.View
import android.view.autofill.AutofillId
import com.keyfather.app.R
import java.security.MessageDigest

/** The fields to fill and where they are. */
class FillPlace(
    val fields: LoginFields<AutofillId>,
    val target: FillTarget,
    /** For showing only: any app can choose any name. */
    val name: String,
)

/** Reads what Android tells about the screen in the other app. Null if there is no login to fill in. */
fun readFillPlace(
    context: Context,
    structure: AssistStructure,
): FillPlace? {
    // Android itself fills this in, so an app cannot pretend to be another one here.
    val packageName = structure.activityComponent.packageName
    if (packageName == context.packageName) return null
    val screen =
        buildList {
            repeat(structure.windowNodeCount) { addFields(structure.getWindowNodeAt(it).rootViewNode, null) }
        }
    val fields = findLoginFields(screen) ?: return null
    val signature = readSignature(context.packageManager, packageName)
    val target = fillTarget(packageName, signature, fields.site, trustedBrowsers(context)) ?: return null
    val name = if (target is FillTarget.Website) target.host else appName(context.packageManager, packageName)
    return FillPlace(fields, target, name)
}

private fun MutableList<ScreenField<AutofillId>>.addFields(
    node: ViewNode,
    parentSite: WebSite?,
) {
    if (node.visibility != View.VISIBLE) return
    // Often given only once, for the whole page.
    val site = node.webDomain?.takeIf { it.isNotEmpty() }?.let { WebSite(node.webScheme, it) } ?: parentSite
    val id = node.autofillId
    if (id != null && node.autofillType == View.AUTOFILL_TYPE_TEXT && node.isEnabled) {
        val html =
            node.htmlInfo
                ?.attributes
                .orEmpty()
                .associate { it.first.lowercase() to it.second }
        add(
            ScreenField(
                id = id,
                hints = node.autofillHints.orEmpty().toList() + listOfNotNull(html["autocomplete"]),
                inputType = node.inputType,
                htmlType = html["type"],
                names = listOfNotNull(node.idEntry, node.hint, html["name"], html["id"], html["label"], html["placeholder"]),
                isFocused = node.isFocused,
                site = site,
            ),
        )
    }
    repeat(node.childCount) { addFields(node.getChildAt(it), site) }
}

private fun trustedBrowsers(context: Context): TrustedBrowsers =
    context.resources
        .openRawResource(R.raw.browsers)
        .bufferedReader()
        .useLines(::TrustedBrowsers)

private fun readSignature(
    packages: PackageManager,
    packageName: String,
): AppSignature? {
    val info =
        try {
            packages.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
        } catch (_: PackageManager.NameNotFoundException) {
            null
        } ?: return null
    val current = info.apkContentsSigners.orEmpty().map { fingerprint(it.toByteArray()) }
    if (current.isEmpty()) return null
    // An app with several signers is the same app only if all of them signed it.
    if (info.hasMultipleSigners()) return AppSignature(current.sorted().joinToString("+"))
    val history = info.signingCertificateHistory.orEmpty().map { fingerprint(it.toByteArray()) }
    return AppSignature(current.single(), current.toSet() + history)
}

private fun fingerprint(certificate: ByteArray) = MessageDigest.getInstance("SHA-256").digest(certificate).toHexString()

private fun appName(
    packages: PackageManager,
    packageName: String,
): String =
    try {
        packages.getApplicationLabel(packages.getApplicationInfo(packageName, 0)).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        packageName
    }
