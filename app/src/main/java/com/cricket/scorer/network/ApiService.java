package com.cricket.scorer.network;

import com.cricket.scorer.models.User;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Player;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    // Authentication
    @POST("auth/register")
    Call<ApiResponse<User>> registerUser(@Body User user);

    @POST("auth/login")
    Call<ApiResponse<LoginResponse>> loginUser(@Body LoginRequest request);

    // Teams
    @GET("teams")
    Call<ApiResponse<List<Team>>> getAllTeams();

    @POST("teams")
    Call<ApiResponse<Team>> createTeam(@Body Team team);

    @GET("teams/{id}")
    Call<ApiResponse<Team>> getTeamById(@Path("id") int teamId);

    @PUT("teams/{id}")
    Call<ApiResponse<Team>> updateTeam(@Path("id") int teamId, @Body Team team);

    @DELETE("teams/{id}")
    Call<ApiResponse<Void>> deleteTeam(@Path("id") int teamId);

    // Players
    @GET("teams/{teamId}/players")
    Call<ApiResponse<List<Player>>> getPlayersByTeam(@Path("teamId") int teamId);

    @POST("players")
    Call<ApiResponse<Player>> addPlayer(@Body Player player);

    @PUT("players/{id}")
    Call<ApiResponse<Player>> updatePlayer(@Path("id") int playerId, @Body Player player);

    @DELETE("players/{id}")
    Call<ApiResponse<Void>> deletePlayer(@Path("id") int playerId);

    // Matches
    @GET("matches/live")
    Call<ApiResponse<List<Match>>> getLiveMatches();

    @GET("matches/completed")
    Call<ApiResponse<List<Match>>> getCompletedMatches();

    @POST("matches")
    Call<ApiResponse<Match>> createMatch(@Body Match match);

    @GET("matches/{id}")
    Call<ApiResponse<Match>> getMatchById(@Path("id") int matchId);

    @PUT("matches/{id}")
    Call<ApiResponse<Match>> updateMatch(@Path("id") int matchId, @Body Match match);

    @GET("matches/team/{teamId}")
    Call<ApiResponse<List<Match>>> getMatchesByTeam(@Path("teamId") int teamId);

    // Statistics
    @GET("statistics/player/{playerId}/batting")
    Call<ApiResponse<PlayerStats>> getPlayerBattingStats(@Path("playerId") int playerId);

    @GET("statistics/player/{playerId}/bowling")
    Call<ApiResponse<PlayerStats>> getPlayerBowlingStats(@Path("playerId") int playerId);

    @GET("matches/{matchId}/scorecard")
    Call<ApiResponse<MatchScorecard>> getMatchScorecard(@Path("matchId") int matchId);
}
