package com.cricket.scorer.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.cricket.scorer.models.Ball;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.models.User;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized Firestore cloud sync manager.
 * Pattern: Local Room DB is primary → Firestore is background cloud backup.
 * All writes go to local DB first, then sync to Firestore.
 * Firestore listeners push cloud changes back to local DB.
 */
public class FirestoreSyncManager {
    private static final String TAG = "FirestoreSync";
    private static FirestoreSyncManager instance;
    private final FirebaseFirestore firestore;

    // Collection names
    public static final String COLLECTION_MATCHES = "matches";
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_TEAMS = "teams";
    public static final String COLLECTION_PLAYERS = "players";
    public static final String COLLECTION_INNINGS = "innings";
    public static final String COLLECTION_BALLS = "balls";

    // Listener registrations (for cleanup)
    private ListenerRegistration matchesListener;
    private ListenerRegistration teamsListener;
    private ListenerRegistration playersListener;

    // Callbacks for real-time updates
    public interface SyncCallback<T> {
        void onDataChanged(List<T> items);
        void onError(String error);
    }

    public interface UserCallback {
        void onUserLoaded(User user);
        void onError(String error);
    }

    private static final String DATABASE_NAME = "cricketdb";
    private static android.content.Context appContext;

    private FirestoreSyncManager() {
        // Use explicit FirebaseApp + database name for named database
        FirebaseApp app = FirebaseApp.getInstance();
        firestore = FirebaseFirestore.getInstance(app, DATABASE_NAME);
        Log.d(TAG, "Firestore initialized with database: " + DATABASE_NAME + " on project: " + app.getOptions().getProjectId());
    }

    public static synchronized FirestoreSyncManager getInstance() {
        if (instance == null) {
            instance = new FirestoreSyncManager();
        }
        return instance;
    }

    /** Call once from Application class to initialize Firestore */
    public static void init(android.content.Context context) {
        appContext = context.getApplicationContext();
        getInstance(); // create instance immediately
        Log.d(TAG, "FirestoreSyncManager initialized successfully");
    }

    private void showToast(String msg) {
        if (appContext != null) {
            new Handler(Looper.getMainLooper()).post(() ->
                    Toast.makeText(appContext, msg, Toast.LENGTH_SHORT).show());
        }
    }

    public FirebaseFirestore getFirestore() {
        return firestore;
    }

    // ==================== USER SYNC ====================

