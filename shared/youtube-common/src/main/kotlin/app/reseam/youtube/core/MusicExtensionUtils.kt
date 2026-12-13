// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.youtube.core

import android.content.Context
import android.os.Handler
import android.os.Looper
import app.reseam.bundle.Logger
import java.util.LinkedHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

object MusicExtensionUtils {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val bgExecutor: ExecutorService = Executors.newCachedThreadPool()

    @JvmStatic
    fun getContext(): Context? = try {
        YouTubeContext.applicationContext
    } catch (_: Throwable) {
        null
    }

    @JvmStatic
    fun getAppVersionName(): String {
        val ctx = getContext() ?: return "unknown"
        return try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "unknown"
        } catch (_: Throwable) {
            "unknown"
        }
    }

    @JvmStatic
    fun getPatchesReleaseVersion(): String = "1.0.0"

    @JvmStatic
    fun verifyOnMainThread() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            throw IllegalStateException("Must be called on main thread")
        }
    }

    @JvmStatic
    fun verifyOffMainThread() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            throw IllegalStateException("Must be called off main thread")
        }
    }

    @JvmStatic
    fun runOnMainThread(r: Runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run()
        } else {
            mainHandler.post(r)
        }
    }

    @JvmStatic
    fun runOnMainThreadNowOrLater(r: Runnable) = runOnMainThread(r)

    @JvmStatic
    fun runOnBackgroundThread(r: Runnable) {
        bgExecutor.execute(r)
    }

    @JvmStatic
    fun isNotEmpty(cs: CharSequence?): Boolean = !cs.isNullOrEmpty()

    @JvmStatic
    fun <K, V> createSizeRestrictedMap(maxEntries: Int): MutableMap<K, V> {
        return object : LinkedHashMap<K, V>(maxEntries + 1, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean {
                return size > maxEntries
            }
        }
    }

    @JvmStatic
    fun logDebug(msg: () -> String) = Logger.debug { msg() }

    @JvmStatic
    fun logDebug(msg: () -> String, ex: Throwable?) = Logger.debug(ex) { msg() }

    @JvmStatic
    fun logInfo(msg: () -> String) = Logger.info { msg() }

    @JvmStatic
    fun logInfo(msg: () -> String, ex: Throwable?) {
        Logger.info { if (ex != null) "${msg()}: ${ex.message}" else msg() }
    }

    @JvmStatic
    fun logException(msg: () -> String) = Logger.error { msg() }

    @JvmStatic
    fun logException(msg: () -> String, ex: Throwable?) = Logger.error(ex) { msg() }
}
