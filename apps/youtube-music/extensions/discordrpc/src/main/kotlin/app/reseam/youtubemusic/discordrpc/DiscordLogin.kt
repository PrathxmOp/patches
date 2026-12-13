// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("DiscordLogin")

package app.reseam.youtubemusic.discordrpc

import android.app.Activity
import android.widget.Toast
import app.reseam.runtime.Export
import app.reseam.youtube.core.AccountDialogTheme

@Export
fun show(activity: Activity) {
    if (DiscordAuth.isLoggedIn()) {
        val ui = AccountDialogTheme(activity)
        val user = DiscordRpcSettings.getUserName().ifBlank { "Discord user" }
        ui.showSignedInDialog(
            title = "Discord Account",
            username = user,
            description = "Your tracks are synced with this Discord account when the Discord app is unavailable.",
        ) {
            DiscordAuth.logOut()
            Toast.makeText(activity, "Signed out of Discord", Toast.LENGTH_SHORT).show()
        }
        return
    }
    DiscordLoginActivity.start(activity)
}
