package com.quanye.timeweather;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;\nimport android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** 说明页：展示状态 + 手动刷新/重试权限 + 添加小部件提示。 */
public class MainActivity extends Activity {
    private TextView status;
    private TextView diag;
    private TextView perm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        root.setPadding(p, p, p, p);
        applyInsets(root);

        TextView title = new TextView(this);
        title.setText("时间天气 4×1");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        root.addView(title);

        status = new TextView(this);
        status.setTextSize(16);
        status.setTextColor(Color.WHITE);
        status.setPadding(0, dp(12), 0, dp(4));
        root.addView(status);

        diag = new TextView(this);
        diag.setTextSize(13);
        diag.setTextColor(Color.parseColor("#AAB4C3"));
        diag.setPadding(0, dp(2), 0, dp(10));
        root.addView(diag);

        Button refresh = new Button(this);
        refresh.setText("立即刷新天气");
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WeatherJobService.schedule(MainActivity.this);
                WeatherRepository.refreshAsync(MainActivity.this, true, new Runnable() {
                    @Override
                    public void run() {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                refreshStatus();
                            }
                        });
                    }
                });
                status.setText("正在刷新…");
            }
        });
        root.addView(refresh);

        perm = new TextView(this);
        perm.setTextSize(13);
        perm.setTextColor(Color.parseColor("#AAB4C3"));
        perm.setPadding(0, dp(10), 0, 0);
        root.addView(perm);

        TextView steps = new TextView(this);
        steps.setTextSize(14);
        steps.setTextColor(Color.parseColor("#D7DEE8"));
        steps.setLineSpacing(dp(4), 1f);
        steps.setPadding(0, dp(14), 0, 0);
        steps.setText("添加到桌面（小米 / 澎湃 OS）：\n"
                + "1. 桌面长按空白处进入编辑\n"
                + "2. 左下角「添加小部件」→ 全部应用 → 拉到底选「安卓小部件」\n"
                + "3. 找到「时间天气 4×1」拖到桌面\n\n"
                + "点击说明：\n"
                + "· 点时间 → 时钟（闹钟页）\n"
                + "· 点日期 → 日历\n"
                + "· 点天气 → 小米天气\n"
                + "首次点击如果弹「启动应用」确认框，选「始终允许」即可。\n\n"
                + "天气来自 Open-Meteo，不用 API Key；每 30 分钟自动刷新一次，想立刻更新就点上面的按钮。");
        root.addView(steps);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#1E2A3C"));
        scroll.addView(root);
        setContentView(scroll);
    }

    private void applyInsets(View root) {
        if (Build.VERSION.SDK_INT >= 23) {
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    v.setPadding(dp(20), dp(20) + insets.getSystemWindowInsetTop(),
                            dp(20), dp(20) + insets.getSystemWindowInsetBottom());
                    return insets;
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        WeatherJobService.schedule(this);
        refreshStatus();
    }

    private void refreshStatus() {
        if (WeatherStore.hasWeather(this)) {
            long t = WeatherStore.getUpdatedAt(this);
            String when = t <= 0 ? "" : new java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.CHINA)
                    .format(new java.util.Date(t));
            status.setText("当前天气：" + WeatherCode.emoji(WeatherStore.getCode(this)) + " "
                    + WeatherCode.desc(WeatherStore.getCode(this)) + "  " + WeatherStore.getTemp(this) + "°\n"
                    + "更新时间：" + when);
        } else {
            status.setText("天气数据还没拉到：确认联网后点下面的按钮，或点桌面小部件上的天气区域进天气 App。");
        }
        diag.setText("自动刷新：" + (WeatherJobService.isScheduled(this) ? "已开启" : "未开启")
                + "（" + WeatherJobService.getDiag(this) + "）");
        boolean granted = checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                == android.content.pm.PackageManager.PERMISSION_GRANTED;
        perm.setText(granted
                ? "定位权限：已允许（用于按所在城市取天气；拿不到就沿用上次城市，再不行默认长沙）"
                : "定位权限：未允许——可执行 adb shell pm grant com.quanye.timeweather android.permission.ACCESS_COARSE_LOCATION，否则按长沙取天气");
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
