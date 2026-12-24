package com.transferchain.preview;

import android.app.Activity;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import org.apache.cordova.CordovaPlugin;

/** Keeps app content out of the recent apps screen. */
public final class PrivatePreview extends CordovaPlugin
        implements ViewTreeObserver.OnWindowFocusChangeListener {
    private View cover;

    @Override
    protected void pluginInitialize() {
        Activity activity = cordova.getActivity();

        // FLAG_SECURE would also block the user's own screenshots.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(false);
        }
        activity.getWindow().getDecorView().getViewTreeObserver()
                .addOnWindowFocusChangeListener(this);
    }

    /**
     * Recents opened from inside the app shows its live window, not a stored
     * picture. The activity stays resumed then; only the window focus is lost.
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        Activity activity = cordova.getActivity();
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView();

        // In split screen the user reads this app while typing in the other one.
        if (hasFocus || activity.isInMultiWindowMode()) {
            if (cover != null) root.removeView(cover);
            cover = null;
        } else if (cover == null) {
            cover = new View(activity);
            cover.setBackgroundColor(background(activity));
            root.addView(cover, ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private static int background(Activity activity) {
        TypedArray values = activity.obtainStyledAttributes(
                new int[] {android.R.attr.colorBackground});
        int color = values.getColor(0, Color.WHITE);

        values.recycle();
        return color;
    }
}
