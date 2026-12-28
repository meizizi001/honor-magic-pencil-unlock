package com.meizizi.penflip;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/** Restores factory pen settings when root (and thus LSPosed) is gone.
 *  Uses WRITE_SECURE_SETTINGS / WRITE_SETTINGS grants made while rooted;
 *  those grants survive root loss. */
public class FactoryRestore {
    public static boolean hasRoot() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
            Thread t = new Thread(() -> { try { p.waitFor(); } catch (Exception ignored) {} });
            t.start(); t.join(4000);
            if (t.isAlive()) { p.destroy(); return false; }
            return p.exitValue() == 0;
        } catch (Exception e) { return false; }
    }

    public static void restoreIfNoRoot(final Context ctx) {
        new Thread(() -> {
            if (hasRoot()) return;
            try {
                Settings.Global.putInt(ctx.getContentResolver(),
                        "air_mouse_turn_page_state", 0);
                Settings.Global.putInt(ctx.getContentResolver(),
                        "air_mouse_laser_pointer_state", 1);
                Settings.Global.putInt(ctx.getContentResolver(),
                        "penflip_laser_intended", 1);
            } catch (Throwable ignored) {}
            try {
                if (Settings.System.canWrite(ctx))
                    Settings.System.putFloat(ctx.getContentResolver(), "pointer_scale", 1.5f);
            } catch (Throwable ignored) {}
            dispatchPenCmd(ctx, 14); // turn-page off
            dispatchPenCmd(ctx, 1);  // laser on
        }).start();
    }

    private static void dispatchPenCmd(Context ctx, int cmd) {
        try {
            byte[] msg = new byte[]{0x2d, 0x09, 0x01, 0x01, (byte) cmd};
            Intent it = new Intent(
                "com.hihonor.hnbluetoothpencilmanager.STYLUS_MESSAGE_SERVICE");
            it.setPackage("com.hihonor.hnbluetoothpencilmanager");
            it.putExtra("msg", msg);
            it.putExtra("msgLength", msg.length);
            it.putExtra("deviceType", "stylus");
            ctx.startService(it);
        } catch (Throwable ignored) {}
    }
}
