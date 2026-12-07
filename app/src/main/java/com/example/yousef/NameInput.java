package com.example.yousef;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

public class NameInput extends AppCompatActivity {
    private Button continueButton;
    private EditText nameEt;
    private VideoView videoView;
    private String name;
    private PrefsManager manager;

    //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים וגם כן לאתחל את הסרטון
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nameinput);
        initComponents();
        if (manager.hasName()) { //בודקים אם יש כבר למשתמש שם
            Intent intent = new Intent(NameInput.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        startVideo();
        buttonListener();
    }
// מטרה של פעולה זו היא לשמור את השם של המשתמש לתוך SharedPrefrences


    //  מטרה של פעולה זו היא לטפל בלחיצה של המשתמש על הכפתור שיש במסך וגם כן לשמור את שמו ולגרום להודעת Toast
    private void buttonListener() {
        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                name=nameEt.getText().toString().trim();
                if (name.isEmpty()){
                    if (name.isEmpty()) {
                        nameEt.setError("The name cannot be empty.");
                        nameEt.requestFocus(); // Brings focus directly to the invalid field
                    }
                }
               else{

               manager.saveName(name);
               Toast.makeText(NameInput.this, "Welcome "+name, Toast.LENGTH_SHORT).show();
                Intent intent=new Intent(NameInput.this,MainActivity.class);
                intent.putExtra("name",name);
                startActivity(intent);
                finish();
               }
            }
        });
    }
// מטרה של פעולה זו היא לאתחל אל הסרטון שיש ברקע כדי להציג אותו
    private void startVideo() {

        videoView.setVideoURI(Uri.parse(
                "android.resource://" + getPackageName() + "/" + R.raw.racecars
        ));

        videoView.setOnPreparedListener(mp -> { // launch when the video is ready for playing
            mp.setLooping(true); // פעולה המאפשרת חזרות אין סופיות על הסרטון
            videoView.start();
        });
    }
    //  מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA ולהכין SharedPrefrences
    private void initComponents() {
        manager = new PrefsManager(this);
        continueButton=findViewById(R.id.continueButton);
        nameEt=findViewById(R.id.nameEt);
        videoView=findViewById(R.id.videoView);
    }
}