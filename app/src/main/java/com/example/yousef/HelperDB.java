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
import java.util.ArrayList;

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
    // פעולה המחזריה שאלה אקראית לפי הנושא שבחר המשתמש
    public Question getQuestionByName(String name, ArrayList<Question> questions) {
        return getRandomQuestionByCategory(name, questions);

    }

    // שולף שאלה אקראית לפי קטגוריה, ומדלג על שאלות שכבר נמצאות ברשימה questions
    private Question getRandomQuestionByCategory(String categoryName, ArrayList<Question> questions) {
        SQLiteDatabase db = this.getReadableDatabase();
        Question q = null;

        String query = "SELECT * FROM " + TABLE_QUESTIONS + " WHERE " + COL_CATEGORY + " = ?"; // בסיס הפקודה של ה- SQL
        ArrayList<String> args = new ArrayList<>();
        args.add(categoryName); // מכניסים את שם הנושא למערך כדי לשים אותו אחר כך בפקודה של ה-SQL

        // אם כבר יש שאלות ברשימה, נוסיף תנאי שלא יבחר את ה-id שלהן שוב
        if (questions != null && !questions.isEmpty()) {
            String idsList = ""; // כאן נבנה רשימה של מזהים מופרדים בפסיק, למשל: 1,5,12

            for (int i = 0; i < questions.size(); i++) {
                Question oldQuestion = questions.get(i);
                if (oldQuestion != null) {
                    if (!idsList.isEmpty()) {
                        idsList = idsList + ","; // מוסיפים פסיק בין מספר למספר
                    }
                    idsList = idsList + oldQuestion.id; // מוסיפים את ה-id של השאלה שכבר הופיעה
                }
            }

            // מוסיפים לשאילתה: וגם שה-id לא נמצא ברשימת השאלות שכבר הופיעו
            if (!idsList.isEmpty()) {
                query = query + " AND " + COL_ID + " NOT IN (" + idsList + ")";
            }
        }

        // ממיינים באקראי ולוקחים שאלה אחת בלבד
        query = query + " ORDER BY RANDOM() LIMIT 1";

        // מריצים את השאילתה עם המערך args (מחליף את ה-? הראשון ב-categoryName)
        Cursor cursor = db.rawQuery(query, args.toArray(new String[0])); //פקודה ואחר כך קרטריון,   "? = " 2nd parameter replaces the COL_CATEGORY

        if (cursor.moveToFirst()) { // הולכים לשורה הראשונה
            q = new Question(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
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

    @Override  //  מתודה לעדכון מסד נתונים אבל במקרה שלי לא קריטי כי השאלות לא מתעדכנות
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
