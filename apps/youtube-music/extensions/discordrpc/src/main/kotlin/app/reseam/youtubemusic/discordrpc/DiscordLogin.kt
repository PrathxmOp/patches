// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("DiscordLogin")

package app.reseam.youtubemusic.discordrpc

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.Toast
import app.reseam.runtime.Export
import app.reseam.youtube.core.AccountDialogTheme
import app.reseam.youtube.core.MusicExtensionUtils
import app.reseam.youtube.core.matchParentWidth

private const val LOGIN_URL = "https://discord.com/login"
private const val EXTRACT_TOKEN_JS =
    "(function(){try{var f=document.createElement('iframe');document.body.appendChild(f);" +
        "var t=f.contentWindow.localStorage.getItem('token');f.remove();return t||'';}catch(e){return '';}})()"
private val DISCORD_ACCENT = Color.parseColor("#5865F2")

@Export
fun show(activity: Activity) {
    val ui = AccountDialogTheme(activity)
    val existingToken = DiscordRpcSettings.getToken()
    val existingUser = DiscordRpcSettings.getUsername()

    val root = ui.container()
    val subtitleText = if (existingToken.isNotBlank()) {
        val who = existingUser.ifBlank { "Discord user" }
        "✓ Signed in as $who (fallback active when Discord app is unavailable)."
    } else {
        "Used only as a fallback when the Discord app is not installed."
    }
    val subtitle = ui.subtitle(subtitleText)
    if (existingToken.isNotBlank()) subtitle.setTextColor(ui.successColor)
    root.addView(subtitle)

    val (tokenRow, tokenInput) = ui.secretInputRow("Discord token (or sign in with browser)")
    tokenInput.setText(existingToken)
    root.addView(tokenRow)

    val statusText = ui.statusLabel()
    root.addView(statusText)

    val browserBtn = ui.primaryButton("Sign in with Browser", DISCORD_ACCENT).apply {
        matchParentWidth(ui.dp(10))
    }
    root.addView(browserBtn)

    val dialog = ui.applyCardBackground(
        AlertDialog.Builder(activity)
            .setTitle("Discord Fallback Login")
            .setView(root)
            .setPositiveButton("Save") { _, _ ->
                val token = tokenInput.text.toString().trim().trim('"')
                if (token.isEmpty()) {
                    DiscordRpcSettings.clearAuth()
                    Toast.makeText(activity, "Discord token cleared", Toast.LENGTH_SHORT).show()
                } else {
                    DiscordRpcSettings.saveAuth(token, DiscordRpcSettings.getUsername())
                    Toast.makeText(activity, "Discord token saved", Toast.LENGTH_SHORT).show()
                    MusicExtensionUtils.runOnBackgroundThread {
                        try {
                            val user = DiscordApi.fetchUserName(token)
                            DiscordRpcSettings.saveAuth(token, user)
                        } catch (_: Throwable) {
                        }
                    }
                }
            }
            .setNeutralButton("Clear") { _, _ ->
                DiscordRpcSettings.clearAuth()
                Toast.makeText(activity, "Signed out of Discord fallback", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .create(),
    )

    browserBtn.setOnClickListener {
        showBrowserLogin(activity) { token ->
            tokenInput.setText(token)
            statusText.setTextColor(ui.successColor)
            statusText.text = "Token captured! Verifying..."
            MusicExtensionUtils.runOnBackgroundThread {
                try {
                    val user = DiscordApi.fetchUserName(token)
                    DiscordRpcSettings.saveAuth(token, user)
                    MusicExtensionUtils.runOnMainThread {
                        statusText.text = "✓ Signed in as $user"
                        subtitle.setTextColor(ui.successColor)
                        subtitle.text = "✓ Signed in as $user (fallback active when Discord app is unavailable)."
                    }
                } catch (_: Throwable) {
                    DiscordRpcSettings.saveAuth(token, "")
                    MusicExtensionUtils.runOnMainThread {
                        statusText.text = "Token captured and saved"
                    }
                }
            }
        }
    }

    dialog.show()
}

@SuppressLint("SetJavaScriptEnabled")
private fun showBrowserLogin(activity: Activity, onTokenCaptured: (String) -> Unit) {
    CookieManager.getInstance().removeAllCookies(null)
    val webView = WebView(activity).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            (activity.resources.displayMetrics.heightPixels * 0.72f).toInt(),
        )
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
    }

    val webDialog = AlertDialog.Builder(activity)
        .setTitle("Discord Login")
        .setView(webView)
        .setNegativeButton("Close", null)
        .create()

    var captured = false
    fun pollToken(view: WebView) {
        if (captured) return
        view.evaluateJavascript(EXTRACT_TOKEN_JS) { raw ->
            val token = raw?.trim()?.trim('"')?.replace("\\\"", "") ?: ""
            if (token.length > 20 && token != "null" && !captured) {
                captured = true
                webDialog.dismiss()
                onTokenCaptured(token)
            }
        }
    }

    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = false

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            if (url != null && (url.contains("discord.com/channels") || url.contains("discord.com/app"))) {
                pollToken(view)
            }
        }

        override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
            super.doUpdateVisitedHistory(view, url, isReload)
            if (url != null && (url.contains("discord.com/channels") || url.contains("discord.com/app"))) {
                pollToken(view)
            }
        }
    }

    webView.loadUrl(LOGIN_URL)
    webDialog.show()
}
