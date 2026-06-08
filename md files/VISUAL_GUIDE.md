# Cricket Scorer - Visual Project Guide

## 📱 Application Flow Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     CRICKET SCORER APP                       │
└─────────────────────────────────────────────────────────────┘

                          START
                            │
                    ┌───────▼────────┐
                    │  LoginActivity  │
                    └────────┬────────┘
                             │
                    ┌────────┴────────┐
                    │                 │
            ┌───────▼──────┐   ┌──────▼─────────┐
            │Existing User │   │ New User        │
            │   (Login)    │   │(RegisterActivity)
            └───────┬──────┘   └──────┬─────────┘
                    │                 │
                    └────────┬────────┘
                             │
                    ┌────────▼──────────┐
                    │ MainActivity      │
                    │ (Tabbed Interface)│
                    └────────┬──────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │        │        │        │        │
    ┌───▼──┐ ┌───▼──┐ ┌──▼───┐ ┌──▼───┐ ┌─▼────┐
    │Live  │ │Teams │ │ My   │ │Stats │ │Tour- │
    │Match │ │      │ │Match │ │      │ │nament│
    │frag  │ │frag  │ │ frag │ │ frag │ │ frag │
    └──────┘ └──────┘ └──────┘ └──────┘ └──────┘
        │        │        │        │        │
        └────────┴────────┴────────┴────────┘
```

## 🗄️ Database Architecture

```
┌──────────────────────────────────────────────────────────┐
│              CricketScorerDatabase (SQLite)              │
└──────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────┐
    │                   USERS TABLE                        │
    ├─────────────────────────────────────────────────────┤
    │ id, email, phone, name, password, login_method     │
    │ is_admin, profile_image, created_at                │
    └──────────┬──────────────────────────────────────────┘
               │
        ┌──────┴──────────┐
        │                 │
        │                 │
    ┌───▼────┐        ┌──▼────┐
    │ TEAMS   │        │PLAYERS│
    │(10 cols)│        │(10 col)
    └────┬────┘        └───┬───┘
         │                 │
         │     ┌───────────┘
         │     │
         ▼     ▼
      ┌──────────────┐
      │   MATCHES    │
      │  (11 cols)   │
      └──────┬───────┘
             │
         ┌───▼─────────────┐
         │                 │
      ┌──▼──────┐      ┌───▼─────┐
      │ INNINGS │      │   BALLS  │
      │(9 cols) │      │(12 cols) │
      └────┬────┘      └─────┬────┘
           │                 │
        ┌──┴─────────────────┴──┐
        │                       │
    ┌───▼──────────┐    ┌───────▼───┐
    │BATTING_CARDS │    │BOWLING_   │
    │  (11 cols)   │    │CARDS(11cl)│
    └──────────────┘    └───────────┘

    ┌──────────────────────────────┐
    │   TOURNAMENTS (8 cols)       │
    └──────────────┬───────────────┘
                   │
                   ▼
         ┌─────────────────────┐
         │ TOURNAMENT_TEAMS    │
         │    (9 cols)         │
         └─────────────────────┘
```

## 🏗️ MVVM Architecture Flow

```
┌──────────────────────────────────────────────────────┐
│                    USER INTERFACE                     │
│          (Activities / Fragments / Dialogs)           │
└────────────────────┬─────────────────────────────────┘
                     │ User Input
                     ▼
┌──────────────────────────────────────────────────────┐
│                   VIEW MODELS                         │
│  (AuthViewModel, TeamViewModel, MatchViewModel...)  │
├──────────────────────────────────────────────────────┤
│ - Manage UI state                                    │
│ - Handle user actions                               │
│ - Expose LiveData streams                           │
└────────────────────┬─────────────────────────────────┘
                     │ LiveData Updates
                     ▼
┌──────────────────────────────────────────────────────┐
│                    MODELS                            │
│    (User, Team, Player, Match, Inning, Ball...)     │
├──────────────────────────────────────────────────────┤
│ - Data classes                                       │
│ - Business logic                                     │
└────────────────────┬─────────────────────────────────┘
                     │ Database Operations
                     ▼
┌──────────────────────────────────────────────────────┐
│                   DATABASE LAYER                     │
│            (DAOs / Room Database)                    │
├──────────────────────────────────────────────────────┤
│ - UserDao, TeamDao, PlayerDao, MatchDao             │
│ - InningDao, BallDao, ScorecardDaos, etc.          │
└────────────────────┬─────────────────────────────────┘
                     │ Queries
                     ▼
