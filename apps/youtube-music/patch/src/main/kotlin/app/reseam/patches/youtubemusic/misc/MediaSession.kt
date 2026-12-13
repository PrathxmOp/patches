// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.youtubemusic.misc

import app.reseam.patch.before
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patches.youtubecommon.videoIdGetter
import app.reseam.patches.youtubecommon.videoStageEventConstructor
import app.reseam.patches.youtubecommon.youTubeContext
import app.reseam.youtube.core.bindings.VideoTrackInfo

internal val videoTrackInfoPatch = patch {
    dependsOn(youTubeContext)

    execute {
        videoStageEventConstructor.before {
            whenNotNull(param(1)) {
                VideoTrackInfo.setVideoId(param(1).call(videoIdGetter))
            }
        }
    }
}

internal val mediaSessionMetadataSetter = method("mediaSessionMetadataSetter") {
    calls { owner("android.media.session.MediaSession"); name("setMetadata") }
}.point { invokeVirtual { owner("android.media.session.MediaSession"); name("setMetadata") } }
    .captureArgumentAs("metadata", 1, "android.media.MediaMetadata")

internal val mediaSessionPlaybackStateSetter = method("mediaSessionPlaybackStateSetter") {
    calls { owner("android.media.session.MediaSession"); name("setPlaybackState") }
}.point { invokeVirtual { owner("android.media.session.MediaSession"); name("setPlaybackState") } }
    .captureArgumentAs("playbackState", 1, "android.media.session.PlaybackState")
