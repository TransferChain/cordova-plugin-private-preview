package android.view;

public class ViewTreeObserver {
    public interface OnWindowFocusChangeListener {
        void onWindowFocusChanged(boolean hasFocus);
    }
    public OnWindowFocusChangeListener listener;
    public void addOnWindowFocusChangeListener(OnWindowFocusChangeListener value) {
        listener = value;
    }
}
