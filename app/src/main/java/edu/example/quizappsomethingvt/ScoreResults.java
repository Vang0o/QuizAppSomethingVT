package edu.example.quizappsomethingvt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ScoreResults extends AppCompatActivity {

    TextView ScoreDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_score_results);

        Intent intent = getIntent();
        int score = intent.getIntExtra("userScore", 0);

        ScoreDisplay = findViewById(R.id.ScoreDisplay);
        ScoreDisplay.setText("Your Score:" + score);

        }
    }
