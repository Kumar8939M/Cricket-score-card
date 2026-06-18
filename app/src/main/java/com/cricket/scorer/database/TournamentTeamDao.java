package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.TournamentTeam;

import java.util.List;

@Dao
public interface TournamentTeamDao {
    @Insert
    long insertTournamentTeam(TournamentTeam team);

    @Update
    void updateTournamentTeam(TournamentTeam team);

    @Delete
    void deleteTournamentTeam(TournamentTeam team);

    @Query("SELECT * FROM tournament_teams WHERE tournamentId = :tournamentId ORDER BY points DESC, netRunRate DESC")
    List<TournamentTeam> getTournamentPointsTable(int tournamentId);

    @Query("SELECT * FROM tournament_teams WHERE tournamentId = :tournamentId AND teamId = :teamId")
    TournamentTeam getTournamentTeam(int tournamentId, int teamId);

    @Query("SELECT COUNT(*) FROM tournament_teams WHERE tournamentId = :tournamentId")
    int getTournamentTeamCount(int tournamentId);
}
