package com.example.yousef;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SimulationTest extends AppCompatActivity {
TextView tvQuestion;
Button btnNext, btnEnd, btnPrevious;
ImageView imageView;
int time;
    //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simulation_test);
        initComponents();
        setListeners();
    }
    // מתודה שמטרתה לארגן את כל הכפתורים שיש במחלקה כדי לקבל פונקציות כאשר לוחצים
    private void setListeners() {

    }

    // מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA

    private void initComponents() {
        tvQuestion=findViewById(R.id.tvQuestion);
        btnNext=findViewById(R.id.btnNext);
        btnEnd=findViewById(R.id.btnEnd);
        btnPrevious=findViewById(R.id.btnPrevious);
        imageView=findViewById(R.id.picture);
        int time = getIntent().getIntExtra("time", 0);
    }
}