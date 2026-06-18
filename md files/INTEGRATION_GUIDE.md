# Cricket Scorer - Integration Guide

## Overview
This guide explains how to integrate the UI layer with the backend API and database.

---

## 1. Fragment to Repository Integration

### Example: LiveMatchesFragment with MatchRepository

```java
public class LiveMatchesFragment extends Fragment {
    private MatchViewModel matchViewModel;
    private MatchAdapter matchAdapter;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView emptyView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_live_matches, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize views
        recyclerView = view.findViewById(R.id.liveMatchesRecyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        emptyView = view.findViewById(R.id.emptyView);
        
        // Setup adapter
        matchAdapter = new MatchAdapter(getContext(), new ArrayList<>());
        recyclerView.setAdapter(matchAdapter);
        
        // Get ViewModel
        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        
        // Observe live matches
        matchViewModel.getLiveMatches().observe(getViewLifecycleOwner(), matches -> {
            if (matches != null && !matches.isEmpty()) {
                matchAdapter.setMatches(matches);
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            } else {
                emptyView.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            }
        });
        
        // Observe loading state
        matchViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
        
        // Load data
        matchViewModel.loadLiveMatches();
    }
}
```

---

## 2. ViewModel to Repository Integration

### Example: MatchViewModel

```java
public class MatchViewModel extends AndroidViewModel {
    private MatchRepository matchRepository;
    private LiveData<List<Match>> liveMatches;
    private LiveData<Boolean> isLoading;
    private LiveData<String> errorMessage;

    public MatchViewModel(Application application) {
        super(application);
        CricketScorerDatabase database = CricketScorerDatabase.getInstance(application);
        matchRepository = MatchRepository.getInstance(database);
        
        this.liveMatches = matchRepository.getLiveMatches();
        this.isLoading = matchRepository.getIsLoading();
        this.errorMessage = matchRepository.getErrorMessage();
    }

    public void loadLiveMatches() {
        matchRepository.fetchLiveMatches();
    }

    public void createMatch(Match match) {
        matchRepository.createMatch(match);
    }

    public LiveData<List<Match>> getLiveMatches() {
        return liveMatches;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
}
```

---

## 3. Backend API Integration Checklist

### Authentication Flow
```
User Login (LoginActivity)
    ↓
UserRepository.loginUser()
    ↓
ApiService.loginUser() [Retrofit REST call]
    ↓
LocalDB + JWT Token Storage
    ↓
MainActivity [Navigation]
```

### Implementation:
1. **Add interceptor for token injection**
   ```java
   // In RetrofitClient.java
   OkHttpClient client = new OkHttpClient.Builder()
       .addInterceptor(new AuthInterceptor(sessionManager))
       .build();
   ```

2. **Create AuthInterceptor**
   ```java
   public class AuthInterceptor implements Interceptor {
       // Adds JWT token to all API requests
   }
   ```

3. **Handle token expiration**
   ```java
   // In NetworkErrorHandler
   if (code == 401) {
       // Refresh token or logout
   }
   ```

---

## 4. Data Flow Examples

### Creating a New Team
```
CreateTeamActivity
    ↓
TeamViewModel.createTeam()
    ↓
TeamRepository.createTeam()
    ↓
ApiService.createTeam() [API POST]
    ↓
Success: Save to local DB + update LiveData
Error: Display error message
```

### Fetching Teams
```
TeamsFragment.onViewCreated()
    ↓
TeamViewModel.loadTeams()
    ↓
TeamRepository.fetchTeams()
    ↓
1. Load from local DB (instant UI)
2. Sync from API (background)
    ↓
Update LiveData → RecyclerView
```

---

## 5. Implementing New Features

### Step 1: Add API Endpoint (ApiService.java)
```java
@GET("feature/path")
Call<ApiResponse<List<T>>> getFeatureData();
```

### Step 2: Create Repository
```java
public class FeatureRepository {
    public void fetchData() {
        apiService.getFeatureData().enqueue(new Callback<...>() {
            // Handle response
        });
    }
}
```

### Step 3: Create ViewModel
```java
public class FeatureViewModel extends AndroidViewModel {
    private FeatureRepository repository;
    
    public void loadData() {
        repository.fetchData();
    }
}
```

### Step 4: Create Fragment/Activity
```java
public class FeatureFragment extends Fragment {
    private FeatureViewModel viewModel;
    
    public void onViewCreated() {
        viewModel.getData().observe(this, data -> {
            // Update UI
        });
    }
}
```

---

## 6. Error Handling Pattern

### In Repository:
```java
@Override
public void onFailure(Call<ApiResponse<T>> call, Throwable t) {
    isLoading.setValue(false);
    errorMessage.setValue(NetworkErrorHandler.getErrorMessage(t));
}
```

### In Fragment:
```java
viewModel.getErrorMessage().observe(this, error -> {
    if (error != null) {
        Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
    }
});
```

---

## 7. Testing the Integration

### Local Backend (Mock Server)
```bash
# Use MockWebServer for testing
// In test/java
@Rule
public MockWebServerRule mockWebServer = new MockWebServerRule();

@Test
public void testFetchTeams() {
    // Mock response
    // Assert repository behavior
}
```

### API Testing
1. Use Postman to test endpoints
2. Verify request/response formats
3. Check error responses
4. Test authentication flow

---

## 8. Performance Optimization

### Pagination (for large lists)
```java
@GET("teams?page={page}&limit={limit}")
Call<ApiResponse<List<Team>>> getTeams(
    @Query("page") int page,
    @Query("limit") int limit
);
```

### Caching Strategy
```java
// In Repository
if (isDataFresh()) {
    return localData;
} else {
    fetchFromAPI();
}
```

---

## 9. Debugging Tips

### Enable Retrofit Logging
```java
// In RetrofitClient.java
HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
logging.setLevel(HttpLoggingInterceptor.Level.BODY);
```

### Monitor LiveData
```java
// In Fragment
viewModel.getData().observe(this, data -> {
    Log.d("DebugTag", "Data: " + data);
});
```

---

## 10. Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| 401 Unauthorized | Refresh token or login again |
| Connection timeout | Check API URL, network connectivity |
| Null pointer in observer | Check LiveData initialization |
| RecyclerView not updating | Ensure adapter.setData() is called |
| Fragment crashes on orientation | Use ViewModels (already done) |

---

## Next: Backend Server Implementation

To fully enable the app, you need:
1. Node.js/Express or Spring Boot backend
2. PostgreSQL/MongoDB database
3. JWT authentication
4. RESTful API endpoints matching ApiService.java
5. CORS configuration

---

**Status: Ready for Backend Integration**
