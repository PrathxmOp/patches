// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.youtubemusic.scrobbling

import android.content.Context
import app.reseam.youtube.core.MusicExtensionUtils
import app.reseam.youtubemusic.settings.YouTubeMusicSettings

object ScrobbleSettings {
    private const val PREFS_NAME = "reseam_ytmusic_scrobble_auth"
    private const val KEY_SESSION = "lastfm_session_key"
    private const val KEY_USERNAME = "lastfm_username"
    private const val KEY_LB_TOKEN = "listenbrainz_token"
    private const val KEY_LB_USERNAME = "listenbrainz_username"

    private fun prefs() = MusicExtensionUtils.getContext()?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @JvmStatic fun isListenBrainzEnabled(): Boolean = YouTubeMusicSettings.listenbrainzScrobbling.value
    @JvmStatic fun isListenBrainzNowPlayingEnabled(): Boolean = YouTubeMusicSettings.listenbrainzNowPlaying.value
    @JvmStatic fun getListenBrainzToken(): String = prefs()?.getString(KEY_LB_TOKEN, "") ?: ""
    @JvmStatic fun getListenBrainzUsername(): String = prefs()?.getString(KEY_LB_USERNAME, "") ?: ""

    @JvmStatic
    fun saveListenBrainzAuth(username: String, token: String) {
        prefs()?.edit()
            ?.putString(KEY_LB_USERNAME, username)
            ?.putString(KEY_LB_TOKEN, token)
            ?.apply()
    }

    @JvmStatic
    fun clearListenBrainzAuth() {
        prefs()?.edit()
            ?.remove(KEY_LB_USERNAME)
            ?.remove(KEY_LB_TOKEN)
            ?.apply()
    }
    @JvmStatic fun getListenBrainzApiUrl(): String = YouTubeMusicSettings.listenbrainzApiUrl.value
    @JvmStatic fun getListenBrainzDefaultApiUrl(): String = "https://api.listenbrainz.org/"
    @JvmStatic fun getListenBrainzDelaySeconds(): Int = YouTubeMusicSettings.listenbrainzDelaySeconds.value.toInt()
    @JvmStatic fun getListenBrainzDelayPercent(): Int = YouTubeMusicSettings.listenbrainzDelayPercent.value.toInt()
    @JvmStatic fun getListenBrainzMinDuration(): Int = YouTubeMusicSettings.listenbrainzMinSongDuration.value.toInt()

    @JvmStatic fun isLastfmEnabled(): Boolean = YouTubeMusicSettings.lastfmScrobbling.value
    @JvmStatic fun isLastfmNowPlayingEnabled(): Boolean = YouTubeMusicSettings.lastfmNowPlaying.value
    @JvmStatic fun isLastfmLoveOnLike(): Boolean = YouTubeMusicSettings.lastfmLoveOnLike.value
    @JvmStatic fun getLastfmDelaySeconds(): Int = YouTubeMusicSettings.lastfmDelaySeconds.value.toInt()
    @JvmStatic fun getLastfmDelayPercent(): Int = YouTubeMusicSettings.lastfmDelayPercent.value.toInt()
    @JvmStatic fun getLastfmMinDuration(): Int = YouTubeMusicSettings.lastfmMinSongDuration.value.toInt()

    @JvmStatic fun isMetadataCleanupEnabled(): Boolean = YouTubeMusicSettings.scrobblingMetadataCleanup.value
    @JvmStatic fun isGuessAlbumEnabled(): Boolean = YouTubeMusicSettings.scrobblingGuessAlbum.value
    @JvmStatic fun isParseTitleEnabled(): Boolean = YouTubeMusicSettings.scrobblingParseTitle.value
    @JvmStatic fun getCustomRegex(): String = YouTubeMusicSettings.scrobblingCustomRegex.value

    @JvmStatic
    fun getLastfmSessionKey(): String = prefs()?.getString(KEY_SESSION, "") ?: ""

    @JvmStatic
    fun getLastfmUsername(): String = prefs()?.getString(KEY_USERNAME, "") ?: ""

    @JvmStatic
    fun saveLastfmSession(username: String, sessionKey: String) {
        prefs()?.edit()
            ?.putString(KEY_USERNAME, username)
            ?.putString(KEY_SESSION, sessionKey)
            ?.apply()
    }

    @JvmStatic
    fun clearLastfmSession() {
        prefs()?.edit()
            ?.remove(KEY_USERNAME)
            ?.remove(KEY_SESSION)
            ?.apply()
    }
}
