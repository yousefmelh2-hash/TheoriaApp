package com.example.yousef;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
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

public class SimulationTest extends AppCompatActivity {

    private int questionIndex , totalQuestions=0;
    private TextView tvQuestion, tvTime;
    private Button btnNext, btnEnd, btnPrevious;

    private RadioButton radioBtnAnswer1, radioBtnAnswer2, radioBtnAnswer3, radioBtnAnswer4;
    private RadioGroup radioGroup;
    private ArrayList<Question> questions=new ArrayList<>(); // משתמשים במבנה נתונים הזה כדי לשמור את השאלות כדי להראות אותם אחר כך

    ImageView picture;
    private  HelperDB dbHelper;
    private Question currentQuestion;

    private int time;
    private CountDownTimer countDownTimer;
    private Handler handler = new Handler(Looper.getMainLooper());

    //מטרה של פעולה זו היא לאתחל את המסך בעת עלייתו למסך בפעם הראשונה, לחבר את קבצי ה-XML לאתחל את הרכיבים, וגם כן לאתחל את הכפתורים
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simulation_test);
        initComponents();
        startTimer();
        setListeners();
        loadRandomQuestion();
        if (currentQuestion != null) {
            questions.add(currentQuestion); // שומרים את השאלה הראשונה
        }
    }

    private void startTimer() {
        countDownTimer= new CountDownTimer((time * 1000) * 60, 1000) {
            @Override
            public void onFinish() {

            }

            @Override
            public void onTick(long millisUntilFinished) {
            int minutes= (int) (millisUntilFinished / 1000) /60; // 1000 ms = 1 sec
            int seconds= (int) (millisUntilFinished / 1000) % 60; // we calculate the seconds left by using the remainder (שארית)

            tvTime.setText(String.format("%02d:%02d", minutes, seconds)); // "%02d means the number must be 2 digits long, the 2 numbers are shown together

            }
        };
        countDownTimer.start();
    }
