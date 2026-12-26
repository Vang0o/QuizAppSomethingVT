package edu.example.quizappsomethingvt;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;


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
    Button micButton;

    ArrayList<QuestionManager> questions;
    int curQuestion;
     int score;

    private SpeechRecognizer speechRecognizer;
    private Intent recognizerIntent;
    private static final int PERMISSION_REQUEST_CODE = 101;
    private static final String JAVA_QUESTIONS = "java questions.json";

    String selectedQuiz;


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
        micButton = findViewById(R.id.micButton);
        myRadioGroup = findViewById(R.id.radioGroup);
        score = 0;
        curQuestion = 0;

        Intent intent = new Intent(MainActivity.this, ScoreResults.class);

        // Retrieve selected quiz from Intent or SharedPreferences
        selectedQuiz = getIntent().getStringExtra("selected_quiz");
        if (selectedQuiz == null) {
            selectedQuiz = getSharedPreferences("settingsPrefs", MODE_PRIVATE).getString("selected_quiz", JAVA_QUESTIONS);
        }

        timer.start();
        createQuestions();

        SharedPreferences settingsPrefs = getSharedPreferences("settingsPrefs", MODE_PRIVATE);
        boolean randomOrder = settingsPrefs.getBoolean("random_order", false);
        if (randomOrder) {
            Collections.shuffle(questions);
        }

        loadQuestion(curQuestion);

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        String languageTag = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag);

        setupSpeechListener();

        micButton.setOnClickListener(v -> checkPermissionAndListen());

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
                Toast.makeText(MainActivity.this, getString(R.string.select_answer_first),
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
                Toast.makeText(MainActivity.this, getString(R.string.correct), Toast.LENGTH_SHORT).show();
            } else {
                SharedPreferences prefs = getSharedPreferences("settingsPrefs", MODE_PRIVATE);
                boolean showAnswer = prefs.getBoolean("show_answer", true);
                if (showAnswer) {
                    String wrongMessage = getString(R.string.wrong);
                    Toast.makeText(MainActivity.this, wrongMessage, Toast.LENGTH_LONG).show();
                }
            }

            curQuestion++;

            if (curQuestion < questions.size()) {
                answer1.setChecked(false);
                answer2.setChecked(false);
                loadQuestion(curQuestion);
            } else {
                long elapsedTime = android.os.SystemClock.elapsedRealtime() - timer.getBase();
                timer.stop();
                Toast.makeText(MainActivity.this,
                        getString(R.string.quiz_complete, score, questions.size()),
                        Toast.LENGTH_LONG).show();
                submitAnswer.setEnabled(false);

                SharedPreferences prefs = getSharedPreferences("settingsPrefs", MODE_PRIVATE);
                int highScore = prefs.getInt("highScore", 0);
                if (score >= highScore) {
                    prefs.edit().putInt("highScore", score).apply();
                    Toast.makeText(MainActivity.this, "New high score achieved!", Toast.LENGTH_SHORT).show();
                }

                String playerName = prefs.getString("userName", "Player");
                if (playerName.trim().isEmpty()) {
                    playerName = "Player";
                }
                //adds score to leaderboard database with name time score
                long timeSeconds = Math.round(elapsedTime / 1000.0);

                FirebaseDatabase database = FirebaseDatabase.getInstance();
                DatabaseReference scoresRef = database.getReference("highScores").push();

                ArrayList<Object> scoreData = new ArrayList<>();
                scoreData.add(playerName);
                scoreData.add(score);
                scoreData.add(questions.size());
                scoreData.add(timeSeconds);
                scoreData.add(selectedQuiz);
                scoreData.add(ServerValue.TIMESTAMP); //when the user scored it


                scoresRef.setValue(scoreData)
                        .addOnSuccessListener(aVoid -> {
                            Log.d("QuizApp", "Score successfully written to Realtime Database");
                            Toast.makeText(MainActivity.this, "Score saved to leaderboard!", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Log.e("QuizApp", "Error writing score to Realtime Database", e);
                            Toast.makeText(MainActivity.this, "Failed to save score: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });

                intent.putExtra("elapsedTime", elapsedTime);
                intent.putExtra("userScore", score);
                intent.putExtra("totalQuestions", questions.size());
                startActivity(intent);
            }
        });
    }

    private void checkPermissionAndListen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST_CODE);
        } else {
            startVoiceListening();
        }
    }

    private void startVoiceListening() {
        micButton.setText(getString(R.string.listening));
        speechRecognizer.startListening(recognizerIntent);
    }

    private void setupSpeechListener() {
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {}

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {
                micButton.setText(getString(R.string.start_voice_command));
            }

            @Override
            public void onError(int error) {
                micButton.setText(getString(R.string.start_voice_command));
                Toast.makeText(MainActivity.this, getString(R.string.error_listening), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String spokenText = matches.get(0).toLowerCase(Locale.ROOT).trim();
                    processVoiceCommand(spokenText);
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });
    }

    private void selectOption(RadioButton option, int optionNumber) {
        option.setChecked(true);
        Toast.makeText(this, getString(R.string.selected_option_n, optionNumber), Toast.LENGTH_SHORT).show();
    }

    private void processVoiceCommand(String command) {
        if (command.contains("one") || command.contains("first") || command.contains("một")) {
            selectOption(answer1, 1);
        } else if (command.contains("two") || command.contains("second") || command.contains("hai")) {
            selectOption(answer2, 2);
        } else if ((command.contains("three") || command.contains("third") || command.contains("ba"))
                && answer3.getVisibility() == View.VISIBLE) {
            selectOption(answer3, 3);
        } else if ((command.contains("four") || command.contains("fourth") || command.contains("bốn"))
                && answer4.getVisibility() == View.VISIBLE) {
            selectOption(answer4, 4);
        } else if (command.contains("submit") || command.contains("next") || command.contains("done") || command.contains("Nộp")) {
            submitAnswer.performClick();
        } else if (command.contains("hint") || command.contains("help") || command.contains("poop") || command.contains("Gợi ý")) {
            hintButton.performClick();
        } else if (command.contains("dad joke") || command.contains("bored")) {
            Intent intent = new Intent(MainActivity.this, DailyJoke.class);
            intent.putExtra("chronometerBase", timer.getBase());
            startActivity(intent);
        } else {
            Toast.makeText(this, getString(R.string.command_not_recognized, command), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE && grantResults.length > 0) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startVoiceListening();
            } else {
                Toast.makeText(this, getString(R.string.mic_permission_denied), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
    }

    private void createQuestions() {
        questions = new ArrayList<>();
        //uses JSON parsing for questions
        try {
            parseQuestions(readAsset(selectedQuiz));
        } catch (IOException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Could not load questions", Toast.LENGTH_LONG).show();
        }

//        old mehtod of adding questions
//        questions.add(new QuestionManager("Is Java an object-oriented programming language", new String[]{getString(R.string.answer_true), getString(R.string.answer_false)}, 0,
//                "Almost everything in this language is treated as an object, from lists to custom data types."));
//        questions.add(new QuestionManager("How do you write comments in java", new String[]{"#", "//", "/* */", "<!-- -->"}, 1,
//                "Java comments include slashes"));
//        questions.add(new QuestionManager("Is a String a primitive data type", new String[]{getString(R.string.answer_yes), getString(R.string.answer_no)}, 1,
//                "Primitive data types are the most basic, built-in building blocks of data that a programming language provides to store simple, single values directly in memory."));
//        questions.add(new QuestionManager("How do you print Hello World", new String[]{"System.out.println(\"Hello World\");", "Print('Hello World')"}, 0
//        ,"Java uses double quotations"));
//        questions.add(new QuestionManager("Java supports multiple class inheritance, meaning a single class can directly extend multiple classes using the extends keyword",
//                new String[]{getString(R.string.answer_true), getString(R.string.answer_false)}, 1,
//                "Think about the difference between extending a class and implementing interfaces. Java treats them very differently."));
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

    private void parseQuestions(String json) throws JSONException {
        JSONObject javaQuestions = new JSONObject(json);
        JSONArray array = javaQuestions.getJSONArray("questions");

        for(int i = 0; i < array.length(); i++) {
            JSONObject curQuestion = array.getJSONObject(i);

            String prompt = curQuestion.getString("prompt");
            JSONArray answers = curQuestion.getJSONArray("answers");
            String hint = curQuestion.optString("hint", "");

            //converts jsonArray to string[]
            String[] responses = new String[answers.length()];

            int correctIndex = -1;
            //finds correct index
            for(int j = 0; j < answers.length(); j++) {
                JSONObject answer = answers.getJSONObject(j);
                responses[j] = answer.getString("response");
                if(answer.getBoolean("correct")) {
                    correctIndex = j;
                }
            }
            questions.add(new QuestionManager(prompt, responses, correctIndex, hint));
        }
    }

    private String readAsset(String fileName) throws IOException {
        InputStream input = getAssets().open(fileName);
        String text = streamToString(input);
        input.close();
        return text;
    }

    //imported from contactPicker lesson
    private String streamToString(InputStream in) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int count;
        while ((count = in.read(buffer)) != -1) {
            bytes.write(buffer, 0, count);
        }
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }



}