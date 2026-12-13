// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("DiscordPreview")

package app.reseam.youtubemusic.discordrpc

import android.app.Activity
import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import app.reseam.runtime.Export
import app.reseam.youtube.core.MusicExtensionUtils
import java.net.URL

@Export
fun showPreview(activity: Activity) {
    val dp = { v: Int -> (v * activity.resources.displayMetrics.density).toInt() }
    val track = DiscordRpcPatch.getCurrentTrackSnapshot()
        ?: DiscordRpcManager.Track(
            "West Coast",
            "Lana Del Rey",
            "Ultraviolence",
            "SNiInqEFdQk",
            257_000L,
        )

    val details = DiscordPresence.renderTemplate(
        DiscordRpcSettings.getDetailsTemplate(),
        "{song.name}",
        track,
    ).ifBlank { track.title }
    val state = DiscordPresence.renderTemplate(
        DiscordRpcSettings.getStateTemplate(),
        "{artist.name}",
        track,
    ).ifBlank { track.artist }

    val cardBg = Color.parseColor("#111214")
    val innerBg = Color.parseColor("#1E1F22")
    val btnBg = Color.parseColor("#2B2D31")
    val textPrimary = Color.parseColor("#F2F3F5")
    val textSecondary = Color.parseColor("#B5BAC1")
    val textMuted = Color.parseColor("#949BA4")

    val root = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(12))
    }

    val card = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        background = GradientDrawable().apply {
            setColor(innerBg)
            cornerRadius = dp(14).toFloat()
        }
    }

    card.addView(TextView(activity).apply {
        text = "LISTENING TO YOUTUBE MUSIC"
        setTextColor(textSecondary)
        textSize = 11f
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.04f
        setPadding(0, 0, 0, dp(10))
    })

    val row = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val artBox = ImageView(activity).apply {
        val size = dp(68)
        layoutParams = LinearLayout.LayoutParams(size, size).apply { rightMargin = dp(12) }
        scaleType = ImageView.ScaleType.CENTER_CROP
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#2B2D31"))
            cornerRadius = dp(10).toFloat()
        }
        clipToOutline = true
    }
    row.addView(artBox)

    val metaCol = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    metaCol.addView(TextView(activity).apply {
        text = details
        setTextColor(textPrimary)
        textSize = 14.5f
        typeface = Typeface.DEFAULT_BOLD
        maxLines = 1
    })

    metaCol.addView(TextView(activity).apply {
        text = state
        setTextColor(textSecondary)
        textSize = 13f
        maxLines = 1
        setPadding(0, dp(2), 0, 0)
    })

    if (DiscordRpcSettings.showAlbum() && track.album.isNotBlank()) {
        metaCol.addView(TextView(activity).apply {
            text = track.album
            setTextColor(textMuted)
            textSize = 12f
            maxLines = 1
            setPadding(0, dp(2), 0, 0)
        })
    }

    if (DiscordRpcSettings.showTimestamps()) {
        val totalSec = (track.durationMs / 1000L).coerceAtLeast(180L)
        val elapsedSec = totalSec / 3
        val fmt = { s: Long -> "%d:%02d".format(s / 60, s % 60) }

        val barWrap = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        val barTrack = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#3F4147"))
                cornerRadius = dp(2).toFloat()
            }
        }
        barTrack.addView(View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.35f)
            background = GradientDrawable().apply {
                setColor(textPrimary)
                cornerRadius = dp(2).toFloat()
            }
        })
        barTrack.addView(View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.65f)
        })
        barWrap.addView(barTrack)

        val timeRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(3), 0, 0)
        }
        timeRow.addView(TextView(activity).apply {
            text = fmt(elapsedSec)
            setTextColor(textMuted)
            textSize = 10.5f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        timeRow.addView(TextView(activity).apply {
            text = fmt(totalSec)
            setTextColor(textMuted)
            textSize = 10.5f
        })
        barWrap.addView(timeRow)
        metaCol.addView(barWrap)
    }

    row.addView(metaCol)
    card.addView(row)

    if (DiscordRpcSettings.showButtons()) {
        val label = DiscordRpcSettings.getButtonLabel().ifBlank { "Listen on YouTube Music" }
        card.addView(TextView(activity).apply {
            text = label
            setTextColor(textPrimary)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = GradientDrawable().apply {
                setColor(btnBg)
                cornerRadius = dp(8).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(12) }
        })
    }

    root.addView(card)

    val note = if (DiscordRpcPatch.getCurrentTrackSnapshot() == null) {
        "Showing sample track (play a song to preview live metadata)."
    } else {
        "Live preview of the currently playing track."
    }
    root.addView(TextView(activity).apply {
        text = note
        setTextColor(textMuted)
        textSize = 12f
        setPadding(dp(2), dp(10), dp(2), 0)
    })

    if (track.videoId.isNotBlank()) {
        MusicExtensionUtils.runOnBackgroundThread {
            try {
                val url = TrackArtwork.getThumbnailUrl(track.videoId)
                if (!url.isNullOrBlank()) {
                    val bmp = URL(url).openStream().use { BitmapFactory.decodeStream(it) }
                    if (bmp != null) {
                        MusicExtensionUtils.runOnMainThread { artBox.setImageBitmap(bmp) }
                    }
                }
            } catch (_: Throwable) {
            }
        }
    }

    val dialog = AlertDialog.Builder(activity)
        .setTitle("Discord RPC Preview")
        .setView(root)
        .setPositiveButton("Close", null)
        .create()
    dialog.window?.setBackgroundDrawable(
        GradientDrawable().apply {
            setColor(cardBg)
            cornerRadius = dp(20).toFloat()
        },
    )
    dialog.show()
}
