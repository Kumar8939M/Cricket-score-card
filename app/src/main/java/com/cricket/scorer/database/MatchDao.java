package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.Match;

import java.util.List;

@Dao
public interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertMatch(Match match);

    @Update
    void updateMatch(Match match);

    @Delete
    void deleteMatch(Match match);

    @Query("SELECT * FROM matches WHERE id = :matchId")
    Match getMatchById(int matchId);

    @Query("SELECT * FROM matches WHERE status = 'Live'")
    List<Match> getLiveMatches();

    @Query("SELECT * FROM matches WHERE status = 'Completed'")
    List<Match> getCompletedMatches();

    @Query("SELECT * FROM matches WHERE team1Id = :teamId OR team2Id = :teamId")
    List<Match> getMatchesByTeam(int teamId);

    @Query("SELECT * FROM matches ORDER BY matchDate DESC")
    List<Match> getAllMatches();

    @Query("SELECT COUNT(*) FROM matches WHERE status = 'Live'")
    int getLiveMatchCount();

    @Query("SELECT * FROM matches WHERE userId = :userId ORDER BY matchDate DESC")
    List<Match> getUserMatches(String userId);

    @Query("DELETE FROM matches WHERE id = :matchId")
    void deleteMatchById(int matchId);

    @Query("UPDATE matches SET status = 'Completed', isLive = 0, isCompleted = 1 WHERE id = :matchId")
    void endMatch(int matchId);
}
