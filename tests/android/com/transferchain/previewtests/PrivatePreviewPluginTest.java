package com.transferchain.previewtests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.app.AppCompatActivity;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.transferchain.preview.PrivatePreview;
import java.io.InputStream;
import java.util.function.BooleanSupplier;
import org.apache.cordova.CordovaInterfaceImpl;
import org.apache.cordova.CordovaPreferences;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Looks at the real screen: the app shows only a marker color, which must disappear. */
@RunWith(AndroidJUnit4.class)
public final class PrivatePreviewPluginTest {
    private static final int MARKER = Color.MAGENTA;
    private static final long LAUNCH_LIMIT = 60000;
    private static final long COVER_LIMIT = 1000;
    private final Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
    private AppCompatActivity activity;
    private ViewGroup decor;
    private View marker;
    private PrivatePreview plugin;

    @Before public void setup() {
        Intent intent = launcher();
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity = launch(intent);
        decor = (ViewGroup) activity.getWindow().getDecorView();
        await("The app must load its page and get the focus", () -> decor.hasWindowFocus(), LAUNCH_LIMIT);
        plugin = new PrivatePreview();
        instrumentation.runOnMainSync(() -> {
            marker = new View(activity);
            marker.setBackgroundColor(MARKER);
            activity.addContentView(marker, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            plugin.privateInitialize("PrivatePreview", new CordovaInterfaceImpl(activity), null,
                    new CordovaPreferences());
        });
        await("The marker must be visible", () -> markerShare() > 0.5);
    }

    @After public void cleanup() throws Exception {
        shell("cmd statusbar collapse");
        if (activity == null) return;
        instrumentation.runOnMainSync(() -> {
            decor.getViewTreeObserver().removeOnWindowFocusChangeListener(plugin);
            activity.finish();
        });
    }

    @Test public void coversTheWholeWindowOnceAndRemovesIt() {
        instrumentation.runOnMainSync(() -> {
            int before = decor.getChildCount();
            plugin.onWindowFocusChanged(false);
            plugin.onWindowFocusChanged(false);
            assertEquals(before + 1, decor.getChildCount());
            View cover = decor.getChildAt(before);
            decor.measure(View.MeasureSpec.makeMeasureSpec(decor.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(decor.getHeight(), View.MeasureSpec.EXACTLY));
            assertEquals(decor.getWidth(), cover.getMeasuredWidth());
            assertEquals(decor.getHeight(), cover.getMeasuredHeight());
            assertFalse("The cover must not take the focus", cover.isFocusable());
            plugin.onWindowFocusChanged(true);
            plugin.onWindowFocusChanged(true);
            assertEquals(before, decor.getChildCount());
        });
    }

    @Test public void hidesTheLiveWindowInRecentsOpenedFromTheApp() throws Exception {
        shell("input keyevent KEYCODE_APP_SWITCH");
        assertHiddenInRecents();
        assertVisibleAfterReturn();
    }

    @Test public void hidesTheStoredPictureInRecentsOpenedFromHome() throws Exception {
        shell("input keyevent KEYCODE_HOME");
        await("Home must take the focus", () -> !decor.hasWindowFocus());
        SystemClock.sleep(1000);
        shell("input keyevent KEYCODE_APP_SWITCH");
        assertHiddenInRecents();
        assertVisibleAfterReturn();
    }

    @Test public void returnsAfterTheNotificationShade() throws Exception {
        shell("cmd statusbar expand-notifications");
        await("The shade must take the focus", () -> !decor.hasWindowFocus());
        await("The content must be covered", () -> markerShare() == 0);
        shell("cmd statusbar collapse");
        await("The content must return", () -> decor.hasWindowFocus() && markerShare() > 0.5);
    }

    private void assertHiddenInRecents() {
        await("Recents must take the focus", () -> !decor.hasWindowFocus());
        // The cover needs a few frames after the focus is lost, while the opening animation
        // already runs. It must come within this limit and then stay.
        await("The content must be covered while recents opens", () -> markerShare() == 0,
                COVER_LIMIT);
        for (int sample = 0; sample < 6; sample++) {
            assertEquals("Content is visible in recents", 0, markerShare(), 0);
            SystemClock.sleep(300);
        }
    }

    private void assertVisibleAfterReturn() throws Exception {
        // The shell may start an activity while the app is in the background.
        shell("am start -n " + activity.getComponentName().flattenToString());
        await("The content must return", () -> decor.hasWindowFocus() && markerShare() > 0.5);
    }

    // startActivitySync waits for an idle main thread. A start page that keeps drawing
    // never becomes idle, so wait only for the activity itself.
    private AppCompatActivity launch(Intent intent) {
        Instrumentation.ActivityMonitor monitor = instrumentation.addMonitor(
                intent.getComponent().getClassName(), null, false);
        try {
            instrumentation.getTargetContext().startActivity(intent);
            AppCompatActivity started =
                    (AppCompatActivity) monitor.waitForActivityWithTimeout(LAUNCH_LIMIT);
            assertTrue("The app must start", started != null);
            return started;
        } finally {
            instrumentation.removeMonitor(monitor);
        }
    }

    private Intent launcher() {
        Context context = instrumentation.getTargetContext();
        Intent intent = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }

    /** Share of sampled screen pixels that still show the marker color. */
    private double markerShare() {
        Bitmap screen = instrumentation.getUiAutomation().takeScreenshot();
        assertTrue("A screenshot must be possible", screen != null);
        Bitmap pixels = screen.copy(Bitmap.Config.ARGB_8888, false);
        int found = 0, total = 0;
        for (int y = 0; y < pixels.getHeight(); y += 16) {
            for (int x = 0; x < pixels.getWidth(); x += 16) {
                int color = pixels.getPixel(x, y);
                total++;
                if (Color.red(color) > 180 && Color.blue(color) > 180 && Color.green(color) < 90) found++;
            }
        }
        screen.recycle();
        pixels.recycle();
        return (double) found / total;
    }

    private void await(String message, BooleanSupplier condition) {
        await(message, condition, 8000);
    }

    private void await(String message, BooleanSupplier condition, long timeout) {
        long limit = SystemClock.elapsedRealtime() + timeout;
        while (!condition.getAsBoolean()) {
            assertTrue(message, SystemClock.elapsedRealtime() < limit);
            SystemClock.sleep(50);
        }
    }

    private void shell(String command) throws Exception {
        ParcelFileDescriptor output = instrumentation.getUiAutomation().executeShellCommand(command);
        try (InputStream stream = new ParcelFileDescriptor.AutoCloseInputStream(output)) {
            while (stream.read() != -1) { }
        }
    }
}
