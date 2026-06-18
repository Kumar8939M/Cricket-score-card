# 🏏 Cricket Scorer - Android App

**Phase 2 Complete**: Production-ready Android cricket scoring application with UI development and backend REST API integration.

A comprehensive Android cricket scoring application built with Java that manages live cricket match scoring, team management, player statistics, and tournament tracking.

---

## 📚 Quick Documentation Guide

**Start Here:** [SESSION_SUMMARY.md](SESSION_SUMMARY.md) - Overview of Phase 2 completion

**Other Key Docs:**
- [QUICK_REFERENCE.md](QUICK_REFERENCE.md) - Code snippets & quick help
- [INTEGRATION_GUIDE.md](INTEGRATION_GUIDE.md) - Backend integration
- [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) - Architecture & files
- [COMPONENT_REFERENCE.md](COMPONENT_REFERENCE.md) - Component interactions
- [COMPLETION_CHECKLIST.md](COMPLETION_CHECKLIST.md) - Status & progress

## Features

### 1. User Authentication
- Email/Phone registration
- Email/Phone login
- Social login integration (Google, Facebook)
- Secure session management with encrypted preferences

### 2. Team Management (Admin)
- Create teams with team name, logo, and captain details
- Add players to teams with jersey numbers and playing styles
- Manage team information and player statistics

### 3. Match Management
- Create new matches between two teams
- Select match types (T20, ODI, Test, Custom)
- Set match location, ground name, and date
- Record toss results and batting first preference

### 4. Live Scoring
- Record each ball outcome (0, 1, 2, 3, 4, 6 runs)
- Track extras (wide, no ball, bye, leg bye)
- Record wickets with type (bowled, caught, LBW, run out, stumped)
- Undo/edit last recorded ball
- Real-time score updates

### 5. Statistics & Scorecards
- Batting scorecard with runs, balls faced, fours, sixes, strike rate
- Bowling scorecard with overs, maidens, runs conceded, wickets, economy
- Player statistics (total runs, wickets, batting average, strike rate)
- Current run rate and required run rate calculation

### 6. Tournament Management
- Create tournaments with multiple teams
- Schedule matches
- Maintain points table with wins, losses, and net run rate
- Track tournament status (Upcoming, Ongoing, Completed)

### 7. Data Features
- Offline scoring capability with sync when online
- Match history storage
- Export match scorecards as PDF/reports
- Share live match scores via links and social media

## Project Structure

```
app/
├── src/main/
│   ├── java/com/cricket/scorer/
│   │   ├── models/              # Data models (User, Team, Player, Match, etc.)
│   │   ├── database/            # Room Database DAOs and database class
│   │   ├── viewmodels/          # Android ViewModels for data management
│   │   ├── ui/
│   │   │   ├── activities/      # Activity classes (Login, Main, CreateTeam, etc.)
│   │   │   ├── fragments/       # Fragment classes for TabLayout
│   │   │   └── adapters/        # RecyclerView adapters
│   │   └── utils/               # Utility classes (Validation, Scoring, Session, etc.)
│   └── res/
│       ├── layout/              # XML layout files
│       ├── values/              # Strings, colors, dimensions, styles
│       ├── drawable/            # App icons and drawables
│       └── menu/                # Menu resources
└── AndroidManifest.xml
```

## Technology Stack

### Core Android
- AndroidX
- ViewModel & LiveData
- Fragment & ViewPager2
- Material Design 3

### Database
- Room (SQLite ORM)
- Encrypted SharedPreferences for session management

### Networking
- Retrofit 2 (for future API integration)
- OkHttp 3

### Additional Libraries
- Glide (Image loading)
- Firebase Auth (Optional - for social login)
- Gson (JSON serialization)

## Models

### Main Entities
1. **User** - User information, authentication, and profile
2. **Team** - Team details, captain, and statistics
3. **Player** - Player information, role, and statistics
4. **Match** - Match details, teams, type, and status
5. **Inning** - Inning information per team
6. **Ball** - Individual ball records
7. **BattingScorecard** - Batting statistics per player
8. **BowlingScorecard** - Bowling statistics per player
9. **Tournament** - Tournament information and details
10. **TournamentTeam** - Team participation in tournament with points

## Installation & Setup

### Prerequisites
- Android Studio (Latest)
- JDK 11 or higher
- Minimum SDK: 24
- Target SDK: 34

### Build Instructions
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build the project
5. Run on emulator or device

## API Integration Points

The app is structured to support future API integration:
- User authentication endpoints
- Match data synchronization
- Real-time scoring updates
- Tournament management APIs

## Database Schema

The Room database includes 10 tables:
- users
- teams
- players
- matches
- innings
- balls
- batting_scorecards
- bowling_scorecards
- tournaments
- tournament_teams

## Key Utilities

### ValidationUtils
- Email validation
- Phone number validation
- Password validation
- Name validation

### ScoringUtils
- Strike rate calculation
- Economy rate calculation
- Batting average calculation
- Bowling average calculation
- Over formatting (balls to overs.balls)
- Current and required run rate calculation

### DateTimeUtils
- Date formatting
- Time formatting
- Relative time display

### SessionManager
- Secure session management
- Login session tracking
- User state persistence

## Permissions Required
- INTERNET
- ACCESS_NETWORK_STATE
- WRITE_EXTERNAL_STORAGE
- READ_EXTERNAL_STORAGE
- CAMERA (for future photo capture)

## Future Enhancements
- Real-time sync with backend server
- Push notifications for match updates
- Live match streaming integration
- Advanced analytics and reports
- Offline data sync when online
- PDF export functionality
- Social media sharing
- Player ratings and rankings
- Match predictions and statistics

## Building APK

### Debug APK
```bash
./gradlew assembleDebug
```

### Release APK
```bash
./gradlew assembleRelease
```

## Testing
- Unit tests for utilities
- Integration tests for database operations
- UI tests for activities and fragments

## License
Proprietary - Cricket Scorer

## Author
Cricket Scorer Development Team