┌──────────────────────────────────────────────────────┐
│                   SQLite Database                    │
│            (cricket_scorer_database)                │
└──────────────────────────────────────────────────────┘
```

## 📊 Class Relationship Diagram

```
USER
├── Many-to-Many with TEAM (via admin)
│
TEAM
├── One-to-Many with PLAYER
├── One-to-Many with MATCH (as team1 or team2)
│
PLAYER
├── Belongs-to TEAM
├── One-to-Many with BATTING_SCORECARD
├── One-to-Many with BOWLING_SCORECARD
│
MATCH
├── Belongs-to TEAM (team1 and team2)
├── One-to-Many with INNING
│
INNING
├── Belongs-to MATCH and TEAM
├── One-to-Many with BALL
├── One-to-Many with BATTING_SCORECARD
├── One-to-Many with BOWLING_SCORECARD
│
BALL
├── Belongs-to INNING
├── References PLAYER (batsman, bowler)
│
BATTING_SCORECARD
├── Belongs-to INNING, MATCH, and PLAYER
│
BOWLING_SCORECARD
├── Belongs-to INNING, MATCH, and PLAYER
│
TOURNAMENT
├── One-to-Many with TOURNAMENT_TEAM
│
TOURNAMENT_TEAM
├── Belongs-to TOURNAMENT and TEAM
```

## 🧮 Scoring Calculation Flow

```
┌─────────────────────────────────────────┐
│          Record Ball Outcome            │
│   (Runs: 0-6, Extras, Wicket)          │
└────────────────┬────────────────────────┘
                 │
    ┌────────────▼────────────┐
    │  Ball Entity Created    │
    │  (BallDao.insertBall)   │
    └────────────┬────────────┘
                 │
    ┌────────────▼─────────────────┐
    │  Update Inning Statistics    │
    │  - totalRuns += ball.runs   │
    │  - totalBalls++             │
    │  - totalOvers = totalBalls/6│
    └────────────┬─────────────────┘
                 │
    ┌────────────▼──────────────────┐
    │ Update Batsman Stats          │
    │ - runs += ball.runs           │
    │ - ballsFaced++                │
    │ - strikeRate = ScoringUtils   │
    └────────────┬──────────────────┘
                 │
    ┌────────────▼──────────────────┐
    │ Update Bowler Stats           │
    │ - ballsBowled++               │
    │ - runsConceded += ball.runs   │
    │ - economy = ScoringUtils      │
    └────────────┬──────────────────┘
                 │
    ┌────────────▼──────────────────┐
    │ Calculate Live Metrics        │
    │ - Current Run Rate            │
    │ - Required Run Rate (T20)     │
    │ - Projected Score             │
    └────────────┬──────────────────┘
                 │
    ┌────────────▼──────────────────┐
    │ Post LiveData Updates         │
    │ (UI Refreshes)                │
    └───────────────────────────────┘
```

## 🔐 Security Architecture

```
┌──────────────────────────────────────────┐
│           USER REGISTRATION              │
│        Input → Validation → Storage      │
└──────────────────┬───────────────────────┘
                   │
        ┌──────────▼──────────┐
        │  Validate Input     │
        ├─────────────────────┤
        │ Email format (✓)    │
        │ Phone format (✓)    │
        │ Password length (✓) │
        │ Name format (✓)     │
        └──────────┬──────────┘
                   │
        ┌──────────▼──────────────────┐
        │ Encrypt & Store              │
        ├──────────────────────────────┤
        │ Store in User entity         │
        │ Insert in database           │
        │ Create session               │
        └──────────┬───────────────────┘
                   │
        ┌──────────▼───────────────────┐
        │ Session Management           │
        ├───────────────────────────────┤
        │ EncryptedSharedPreferences    │
        │ - MasterKey (AES256_GCM)      │
        │ - PrefKeyEncryption (AES256)  │
        │ - PrefValueEncryption (AES)   │
        └───────────────────────────────┘
```

## 📱 Activity Stack

```
START
  │
  ▼