// מטרה של פעולה זו היא לשמור את התשובה של המשתמש
    private void saveSelectedAnswer() {

        int selectedId = radioGroup.getCheckedRadioButtonId();

        if (selectedId != -1) { // -1 means no radiobutton is selected

            RadioButton selectedRadioButton = findViewById(selectedId);

            currentQuestion.selectedAnswer = selectedRadioButton.getText().toString();

        }
    }

    // מתודה שמטרתה לארגן את כל הכפתורים שיש במחלקה כדי לקבל פונקציות כאשר לוחצים
    private void setListeners() {
    btnPrevious.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            saveSelectedAnswer();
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
                Toast.makeText(getApplicationContext(), "אי אפשר לחזור, כי לא פתרת שאלה קודמת", Toast.LENGTH_SHORT).show();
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
            saveSelectedAnswer();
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

            if (questionIndex < questions.size() - 1){ // אם טוענים שאלה קודמת
                questionIndex++;
                loadPreviousQuestion();

            }
            else { // אם טוענים שאלה חדשה
                loadRandomQuestion();
                if (currentQuestion != null) {

                    questions.add(currentQuestion); // מוסיפים אם השאלה למערך

                    questionIndex++; // אינדקס של השאלה
                    totalQuestions = questionIndex;  // מספר השאלות הכולל
                }

            }
        }
    });

    }



    //מטרה של פעולה זו היא לשלוף שאלה רנדומלית כדי להציג אותה במבחן
    private void loadRandomQuestion() {
        new Thread(() -> {
            String[] practiceTypes = {"תמרורים", "בטיחות", "הכרת הרכב", "חוקי התנועה"};
            int number = (int)(Math.random() * 4); // בוחרים מספר רנדומלי בין 0-3
            String practiceType = practiceTypes[number];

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

                    radioBtnAnswer1.setText(answers.get(0));
                    radioBtnAnswer2.setText(answers.get(1));
                    radioBtnAnswer3.setText(answers.get(2));
                    radioBtnAnswer4.setText(answers.get(3));

                    // ניקוי הבחירה מהשאלה הקודמת
                    radioGroup.clearCheck();
                    if (currentQuestion.imageUri != null && !currentQuestion.imageUri.isEmpty()) {
                        picture.setVisibility(View.VISIBLE); // מציגים את התמונה אם הכל תקין
                        tvQuestion.setTranslationY(0); // returning the text to its normal place after showing the image

                        // Use Glide to download and display the image from the URL
                        Glide.with(this)
                                .load(currentQuestion.imageUri)
                                .into(picture);

                    } else {
                        // Hide the ImageView if there is no image for this question
                        picture.setVisibility(View.GONE);
                        tvQuestion.setTranslationY(420); // lowering the text when there is no picture
                    }
                }
            });
        }).start();
    }

    // מטרה של פעולה זו היא להציג את השאלה הקודמת שהמשתמש דילג עליה או פתר אותה, היא מאתחלת את הטקסט הראשי וגם כן את התמונה של השאלה ואת האפשרויות של השאלה.
    private void loadPreviousQuestion(){
        currentQuestion = questions.get(questionIndex); // 1. Get the question from the ArrayList
        tvQuestion.setText(currentQuestion.questionText);   // 2. Display the question text

        radioBtnAnswer1.setText(currentQuestion.shuffledAnswers.get(0)); // מציגים את השאלה הקודמת
        radioBtnAnswer2.setText(currentQuestion.shuffledAnswers.get(1));
        radioBtnAnswer3.setText(currentQuestion.shuffledAnswers.get(2));
        radioBtnAnswer4.setText(currentQuestion.shuffledAnswers.get(3));

        // ניקוי הבחירה מהשאלה הקודמת
        radioGroup.clearCheck(); // מנקים את הבחירה הקודמת

        if (currentQuestion.imageUri != null && // הצגת התמונה אם קיימת
                !currentQuestion.imageUri.isEmpty()) {

            picture.setVisibility(View.VISIBLE);
            tvQuestion.setTranslationY(0); // returning the text to its normal place after showing the image

            // Use Glide to download and display the image from the URL
            Glide.with(this)
                    .load(currentQuestion.imageUri)
                    .into(picture);

        } else {
            picture.setVisibility(View.GONE); // Hide the ImageView if there is no image for this question
            tvQuestion.setTranslationY(420); // lowering the text when there is no picture

        }

        // שחזור התשובה שהמשתמש בחר בעבר
        if (radioBtnAnswer1.getText().toString().equals(currentQuestion.selectedAnswer))
            radioBtnAnswer1.setChecked(true);

        else if (radioBtnAnswer2.getText().toString().equals(currentQuestion.selectedAnswer))
            radioBtnAnswer2.setChecked(true);

        else if (radioBtnAnswer3.getText().toString().equals(currentQuestion.selectedAnswer))
            radioBtnAnswer3.setChecked(true);

        else if (radioBtnAnswer4.getText().toString().equals(currentQuestion.selectedAnswer))
            radioBtnAnswer4.setChecked(true);
    }

    //  מטרה של פעולה זו היא לקשר את הרכיבים שיש ב XML לקוד ב JAVA ולקבל נתונים מהמסך הקודם ולהכין את המסד נתונים
    private void initComponents() {
        tvQuestion=findViewById(R.id.tvQuestion);
        btnNext=findViewById(R.id.btnNext);
        btnEnd=findViewById(R.id.btnEnd);
        btnPrevious=findViewById(R.id.btnPrevious);
        picture =findViewById(R.id.picture);
        tvTime=findViewById(R.id.tvTime);
        tvQuestion = findViewById(R.id.tvQuestion);
        dbHelper = new HelperDB(this);
        radioGroup=findViewById(R.id.radioGroup);
        radioBtnAnswer1 = (RadioButton) radioGroup.getChildAt(0);
        radioBtnAnswer2 = (RadioButton) radioGroup.getChildAt(1);
        radioBtnAnswer3 = (RadioButton) radioGroup.getChildAt(2);
        radioBtnAnswer4 = (RadioButton) radioGroup.getChildAt(3);
        time = getIntent().getIntExtra("time", 0);

    }
}