package com.example.yousef;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Button btnPractice, btnStats,  btnSimulation, btnSettings;
    private TextView tvWelcome;
    private  Intent intent;
    private VideoView videoView;
    private PrefsManager manager;
    private static final int REMINDER_ID = 1001; // Fixed ID so there is only one repeating alarm
    private static final long REPEAT_INTERVAL_MS = 2L * AlarmManager.INTERVAL_DAY; // 48 hours

    //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initComponents();
        tvWelcome.setText("Hi "+manager.getName()+", what are we doing today?");
        setListeners();
        startVideo();
        setPermissions();
    }

    private void setPermissions() {
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    Manifest.permission.POST_NOTIFICATIONS}, 100); // מספר המזהה את בקשת ההרשאה
        }

    }



    // מתודה שמטרתה לארגן את כל הכפתורים שיש במחלקה כדי לקבל פונקציות כאשר לוחצים
    private void setListeners() {

        btnSimulation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(MainActivity.this, TimeSettingForExam.class);
                startActivity(intent);
            }
        });
        btnPractice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPracticeDialog();

            }
        });
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(MainActivity.this, Settings.class);
                startActivity(intent);
            }
        });
        btnStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(MainActivity.this, Statistics.class);
                startActivity(intent);
            }
        });

    }

    private void openPracticeDialog() {// המטרה של המתודה זה ליצור ולהציג את ה-AlertDialog
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_set_practicetype, null);
        Button  btnTamrurim=dialogView.findViewById(R.id.btnTamrurim);
        Button  btnHukeiHatnuah=dialogView.findViewById(R.id.btnHukeiHatnuah);
        Button  btnBetehutBadrachim=dialogView.findViewById(R.id.btnBetehutBadrachim);
        Button  btnHakaratHarechev=dialogView.findViewById(R.id.btnHakaratHarechev);

        AlertDialog.Builder builder = new AlertDialog.Builder(this); // dialog builder

        builder.setView(dialogView);

        AlertDialog dialog = builder.create(); // acutal dialog on the screen



        btnTamrurim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
             String  practiceType="תמרורים";
                Intent intent=new Intent(getApplicationContext(), Practice.class);
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);

            }
        });
        btnBetehutBadrachim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getApplicationContext(), Practice.class);
                String    practiceType="בטיחות";
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);
            }
        });
        btnHakaratHarechev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getApplicationContext(), Practice.class);
                String practiceType="הכרת הרכב";
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);
            }
        });
        btnHukeiHatnuah.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getApplicationContext(), Practice.class);
                String practiceType="חוקי התנועה";
                intent.putExtra("practiceType",practiceType);
                startActivity(intent);
            }
        });
        dialog.show();

    }

    @Override // המטרה של המתודה זה ליצור ולהציג את התפריט העליון
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.app_menuhelp, menu); // Inflate the menu
        return true;
    }
    @Override // המטרה של המתודה הוא לטפל בלחיצה של המשתמש על פריט בתוך התפריט
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_contactme) {
            /*Intent intent = new Intent(this, TipsActivity.class);*/
            //   startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item); // מעביר את הטיפול אל מחלקת האב AppCompatActivity כאשר לא טופל בפריט או שלא הוצב לו תנאי
    }
    // מטרה של פעולה זו היא לאתחל אל הסרטון שיש ברקע כדי להציג אותו
    private void startVideo() {

        videoView.setVideoURI(Uri.parse(
                "android.resource://" + getPackageName() + "/" + R.raw.drivingcar
        ));

        videoView.setOnPreparedListener(mp -> { // launch when the video is ready for playing
            mp.setLooping(true); // פעולה המאפשרת חזרות אין סופיות על הסרטון
            videoView.start();
        });
    }



    private void schedule48HourAlarm() {
        AlarmManager manager = getSystemService(AlarmManager.class);
        if (manager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
            Intent settings = new Intent(
                    android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + getPackageName()));
            startActivity(settings);
            Toast.makeText(this, "Allow alarms, then try again",
                    Toast.LENGTH_LONG).show();
            return;
        }

        long firstTrigger = System.currentTimeMillis() +  REPEAT_INTERVAL_MS; // 48 hours from now

        Intent intent = new Intent(this, ReceiverAfterTime.class);
        PendingIntent pending = PendingIntent.getBroadcast(this, REMINDER_ID, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, firstTrigger, pending);
        Toast.makeText(this, "Reminder set for every 48 hours", Toast.LENGTH_SHORT).show();
    }

    private PendingIntent buildReminderPendingIntent(int id, long repeatIntervalMs) {
        Intent intent = new Intent(this, ReceiverAfterTime.class);
        intent.putExtra("reminderId", id);
        intent.putExtra("repeatIntervalMs", repeatIntervalMs);
        return PendingIntent.getBroadcast(
                this,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    //  מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA ולהכין SharedPrefrences
    private void initComponents() {
        manager = new PrefsManager(this);
        btnSettings=findViewById(R.id.btnSettings);
        btnPractice =findViewById(R.id.btnTrain);
        btnStats=findViewById(R.id.btnStats);
        btnSimulation=findViewById(R.id.btnSimulation);
        videoView=findViewById(R.id.videoView);
        tvWelcome=findViewById(R.id.tvWelcome);

    }
}