package edu.example.quizappsomethingvt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class DailyJoke extends AppCompatActivity {
    TextView jokeDisplay;
    Button backButton;
    Chronometer timer;
    ArrayList<String> jokes = new ArrayList<String>();

    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.daily_joke);

        jokeDisplay = findViewById(R.id.joke);
        backButton = findViewById(R.id.backButton);
        timer = findViewById(R.id.timer);

        long baseTime = getIntent().getLongExtra("chronometerBase", android.os.SystemClock.elapsedRealtime());
        timer.setBase(baseTime);
        timer.start();

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(DailyJoke.this, MainActivity.class);
            startActivity(intent);
        });


        jokes.add("Why do programmers always where glasses? \nThey can't see C#");
        jokes.add("Whats a object oriented way to become wealthy \nInheritance");
        jokes.add("Why do programmers use dark mode \nLight attracts bugs");
        jokes.add("Why did the Boolean break up with the integer? \nHe wasn't her type");
        jokes.add("Why don't Java developers code front end? \n They didn't get the script");
        jokes.add("Whats a Spanish Speakers favorite programming language? \nSi++");
        jokes.add("Why do programmers like spiders? \nBecause they're good at web design");
        jokes.add("Why do programmers like spiders? \nThey get rid of bugs");
        jokes.add("Why can't you hide your motives from a android developer? \n Because they know your intents");
        jokes.add("Where do dads store there code? \nA dadabase");
        jokes.add("What do programmers call a baking competition? \nA python");
        jokes.add("Why did the programmer quit his job? \n He couldn't get arrays");
        jokes.add("Whats a programmers favorite room? \n a CLASS room");


        int randomNum = 0;
        randomNum = (int) (Math.random() * jokes.size());

        jokeDisplay.setText(jokes.get(randomNum));
    }
}
