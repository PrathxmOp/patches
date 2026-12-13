// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.youtubemusic.discordrpc

import android.content.Context
import app.reseam.youtube.core.MusicExtensionUtils
import app.reseam.youtubemusic.settings.YouTubeMusicSettings
import java.util.UUID

object DiscordRpcSettings {
    private const val PREFS_NAME = "reseam_ytmusic_discord_auth"
    private const val KEY_TOKEN = "discord_token"
    private const val KEY_USERNAME = "discord_username"

    private fun prefs() = MusicExtensionUtils.getContext()?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @JvmStatic fun isEnabled(): Boolean = YouTubeMusicSettings.discordRpcEnabled.value
    @JvmStatic fun showTimestamps(): Boolean = YouTubeMusicSettings.discordRpcShowTimestamps.value
    @JvmStatic fun showAlbum(): Boolean = YouTubeMusicSettings.discordRpcShowAlbum.value
    @JvmStatic fun showButtons(): Boolean = YouTubeMusicSettings.discordRpcShowButtons.value
    @JvmStatic fun hideWhenPaused(): Boolean = YouTubeMusicSettings.discordRpcHideWhenPaused.value
    @JvmStatic fun metadataCleanup(): Boolean = YouTubeMusicSettings.discordRpcMetadataCleanup.value
    @JvmStatic fun getDetailsTemplate(): String = YouTubeMusicSettings.discordRpcDetailsTemplate.value
    @JvmStatic fun getStateTemplate(): String = YouTubeMusicSettings.discordRpcStateTemplate.value
    @JvmStatic fun getButtonLabel(): String = YouTubeMusicSettings.discordRpcButtonLabel.value

    @JvmStatic
    fun getToken(): String = prefs()?.getString(KEY_TOKEN, "") ?: ""

    @JvmStatic
    fun getUsername(): String = prefs()?.getString(KEY_USERNAME, "") ?: ""

    @JvmStatic
    fun saveAuth(token: String, username: String = "") {
        prefs()?.edit()
            ?.putString(KEY_TOKEN, token)
            ?.putString(KEY_USERNAME, username)
            ?.apply()
    }

    @JvmStatic
    fun clearAuth() {
        prefs()?.edit()
            ?.remove(KEY_TOKEN)
            ?.remove(KEY_USERNAME)
            ?.apply()
    }

    @JvmStatic
    fun getOrCreatePersistentId(key: String): String {
        val p = prefs() ?: return UUID.randomUUID().toString()
        val existing = p.getString(key, "")
        if (!existing.isNullOrEmpty()) return existing
        val created = UUID.randomUUID().toString()
        p.edit().putString(key, created).apply()
        return created
    }
}
