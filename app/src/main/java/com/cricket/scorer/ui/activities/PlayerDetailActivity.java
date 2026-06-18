package com.cricket.scorer.ui.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cricket.scorer.R;

public class PlayerDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_detail);

        // Get data from intent
        String playerName = getIntent().getStringExtra("player_name");
        int jerseyNumber = getIntent().getIntExtra("jersey_number", 0);
        int totalMatches = getIntent().getIntExtra("total_matches", 0);
        int totalHundreds = getIntent().getIntExtra("total_hundreds", 0);
        int ranking = getIntent().getIntExtra("ranking", 0);
        int totalRuns = getIntent().getIntExtra("total_runs", 0);
        String image = getIntent().getStringExtra("image");

        // Bind views
        TextView jerseyNumberBig = findViewById(R.id.jerseyNumberBig);
        TextView playerDetailName = findViewById(R.id.playerDetailName);
        TextView playerDetailMatches = findViewById(R.id.playerDetailMatches);
        TextView playerDetailHundreds = findViewById(R.id.playerDetailHundreds);
        TextView playerDetailRanking = findViewById(R.id.playerDetailRanking);
        TextView playerDetailRuns = findViewById(R.id.playerDetailRuns);
        ImageView playerDetailImage = findViewById(R.id.playerDetailImage);
        ImageView backButton = findViewById(R.id.backButton);

        // Set data
        if (playerName != null) {
            playerDetailName.setText(playerName);
        }

        jerseyNumberBig.setText(String.valueOf(jerseyNumber));
        playerDetailMatches.setText(String.valueOf(totalMatches));
        playerDetailHundreds.setText(String.valueOf(totalHundreds));

        // Display total runs
        if (playerDetailRuns != null) {
            playerDetailRuns.setText(String.valueOf(totalRuns));
        }

        // Format ranking with leading zero
        if (ranking > 0 && ranking < 10) {
            playerDetailRanking.setText("0" + ranking);
        } else {
            playerDetailRanking.setText(String.valueOf(ranking));
        }

        // Load player image if available
        if (image != null && !image.isEmpty()) {
            Glide.with(this)
                    .load(image)
                    .placeholder(R.drawable.ic_player_placeholder)
                    .into(playerDetailImage);
        }

        // Back button
        backButton.setOnClickListener(v -> finish());
    }
}

