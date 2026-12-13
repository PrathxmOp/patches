/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.reseam.youtubemusic.discordrpc;

import android.os.Build;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;


import app.reseam.youtube.core.MusicExtensionUtils;

import app.reseam.youtube.core.Requester;


/**
 * Discord REST requests and the client properties that the gateway and the requests send.
 * All requests block and must be made off the main thread.
 */
public final class DiscordApi {

    /**
     * Discord application the presence belongs to. Its external assets endpoint turns
     * artwork URLs into images Discord can show.
     */
    static final String APPLICATION_ID = "1520733289256845464";

    static final String USER_AGENT = "Discord-Android/314013;RNA";

    private static final String API_URL = "https://discord.com/api/v10/";
    private static final int TIMEOUT_MS = 10_000;

    private static final String CLIENT_VERSION = "314.13 - Stable";
    private static final int CLIENT_BUILD_NUMBER = 314013;
    private static final String RELEASE_CHANNEL = "googleRelease";
    private static final String OS = "Android";
    private static final String BROWSER = "Discord Android";
    private static final String DEVICE = "Reseam-YTM";

        private static String superProperties;

    private DiscordApi() {
    }

    /**
     * Properties of the gateway identify payload.
     */
    static JSONObject identifyProperties() throws JSONException {
        return new JSONObject()
                .put("os", OS)
                .put("browser", BROWSER)
                .put("device", APPLICATION_ID);
    }

    /**
     * @return Display name of the account the token belongs to.
     * @throws IOException If the token is not accepted, with the HTTP status as the message.
     */
    public static String fetchUserName(String token) throws IOException, JSONException {
        MusicExtensionUtils.verifyOffMainThread();
        HttpURLConnection connection = openConnection("users/@me", token);
        final int status = connection.getResponseCode();
        if (status != Requester.HTTP_STATUS_CODE_SUCCESS) {
            connection.disconnect();
            throw new IOException("HTTP " + status);
        }

        JSONObject user = Requester.parseJSONObjectAndDisconnect(connection);
        String name = user.optString("global_name");
        return name.isBlank() || user.isNull("global_name")
                ? user.getString("username")
                : name;
    }

    /**
     * Registers an image URL with Discord, which then proxies the image.
     *
     * @return Asset key of the image to use in the presence, or null if Discord did not accept it.
     */
        static String fetchExternalAsset(String token, String imageUrl) {
        MusicExtensionUtils.verifyOffMainThread();
        try {
            HttpURLConnection connection = openConnection(
                    "applications/" + APPLICATION_ID + "/external-assets", token);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("X-Super-Properties", getSuperProperties());

            byte[] body = new JSONObject()
                    .put("urls", new JSONArray().put(imageUrl))
                    .toString()
                    .getBytes(StandardCharsets.UTF_8);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body);
            }

            final int status = connection.getResponseCode();
            if (status != Requester.HTTP_STATUS_CODE_SUCCESS) {
                MusicExtensionUtils.logDebug(() -> "External asset request failed with HTTP " + status);
                connection.disconnect();
                return null;
            }

            JSONArray assets = Requester.parseJSONArray(connection);
            connection.disconnect();
            String path = assets.length() > 0
                    ? assets.getJSONObject(0).optString("external_asset_path")
                    : "";
            return path.isBlank() ? null : "mp:" + path;
        } catch (IOException | JSONException ex) {
            MusicExtensionUtils.logDebug(() -> "External asset request failed", ex);
            return null;
        }
    }

    private static HttpURLConnection openConnection(String path, String token) throws IOException {
        HttpURLConnection connection = Requester.openConnection(API_URL + path);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Authorization", token);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        return connection;
    }

    private static synchronized String getSuperProperties() throws JSONException {
        if (superProperties == null) {
            JSONObject properties = new JSONObject()
                    .put("os", OS)
                    .put("browser", BROWSER)
                    .put("device", DEVICE)
                    .put("system_locale", Locale.getDefault().toString())
                    .put("client_version", CLIENT_VERSION)
                    .put("release_channel", RELEASE_CHANNEL)
                    .put("device_vendor_id", DiscordRpcSettings.getOrCreatePersistentId("vendor_id"))
                    .put("client_uuid", DiscordRpcSettings.getOrCreatePersistentId("client_uuid"))
                    .put("client_launch_id", UUID.randomUUID().toString())
                    .put("os_version", Build.VERSION.RELEASE)
                    .put("os_sdk_version", String.valueOf(Build.VERSION.SDK_INT))
                    .put("client_build_number", CLIENT_BUILD_NUMBER)
                    .put("client_event_source", JSONObject.NULL)
                    .put("design_id", 0);
            superProperties = Base64.getEncoder().encodeToString(
                    properties.toString().getBytes(StandardCharsets.UTF_8));
        }
        return superProperties;
    }

}
