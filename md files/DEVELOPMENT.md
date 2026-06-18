# Cricket Scorer - Android App Development Guide

## Quick Start

### Prerequisites
1. Android Studio installed (Latest version)
2. JDK 11 or higher
3. Android SDK (API level 24-34)
4. Git for version control

### Initial Setup
1. Open Android Studio
2. File → Open → Select the Cricket project folder
3. Wait for Gradle sync to complete
4. Build the project: Build → Make Project

## Project Structure Overview

- **models/**: Data classes representing entities
- **database/**: Room DAOs and database definitions
- **viewmodels/**: ViewModel classes for MVVM architecture
- **ui/activities/**: Activity classes for screens
- **ui/fragments/**: Fragment classes (to be implemented)
- **adapters/**: RecyclerView adapters for lists
- **utils/**: Utility classes for validation and calculations

## Implementation Checklist

### Phase 1: Authentication
- [x] User model and database
- [x] Login Activity
- [x] Register Activity
- [x] AuthViewModel
- [x] Session Manager
- [ ] Social login integration (Google, Facebook)
- [ ] Password encryption

### Phase 2: Team Management
- [x] Team model and database
- [x] Player model and database
- [x] CreateTeamActivity
- [x] TeamViewModel
- [x] TeamAdapter
- [x] PlayerAdapter
- [ ] EditTeamActivity
- [ ] AddPlayerActivity
- [ ] Team details Fragment

### Phase 3: Match Management
- [x] Match model and database
- [x] Inning model and database
- [ ] CreateMatchActivity
- [ ] Match details Fragment
- [ ] Toss selection screen

### Phase 4: Live Scoring
- [x] Ball model and database
- [ ] LiveScoringActivity
- [ ] BallInputDialog
- [ ] Over management
- [ ] Undo functionality
- [ ] Real-time updates

### Phase 5: Statistics & Scorecards
- [x] BattingScorecard model and database
- [x] BowlingScorecard model and database
- [ ] BattingScorecardFragment
- [ ] BowlingScorecardFragment
- [ ] PlayerStatsFragment
- [ ] Statistics calculation

### Phase 6: Tournament Management
- [x] Tournament model and database
- [x] TournamentTeam model and database
- [ ] CreateTournamentActivity
- [ ] TournamentDetailsFragment
- [ ] PointsTableFragment
- [ ] MatchScheduleFragment

### Phase 7: Advanced Features
- [ ] Offline data sync
- [ ] PDF export
- [ ] Social media sharing
- [ ] Push notifications
- [ ] Analytics and reports

## Database Schema

Room Database includes:
1. **users** - User authentication and profile
2. **teams** - Team information
3. **players** - Player details
4. **matches** - Match information
5. **innings** - Inning records per team
6. **balls** - Individual ball records
7. **batting_scorecards** - Batting statistics
8. **bowling_scorecards** - Bowling statistics
9. **tournaments** - Tournament information
10. **tournament_teams** - Team participation in tournaments

## Key Classes

### Models
- User, Team, Player, Match, Inning, Ball
- BattingScorecard, BowlingScorecard
- Tournament, TournamentTeam

### ViewModels
- AuthViewModel
- TeamViewModel
- MatchViewModel

### Activities
- LoginActivity
- RegisterActivity
- MainActivity
- CreateTeamActivity

### Utils
- ValidationUtils
- ScoringUtils
- DateTimeUtils
- SessionManager

## Dependencies

Core dependencies are configured in app/build.gradle:
- androidx.appcompat
- androidx.room
- androidx.lifecycle
- com.google.android.material
- retrofit2 (for API calls)
- firebase (for social login)

## Build Commands

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Clean build
./gradlew clean build

# Run tests
./gradlew test
```

## Next Steps

1. Implement remaining Fragments for navigation
2. Create live scoring interface
3. Add statistics calculation
4. Integrate Firebase for backend
5. Implement offline sync
6. Add PDF export functionality
7. Set up CI/CD pipeline

## Testing

Create tests for:
- Validation utilities
- Scoring calculations
- Database operations
- Authentication flow

## Version Control

- Use meaningful commit messages
- Create branches for features
- Follow Android naming conventions
- Document major changes

## Resources

- Android Documentation: https://developer.android.com
- Room Database: https://developer.android.com/training/data-storage/room
- Material Design: https://material.io/design
- Lifecycle: https://developer.android.com/topic/libraries/architecture/lifecycle
