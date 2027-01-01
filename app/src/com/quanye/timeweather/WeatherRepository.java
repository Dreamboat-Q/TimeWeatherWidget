package com.quanye.timeweather;

import android.content.Context;
import android.util.Log;

/** 统一收口天气刷新的并发/节流，刷新完统一更新所有桌面小部件。 */
final class WeatherRepository {
    private static final String TAG = "TimeWeather";
    private static final long MIN_INTERVAL_MS = 5L * 60L * 1000L;
    private static final Object LOCK = new Object();
    private static boolean inFlight = false;

    private WeatherRepository() {
    }

    static void refreshAsync(Context context, boolean force, Runnable onDone) {
        final Context app = context.getApplicationContext();
        long now = System.currentTimeMillis();

        synchronized (LOCK) {
            if (inFlight) {
                if (onDone != null) {
                    onDone.run();
                }
                return;
            }
            long lastAttempt = WeatherStore.getLastAttempt(app);
            if (!force && now - lastAttempt < MIN_INTERVAL_MS) {
                if (onDone != null) {
                    onDone.run();
                }
                return;
            }
            inFlight = true;
            WeatherStore.setLastAttempt(app, now);
        }

        new Thread(() -> {
            try {
                WeatherFetcher.Result r = WeatherFetcher.fetch(app);
                WeatherStore.saveWeather(app, r.temp, r.code);
            } catch (Throwable t) {
                Log.w(TAG, "weather refresh failed", t);
            }
            try {
                WidgetRenderer.updateAll(app);
            } catch (Throwable t) {
                Log.w(TAG, "widget update failed", t);
            }
            synchronized (LOCK) {
                inFlight = false;
            }
            if (onDone != null) {
                onDone.run();
            }
        }, "weather-refresh").start();
    }
}
