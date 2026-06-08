package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.Team;

import java.util.List;

@Dao
public interface TeamDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertTeam(Team team);

    @Update
    void updateTeam(Team team);

    @Delete
    void deleteTeam(Team team);

    @Query("SELECT * FROM teams WHERE id = :teamId")
    Team getTeamById(int teamId);

    @Query("SELECT * FROM teams")
    List<Team> getAllTeams();

    @Query("SELECT * FROM teams WHERE teamName LIKE :searchQuery")
    List<Team> searchTeams(String searchQuery);

    @Query("SELECT COUNT(*) FROM teams")
    int getTeamCount();
}
