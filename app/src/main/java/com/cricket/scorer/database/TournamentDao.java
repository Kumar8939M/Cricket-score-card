package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.Tournament;

import java.util.List;

@Dao
public interface TournamentDao {
    @Insert
    long insertTournament(Tournament tournament);

    @Update
    void updateTournament(Tournament tournament);

    @Delete
    void deleteTournament(Tournament tournament);

    @Query("SELECT * FROM tournaments WHERE id = :tournamentId")
    Tournament getTournamentById(int tournamentId);

    @Query("SELECT * FROM tournaments WHERE status = 'Upcoming' ORDER BY startDate")
    List<Tournament> getUpcomingTournaments();

    @Query("SELECT * FROM tournaments WHERE status = 'Ongoing'")
    List<Tournament> getOngoingTournaments();

    @Query("SELECT * FROM tournaments WHERE status = 'Completed' ORDER BY endDate DESC")
    List<Tournament> getCompletedTournaments();

    @Query("SELECT * FROM tournaments ORDER BY createdAt DESC")
    List<Tournament> getAllTournaments();
}
