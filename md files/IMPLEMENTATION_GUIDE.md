# Cricket Scorer - Implementation Notes & API Reference

## Quick Reference Guide

### Key Classes and Their Responsibilities

#### Models (com.cricket.scorer.models)
| Class | Purpose |
|-------|---------|
| User | User account and authentication info |
| Team | Team information and statistics |
| Player | Player details and career stats |
| Match | Match information and metadata |
| Inning | Inning-specific data per team |
| Ball | Individual ball outcome |
| BattingScorecard | Batting stats per player per inning |
| BowlingScorecard | Bowling stats per player per inning |
| Tournament | Tournament information |
| TournamentTeam | Team participation in tournament |

#### Database (com.cricket.scorer.database)
- **CricketScorerDatabase**: Main database class with all DAOs
- **XxxDao**: Data access objects for each entity
- All DAOs implement CRUD operations + custom queries

#### ViewModels (com.cricket.scorer.viewmodels)
| ViewModel | Manages |
|-----------|---------|
| AuthViewModel | User authentication and sessions |
| TeamViewModel | Team operations |
| MatchViewModel | Match operations |
| PlayerViewModel | Player operations |
| StatisticsViewModel | Statistics and scorecards |

#### Activities (com.cricket.scorer.ui.activities)
- **LoginActivity**: User login screen
- **RegisterActivity**: User registration
- **MainActivity**: Home screen with tabs
- **CreateTeamActivity**: Team creation

#### Utilities (com.cricket.scorer.utils)
- **ValidationUtils**: Input validation methods
- **ScoringUtils**: Cricket-specific calculations
- **DateTimeUtils**: Date/time formatting
- **SessionManager**: Session management

### Database Access Pattern

```java
// Get database instance
CricketScorerDatabase db = CricketScorerDatabase.getDatabase(context);

// Access DAOs
UserDao userDao = db.userDao();
TeamDao teamDao = db.teamDao();

// Perform operations
User user = userDao.getUserById(1);
List<Team> teams = teamDao.getAllTeams();
```

### ViewModel Usage Pattern

```java
// In Activity/Fragment
TeamViewModel viewModel = new ViewModelProvider(this).get(TeamViewModel.class);

// Observe data
viewModel.getTeams().observe(this, teams -> {
    // Update UI with teams
});

// Perform operations
viewModel.createTeam(team);
```

### Scoring Calculations

```java
// Strike Rate
double strikeRate = ScoringUtils.calculateStrikeRate(75, 50); // 150

// Economy Rate
double economy = ScoringUtils.calculateEconomyRate(35, 36); // 5.83

// Batting Average
double average = ScoringUtils.calculateBattingAverage(500, 20); // 25

// Bowling Average
double bowlAvg = ScoringUtils.calculateBowlingAverage(210, 15); // 14

// Current Run Rate
double crr = ScoringUtils.calculateCurrentRunRate(42, 30); // 8.4

// Format Overs
String overs = ScoringUtils.formatOvers(37); // "6.1"
```

## Implementation Examples

### Add a Player to Team

```java
public void addPlayerToTeam(int teamId, String name, String role, int jersey) {
    Player player = new Player(teamId, name, role, jersey, "Right-hand bat");
    
    PlayerViewModel viewModel = new ViewModelProvider(activity).get(PlayerViewModel.class);
    viewModel.addPlayer(player);
    
    viewModel.getCurrentPlayer().observe(activity, newPlayer -> {
        Toast.makeText(activity, "Player added!", Toast.LENGTH_SHORT).show();
    });
}
```

### Create a New Match

```java
public void createNewMatch(int team1Id, int team2Id, String type) {
    Match match = new Match(team1Id, team2Id, "Team 1", "Team 2", type);
    match.location = "Stadium Name";
    match.groundName = "Ground";
    match.matchDate = System.currentTimeMillis();
    
    MatchViewModel viewModel = new ViewModelProvider(activity).get(MatchViewModel.class);
    viewModel.createMatch(match);
    
    viewModel.getCurrentMatch().observe(activity, createdMatch -> {
        // Navigate to match details
    });
}
```

### Get Player Statistics

```java
public void displayPlayerStats(int playerId) {
    StatisticsViewModel viewModel = new ViewModelProvider(activity)
        .get(StatisticsViewModel.class);
    
    viewModel.getPlayerBattingStats(playerId);
    viewModel.getBattingStats().observe(activity, stats -> {
        // Display batting statistics
    });
    
    viewModel.getPlayerBowlingStats(playerId);
    viewModel.getBowlingStats().observe(activity, stats -> {
        // Display bowling statistics
    });
}
```

## Database Query Examples

### Find All Teams with Most Wins

```sql
SELECT * FROM teams ORDER BY wins DESC LIMIT 10;
```

