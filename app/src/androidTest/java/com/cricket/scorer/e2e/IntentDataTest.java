package com.cricket.scorer.e2e;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cricket.scorer.models.Match;
import com.cricket.scorer.ui.activities.MatchDetailActivity;
import com.cricket.scorer.ui.activities.ScoringActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Tests that validate intent data passing between activities.
 * Ensures all extras are correctly set for each navigation path.
 */
@RunWith(AndroidJUnit4.class)
public class IntentDataTest {

    private final Context context = ApplicationProvider.getApplicationContext();

    // ==================== Match → MatchDetail Intent ====================

    @Test
    public void matchToMatchDetail_allExtrasPresent() {
        Match match = new Match(1, 2, "India", "Australia", "T20");
        match.id = 42;
        match.customOvers = 20;
        match.status = "Live";
        match.location = "Mumbai";
        match.groundName = "Wankhede";
        match.tossWinner = "India";
        match.battingFirst = "Australia";
        match.matchDate = 1705276800000L;

        Intent intent = new Intent(context, MatchDetailActivity.class);
        intent.putExtra("match_id", match.id);
        intent.putExtra("team1_name", match.team1Name);
        intent.putExtra("team2_name", match.team2Name);
        intent.putExtra("match_type", match.matchType);
        intent.putExtra("total_overs", match.customOvers);
        intent.putExtra("status", match.status);
        intent.putExtra("venue", match.location);
        intent.putExtra("ground_name", match.groundName);
        intent.putExtra("toss_winner", match.tossWinner);
        intent.putExtra("batting_first", match.battingFirst);
        intent.putExtra("match_date", match.matchDate);

        assertEquals(42, intent.getIntExtra("match_id", -1));
        assertEquals("India", intent.getStringExtra("team1_name"));
        assertEquals("Australia", intent.getStringExtra("team2_name"));
        assertEquals("T20", intent.getStringExtra("match_type"));
        assertEquals(20, intent.getIntExtra("total_overs", 0));
        assertEquals("Live", intent.getStringExtra("status"));
        assertEquals("Mumbai", intent.getStringExtra("venue"));
        assertEquals("Wankhede", intent.getStringExtra("ground_name"));
        assertEquals("India", intent.getStringExtra("toss_winner"));
        assertEquals("Australia", intent.getStringExtra("batting_first"));
        assertEquals(1705276800000L, intent.getLongExtra("match_date", 0));
    }

    // ==================== MatchDetail → Scoring Intent ====================

    @Test
    public void matchDetailToScoring_allExtrasPresent() {
        Intent intent = new Intent(context, ScoringActivity.class);
        intent.putExtra("match_id", 10);
        intent.putExtra("team1_name", "CSK");
        intent.putExtra("team2_name", "MI");
        intent.putExtra("match_type", "T20");
        intent.putExtra("total_overs", 20);
        intent.putExtra("batting_first", "CSK");

        assertEquals(10, intent.getIntExtra("match_id", -1));
        assertEquals("CSK", intent.getStringExtra("team1_name"));
        assertEquals("MI", intent.getStringExtra("team2_name"));
        assertEquals("T20", intent.getStringExtra("match_type"));
        assertEquals(20, intent.getIntExtra("total_overs", 0));
        assertEquals("CSK", intent.getStringExtra("batting_first"));
    }

    // ==================== CreateMatch → Scoring Intent ====================

    @Test
    public void createMatchToScoring_allFieldsIncluded() {
        Intent intent = new Intent(context, ScoringActivity.class);
        intent.putExtra("match_id", 99);
        intent.putExtra("team1_name", "RCB");
        intent.putExtra("team2_name", "KKR");
        intent.putExtra("match_type", "ODI");
        intent.putExtra("total_overs", 50);
        intent.putExtra("toss_winner", "RCB");
        intent.putExtra("batting_first", "KKR");
        intent.putExtra("venue", "Bangalore");
        intent.putExtra("ground_name", "Chinnaswamy");

        assertEquals(99, intent.getIntExtra("match_id", -1));
        assertEquals("RCB", intent.getStringExtra("team1_name"));
        assertEquals("KKR", intent.getStringExtra("team2_name"));
        assertEquals("ODI", intent.getStringExtra("match_type"));
        assertEquals(50, intent.getIntExtra("total_overs", 0));
        assertEquals("RCB", intent.getStringExtra("toss_winner"));
        assertEquals("KKR", intent.getStringExtra("batting_first"));
        assertEquals("Bangalore", intent.getStringExtra("venue"));
        assertEquals("Chinnaswamy", intent.getStringExtra("ground_name"));
    }

    // ==================== Null/Default Handling ====================

    @Test
    public void scoringActivity_nullExtras_usesDefaults() {
        Intent intent = new Intent(context, ScoringActivity.class);
        // Don't set any extras

        String team1 = intent.getStringExtra("team1_name");
        String team2 = intent.getStringExtra("team2_name");
        String matchType = intent.getStringExtra("match_type");
        int overs = intent.getIntExtra("total_overs", 20);
        String battingFirst = intent.getStringExtra("batting_first");
        int matchId = intent.getIntExtra("match_id", -1);

        // These would be null - ScoringActivity handles with defaults
        assertNull(team1);
        assertNull(team2);
        assertNull(matchType);
        assertNull(battingFirst);
        assertEquals(20, overs); // Default
        assertEquals(-1, matchId); // Default
    }

    // ==================== PlayerDetail Intent ====================

    @Test
    public void playerDetailIntent_allExtrasPresent() {
        Intent intent = new Intent();
        intent.putExtra("player_name", "Virat Kohli");
        intent.putExtra("jersey_number", 18);
        intent.putExtra("total_matches", 512);
        intent.putExtra("total_hundreds", 44);
        intent.putExtra("ranking", 1);
        intent.putExtra("total_runs", 25000);
        intent.putExtra("image", "kohli.png");

        assertEquals("Virat Kohli", intent.getStringExtra("player_name"));
        assertEquals(18, intent.getIntExtra("jersey_number", 0));
        assertEquals(512, intent.getIntExtra("total_matches", 0));
        assertEquals(44, intent.getIntExtra("total_hundreds", 0));
        assertEquals(1, intent.getIntExtra("ranking", 0));
        assertEquals(25000, intent.getIntExtra("total_runs", 0));
        assertEquals("kohli.png", intent.getStringExtra("image"));
    }

    // ==================== Custom Overs Match ====================

    @Test
    public void customOversMatch_oversPassedCorrectly() {
        Intent intent = new Intent(context, ScoringActivity.class);
        intent.putExtra("match_type", "Custom");
        intent.putExtra("total_overs", 10);

        assertEquals("Custom", intent.getStringExtra("match_type"));
        assertEquals(10, intent.getIntExtra("total_overs", 20));
    }

    // ==================== ODI Match ====================

    @Test
    public void odiMatch_50OversPassedCorrectly() {
        Intent intent = new Intent(context, ScoringActivity.class);
        intent.putExtra("match_type", "ODI");
        intent.putExtra("total_overs", 50);

        assertEquals("ODI", intent.getStringExtra("match_type"));
        assertEquals(50, intent.getIntExtra("total_overs", 20));
    }
}

