package com.example.yousef;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SetPracticeType extends AppCompatActivity {
private Button btnTamrurim, btnHukeiHatnuah, btnBetehutBadrachim, btnHakaratHarechev;
private  String practiceType;
    //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_practice_type);
        initComponents();
        setListeners();
    }
    // מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA
    private void initComponents() {
        btnTamrurim=findViewById(R.id.btnTamrurim);
        btnHukeiHatnuah=findViewById(R.id.btnHukeiHatnuah);
        btnBetehutBadrachim=findViewById(R.id.btnBetehutBadrachim);
        btnHakaratHarechev=findViewById(R.id.btnHakaratHarechev);
    }
    // מתודה שמטרתה לארגן את כל הכפתורים שיש במחלקה כדי לקבל פונקציות כאשר לוחצים
    private void setListeners() {
        // מטרה של כפתור זו היא להעביר את המשתמש למסך הבא וכך הוא בחר את הנושא תמרורים
        btnTamrurim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                practiceType="תמרורים";
                Intent intent=new Intent(SetPracticeType.this, Practice.class);
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);
            }
        });
        // מטרה של כפתור זו היא להעביר את המשתמש למסך הבא וכך הוא בחר את הנושא חוקי תנועה
        btnHukeiHatnuah.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(SetPracticeType.this, Practice.class);
                practiceType="חוקי התנועה";
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);
            }
        });
        // מטרה של כפתור זו היא להעביר את המשתמש למסך הבא וכך הוא בחר את הנושא בטיחות בדרכים
        btnBetehutBadrachim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(SetPracticeType.this, Practice.class);
                practiceType="בטיחות בדרכים";
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);
            }
        });
        // מטרה של כפתור זו היא להעביר את המשתמש למסך הבא וכך הוא בחר את הנושא הכרת הרכב
        btnHakaratHarechev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(SetPracticeType.this, Practice.class);
                practiceType="הכרת הרכב";
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);
            }
        });
    }
}