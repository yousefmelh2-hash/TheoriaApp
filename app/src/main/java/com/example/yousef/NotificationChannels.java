package com.example.yousef;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;

public class NotificationChannels extends Application  {  //   אנדרויד מפעיל את המחלקה בתחילת הרצת האפליקציה
    public static final String CHANNEL_1_ID = "reminders";

    @Override
    public void onCreate() {    // מטרה של פעולה זו היא לאתחל את המחקלה ואת הפעולות שבה בזמן הרצת האפליקציה
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_1_ID, "Reminders", NotificationManager.IMPORTANCE_HIGH);NotificationManager manager = getSystemService(NotificationManager.class);
                manager.createNotificationChannel(channel);
    }

}
