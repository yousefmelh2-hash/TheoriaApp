package com.example.yousef;


import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class HelperDB extends SQLiteOpenHelper {
    private static final String DB_NAME = "driving_b_db.db";
    private static final int DB_VERSION = 1;

    // Table and columns matching your generated database
    public static final String TABLE_QUESTIONS = "questions";
    public static final String COL_ID = "id";
    public static final String COL_CATEGORY = "category";
    public static final String COL_ANSWER_1 = "answer1";
    public static final String COL_ANSWER_2 = "answer2";
    public static final String COL_ANSWER_3 = "answer3";
    public static final String COL_CORRECT_ANSWER = "correct_answer";
    public static final String COL_QUESTION_TEXT = "question_text";
    public static final String COL_IMAGE_URI = "image_uri";

// פעולה שמטרתה לאתחל את מחלקת העזר למסד נתונים ולהעתיק את קובץ מסד הנתונים המוכן שיש בתיקיית Assets
    public HelperDB(Context context) { // בנאי של המחלקה
        super(context, DB_NAME, null, DB_VERSION);
        copyDatabase(context); // Copies assets/driving_b_db.db to the device on first run
    }
    // פעולה שנועדה כדי להעתיק את הקובץ מסד נתונים שיש בתיקיית Assets אל תוך האפלקיציה
    private void copyDatabase(Context context) {
        File dbFile = context.getDatabasePath(DB_NAME); // מקבל את הנתיב שבו האפליקציה שומרת את מסד הנתונים שלה
        if (dbFile.exists()) return; // אם מסד הנתונים כבר קיים במכשיר, אין צורך להעתיק אותו שוב

        dbFile.getParentFile().mkdirs(); // makeDirectory יוצר את תיקיית האב אם היא עדיין לא קיימת, כדי למנוע שגיאת נתיב חסר

        try (InputStream is = context.getAssets().open(DB_NAME); // 1. פותח זרם קריאה מהקובץ המוכן שנמצא בתיקיית assets
             OutputStream os = new FileOutputStream(dbFile)) // 2. פותח זרם כתיבה אל קובץ מסד הנתונים החדש במכשיר
        {
            byte[] buffer = new byte[1024]; //  מערך בייטים המשמש כ"דלי" זמני להעברת הנתונים בחתיכות קטנות (לא חייב דווקא 1024 היה עובד עם כל מספר)

            int length = is.read(buffer); // קורא את החתיכה הראשונה (ושומר לתוך המערך) של הבייטים ושומר כמה בייטים נקראו

            while (length != -1) { // ממשיך ללולאה כל עוד נקראו בייטים (כשמגיעים לסוף הקובץ מוחזר -1)

                os.write(buffer, 0, length); // כותב לקובץ החדש בדיוק את כמות הבייטים שנקראה בחתיכה הזו

                length = is.read(buffer); //  קורא את החתיכה הבאה של הבייטים לקראת הסיבוב הבא של הלולאה (מחליף את הביטים שהיו במערך בביטים חדשים)
            }
        } catch (IOException e) {
            e.printStackTrace(); // מדפיס את פרטי השגיאה אם קרתה בעיה בקריאה או בכתיבה של הקובץ
        }
    }
    // המטרה של המתודה זה ללמש מתודה מופשטת חובה של המחלקה SQLiteOpenHelper (פעולה שחייבת להיות קיימת)
    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    // פעולה המחזירה שאלה אקראית בנושא תמרורים
    public Question getTamrurimQuestion() {
        return getRandomQuestionByCategory("תמרורים");
    }

    // פעולה המחזירה שאלה אקראית בנושא חוקי התנועה
    public Question getHukeiHatnuaQuestion() { // שאלה של עוקח התנועה
        return getRandomQuestionByCategory("חוקי התנועה");
    }

    // פעולה המחזירה שאלה אקראית בנושא בטיחות בדרכים
    public Question getBetihutBadrachimQuestion() { //  שאלה של בטיחות בדרכים
        return getRandomQuestionByCategory("בטיחות בדרכים");
    }

    // פעולה המחזירה שאלה אקראית בנושא הכרת הרכב
    public Question getHakaratHarechevQuestion() { // שאלה של הכרת הרכב
        return getRandomQuestionByCategory("הכרה לאוטו");
    }

    // מתודת עזר פנימית השולפת שאלה אקראית לפי שם קטגוריה
    private Question getRandomQuestionByCategory(String categoryName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Question q = null;

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_QUESTIONS + " WHERE " + COL_CATEGORY + " = ? ORDER BY RANDOM() LIMIT 1", //מיון רנדומלי של השורות
                new String[]{categoryName} // גודל מערך לפי מספר קריטריונים
        );

        if (cursor.moveToFirst()) { //בודק אם הוחזרה שאלה
            q = new Question(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)), // מקבלים את המידע עבור השאלה
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)), //   getColumnIndexOrThrow מקבלים את המידע על השאלה או זורקים שגיאה
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ANSWER_1)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ANSWER_2)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ANSWER_3)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CORRECT_ANSWER)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_QUESTION_TEXT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_URI))
            );
        }
        cursor.close();
        return q;
    }

    @Override  // מתודה לעדכון מסד נתונים אבל במקרה שלי לא קריטי
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
