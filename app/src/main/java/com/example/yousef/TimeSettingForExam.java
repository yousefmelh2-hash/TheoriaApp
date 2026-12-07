package com.example.yousef;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TimeSettingForExam extends AppCompatActivity {
    Button btnCustomTime, btnContinue, btn40mins, btn20mins, btn10mins, btn15mins;
    int time=0;
    //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_time_setting_for_exam);
        initComponents();
        setListeners();
    }
    // מתודה שמטרתה לארגן את כל הכפתורים שיש במחלקה כדי לקבל פונקציות כאשר לוחצים
    private void setListeners() {
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (time == 0){Toast.makeText(TimeSettingForExam.this, "Please select a time", Toast.LENGTH_SHORT).show();}
             else{   Intent intent = new Intent(TimeSettingForExam.this, SimulationTest.class);
                intent.putExtra("time", time);
                startActivity(intent);}
            }
        });
        btnCustomTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimeDialog();
            }
        });
        btn15mins.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                time=15;
                Intent intent = new Intent(TimeSettingForExam.this, SimulationTest.class);
                intent.putExtra("time", time);
                startActivity(intent);
            }
        });
        btn10mins.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                time=10;
                Intent intent = new Intent(TimeSettingForExam.this, SimulationTest.class);
                intent.putExtra("time", time);
                startActivity(intent);
            }
        });
        btn20mins.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                time=20;
                Intent intent = new Intent(TimeSettingForExam.this, SimulationTest.class);
                intent.putExtra("time", time);
                startActivity(intent);
            }
        });
        btn40mins.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                time=40;
                Intent intent = new Intent(TimeSettingForExam.this, SimulationTest.class);
                intent.putExtra("time", time);
                startActivity(intent);
            }
        });
    }
    // מטרה של פעולה זו היא להציג חלון של AlertDialog שמאפשר למשתמש לבחור זמן לבחינה שלו באמצעות Numberpicker בין 8 ל 60 דקות וברירת מחדל של 40 דקות, הזמן שנבחר מוצג ב Toast
    private void openTimeDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_set_time, null);
        NumberPicker minutePicker = dialogView.findViewById(R.id.dialogNumberPicker);

        minutePicker.setMinValue(8);
        minutePicker.setMaxValue(60);    // Set minimum and maximum minutes
        minutePicker.setValue(40);
        new AlertDialog.Builder(this)
                .setTitle("Choose time in minutes")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    minutePicker.clearFocus(); //מכריחה את ה-NumberPicker לסיים את מצב ההקלדה ולנעול את המספר.
                       // Default to 40 mins
                    int selectedTime = minutePicker.getValue();
                    onTimeSelected(selectedTime); // we put the time in a method to save it class
                    Toast.makeText(this, "Selected time: " + selectedTime + " minutes", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
    //פעולה שמטרתה היא לשמור את הזמן הסופי שבחר המשתמש כדי להשתמש בו בבחינה
    private void onTimeSelected(int minutes) {
        time = minutes;
    }

    private void initComponents() {   // מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA
        btnCustomTime = findViewById(R.id.btnCustomTime);
        btnContinue = findViewById(R.id.btnContinue);
        btn40mins = findViewById(R.id.btn40mins);
        btn20mins = findViewById(R.id.btn20mins);
        btn10mins= findViewById(R.id.btn10mins);
        btn15mins= findViewById(R.id.btn15mins);

    }

}