package com.example.yousef;


import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
    private  int totalQuestions=0;
private int questionIndex =0;

    private TextView tvQuestion;
private String currentCorrectAnswer;
    private ImageView picture;
private RadioButton radioBtnAnswer1, radioBtnAnswer2, radioBtnAnswer3, radioBtnAnswer4;
    private Button btnPrevious, btnNext, btnEnd;
    private RadioGroup radioGroup;
    private ArrayList<Question> questions=new ArrayList<>(); // משתמשים במבנה נתונים הזה כדי לשמור את השאלות כדי להראות אותם אחר כך

    private  HelperDB dbHelper;
    private Question currentQuestion;
    private String practiceType;
    private Handler handler = new Handler(Looper.getMainLooper());
    @Override //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice);
       initComponents();
       setListeners();
       loadPracticeQuestion();
        if (currentQuestion != null) {
            questions.add(currentQuestion); // שומרים את השאלה הראשונה
        }
    }

    private void setListeners() { // מתודה שמטרתה לארגן את כל הכפתורים שיש במחלקה כדי לקבל פונקציות כאשר לוחצים
        btnPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Button press bounce animation
                v.animate()
                        .scaleX(0.90f) // shrink the button in its width
                        .scaleY(0.90f) // shrink the button in its height
                        .setDuration(80) // duration of the animation (80 milliseconds)
                        .withEndAction(new Runnable() { // when the 80 milliseconds animation ends this code runs
                            @Override                   // also runnable is the container of code we want to execute when first animation ends
                            public void run() { // code runs to return the button to its original size
                                v.animate()
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(80)
                                        .start();
                            }
                        })
                        .start();

                if (questionIndex ==0 ){
                    Toast.makeText(Practice.this, "אי אפשר לחזור, כי לא פתרת שאלה קודמת", Toast.LENGTH_SHORT).show();
                }
                else {
                    questionIndex--; // ה- INDEX של השאלה יורד
                    loadPreviousQuestion(); // מפעילים את השאלה הקודמת

                }
            }
        });
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Button press bounce animation
                v.animate()
                        .scaleX(0.90f) // shrink the button in its width
                        .scaleY(0.90f) // shrink the button in its height
                        .setDuration(80) // duration of the animation (80 milliseconds)
                        .withEndAction(new Runnable() { // when the 80 milliseconds animation ends this code runs
                            @Override                   // also runnable is the container of code we want to execute when first animation ends
                            public void run() { // code runs to return the button to its original size
                                v.animate()
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(80)
                                        .start();
                            }
                        })
                        .start();

                if (questionIndex <totalQuestions){ // אם טוענים שאלה קודמת
                    questionIndex++;
                    loadPreviousQuestion();

                }
                else { // אם טוענים שאלה חדשה
                    loadPracticeQuestion(); // טוענים שאלת תמרורים
                    if (currentQuestion != null) {

                        questions.add(currentQuestion); // מוסיפים אם השאלה למערך

                        questionIndex++; // אינדקס של השאלה
                        totalQuestions = questionIndex;  // מספר השאלות הכולל
                    }

                }
            }
        });

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {


                RadioButton selectedRadioButton = findViewById(checkedId); // בודקים את הכפתור שנלחץ


                // הבדיקה הזו חשובה כי clearCheck() מפעיל את המאזין עם null
                if (selectedRadioButton != null) {
                    currentQuestion.selectedAnswer = selectedRadioButton.getText().toString(); // שומרים את התשובה הנכונה
                    // אם צדק - ירוק, אם טעה - אדום
                    if (selectedRadioButton.getText().toString().equals(currentCorrectAnswer)) {
                        selectedRadioButton.setTextColor(Color.parseColor("#007E33"));

                    } else {
                        selectedRadioButton.setTextColor(Color.RED);
                    }

                    // צובע את התשובה הנכונה בירוק (למקרה שטעה)
                    if (radioBtnAnswer1.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer1.setTextColor(Color.parseColor("#00C853"));
                    if (radioBtnAnswer2.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer2.setTextColor(Color.parseColor("#00C853"));
                    if (radioBtnAnswer3.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer3.setTextColor(Color.parseColor("#00C853"));
                    if (radioBtnAnswer4.getText().toString().equals(currentCorrectAnswer)) radioBtnAnswer4.setTextColor(Color.parseColor("#00C853"));

                }
            }
        });

    }

    private void loadPracticeQuestion() { //מריץ שאלה של תמרורים, משנה את הטקסט הראשי ומוסיף תמונה ואפשרויות לתשובה
        new Thread(() -> {
            currentQuestion = dbHelper.getQuestionByName(practiceType, questions); // שולפים את השאלה מהמסד נתונים

            ArrayList<String> answers = new ArrayList<>(); // מכינים מערך כדי להכין את התערובת של השאלה
            if (currentQuestion != null) {
                answers.add(currentQuestion.answer1);
                answers.add(currentQuestion.answer2);
                answers.add(currentQuestion.answer3);
                answers.add(currentQuestion.correctAnswer);
                Collections.shuffle(answers); // מערבבים את התשובות בתוך מערך
                currentQuestion.shuffledAnswers = new ArrayList<>(answers); // שומרים את הסדר השאלות כדי להציג אותם שוב אחר כך
            }

            handler.post(() -> {
                if (currentQuestion != null) {
                    tvQuestion.setText(currentQuestion.questionText); // משנים את הטקסט הראשי של המסך לשאלה

                    currentCorrectAnswer = currentQuestion.correctAnswer; // שאלה נוכחית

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
                radioBtnAnswer1.setTextColor(Color.BLACK); // שמים צבע לבן לתשובות
                radioBtnAnswer2.setTextColor(Color.BLACK);
                radioBtnAnswer3.setTextColor(Color.BLACK);
                radioBtnAnswer4.setTextColor(Color.BLACK);
            });
        }).start();
    }


// מטרה של פעולה זו היא להציג את השאלה הקודמת שהמשתמש דילג עליה או פתר אותה, היא מאתחלת את הטקסט הראשי וגם כן את התמונה של השאלה ואת האפשרויות של השאלה.
    private void loadPreviousQuestion(){
           currentQuestion = questions.get(questionIndex); // 1. Get the question from the ArrayList
           tvQuestion.setText(currentQuestion.questionText);   // 2. Display the question text
        currentCorrectAnswer = currentQuestion.correctAnswer;  // 3. Update the correct answer

        radioBtnAnswer1.setText(currentQuestion.shuffledAnswers.get(0)); // מציגים את השאלה הקודמת
        radioBtnAnswer2.setText(currentQuestion.shuffledAnswers.get(1));
        radioBtnAnswer3.setText(currentQuestion.shuffledAnswers.get(2));
        radioBtnAnswer4.setText(currentQuestion.shuffledAnswers.get(3));

        radioGroup.clearCheck(); // מנקים את הבחירה הקודמת

        radioBtnAnswer1.setTextColor(Color.BLACK); // איפוס הצבעים של הכפתורים
        radioBtnAnswer2.setTextColor(Color.BLACK);
        radioBtnAnswer3.setTextColor(Color.BLACK);
        radioBtnAnswer4.setTextColor(Color.BLACK);


        if (currentQuestion.imageUri != null && // הצגת התמונה אם קיימת
                !currentQuestion.imageUri.isEmpty()) {

            picture.setVisibility(View.VISIBLE);

            Glide.with(this)
                    .load(currentQuestion.imageUri)
                    .into(picture);

        } else {
            picture.setVisibility(View.GONE);
        }

        // בדיקה האם המשתמש כבר בחר תשובה בעבר
        if (currentQuestion.selectedAnswer != null) {

            // צביעת התשובה הנכונה בירוק
            if (radioBtnAnswer1.getText().toString().equals(currentCorrectAnswer))
                radioBtnAnswer1.setTextColor(Color.parseColor("#00C853"));

            if (radioBtnAnswer2.getText().toString().equals(currentCorrectAnswer))
                radioBtnAnswer2.setTextColor(Color.parseColor("#00C853"));

            if (radioBtnAnswer3.getText().toString().equals(currentCorrectAnswer))
                radioBtnAnswer3.setTextColor(Color.parseColor("#00C853"));

            if (radioBtnAnswer4.getText().toString().equals(currentCorrectAnswer))
                radioBtnAnswer4.setTextColor(Color.parseColor("#00C853"));

            // שחזור התשובה שהמשתמש בחר בעבר
            if (radioBtnAnswer1.getText().toString().equals(currentQuestion.selectedAnswer))
                radioBtnAnswer1.setChecked(true);

            else if (radioBtnAnswer2.getText().toString().equals(currentQuestion.selectedAnswer))
                radioBtnAnswer2.setChecked(true);

            else if (radioBtnAnswer3.getText().toString().equals(currentQuestion.selectedAnswer))
                radioBtnAnswer3.setChecked(true);

            else if (radioBtnAnswer4.getText().toString().equals(currentQuestion.selectedAnswer))
                radioBtnAnswer4.setChecked(true);

            // אם המשתמש בחר תשובה שגויה, צובעים אותה באדום
            if (!currentQuestion.selectedAnswer.equals(currentCorrectAnswer)) {

                if (radioBtnAnswer1.getText().toString().equals(currentQuestion.selectedAnswer))
                    radioBtnAnswer1.setTextColor(Color.RED);

                if (radioBtnAnswer2.getText().toString().equals(currentQuestion.selectedAnswer))
                    radioBtnAnswer2.setTextColor(Color.RED);

                if (radioBtnAnswer3.getText().toString().equals(currentQuestion.selectedAnswer))
                    radioBtnAnswer3.setTextColor(Color.RED);

                if (radioBtnAnswer4.getText().toString().equals(currentQuestion.selectedAnswer))
                    radioBtnAnswer4.setTextColor(Color.RED);
            }
        }


    }





    //  מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA ולקבל נתונים מהמסך הקודם ולהכין את המסד נתונים
    private void initComponents() {
        btnPrevious=findViewById(R.id.btnPrevious);
        btnNext=findViewById(R.id.btnNext);
        btnEnd=findViewById(R.id.btnEnd);
        radioGroup=findViewById(R.id.radioGroup);
        tvQuestion = findViewById(R.id.tvQuestion);
        picture=findViewById(R.id.picture);
        dbHelper = new HelperDB(this);

        // הצבת התשובות המעורבבות בכפתורי הרדיו
        radioBtnAnswer1 = (RadioButton) radioGroup.getChildAt(0);
        radioBtnAnswer2 = (RadioButton) radioGroup.getChildAt(1);
        radioBtnAnswer3 = (RadioButton) radioGroup.getChildAt(2);
        radioBtnAnswer4 = (RadioButton) radioGroup.getChildAt(3);
        practiceType = getIntent().getStringExtra("practiceType");

    }
}