┌──────────────────┐
│ LoginActivity    │◄──┐
├──────────────────┤   │
│ [Email Field]    │   │ (Register/Back)
│ [Password Field] │   │
│ [Login Button]   │─┐ │
│ [Register Link]  ├─┼─┘
└──────────────────┘ │
                     │ (Success)
                     ▼
          ┌──────────────────────┐
          │ RegisterActivity     │
          ├──────────────────────┤
          │ [Name Field]         │
          │ [Email Field]        │
          │ [Phone Field]        │
          │ [Password Field]     │
          │ [Confirm Password]   │
          │ [Register Button]    │
          └──────────────────────┘
                     │
                     │ (Success)
                     ▼
          ┌──────────────────────────┐
          │ MainActivity             │
          ├──────────────────────────┤
          │ ┌─────────────────────┐  │
          │ │ Live  │Teams│Match │  │ (Tabs)
          │ │Stats │Tourn│...   │  │
          │ └─────────────────────┘  │
          │ [ViewPager]              │
          │ [Current Fragment]       │
          └──────────────────────────┘
                     │
        ┌────────────┼────────────┐
        ▼            ▼            ▼
  ┌──────────┐ ┌──────────┐ ┌──────────┐
  │Create    │ │Create    │ │Live      │
  │Team      │ │Match     │ │Scoring   │
  │Activity  │ │Activity  │ │Activity  │
  └──────────┘ └──────────┘ └──────────┘
```

## 📦 Package Organization

```
com.cricket.scorer/
│
├── models/
│   ├── User.java
│   ├── Team.java
│   ├── Player.java
│   ├── Match.java
│   ├── Inning.java
│   ├── Ball.java
│   ├── BattingScorecard.java
│   ├── BowlingScorecard.java
│   ├── Tournament.java
│   └── TournamentTeam.java
│
├── database/
│   ├── CricketScorerDatabase.java
│   ├── UserDao.java
│   ├── TeamDao.java
│   ├── PlayerDao.java
│   ├── MatchDao.java
│   ├── InningDao.java
│   ├── BallDao.java
│   ├── BattingScorecardDao.java
│   ├── BowlingScorecardDao.java
│   ├── TournamentDao.java
│   └── TournamentTeamDao.java
│
├── viewmodels/
│   ├── AuthViewModel.java
│   ├── TeamViewModel.java
│   ├── MatchViewModel.java
│   ├── PlayerViewModel.java
│   └── StatisticsViewModel.java
│
├── ui/
│   ├── activities/
│   │   ├── LoginActivity.java
│   │   ├── RegisterActivity.java
│   │   ├── MainActivity.java
│   │   └── CreateTeamActivity.java
│   │
│   ├── fragments/
│   │   ├── LiveMatchesFragment.java (placeholder)
│   │   ├── TeamsFragment.java (placeholder)
│   │   └── ... (5+ more fragments)
│   │
│   └── adapters/
│       ├── TeamAdapter.java
│       ├── MatchAdapter.java
│       └── PlayerAdapter.java
│
└── utils/
    ├── ValidationUtils.java
    ├── ScoringUtils.java
    ├── DateTimeUtils.java
    └── SessionManager.java
```

## 🎨 UI Color Scheme

```
┌─────────────────────────────────────────┐
│         Material Design 3 Palette       │
├─────────────────────────────────────────┤
│ Primary:        #1976D2 (Blue)          │
│ Dark Primary:   #1565C0 (Dark Blue)     │
│ Light Primary:  #E3F2FD (Light Blue)    │
│ Accent:         #FF6F00 (Orange)        │
│ Success:        #4CAF50 (Green)         │
│ Warning:        #F44336 (Red)           │
│                                         │
│ Background:     #FFFFFF (White)         │
│ Text Primary:   #000000 (Black)         │
│ Text Secondary: #757575 (Gray)          │
│ Border:         #E0E0E0 (Light Gray)    │
└─────────────────────────────────────────┘
```

## 🔄 Data Sync Flow (Future)

```
LOCAL DATABASE
     │
     │ (Insert/Update/Delete)
     ▼
┌─────────────────────┐
│  Change Queue       │
│  (Pending Changes)  │
└──────────┬──────────┘
           │
    When Online:
           │
           ▼
    ┌─────────────────┐
    │  Sync Manager   │
    │  (Background)   │
    └────────┬────────┘
             │
             ▼
    ┌──────────────────┐
    │  API Endpoint    │
    │  (Backend)       │
    └────────┬─────────┘
             │
             ▼
    ┌──────────────────┐
    │  Cloud Database  │
    │  (Firebase/etc)  │
    └──────────────────┘
```

---

**This visual guide helps understand the Cricket Scorer application structure, architecture, and data flow.**
