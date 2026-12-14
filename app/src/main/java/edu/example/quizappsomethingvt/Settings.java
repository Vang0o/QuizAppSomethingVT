package edu.example.quizappsomethingvt;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class Settings extends AppCompatActivity {

    private EditText editPlayerName;
    private CheckBox checkAnswer;
    private CheckBox checkRandomOrder;
    private RadioGroup languageGroup;
    private RadioButton langEnglish;
    private RadioButton langVietnamese;
    private SharedPreferences prefs;

    private static final String SETTINGS_PREFS = "settingsPrefs";
    private static final String NAME_KEY = "userName";
    private static final String SHOW_ANSWER_KEY = "show_answer";
    private static final String RANDOM_ORDER_KEY = "random_order";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.settings);

        editPlayerName = findViewById(R.id.editPlayerName);
        checkAnswer = findViewById(R.id.checkAnswer);
        checkRandomOrder = findViewById(R.id.checkRandomOrder);
        languageGroup = findViewById(R.id.languageGroup);
        langEnglish = findViewById(R.id.langEnglish);
        langVietnamese = findViewById(R.id.langVietnamese);
        Button saveButton = findViewById(R.id.saveButton);

        // Load saved settings when the screen opens
        prefs = getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE);
        String savedName = prefs.getString(NAME_KEY, "");
        boolean savedShowAnswer = prefs.getBoolean(SHOW_ANSWER_KEY, true);
        boolean savedRandomOrder = prefs.getBoolean(RANDOM_ORDER_KEY, false);

        editPlayerName.setText(savedName);
        checkAnswer.setChecked(savedShowAnswer);
        checkRandomOrder.setChecked(savedRandomOrder);

        LocaleListCompat currentLocales = AppCompatDelegate.getApplicationLocales();
        boolean isVietnamese = !currentLocales.isEmpty() && currentLocales.toLanguageTags().contains("vi");
        if (isVietnamese) {
            langVietnamese.setChecked(true);
        } else {
            langEnglish.setChecked(true);
        }

        // Save when the button is tapped
        saveButton.setOnClickListener(v -> saveSettings());
    }

    private void saveSettings() {
        String name = editPlayerName.getText().toString().trim();

        // Apply selected language
        String languageTag = langVietnamese.isChecked() ? "vi-VN" : "en-US";
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(NAME_KEY, name);
        editor.putBoolean(SHOW_ANSWER_KEY, checkAnswer.isChecked());
        editor.putBoolean(RANDOM_ORDER_KEY, checkRandomOrder.isChecked());
        editor.apply();

        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        finish(); // return to whatever screen opened Settings
    }
}
