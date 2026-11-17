package edu.example.quizappsomethingvt;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class MainMenu extends AppCompatActivity {

    Button startQuizButton;
    Button changeLanguageButton;

    @Override
    protected void onCreate(Bundle savedInstanceData) {
        super.onCreate(savedInstanceData);
        EdgeToEdge.enable(this);
        setContentView(R.layout.main_menu);

        startQuizButton = findViewById(R.id.startQuizButton);
        changeLanguageButton = findViewById(R.id.changeLanguageButton);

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
    }

}
