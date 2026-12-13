/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/1856
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.reseam.youtubemusic.scrobbling;

import android.media.MediaMetadata;
import android.media.session.PlaybackState;

import app.reseam.youtube.core.MusicExtensionUtils;


@SuppressWarnings("unused")
public class ScrobblePatch {
    /**
     * Injection point.
     */
    @app.reseam.runtime.Export
    public static void onSetMetadata(MediaMetadata metadata) {
        try {
            ScrobbleManager.getInstance().onSetMetadata(metadata);
        } catch (Exception ex) {
            MusicExtensionUtils.logException(() -> "onSetMetadata failure", ex);
        }
    }

    /**
     * Injection point.
     */
    @app.reseam.runtime.Export
    public static void onSetPlaybackState(PlaybackState state) {
        try {
            ScrobbleManager.getInstance().onSetPlaybackState(state);
        } catch (Exception ex) {
            MusicExtensionUtils.logException(() -> "onSetPlaybackState failure", ex);
        }
    }

    @app.reseam.runtime.Export
    public static void onLikeClicked(final String serviceName, final String videoId) {
        // Edit: If this call is always on the main thread then runOnMainThreadNowOrLater can be removed.
        MusicExtensionUtils.runOnMainThreadNowOrLater(() -> {
            try {
                ScrobbleManager.getInstance().onLikeClicked(serviceName, videoId);
            } catch (Exception ex) {
                MusicExtensionUtils.logException(() -> "onLikeClicked failure", ex);
            }
        });
    }
}

