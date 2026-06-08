package com.cricket.scorer.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.cricket.scorer.models.Player;

import java.util.List;

@Dao
public interface PlayerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPlayer(Player player);

    @Update
    void updatePlayer(Player player);

    @Delete
    void deletePlayer(Player player);

    @Query("SELECT * FROM players WHERE id = :playerId")
    Player getPlayerById(int playerId);

    @Query("SELECT * FROM players WHERE teamId = :teamId")
    List<Player> getPlayersByTeam(int teamId);

    @Query("SELECT * FROM players WHERE teamId = :teamId AND role = :role")
    List<Player> getPlayersByTeamAndRole(int teamId, String role);

    @Query("SELECT * FROM players")
    List<Player> getAllPlayers();

    @Query("SELECT COUNT(*) FROM players WHERE teamId = :teamId")
    int getPlayerCountByTeam(int teamId);
}
