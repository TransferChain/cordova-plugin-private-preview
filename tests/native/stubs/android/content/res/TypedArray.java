package android.content.res;

public class TypedArray {
    public static int recycled;
    public int getColor(int index, int fallback) { return 0xff123456; }
    public void recycle() { recycled++; }
}
