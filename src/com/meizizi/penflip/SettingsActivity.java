package com.meizizi.penflip;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.provider.Settings;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import java.util.UUID;

public class SettingsActivity extends Activity {
    // Bump together with AndroidManifest versionName on every release;
    // the changelog is shown in this interface and popped up once
    // after each update.
    private static final String VERSION = "6.51";
    private static final String CHANGELOG =
            "v6.51 更新日志\n"
            + "· 倍速/双击模式改走系统设置同步，切换立即生效\n"
            + "v6.50\n"
            + "· 修复设置同步丢失导致倍速/双击切换不生效\n"
            + "v6.49\n"
            + "· 修复切换到双击倍速后仍模拟双击的 bug\n"
            + "v6.48\n"
            + "· 适配图库双击功能（作用域需勾选图库）\n"
            + "v6.47\n"
            + "· 修复荣耀笔记滑动没反应\n"
            + "· 赞赏码方框移到激光笔模式下面\n"
            + "v6.46\n"
            + "· 应用大方框合并进隔空翻页方框\n"
            + "· 双击模式下位置按钮变双击位置：左侧/中间/右侧\n"
            + "v6.45\n"
            + "· 双击点击默认开启，与双击倍速严格二选一\n"
            + "· 适配荣耀桌面双击打开应用、荣耀笔记双击点击\n"
            + "v6.44\n"
            + "· 取消激光笔双击功能，删除激光笔方框两个双击按钮\n"
            + "· 隔空翻页方框新增双击点击：模拟双击屏幕（与双击快进单选）\n"
            + "v6.43\n"
            + "· 激光模式双滑代替双击：同方向快速滑两次在光标位置双击屏幕\n"
            + "v6.42\n"
            + "· 激光模式强制抓取隔空翻页双击信号：开激光时同步向笔发翻页指令\n"
            + "v6.41\n"
            + "· 双击笔身信号诊断：监听系统笔管理应用，定位激光模式双击信号\n"
            + "v6.40\n"
            + "· 激光滑动适配全部隔空翻页应用（音乐保持切歌不变）；双击笔身兼容鼠标按键信号\n"
            + "v6.39\n"
            + "· 修复双击笔身不生效（不再被系统激光值误拦）；点击与倍速改为单选，开一个自动关另一个\n"
            + "v6.38\n"
            + "· 激光笔方框新增双击笔身点击/倍速开关：桌面与文字应用全局生效，动作严格在光标位置\n"
            + "v6.37\n"
            + "· 修复激光笔滑一次屏幕滑好几次：一次笔滑发出一串滚轮信号，只认第一个，后续重复信号按回程键窗口忽略\n"
            + "v6.36\n"
            + "· 隔空翻页与激光笔改为单选：开一个自动关另一个，避免手势冲突；激光笔滑动改为在光标位置模拟手指滑动\n"
            + "v6.35\n"
            + "· 修复激光笔滑动加速在 WPS 不生效：改为放大滚轮信号本身，不再重复发送相同事件\n"
            + "v6.34\n"
            + "· 激光笔模式滑动速度调节：笔滑滚轮滚动倍数 1–10 倍（默认 3 倍），新增 WPS 适配\n"
            + "v6.33\n"
            + "· APK 与系统设置双向同步：APK 里开关隔空翻页/激光笔，系统设置同步开关并给笔发指令；回到 APK 自动按系统值刷新\n"
            + "v6.32\n"
            + "· 修复隔空翻页/激光笔开关与系统设置不一致：系统单选逻辑延迟关激光时多次恢复对齐，模块激光按钮每次显示前重读系统值\n"
            + "v6.31\n"
            + "· 手机 UI 排版修复：应用方框、蓝色按钮文字、副标题单行\n"
            + "v6.30\n"
            + "· 三个蓝色按钮等高对齐，文字单行居中\n"
            + "v6.29\n"
            + "· 手机窄屏 UI 适配：四个大方框改为上下排列全宽显示\n"
            + "v6.28\n"
            + "· 状态栏改为与页面同色，去掉深色阴影条\n"
            + "v6.27\n"
            + "· 去掉主页最上面的黑色标题栏\n"
            + "v6.26\n"
            + "· 掉 root 自动恢复原厂：开机或打开模块检测到无 root 时，隔空翻页关、激光笔开、光标大小恢复 1.5\n"
            + "v6.25\n"
            + "· 点击手写笔信息卡片跳转系统手写笔设置\n"
            + "v6.24\n"
            + "· 四个大方框短的自动变长与长的对齐，左右底部齐平\n"
            + "v6.23\n"
            + "· 四个大方框改为自适应高度，不再互相撑高留空白\n"
            + "v6.22\n"
            + "· 赞赏卡片下方加入免责声明\n"
            + "v6.21\n"
            + "· 应用大方框分一半给赞赏码\n"
            + "v6.20\n"
            + "· 音乐播放器双击笔身播放/暂停切换\n"
            + "v6.19\n"
            + "· 修复音乐播放器切歌方向反了（上滑上一首、下滑下一首）；软重启应用改为强制停止全部勾选应用\n"
            + "v6.18\n"
            + "· 修复新版 API 迁移后模块无法加载（API 类改为框架提供、不再打包进 APK）\n"
            + "v6.17\n"
            + "· 迁移到新版 Xposed API，LSPosed 不再显示已废弃；设置经远程偏好同步到各应用\n"
            + "v6.16\n"
            + "· 音乐切歌改走系统媒体会话通道；修复应用列表三个音乐播放器显示未安装；三个音乐播放器去掉快进位置左右按钮，只留开启/关闭开关\n"
            + "v6.15\n"
            + "· 修复音乐应用无法切歌：笔在音乐应用里原生发上一首/下一首媒体键，模块不再拦截吞掉\n"
            + "v6.14\n"
            + "· 新增音乐应用适配：MD3音乐、网易云音乐、酷狗概念版笔上滑上一首、下滑下一首（作用域需勾选这三个应用）\n"
            + "v6.13\n"
            + "· 界面恢复白色卡片；修复双击倍速切出应用后模拟手指残留按住（切出自动松开并复位）\n"
            + "v6.12\n"
            + "· 激光笔意图恢复修正（冷启动快照被系统先改时以意图为准）\n"
            + "v6.11\n"
            + "· 冷启动进系统页面也能恢复激光笔双开（记住上次激光笔开关意图）\n"
            + "v6.10\n"
            + "· 进系统隔空翻页页面不再被系统单选逻辑关掉激光笔（进入前快照、进入后恢复双开状态并同步指令到笔）\n"
            + "v6.9\n"
            + "· 修复激光笔失效：切换时同步向手写笔发送系统同款模式指令（此前只写设置值、笔本身没切换）\n"
            + "v6.7\n"
            + "· 系统页面隔空翻页/激光笔整行点击独立多选修复（点文字行不再顶掉另一个）；手写笔序列号改从系统手写笔服务抓取显示\n"
            + "v6.6\n"
            + "· 激光笔光标大小预览与桌面红点实际大小校准一致：预览改用与桌面红点相同的像素公式和画法\n"
            + "v6.5\n"
            + "· 修复系统页面多选点击全关；三个调节滑杆并入隔空翻页大方框，右侧激光笔方框补满空白\n"
            + "v6.4\n"
            + "· 系统页面隔空翻页/激光笔改独立多选，可选一个也可两个；光标大小滑杆实时预览红点并同步系统指针缩放\n"
            + "v6.3\n"
            + "· 强制全局激光笔关闭后，系统设置恢复正常单选可关闭；关闭时同步关系统激光笔值\n"
            + "v6.2\n"
            + "· 标题加「强制开启全局激光笔」，作者移到第三行；隔空翻页与激光笔模式左右大方框，激光笔光标调节移入右框\n"
            + "v6.1\n"
            + "· 作者写在第一行；激光笔模式与隔空翻页同一行；系统界面双选显示修复\n"
            + "v6.0\n"
            + "· 真正注入系统笔设置，隔空翻页与激光笔同时显示选中\n"
            + "v5.9\n"
            + "· 修复系统笔设置未被注入的问题（包名过滤漏了它）\n"
            + "v5.8\n"
            + "· 路线二：hook 系统笔设置，隔空翻页与激光笔两个单选同时显示选中（作用域需勾选系统笔设置）\n"
            + "· 下拉刷新 3 次及以上弹窗提醒；更新日志改为从旧到新排序\n"
            + "v5.7\n"
            + "· 下拉刷新手写笔状态：页面顶部下拉松手，刷新电量/连接/激光笔模式检测\n"
            + "v5.6\n"
            + "· 拆成「激光笔模式」「隔空翻页」两个按钮；总开关与双击快进移入隔空翻页，总开关关时快进置灰\n"
            + "v5.5\n"
            + "· 桌面激光笔按钮移到双击笔身快进下方；开启时同时写入隔空翻页+激光笔两个系统值（路线一）\n"
            + "· 激光笔模式未打开时按钮灰色：单击提示开启，双击自动跳转系统设置\n"
            + "v5.4\n"
            + "· 新增「桌面激光笔」按钮：检测系统激光笔模式，未打开时按钮置灰，点击提示去系统设置开启\n"
            + "v5.3\n"
            + "· 桌面激光笔：作用域加入荣耀桌面，笔尖悬停/接触显示红色激光点（绕过系统桌面限制）\n"
            + "v5.2\n"
            + "· 界面重新设计，加入手写笔 CG 图\n"
            + "· 快进位置改为每个应用单独设置左/右侧，快进开关关闭时按钮置灰\n"
            + "v5.1\n"
            + "· 修复快速连滑不翻页（删除长按连发忽略，每次滑动都翻页）\n"
            + "· 设置界面顶部新增手写笔信息卡：电量、型号、序列号、硬件版本、固件版本\n"
            + "v5.0\n"
            + "· 短滑更灵敏：450 毫秒内的反向滑动立即生效，只忽略 450 毫秒后来的回程键\n"
            + "v4.9\n"
            + "· 新增「回程键忽略窗口」调节（毫秒），三个调节下方都有小字说明\n"
            + "v4.8\n"
            + "· 「滑动灵敏度」改名「滑动距离」（% 屏高），新增「滑动速度」调节（毫秒）\n"
            + "v4.7\n"
            + "· 双击笔身切换倍速：双击开始模拟手指按住倍速，再双击取消；滑动只翻页\n"
            + "v4.6\n"
            + "· 回退乐观触发（短滑延迟+闪倍速、长按失效），恢复短滑立即翻页、长按连发快进\n"
            + "v4.5\n"
            + "· 修复短滑不翻页：0.6 秒无连发判定短滑并翻页\n"
            + "v4.4\n"
            + "· 长按快进乐观触发：滑下去立刻开始倍速计时，短滑松手改翻页\n"
            + "v4.3\n"
            + "· 0.35 秒短滑判定方案正确重做：短滑灵敏翻页，长按直接快进不误翻\n"
            + "v4.2\n"
            + "· 修复模块加载失败（连续滑视频、快进失效的真正原因）\n"
            + "v4.1\n"
            + "· 回退 0.35 秒等待（会连续滑视频），恢复滑动立即翻页、长按快进\n"
            + "· 设置界面「异常日志」按钮改为「更新日志」，点击查看全部更新记录\n"
            + "v4.0\n"
            + "· 长按快进不再先误翻页：等 0.35 秒回程键确认滑动/长按\n"
            + "v3.9\n"
            + "· 长按连发判定间隔放宽到 1.3 秒，慢连发也能触发倍速\n"
            + "v3.8\n"
            + "· 按实测手指长按位置校准：离边缘约 50px，高度 50%，按住期间带微动\n"
            + "v3.7\n"
            + "· 快进按住位置离边缘刚好一个手指距离，高度 50%\n"
            + "v3.6\n"
            + "· 快进按住位置离边缘更近（5%），高度固定屏幕正中间 50%\n"
            + "v3.5\n"
            + "· 快进按住位置改到屏幕边缘，设置里可切换左侧 10% / 右侧 10%\n"
            + "v3.4\n"
            + "· 修复抖音收不到笔滑动信号：绕过抖音键盘回调拦截，长按快进/滑动恢复\n"
            + "v3.3\n"
            + "· 更新日志只弹窗提示，不再写进设置界面\n"
            + "· 异常日志按钮与 Root/软重启同一行，在最右边\n"
            + "· 笔身按键长按也可触发倍速快进\n"
            + "v3.2\n"
            + "· 异常日志改为三级菜单页面：点按钮进入日志页，可刷新、长按复制\n"
            + "v3.1\n"
            + "· 新增「异常日志」按钮：有运行异常时按钮爆红，点击查看异常与最近记录\n"
            + "· 修复竖屏快进按住位置：改到视频区域内（此前按在评论区不生效）\n"
            + "v3.0\n"
            + "· 修复哔哩哔哩长按快进偶尔失灵：连发间隔放宽、倍速按住期间滑动键只延长倍速不再打断\n"
            + "· 倍速按住位置改到屏幕 3/4 处，避开抖音右侧按钮列\n"
            + "v2.9\n"
            + "· 快进改为按住倍速：长按笔身滑动区域时按住视频右侧倍速播放，松开恢复（哔哩哔哩/抖音/YouTube 通用）\n"
            + "· 设置界面新增更新日志，每次更新后首次打开弹窗提示\n"
            + "v2.8\n"
            + "· 修复配置读取异常导致滑动/快进/光标全部不生效\n"
            + "v2.7\n"
            + "· 忽略滑动回程键，哔哩哔哩滑动不再互相抵消\n"
            + "· 手写笔光标：笔尖悬停/接触显示箭头，大小可调";
    private SharedPreferences prefs;
    private final java.util.List<View> gated = new java.util.ArrayList<>();
    private Button rootBtn;

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    private android.graphics.drawable.GradientDrawable cardBg(int color, int radius) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radius)); return g;
    }
    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(cardBg(0xFFFFFFFF, 20));
        c.setPadding(dp(20), dp(16), dp(20), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(8), 0, dp(8));
        parent.addView(c, lp);
        return c;
    }
    private TextView label(LinearLayout parent, String text, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        parent.addView(t); return t;
    }
    private final java.util.List<Button> ffSideBtns = new java.util.ArrayList<>();
    private Switch ffSwitch;
    private boolean narrowUi = false;
    private Runnable laserRefresh;
    private Switch masterSwitchRef;
    private Runnable gateFfRef;
    private Switch laserFfSwRef;
    private boolean syncingUi = false;
    // Write a system air-mouse state and tell the pen, so APK toggles and
    // the system settings page always agree.
    private void syncSystemState(String key, boolean on) {
        new Thread(() -> {
            try {
                String cmd = "settings put global " + key + " " + (on ? 1 : 0);
                if (key.equals("air_mouse_laser_pointer_state"))
                    cmd += "; settings put global penflip_laser_intended " + (on ? 1 : 0);
                Runtime.getRuntime().exec(new String[]{"su", "-c", cmd}).waitFor();
                dispatchPenCmd(key.equals("air_mouse_laser_pointer_state")
                        ? (on ? 1 : 2) : (on ? 13 : 14));
                // Laser firmware alone emits no double-tap; also send the
                // turn-page command so the pen reports double-tap (755)
                // while laser stays on. Settings value stays single-choice.
                if (key.equals("air_mouse_laser_pointer_state") && on)
                    dispatchPenCmd(13);
            } catch (Exception ignored) {}
        }).start();
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFFF2F3F7);
        getWindow().setNavigationBarColor(0xFFF2F3F7);
        getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        prefs = getSharedPreferences("penflip", Context.MODE_PRIVATE);
        syncRemotePrefs();
        // Narrow (phone) screens stack the big boxes vertically.
        final boolean narrow = getResources().getConfiguration().screenWidthDp < 600;
        narrowUi = narrow;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF2F3F7);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        label(root, "解锁荣耀手写笔", 28, 0xFF111111, true);
        TextView sub = label(root, "v" + VERSION + " · 滑动翻页 · 双击倍速 · 强制开启全局激光笔",
                narrow ? 12 : 14, 0xFF8A8F98, false);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label(root, "作者：美滋滋的幸福生活", 14, 0xFF8A8F98, false);

        // Pen card with CG image from system stylus app
        LinearLayout penCard = card(root);
        try {
            android.widget.ImageView iv = new android.widget.ImageView(this);
            iv.setImageBitmap(android.graphics.BitmapFactory.decodeStream(getAssets().open("pen.png")));
            iv.setAdjustViewBounds(true);
            penCard.addView(iv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        } catch (Exception ignored) {}
        final TextView penInfo = label(penCard, "", 15, 0xFF333333, false);
        penInfo.setLineSpacing(dp(4), 1f);
        penSerial = "读取中…";
        refreshPenInfo(penInfo);
        readPenSerial(penInfo);
        penCard.setOnClickListener(v -> {
            try {
                android.content.Intent it = new android.content.Intent();
                it.setClassName("com.hihonor.stylus.floatmenu",
                        "com.hihonor.stylus.floatmenu.AirMouseActivity");
                it.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(it);
            } catch (Exception ex) {
                try {
                    startActivity(new android.content.Intent(
                            android.provider.Settings.ACTION_SETTINGS));
                } catch (Exception ignored) {}
            }
        });

        // Action row
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        rootBtn = new Button(this);
        rootBtn.setText("授予 Root 权限");
        rootBtn.setOnClickListener(v -> requestRoot(true));
        Button reboot = new Button(this);
        reboot.setText("软重启应用");
        reboot.setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    Process p = Runtime.getRuntime().exec(new String[]{"su", "-c",
                        "am force-stop com.ss.android.ugc.aweme; am force-stop tv.danmaku.bili; am force-stop com.tencent.mobileqq; am force-stop com.tencent.mm; am force-stop com.google.android.youtube; am force-stop com.apple.android.music; am force-stop com.netease.cloudmusic; am force-stop com.kugou.android.lite; am force-stop com.hihonor.stylus.floatmenu; am force-stop com.hihonor.android.launcher; am force-stop cn.wps.moffice_eng; am force-stop com.hihonor.notepad; am force-stop com.hihonor.photos"});
                    p.waitFor();
                } catch (Exception ignored) {}
            }).start();
            Toast.makeText(this, "已强制停止全部勾选应用，重新打开即可", Toast.LENGTH_SHORT).show();
        });
        gated.add(reboot);
        Button logBtn = new Button(this);
        logBtn.setText("更新日志");
        logBtn.setOnClickListener(v -> showChangelog());
        for (Button btn : new Button[]{rootBtn, reboot, logBtn}) {
            btn.setBackground(cardBg(0xFF2F6BFF, 14));
            btn.setTextColor(0xFFFFFFFF);
            btn.setSingleLine(true);
            btn.setTextSize(narrowUi ? 14 : 16);
            btn.setGravity(android.view.Gravity.CENTER);
            btn.setPadding(dp(4), 0, dp(4), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1);
            lp.setMargins(dp(4), dp(8), dp(4), dp(8));
            row1.addView(btn, lp);
        }
        root.addView(row1);

        // Two big boxes side by side: 隔空翻页 | 激光笔模式
        LinearLayout boxRow = new LinearLayout(this);
        boxRow.setOrientation(narrow ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        root.addView(boxRow);
        LinearLayout swCard = card(boxRow);
        LinearLayout.LayoutParams leftLp = narrow
                ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
        leftLp.setMargins(0, dp(8), narrow ? 0 : dp(6), dp(8));
        swCard.setLayoutParams(leftLp);
        LinearLayout rightBox = card(boxRow);
        LinearLayout.LayoutParams rightLp = narrow
                ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
        rightLp.setMargins(narrow ? 0 : dp(6), dp(8), 0, dp(8));
        rightBox.setLayoutParams(rightLp);
        label(swCard, "隔空翻页", 18, 0xFF111111, true);
        label(rightBox, "激光笔模式", 18, 0xFF111111, true);
        Switch masterSwitch = makeSwitch("滑动翻页总开关", "enabled");
        swCard.addView(masterSwitch);
        ffSwitch = makeSwitch("双击笔身快进", "fastforward");
        swCard.addView(ffSwitch);
        Switch turnTapSw = makeSwitch("双击点击（模拟双击屏幕）", "turnTap");
        swCard.addView(turnTapSw);
        ffSwitch.setOnCheckedChangeListener((v, checked) -> {
            prefs.edit().putBoolean("fastforward", checked).apply();
            if (checked) writeTapMode(false);
            if (checked && turnTapSw.isChecked()) turnTapSw.setChecked(false);
            updateFfSideEnabled();
        });
        turnTapSw.setOnCheckedChangeListener((v, checked) -> {
            prefs.edit().putBoolean("turnTap", checked).apply();
            if (checked) writeTapMode(true);
            if (checked && ffSwitch.isChecked()) ffSwitch.setChecked(false);
            updateFfSideEnabled();
        });
        Runnable gateFf = () -> {
            boolean en = prefs.getBoolean("enabled", true);
            ffSwitch.setEnabled(en);
            ffSwitch.setAlpha(en ? 1f : 0.4f);
        };
        masterSwitchRef = masterSwitch;
        gateFfRef = gateFf;
        masterSwitch.setOnCheckedChangeListener((v, checked) -> {
            prefs.edit().putBoolean("enabled", checked).apply();
            gateFf.run();
            if (!syncingUi) {
                syncSystemState("air_mouse_turn_page_state", checked);
                if (checked) {
                    syncSystemState("air_mouse_laser_pointer_state", false);
                    if (laserRefresh != null) laserRefresh.run();
                }
            }
        });
        gateFf.run();
        LinearLayout laserCard = rightBox;
        // Desktop laser row under ff switch, route 1: write both system values
        final Button laserBtn = new Button(this);
        final boolean[] laserModeOn = {Settings.Global.getInt(getContentResolver(),
                "air_mouse_laser_pointer_state", 0) == 1};
        final Runnable markLaser = () -> {
            laserModeOn[0] = Settings.Global.getInt(getContentResolver(),
                    "air_mouse_laser_pointer_state", 0) == 1;
            boolean on = prefs.getBoolean("desktopLaser", true) && laserModeOn[0];
            laserBtn.setText("强制全局激光笔模式：" + (on ? "已开启" : "未开启"));
            laserBtn.setBackground(cardBg(on ? 0xFF2F6BFF : 0xFFE3E5EA, 14));
            laserBtn.setTextColor(on ? 0xFFFFFFFF : 0xFF8A8F98);
        };
        final long[] lastGreyTap = {0};
        laserBtn.setOnClickListener(v -> {
            boolean on = !laserModeOn[0];
            laserModeOn[0] = on;
            prefs.edit().putBoolean("desktopLaser", on).apply();
            syncSystemState("air_mouse_laser_pointer_state", on);
            if (on) {
                syncSystemState("air_mouse_turn_page_state", false);
                prefs.edit().putBoolean("enabled", false).apply();
                if (masterSwitchRef != null) {
                    syncingUi = true;
                    masterSwitchRef.setChecked(false);
                    syncingUi = false;
                }
                if (gateFfRef != null) gateFfRef.run();
            }
            markLaser.run();
            Toast.makeText(this, on ? "激光笔已开启，系统设置已同步"
                    : "激光笔已关闭，系统设置已同步", Toast.LENGTH_LONG).show();
        });
        markLaser.run();
        laserRefresh = markLaser;
        LinearLayout.LayoutParams laserLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        laserLp.setMargins(0, dp(8), 0, dp(4));
        laserCard.addView(laserBtn, laserLp);
        addSlider(laserCard, "激光笔滑动速度", "laserScroll", 3, 9,
            v -> (v + 1) + " 倍",
            "激光笔模式下滑动笔身滚动屏幕的倍数，越大滚得越快（默认 3 倍）",
            v -> v + 1, v -> Math.max(0, Math.min(9, v - 1)));


        // Sliders inside 隔空翻页 box
        LinearLayout slCard = swCard;
        addSlider(slCard, "滑动距离", "sensitivity", 50, 100,
            v -> Math.round(10 + v * 0.45f) + "% 屏高",
            "一次模拟滑动的距离，越大越容易判定翻页");
        addSlider(slCard, "滑动速度", "swipeMs", 160, 26,
            v -> (40 + v * 10) + " 毫秒",
            "一次模拟滑动的时长，越小越跟手；太小可能被认成点击（默认 160 毫秒）",
            v -> 40 + v * 10, v -> Math.max(0, Math.min(26, (v - 40) / 10)));
        addSlider(slCard, "回程键忽略窗口", "returnMs", 900, 20,
            v -> (v * 100) + " 毫秒",
            "滑动后笔会自动发反方向回程键，此窗口内的反方向信号会被忽略；太小会翻回去，太大反向滑动要多滑一次（默认 900 毫秒）",
            v -> v * 100, v -> Math.max(0, Math.min(20, v / 100)));


        // Cursor inside right box with realtime red-dot preview
        rightBox.addView(makeSwitch("激光笔光标调节", "cursor"));
        final android.view.View dotPreview = new android.view.View(this) {
            @Override protected void onDraw(android.graphics.Canvas c) {
                super.onDraw(c);
                // Same pixel formula and drawing as the desktop laser dot
                // in MainHook.showCursor, so preview size == actual size.
                int size = prefs.getInt("cursorSize", 50);
                float r = 14f + size * 0.25f;
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(0x55FF2020);
                c.drawCircle(cx, cy, r, paint);
                paint.setColor(0xFFFF2020);
                c.drawCircle(cx, cy, r * 0.62f, paint);
                paint.setColor(0xFFFFFFFF);
                c.drawCircle(cx - r * 0.15f, cy - r * 0.15f, r * 0.2f, paint);
            }
        };
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(90));
        rightBox.addView(dotPreview, dotLp);
        final TextView cursorLab = label(rightBox, "", 16, 0xFF111111, false);
        SeekBar cursorSeek = new SeekBar(this);
        cursorSeek.setMax(100);
        cursorSeek.setProgress(prefs.getInt("cursorSize", 50));
        cursorLab.setText("光标大小：" + cursorSeek.getProgress());
        cursorSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                cursorLab.setText("光标大小：" + progress);
                prefs.edit().putInt("cursorSize", progress).apply();
                dotPreview.invalidate();
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {
                final float scale = 0.5f + bar.getProgress() * 0.025f;
                new Thread(() -> {
                    try {
                        Runtime.getRuntime().exec(new String[]{"su", "-c",
                            "settings put system pointer_scale " + scale}).waitFor();
                    } catch (Exception ignored) {}
                }).start();
            }
        });
        gated.add(cursorSeek);
        rightBox.addView(cursorSeek);
        label(rightBox, "预览与桌面红点实际大小一致，拖动实时变化", 12, 0xFF8A8F98, false);

        // Per-app switches + ff side, sharing the row half-and-half with
        // the appreciation QR code card.
        LinearLayout appRow = new LinearLayout(this);
        appRow.setOrientation(narrow ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        root.addView(appRow);
        LinearLayout appCol = new LinearLayout(this);
        appCol.setOrientation(LinearLayout.VERTICAL);
        appRow.addView(appCol, narrow
                ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
        appCol.setVisibility(android.view.View.GONE);
        LinearLayout appCard = card(appCol);
        appCard.setLayoutParams(narrow
                ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout qrCol = new LinearLayout(this);
        qrCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams qrLp = narrow
                ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
        qrLp.setMargins(narrow ? 0 : dp(12), 0, 0, 0);
        appRow.addView(qrCol, qrLp);
        qrCol.setVisibility(android.view.View.GONE);
        label(rightBox, "赞赏", 18, 0xFF111111, true).setPadding(dp(4), dp(16), 0, 0);
        LinearLayout qrCard = card(rightBox);
        qrCard.setLayoutParams(narrow
                ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        try {
            android.widget.ImageView qr = new android.widget.ImageView(this);
            qr.setImageBitmap(android.graphics.BitmapFactory.decodeStream(
                    getAssets().open("zanshang.png")));
            qr.setAdjustViewBounds(true);
            qr.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            qrCard.addView(qr, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        } catch (Exception ignored) {}
        label(qrCard, "免责声明：本模块由 AI Agent 制作，仅供个人学习交流使用，如若侵权请联系删除。使用者须自行承担因安装使用造成的设备异常、数据丢失等一切风险，作者不承担任何责任。",
                13, 0xFF8A8F98, false).setPadding(0, dp(12), 0, 0);
        addAppRow(swCard, "抖音", "com.ss.android.ugc.aweme", "douyin");
        addAppRow(swCard, "哔哩哔哩", "tv.danmaku.bili", "bilibili");
        addAppRow(swCard, "QQ", "com.tencent.mobileqq", "qq");
        addAppRow(swCard, "微信", "com.tencent.mm", "wechat");
        addAppRow(swCard, "YouTube", "com.google.android.youtube", "youtube");
        addAppRow(swCard, "WPS", "cn.wps.moffice_eng", "wps");
        addAppRow(swCard, "荣耀笔记", "com.hihonor.notepad", "notepad");
        addAppRow(swCard, "图库", "com.hihonor.photos", "photos");
        addAppRow(swCard, "MD3音乐（上滑上一首/下滑下一首）", "com.apple.android.music", "md3music", true);
        addAppRow(swCard, "网易云音乐（上滑上一首/下滑下一首）", "com.netease.cloudmusic", "netease", true);
        addAppRow(swCard, "酷狗概念版（上滑上一首/下滑下一首）", "com.kugou.android.lite", "kugou", true);
        updateFfSideEnabled();


        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        final float[] pullStartY = {-1};
        scroll.setOnTouchListener((v, ev) -> {
            if (ev.getAction() == android.view.MotionEvent.ACTION_DOWN
                    && scroll.getScrollY() == 0) pullStartY[0] = ev.getY();
            if (ev.getAction() == android.view.MotionEvent.ACTION_UP && pullStartY[0] >= 0) {
                float dy = ev.getY() - pullStartY[0];
                pullStartY[0] = -1;
                if (dy > dp(120) && scroll.getScrollY() == 0) {
                    int cnt = prefs.getInt("pullCount", 0) + 1;
                    prefs.edit().putInt("pullCount", cnt).apply();
                    if (cnt >= 3) {
                        prefs.edit().putInt("pullCount", 0).apply();
                        new android.app.AlertDialog.Builder(this)
                            .setMessage("big 胆！这样是没有用的\uD83D\uDE0A")
                            .setPositiveButton("知道了", null).show();
                        return true;
                    }
                    Toast.makeText(this, "正在刷新手写笔状态…", Toast.LENGTH_SHORT).show();
                    recreate();
                    return true;
                }
            }
            return false;
        });
        scroll.setBackgroundColor(0xFFF2F3F7);
        scroll.addView(root);
        setContentView(scroll);
        setGated(false);
        requestRoot(false);
        if (!VERSION.equals(prefs.getString("lastSeenVersion", ""))) {
            prefs.edit().putString("lastSeenVersion", VERSION).apply();
            new android.app.AlertDialog.Builder(this)
                    .setTitle("解锁荣耀手写笔 v" + VERSION)
                    .setMessage(CHANGELOG)
                    .setPositiveButton("知道了", null)
                    .show();
        }
    }

    @Override protected void onResume() {
        super.onResume();
        syncRemotePrefs();
        if (laserRefresh != null) laserRefresh.run();
        if (masterSwitchRef != null) {
            boolean turnOn = Settings.Global.getInt(getContentResolver(),
                    "air_mouse_turn_page_state", 0) == 1;
            syncingUi = true;
            masterSwitchRef.setChecked(turnOn);
            prefs.edit().putBoolean("enabled", turnOn).apply();
            if (gateFfRef != null) gateFfRef.run();
            syncingUi = false;
        }
    }
    private interface Fmt { String f(int v); }
    private interface Conv { int f(int v); }
    private void addSlider(LinearLayout parent, String name, final String key, int def, int max,
                           final Fmt fmt, String hint) {
        addSlider(parent, name, key, def, max, fmt, hint, v -> v, v -> v);
    }
    private void addSlider(LinearLayout parent, String name, final String key, int def, int max,
                           final Fmt fmt, String hint, final Conv toStore, Conv fromStore) {
        final TextView lab = label(parent, "", 16, 0xFF111111, false);
        lab.setPadding(0, dp(10), 0, 0);
        SeekBar seek = new SeekBar(this);
        seek.setMax(max);
        int cur = prefs.getInt(key, def);
        seek.setProgress(Math.max(0, Math.min(max, fromStore.f(cur))));
        lab.setText(name + "：" + fmt.f(seek.getProgress()));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                lab.setText(name + "：" + fmt.f(progress));
                prefs.edit().putInt(key, toStore.f(progress)).apply();
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        gated.add(seek);
        parent.addView(seek);
        label(parent, hint, 12, 0xFF8A8F98, false);
    }

    private void addAppRow(LinearLayout parent, String name, final String pkg, String key) {
        addAppRow(parent, name, pkg, key, false);
    }
    private void addAppRow(LinearLayout parent, String name, final String pkg, String key, boolean music) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        Switch sw = makeSwitch(name + "  " + appVersion(pkg), key);
        if (narrowUi) sw.setTextSize(15);
        row.addView(sw, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        if (music) { parent.addView(row); return; }
        final android.widget.TextView posLab = narrowUi ? null
                : label(row, "快进位置", 13, 0xFF8A8F98, false);
        final Button left = new Button(this); left.setText("左侧");
        final Button center = new Button(this); center.setText("中间");
        final Button right = new Button(this); right.setText("右侧");
        final String sideKey = "ffSide_" + pkg;
        final String tapKey = "tapPos_" + pkg;
        Runnable mark = () -> {
            boolean tapMode = prefs.getBoolean("turnTap", true);
            if (posLab != null) posLab.setText(tapMode ? "双击位置" : "快进位置");
            String cur = tapMode ? prefs.getString(tapKey, "center")
                    : prefs.getString(sideKey, prefs.getString("ffSide", "right"));
            boolean en = tapMode || prefs.getBoolean("fastforward", true);
            Button[] bs = {left, center, right};
            String[] vs = {"left", "center", "right"};
            for (int i = 0; i < 3; i++) {
                boolean sel = vs[i].equals(cur) && (tapMode || i != 1);
                bs[i].setBackground(cardBg(en && sel ? 0xFF2F6BFF : 0xFFE3E5EA, 10));
                bs[i].setTextColor(en && sel ? 0xFFFFFFFF : 0xFF8A8F98);
                bs[i].setVisibility(!tapMode && i == 1
                        ? android.view.View.GONE : android.view.View.VISIBLE);
            }
        };
        left.setOnClickListener(v -> { prefs.edit().putString(
                prefs.getBoolean("turnTap", true) ? tapKey : sideKey, "left").apply(); mark.run(); });
        center.setOnClickListener(v -> { prefs.edit().putString(tapKey, "center").apply(); mark.run(); });
        right.setOnClickListener(v -> { prefs.edit().putString(
                prefs.getBoolean("turnTap", true) ? tapKey : sideKey, "right").apply(); mark.run(); });
        left.setTag(mark); center.setTag(mark); right.setTag(mark);
        ffSideBtns.add(left); ffSideBtns.add(center); ffSideBtns.add(right);
        gated.add(left); gated.add(center); gated.add(right);
        for (Button btn : new Button[]{left, center, right}) {
            btn.setTextSize(narrowUi ? 13 : 16);
            btn.setSingleLine(true);
            btn.setPadding(dp(2), 0, dp(2), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    dp(narrowUi ? 56 : 72), dp(40));
            lp.setMargins(dp(4), 0, 0, 0);
            row.addView(btn, lp);
        }
        mark.run();
        parent.addView(row);
    }

    private void updateFfSideEnabled() {
        boolean en = prefs.getBoolean("turnTap", true)
                || prefs.getBoolean("fastforward", true);
        for (Button btn : ffSideBtns) {
            btn.setEnabled(en);
            Object tag = btn.getTag();
            if (tag instanceof Runnable) ((Runnable) tag).run();
        }
    }

    static String reverseChangelog(String log) {
        String[] parts = log.split("(?=v\\d+\\.\\d+)");
        StringBuilder sb = new StringBuilder();
        for (int i = parts.length - 1; i >= 0; i--) sb.append(parts[i]);
        return sb.toString();
    }
    private void showChangelog() {
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        TextView tv = new TextView(this);
        tv.setText(CHANGELOG);
        tv.setTextSize(15);
        tv.setPadding(48, 32, 48, 32);
        sv.addView(tv);
        new android.app.AlertDialog.Builder(this)
                .setTitle("更新日志")
                .setView(sv)
                .setPositiveButton("关闭", null)
                .show();
    }

    private void scanLog(final Button logBtn) {
        new Thread(() -> {
            String log = LogActivity.readModuleLog();
            int count = 0, idx = 0;
            while ((idx = log.indexOf("Exception in hooker", idx)) >= 0) { count++; idx += 10; }
            final int c = count;
            runOnUiThread(() -> {
                if (c > 0) {
                    logBtn.setText("异常日志(" + c + ")");
                    logBtn.setBackgroundColor(0xFFD32F2F);
                    logBtn.setTextColor(0xFFFFFFFF);
                } else {
                    logBtn.setText("异常日志");
                }
            });
        }).start();
    }


    private String appVersion(String pkg) {
        try { return "v" + getPackageManager().getPackageInfo(pkg, 0).versionName; }
        catch (Exception e) { return "未安装"; }
    }

    private void setGated(boolean enabled) {
        for (View view : gated) view.setEnabled(enabled);
        if (rootBtn != null) rootBtn.setText(enabled ? "Root 已授予" : "授予 Root 权限");
        if (enabled) updateFfSideEnabled();
    }

    private void requestRoot(final boolean toast) {
        new Thread(() -> {
            boolean ok = false;
            try {
                Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
                ok = p.waitFor() == 0;
            } catch (Exception ignored) {}
            final boolean result = ok;
            if (!result) FactoryRestore.restoreIfNoRoot(getApplicationContext());
            runOnUiThread(() -> {
                setGated(result);
                if (toast) Toast.makeText(this,
                    result ? "Root 权限已授予，下方功能已生效" : "未获得 Root，请在 KernelSU 管理器里给本应用授权",
                    Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    private Switch makeSwitch(String label, final String key) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(18);
        s.setPadding(0, dp(10), 0, dp(10));
        s.setChecked(prefs.getBoolean(key, true));
        s.setOnCheckedChangeListener((v, checked) -> prefs.edit().putBoolean(key, checked).apply());
        gated.add(s);
        return s;
    }

    private String penSerial = "";
    private void refreshPenInfo(TextView tv) {
        android.content.ContentResolver cr = getContentResolver();
        String model = Settings.Global.getString(cr, "honor_bt_pencil_model_number");
        int batt = Settings.Global.getInt(cr, "honor_bt_pencil_battery_level", -1);
        int charging = Settings.Global.getInt(cr, "honor_bt_pencil_charging_state", 0);
        int conn = Settings.Global.getInt(cr, "honor_bt_pencil_connection_state", 0);
        String hw = Settings.Global.getString(cr, "honor_bt_pencil_hardware_version");
        String fw = Settings.Global.getString(cr, "honor_bt_pencil_software_version");
        tv.setText("✎ " + (model == null ? "手写笔" : model)
            + (conn == 2 ? "（已连接）" : "（未连接）") + "\n"
            + "电量：" + (batt < 0 ? "未知" : batt + "%" + (charging == 1 ? " 充电中" : "")) + "\n"
            + "型号：" + (model == null ? "未知" : model) + "\n"
            + "序列号：" + penSerial + "\n"
            + "硬件版本：" + (hw == null ? "未知" : hw) + "\n"
            + "固件版本：" + (fw == null ? "未知" : fw));
    }
    private void dispatchPenCmd(int cmd) {
        try {
            byte[] msg = new byte[]{0x2d, 0x09, 0x01, 0x01, (byte) cmd};
            android.content.Intent it = new android.content.Intent(
                "com.hihonor.hnbluetoothpencilmanager.STYLUS_MESSAGE_SERVICE");
            it.setPackage("com.hihonor.hnbluetoothpencilmanager");
            it.putExtra("msg", msg);
            it.putExtra("msgLength", msg.length);
            it.putExtra("deviceType", "stylus");
            startService(it);
        } catch (Exception ignored) {}
    }
    private void readPenSerial(final TextView tv) {
        // Same source the system stylus settings use: the Honor bluetooth
        // pencil manager provider, call "getPencilSN". Fall back to running
        // the same call via root shell if the provider rejects our uid.
        new Thread(() -> {
            String serial = null;
            try {
                android.os.Bundle b = getContentResolver().call(
                    android.net.Uri.parse("content://com.hihonor.hnbluetoothpencilmanager"),
                    "getPencilSN", null, null);
                if (b != null) serial = b.getString("honor_bt_pencil_serial_id");
            } catch (Exception ignored) {}
            if (serial == null || serial.trim().isEmpty()) {
                try {
                    Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c",
                        "content call --uri content://com.hihonor.hnbluetoothpencilmanager --method getPencilSN"});
                    java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(proc.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    proc.waitFor();
                    java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("honor_bt_pencil_serial_id=([^,}]+)").matcher(sb.toString());
                    if (m.find()) serial = m.group(1);
                } catch (Exception ignored) {}
            }
            penSerial = (serial == null || serial.trim().isEmpty()) ? "未知" : serial.trim();
            runOnUiThread(() -> refreshPenInfo(tv));
        }).start();
    }


    // Mirror local settings into the framework remote preferences that
    // hooked apps read via the modern Xposed API.
    private void writeTapMode(boolean tap) {
        try { Settings.Global.putInt(getContentResolver(), "penflip_tap_mode", tap ? 1 : 0); }
        catch (Throwable ignored) {}
        new Thread(() -> { try {
            Runtime.getRuntime().exec(new String[]{"su", "-c",
                "settings put global penflip_tap_mode " + (tap ? 1 : 0)}).waitFor();
        } catch (Exception ignored) {} }).start();
    }
    private static SharedPreferences.OnSharedPreferenceChangeListener remoteMirror;
    private void syncRemotePrefs() {
        try {
            io.github.libxposed.service.XposedServiceHelper.registerListener(
                new io.github.libxposed.service.XposedServiceHelper.OnServiceListener() {
                    public void onServiceBind(io.github.libxposed.service.XposedService service) {
                        try {
                            final SharedPreferences remote = service.getRemotePreferences("penflip");
                            SharedPreferences.Editor ed = remote.edit();
                            for (java.util.Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                                Object v = e.getValue();
                                if (v instanceof Boolean) ed.putBoolean(e.getKey(), (Boolean) v);
                                else if (v instanceof Integer) ed.putInt(e.getKey(), (Integer) v);
                                else if (v instanceof String) ed.putString(e.getKey(), (String) v);
                                else if (v instanceof Long) ed.putLong(e.getKey(), (Long) v);
                                else if (v instanceof Float) ed.putFloat(e.getKey(), (Float) v);
                            }
                            ed.apply();
                            remoteMirror = (sp, key) -> {
                                try {
                                    Object v = sp.getAll().get(key);
                                    SharedPreferences.Editor e2 = remote.edit();
                                    if (v instanceof Boolean) e2.putBoolean(key, (Boolean) v);
                                    else if (v instanceof Integer) e2.putInt(key, (Integer) v);
                                    else if (v instanceof String) e2.putString(key, (String) v);
                                    else if (v instanceof Long) e2.putLong(key, (Long) v);
                                    else if (v instanceof Float) e2.putFloat(key, (Float) v);
                                    else e2.remove(key);
                                    e2.apply();
                                } catch (Throwable ignored) {}
                            };
                            prefs.registerOnSharedPreferenceChangeListener(remoteMirror);
                        } catch (Throwable ignored) {}
                    }
                    public void onServiceDied(io.github.libxposed.service.XposedService service) {}
                });
        } catch (Throwable ignored) {}
    }
}
