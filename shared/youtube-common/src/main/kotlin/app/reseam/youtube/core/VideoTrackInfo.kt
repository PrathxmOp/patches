// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.youtube.core

import app.reseam.bundle.Logger
import app.reseam.runtime.Export
import java.util.concurrent.CopyOnWriteArrayList

object VideoTrackInfo {
    fun interface VideoIdListener {
        fun onVideoIdChanged(videoId: String)
    }

    @Volatile
    private var currentVideoId: String = ""

    @Volatile
    private var currentVideoLengthMs: Long = 0L

    private val listeners = CopyOnWriteArrayList<VideoIdListener>()

    @JvmStatic
    @Export
    fun setVideoId(videoId: String?) {
        val next = videoId?.trim().orEmpty()
        if (next.isEmpty() || next == currentVideoId) return
        currentVideoId = next
        for (listener in listeners) {
            try {
                listener.onVideoIdChanged(next)
            } catch (ex: Throwable) {
                Logger.error(ex) { "VideoIdListener failed" }
            }
        }
    }

    @JvmStatic
    @Export
    fun setVideoLength(lengthMs: Long) {
        if (lengthMs >= 0L) {
            currentVideoLengthMs = lengthMs
        }
    }

    @JvmStatic
    fun getVideoId(): String = currentVideoId

    @JvmStatic
    fun getVideoLength(): Long = currentVideoLengthMs

    @JvmStatic
    fun addVideoIdListener(listener: VideoIdListener) {
        listeners.addIfAbsent(listener)
    }
}
