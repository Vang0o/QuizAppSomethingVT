package edu.example.quizappsomethingvt;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ScoreResults extends AppCompatActivity {

    TextView ScoreDisplay;
    EditText enterEmail;
    Button emailButton;
    Button backButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_score_results);

        Intent intent = getIntent();
        int score = intent.getIntExtra("userScore", 0);
        long timeMs = intent.getLongExtra("elapsedTime", 0);
        int total = intent.getIntExtra("totalQuestions", 10);
        long timeSeconds = Math.round(timeMs / 1000.0);

        ScoreDisplay = findViewById(R.id.ScoreDisplay);
        enterEmail = findViewById(R.id.enterEmail);
        emailButton = findViewById(R.id.emailButton);
        backButton = findViewById(R.id.backButton);

        ScoreDisplay = findViewById(R.id.ScoreDisplay);
        ScoreDisplay.setText(getString(R.string.score_line, score, total, timeSeconds));

        emailButton.setOnClickListener(v -> {
            String userEmailInput = enterEmail.getText().toString().trim();

            if (userEmailInput.isEmpty()) {
                enterEmail.setError("Please enter an email address");
                return;
            }

            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:")); // Restricts apps to email clients only
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{userEmailInput});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Quiz App Score");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "I scored " + score + " out of " + total + "." + "/n With a time of " + timeSeconds);
            try {
                startActivity(emailIntent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No email app found on this device", Toast.LENGTH_SHORT).show();
            }
        });

        backButton.setOnClickListener(v -> {
            Intent menuIntent = new Intent(ScoreResults.this, MainMenu.class);
            menuIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(menuIntent);
            finish();
        });

        }
    }
