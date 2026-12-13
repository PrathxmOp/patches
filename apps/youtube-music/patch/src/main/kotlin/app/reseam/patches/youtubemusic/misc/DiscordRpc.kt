// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.youtubemusic.misc

import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.settings.onAction
import app.reseam.patch.settings.section
import app.reseam.patches.youtubemusic.YouTubeMusicPatchStrings
import app.reseam.patches.youtubemusic.core.YOUTUBE_MUSIC
import app.reseam.patches.youtubemusic.core.YouTubeMusicSettingsPages
import app.reseam.patches.youtubemusic.core.settingsEntry
import app.reseam.patches.youtubemusic.core.youTubeMusicSettings
import app.reseam.youtubemusic.discordrpc.bindings.DiscordLogin
import app.reseam.youtubemusic.discordrpc.bindings.DiscordPreview
import app.reseam.youtubemusic.discordrpc.bindings.DiscordRpcPatch
import app.reseam.youtubemusic.settings.YouTubeMusicSettings
import app.reseam.youtubemusic.settings.YouTubeMusicStrings

@Suppress("unused")
val discordRpc = patch(YouTubeMusicPatchStrings.discordRpc) {
    description(YouTubeMusicPatchStrings.discordRpcDescription)
    compatibleWith(YOUTUBE_MUSIC)
    dependsOn(youTubeMusicSettings, settingsEntry, videoTrackInfoPatch)

    settings(
        youTubeMusicSettings,
        section(
            YouTubeMusicSettingsPages.DiscordRpc,
            YouTubeMusicStrings.sectionDiscordRpcMain,
            YouTubeMusicSettings.discordRpcEnabled,
            YouTubeMusicSettings.discordRpcPreview,
            YouTubeMusicSettings.discordRpcLogin,
        ),
        section(
            YouTubeMusicSettingsPages.DiscordRpc,
            YouTubeMusicStrings.sectionDiscordRpcDisplay,
            YouTubeMusicSettings.discordRpcShowTimestamps,
            YouTubeMusicSettings.discordRpcShowAlbum,
            YouTubeMusicSettings.discordRpcShowButtons,
            YouTubeMusicSettings.discordRpcHideWhenPaused,
            YouTubeMusicSettings.discordRpcMetadataCleanup,
        ),
        section(
            YouTubeMusicSettingsPages.DiscordRpc,
            YouTubeMusicStrings.sectionDiscordRpcTemplates,
            YouTubeMusicSettings.discordRpcDetailsTemplate,
            YouTubeMusicSettings.discordRpcStateTemplate,
            YouTubeMusicSettings.discordRpcButtonLabel,
        ),
    )

    execute {
        onAction(YouTubeMusicSettings.discordRpcPreview) { DiscordPreview.showPreview(activity) }
        onAction(YouTubeMusicSettings.discordRpcLogin) { DiscordLogin.show(activity) }

        manifest.edit {
            val queries = findByTag("queries").firstOrNull()
                ?: createElement("queries").also { root.appendChild(it) }
            queries.appendChild(
                createElement("package").apply {
                    this["android:name"] = "com.discord"
                },
            )
            queries.appendChild(
                createElement("intent").apply {
                    appendChild(
                        createElement("action").apply {
                            this["android:name"] = "com.discord.socialsdk.rpc.IDiscordRpcService"
                        },
                    )
                },
            )

            val application = findByTag("application").first()
            application.appendChild(
                createElement("activity").apply {
                    this["android:name"] = "app.reseam.youtubemusic.discordrpc.DiscordLoginActivity"
                    this["android:exported"] = "false"
                    this["android:excludeFromRecents"] = "true"
                    this["android:theme"] = "@android:style/Theme.Translucent.NoTitleBar"
                },
            )
            application.appendChild(
                createElement("activity").apply {
                    this["android:name"] = "app.reseam.youtubemusic.discordrpc.DiscordLoginRedirectActivity"
                    this["android:exported"] = "true"
                    this["android:excludeFromRecents"] = "true"
                    this["android:noHistory"] = "true"
                    this["android:theme"] = "@android:style/Theme.NoDisplay"
                    appendChild(
                        createElement("intent-filter").apply {
                            appendChild(
                                createElement("action").apply {
                                    this["android:name"] = "android.intent.action.VIEW"
                                },
                            )
                            appendChild(
                                createElement("category").apply {
                                    this["android:name"] = "android.intent.category.DEFAULT"
                                },
                            )
                            appendChild(
                                createElement("category").apply {
                                    this["android:name"] = "android.intent.category.BROWSABLE"
                                },
                            )
                            appendChild(
                                createElement("data").apply {
                                    this["android:scheme"] = "reseamdiscord"
                                    this["android:host"] = "oauth2"
                                    this["android:path"] = "/callback"
                                },
                            )
                        },
                    )
                },
            )
        }

        mediaSessionMetadataSetter.before {
            DiscordRpcPatch.onSetMetadata(capture("metadata"))
        }

        mediaSessionPlaybackStateSetter.before {
            DiscordRpcPatch.onSetPlaybackState(capture("playbackState"))
        }
    }
}
