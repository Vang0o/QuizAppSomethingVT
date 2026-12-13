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
    Button changeLanguageButton;
    Button settings;
    TextView greetingTextView;
    TextView highScoreTextView;

    @Override
    protected void onCreate(Bundle savedInstanceData) {
        super.onCreate(savedInstanceData);
        EdgeToEdge.enable(this);
        setContentView(R.layout.main_menu);

        startQuizButton = findViewById(R.id.startQuizButton);
        changeLanguageButton = findViewById(R.id.changeLanguageButton);
        settings = findViewById(R.id.settingsButton);
        greetingTextView = findViewById(R.id.greetingTextView);
        highScoreTextView = findViewById(R.id.highScoreTextView);

        loadUserData();

        Intent intent = new Intent(MainMenu.this, MainActivity.class);

        startQuizButton.setOnClickListener(v -> {
            startActivity(intent);
        });

        changeLanguageButton.setOnClickListener(v2 -> {
            LocaleListCompat currentLocales = AppCompatDelegate.getApplicationLocales();
            boolean isVietnamese = !currentLocales.isEmpty() && currentLocales.toLanguageTags().contains("vi");
            String languageTag;

            if (isVietnamese) {
                languageTag = "en-US";
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
            } else {
                languageTag = "vi-VN";
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
            }

            // Prepare the RecognizerIntent
            Intent speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag);
            speechIntent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...");

            startActivity(speechIntent);
        });

        settings.setOnClickListener(v3 -> {
            Intent intent1 = new Intent(MainMenu.this, Settings.class);
            startActivity(intent1);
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

        highScoreTextView.setText("High Score: " + highScore + "/5");
    }
}
