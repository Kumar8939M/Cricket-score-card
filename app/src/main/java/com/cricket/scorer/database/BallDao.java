package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.Ball;

import java.util.List;

@Dao
public interface BallDao {
    @Insert
    long insertBall(Ball ball);

    @Update
    void updateBall(Ball ball);

    @Delete
    void deleteBall(Ball ball);

    @Query("SELECT * FROM balls WHERE id = :ballId")
    Ball getBallById(int ballId);

    @Query("SELECT * FROM balls WHERE inningId = :inningId ORDER BY overNumber, ballNumber")
    List<Ball> getBallsByInning(int inningId);

    @Query("SELECT * FROM balls WHERE inningId = :inningId AND overNumber = :overNumber ORDER BY ballNumber")
    List<Ball> getBallsByOver(int inningId, int overNumber);

    @Query("SELECT * FROM balls WHERE inningId = :inningId ORDER BY id DESC LIMIT 1")
    Ball getLastBall(int inningId);

    @Query("DELETE FROM balls WHERE id = :ballId")
    void undoLastBall(int ballId);

    @Query("SELECT COUNT(*) FROM balls WHERE inningId = :inningId AND isWicket = 1")
    int getWicketCount(int inningId);

    @Query("DELETE FROM balls WHERE inningId IN (SELECT id FROM innings WHERE matchId = :matchId)")
    void deleteBallsByMatch(int matchId);
}
