# Cricket Scorer - Component Reference Guide

## Overview Map

This document provides a quick reference for all components and how they interact.

---

## 🏗️ Core Components

### UI Layer (Presentation)
```
MainActivity
├── Toolbar
├── TabLayout (5 tabs)
└── ViewPager2
    ├── LiveMatchesFragment (Tab 0)
    ├── TeamsFragment (Tab 1)
    ├── MyMatchesFragment (Tab 2)
    ├── StatisticsFragment (Tab 3)
    └── TournamentsFragment (Tab 4)

LoginActivity
├── Email input
├── Password input
└── Register link

RegisterActivity
├── Full name input
├── Email input
└── Password input

CreateTeamActivity
├── Team name input
├── Captain name input
└── Player list
```

### ViewModel Layer (Business Logic)
```
AuthViewModel
├── login()
├── register()
└── getAuthState()

TeamViewModel
├── getAllTeams()
├── createTeam()
└── deleteTeam()

MatchViewModel
├── getLiveMatches()
├── getCompletedMatches()
└── createMatch()

PlayerViewModel
├── getPlayersByTeam()
├── addPlayer()
└── deletePlayer()

StatisticsViewModel
├── getPlayerStats()
├── getBattingStats()
└── getBowlingStats()
```

### Repository Layer (Data Management)
```
UserRepository
├── loginUser()
├── registerUser()
└── observeAuthState()

TeamRepository
├── fetchTeams()
├── createTeam()
└── deleteTeam()

MatchRepository
├── fetchLiveMatches()
├── fetchCompletedMatches()
└── createMatch()

PlayerRepository
├── fetchPlayersByTeam()
├── addPlayer()
└── fetchPlayerStats()
```

### Network Layer (API Communication)
```
ApiService (Interface)
├── Authentication endpoints
├── Team endpoints
├── Player endpoints
├── Match endpoints
└── Statistics endpoints

RetrofitClient (Singleton)
├── Build Retrofit instance
├── Configure Gson
└── Setup OkHttp

NetworkErrorHandler (Utility)
├── Handle HTTP errors
├── Handle network errors
└── Display error messages
```

### Data Layer (Storage)
```
CricketScorerDatabase (Room)
├── UserDao
├── TeamDao
├── PlayerDao
├── MatchDao
├── InningDao
├── BallDao
├── BattingScorecardDao
├── BowlingScorecardDao
├── TournamentDao
└── TournamentTeamDao

Models/Entities:
├── User
├── Team
├── Player
├── Match
├── Inning
├── Ball
├── BattingScorecard
├── BowlingScorecard
├── Tournament
└── TournamentTeam
```

---

## 📊 Data Flow Diagram

### User Registration Flow
```
RegisterActivity
    ↓ (User input)
AuthViewModel.register()
    ↓
UserRepository.registerUser()
    ↓ (HTTP POST)
ApiService.registerUser()
    ↓
Success: Save to UserDao
Error: Display error message
    ↓
LoginActivity
```

### Fetching Teams Flow
```
TeamsFragment.onViewCreated()
    ↓
TeamViewModel.loadTeams()
    ↓
TeamRepository.fetchTeams()
    ↓
1. Read from TeamDao (Local DB)
   └─→ Update LiveData
2. Fetch from ApiService (Background)
   └─→ Save to TeamDao
   └─→ Update LiveData
    ↓
RecyclerView updates via adapter
```

### Creating Match Flow
```
CreateMatchActivity/Dialog
    ↓ (User enters match details)
MatchViewModel.createMatch()
    ↓
MatchRepository.createMatch()
    ↓ (HTTP POST)
ApiService.createMatch()
    ↓
Success: 
├─ Save to MatchDao
├─ Update LiveData
└─ Refresh match list
Error: Display error message
```

---

## 🔄 Component Interactions

### Fragment ↔ ViewModel
```java
// Fragment gets ViewModel
MatchViewModel viewModel = 
    new ViewModelProvider(this).get(MatchViewModel.class);

// Fragment observes LiveData
viewModel.getLiveMatches().observe(this, matches -> {
    adapter.setData(matches);
});

// Fragment calls ViewModel methods
viewModel.createMatch(newMatch);
```

### ViewModel ↔ Repository
```java
// ViewModel has Repository instance
private MatchRepository matchRepository;

// ViewModel delegates to Repository
public void loadMatches() {
    matchRepository.fetchMatches();
}

// ViewModel exposes LiveData from Repository
public LiveData<List<Match>> getLiveMatches() {
    return matchRepository.getLiveMatches();
}
```

### Repository ↔ API/Database
```java
// Repository manages both sources
public void fetchMatches() {
    // 1. Load from local DB first
    List<Match> local = database.matchDao().getAllMatches();
    matchesLiveData.postValue(local);
    
    // 2. Sync from API
    apiService.getMatches().enqueue(callback);
}

// 3. On success, save to DB
database.matchDao().insertMatches(apiMatches);
matchesLiveData.postValue(apiMatches);
```

