package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.Inning;

import java.util.List;

@Dao
public interface InningDao {
    @Insert
    long insertInning(Inning inning);

    @Update
    void updateInning(Inning inning);

    @Delete
    void deleteInning(Inning inning);

    @Query("SELECT * FROM innings WHERE id = :inningId")
    Inning getInningById(int inningId);

    @Query("SELECT * FROM innings WHERE matchId = :matchId")
    List<Inning> getInningsByMatch(int matchId);

    @Query("SELECT * FROM innings WHERE matchId = :matchId AND teamId = :teamId")
    Inning getInningByMatchAndTeam(int matchId, int teamId);

    @Query("SELECT * FROM innings WHERE isCompleted = 0")
    List<Inning> getOngoingInnings();

    @Query("DELETE FROM innings WHERE matchId = :matchId")
    void deleteInningsByMatch(int matchId);
}
