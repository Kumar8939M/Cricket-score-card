package com.cricket.scorer.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.cricket.scorer.models.Ball;
import com.cricket.scorer.models.BattingScorecard;
import com.cricket.scorer.models.BowlingScorecard;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.models.Tournament;
import com.cricket.scorer.models.TournamentTeam;
import com.cricket.scorer.models.User;

@Database(entities = {
        User.class,
        Team.class,
        Player.class,
        Match.class,
        Inning.class,
        Ball.class,
        BattingScorecard.class,
        BowlingScorecard.class,
        Tournament.class,
        TournamentTeam.class
}, version = 3, exportSchema = false)
public abstract class CricketScorerDatabase extends RoomDatabase {
    public abstract UserDao userDao();

    public abstract TeamDao teamDao();

    public abstract PlayerDao playerDao();

    public abstract MatchDao matchDao();

    public abstract InningDao inningDao();

    public abstract BallDao ballDao();

    public abstract BattingScorecardDao battingScorecardDao();

    public abstract BowlingScorecardDao bowlingScorecardDao();

    public abstract TournamentDao tournamentDao();

    public abstract TournamentTeamDao tournamentTeamDao();

    private static volatile CricketScorerDatabase INSTANCE;

    public static CricketScorerDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (CricketScorerDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            CricketScorerDatabase.class,
                            "cricket_scorer_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
