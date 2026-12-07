package com.example.yousef;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static final String KEY_NAME = "name";
    private static final String NOTIFICATIONS="notifications";
    private static final String KEY_DATE = "date";
    private SharedPreferences prefs;

    // מטרה של פעולה זו היא בנאי, מקבלים Context מהמסך שקוראים ממנו, כדי שתהיה גישה למערכת הקבצים, ופותחים את הקובץ ה-XML במצב פרטי.
    public PrefsManager(Context context) {
// פתיחת קובץ ההגדרות במצב פרטי
        prefs = context.getSharedPreferences("MySettings", Context.MODE_PRIVATE); // the data is only stored in this app and cannot be accessed by other apps
    }
    // מטרה של פעולה זו היא לשמור את השם של המשתמש
    public void saveName(String name){
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_NAME, name);
        editor.apply();
    }
    // מטרה של פעולה זו היא לשמור אם המשתמש רוצה התראות או לא.
    public void saveNotificationsStatus(boolean notifications){
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(NOTIFICATIONS, notifications);
        editor.apply();
    }
    // שומר תאריך כמחרוזת (למשל "30/11/2026")
    public void saveExamDate(String date) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_DATE, date);
        editor.apply();
    }
    // מטרה של פעולה זו היא להחזיר את השם של המשתמש
public String getName(){

        return prefs.getString(KEY_NAME, "אורח");
    }
    // מטרה של פעולה זו היא להחזיר אם המשתמש הפעיל התראות או לא
    public Boolean getNotificationsStatus(){
        return prefs.getBoolean(NOTIFICATIONS,true);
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
}

