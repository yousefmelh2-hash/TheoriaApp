package com.example.yousef;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class ReceiverAfterTime extends BroadcastReceiver {
    private static int notificationId = 1001;
    private static final int ALARM_REQUEST_CODE = 1001;

    @Override
    public void onReceive(Context context, Intent intent) {
        // 1. Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "reminders")
                .setSmallIcon(android.R.drawable.ic_dialog_info) // required icon
                .setContentTitle("היי")
                .setContentText("תרגול עוזר לך להצליח ככל האפשר במבחן העיוני! נא תתרגל שאלות")
                .setAutoCancel(true); // closes when tapped

        // 2. Show the notification
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) {
            nm.notify(notificationId++, builder.build());
        }
        // 3. Get the notification frequency from SharedPreferences
        PrefsManager manager = new PrefsManager(context);

        int hours = manager.getNotificationFrequency();



        // 4. Schedule the next alarm
        AlarmManager am = context.getSystemService(AlarmManager.class);

        if (am == null) {
            return;
        }

        Intent nextIntent = new Intent(context, ReceiverAfterTime.class);

        PendingIntent pending = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        int hour = manager.getNotificationHour();
        int minute = manager.getNotificationMinute();

        Calendar next = Calendar.getInstance();

        next.add(Calendar.DAY_OF_YEAR, hours / 24);

        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        long nextTime = next.getTimeInMillis();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && am.canScheduleExactAlarms()) {

            am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTime,
                    pending
            );

        } else {

            am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTime,
                    pending
            );
        }
    }
}
