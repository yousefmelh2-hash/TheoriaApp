package com.example.yousef;

import android.app.AlarmManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.Chip;

public class Settings extends AppCompatActivity {
private EditText etName;
private PrefsManager manager;
private Button btnSaveName, btnSetTimeForNotifi, btnTurnOffNotifi;
private TextView tvName;
private Chip chip1day, chip2day;
    //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        initComponents();
        setListeners();
    }
// מתודה שמטרתה לארגן את כל הכפתורים שיש במחלקה כדי לקבל פונקציות כאשר לוחצים

    private void setListeners() {
        tvName.setText("Hi "+manager.getName());

        btnSaveName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name=etName.getText().toString().trim();
                manager.saveName(name);
                Toast.makeText(getApplicationContext(), "Name changed to "+name, Toast.LENGTH_SHORT).show();
            }
        });

    }

    //  מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA ולהכין SharedPrefrences
    private void initComponents() {
        manager = new PrefsManager(this);
        btnSaveName=findViewById(R.id.btnSaveName);
        etName=findViewById(R.id.etName);
        tvName=findViewById(R.id.tvWelcome);
        btnTurnOffNotifi=findViewById(R.id.btnTurnOffNotifi);
        btnSetTimeForNotifi=findViewById(R.id.btnSetTimeForNotifi);
        chip1day=findViewById(R.id.chip1day);
        chip2day=findViewById(R.id.chip2day);
    }
}