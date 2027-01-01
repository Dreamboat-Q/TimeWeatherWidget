package com.quanye.timeweather;

import android.content.Context;
import android.content.SharedPreferences;

/** 小部件天气缓存 + 位置缓存，全部存 SharedPreferences（小部件进程直接读） */
final class WeatherStore {
    private static final String PREFS = "weather_store";
    private static final String KEY_HAS = "has_weather";
    private static final String KEY_TEMP = "temp";
    private static final String KEY_CODE = "code";
    private static final String KEY_UPDATED = "updated_at";
    private static final String KEY_LAST_ATTEMPT = "last_attempt";
    private static final String KEY_LAT = "lat";
    private static final String KEY_LON = "lon";

    private WeatherStore() {
    }

    static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void saveWeather(Context context, int temp, int code) {
        prefs(context).edit()
                .putBoolean(KEY_HAS, true)
                .putInt(KEY_TEMP, temp)
                .putInt(KEY_CODE, code)
                .putLong(KEY_UPDATED, System.currentTimeMillis())
                .apply();
    }

    static boolean hasWeather(Context context) {
        return prefs(context).getBoolean(KEY_HAS, false);
    }

    static int getTemp(Context context) {
        return prefs(context).getInt(KEY_TEMP, 0);
    }

    static int getCode(Context context) {
        return prefs(context).getInt(KEY_CODE, -1);
    }

    static long getUpdatedAt(Context context) {
        return prefs(context).getLong(KEY_UPDATED, 0L);
    }

    static long getLastAttempt(Context context) {
        return prefs(context).getLong(KEY_LAST_ATTEMPT, 0L);
    }

    static void setLastAttempt(Context context, long when) {
        prefs(context).edit().putLong(KEY_LAST_ATTEMPT, when).apply();
    }

    static double getLat(Context context, double fallback) {
        return Double.longBitsToDouble(prefs(context).getLong(KEY_LAT, Double.doubleToLongBits(fallback)));
    }

    static double getLon(Context context, double fallback) {
        return Double.longBitsToDouble(prefs(context).getLong(KEY_LON, Double.doubleToLongBits(fallback)));
    }

    static void storeLocation(Context context, double lat, double lon) {
        prefs(context).edit()
                .putLong(KEY_LAT, Double.doubleToLongBits(lat))
                .putLong(KEY_LON, Double.doubleToLongBits(lon))
                .apply();
    }
}