---

## 📦 File Organization

### By Feature (Horizontal Slice)
```
Cricket Scoring:
├── MatchViewModel
├── MatchRepository
├── ApiService (match endpoints)
├── MatchDao
├── Match model
└── fragment_live_matches.xml

Team Management:
├── TeamViewModel
├── TeamRepository
├── ApiService (team endpoints)
├── TeamDao
├── Team model
└── fragment_teams.xml

Authentication:
├── AuthViewModel
├── UserRepository
├── ApiService (auth endpoints)
├── UserDao
├── User model
├── LoginActivity
└── RegisterActivity
```

### By Layer (Vertical Slice)
```
Presentation:
├── Activities/
├── Fragments/
├── Adapters/
└── layouts/

Business Logic:
├── ViewModels/

Data Management:
├── Repository/
├── database/
├── models/
└── network/

Utilities:
├── utils/
└── resources/
```

---

## 🔌 API Endpoints Reference

### Authentication
```
POST   /auth/register          → Register user
POST   /auth/login             → Login user
```

### Teams
```
GET    /teams                  → Get all teams
POST   /teams                  → Create team
GET    /teams/{id}             → Get team details
PUT    /teams/{id}             → Update team
DELETE /teams/{id}             → Delete team
```

### Players
```
GET    /teams/{teamId}/players → Get team players
POST   /players                → Add player
PUT    /players/{id}           → Update player
DELETE /players/{id}           → Delete player
```

### Matches
```
GET    /matches/live           → Get live matches
GET    /matches/completed      → Get completed matches
POST   /matches                → Create match
GET    /matches/{id}           → Get match details
PUT    /matches/{id}           → Update match
GET    /matches/team/{teamId}  → Get team matches
```

### Statistics
```
GET    /statistics/player/{id}/batting   → Batting stats
GET    /statistics/player/{id}/bowling   → Bowling stats
GET    /matches/{id}/scorecard           → Match scorecard
```

---

## 📱 Fragment Structure

### LiveMatchesFragment
```
Properties:
├── liveMatchesRecyclerView: RecyclerView
├── createMatchButton: FAB
├── matchViewModel: MatchViewModel
├── matchAdapter: MatchAdapter

Lifecycle:
├── onCreateView() → Inflate layout
├── onViewCreated() → Setup RecyclerView & ViewModel
└── observeViewModel() → Watch for data changes

User Actions:
├── Click match → Navigate to match detail
└── Click FAB → Create new match
```

### TeamsFragment
```
Properties:
├── teamsRecyclerView: RecyclerView
├── createTeamButton: FAB
├── teamViewModel: TeamViewModel
├── teamAdapter: TeamAdapter

Lifecycle:
├── onCreateView() → Inflate layout
├── onViewCreated() → Setup RecyclerView & ViewModel
└── observeViewModel() → Watch for data changes

User Actions:
├── Click team → Navigate to team detail
├── Click edit → Edit team
├── Click delete → Delete team
└── Click FAB → Create new team
```

### MyMatchesFragment
```
Properties:
├── matchesRecyclerView: RecyclerView
├── filterButton: Button (All)
├── filterByTeamButton: Button (My Matches)
├── matchViewModel: MatchViewModel
├── matchAdapter: MatchAdapter

Lifecycle:
├── onCreateView() → Inflate layout
├── onViewCreated() → Setup RecyclerView & ViewModel
└── observeViewModel() → Watch for data changes

User Actions:
├── Click filter button → Show all matches
├── Click team filter button → Show my matches
├── Click match → Navigate to scorecard
└── Scroll to load more
```

### StatisticsFragment
```
Properties:
├── statisticsRecyclerView: RecyclerView
├── battingStatsButton: Button
├── bowlingStatsButton: Button
├── playerViewModel: PlayerViewModel
├── playerAdapter: PlayerAdapter

Lifecycle:
├── onCreateView() → Inflate layout
├── onViewCreated() → Setup RecyclerView & ViewModel
└── observeViewModel() → Watch for stats

User Actions:
├── Click batting stats → Show batting statistics
├── Click bowling stats → Show bowling statistics
└── Click player → Show detailed stats
```

### TournamentsFragment
```
Properties:
├── tournamentsRecyclerView: RecyclerView
├── createTournamentButton: FAB
├── tournamentViewModel: TournamentViewModel
├── tournamentAdapter: TournamentAdapter

Lifecycle:
├── onCreateView() → Inflate layout
├── onViewCreated() → Setup RecyclerView & ViewModel
└── observeViewModel() → Watch for tournaments

User Actions:
├── Click tournament → View tournament details
├── Click brackets → View tournament bracket
└── Click FAB → Create new tournament
```

---

