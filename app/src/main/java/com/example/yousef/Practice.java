package com.example.yousef;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Collections;

public class Practice extends AppCompatActivity {
private Boolean doneFirstQuestion=false;
    private  int totalQuestions=0;
private boolean inPreviousQuestion =false;
private int numberOfQuestions =0;

TextView tvQuestion;
private String currentCorrectAnswer;
ImageView picture;
private RadioButton radioBtnAnswer1, radioBtnAnswer2, radioBtnAnswer3, radioBtnAnswer4;
Button btnPrevious, btnNext, btnEnd;
RadioGroup radioGroup;
ArrayList<Question> questions=new ArrayList<>();

    HelperDB dbHelper;
    Question currentQuestion;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice);
       initComponents();
       setListeners();
       loadTamrurimQuestion();
    }

    private void loadTamrurimQuestion() { // מריץ שאלה של תמרורים

        currentQuestion = dbHelper.getTamrurimQuestion(); // שולפים את השאלה מהמסד נתונים

        if (currentQuestion != null) {
            tvQuestion.setText(currentQuestion.questionText); // משנים את הטקסט הראשי של המסך לשאלה

            currentCorrectAnswer = currentQuestion.correctAnswer; // שאלה נוכחית

            // הכנסת 4 התשובות לרשימה וערבוב שלהן
            ArrayList<String> answers = new ArrayList<>(); // מכינים מערך כדי להכין את התערובת של השאלה
            answers.add(currentQuestion.answer1);
            answers.add(currentQuestion.answer2);
            answers.add(currentQuestion.answer3);
            answers.add(currentQuestion.correctAnswer);
            Collections.shuffle(answers); // מערבבים את התשובות בתוך מערך

            radioBtnAnswer1.setText(answers.get(0));
            radioBtnAnswer2.setText(answers.get(1));
            radioBtnAnswer3.setText(answers.get(2));
            radioBtnAnswer4.setText(answers.get(3));

            // ניקוי הבחירה מהשאלה הקודמת
            radioGroup.clearCheck();
            if (currentQuestion.imageUri != null && !currentQuestion.imageUri.isEmpty()) {
                picture.setVisibility(View.VISIBLE); // מציגים את התמונה אם הכל תקין

                // Use Glide to download and display the image from the URL
                Glide.with(this)
                        .load(currentQuestion.imageUri)
                        .into(picture);

            } else {
                // Hide the ImageView if there is no image for this question
                picture.setVisibility(View.GONE);
            }
        }
        radioBtnAnswer1.setTextColor(Color.WHITE); // שמים צבע לבן לתשובות
        radioBtnAnswer2.setTextColor(Color.WHITE);
        radioBtnAnswer3.setTextColor(Color.WHITE);
        radioBtnAnswer4.setTextColor(Color.WHITE);
    }

    private void setListeners() {
    btnPrevious.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (numberOfQuestions==0 ){
                Toast.makeText(Practice.this, "אי אפשר לחזור, כי לא פתרת שאלה קודמת", Toast.LENGTH_SHORT).show();
            }
            else {
                numberOfQuestions--; // ה- INDEX של השאלה יורד
                inPreviousQuestion =true; // משתנה בוליאני שבודק אם אנחנו בשאלה קודמת
                loadPreviousQuestion(); // מפעילים את השאלה הקודמת

            }
        }
    });
    btnNext.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (numberOfQuestions<totalQuestions){ // אם טוענים שאלה קודמת
                loadPreviousQuestion();
                numberOfQuestions++;
            }
            else { // אם טוענים שאלה חדשה
                inPreviousQuestion=false;
                numberOfQuestions++;
            totalQuestions=numberOfQuestions;}
            loadTamrurimQuestion();
            questions.add(currentQuestion);
        }
    });

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {

                RadioButton selectedRadioButton = findViewById(checkedId);


                // הבדיקה הזו חשובה כי clearCheck() מפעיל את המאזין עם null
                if (selectedRadioButton != null) {

                    // אם צדק - ירוק, אם טעה - אדום
                    if (selectedRadioButton.getText().toString().equals(currentCorrectAnswer)) {
                        selectedRadioButton.setTextColor(Color.GREEN);

                    } else {
                        selectedRadioButton.setTextColor(Color.RED);
                    }

                    // צובע את התשובה הנכונה בירוק (למקרה שטעה)
                    if (radioBtnAnswer1.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer1.setTextColor(Color.GREEN);
                    if (radioBtnAnswer2.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer2.setTextColor(Color.GREEN);
                    if (radioBtnAnswer3.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer3.setTextColor(Color.GREEN);
                    if (radioBtnAnswer4.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer4.setTextColor(Color.GREEN);

                }
            }
        });

    }

    private void loadPreviousQuestion(){
           currentQuestion = questions.get(numberOfQuestions);

    }

    private void initComponents() {
        btnPrevious=findViewById(R.id.btnPrevious);
        btnNext=findViewById(R.id.btnNext);
        btnEnd=findViewById(R.id.btnEnd);
        radioGroup=findViewById(R.id.radioGroup);
        radioBtnAnswer1 = (RadioButton) radioGroup.getChildAt(0);
        radioBtnAnswer2 = (RadioButton) radioGroup.getChildAt(1);
        radioBtnAnswer3 = (RadioButton) radioGroup.getChildAt(2);
        tvQuestion = findViewById(R.id.tvQuestion);
        radioBtnAnswer4 = (RadioButton) radioGroup.getChildAt(3);
        picture=findViewById(R.id.picture);
        dbHelper = new HelperDB(this);
        // הצבת התשובות המעורבבות בכפתורי הרדיו
        radioBtnAnswer1 = (RadioButton) radioGroup.getChildAt(0);
        radioBtnAnswer2 = (RadioButton) radioGroup.getChildAt(1);
        radioBtnAnswer3 = (RadioButton) radioGroup.getChildAt(2);
        radioBtnAnswer4 = (RadioButton) radioGroup.getChildAt(3);

    }
}