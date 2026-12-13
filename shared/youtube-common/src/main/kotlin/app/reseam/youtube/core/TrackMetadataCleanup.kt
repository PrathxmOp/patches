// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.youtube.core

import java.util.regex.Pattern

object TrackMetadataCleanup {
    private val REMASTERED = Pattern.compile(
        "(?i)\\s*[（(\\[](\\d{4}\\s+)?remaster(ed)?(\\s+\\d{4})?[）)\\]]",
    )

    private val TITLE_CLUTTER = arrayOf(
        Pattern.compile("(?i)\\s*[（(\\[](official\\s+)?(video|audio|music\\s+video|lyric\\s+video|visualizer)[）)\\]]"),
        REMASTERED,
        Pattern.compile("(?i)\\s*[（(\\[]live(\\s+at\\s+.*|\\s+\\d{4})?[）)\\]]"),
        Pattern.compile("(?i)\\s*[（(\\[](mono|stereo|hq|hd)[）)\\]]"),
    )

    private val TOPIC_CHANNEL = Pattern.compile("(?i)\\s*-\\s*topic$")
    private val WHITESPACE = Pattern.compile("\\s+")

    @JvmStatic
    fun removeTitleClutter(title: String): String {
        var clean = title
        for (pattern in TITLE_CLUTTER) {
            clean = pattern.matcher(clean).replaceAll("")
        }
        return clean
    }

    @JvmStatic
    fun removeArtistClutter(artist: String): String = TOPIC_CHANNEL.matcher(artist).replaceAll("")

    @JvmStatic
    fun removeAlbumClutter(album: String): String = REMASTERED.matcher(album).replaceAll("")

    @JvmStatic
    fun normalizeWhitespace(text: String): String = WHITESPACE.matcher(text).replaceAll(" ").trim()
}
