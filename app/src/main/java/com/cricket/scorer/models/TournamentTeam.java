package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "tournament_teams")
public class TournamentTeam {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int tournamentId;
    public int teamId;
    public String teamName;
    public int matchesPlayed;
    public int wins;
    public int losses;
    public int points;
    public double netRunRate;
    public int position;

    public TournamentTeam() {
    }

    @Ignore
    public TournamentTeam(int tournamentId, int teamId, String teamName) {
        this.tournamentId = tournamentId;
        this.teamId = teamId;
        this.teamName = teamName;
        this.matchesPlayed = 0;
        this.wins = 0;
        this.losses = 0;
        this.points = 0;
        this.netRunRate = 0;
    }
}
