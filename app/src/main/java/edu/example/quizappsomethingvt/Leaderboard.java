package edu.example.quizappsomethingvt;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class Leaderboard extends AppCompatActivity {

    ListView leaderboardListView;
    Button backButton;
    ArrayList<ScoreEntry> scoreList;
    ArrayAdapter<ScoreEntry> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leaderboard);

        leaderboardListView = findViewById(R.id.leaderboardListView);
        backButton = findViewById(R.id.backButton);

        scoreList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, scoreList);
        leaderboardListView.setAdapter(adapter);

        backButton.setOnClickListener(v -> finish());

        fetchLeaderboardData();
    }

    private void fetchLeaderboardData() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("highScores");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                scoreList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    String name = child.child("name").getValue(String.class);
                    Integer score = child.child("score").getValue(Integer.class);
                    Integer total = child.child("total").getValue(Integer.class);
                    Long time = child.child("elapsedTimeSeconds").getValue(Long.class);

                    if (name == null) name = "Player";
                    if (score == null) score = 0;
                    if (total == null) total = 10;
                    if (time == null) time = 0L;

                    scoreList.add(new ScoreEntry(name, score, total, time));
                }

                // Sort by score descending, then time ascending
                Collections.sort(scoreList, (s1, s2) -> {
                    int scoreCompare = Integer.compare(s2.score, s1.score);
                    if (scoreCompare != 0) {
                        return scoreCompare;
                    }
                    return Long.compare(s1.timeSeconds, s2.timeSeconds);
                });

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Leaderboard.this, "Failed to load leaderboard", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class ScoreEntry {
        String name;
        int score;
        int total;
        long timeSeconds;

        public ScoreEntry(String name, int score, int total, long timeSeconds) {
            this.name = name;
            this.score = score;
            this.total = total;
            this.timeSeconds = timeSeconds;
        }

        @NonNull
        @Override
        public String toString() {
            return name + " — Score: " + score + "/" + total + " (" + timeSeconds + "s)";
        }
    }
}
