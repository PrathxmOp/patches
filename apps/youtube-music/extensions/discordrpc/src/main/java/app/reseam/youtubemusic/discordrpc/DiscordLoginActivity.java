/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.reseam.youtubemusic.discordrpc;


import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;


import java.lang.ref.WeakReference;

import app.reseam.youtube.core.MusicExtensionUtils;



/**
 * Opens the Discord login page in the browser, and completes the login with its redirect.
 * <p>
 * The login page opens in the browser and not in a WebView of this app, so this app
 * can not see the Discord login page or its cookies, as RFC 8252 asks of native apps:
 * https://www.rfc-editor.org/rfc/rfc8252#section-8.12
 * <p>
 * This activity has no UI and stays below the browser while the login page is open.
 * The redirect arrives at {@link DiscordLoginRedirectActivity}, which brings this activity
 * back to the top. That also closes the Custom Tab of the browser, if it is in the same task.
 * Chrome opens it in a task of its own after its first run screens, and then the task of
 * this activity comes to the front.
 */
@SuppressWarnings({"unused", "deprecation"})
public class DiscordLoginActivity extends Activity {

    /**
     * Makes browsers that support Custom Tabs show the page on top of this app,
     * instead of in the browser app. Other browsers ignore it.
     */
    private static final String EXTRA_CUSTOM_TABS_SESSION = "android.support.customtabs.extra.SESSION";

    private static final String SAVED_LOGIN_PAGE_OPENED = "login_page_opened";

    /**
     * The login activity that waits below the browser.
     */
    private static volatile WeakReference<DiscordLoginActivity> waiting = new WeakReference<>(null);

    private boolean loginPageOpened;

    public static void start(Context context) {
        context.startActivity(new Intent(context, DiscordLoginActivity.class));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            loginPageOpened = savedInstanceState.getBoolean(SAVED_LOGIN_PAGE_OPENED);
        }
        handleRedirect(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleRedirect(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing()) return;

        if (loginPageOpened) {
            // Back from the browser without a redirect, the user canceled.
            MusicExtensionUtils.logDebug(() -> "Discord login canceled");
            finish();
            return;
        }
        loginPageOpened = true;
        openLoginPage();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(SAVED_LOGIN_PAGE_OPENED, loginPageOpened);
    }

    @Override
    public void finish() {
        super.finish();
        // This activity has no UI, so it opens and closes without an animation.
        overridePendingTransition(0, 0);
    }

    private void openLoginPage() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DiscordAuth.startAuthorization()));
        Bundle extras = new Bundle();
        extras.putBinder(EXTRA_CUSTOM_TABS_SESSION, null);
        intent.putExtras(extras);
        try {
            startActivity(intent);
            waiting = new WeakReference<>(this);
        } catch (ActivityNotFoundException ex) {
            MusicExtensionUtils.logInfo(() -> "No browser for the Discord login", ex);
            Toast.makeText(this, "No browser app found to open Discord login", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    /**
     * Starts the intent from the login activity that waits below the browser, so the intent
     * goes to the task of that activity and brings it to the front.
     *
     * @return If a login activity waits.
     */
    static boolean startFromWaitingActivity(Intent intent) {
        DiscordLoginActivity activity = waiting.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        activity.startActivity(intent);
        return true;
    }

    private void handleRedirect(Intent intent) {
        Uri redirect = intent.getData();
        if (redirect == null) return;
        finish();
        completeLogin(redirect);
    }

    private static void completeLogin(Uri redirect) {
        MusicExtensionUtils.runOnBackgroundThread(() -> {
            try {
                DiscordAuth.completeAuthorization(redirect);
                try {
                    DiscordRpcSettings.setUserName(DiscordApi.fetchUserName(
                            DiscordRpcSettings.getAccessToken()));
                } catch (Exception ex) {
                    // Only the account summary shows the name.
                    MusicExtensionUtils.logInfo(() -> "Could not fetch the Discord user name", ex);
                }
                MusicExtensionUtils.runOnMainThread(() -> {
                    String name = DiscordRpcSettings.getUserName();
                    Toast.makeText(MusicExtensionUtils.getContext(),
                            name.isEmpty() ? "✓ Logged in to Discord" : "✓ Logged in as " + name,
                            Toast.LENGTH_SHORT).show();
                });
            } catch (Exception ex) {
                MusicExtensionUtils.logInfo(() -> "Discord login failed", ex);
                MusicExtensionUtils.runOnMainThread(() ->
                        Toast.makeText(MusicExtensionUtils.getContext(),
                                "Discord login failed: " + ex.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }
}
