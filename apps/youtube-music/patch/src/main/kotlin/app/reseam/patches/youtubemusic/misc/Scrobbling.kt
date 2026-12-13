// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.youtubemusic.misc

import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.returnType
import app.reseam.patch.field
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.settings.onAction
import app.reseam.patch.settings.section
import app.reseam.patches.youtubemusic.YouTubeMusicPatchStrings
import app.reseam.patches.youtubemusic.core.YOUTUBE_MUSIC
import app.reseam.patches.youtubemusic.core.YouTubeMusicSettingsPages
import app.reseam.patches.youtubemusic.core.settingsEntry
import app.reseam.patches.youtubemusic.core.youTubeMusicSettings
import app.reseam.youtubemusic.scrobbling.bindings.LastFmLogin
import app.reseam.youtubemusic.scrobbling.bindings.ListenBrainzAuth
import app.reseam.youtubemusic.scrobbling.bindings.ScrobblePatch
import app.reseam.youtubemusic.settings.YouTubeMusicSettings
import app.reseam.youtubemusic.settings.YouTubeMusicStrings

@Suppress("unused")
val scrobbling = patch(YouTubeMusicPatchStrings.scrobbling) {
    description(YouTubeMusicPatchStrings.scrobblingDescription)
    compatibleWith(YOUTUBE_MUSIC)
    dependsOn(youTubeMusicSettings, settingsEntry, videoTrackInfoPatch)

    settings(
        youTubeMusicSettings,
        section(
            YouTubeMusicSettingsPages.Scrobbling,
            YouTubeMusicStrings.sectionListenbrainz,
            YouTubeMusicSettings.listenbrainzScrobbling,
            YouTubeMusicSettings.listenbrainzAccount,
            YouTubeMusicSettings.listenbrainzNowPlaying,
            YouTubeMusicSettings.listenbrainzApiUrl,
            YouTubeMusicSettings.listenbrainzDelaySeconds,
            YouTubeMusicSettings.listenbrainzDelayPercent,
            YouTubeMusicSettings.listenbrainzMinSongDuration,
        ),
        section(
            YouTubeMusicSettingsPages.Scrobbling,
            YouTubeMusicStrings.sectionLastfm,
            YouTubeMusicSettings.lastfmScrobbling,
            YouTubeMusicSettings.lastfmLogin,
            YouTubeMusicSettings.lastfmNowPlaying,
            YouTubeMusicSettings.lastfmLoveOnLike,
            YouTubeMusicSettings.lastfmDelaySeconds,
            YouTubeMusicSettings.lastfmDelayPercent,
            YouTubeMusicSettings.lastfmMinSongDuration,
        ),
        section(
            YouTubeMusicSettingsPages.Scrobbling,
            YouTubeMusicStrings.sectionScrobblingMetadata,
            YouTubeMusicSettings.scrobblingMetadataCleanup,
            YouTubeMusicSettings.scrobblingGuessAlbum,
            YouTubeMusicSettings.scrobblingParseTitle,
            YouTubeMusicSettings.scrobblingCustomRegex,
        ),
    )

    execute {
        onAction(YouTubeMusicSettings.listenbrainzAccount) { ListenBrainzAuth.showAccount(activity) }
        onAction(YouTubeMusicSettings.lastfmLogin) { LastFmLogin.show(activity) }

        mediaSessionMetadataSetter.before {
            ScrobblePatch.onSetMetadata(capture("metadata"))
        }

        mediaSessionPlaybackStateSetter.before {
            ScrobblePatch.onSetPlaybackState(capture("playbackState"))
        }

        likeTargetPutPoint.after {
            val target = thisObject.field(likeTargetField)
            whenNotNull(target) {
                ScrobblePatch.onLikeClicked(
                    thisObject.field(serviceNameField),
                    target.field(likeVideoIdField),
                )
            }
        }
    }
}

private val endpointServiceNameMethod = method("endpointServiceNameMethod") {
    flags(AccessFlags.PROTECTED or AccessFlags.FINAL)
    params()
    strings("serviceName")
    custom { returnType.startsWith("L") }
}

private val serviceNameField = endpointServiceNameMethod.point {
    field {
        opcode(Opcode.IGET_OBJECT)
        type(Type.String)
    }
}.field("serviceNameField")

private val dislikeConstructor = method("dislikeConstructor") {
    flags(AccessFlags.CONSTRUCTOR)
    strings("like/dislike")
}

private val likeBaseClass = classTarget("likeBaseClass") {
    val dislikeCls = bytecode.findClass(dislikeConstructor.owner)
        ?: error("Dislike class not found")
    val superName = dislikeCls.superclass
        ?: error("Dislike superclass missing")
    bytecode.findClass(superName)
        ?: error("Like base class $superName not found")
}

private val requestParamCheckMethod = method("requestParamCheckMethod") {
    inClass(likeBaseClass)
    flags(AccessFlags.PROTECTED or AccessFlags.FINAL)
    params()
    calls { owner("java.lang.String"); name("isEmpty") }
}

private val likeVideoIdField = requestParamCheckMethod.point {
    invokeVirtual { owner("java.lang.String"); name("isEmpty") }
}.next {
    field {
        opcode(Opcode.IGET_OBJECT)
        type(Type.String)
    }
}.field("likeVideoIdField")

private val likeEndpointParser = method("likeEndpointParser") {
    inClass(likeBaseClass)
    returns(Type.Void)
    strings("")
}

private val likeTargetPutPoint = likeEndpointParser.point {
    field { opcode(Opcode.SGET_OBJECT) }
}.next {
    field { opcode(Opcode.IPUT_OBJECT) }
}

private val likeTargetField = likeTargetPutPoint.field("likeTargetField")
