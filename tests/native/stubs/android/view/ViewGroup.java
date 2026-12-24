package android.view;

import java.util.ArrayList;
import java.util.List;

public class ViewGroup extends View {
    public static class LayoutParams {
        public static final int MATCH_PARENT = -1;
    }
    public final List<View> children = new ArrayList<>();
    private final ViewTreeObserver observer = new ViewTreeObserver();
    public ViewGroup() { super(null); }
    public ViewTreeObserver getViewTreeObserver() { return observer; }
    public void addView(View view, int width, int height) {
        if (width != LayoutParams.MATCH_PARENT || height != LayoutParams.MATCH_PARENT) {
            throw new AssertionError("The cover must fill the window");
        }
        children.add(view);
    }
    public void removeView(View view) { children.remove(view); }
}
