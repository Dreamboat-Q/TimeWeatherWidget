package com.quanye.timeweather;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** 取位置（粗定位，失败回退长沙）-> 调 Open-Meteo 拿当前温度与天气码。 */
final class WeatherFetcher {
    private static final double DEFAULT_LAT = 28.2282;
    private static final double DEFAULT_LON = 112.9388;

    static final class Result {
        final int temp;
        final int code;

        Result(int temp, int code) {
            this.temp = temp;
            this.code = code;
        }
    }

    private WeatherFetcher() {
    }

    static Result fetch(Context context) throws Exception {
        double[] loc = locate(context);
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + loc[0]
                + "&longitude=" + loc[1] + "&current=temperature_2m,weather_code&timezone=auto";
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("Accept", "application/json");
        try {
            if (conn.getResponseCode() != 200) {
                throw new IllegalStateException("HTTP " + conn.getResponseCode());
            }
            String body = readAll(conn.getInputStream());
            JSONObject cur = new JSONObject(body).getJSONObject("current");
            double t = cur.getDouble("temperature_2m");
            int code = cur.optInt("weather_code", 3);
            return new Result((int) Math.round(t), code);
        } finally {
            conn.disconnect();
        }
    }

    private static double[] locate(Context context) {
        double lat = WeatherStore.getLat(context, DEFAULT_LAT);
        double lon = WeatherStore.getLon(context, DEFAULT_LON);
        try {
            if (Build.VERSION.SDK_INT >= 23
                    && context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                return new double[]{lat, lon};
            }
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) {
                return new double[]{lat, lon};
            }
            Location best = null;
            List<String> providers = lm.getProviders(true);
            if (providers != null) {
                for (String provider : providers) {
                    try {
                        Location l = lm.getLastKnownLocation(provider);
                        if (l != null && (best == null || l.getTime() > best.getTime())) {
                            best = l;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (best != null) {
                lat = best.getLatitude();
                lon = best.getLongitude();
                WeatherStore.storeLocation(context, lat, lon);
            }
        } catch (Throwable ignored) {
        }
        return new double[]{lat, lon};
    }

    private static String readAll(InputStream in) throws Exception {
        try {
            byte[] buf = new byte[4096];
            StringBuilder sb = new StringBuilder();
            int n;
            while ((n = in.read(buf)) > 0) {
                sb.append(new String(buf, 0, n, StandardCharsets.UTF_8));
            }
            return sb.toString();
        } finally {
            in.close();
        }
    }
}
