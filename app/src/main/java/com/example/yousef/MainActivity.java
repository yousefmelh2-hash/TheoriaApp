package com.example.yousef;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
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
    private void setPermissions() {
        // 1. Notification popup
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100); // show the permissions pop up
            return; // Stops here until user taps Allow/Deny                                          // array used for multiple permissions
        }

        // 2. Exact alarm Settings screen
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager alarmManager = getSystemService(AlarmManager.class);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }
//מטרה של פעולה זו היא לבדוק מה קורה אחרי שלוחצים על Allow או deny בהתראות
@Override
public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        setPermissions(); // Runs step 2 ONLY if user tapped Allow
    }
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

                if (!hasInternetConnection()) {
                    Toast.makeText(MainActivity.this,
                            "No internet connection. Only questions without images will be available.",
                            Toast.LENGTH_LONG).show();
                }

                startActivity(intent);

            }
        });
        btnBetehutBadrachim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getApplicationContext(), Practice.class);
                String    practiceType="בטיחות";
                intent.putExtra("practiceType",practiceType);

                if (!hasInternetConnection()) {
                    Toast.makeText(MainActivity.this,
                            "No internet connection. Only questions without images will be available.",
                            Toast.LENGTH_LONG).show();
                }

                startActivity(intent);
            }
        });
        btnHakaratHarechev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getApplicationContext(), Practice.class);
                String practiceType="הכרת הרכב";
                intent.putExtra("practiceType",practiceType);

                if (!hasInternetConnection()) {
                    Toast.makeText(MainActivity.this,
                            "No internet connection. Only questions without images will be available.",
                            Toast.LENGTH_LONG).show();
                }

                startActivity(intent);
            }
        });
        btnHukeiHatnuah.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getApplicationContext(), Practice.class);
                String practiceType="חוקי התנועה";
                intent.putExtra("practiceType",practiceType);

                if (!hasInternetConnection()) {
                    Toast.makeText(MainActivity.this,
                            "No internet connection. Only questions without images will be available.",
                            Toast.LENGTH_LONG).show();
                }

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




    private boolean hasInternetConnection() {//המטרה של פעולה זו היא להחזיר אמת אם יש למשתמש אינטרנט ושקר אחרת

        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);

        if (cm == null) return false;

        Network network = cm.getActiveNetwork();

        if (network == null) return false;

        NetworkCapabilities capabilities =
                cm.getNetworkCapabilities(network);

        return capabilities != null &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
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