package edu.example.quizappsomethingvt;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.io.IOException;
import java.io.InputStream;

public class MainMenu extends AppCompatActivity {

    Button startQuizButton;
    Button settings;
    Button leaderboardButton;
    TextView greetingTextView;
    TextView highScoreTextView;
    private String selectedQuiz = "java questions.json";

    @Override
    protected void onCreate(Bundle savedInstanceData) {
        super.onCreate(savedInstanceData);
        EdgeToEdge.enable(this);
        setContentView(R.layout.main_menu);

        startQuizButton = findViewById(R.id.startQuizButton);
        settings = findViewById(R.id.settingsButton);
        leaderboardButton = findViewById(R.id.leaderboardButton);
        greetingTextView = findViewById(R.id.greetingTextView);
        highScoreTextView = findViewById(R.id.highScoreTextView);

        loadUserData();

        Intent intent = new Intent(MainMenu.this, MainActivity.class);

        startQuizButton.setOnClickListener(v -> {
            intent.putExtra("selected_quiz", selectedQuiz);
            startActivity(intent);
        });

        settings.setOnClickListener(v3 -> {
            Intent intent1 = new Intent(MainMenu.this, Settings.class);
            startActivity(intent1);
        });

        leaderboardButton.setOnClickListener(v -> {
            Intent intentLeaderboard = new Intent(MainMenu.this, Leaderboard.class);
            startActivity(intentLeaderboard);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
    }


    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("settingsPrefs", MODE_PRIVATE);
        String name = prefs.getString("userName", "").trim();
        int highScore = prefs.getInt("highScore", 0);

        if (name.isEmpty()) {
            greetingTextView.setText("Hello, Player!");
        } else {
            greetingTextView.setText("Hello, " + name + "!");
        }

        highScoreTextView.setText("High Score: " + highScore + "/10");

        // Read the user selected quiz (defaults to "java questions.json")
        selectedQuiz = prefs.getString("selected_quiz", "java questions.json");


    }
}
