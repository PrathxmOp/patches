/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.reseam.youtubemusic.discordrpc;

import android.media.MediaMetadata;
import android.media.session.PlaybackState;



import app.reseam.youtube.core.MusicExtensionUtils;

@SuppressWarnings("unused")
public final class DiscordRpcPatch {

    /**
     * Created the first time it is needed, so nothing runs while the patch is off. Main thread only.
     */
        private static DiscordRpcManager manager;

    private DiscordRpcPatch() {
    }

    static DiscordRpcManager.Track getCurrentTrackSnapshot() {
        DiscordRpcManager current = getManager();
        return current != null ? current.getCurrentTrack() : null;
    }

    /**
     * Injection point.
     */
    @app.reseam.runtime.Export
    public static void onSetMetadata(MediaMetadata metadata) {
        try {
            DiscordRpcManager current = getManager();
            if (current != null && metadata != null) {
                current.onSetMetadata(metadata);
            }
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
            DiscordRpcManager current = getManager();
            if (current != null && state != null) {
                current.onSetPlaybackState(state);
            }
        } catch (Exception ex) {
            MusicExtensionUtils.logException(() -> "onSetPlaybackState failure", ex);
        }
    }

    /**
     * @return Null if Discord Rich Presence is off.
     */
        private static DiscordRpcManager getManager() {
        if (DiscordRpcSettings.isEnabled()) {
            if (manager == null) {
                manager = new DiscordRpcManager();
            }
            return manager;
        }

        if (manager != null) {
            manager.disconnect();
        }
        return null;
    }
}
