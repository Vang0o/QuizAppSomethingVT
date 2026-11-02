package edu.example.quizappsomethingvt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Hint extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.hint);

        TextView hintTextView = findViewById(R.id.HintTextView);
        Button backButton = findViewById(R.id.BackButton);
        Chronometer hintTimer = findViewById(R.id.Timer);

        String hintText = getIntent().getStringExtra("questionHint");
        long baseTime = getIntent().getLongExtra("chronometerBase", android.os.SystemClock.elapsedRealtime());

        if (hintText != null) {
            hintTextView.setText(hintText);
        } else {
            hintTextView.setText("No hint available for this question.");
        }

        hintTimer.setBase(baseTime);
        hintTimer.start();

        backButton.setOnClickListener(v1 -> {
            hintTimer.stop();
            finish();
        });
    }
}


//Ideas for special feature android studio
// 1. Voice Controls (say something and something happens)
// 2. Animation
// 3. different types of quizzes (drag and drop, free response)
// 4. Loop Visualizers