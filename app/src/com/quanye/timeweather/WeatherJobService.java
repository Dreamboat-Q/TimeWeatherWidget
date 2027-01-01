package com.quanye.timeweather;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** 每 30 分钟后台刷一次天气（JobScheduler 定时任务，重启后仍保留）。 */
public class WeatherJobService extends JobService {
    private static final String TAG = "TimeWeather";
    private static final String DIAG_PREFS = "job_diag";
    private static final String KEY_DIAG = "job_diag";
    private static final int JOB_ID = 3001;
    private static final long PERIOD_MS = 30L * 60L * 1000L;

    /** 确保周期任务已注册；返回诊断文本（ok:... / err:...），异常不再静默吞掉。 */
    static String ensureScheduled(Context context) {
        try {
            JobScheduler js = context.getSystemService(JobScheduler.class);
            if (js == null) {
                return saveDiag(context, "err: no JobScheduler service");
            }
            if (js.getPendingJob(JOB_ID) != null) {
                return saveDiag(context, "ok: pending");
            }
            JobInfo job = new JobInfo.Builder(JOB_ID, new ComponentName(context, WeatherJobService.class))
                    .setPeriodic(PERIOD_MS)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(true)
                    .build();
            int r = js.schedule(job);
            if (r == JobScheduler.RESULT_SUCCESS) {
                return saveDiag(context, "ok: scheduled");
            }
            // 持久化任务被拒时退回非持久化再试一次，至少本次开机期间能定时刷新
            JobInfo plain = new JobInfo.Builder(JOB_ID, new ComponentName(context, WeatherJobService.class))
                    .setPeriodic(PERIOD_MS)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .build();
            int r2 = js.schedule(plain);
            return saveDiag(context, "first=" + r + ", retry=" + r2);
        } catch (Throwable t) {
            Log.w(TAG, "job schedule failed", t);
            return saveDiag(context, "err: " + t);
        }
    }

    static void schedule(Context context) {
        ensureScheduled(context);
    }

    static boolean isScheduled(Context context) {
        try {
            JobScheduler js = context.getSystemService(JobScheduler.class);
            return js != null && js.getPendingJob(JOB_ID) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    static String getDiag(Context context) {
        try {
            return context.getApplicationContext()
                    .getSharedPreferences(DIAG_PREFS, Context.MODE_PRIVATE)
                    .getString(KEY_DIAG, "从未执行");
        } catch (Throwable t) {
            return "err: " + t;
        }
    }

    private static String saveDiag(Context context, String s) {
        String stamp = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
        String text = s + " @" + stamp;
        Log.i(TAG, "job " + text);
        try {
            context.getApplicationContext()
                    .getSharedPreferences(DIAG_PREFS, Context.MODE_PRIVATE)
                    .edit().putString(KEY_DIAG, text).apply();
        } catch (Throwable ignored) {
        }
        return text;
    }

    static void cancel(Context context) {
        try {
            JobScheduler js = context.getSystemService(JobScheduler.class);
            if (js != null) {
                js.cancel(JOB_ID);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        WeatherRepository.refreshAsync(getApplicationContext(), false, () -> {
            new Handler(Looper.getMainLooper()).post(() -> jobFinished(params, false));
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}
