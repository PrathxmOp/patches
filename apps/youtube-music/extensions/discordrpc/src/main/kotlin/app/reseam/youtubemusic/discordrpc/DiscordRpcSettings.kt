// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.youtubemusic.discordrpc

import android.content.Context
import app.reseam.youtube.core.MusicExtensionUtils
import app.reseam.youtubemusic.settings.YouTubeMusicSettings

object DiscordRpcSettings {
    private const val PREFS_NAME = "reseam_ytmusic_discord_auth"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_TOKEN_EXPIRY = "token_expiry"
    private const val KEY_LOGIN_STATE = "login_state"
    private const val KEY_LOGIN_VERIFIER = "login_verifier"
    private const val KEY_USER_NAME = "user_name"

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

    @JvmStatic fun getAccessToken(): String = prefs()?.getString(KEY_ACCESS_TOKEN, "") ?: ""
    @JvmStatic fun setAccessToken(v: String) { prefs()?.edit()?.putString(KEY_ACCESS_TOKEN, v)?.apply() }

    @JvmStatic fun getRefreshToken(): String = prefs()?.getString(KEY_REFRESH_TOKEN, "") ?: ""
    @JvmStatic fun setRefreshToken(v: String) { prefs()?.edit()?.putString(KEY_REFRESH_TOKEN, v)?.apply() }

    @JvmStatic fun getTokenExpiry(): Long = prefs()?.getLong(KEY_TOKEN_EXPIRY, 0L) ?: 0L
    @JvmStatic fun setTokenExpiry(v: Long) { prefs()?.edit()?.putLong(KEY_TOKEN_EXPIRY, v)?.apply() }

    @JvmStatic fun getLoginState(): String = prefs()?.getString(KEY_LOGIN_STATE, "") ?: ""
    @JvmStatic fun setLoginState(v: String) { prefs()?.edit()?.putString(KEY_LOGIN_STATE, v)?.apply() }

    @JvmStatic fun getLoginVerifier(): String = prefs()?.getString(KEY_LOGIN_VERIFIER, "") ?: ""
    @JvmStatic fun setLoginVerifier(v: String) { prefs()?.edit()?.putString(KEY_LOGIN_VERIFIER, v)?.apply() }

    @JvmStatic fun getUserName(): String = prefs()?.getString(KEY_USER_NAME, "") ?: ""
    @JvmStatic fun setUserName(v: String) { prefs()?.edit()?.putString(KEY_USER_NAME, v)?.apply() }

    @JvmStatic
    fun clearLoginTemp() {
        prefs()?.edit()?.remove(KEY_LOGIN_STATE)?.remove(KEY_LOGIN_VERIFIER)?.apply()
    }

    @JvmStatic
    fun clearAuth() {
        prefs()?.edit()
            ?.remove(KEY_ACCESS_TOKEN)
            ?.remove(KEY_REFRESH_TOKEN)
            ?.remove(KEY_TOKEN_EXPIRY)
            ?.remove(KEY_USER_NAME)
            ?.apply()
    }
}
