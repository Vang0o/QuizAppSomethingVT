package edu.example.quizappsomethingvt;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import android.content.Intent;


public class MainActivity extends AppCompatActivity {

    Chronometer timer;
    TextView question;

    RadioButton answer1;
    RadioButton answer2;
    RadioButton answer3;
    RadioButton answer4;
    RadioGroup myRadioGroup;

    Button submitAnswer;
    Button hintButton;


    ArrayList<QuestionManager> questions;
    int curQuestion;
    int score;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        timer = findViewById(R.id.Timer);
        question = findViewById(R.id.Question);
        answer1 = findViewById(R.id.answer1);
        answer2 = findViewById(R.id.answer2);
        answer3 = findViewById(R.id.answer3);
        answer4 = findViewById(R.id.answer4);
        hintButton = findViewById(R.id.HintButton);

        submitAnswer = findViewById(R.id.SubmitButton);
        myRadioGroup = findViewById(R.id.radioGroup);
        score = 0;
        curQuestion = 0;

        Intent intent = new Intent(MainActivity.this, ScoreResults.class);

        timer.start();
        createQuestions();
        loadQuestion(curQuestion);

        hintButton.setOnClickListener(v1 -> {
            long currentBase = timer.getBase();
            Intent hintIntent = new Intent(MainActivity.this, Hint.class);
            String currentHint = questions.get(curQuestion).getHint();
            hintIntent.putExtra("questionHint", currentHint);
            hintIntent.putExtra("chronometerBase", currentBase);
            startActivity(hintIntent);
        });

        submitAnswer.setOnClickListener(v -> {
            if (myRadioGroup.getCheckedRadioButtonId() == -1) {
                Toast.makeText(MainActivity.this, "Please select an answer first!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            QuestionManager currentQuestion = questions.get(curQuestion);
            int checkedId = myRadioGroup.getCheckedRadioButtonId();
            View radioButton = myRadioGroup.findViewById(checkedId);
            int selectedOption = myRadioGroup.indexOfChild(radioButton);
            boolean isCorrect = selectedOption == currentQuestion.getCorrectAnswer();

            if (isCorrect) {
                score++;
                Toast.makeText(MainActivity.this, "Correct!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Wrong!", Toast.LENGTH_SHORT).show();
            }

            curQuestion++;

            if (curQuestion < questions.size()) {
                answer1.setChecked(false);
                answer2.setChecked(false);
                loadQuestion(curQuestion);
            } else {
                long elapsedTime = android.os.SystemClock.elapsedRealtime() - timer.getBase();
                timer.stop();
                Toast.makeText(MainActivity.this, "Quiz Complete! Score: " + score + "/" +
                        questions.size(), Toast.LENGTH_LONG).show();
                        submitAnswer.setEnabled(false);
                intent.putExtra("elapsedTime", elapsedTime);
                intent.putExtra("userScore", score);
                startActivity(intent);

            }
        });


//        question.setText("Is Java an object-oriented programming language?");
//
//        submitAnswer.setOnClickListener(v -> {
//            if (!answer1.isChecked() && !answer2.isChecked()) {
//                Toast.makeText(MainActivity.this, "Please select an answer first!", Toast.LENGTH_SHORT).show();
//            }
//            if(answer1.isChecked()) {
//                Toast.makeText(MainActivity.this, "Correct!", Toast.LENGTH_LONG).show();
//            } else {
//                Toast.makeText(MainActivity.this, "Wrong!", Toast.LENGTH_LONG).show();
//            }
//            timer.stop();
//        });


    }

    private void createQuestions() {
        questions = new ArrayList<>();
        questions.add(new QuestionManager("Is Java an object-oriented programming language", new String[]{"True", "False"}, 0, "Almost everything in this language is treated as an object, from lists to custom data types."
        ));
        questions.add(new QuestionManager("How do you write comments in java", new String[]{"#", "//", "/* */", "<!-- -->"}, 1
        ));
        questions.add(new QuestionManager("Is a String a primitive data type", new String[]{"Yes", "No"}, 1, "Primitive data types are the most basic, built-in building blocks of data that a programming language provides to store simple, single values directly in memory"));
        questions.add(new QuestionManager("How do you print Hello World", new String[]{"System.out.println(\"Hello World\");", "Print(\"Hello World\")"}, 0));
            questions.add(new QuestionManager("Java supports multiple class inheritance, meaning a single class can directly extend multiple classes using the extends keyword", new String[]{"True", "False"}, 1, "Think about the difference between extending a class and implementing interfaces. Java treats them very differently."));
    }

    private void loadQuestion(int index) {

        if (index < 0 || index >= questions.size()) {
            return;
        }

        QuestionManager currentQuestion = questions.get(index);
        question.setText(currentQuestion.getQuestionText());

        String[] options = currentQuestion.getAnswerOptions();

        answer1.setText(options[0]);
        answer2.setText(options[1]);

        if (options.length >= 4) {
            answer3.setText(options[2]);
            answer4.setText(options[3]);
            answer3.setVisibility(View.VISIBLE);
            answer4.setVisibility(View.VISIBLE);
        } else {
            answer3.setVisibility(View.GONE);
            answer4.setVisibility(View.GONE);
        }
        myRadioGroup.clearCheck();
    }
}