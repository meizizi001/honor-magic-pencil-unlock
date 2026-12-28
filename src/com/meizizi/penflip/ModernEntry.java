package com.meizizi.penflip;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import io.github.libxposed.api.XposedModule;
import java.util.ArrayList;
import java.util.List;

public class ModernEntry extends XposedModule {
    @Override public void onPackageReady(PackageReadyParam param) {
        XposedBridge.module = this;
        XC_LoadPackage.LoadPackageParam lp = new XC_LoadPackage.LoadPackageParam();
        lp.packageName = param.getPackageName();
        lp.processName = param.getPackageName();
        lp.classLoader = param.getClassLoader();
        try {
            new MainHook().handleLoadPackage(lp);
        } catch (Throwable t) {
            log(android.util.Log.ERROR, "PenFlip", "handleLoadPackage err", t);
            return;
        }
        List<XposedHelpers.Pending> pending;
        synchronized (XposedHelpers.PENDING) {
            pending = new ArrayList<>(XposedHelpers.PENDING);
            XposedHelpers.PENDING.clear();
        }
        for (XposedHelpers.Pending p : pending) {
            final XC_MethodHook hook = p.hook;
            try {
                hook(p.method).intercept(chain -> {
                    XC_MethodHook.MethodHookParam mp = new XC_MethodHook.MethodHookParam();
                    mp.thisObject = chain.getThisObject();
                    mp.args = chain.getArgs().toArray();
                    hook.callBefore(mp);
                    Object result;
                    if (mp.hasResult) {
                        result = mp.getResult();
                    } else {
                        result = chain.proceed(mp.args);
                        mp.setResult(result);
                    }
                    hook.callAfter(mp);
                    return mp.getResult();
                });
            } catch (Throwable t) {
                log(android.util.Log.ERROR, "PenFlip", "hook err " + p.method, t);
            }
        }
        if (!pending.isEmpty())
            log(android.util.Log.INFO, "PenFlip", "modern hooks installed " + pending.size() + " in " + lp.packageName);
    }
}
