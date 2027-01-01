package com.quanye.timeweather;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.util.Log;

public class WeatherWidgetProvider extends AppWidgetProvider {
    private static final String TAG = "TimeWeather";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        // 先确保周期刷新任务已注册，再做渲染，避免渲染异常影响定时刷新
        WeatherJobService.schedule(context);
        for (int id : appWidgetIds) {
            try {
                appWidgetManager.updateAppWidget(id, WidgetRenderer.build(context));
            } catch (Throwable t) {
                Log.w(TAG, "update widget failed: " + id, t);
            }
        }
        WeatherRepository.refreshAsync(context, false, null);
    }

    @Override
    public void onEnabled(Context context) {
        WeatherJobService.schedule(context);
        WeatherRepository.refreshAsync(context, false, null);
    }

    @Override
    public void onDisabled(Context context) {
        WeatherJobService.cancel(context);
    }
}
