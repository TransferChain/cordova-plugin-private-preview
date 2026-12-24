import android.app.Activity;
import android.content.res.TypedArray;
import android.os.Build;
import android.view.View;
import android.view.ViewTreeObserver;
import com.transferchain.preview.PrivatePreview;
import java.util.List;

public final class PrivatePreviewTests {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static Activity start() {
        Activity activity = new Activity();
        new PrivatePreview().start(() -> activity);
        return activity;
    }

    private static void focus(Activity activity, boolean value) {
        ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
        observer.listener.onWindowFocusChanged(value);
    }

    public static void main(String[] ignored) {
        Activity activity = start();
        List<View> views = activity.getWindow().getDecorView().children;
        check(Boolean.FALSE.equals(activity.recentsScreenshot), "stored preview is off");
        check(views.isEmpty(), "no cover at start");

        focus(activity, false);
        focus(activity, false);
        check(views.size() == 1, "one cover without focus");
        check(views.get(0).color == 0xff123456, "cover uses the theme background");
        check(TypedArray.recycled == 1, "theme values are released");
        focus(activity, true);
        focus(activity, true);
        check(views.isEmpty(), "cover is removed with focus");

        activity.multiWindow = true;
        focus(activity, false);
        check(views.isEmpty(), "no cover in split screen");
        activity.multiWindow = false;
        focus(activity, false);
        activity.multiWindow = true;
        focus(activity, false);
        check(views.isEmpty(), "entering split screen removes the cover");

        Build.VERSION.SDK_INT = 32;
        Activity old = start();
        check(old.recentsScreenshot == null, "older Android skips the missing API");
        focus(old, false);
        check(old.getWindow().getDecorView().children.size() == 1, "older Android still covers");
        System.out.println("PrivatePreview PASS");
    }
}
