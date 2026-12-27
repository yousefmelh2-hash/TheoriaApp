package com.example.yousef;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class ReceiverAfterTime extends BroadcastReceiver {
    private static int notificationId = 1001;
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

        // 3. Schedule the next alarm 48 hours from now
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) {
            return;
        }
        Intent nextIntent = new Intent(context, ReceiverAfterTime.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, 1001,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long nextTime = System.currentTimeMillis() + (2L * AlarmManager.INTERVAL_DAY); // 48 hours from now
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTime, pending); // מפעילים כאשר יש אישור להתראות זמן מדויקות
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTime, pending); // מפעילים כאשר אין אישור להתראות זמן מדויקות
            }
        }
    }