```java
List<Team> topTeams = teamDao.getAllTeams(); // Then sort in memory
Collections.sort(topTeams, (t1, t2) -> t2.wins - t1.wins);
```

### Get Match Statistics for Team

```java
List<Match> teamMatches = matchDao.getMatchesByTeam(teamId);
for (Match match : teamMatches) {
    List<Inning> innings = inningDao.getInningsByMatch(match.id);
    // Process innings data
}
```

### Player Career Statistics

```java
List<BattingScorecard> battingStats = battingScorecardDao.getPlayerBattingStats(playerId);
List<BowlingScorecard> bowlingStats = bowlingScorecardDao.getPlayerBowlingStats(playerId);

// Calculate totals
int totalRuns = 0;
int totalWickets = 0;
for (BattingScorecard stat : battingStats) {
    totalRuns += stat.runs;
}
```

## Validation Examples

```java
// Email validation
if (ValidationUtils.isValidEmail(email)) {
    // Proceed with registration
}

// Phone validation
if (ValidationUtils.isValidPhone(phone)) {
    // Phone is valid
}

// Jersey number validation
if (ValidationUtils.isValidJerseyNumber(number)) {
    // Number is valid (0-99)
}

// Name validation
if (ValidationUtils.isValidName(name)) {
    // Name is valid
}
```

## Session Management Examples

```java
// Create session after login
SessionManager sessionManager = new SessionManager(context);
sessionManager.createSession(userId, email, name, isAdmin);

// Check if logged in
if (sessionManager.isLoggedIn()) {
    // User is logged in
}

// Get current user info
int userId = sessionManager.getUserId();
String email = sessionManager.getUserEmail();
boolean isAdmin = sessionManager.isAdmin();

// Logout
sessionManager.logout();
```

## Fragment Navigation Setup (To be implemented)

```java
// In MainActivity
class PagerAdapter extends FragmentStateAdapter {
    private final List<Fragment> fragments = new ArrayList<>();
    
    public PagerAdapter(FragmentActivity fa) {
        super(fa);
        fragments.add(new LiveMatchesFragment());
        fragments.add(new TeamsFragment());
        fragments.add(new MyMatchesFragment());
        fragments.add(new StatisticsFragment());
        fragments.add(new TournamentsFragment());
    }
    
    @Override
    public Fragment createFragment(int position) {
        return fragments.get(position);
    }
    
    @Override
    public int getItemCount() {
        return fragments.size();
    }
}

// In onCreate
viewPager.setAdapter(new PagerAdapter(this));
new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
    tab.setText(getTabTitle(position));
}).attach();
```

## Live Scoring Data Flow

```
1. Record Ball
   ↓
2. Update Ball entity
   ↓
3. Calculate Inning stats (runs, overs, etc)
   ↓
4. Update BattingScorecard for batsman
   ↓
5. Update BowlingScorecard for bowler
   ↓
6. Post LiveData updates
   ↓
7. UI refreshes with new data
```

## Error Handling Pattern

```java
// In Activity/Fragment
viewModel.getErrorMessage().observe(this, errorMsg -> {
    if (errorMsg != null && !errorMsg.isEmpty()) {
        Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
        // Handle specific errors
        if (errorMsg.contains("Email already")) {
            // Show email taken message
        }
    }
});
```

## Performance Optimization Tips

1. **Database Queries**: Use specific queries instead of fetching all data
2. **LiveData**: Observe only needed data
3. **Background Threads**: All DB operations use threads
4. **Image Loading**: Use Glide for efficient image loading
5. **RecyclerView**: Use efficient adapters with ViewHolder pattern

## Debugging Tips

### Check Database Content
```java
// Get database path
File dbPath = context.getDatabasePath("cricket_scorer_database");
// Use Android Device Monitor to inspect SQLite database
```

### Monitor LiveData
```java
// Check if observer is active
viewModel.getTeams().observe(this, teams -> {
    Log.d("TeamViewModel", "Teams updated: " + teams.size());
});
```

### Thread Safety
```java
// All database operations run on background threads
// Use postValue() not setValue() from background threads
liveData.postValue(value);
```

## Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| Database locked | Ensure all queries complete before closing DB |
| LiveData not updating | Use correct method postValue() vs setValue() |
| Memory leak in Activity | Unsubscribe observers in onDestroy() |
| Null pointer on views | Check if Activity is still alive |
| Permission denied | Add to AndroidManifest.xml |

## Resources & References

- [Room Database Documentation](https://developer.android.com/training/data-storage/room)
- [ViewModel Documentation](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [LiveData Documentation](https://developer.android.com/topic/libraries/architecture/livedata)
- [Material Design 3](https://material.io/design)
- [Android Security Best Practices](https://developer.android.com/topic/security)

---

**Document Version**: 1.0
**Last Updated**: March 2026