## 🎨 Layout File Reference

### Fragment Layouts
| Fragment | Layout | Key Components |
|----------|--------|-----------------|
| LiveMatches | fragment_live_matches.xml | RecyclerView, FAB, ProgressBar |
| Teams | fragment_teams.xml | RecyclerView, FAB |
| MyMatches | fragment_my_matches.xml | Filter buttons, RecyclerView |
| Statistics | fragment_statistics.xml | Tab buttons, RecyclerView |
| Tournaments | fragment_tournaments.xml | RecyclerView, FAB |

### Item Layouts
| Item | Layout | Displays |
|------|--------|----------|
| Match | item_match_compact.xml | Title, score, progress, actions |
| Team | item_team_compact.xml | Name, player count, edit/delete |
| Player | item_player_compact.xml | Name, role, stats, delete |

### Activity Layouts
| Activity | Layout | Structure |
|----------|--------|-----------|
| MainActivity | activity_main.xml | AppBar, Toolbar, Tabs, ViewPager |
| Login | activity_login.xml | Form, buttons, register link |
| Register | activity_register.xml | Form, buttons |
| CreateTeam | activity_create_team.xml | Team form, player list |

---

## 🔒 Data Security Model

```
User Input
    ↓
Validation (ValidationUtils)
    ↓
Encryption (SessionManager)
    ↓
Local Storage (EncryptedSharedPreferences)
or
Database (Room with TypeAffinity)
    ↓
API Call (HTTPS via OkHttp)
    ↓
Server Validation
```

---

## ⚙️ Configuration Points

### Build Time
- `build.gradle` - Dependencies & SDK versions
- `AndroidManifest.xml` - Permissions, activities, services
- `proguard-rules.pro` - Obfuscation rules

### Runtime
- `RetrofitClient.BASE_URL` - API endpoint
- `SessionManager.ENCRYPTION_KEY` - Session encryption
- `CricketScorerDatabase.VERSION` - Database version

### Theme
- `values/colors.xml` - Color scheme
- `values/dimens.xml` - Sizing
- `values/strings.xml` - Text resources
- `values/styles.xml` - Theme styles

---

## 🧪 Testing Reference

### Unit Tests
```
Models/
├── UserTest
├── TeamTest
└── MatchTest

Utils/
├── ValidationUtilsTest
├── ScoringUtilsTest
└── DateTimeUtilsTest

Repository/
├── UserRepositoryTest
├── TeamRepositoryTest
└── MatchRepositoryTest
```

### Integration Tests
```
Database/
├── UserDaoTest
├── TeamDaoTest
└── MatchDaoTest

Network/
├── ApiServiceTest
└── RetrofitClientTest
```

### UI Tests
```
Fragments/
├── LiveMatchesFragmentTest
├── TeamsFragmentTest
└── MyMatchesFragmentTest

Activities/
├── MainActivityTest
└── LoginActivityTest
```

---

## 📚 Key Classes Quick Reference

| Class | Purpose | Key Methods |
|-------|---------|-------------|
| MainActivity | Main app shell | setupViewPager(), handleLogout() |
| ViewPagerAdapter | Fragment navigation | createFragment(), getItemCount() |
| UserRepository | Auth management | loginUser(), registerUser() |
| TeamRepository | Team operations | fetchTeams(), createTeam() |
| MatchRepository | Match operations | fetchLiveMatches(), createMatch() |
| MatchViewModel | Match business logic | getLiveMatches(), loadMatches() |
| ApiService | REST interface | getAllTeams(), loginUser() |
| RetrofitClient | HTTP setup | getRetrofitClient(), getApiService() |
| SessionManager | Session handling | saveToken(), getToken(), logout() |
| NetworkErrorHandler | Error handling | handleApiError(), handleNetworkError() |

---

## 🚀 Dependency Graph

```
app/
├── presentation/
│   ├── Activities → ViewModels → Repositories → Network/Database
│   ├── Fragments → ViewModels → Repositories → Network/Database
│   └── Adapters → Models
├── network/
│   ├── ApiService → Retrofit
│   └── RetrofitClient → OkHttp + Gson
├── database/
│   ├── CricketScorerDatabase → Room
│   └── DAOs → Entities
└── utils/
    └── Helpers (no dependencies)
```

---

## 📋 Common Tasks - Where to Find Code

| Task | Files to Modify |
|------|-----------------|
| Add API endpoint | ApiService.java |
| Create new screen | Create Fragment + Layout + ViewModel |
| Add API error type | NetworkErrorHandler.java |
| Modify database | Entities + DAOs |
| Change UI colors | colors.xml |
| Add new permission | AndroidManifest.xml |
| Update API URL | RetrofitClient.java |
| Add validation | ValidationUtils.java |
| Store session data | SessionManager.java |
| Handle navigation | MainActivity.java |

---

**End of Component Reference Guide**
