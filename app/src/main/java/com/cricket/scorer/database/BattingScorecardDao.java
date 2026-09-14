package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.BattingScorecard;

import java.util.List;

@Dao
public interface BattingScorecardDao {
    @Insert
    long insertBattingScorecard(BattingScorecard scorecard);

    @Update
    void updateBattingScorecard(BattingScorecard scorecard);

    @Delete
    void deleteBattingScorecard(BattingScorecard scorecard);

    @Query("SELECT * FROM batting_scorecards WHERE inningId = :inningId ORDER BY runs DESC")
    List<BattingScorecard> getBattingScorecardByInning(int inningId);

    @Query("SELECT * FROM batting_scorecards WHERE inningId = :inningId AND playerId = :playerId")
    BattingScorecard getBattingScorecardByInningAndPlayer(int inningId, int playerId);

    @Query("SELECT * FROM batting_scorecards WHERE matchId = :matchId")
    List<BattingScorecard> getBattingScorecardByMatch(int matchId);

    @Query("SELECT * FROM batting_scorecards WHERE playerId = :playerId ORDER BY matchId DESC")
    List<BattingScorecard> getPlayerBattingStats(int playerId);

    @Query("DELETE FROM batting_scorecards WHERE inningId = :inningId")
    void deleteByInning(int inningId);

    @Query("DELETE FROM batting_scorecards WHERE matchId = :matchId")
    void deleteScorecardsByMatch(int matchId);

    @Query("SELECT * FROM batting_scorecards")
    List<BattingScorecard> getAllBattingScorecards();
}
