package com.meizizi.penflip;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class LogActivity extends Activity {
    private TextView logView;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);
        TextView title = new TextView(this);
        title.setText("异常日志");
        title.setTextSize(22);
        root.addView(title);
        Button refresh = new Button(this);
        refresh.setText("刷新日志");
        refresh.setOnClickListener(v -> load());
        root.addView(refresh);
        logView = new TextView(this);
        logView.setTextSize(12);
        logView.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(logView);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
        load();
    }

    private void load() {
        logView.setText("读取中…");
        new Thread(() -> {
            final String log = readModuleLog();
            runOnUiThread(() -> {
                logView.setText(log.isEmpty() ? "暂无日志" : log);
                logView.setTextColor(log.contains("Exception in hooker")
                        ? Color.rgb(183, 28, 28) : Color.BLACK);
            });
        }).start();
    }

    static String readModuleLog() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c",
                "f=$(ls -t /data/adb/lspd/log/modules_*.log | head -1); "
                + "echo \"== 异常 ==\"; grep -A2 'Exception in hooker' $f | tail -60; "
                + "echo; echo \"== PenFlip 最近记录 ==\"; grep PenFlip $f | tail -60"});
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            java.io.InputStream in = p.getInputStream();
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            p.waitFor();
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "读取失败（需要 Root 授权）：" + e;
        }
    }
}
