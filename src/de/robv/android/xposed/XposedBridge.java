package de.robv.android.xposed;
import io.github.libxposed.api.XposedInterface;
public class XposedBridge {
    public static volatile XposedInterface module;
    public static void log(String s) {
        XposedInterface m = module;
        if (m != null) { try { m.log(android.util.Log.INFO, "PenFlip", s); return; } catch (Throwable ignored) {} }
        android.util.Log.i("PenFlip", s);
    }
}
