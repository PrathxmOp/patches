// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("ListenBrainzAuth")

package app.reseam.youtubemusic.scrobbling

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import app.reseam.runtime.Export
import app.reseam.youtube.core.AccountDialogTheme
import app.reseam.youtube.core.MusicExtensionUtils
import app.reseam.youtubemusic.scrobbling.listenbrainz.ListenBrainz

private const val LISTENBRAINZ_SETTINGS_URL = "https://listenbrainz.org/settings/"
private val LISTENBRAINZ_ACCENT = Color.parseColor("#EB743B")

@Export
fun showAccount(activity: Activity) {
    val ui = AccountDialogTheme(activity)
    val existingToken = ScrobbleSettings.getListenBrainzToken()
    val existingUser = ScrobbleSettings.getListenBrainzUsername()
    if (existingToken.isNotBlank() && existingUser.isNotBlank()) {
        ui.showSignedInDialog(
            title = "ListenBrainz Account",
            username = existingUser,
            description = "Your tracks are being scrobbled to this ListenBrainz account.",
        ) {
            ScrobbleSettings.clearListenBrainzAuth()
            Toast.makeText(activity, "Signed out of ListenBrainz", Toast.LENGTH_SHORT).show()
        }
        return
    }

    val container = ui.container()
    container.addView(ui.subtitle("Paste your ListenBrainz user token to sign in. Your token stays hidden."))

    val (tokenRow, tokenInput) = ui.secretInputRow("User token")
    container.addView(tokenRow)

    val statusText = ui.statusLabel()
    container.addView(statusText)

    val btnRow = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = ui.dp(12) }
    }

    val getTokenBtn = ui.secondaryButton("Get token").apply {
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            rightMargin = ui.dp(8)
        }
        setOnClickListener {
            try {
                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LISTENBRAINZ_SETTINGS_URL)))
            } catch (_: Throwable) {
                Toast.makeText(activity, "Could not open browser", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val verifyBtn = ui.primaryButton("Verify & Sign in", LISTENBRAINZ_ACCENT).apply {
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f)
    }

    btnRow.addView(getTokenBtn)
    btnRow.addView(verifyBtn)
    container.addView(btnRow)

    val dialog = ui.applyCardBackground(
        AlertDialog.Builder(activity)
            .setTitle("ListenBrainz Sign In")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .create(),
    )

    verifyBtn.setOnClickListener {
        val token = tokenInput.text.toString().trim()
        if (token.isEmpty()) {
            statusText.setTextColor(ui.errorColor)
            statusText.text = "Please paste your ListenBrainz user token."
            return@setOnClickListener
        }
        verifyBtn.isEnabled = false
        verifyBtn.text = "Verifying..."
        statusText.setTextColor(ui.textSecondary)
        statusText.text = "Checking token with ListenBrainz..."
        MusicExtensionUtils.runOnBackgroundThread {
            try {
                val user = ListenBrainz.fetchUsername(token)
                MusicExtensionUtils.runOnMainThread {
                    if (!user.isNullOrBlank()) {
                        ScrobbleSettings.saveListenBrainzAuth(user, token)
                        Toast.makeText(activity, "✓ Logged in as $user", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    } else {
                        verifyBtn.isEnabled = true
                        verifyBtn.text = "Verify & Sign in"
                        statusText.setTextColor(ui.errorColor)
                        statusText.text = "Invalid token. Please check and try again."
                    }
                }
            } catch (ex: Throwable) {
                MusicExtensionUtils.runOnMainThread {
                    verifyBtn.isEnabled = true
                    verifyBtn.text = "Verify & Sign in"
                    statusText.setTextColor(ui.errorColor)
                    statusText.text = ex.message ?: "Network error"
                }
            }
        }
    }

    dialog.show()
}
