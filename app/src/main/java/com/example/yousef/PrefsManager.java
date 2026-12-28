package com.example.yousef;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static final String KEY_NAME = "name";
    private static final String KEY_DATE = "date";
    private static final String KEY_NOTIFICATIONFREQUENCY = "day";
    private static final String KEY_NOTIFICATION_HOUR = "notification_hour";
    private static final String KEY_NOTIFICATION_MINUTE = "notification_minute";
    private SharedPreferences prefs;

    // מטרה של פעולה זו היא בנאי, מקבלים Context מהמסך שקוראים ממנו, כדי שתהיה גישה למערכת הקבצים, ופותחים את הקובץ ה-XML במצב פרטי.
    public PrefsManager(Context context) {
// פתיחת קובץ ההגדרות במצב פרטי
        prefs = context.getSharedPreferences("MySettings", Context.MODE_PRIVATE); // the data is only stored in this app and cannot be accessed by other apps
    }
// מטרה של פעולה זו היא לשמור את הזמן של ההתראות בשעה ודקה מסוימת
    public void saveNotificationTime(int hour, int minute) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_NOTIFICATION_HOUR, hour);
        editor.putInt(KEY_NOTIFICATION_MINUTE, minute);
        editor.apply();
    }

    // מטרה של פעולה זו היא לשמור את השם של המשתמש
    public void saveName(String name){
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_NAME, name);
        editor.apply();
    }
    // שומר תאריך כמחרוזת (למשל "30/11/2026")
    public void saveExamDate(String date) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_DATE, date);
        editor.apply();
    }
    // שומר את התדירות של ההתראות
    public void saveNotificationFrequency(int hours) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_NOTIFICATIONFREQUENCY, hours);
        editor.apply();
    }


    // מטרה של פעולה זו היא להחזיר את השם של המשתמש
public String getName(){
        return prefs.getString(KEY_NAME, "אורח");
    }
    // מטרה של פעולה זו היא להחזיר את התאריך של הבחינה של המשתמש
    public String getExamDate() {
        return prefs.getString(KEY_DATE, "30/11/2027");
    }
    // מטרה של פעולה זו היא לבדוק אם כבר יש למשתמש שם כדי שהמסך הראשון לא יופיע שוב
    public boolean hasName() {
        String savedName = prefs.getString(KEY_NAME, "");
        return savedName != null && !savedName.trim().isEmpty();
    }
    // Get notification frequency
    public int getNotificationFrequency() {
        return prefs.getInt(KEY_NOTIFICATIONFREQUENCY, 48); // Default to 48 hours if not set
    }

    public int getNotificationHour() { // get the notification hour
        return prefs.getInt(KEY_NOTIFICATION_HOUR, 18);
    }

    public int getNotificationMinute() {// get the notification minute
        return prefs.getInt(KEY_NOTIFICATION_MINUTE, 0);
    }
}

