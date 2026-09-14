package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.BowlingScorecard;

import java.util.List;

@Dao
public interface BowlingScorecardDao {
    @Insert
    long insertBowlingScorecard(BowlingScorecard scorecard);

    @Update
    void updateBowlingScorecard(BowlingScorecard scorecard);

    @Delete
    void deleteBowlingScorecard(BowlingScorecard scorecard);

    @Query("SELECT * FROM bowling_scorecards WHERE inningId = :inningId ORDER BY wickets DESC")
    List<BowlingScorecard> getBowlingScorecardByInning(int inningId);

    @Query("SELECT * FROM bowling_scorecards WHERE inningId = :inningId AND playerId = :playerId")
    BowlingScorecard getBowlingScorecardByInningAndPlayer(int inningId, int playerId);

    @Query("SELECT * FROM bowling_scorecards WHERE matchId = :matchId")
    List<BowlingScorecard> getBowlingScorecardByMatch(int matchId);

    @Query("SELECT * FROM bowling_scorecards WHERE playerId = :playerId ORDER BY matchId DESC")
    List<BowlingScorecard> getPlayerBowlingStats(int playerId);

    @Query("DELETE FROM bowling_scorecards WHERE inningId = :inningId")
    void deleteByInning(int inningId);

    @Query("DELETE FROM bowling_scorecards WHERE matchId = :matchId")
    void deleteScorecardsByMatch(int matchId);

    @Query("SELECT * FROM bowling_scorecards")
    List<BowlingScorecard> getAllBowlingScorecards();
}
