package com.meizizi.penflip;

import android.app.Activity;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.content.Context;
import android.view.InputDevice;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    private static long stylusDownAt = 0;
    private static float stylusX = 0, stylusY = 0;
    private static boolean ffFired = false;
    private static int repeatCount = 0;
    private static long lastFlipAt = 0;
    private static boolean lastNext = false;
    private static boolean returnConsumed = false;
    private static long lastMotionLogAt = 0;
    private static int cursorSizePref = 50;
    private static boolean cursorLaser = false;
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        final String pkg = lpparam.packageName;
        if (!"com.ss.android.ugc.aweme".equals(pkg) && !"tv.danmaku.bili".equals(pkg)
                && !"com.tencent.mobileqq".equals(pkg) && !"com.tencent.mm".equals(pkg)
                && !"com.google.android.youtube".equals(pkg)
                && !"cn.wps.moffice_eng".equals(pkg)
                && !"com.hihonor.android.launcher".equals(pkg)
                && !"com.apple.android.music".equals(pkg)
                && !"com.netease.cloudmusic".equals(pkg)
                && !"com.kugou.android.lite".equals(pkg)
                && !"com.hihonor.stylus.floatmenu".equals(pkg)
                && !"com.hihonor.hnbluetoothpencilmanager".equals(pkg)) return;
        final boolean isMusic = "com.apple.android.music".equals(pkg)
                || "com.netease.cloudmusic".equals(pkg)
                || "com.kugou.android.lite".equals(pkg);
        final boolean isLauncher = "com.hihonor.android.launcher".equals(pkg);
        if ("com.hihonor.hnbluetoothpencilmanager".equals(pkg)
                || "com.hihonor.stylus.floatmenu".equals(pkg)) {
            // Diagnostic: log every key/motion reaching the pen system
            // apps, to find where the laser-mode double-tap signal goes.
            try {
                XposedHelpers.findAndHookMethod(Activity.class, "dispatchKeyEvent",
                    KeyEvent.class, new XC_MethodHook() {
                        @Override protected void beforeHookedMethod(MethodHookParam param) {
                            KeyEvent e = (KeyEvent) param.args[0];
                            XposedBridge.log("PenFlip sys key code=" + e.getKeyCode()
                                + " scan=" + e.getScanCode() + " action=" + e.getAction()
                                + " " + pkg);
                        }
                    });
                XposedHelpers.findAndHookMethod(Activity.class, "dispatchGenericMotionEvent",
                    MotionEvent.class, new XC_MethodHook() {
                        @Override protected void beforeHookedMethod(MethodHookParam param) {
                            MotionEvent e = (MotionEvent) param.args[0];
                            if (e.getActionMasked() != MotionEvent.ACTION_HOVER_MOVE)
                                XposedBridge.log("PenFlip sys motion action=" + e.getActionMasked()
                                    + " btn=" + e.getButtonState() + " " + pkg);
                        }
                    });
            } catch (Throwable t) { XposedBridge.log("PenFlip sys diag err " + t); }
        }
        if ("com.hihonor.stylus.floatmenu".equals(pkg)) {
            try {
                Class<?> prefCls = Class.forName(
                    "com.hihonor.stylus.floatmenu.view.AirMousePreference", false, lpparam.classLoader);
                XposedHelpers.findAndHookMethod(prefCls, "onResume", new XC_MethodHook() {
                    // The system's own onResume (G) enforces single-choice:
                    // if both states are on it turns laser off. Snapshot
                    // before it runs and restore after, so entering the
                    // page no longer kills the laser.
                    private int snapTurn = -1, snapLaser = -1;
                    @Override protected void beforeHookedMethod(MethodHookParam param) {
                        try {
                            java.lang.reflect.Field fp = param.thisObject.getClass().getDeclaredField("p");
                            fp.setAccessible(true);
                            Object v = fp.get(param.thisObject);
                            if (v instanceof android.view.View) {
                                android.content.Context c = ((android.view.View) v).getContext();
                                snapTurn = android.provider.Settings.Global.getInt(
                                    c.getContentResolver(), "air_mouse_turn_page_state", 0);
                                snapLaser = android.provider.Settings.Global.getInt(
                                    c.getContentResolver(), "air_mouse_laser_pointer_state", 0);
                            }
                        } catch (Throwable ignored) {}
                    }
                    @Override protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            final Object self = param.thisObject;
                            java.lang.reflect.Field fp = self.getClass().getDeclaredField("p");
                            fp.setAccessible(true);
                            final Object pObj = fp.get(self);
                            java.lang.reflect.Field fq = self.getClass().getDeclaredField("q");
                            fq.setAccessible(true);
                            final Object qObj = fq.get(self);
                            if (!(pObj instanceof android.widget.CompoundButton)
                                    || !(qObj instanceof android.widget.CompoundButton)) return;
                            final android.widget.CompoundButton pBtn = (android.widget.CompoundButton) pObj;
                            final android.widget.CompoundButton qBtn = (android.widget.CompoundButton) qObj;
                            final android.content.Context ctx = pBtn.getContext();
                            // Display both from system values, bypassing RadioGroup.
                            Runnable refreshBoth = () -> {
                                applyChecked(pBtn, android.provider.Settings.Global.getInt(
                                    ctx.getContentResolver(), "air_mouse_turn_page_state", 0) == 1);
                                applyChecked(qBtn, android.provider.Settings.Global.getInt(
                                    ctx.getContentResolver(), "air_mouse_laser_pointer_state", 0) == 1);
                            };
                            pBtn.postDelayed(refreshBoth, 600);
                            pBtn.postDelayed(refreshBoth, 1500);
                            // Sync pen firmware with the stored states: writing
                            // Settings alone does not switch the pen's mode,
                            // the system also sends a byte command to the pen
                            // via hnbluetoothpencilmanager. Without it the
                            // laser/turn-page function silently stays off.
                            final int st = snapTurn, sl = snapLaser;
                            // Re-apply at several delays: the system's
                            // single-choice logic can run after our first
                            // restore and silently turn the laser back off,
                            // leaving switch display and settings inconsistent.
                            Runnable restoreBoth = () -> {
                                int turn = st >= 0 ? st : android.provider.Settings.Global.getInt(
                                    ctx.getContentResolver(), "air_mouse_turn_page_state", 0);
                                int intended = android.provider.Settings.Global.getInt(
                                    ctx.getContentResolver(), "penflip_laser_intended", -1);
                                int laser = intended >= 0 ? intended
                                    : (sl >= 0 ? sl : android.provider.Settings.Global.getInt(
                                        ctx.getContentResolver(), "air_mouse_laser_pointer_state", 0));
                                if (turn == 1 && laser == 1) turn = 0;
                                android.provider.Settings.Global.putInt(ctx.getContentResolver(),
                                    "air_mouse_turn_page_state", turn);
                                android.provider.Settings.Global.putInt(ctx.getContentResolver(),
                                    "air_mouse_laser_pointer_state", laser);
                                refreshBoth.run();
                                dispatchPen(ctx, "air_mouse_turn_page_state", turn == 1);
                                dispatchPen(ctx, "air_mouse_laser_pointer_state", laser == 1);
                            };
                            pBtn.postDelayed(restoreBoth, 700);
                            pBtn.postDelayed(restoreBoth, 1600);
                            pBtn.postDelayed(restoreBoth, 3200);
                            // Whole-row independent toggles. Touch is consumed
                            // before CompoundButton/RadioGroup or the system's
                            // single-choice handler can run, so clicking the
                            // text row behaves exactly like clicking the circle:
                            // only this key flips, the other is left alone.
                            installRowToggle(pBtn, qBtn, ctx, "air_mouse_turn_page_state", refreshBoth);
                            installRowToggle(qBtn, pBtn, ctx, "air_mouse_laser_pointer_state", refreshBoth);
                            XposedBridge.log("PenFlip independent row toggles installed");
                        } catch (Throwable t) { XposedBridge.log("PenFlip radio err " + t); }
                    }
                });
                XposedBridge.log("PenFlip floatmenu hooked");
            } catch (Throwable t) { XposedBridge.log("PenFlip floatmenu hook err " + t); }
            return;
        }
        XposedHelpers.findAndHookMethod(Activity.class, "dispatchKeyEvent", KeyEvent.class,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    KeyEvent e = (KeyEvent) param.args[0];
                    int code = e.getKeyCode();
                    if (e.getDevice() == null || e.getDevice().getName() == null
                            || !e.getDevice().getName().contains("Magic-Pencil")) return;
                    XposedBridge.log("PenFlip key code=" + code + " scan=" + e.getScanCode() + " action=" + e.getAction() + " pkg=" + pkg);
                    boolean flipKey = code == KeyEvent.KEYCODE_PAGE_DOWN || code == KeyEvent.KEYCODE_PAGE_UP
                            || code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_DPAD_UP;
                    // In music apps the pen sends MEDIA_NEXT/PREVIOUS (87/88)
                    // natively, but the app ignores them at Activity level;
                    // route them through AudioManager to the media session.
                    if (isMusic && (code == KeyEvent.KEYCODE_MEDIA_NEXT
                            || code == KeyEvent.KEYCODE_MEDIA_PREVIOUS)) {
                        if (e.getAction() == KeyEvent.ACTION_DOWN) {
                            // Pen slide direction is inverted vs the media
                            // key it emits: swap so slide up = previous,
                            // slide down = next.
                            sendMediaKey((Activity) param.thisObject,
                                code == KeyEvent.KEYCODE_MEDIA_NEXT
                                    ? KeyEvent.KEYCODE_MEDIA_PREVIOUS
                                    : KeyEvent.KEYCODE_MEDIA_NEXT);
                            XposedBridge.log("PenFlip music media " + code + " " + pkg);
                        }
                        param.setResult(true);
                        return;
                    }
                    XSharedPreferences prefs = new XSharedPreferences("com.meizizi.penflip", "penflip");
                    // Laser mode double-tap pen body: click / 2x hold strictly
                    // at the cursor position, in launcher and text apps too.
                    if (code == 755 && e.getAction() == KeyEvent.ACTION_DOWN) {
                        Activity act0 = (Activity) param.thisObject;
                        // Do not gate on the system laser value: it can read
                        // 0 while the pen is in laser mode, which silently
                        // disabled the action. Switches + cursor decide.
                        if (lastCursorX >= 0) {
                            boolean tapOn = prefs.getBoolean("laserTap", true);
                            boolean ffOn = prefs.getBoolean("laserFf", false);
                            if (ffOn && !isLauncher && !"cn.wps.moffice_eng".equals(pkg)) {
                                if (ffToggle) { ffToggle = false; ffLastRepeatAt = 0; }
                                else { ffToggle = true; holdAt(act0, lastCursorX, lastCursorY); }
                                XposedBridge.log("PenFlip laser ff toggle=" + ffToggle
                                        + " at " + lastCursorX + "," + lastCursorY + " " + pkg);
                            } else if (tapOn) {
                                final View decor0 = act0.getWindow().getDecorView();
                                final float cx0 = lastCursorX, cy0 = lastCursorY;
                                decor0.post(() -> {
                                    long t0 = SystemClock.uptimeMillis();
                                    tap(decor0, t0, cx0, cy0);
                                    decor0.postDelayed(() ->
                                        tap(decor0, SystemClock.uptimeMillis(), cx0, cy0), 140);
                                });
                                XposedBridge.log("PenFlip laser double click at "
                                        + cx0 + "," + cy0 + " " + pkg);
                            }
                            param.setResult(true);
                            return;
                        }
                    }
                    if (!prefs.getBoolean("enabled", true)) return;
                    if (isLauncher) return;
                    String key = "com.ss.android.ugc.aweme".equals(pkg) ? "douyin"
                        : "tv.danmaku.bili".equals(pkg) ? "bilibili"
                        : "com.tencent.mobileqq".equals(pkg) ? "qq"
                        : "com.tencent.mm".equals(pkg) ? "wechat"
                        : "com.apple.android.music".equals(pkg) ? "md3music"
                        : "com.netease.cloudmusic".equals(pkg) ? "netease"
                        : "com.kugou.android.lite".equals(pkg) ? "kugou" : "youtube";
                    if (!prefs.getBoolean(key, true)) return;
                    if (e.getAction() == KeyEvent.ACTION_DOWN) {
                        Activity act = (Activity) param.thisObject;
                        if (flipKey) {
                            boolean next = (code == KeyEvent.KEYCODE_PAGE_DOWN || code == KeyEvent.KEYCODE_DPAD_DOWN);
                            long now = SystemClock.uptimeMillis();
                            long gap = now - lastFlipAt;
                            // One slide emits a direction key then the opposite
                            // "return" key ~300ms later. Ignore that return key
                            // (it would swipe straight back), but let it reset
                            // the long-press counter so rapid intentional
                            // slides are not mistaken for a long press.
                            if (ffDownTime > 0 && next == lastNext && prefs.getBoolean("fastforward", true)) {
                                ffLastRepeatAt = now;
                                lastFlipAt = now; lastNext = next;
                                XposedBridge.log("PenFlip ff extend " + pkg);
                            } else if (next != lastNext && gap >= 450 && gap < prefs.getInt("returnMs", 900) && lastFlipAt > 0 && !returnConsumed) {
                                XposedBridge.log("PenFlip return key confirms flip gap=" + gap + " " + pkg);
                                repeatCount = 0;
                                returnConsumed = true;
                            } else {
                                repeatCount = 1;
                                returnConsumed = false;
                                lastFlipAt = now; lastNext = next;
                                if (isMusic) {
                                    // Pen slide up emits DPAD_DOWN, slide down
                                    // emits DPAD_UP: invert so up = previous,
                                    // down = next.
                                    sendMediaKey(act, next ? KeyEvent.KEYCODE_MEDIA_PREVIOUS
                                            : KeyEvent.KEYCODE_MEDIA_NEXT);
                                    XposedBridge.log("PenFlip music " + (next ? "prev" : "next") + " " + pkg);
                                } else {
                                    swipe(act, next, prefs.getInt("sensitivity", 50),
                                            "com.google.android.youtube".equals(pkg) || "tv.danmaku.bili".equals(pkg));
                                }
                            }
                        } else if (isMusic) {
                            // Double-tap pen body toggles play/pause.
                            sendMediaKey(act, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
                            XposedBridge.log("PenFlip music playpause " + pkg);
                        } else if (prefs.getBoolean("fastforward", true)) {
                            // Double-tap pen body toggles press-and-hold 2x.
                            if (ffToggle) {
                                ffToggle = false;
                                ffLastRepeatAt = 0;
                                XposedBridge.log("PenFlip ff toggle off " + pkg);
                            } else {
                                ffToggle = true;
                                XposedBridge.log("PenFlip ff toggle on " + pkg);
                                doubleTapRight(act);
                            }
                        }
                    }
                    param.setResult(true);
                }
            });

        // Douyin's PadWindowCallback consumes DPAD keys before they reach
        // Activity.dispatchKeyEvent, so pen keys never arrive there.
        // Wrap the window callback on resume and route pen keys straight
        // to Activity.dispatchKeyEvent (where the hook above handles them).
        XposedHelpers.findAndHookMethod(Activity.class, "onResume",
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        final Activity act = (Activity) param.thisObject;
                        final android.view.Window win = act.getWindow();
                        final android.view.Window.Callback orig = win.getCallback();
                        if (orig == null || orig.getClass().getName().contains("PenFlip")) return;
                        win.setCallback(new PenFlipCallback(orig, act));
                        XposedBridge.log("PenFlip callback wrapped " + pkg);
                    } catch (Throwable t) {
                        XposedBridge.log("PenFlip callback wrap failed: " + t);
                    }
                }
            });
        // Leaving the app while 2x hold is on used to leave the injected
        // finger pressed; release it on pause and reset the toggle.
        XposedHelpers.findAndHookMethod(Activity.class, "onPause",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        if (ffDownTime > 0 && ffDecor != null) {
                            ffDecor.dispatchTouchEvent(touch(ffDownTime, MotionEvent.ACTION_CANCEL, ffX, ffY));
                            XposedBridge.log("PenFlip ff hold released on pause " + pkg);
                        }
                    } catch (Throwable ignored) {}
                    ffToggle = false;
                    ffDownTime = 0;
                    ffDecor = null;
                    ffLastRepeatAt = 0;
                }
            });
        XposedHelpers.findAndHookMethod(Activity.class, "dispatchTouchEvent", MotionEvent.class,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    MotionEvent e = (MotionEvent) param.args[0];
                    if (e.getToolType(0) != MotionEvent.TOOL_TYPE_STYLUS) return;
                    XSharedPreferences prefs = new XSharedPreferences("com.meizizi.penflip", "penflip");
                    if (!prefs.getBoolean("enabled", true)) return;
                    final Activity act = (Activity) param.thisObject;
                    if (prefs.getBoolean("cursor", true)) {
                        showCursor(act, e.getX(), e.getY(), prefs.getInt("cursorSize", 50),
                                e.getActionMasked() != MotionEvent.ACTION_UP
                                        && e.getActionMasked() != MotionEvent.ACTION_CANCEL);
                    }
                    if (isLauncher || isMusic || !prefs.getBoolean("fastforward", true)) return;
                    if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        stylusDownAt = SystemClock.uptimeMillis();
                        stylusX = e.getX(); stylusY = e.getY();
                        ffFired = false;
                        act.getWindow().getDecorView().postDelayed(new Runnable() {
                            public void run() {
                                if (stylusDownAt > 0 && !ffFired) {
                                    ffFired = true;
                                    XposedBridge.log("PenFlip stylus long-press ff " + pkg);
                                    doubleTapRight(act);
                                }
                            }
                        }, 600L);
                    } else if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                        if (Math.abs(e.getX() - stylusX) > 60 || Math.abs(e.getY() - stylusY) > 60) stylusDownAt = 0;
                    } else if (e.getActionMasked() == MotionEvent.ACTION_UP
                            || e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                        stylusDownAt = 0;
                        if (ffFired) param.setResult(true);
                    }
                }
            });
        XposedHelpers.findAndHookMethod(Activity.class, "dispatchGenericMotionEvent", MotionEvent.class,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    MotionEvent e = (MotionEvent) param.args[0];
                    int tool = e.getToolType(0);
                    if (e.getDevice() != null && e.getDevice().getName() != null
                            && e.getDevice().getName().contains("Magic-Pencil")) {
                        lastCursorX = e.getX(); lastCursorY = e.getY();
                    }
                    long nowMs = SystemClock.uptimeMillis();
                    if (nowMs - lastMotionLogAt > 1000) {
                        lastMotionLogAt = nowMs;
                        XposedBridge.log("PenFlip motion tool=" + tool + " action=" + e.getActionMasked()
                                + " x=" + e.getX() + " y=" + e.getY() + " src=" + e.getSource()
                                + " dev=" + (e.getDevice() == null ? "null" : e.getDevice().getName()));
                    }
                    if (tool == MotionEvent.TOOL_TYPE_FINGER) return;
                    XSharedPreferences prefs = new XSharedPreferences("com.meizizi.penflip", "penflip");
                    // Laser mode: pen slide arrives as mouse-wheel scroll
                    // (REL_WHEEL +-1) at the cursor position. Convert it to
                    // a simulated finger swipe at that exact position, with
                    // distance scaled by the laser speed slider.
                    // Mouse-button press from the pen (laser double-tap may
                    // arrive this way instead of key 755): log + act.
                    if ((e.getActionMasked() == MotionEvent.ACTION_BUTTON_PRESS
                            || e.getActionMasked() == MotionEvent.ACTION_DOWN)
                            && e.getDevice() != null && e.getDevice().getName() != null
                            && e.getDevice().getName().contains("Magic-Pencil")) {
                        XposedBridge.log("PenFlip pen button action=" + e.getActionMasked()
                                + " btn=" + e.getButtonState() + " x=" + e.getX()
                                + " y=" + e.getY() + " " + pkg);
                        laserDoubleTap((Activity) param.thisObject, pkg, isLauncher);
                        param.setResult(true);
                        return;
                    }
                    if (!isMusic && e.getActionMasked() == MotionEvent.ACTION_SCROLL
                            && e.getDevice() != null
                            && e.getDevice().getName() != null
                            && e.getDevice().getName().contains("Magic-Pencil")) {
                        float v = e.getAxisValue(MotionEvent.AXIS_VSCROLL);
                        if (v != 0) {
                            // One pen slide emits a stream of wheel events
                            // ~500ms apart; only the first may swipe, repeats
                            // inside the return-key window are dropped.
                            long nowW = SystemClock.uptimeMillis();
                            boolean dirNext = v < 0;
                            if (dirNext == lastWheelNext
                                    && nowW - lastWheelAt < 350) {
                                param.setResult(true);
                                return;
                            }
                            // Double-slide (same direction twice within
                            // 800ms) = double-tap substitute in laser mode,
                            // where firmware emits no double-tap signal.
                            if (dirNext == lastWheelNext && lastWheelAt > 0
                                    && nowW - lastWheelAt < 800
                                    && prefs.getBoolean("laserTap", true)
                                    && !prefs.getBoolean("laserFf", false)) {
                                lastWheelAt = 0;
                                laserDoubleTap((Activity) param.thisObject, pkg, isLauncher);
                                param.setResult(true);
                                return;
                            }
                            lastWheelAt = nowW;
                            lastWheelNext = dirNext;
                            int mult = prefs.getInt("laserScroll", 3);
                            int sens = Math.min(100,
                                    prefs.getInt("sensitivity", 50) * mult / 2);
                            swipeAt((Activity) param.thisObject, v < 0, sens,
                                    e.getX(), e.getY());
                            param.setResult(true);
                            XposedBridge.log("PenFlip laser swipe at cursor x=" + e.getX()
                                    + " y=" + e.getY() + " v=" + v + " sens=" + sens
                                    + " pkg=" + pkg);
                            return;
                        }
                    }
                    if (!prefs.getBoolean("enabled", true) || !prefs.getBoolean("cursor", true)) return;
                    if (isLauncher && !prefs.getBoolean("desktopLaser", true)) return;
                    Activity act = (Activity) param.thisObject;
                    showCursor(act, e.getX(), e.getY(), prefs.getInt("cursorSize", 50),
                            e.getActionMasked() != MotionEvent.ACTION_HOVER_EXIT);
                }
            });
        XposedBridge.log("PenFlip hooked " + pkg);
    }

    private static View cursorView = null;
    private static boolean scrollReentry = false;
    private static long lastWheelAt = 0;
    private static boolean lastWheelNext = false;
    private static float lastCursorX = -1, lastCursorY = -1;
    private void showCursor(Activity act, float x, float y, final int sizePref, boolean visible) {
        cursorSizePref = sizePref;
        cursorLaser = "com.hihonor.android.launcher".equals(act.getPackageName());
        try {
            ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
            if (cursorView == null || cursorView.getParent() != decor) {
                cursorView = new View(act) {
                    @Override protected void onDraw(Canvas canvas) {
                        if (cursorLaser) {
                            float r = 14f + cursorSizePref * 0.25f;
                            Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
                            glow.setColor(0x55FF2020); glow.setStyle(Paint.Style.FILL);
                            canvas.drawCircle(r, r, r, glow);
                            Paint core = new Paint(Paint.ANTI_ALIAS_FLAG);
                            core.setColor(0xFFFF2020); core.setStyle(Paint.Style.FILL);
                            canvas.drawCircle(r, r, r * 0.62f, core);
                            Paint hi = new Paint(Paint.ANTI_ALIAS_FLAG);
                            hi.setColor(0xFFFFFFFF); hi.setStyle(Paint.Style.FILL);
                            canvas.drawCircle(r * 0.85f, r * 0.85f, r * 0.2f, hi);
                            return;
                        }
                        float s = 18f + cursorSizePref * 0.7f;
                        Path p = new Path();
                        p.moveTo(0, 0); p.lineTo(0, s); p.lineTo(s * 0.32f, s * 0.74f);
                        p.lineTo(s * 0.52f, s * 1.12f); p.lineTo(s * 0.68f, s * 1.04f);
                        p.lineTo(s * 0.48f, s * 0.68f); p.lineTo(s * 0.82f, s * 0.68f);
                        p.close();
                        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
                        fill.setColor(0xFFFFFFFF); fill.setStyle(Paint.Style.FILL);
                        canvas.drawPath(p, fill);
                        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
                        stroke.setColor(0xFF000000); stroke.setStyle(Paint.Style.STROKE);
                        stroke.setStrokeWidth(2.5f);
                        canvas.drawPath(p, stroke);
                    }
                };
                cursorView.setClickable(false);
                decor.addView(cursorView, new ViewGroup.LayoutParams(160, 180));
            }
            cursorView.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
            float off = cursorLaser ? (14f + cursorSizePref * 0.25f) : 0f;
            cursorView.setX(x - off); cursorView.setY(y - off);
            cursorView.bringToFront();
            cursorView.invalidate();
        } catch (Throwable t) {
            XposedBridge.log("PenFlip cursor failed: " + t);
        }
    }

    private static View ffDecor = null;
    private static long ffDownTime = 0;
    private static long ffLastRepeatAt = 0;
    private static float ffX = 0, ffY = 0;
    private static boolean ffToggle = false;

    // Bilibili/Douyin/YouTube fast-forward is press-and-hold on the right
    // side of the video (2x speed), not double-tap. Hold an injected
    // touch down while the pen slide area keeps auto-repeating, release
    // ~0.9s after the last repeat (i.e. when the user lets go).
    private void laserDoubleTap(Activity act, String pkg, boolean isLauncher) {
        try {
            if (lastCursorX < 0) return;
            XSharedPreferences prefs = new XSharedPreferences("com.meizizi.penflip", "penflip");
            boolean tapOn = prefs.getBoolean("laserTap", true);
            boolean ffOn = prefs.getBoolean("laserFf", false);
            if (ffOn && !isLauncher && !"cn.wps.moffice_eng".equals(pkg)) {
                if (ffToggle) { ffToggle = false; ffLastRepeatAt = 0; }
                else { ffToggle = true; holdAt(act, lastCursorX, lastCursorY); }
                XposedBridge.log("PenFlip laser ff toggle=" + ffToggle + " " + pkg);
            } else if (tapOn) {
                final View decor0 = act.getWindow().getDecorView();
                final float cx0 = lastCursorX, cy0 = lastCursorY;
                decor0.post(() -> {
                    tap(decor0, SystemClock.uptimeMillis(), cx0, cy0);
                    decor0.postDelayed(() ->
                        tap(decor0, SystemClock.uptimeMillis(), cx0, cy0), 140);
                });
                XposedBridge.log("PenFlip laser double click at " + cx0 + "," + cy0 + " " + pkg);
            }
        } catch (Throwable t) {
            XposedBridge.log("PenFlip laserDoubleTap failed: " + t);
        }
    }

    private void holdAt(Activity act, float x, float y) {
        try {
            final View decor = act.getWindow().getDecorView();
            if (decor.getWidth() <= 0) return;
            ffLastRepeatAt = SystemClock.uptimeMillis();
            if (ffDecor == decor && ffDownTime > 0) return;
            ffDecor = decor;
            ffX = x; ffY = y;
            ffDownTime = SystemClock.uptimeMillis();
            final long downTime = ffDownTime;
            decor.post(new Runnable() {
                public void run() {
                    decor.dispatchTouchEvent(touch(downTime, MotionEvent.ACTION_DOWN, ffX, ffY));
                    XposedBridge.log("PenFlip laser ff hold down at cursor");
                    scheduleFfRelease(decor);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PenFlip holdAt failed: " + t);
        }
    }

    private void doubleTapRight(Activity act) {
        try {
            final View decor = act.getWindow().getDecorView();
            int w = decor.getWidth(), h = decor.getHeight();
            if (w <= 0 || h <= 0) return;
            ffLastRepeatAt = SystemClock.uptimeMillis();
            if (ffDecor == decor && ffDownTime > 0) return; // already holding
            ffDecor = decor;
            XSharedPreferences ffPrefs = new XSharedPreferences("com.meizizi.penflip", "penflip");
            float finger = 24f * decor.getResources().getDisplayMetrics().density;
            String side = ffPrefs.getString("ffSide_" + act.getPackageName(), ffPrefs.getString("ffSide", "right"));
            ffX = "left".equals(side) ? finger : w - finger;
            ffY = h * 0.5f;
            ffDownTime = SystemClock.uptimeMillis();
            final long downTime = ffDownTime;
            decor.post(new Runnable() {
                public void run() {
                    decor.dispatchTouchEvent(touch(downTime, MotionEvent.ACTION_DOWN, ffX, ffY));
                    XposedBridge.log("PenFlip ff hold down");
                    scheduleFfRelease(decor);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PenFlip ff failed: " + t);
        }
    }


    private void scheduleFfRelease(final View decor) {
        decor.postDelayed(new Runnable() {
            public void run() {
                if (ffDecor != decor || ffDownTime == 0) return;
                if (ffToggle || SystemClock.uptimeMillis() - ffLastRepeatAt < 750) {
                    decor.dispatchTouchEvent(touch(ffDownTime, MotionEvent.ACTION_MOVE,
                            ffX + (SystemClock.uptimeMillis() % 3) - 1, ffY));
                    scheduleFfRelease(decor);
                    return;
                }
                decor.dispatchTouchEvent(touch(ffDownTime, MotionEvent.ACTION_UP, ffX, ffY));
                XposedBridge.log("PenFlip ff hold up");
                ffDownTime = 0;
                ffDecor = null;
            }
        }, 120L);
    }

    private MotionEvent touch(long t0, int action, float x, float y) {
        MotionEvent.PointerProperties pp = new MotionEvent.PointerProperties();
        pp.id = 0;
        pp.toolType = MotionEvent.TOOL_TYPE_FINGER;
        MotionEvent.PointerCoords pc = new MotionEvent.PointerCoords();
        pc.x = x; pc.y = y; pc.pressure = 1f; pc.size = 1f;
        MotionEvent e = MotionEvent.obtain(t0, SystemClock.uptimeMillis(), action, 1,
                new MotionEvent.PointerProperties[]{pp}, new MotionEvent.PointerCoords[]{pc},
                0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0);
        return e;
    }

    private void tap(View decor, long t0, float x, float y) {
        decor.dispatchTouchEvent(touch(t0, MotionEvent.ACTION_DOWN, x, y));
        decor.dispatchTouchEvent(touch(t0, MotionEvent.ACTION_UP, x, y));
    }

    private void swipe(Activity act, final boolean next, int sens, final boolean youtube) {
        try {
            final View decor = act.getWindow().getDecorView();
            int w = decor.getWidth(), h = decor.getHeight();
            if (w <= 0 || h <= 0) return;
            final float cx = w / 2f;
            float frac = youtube ? 0.72f : 0.10f + (sens / 100f) * 0.45f;
            final float y1 = next ? h * (0.5f + frac / 2f) : h * (0.5f - frac / 2f);
            final float y2 = next ? h * (0.5f - frac / 2f) : h * (0.5f + frac / 2f);
            final long t0 = SystemClock.uptimeMillis();
            XSharedPreferences sp = new XSharedPreferences("com.meizizi.penflip", "penflip");
            final int totalMs = Math.max(40, Math.min(300, sp.getInt("swipeMs", 160)));
            final int steps = Math.max(3, totalMs / 16);
            final long stepMs = Math.max(8L, (long) totalMs / steps);
            decor.post(new Runnable() {
                public void run() {
                    decor.dispatchTouchEvent(touch(t0, MotionEvent.ACTION_DOWN, cx, y1));
                    for (int i = 1; i <= steps; i++) {
                        final int step = i;
                        decor.postDelayed(new Runnable() {
                            public void run() {
                                float y = y1 + (y2 - y1) * step / steps;
                                int action = step == steps ? MotionEvent.ACTION_UP : MotionEvent.ACTION_MOVE;
                                decor.dispatchTouchEvent(touch(t0, action, cx, y));
                            }
                        }, step * stepMs);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PenFlip swipe failed: " + t);
        }
    }

    private void swipeAt(Activity act, final boolean next, int sens,
                         final float cx, final float cy) {
        try {
            final View decor = act.getWindow().getDecorView();
            int w = decor.getWidth(), h = decor.getHeight();
            if (w <= 0 || h <= 0) return;
            float frac = 0.10f + (sens / 100f) * 0.45f;
            float half = h * frac / 2f;
            float centerY = Math.max(half + 10, Math.min(h - half - 10, cy));
            final float x = Math.max(10, Math.min(w - 10, cx));
            final float y1 = next ? centerY + half : centerY - half;
            final float y2 = next ? centerY - half : centerY + half;
            final long t0 = SystemClock.uptimeMillis();
            XSharedPreferences sp = new XSharedPreferences("com.meizizi.penflip", "penflip");
            final int totalMs = Math.max(40, Math.min(300, sp.getInt("swipeMs", 160)));
            final int steps = Math.max(3, totalMs / 16);
            final long stepMs = Math.max(8L, (long) totalMs / steps);
            decor.post(new Runnable() {
                public void run() {
                    decor.dispatchTouchEvent(touch(t0, MotionEvent.ACTION_DOWN, x, y1));
                    for (int i = 1; i <= steps; i++) {
                        final int step = i;
                        decor.postDelayed(new Runnable() {
                            public void run() {
                                float y = y1 + (y2 - y1) * step / steps;
                                int action = step == steps ? MotionEvent.ACTION_UP : MotionEvent.ACTION_MOVE;
                                decor.dispatchTouchEvent(touch(t0, action, x, y));
                            }
                        }, step * stepMs);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PenFlip swipeAt failed: " + t);
        }
    }

    static class PenFlipCallback implements android.view.Window.Callback {
        private final android.view.Window.Callback orig;
        private final Activity act;
        PenFlipCallback(android.view.Window.Callback orig, Activity act) {
            this.orig = orig; this.act = act;
        }
        public boolean dispatchKeyEvent(KeyEvent e) {
            if (e.getDevice() != null && e.getDevice().getName() != null
                    && e.getDevice().getName().contains("Magic-Pencil")) {
                return act.dispatchKeyEvent(e);
            }
            return orig.dispatchKeyEvent(e);
        }
        public boolean dispatchKeyShortcutEvent(KeyEvent e) { return orig.dispatchKeyShortcutEvent(e); }
        public boolean dispatchTouchEvent(MotionEvent e) { return orig.dispatchTouchEvent(e); }
        public boolean dispatchTrackballEvent(MotionEvent e) { return orig.dispatchTrackballEvent(e); }
        public boolean dispatchGenericMotionEvent(MotionEvent e) { return orig.dispatchGenericMotionEvent(e); }
        public boolean dispatchPopulateAccessibilityEvent(android.view.accessibility.AccessibilityEvent e) { return orig.dispatchPopulateAccessibilityEvent(e); }
        public View onCreatePanelView(int f) { return orig.onCreatePanelView(f); }
        public boolean onCreatePanelMenu(int f, android.view.Menu m) { return orig.onCreatePanelMenu(f, m); }
        public boolean onPreparePanel(int f, View v, android.view.Menu m) { return orig.onPreparePanel(f, v, m); }
        public boolean onMenuOpened(int f, android.view.Menu m) { return orig.onMenuOpened(f, m); }
        public boolean onMenuItemSelected(int f, android.view.MenuItem i) { return orig.onMenuItemSelected(f, i); }
        public void onWindowAttributesChanged(android.view.WindowManager.LayoutParams a) { orig.onWindowAttributesChanged(a); }
        public void onContentChanged() { orig.onContentChanged(); }
        public void onWindowFocusChanged(boolean h) { orig.onWindowFocusChanged(h); }
        public void onAttachedToWindow() { orig.onAttachedToWindow(); }
        public void onDetachedFromWindow() { orig.onDetachedFromWindow(); }
        public void onPanelClosed(int f, android.view.Menu m) { orig.onPanelClosed(f, m); }
        public boolean onSearchRequested() { return orig.onSearchRequested(); }
        public boolean onSearchRequested(android.view.SearchEvent e) { return orig.onSearchRequested(e); }
        public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback c) { return orig.onWindowStartingActionMode(c); }
        public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback c, int t) { return orig.onWindowStartingActionMode(c, t); }
        public void onActionModeStarted(android.view.ActionMode m) { orig.onActionModeStarted(m); }
        public void onActionModeFinished(android.view.ActionMode m) { orig.onActionModeFinished(m); }
    }

    private static void applyChecked(android.widget.CompoundButton cb, boolean checked) {
        try {
            java.lang.reflect.Field mc = android.widget.CompoundButton.class.getDeclaredField("mChecked");
            mc.setAccessible(true);
            mc.setBoolean(cb, checked);
            cb.refreshDrawableState();
            cb.invalidate();
        } catch (Throwable ignored) {}
    }

    private static boolean containsView(View root, View target) {
        if (root == target) return true;
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (containsView(g.getChildAt(i), target)) return true;
            }
        }
        return false;
    }

    private static void installRowToggle(final android.widget.CompoundButton cb,
                                         final android.widget.CompoundButton other,
                                         final android.content.Context ctx,
                                         final String key,
                                         final Runnable refreshBoth) {
        // Highest ancestor that still belongs to this row only (does not
        // contain the other option's button).
        View row = cb;
        while (row.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) row.getParent();
            if (containsView(parent, other)) break;
            row = parent;
        }
        final long[] downAt = {0};
        View.OnTouchListener listener = (v, ev) -> {
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                downAt[0] = SystemClock.uptimeMillis();
                return true;
            }
            if (ev.getAction() == MotionEvent.ACTION_UP) {
                // Ignore long-press / scroll gestures on the row.
                if (SystemClock.uptimeMillis() - downAt[0] < 600) {
                    try {
                        int cur = android.provider.Settings.Global.getInt(
                            ctx.getContentResolver(), key, 0);
                        boolean now = cur != 1;
                        android.provider.Settings.Global.putInt(
                            ctx.getContentResolver(), key, now ? 1 : 0);
                        if ("air_mouse_laser_pointer_state".equals(key))
                            android.provider.Settings.Global.putInt(ctx.getContentResolver(),
                                "penflip_laser_intended", now ? 1 : 0);
                        dispatchPen(ctx, key, now);
                        applyChecked(cb, now);
                        // Single-choice: turning one on turns the other off,
                        // avoiding gesture conflicts between the two modes.
                        if (now) {
                            String otherKey = "air_mouse_laser_pointer_state".equals(key)
                                    ? "air_mouse_turn_page_state"
                                    : "air_mouse_laser_pointer_state";
                            android.provider.Settings.Global.putInt(
                                ctx.getContentResolver(), otherKey, 0);
                            if ("air_mouse_laser_pointer_state".equals(otherKey))
                                android.provider.Settings.Global.putInt(
                                    ctx.getContentResolver(), "penflip_laser_intended", 0);
                            dispatchPen(ctx, otherKey, false);
                            applyChecked(other, false);
                        }
                        // Re-assert both displays in case the system reacts
                        // to the value change and repaints single-choice.
                        cb.postDelayed(refreshBoth, 120);
                        cb.postDelayed(refreshBoth, 500);
                        XposedBridge.log("PenFlip row toggle " + key + "=" + (now ? 1 : 0));
                    } catch (Throwable t) { XposedBridge.log("PenFlip toggle err " + t); }
                }
                return true;
            }
            return true;
        };
        attachTouch(row, listener);
        XposedBridge.log("PenFlip row toggle bound " + key + " row=" + row.getClass().getName());
    }

    private static void attachTouch(View v, View.OnTouchListener listener) {
        v.setOnTouchListener(listener);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) attachTouch(g.getChildAt(i), listener);
        }
    }

    // Same byte command the system stylus settings send to the pen:
    // laser on/off = ...01/02, turn-page on/off = ...0d/0e.
    private static void dispatchPen(android.content.Context ctx, String key, boolean on) {
        try {
            int cmd = "air_mouse_laser_pointer_state".equals(key) ? (on ? 1 : 2) : (on ? 13 : 14);
            byte[] msg = new byte[]{0x2d, 0x09, 0x01, 0x01, (byte) cmd};
            android.content.Intent it = new android.content.Intent(
                "com.hihonor.hnbluetoothpencilmanager.STYLUS_MESSAGE_SERVICE");
            it.setPackage("com.hihonor.hnbluetoothpencilmanager");
            it.putExtra("msg", msg);
            it.putExtra("msgLength", msg.length);
            it.putExtra("deviceType", "stylus");
            ctx.startService(it);
            XposedBridge.log("PenFlip dispatch " + key + "=" + (on ? 1 : 0));
            if ("air_mouse_laser_pointer_state".equals(key) && on)
                dispatchPen(ctx, "air_mouse_turn_page_state", true);
        } catch (Throwable t) { XposedBridge.log("PenFlip dispatch err " + t); }
    }

    private void sendMediaKey(Activity act, int keyCode) {
        try {
            android.media.AudioManager am = (android.media.AudioManager)
                act.getSystemService(Context.AUDIO_SERVICE);
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
        } catch (Throwable t) { XposedBridge.log("PenFlip media key err " + t); }
    }
}
