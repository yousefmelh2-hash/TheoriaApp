package com.example.yousef;

import java.util.ArrayList;

public class Question {

    public int id;
    public String category;
    public String answer1;
    public String answer2;
    public String answer3;
    public String correctAnswer;
    public String questionText;
    public String imageUri;
    public String selectedAnswer;  // שומרים את התשובה של המתשתמש כדי לקבוע את התשובה שלו ב radiobuttons
    public ArrayList<String> shuffledAnswers; // משתמשים במערך כדי לשמור את התשובות כדי להציג אותם אחר כך בתשובות קודמות

    // מטרה של פעולה זו היא בנאי למחלקה Question שמאפשרת לאתחל את הנתונים שיש לשאלה מסוימת כדי להציג אותה
    public Question(int id, String category, String answer1, String answer2, String answer3,
                    String correctAnswer, String questionText, String imageUri) {
        this.id = id;
        this.category = category;
        this.answer1 = answer1;
        this.answer2 = answer2;
        this.answer3 = answer3;
        this.correctAnswer = correctAnswer;
        this.questionText = questionText;
        this.imageUri = imageUri;
    }
}