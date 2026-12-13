package com.sun.aiposeestimationfitnesstrainer;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import com.sun.aiposeestimationfitnesstrainer.utils.Constants;

import java.util.Calendar;

public final class DailyReminderScheduler {

    private static final String TAG = "DailyReminderScheduler";
    private static final int REQUEST_CODE = 4201;
    private static final long DAILY_INTERVAL_MILLIS = 24L * 60L * 60L * 1000L;

    private DailyReminderScheduler() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    public static void schedule(Context context, int hour, int minute) {
        if (context == null || hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Invalid daily reminder time.");
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            throw new IllegalStateException("Alarm service is unavailable.");
        }

        Calendar nextAlarm = Calendar.getInstance();
        nextAlarm.set(Calendar.HOUR_OF_DAY, hour);
        nextAlarm.set(Calendar.MINUTE, minute);
        nextAlarm.set(Calendar.SECOND, 0);
        nextAlarm.set(Calendar.MILLISECOND, 0);
        if (nextAlarm.getTimeInMillis() <= System.currentTimeMillis()) {
            nextAlarm.add(Calendar.DAY_OF_YEAR, 1);
        }
        alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                nextAlarm.getTimeInMillis(),
                DAILY_INTERVAL_MILLIS,
                getPendingIntent(context));
    }

    public static void scheduleSavedReminder(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                Constants.PREF_NAME, Context.MODE_PRIVATE);
        if (!preferences.getBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, false)) {
            return;
        }
        int hour = preferences.getInt(Constants.KEY_DAILY_REMINDER_HOUR, 8);
        int minute = preferences.getInt(Constants.KEY_DAILY_REMINDER_MINUTE, 0);
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            Log.e(TAG, "Stored daily reminder time is invalid; disabling it.");
            preferences.edit()
                    .putBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, false)
                    .apply();
            return;
        }
        schedule(context, hour, minute);
    }

    public static void cancel(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pendingIntent = getPendingIntent(context);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
        pendingIntent.cancel();
    }

    private static PendingIntent getPendingIntent(Context context) {
        Intent intent = new Intent(context, DailyReminderReceiver.class)
                .setAction(DailyReminderReceiver.ACTION_DAILY_REMINDER);
        return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
