package com.quanye.timeweather;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.AlarmClock;
import android.view.View;
import android.widget.RemoteViews;

/** 生成小部件 RemoteViews：三块可点击区域 + 天气文案。 */
final class WidgetRenderer {
    private static final String CLOCK_PKG = "com.android.deskclock";
    private static final String CLOCK_CLS = "com.android.deskclock.DeskClockTabActivity";
    private static final String CAL_PKG = "com.android.calendar";
    private static final String CAL_CLS = "com.android.calendar.homepage.AllInOneActivity";
    private static final String WEATHER_PKG = "com.miui.weather2";
    private static final String WEATHER_CLS = "com.miui.weather2.ActivityWeatherMain";

    private WidgetRenderer() {
    }

    static void updateAll(Context context) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, WeatherWidgetProvider.class));
            for (int id : ids) {
                mgr.updateAppWidget(id, build(context));
            }
        } catch (Throwable ignored) {
        }
    }

    static RemoteViews build(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_time_weather);

        views.setOnClickPendingIntent(R.id.time_text,
                activity(context, CLOCK_PKG, CLOCK_CLS, fallback(AlarmClock.ACTION_SHOW_ALARMS), 101));
        views.setOnClickPendingIntent(R.id.date_text,
                activity(context, CAL_PKG, CAL_CLS, fallback(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR), 102));
        views.setOnClickPendingIntent(R.id.weather_block,
                activity(context, WEATHER_PKG, WEATHER_CLS, null, 103));

        if (WeatherStore.hasWeather(context)) {
            int code = WeatherStore.getCode(context);
            int temp = WeatherStore.getTemp(context);
            views.setTextViewText(R.id.weather_icon, WeatherCode.emoji(code));
            String tempStr = String.valueOf(temp);
            if (tempStr.length() > 1) {
                String tens = tempStr.substring(0, tempStr.length() - 1);
                views.setTextViewText(R.id.weather_temp_tens, tens);
                views.setTextViewText(R.id.weather_temp_tens_outline, tens);
                views.setViewVisibility(R.id.weather_temp_tens_box, View.VISIBLE);
                views.setTextViewText(R.id.weather_temp_ones, tempStr.substring(tempStr.length() - 1));
            } else {
                views.setViewVisibility(R.id.weather_temp_tens_box, View.GONE);
                views.setTextViewText(R.id.weather_temp_ones, tempStr);
            }
            views.setTextViewText(R.id.weather_desc, WeatherCode.desc(code));
        }
        return views;
    }

    private static Intent fallback(String action) {
        return new Intent(action);
    }

    private static PendingIntent activity(Context context, String pkg, String cls, Intent fallback, int requestCode) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.setComponent(new ComponentName(pkg, cls));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (intent.resolveActivity(context.getPackageManager()) == null && fallback != null) {
            intent = fallback;
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        }
        return PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