    public void syncUserToCloud(User user, String firebaseUid) {
        if (firebaseUid == null || firebaseUid.isEmpty() || user == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.id);
        data.put("email", user.email);
        data.put("phoneNumber", user.phoneNumber);
        data.put("password", user.password);
        data.put("passwordSalt", user.passwordSalt);
        data.put("name", user.name);
        data.put("profileImage", user.profileImage);
        data.put("loginMethod", user.loginMethod);
        data.put("socialProvider", user.socialProvider);
        data.put("createdAt", user.createdAt);
        data.put("lastLogin", user.lastLogin);
        data.put("isAdmin", user.isAdmin);
        data.put("token", firebaseUid);

        firestore.collection(COLLECTION_USERS)
                .document(firebaseUid)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Log.d(TAG, "User synced: " + firebaseUid))
                .addOnFailureListener(e -> Log.w(TAG, "User sync failed: " + firebaseUid, e));
    }

    public void fetchUserFromCloud(String firebaseUid, UserCallback callback) {
        if (firebaseUid == null || firebaseUid.isEmpty()) {
            callback.onError("Missing Firebase UID");
            return;
        }

        firestore.collection(COLLECTION_USERS)
                .document(firebaseUid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot != null && snapshot.exists()) {
                        callback.onUserLoaded(documentToUser(snapshot));
                    } else {
                        callback.onError("User profile not found in cloud");
                    }
                })
                .addOnFailureListener(e -> callback.onError("Failed to load user profile: " + e.getMessage()));
    }

    // ==================== MATCH SYNC ====================

    public void syncMatchToCloud(Match match) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", match.id);
        data.put("team1Id", match.team1Id);
        data.put("team2Id", match.team2Id);
        data.put("team1Name", match.team1Name);
        data.put("team2Name", match.team2Name);
        data.put("matchType", match.matchType);
        data.put("customOvers", match.customOvers);
        data.put("location", match.location);
        data.put("groundName", match.groundName);
        data.put("matchDate", match.matchDate);
        data.put("tossWinner", match.tossWinner);
        data.put("battingFirst", match.battingFirst);
        data.put("isLive", match.isLive);
        data.put("isCompleted", match.isCompleted);
        data.put("winner", match.winner);
        data.put("result", match.result);
        data.put("createdAt", match.createdAt);
        data.put("status", match.status);
        data.put("userId", match.userId);

        firestore.collection(COLLECTION_MATCHES)
                .document(String.valueOf(match.id))
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Match synced: " + match.id);
                    showToast("✅ Match synced to cloud");
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Match sync failed: " + match.id, e);
                    showToast("❌ Match sync failed: " + e.getMessage());
                });
    }

    public void deleteMatchFromCloud(int matchId) {
        firestore.collection(COLLECTION_MATCHES)
                .document(String.valueOf(matchId))
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Match deleted from cloud: " + matchId))
                .addOnFailureListener(e -> Log.w(TAG, "Match cloud delete failed: " + matchId, e));
    }

    public void listenToLiveMatches(SyncCallback<Match> callback) {
        if (matchesListener != null) matchesListener.remove();

        matchesListener = firestore.collection(COLLECTION_MATCHES)
                .whereEqualTo("isLive", true)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        callback.onError("Firestore listen error: " + error.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        List<Match> matches = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Match match = documentToMatch(doc);
                            if (match != null) matches.add(match);
                        }
                        callback.onDataChanged(matches);
                    }
                });
    }

    public void fetchCompletedMatchesFromCloud(SyncCallback<Match> callback) {
        firestore.collection(COLLECTION_MATCHES)
                .whereEqualTo("isCompleted", true)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Match> matches = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Match match = documentToMatch(doc);
                        if (match != null) matches.add(match);
                    }
                    callback.onDataChanged(matches);
                })
                .addOnFailureListener(e -> callback.onError("Failed to fetch matches: " + e.getMessage()));
    }

    private Match documentToMatch(DocumentSnapshot doc) {
        try {
            Match match = new Match();
            match.id = getInt(doc, "id");
            match.team1Id = getInt(doc, "team1Id");
            match.team2Id = getInt(doc, "team2Id");
            match.team1Name = doc.getString("team1Name");
            match.team2Name = doc.getString("team2Name");
            match.matchType = doc.getString("matchType");
            match.customOvers = getInt(doc, "customOvers");
            match.location = doc.getString("location");
            match.groundName = doc.getString("groundName");
            match.matchDate = getLong(doc, "matchDate");
            match.tossWinner = doc.getString("tossWinner");
            match.battingFirst = doc.getString("battingFirst");
            match.isLive = getBool(doc, "isLive");
            match.isCompleted = getBool(doc, "isCompleted");
            match.winner = doc.getString("winner");
            match.result = doc.getString("result");
            match.createdAt = getLong(doc, "createdAt");
            match.status = doc.getString("status");
            match.userId = doc.getString("userId");
            return match;
        } catch (Exception e) {
            Log.w(TAG, "Failed to parse match doc", e);
            return null;
        }
    }

    private User documentToUser(DocumentSnapshot doc) {
        try {
            User user = new User();
            user.id = getInt(doc, "id");
            user.email = doc.getString("email");
            user.phoneNumber = doc.getString("phoneNumber");
            user.password = doc.getString("password");
            user.passwordSalt = doc.getString("passwordSalt");
            user.name = doc.getString("name");
            user.profileImage = doc.getString("profileImage");
            user.loginMethod = doc.getString("loginMethod");
            user.socialProvider = doc.getString("socialProvider");
            user.createdAt = getLong(doc, "createdAt");
            user.lastLogin = getLong(doc, "lastLogin");
            user.isAdmin = getBool(doc, "isAdmin");
            user.token = doc.getString("token");
            return user;
        } catch (Exception e) {
            Log.w(TAG, "Failed to parse user doc", e);
            return null;
        }
    }

    // ==================== TEAM SYNC ====================

    public void syncTeamToCloud(Team team) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", team.id);
        data.put("teamName", team.teamName);
        data.put("logo", team.logo);
        data.put("captainName", team.captainName);
        data.put("captainId", team.captainId);
        data.put("shortName", team.shortName);
        data.put("color", team.color);
        data.put("createdAt", team.createdAt);
        data.put("totalMatches", team.totalMatches);
        data.put("wins", team.wins);
        data.put("losses", team.losses);

        firestore.collection(COLLECTION_TEAMS)
                .document(String.valueOf(team.id))
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Team synced: " + team.teamName);
                    showToast("✅ Team synced to cloud");
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Team sync failed: " + team.teamName, e);
                    showToast("❌ Team sync failed: " + e.getMessage());
                });
    }

    public void deleteTeamFromCloud(int teamId) {
        firestore.collection(COLLECTION_TEAMS)
                .document(String.valueOf(teamId))
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Team deleted from cloud: " + teamId))
                .addOnFailureListener(e -> Log.w(TAG, "Team cloud delete failed", e));
    }

    public void fetchTeamsFromCloud(SyncCallback<Team> callback) {
        firestore.collection(COLLECTION_TEAMS)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Team> teams = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Team team = documentToTeam(doc);
                        if (team != null) teams.add(team);
                    }
                    callback.onDataChanged(teams);
                })
                .addOnFailureListener(e -> callback.onError("Failed to fetch teams: " + e.getMessage()));
    }

    private Team documentToTeam(DocumentSnapshot doc) {
        try {
            Team team = new Team();
            team.id = getInt(doc, "id");
            team.teamName = doc.getString("teamName");
            team.logo = doc.getString("logo");
            team.captainName = doc.getString("captainName");
            team.captainId = getInt(doc, "captainId");
            team.shortName = doc.getString("shortName");
            team.color = doc.getString("color");
            team.createdAt = getLong(doc, "createdAt");
            team.totalMatches = getInt(doc, "totalMatches");
            team.wins = getInt(doc, "wins");
            team.losses = getInt(doc, "losses");
            return team;
        } catch (Exception e) {
            Log.w(TAG, "Failed to parse team doc", e);
            return null;
        }
    }

    // ==================== PLAYER SYNC ====================

    public void syncPlayerToCloud(Player player) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", player.id);
        data.put("teamId", player.teamId);
        data.put("playerName", player.playerName);
        data.put("role", player.role);
        data.put("jerseyNumber", player.jerseyNumber);
        data.put("playingStyle", player.playingStyle);
        data.put("image", player.image);
        data.put("totalRuns", player.totalRuns);
        data.put("totalWickets", player.totalWickets);
        data.put("battingAverage", player.battingAverage);
        data.put("strikeRate", player.strikeRate);
        data.put("bowlingAverage", player.bowlingAverage);
        data.put("economy", player.economy);
        data.put("country", player.country);
        data.put("countryFlag", player.countryFlag);
        data.put("rankingPoints", player.rankingPoints);
        data.put("rankChange", player.rankChange);
        data.put("ranking", player.ranking);
        data.put("totalMatches", player.totalMatches);
        data.put("totalHundreds", player.totalHundreds);

        firestore.collection(COLLECTION_PLAYERS)
                .document(String.valueOf(player.id))
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Player synced: " + player.playerName);
                    showToast("✅ Player synced to cloud");
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Player sync failed: " + player.playerName, e);
                    showToast("❌ Player sync failed: " + e.getMessage());
                });
    }

    public void deletePlayerFromCloud(int playerId) {
        firestore.collection(COLLECTION_PLAYERS)
                .document(String.valueOf(playerId))
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Player deleted from cloud: " + playerId))
                .addOnFailureListener(e -> Log.w(TAG, "Player cloud delete failed", e));
    }

    public void fetchPlayersFromCloud(SyncCallback<Player> callback) {
        firestore.collection(COLLECTION_PLAYERS)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Player> players = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Player player = documentToPlayer(doc);
                        if (player != null) players.add(player);
                    }
                    callback.onDataChanged(players);
                })
                .addOnFailureListener(e -> callback.onError("Failed to fetch players: " + e.getMessage()));
    }

    public void fetchPlayersByTeamFromCloud(int teamId, SyncCallback<Player> callback) {
        firestore.collection(COLLECTION_PLAYERS)
                .whereEqualTo("teamId", teamId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Player> players = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Player player = documentToPlayer(doc);
                        if (player != null) players.add(player);
                    }
                    callback.onDataChanged(players);
                })
                .addOnFailureListener(e -> callback.onError("Failed to fetch players: " + e.getMessage()));
    }

    private Player documentToPlayer(DocumentSnapshot doc) {
        try {
            Player player = new Player();
            player.id = getInt(doc, "id");
            player.teamId = getInt(doc, "teamId");
            player.playerName = doc.getString("playerName");
            player.role = doc.getString("role");
            player.jerseyNumber = getInt(doc, "jerseyNumber");
            player.playingStyle = doc.getString("playingStyle");
            player.image = doc.getString("image");
            player.totalRuns = getInt(doc, "totalRuns");
            player.totalWickets = getInt(doc, "totalWickets");
            player.battingAverage = getDouble(doc, "battingAverage");
            player.strikeRate = getDouble(doc, "strikeRate");
            player.bowlingAverage = getDouble(doc, "bowlingAverage");
            player.economy = getDouble(doc, "economy");
            player.country = doc.getString("country");
            player.countryFlag = doc.getString("countryFlag");
            player.rankingPoints = getInt(doc, "rankingPoints");
            player.rankChange = getInt(doc, "rankChange");
            player.ranking = getInt(doc, "ranking");
            player.totalMatches = getInt(doc, "totalMatches");
            player.totalHundreds = getInt(doc, "totalHundreds");
            return player;
        } catch (Exception e) {
            Log.w(TAG, "Failed to parse player doc", e);
            return null;
        }
    }

    // ==================== INNING SYNC ====================

    public void syncInningToCloud(Inning inning) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", inning.id);
        data.put("matchId", inning.matchId);
        data.put("teamId", inning.teamId);
        data.put("teamName", inning.teamName);
        data.put("totalRuns", inning.totalRuns);
        data.put("totalWickets", inning.totalWickets);
        data.put("totalBalls", inning.totalBalls);
        data.put("totalOvers", inning.totalOvers);
        data.put("strikeRate", inning.strikeRate);
        data.put("extras", inning.extras);
        data.put("isCompleted", inning.isCompleted);
        data.put("createdAt", inning.createdAt);

        firestore.collection(COLLECTION_INNINGS)
                .document(String.valueOf(inning.id))
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Inning synced: " + inning.id))
                .addOnFailureListener(e -> Log.w(TAG, "Inning sync failed: " + inning.id, e));
    }

    // ==================== BALL SYNC ====================

    public void syncBallToCloud(Ball ball) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", ball.id);
        data.put("inningId", ball.inningId);
        data.put("matchId", ball.matchId);
        data.put("overNumber", ball.overNumber);
        data.put("ballNumber", ball.ballNumber);
        data.put("batsmanId", ball.batsmanId);
        data.put("bowlerId", ball.bowlerId);
        data.put("batsmanName", ball.batsmanName);
        data.put("bowlerName", ball.bowlerName);
        data.put("runs", ball.runs);
        data.put("ballType", ball.ballType);
        data.put("wicketType", ball.wicketType);
        data.put("wicketPlayerId", ball.wicketPlayerId);
        data.put("isWicket", ball.isWicket);
        data.put("createdAt", ball.createdAt);

        firestore.collection(COLLECTION_BALLS)
                .document(String.valueOf(ball.id))
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Ball synced: " + ball.id))
                .addOnFailureListener(e -> Log.w(TAG, "Ball sync failed: " + ball.id, e));
    }

    public void deleteBallFromCloud(int ballId) {
        firestore.collection(COLLECTION_BALLS)
                .document(String.valueOf(ballId))
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Ball deleted from cloud: " + ballId))
                .addOnFailureListener(e -> Log.w(TAG, "Ball cloud delete failed", e));
    }

    // ==================== CLEANUP ====================

    public void removeListeners() {
        if (matchesListener != null) matchesListener.remove();
        if (teamsListener != null) teamsListener.remove();
        if (playersListener != null) playersListener.remove();
    }

    // ==================== LIVE MATCH VIEWER LISTENERS ====================

    private ListenerRegistration singleMatchListener;
    private ListenerRegistration matchInningsListener;
    private ListenerRegistration matchBallsListener;

    /** Listen to a single match document in real-time */
    public void listenToSingleMatch(int matchId, SingleItemCallback<Match> callback) {
        if (singleMatchListener != null) singleMatchListener.remove();

        singleMatchListener = firestore.collection(COLLECTION_MATCHES)
                .document(String.valueOf(matchId))
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError("Match listen error: " + error.getMessage());
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        Match match = documentToMatch(snapshot);
                        if (match != null) callback.onItemChanged(match);
                    }
                });
    }

    /** Listen to all innings for a match in real-time */
    public void listenToMatchInnings(int matchId, SyncCallback<Inning> callback) {
        if (matchInningsListener != null) matchInningsListener.remove();

        matchInningsListener = firestore.collection(COLLECTION_INNINGS)
                .whereEqualTo("matchId", matchId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        callback.onError("Innings listen error: " + error.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        List<Inning> innings = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Inning inning = documentToInning(doc);
                            if (inning != null) innings.add(inning);
                        }
                        // Sort by id (inning 1 first, then inning 2)
                        innings.sort((a, b) -> a.id - b.id);
                        callback.onDataChanged(innings);
                    }
                });
    }

    /** Listen to all balls for a match in real-time */
    public void listenToMatchBalls(int matchId, SyncCallback<Ball> callback) {
        if (matchBallsListener != null) matchBallsListener.remove();

        matchBallsListener = firestore.collection(COLLECTION_BALLS)
                .whereEqualTo("matchId", matchId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        callback.onError("Balls listen error: " + error.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        List<Ball> balls = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Ball ball = documentToBall(doc);
                            if (ball != null) balls.add(ball);
                        }
                        // Sort by id (chronological order)
                        balls.sort((a, b) -> a.id - b.id);
                        callback.onDataChanged(balls);
                    }
                });
    }

    /** Remove live match viewer listeners */
    public void removeMatchViewerListeners() {
        if (singleMatchListener != null) { singleMatchListener.remove(); singleMatchListener = null; }
        if (matchInningsListener != null) { matchInningsListener.remove(); matchInningsListener = null; }
        if (matchBallsListener != null) { matchBallsListener.remove(); matchBallsListener = null; }
    }

    /** Callback for single item updates */
    public interface SingleItemCallback<T> {
        void onItemChanged(T item);
        void onError(String error);
    }

    private Inning documentToInning(DocumentSnapshot doc) {
        try {
            Inning inning = new Inning();
            inning.id = getInt(doc, "id");
            inning.matchId = getInt(doc, "matchId");
            inning.teamId = getInt(doc, "teamId");
            inning.teamName = doc.getString("teamName");
            inning.totalRuns = getInt(doc, "totalRuns");
            inning.totalWickets = getInt(doc, "totalWickets");
            inning.totalBalls = getInt(doc, "totalBalls");
            inning.totalOvers = getInt(doc, "totalOvers");
            inning.strikeRate = getDouble(doc, "strikeRate");
            inning.extras = getInt(doc, "extras");
            inning.isCompleted = getBool(doc, "isCompleted");
            inning.createdAt = getLong(doc, "createdAt");
            return inning;
        } catch (Exception e) {
            Log.w(TAG, "Failed to parse inning doc", e);
            return null;
        }
    }

    private Ball documentToBall(DocumentSnapshot doc) {
        try {
            Ball ball = new Ball();
            ball.id = getInt(doc, "id");
            ball.inningId = getInt(doc, "inningId");
            ball.matchId = getInt(doc, "matchId");
            ball.overNumber = getInt(doc, "overNumber");
            ball.ballNumber = getInt(doc, "ballNumber");
            ball.batsmanId = getInt(doc, "batsmanId");
            ball.bowlerId = getInt(doc, "bowlerId");
            ball.batsmanName = doc.getString("batsmanName");
            ball.bowlerName = doc.getString("bowlerName");
            ball.runs = getInt(doc, "runs");
            ball.ballType = doc.getString("ballType");
            ball.wicketType = doc.getString("wicketType");
            ball.wicketPlayerId = getInt(doc, "wicketPlayerId");
            ball.isWicket = getBool(doc, "isWicket");
            ball.createdAt = getLong(doc, "createdAt");
            return ball;
        } catch (Exception e) {
            Log.w(TAG, "Failed to parse ball doc", e);
            return null;
        }
    }

    // ==================== HELPERS ====================

    private int getInt(DocumentSnapshot doc, String field) {
        Long val = doc.getLong(field);
        return val != null ? val.intValue() : 0;
    }

    private long getLong(DocumentSnapshot doc, String field) {
        Long val = doc.getLong(field);
        return val != null ? val : 0L;
    }

    private double getDouble(DocumentSnapshot doc, String field) {
        Double val = doc.getDouble(field);
        return val != null ? val : 0.0;
    }

    private boolean getBool(DocumentSnapshot doc, String field) {
        Boolean val = doc.getBoolean(field);
        return val != null ? val : false;
    }
}

