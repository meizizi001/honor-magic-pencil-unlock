package de.robv.android.xposed;
public abstract class XC_MethodHook {
    public static class MethodHookParam {
        public Object thisObject;
        public Object[] args;
        private Object result;
        public boolean hasResult = false;
        public Object getResult() { return result; }
        public void setResult(Object r) { result = r; hasResult = true; }
    }
    public static class Unhook {}
    public void callBefore(MethodHookParam p) throws Throwable { beforeHookedMethod(p); }
    public void callAfter(MethodHookParam p) throws Throwable { afterHookedMethod(p); }
    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {}
    protected void afterHookedMethod(MethodHookParam param) throws Throwable {}
}
