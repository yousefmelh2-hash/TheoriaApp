package com.example.yousef;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import android.app.TimePickerDialog;
import java.util.Calendar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class Settings extends AppCompatActivity {
private EditText etName;
private PrefsManager manager;
private Button btnSaveName, btnSetTimeForNotifi, btnTurnOffNotifi;
private TextView tvName;
  private   ChipGroup chipGroup;
private Chip chip1day, chip2day;
private TextView tvSelectedTime;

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
        chip1day.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                manager.saveNotificationFrequency(24);
                Toast.makeText(getApplicationContext(), "Notifications everyday are enabled", Toast.LENGTH_SHORT).show();
                updateNotificationAlarm(24);
            }
        });
        chip2day.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            manager.saveNotificationFrequency(48);
            Toast.makeText(getApplicationContext(), "Notifications every 2 days enabled ", Toast.LENGTH_SHORT).show();
            updateNotificationAlarm(48);
            }
        });
        btnSetTimeForNotifi.setOnClickListener(v -> chooseTime());

    }
// מטרה של הפעולה הזו היא לעדכן את כמות השעות של ההתראות וכדי להפעיל את הלואלה ב ReceiverAfterTime
private void updateNotificationAlarm(int hours) {

    AlarmManager alarmManager = getSystemService(AlarmManager.class);

    if (alarmManager == null) {
        return;
    }

    Intent intent = new Intent(this, ReceiverAfterTime.class);

    PendingIntent pending = PendingIntent.getBroadcast(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT |
                    PendingIntent.FLAG_IMMUTABLE
    );

    // Cancel the previous alarm
    alarmManager.cancel(pending);

    // Save the selected frequency
    manager.saveNotificationFrequency(hours);

    // Get the saved notification time
    int hour = manager.getNotificationHour();
    int minute = manager.getNotificationMinute();

    // Calculate the next occurrence of that time
    Calendar calendar = Calendar.getInstance();

    calendar.set(Calendar.HOUR_OF_DAY, hour);
    calendar.set(Calendar.MINUTE, minute);
    calendar.set(Calendar.SECOND, 0);
    calendar.set(Calendar.MILLISECOND, 0);

    // If the selected time has already passed, schedule for tomorrow
    if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
        calendar.add(Calendar.DAY_OF_YEAR, 1);
    }

    long nextTime = calendar.getTimeInMillis();

    // Schedule the new alarm
    if (Build.VERSION.SDK_INT >= 31 &&
            alarmManager.canScheduleExactAlarms()) {

        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTime,
                pending
        );

    } else {

        alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTime,
                pending
        );
    }
}

    private void chooseTime() {
        Calendar calendar = Calendar.getInstance();
        int hour_now = calendar.get(Calendar.HOUR_OF_DAY);
        int minute_now = calendar.get(Calendar.MINUTE);
        TimePickerDialog tpd = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay,
                                          int minute) {
                        // Save the selected time
                        manager.saveNotificationTime(hourOfDay, minute);

                        // Reschedule the alarm using the selected frequency
                        int hours = manager.getNotificationFrequency();

                        updateNotificationAlarm(hours);
                        tvSelectedTime.setText(String.format("%02d:%02d", hourOfDay, minute));
                    }
                }, hour_now, minute_now, true);
        tpd.show();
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
        chipGroup=findViewById(R.id.chipGroup);
        tvSelectedTime=findViewById(R.id.tvTimeSelected);

    }
}