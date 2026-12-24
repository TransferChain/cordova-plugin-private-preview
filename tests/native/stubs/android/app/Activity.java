package android.app;

import android.content.res.TypedArray;
import android.view.Window;

public class Activity {
    public Boolean recentsScreenshot;
    public boolean multiWindow;
    private final Window window = new Window();
    public void setRecentsScreenshotEnabled(boolean value) { recentsScreenshot = value; }
    public boolean isInMultiWindowMode() { return multiWindow; }
    public Window getWindow() { return window; }
    public TypedArray obtainStyledAttributes(int[] attributes) { return new TypedArray(); }
}
