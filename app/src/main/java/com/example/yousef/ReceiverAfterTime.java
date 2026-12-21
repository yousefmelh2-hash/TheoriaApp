package com.example.yousef;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;

public class ReceiverAfterTime extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // 1. Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "reminder_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_info) // required icon
                .setContentTitle("Reminder")
                .setContentText("48 hours have passed!")
                .setAutoCancel(true); // closes when tapped

        // 2. Show the notification
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        nm.notify(1001, builder.build());

        // 3. Schedule the next alarm 48 hours from now
        AlarmManager am = context.getSystemService(AlarmManager.class);
        Intent nextIntent = new Intent(context, ReceiverAfterTime.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, 1001,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long nextTime = System.currentTimeMillis() + (2L * AlarmManager.INTERVAL_DAY);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTime, pending);
    }
}