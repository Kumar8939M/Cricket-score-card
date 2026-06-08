package com.cricket.scorer.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// Request/Response DTOs for API communication
public class ApiModels {

    // Team related
    public static class CreateTeamRequest {
        @SerializedName("name")
        public String name;

        @SerializedName("captain")
        public String captain;

        @SerializedName("description")
        public String description;
    }

    public static class TeamResponse {
        @SerializedName("id")
        public int id;

        @SerializedName("name")
        public String name;

        @SerializedName("captain")
        public String captain;

        @SerializedName("players")
        public List<PlayerResponse> players;
    }

    // Player related
    public static class PlayerResponse {
        @SerializedName("id")
        public int id;

        @SerializedName("name")
        public String name;

        @SerializedName("role")
        public String role;

        @SerializedName("jersey_number")
        public int jerseyNumber;

        @SerializedName("batting_avg")
        public double battingAverage;

        @SerializedName("bowling_avg")
        public double bowlingAverage;
    }

    // Match related
    public static class CreateMatchRequest {
        @SerializedName("team1_id")
        public int team1Id;

        @SerializedName("team2_id")
        public int team2Id;

        @SerializedName("match_date")
        public long matchDate;

        @SerializedName("overs")
        public int overs;

        @SerializedName("venue")
        public String venue;
    }

    public static class MatchResponse {
        @SerializedName("id")
        public int id;

        @SerializedName("team1")
        public TeamResponse team1;

        @SerializedName("team2")
        public TeamResponse team2;

        @SerializedName("status")
        public String status; // LIVE, COMPLETED, SCHEDULED

        @SerializedName("result")
        public String result;

        @SerializedName("match_date")
        public long matchDate;
    }

    // Statistics
    public static class StatisticsResponse {
        @SerializedName("player_id")
        public int playerId;

        @SerializedName("player_name")
        public String playerName;

        @SerializedName("total_runs")
        public int totalRuns;

        @SerializedName("total_wickets")
        public int totalWickets;

        @SerializedName("batting_avg")
        public double battingAverage;

        @SerializedName("bowling_avg")
        public double bowlingAverage;

        @SerializedName("strike_rate")
        public double strikeRate;

        @SerializedName("economy_rate")
        public double economyRate;

        @SerializedName("matches_played")
        public int matchesPlayed;
    }

    // Error Response
    public static class ErrorResponse {
        @SerializedName("error")
        public String error;

        @SerializedName("message")
        public String message;

        @SerializedName("status")
        public int status;
    }
}
