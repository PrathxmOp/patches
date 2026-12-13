// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("LastFmLogin")

package app.reseam.youtubemusic.scrobbling

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.text.InputType
import android.widget.Toast
import app.reseam.runtime.Export
import app.reseam.youtube.core.AccountDialogTheme
import app.reseam.youtube.core.MusicExtensionUtils
import app.reseam.youtube.core.matchParentWidth
import app.reseam.youtubemusic.scrobbling.lastfm.LastFM

private val LASTFM_ACCENT = Color.parseColor("#D51007")

@Export
fun show(activity: Activity) {
    val ui = AccountDialogTheme(activity)
    val existingUser = ScrobbleSettings.getLastfmUsername()
    val existingKey = ScrobbleSettings.getLastfmSessionKey()
    if (existingKey.isNotBlank() && existingUser.isNotBlank()) {
        ui.showSignedInDialog(
            title = "Last.fm Account",
            username = existingUser,
            description = "Your tracks are synced with this Last.fm account.",
        ) {
            ScrobbleSettings.clearLastfmSession()
            Toast.makeText(activity, "Signed out of Last.fm", Toast.LENGTH_SHORT).show()
        }
        return
    }

    val container = ui.container()
    container.addView(ui.subtitle("Sign in with your Last.fm username and password to scrobble tracks."))

    val userInput = ui.input(
        "Username or Email",
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
    )
    container.addView(userInput)

    val (passRow, passInput) = ui.secretInputRow("Password", topMarginDp = 10)
    container.addView(passRow)

    val statusText = ui.statusLabel()
    container.addView(statusText)

    val signInBtn = ui.primaryButton("Sign in to Last.fm", LASTFM_ACCENT).apply {
        matchParentWidth(ui.dp(12))
    }
    container.addView(signInBtn)

    val dialog = ui.applyCardBackground(
        AlertDialog.Builder(activity)
            .setTitle("Last.fm Sign In")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .create(),
    )

    signInBtn.setOnClickListener {
        val username = userInput.text.toString().trim()
        val password = passInput.text.toString()
        if (username.isEmpty() || password.isEmpty()) {
            statusText.setTextColor(ui.errorColor)
            statusText.text = "Please enter both username and password."
            return@setOnClickListener
        }
        signInBtn.isEnabled = false
        signInBtn.text = "Signing in..."
        statusText.setTextColor(ui.textSecondary)
        statusText.text = "Authenticating with Last.fm..."
        MusicExtensionUtils.runOnBackgroundThread {
            try {
                val session = LastFM.getMobileSession(username, password)
                ScrobbleSettings.saveLastfmSession(session.name, session.key)
                MusicExtensionUtils.runOnMainThread {
                    Toast.makeText(activity, "✓ Logged in as ${session.name}", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            } catch (ex: Throwable) {
                MusicExtensionUtils.logException({ "Last.fm login failed" }, ex)
                MusicExtensionUtils.runOnMainThread {
                    signInBtn.isEnabled = true
                    signInBtn.text = "Sign in to Last.fm"
                    statusText.setTextColor(ui.errorColor)
                    statusText.text = ex.message ?: "Authentication failed"
                }
            }
        }
    }

    dialog.show()
}
