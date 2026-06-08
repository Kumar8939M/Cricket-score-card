# Cricket Scorer - Quick Reference Card

## 🚀 Quick Start

### Setting up the project
```bash
# Clone repository
git clone <repo-url>

# Build project
./gradlew build

# Run app
./gradlew installDebug
```

---

## 🗂️ Key File Locations

| What | Where |
|------|-------|
| Activities | `app/src/main/java/ui/activities/` |
| Fragments | `app/src/main/java/ui/fragments/` |
| ViewModels | `app/src/main/java/ui/viewmodels/` |
| Repositories | `app/src/main/java/repository/` |
| API Service | `app/src/main/java/network/ApiService.java` |
| Database | `app/src/main/java/database/` |
| Models | `app/src/main/java/models/` |
| Layouts | `app/src/main/res/layout/` |
| Values | `app/src/main/res/values/` |

---

## 🔌 API Integration

### Update API Base URL
```java
// In RetrofitClient.java
private static final String BASE_URL = "https://your-api.com/api/";
```

### Add Internet Permission
```xml
<!-- In AndroidManifest.xml -->
<uses-permission android:name="android.permission.INTERNET" />
```

### Enable Debug Logging
```java
// In RetrofitClient.java
HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
logging.setLevel(HttpLoggingInterceptor.Level.BODY);
OkHttpClient client = new OkHttpClient.Builder()
    .addInterceptor(logging)
    .build();
```

---

## 📱 Common UI Components

### RecyclerView Setup
```java
RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
Adapter adapter = new Adapter(context, data);
recyclerView.setAdapter(adapter);
recyclerView.setLayoutManager(new LinearLayoutManager(context));
```

### LiveData Observation
```java
viewModel.getData().observe(getViewLifecycleOwner(), data -> {
    adapter.setData(data);
});
```

### FAB Button
```xml
<com.google.android.material.floatingactionbutton.FloatingActionButton
    android:id="@+id/fab"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:srcCompat="@android:drawable/ic_input_add" />
```

---

## 🗄️ Database Operations

### Query Data
```java
// In DAO
List<Team> teams = database.teamDao().getAllTeams();

// In Repository
new Thread(() -> {
    List<Team> teams = database.teamDao().getAllTeams();
    teamsLiveData.postValue(teams);
}).start();
```

### Insert/Update/Delete
```java
// Insert
database.teamDao().insertTeam(team);

// Update
database.teamDao().updateTeam(team);

// Delete
database.teamDao().deleteTeam(team);
```

---

## 🌐 API Calls

### GET Request
```java
apiService.getTeams().enqueue(new Callback<ApiResponse<List<Team>>>() {
    @Override
    public void onResponse(Call<ApiResponse<List<Team>>> call, 
                          Response<ApiResponse<List<Team>>> response) {
        if (response.isSuccessful() && response.body().success) {
            List<Team> teams = response.body().data;
            // Update UI
        }
    }

    @Override
    public void onFailure(Call<ApiResponse<List<Team>>> call, Throwable t) {
        // Handle error
    }
});
```

### POST Request
```java
Team newTeam = new Team();
newTeam.name = "My Team";
apiService.createTeam(newTeam).enqueue(callback);
```

---

## 🎨 UI Customization

### Change Theme Colors
```xml
<!-- In colors.xml -->
<color name="primary_blue">#2196F3</color>
<color name="primary_dark">#1976D2</color>
<color name="accent">#FF5252</color>
```

### Modify Text Sizes
```xml
<!-- In dimens.xml -->
<dimen name="text_size_title">18sp</dimen>
<dimen name="text_size_subtitle">14sp</dimen>
```

---

## 🐛 Debugging

### Log Messages
```java
Log.d("TAG", "Debug message");
Log.e("TAG", "Error message", exception);
```

### Check ViewPager
```java
viewPager.setCurrentItem(0); // Go to first tab
int current = viewPager.getCurrentItem(); // Get current tab
```

### Debug LiveData
```java
viewModel.getData().observe(this, data -> {
    Log.d("DEBUG", "Data updated: " + data);
});
```

---

## ⚠️ Common Issues

| Problem | Solution |
|---------|----------|
| Fragment not showing | Check ViewPager adapter |
| RecyclerView empty | Verify adapter.setData() called |
| API not responding | Check base URL & internet permission |
| LiveData not updating | Verify postValue() vs setValue() |
| Database error | Check DAO annotations |
| Layout crashes | Verify findViewById() IDs match XML |

---

## 🔒 Security Tips

### Session Management
```java
SessionManager sessionManager = new SessionManager(context);
sessionManager.saveToken(token);
String token = sessionManager.getToken();
sessionManager.logout(); // Clear session
```

### Input Validation
```java
if (ValidationUtils.isEmailValid(email)) {
    // Proceed
}
```

---

## 📊 Navigation Flow

```
LoginActivity
    ↓
MainActivity
    ├── LiveMatchesFragment (ViewPager tab 0)
    ├── TeamsFragment (ViewPager tab 1)
    ├── MyMatchesFragment (ViewPager tab 2)
    ├── StatisticsFragment (ViewPager tab 3)
    └── TournamentsFragment (ViewPager tab 4)
```

---

## 🧪 Testing

### Run Tests
```bash
# Unit tests
./gradlew test

# Android tests
./gradlew connectedAndroidTest
```

### Mock API Response
```java
// In test
mockWebServer.enqueue(new MockResponse()
    .setBody(jsonResponse)
    .setResponseCode(200));
```

---

## 📦 Build & Release

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

### Sign APK
```bash
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 \
    -keystore keystore.jks app-release-unsigned.apk keyalias
```

---

## 📚 Resource Links

- [Android Developer Docs](https://developer.android.com/)
- [Retrofit Documentation](https://square.github.io/retrofit/)
- [Room Database Guide](https://developer.android.com/training/data-storage/room)
- [LiveData & ViewModel](https://developer.android.com/topic/libraries/architecture/livedata)
- [Material Design 3](https://m3.material.io/)

---

## 💡 Best Practices

✅ Always use ViewModels for UI state
✅ Use LiveData for reactive updates
✅ Implement Repository pattern
✅ Handle API errors gracefully
✅ Test on different screen sizes
✅ Follow Java naming conventions
✅ Use ProGuard for release builds
✅ Encrypt sensitive data
✅ Use HTTPS for API calls
✅ Implement proper logging

---

## 🆘 Emergency Contacts/Resources

**Build Issues**
```bash
./gradlew clean build --stacktrace
```

**Gradle Sync Issues**
- File → Sync Now
- Check gradle version
- Clear .gradle cache

**Runtime Crashes**
- Check Logcat
- Look for NullPointerException
- Verify Activity manifesto registration

---

## 📝 Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | Current | Phase 2 complete - UI + Backend integration |
| 0.5 | Previous | Phase 1 - Database + Models |
| 0.1 | Initial | Project setup |

---

**Last Updated**: Current Session
**Next Review**: After backend integration
