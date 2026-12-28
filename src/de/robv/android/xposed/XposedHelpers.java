package de.robv.android.xposed;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
public class XposedHelpers {
    public static class Pending {
        public final Method method; public final XC_MethodHook hook;
        Pending(Method m, XC_MethodHook h) { method = m; hook = h; }
    }
    public static final List<Pending> PENDING = new ArrayList<>();
    public static XC_MethodHook.Unhook findAndHookMethod(Class<?> clazz, String methodName,
            Object... parameterTypesAndCallback) {
        XC_MethodHook hook = (XC_MethodHook) parameterTypesAndCallback[parameterTypesAndCallback.length - 1];
        Class<?>[] types = new Class<?>[parameterTypesAndCallback.length - 1];
        for (int i = 0; i < types.length; i++) types[i] = (Class<?>) parameterTypesAndCallback[i];
        Class<?> c = clazz;
        while (c != null) {
            try {
                Method m = c.getDeclaredMethod(methodName, types);
                synchronized (PENDING) { PENDING.add(new Pending(m, hook)); }
                return new XC_MethodHook.Unhook();
            } catch (NoSuchMethodException e) { c = c.getSuperclass(); }
        }
        throw new NoSuchMethodError(clazz.getName() + "." + methodName);
    }
}
