package edu.example.quizappsomethingvt;

import android.content.ContentResolver;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

public class Settings extends AppCompatActivity {

    private EditText editPlayerName;
    private TextView userName;
    private CheckBox checkAnswer;
    private CheckBox checkRandomOrder;
    private RadioGroup languageGroup;
    private RadioButton langEnglish;
    private RadioButton langVietnamese;
    private SharedPreferences prefs;
    private ListView quizListView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> quizList;
    private Button importButton;

    private static final String SETTINGS_PREFS = "settingsPrefs";
    private static final String NAME_KEY = "userName";
    private static final String SHOW_ANSWER_KEY = "show_answer";
    private static final String RANDOM_ORDER_KEY = "random_order";
    private static final String SELECTED_QUIZ_KEY = "selected_quiz";
    private static final String QUIZZES_FOLDER_NAME = "quizzes";
    private ActivityResultLauncher<String> importQuizLauncher;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.settings);

        editPlayerName = findViewById(R.id.editPlayerName);
        userName = findViewById(R.id.userName);
        checkAnswer = findViewById(R.id.checkAnswer);
        checkRandomOrder = findViewById(R.id.checkRandomOrder);
        languageGroup = findViewById(R.id.languageGroup);
        langEnglish = findViewById(R.id.langEnglish);
        langVietnamese = findViewById(R.id.langVietnamese);
        Button saveButton = findViewById(R.id.saveButton);
        importButton = findViewById(R.id.importButton);

        // Load saved settings when the screen opens
        prefs = getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE);
        String savedName = prefs.getString(NAME_KEY, "");
        boolean savedShowAnswer = prefs.getBoolean(SHOW_ANSWER_KEY, true);
        boolean savedRandomOrder = prefs.getBoolean(RANDOM_ORDER_KEY, false);

        editPlayerName.setText(savedName);
        userName.setText("Hello " + savedName);
        checkAnswer.setChecked(savedShowAnswer);
        checkRandomOrder.setChecked(savedRandomOrder);

        quizList = new ArrayList<>();
        initializeQuizzes();

        quizListView = findViewById(R.id.quizListView);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, quizList);
        quizListView.setAdapter(adapter);

        // quiz selection
        quizListView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedQuiz = quizList.get(position);
            //saves the users selected quiz
            prefs.edit().putString(SELECTED_QUIZ_KEY, selectedQuiz).apply();
            Toast.makeText(this, "Selected: " + selectedQuiz, Toast.LENGTH_SHORT).show();
        });

        // Import Quiz Button
        importQuizLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        importQuiz(uri);
                    }
                }
        );
        importButton.setOnClickListener(v -> importQuizLauncher.launch("*/*"));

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

    private void initializeQuizzes() {
        quizList.clear();
        //creates a folder for quizzes
        File folder = new File(getFilesDir(), QUIZZES_FOLDER_NAME);

        // Copy from assets if a quiz folder doesn't exist
        File[] existingFiles = folder.listFiles();
        if (!folder.exists() || existingFiles == null || existingFiles.length == 0) {
            folder.mkdirs();
            try {
                String[] initialFiles = {"java questions.json"};
                for (String fileName : initialFiles) {
                    copyAssetToFile(fileName, folder);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Scan the folder for JSON files
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().endsWith(".json")) {
                    quizList.add(file.getName());
                }
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void copyAssetToFile(String fileName, File targetFolder) throws IOException {
        InputStream is = getAssets().open(fileName);
        FileOutputStream fos = new FileOutputStream(new File(targetFolder, fileName));
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = is.read(buffer)) != -1) {
            fos.write(buffer, 0, bytesRead);
        }
        fos.close();
        is.close();
    }


    private void importQuiz(Uri uri) {
        try {
            ContentResolver contentResolver = getContentResolver();
            InputStream is = contentResolver.openInputStream(uri);
            if (is != null) {
                // Create a unique name or use the original filename
                String fileName = "imported_" + System.currentTimeMillis() + ".json";
                File targetFile = new File(getFilesDir(), QUIZZES_FOLDER_NAME);
                if (!targetFile.exists()) targetFile.mkdirs();

                FileOutputStream fos = new FileOutputStream(new File(targetFile, fileName));
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
                fos.close();
                is.close();

                // Refresh quiz list
                initializeQuizzes();
                Toast.makeText(this, "Imported: " + fileName, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to import file", Toast.LENGTH_SHORT).show();
        }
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
        finish();
    }
}
