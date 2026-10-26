package edu.example.quizappsomethingvt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Hint extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.hint);

        TextView hintTextView = findViewById(R.id.HintTextView);
        Button backButton = findViewById(R.id.BackButton);

        String hintText = getIntent().getStringExtra("questionHint");

        if (hintText != null) {
            hintTextView.setText(hintText);
        }

        backButton.setOnClickListener(v1 -> {
            Intent mainIntent = new Intent(Hint.this, MainActivity.class);
            startActivity(mainIntent);
        });


    }
}
