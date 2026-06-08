# Fragment Integration Pattern Reference

## Standard Three-Stream Observation Pattern

This is the pattern used in all fragments for backend-frontend integration:

### Step 1: Initialize ViewModel and Setup
```java
@Override
public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    
    initializeViews(view);
    viewModel = new ViewModelProvider(this).get(YourViewModel.class);
    setupRecyclerView();
    observeViewModel();
    
    viewModel.loadData();  // Trigger initial data load
}
```

### Step 2: Initialize UI Views
```java
private void initializeViews(View view) {
    recyclerView = view.findViewById(R.id.recyclerView);
    progressBar = view.findViewById(R.id.progressBar);
    emptyView = view.findViewById(R.id.emptyView);
}
```

### Step 3: Setup RecyclerView
```java
private void setupRecyclerView() {
    adapter = new YourAdapter(this);  // Pass this as listener
    recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
    recyclerView.setAdapter(adapter);
}
```

### Step 4: Observe Three LiveData Streams
```java
private void observeViewModel() {
    // Stream 1: Main Data
    viewModel.getData().observe(getViewLifecycleOwner(), data -> {
        if (data != null && !data.isEmpty()) {
            adapter.setData(data);
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
        }
    });
    
    // Stream 2: Loading State
    viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.GONE);
        }
    });
    
    // Stream 3: Error Messages
    viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
        if (error != null && !error.isEmpty()) {
            Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            progressBar.setVisibility(View.GONE);
        }
    });
}
```

### Step 5: Implement Adapter Callbacks
```java
@Override
public void onItemClick(Item item) {
    Toast.makeText(getContext(), "Item: " + item.name, Toast.LENGTH_SHORT).show();
    // TODO: Navigate to details
}

@Override
public void onItemEdit(Item item) {
    Toast.makeText(getContext(), "Edit: " + item.name, Toast.LENGTH_SHORT).show();
    // TODO: Navigate to edit screen
}

@Override
public void onItemDelete(Item item) {
    viewModel.deleteItem(item.id);
    Toast.makeText(getContext(), "Deleted: " + item.name, Toast.LENGTH_SHORT).show();
}
```

## ViewModel Template

```java
public class YourViewModel extends AndroidViewModel {
    private final YourRepository repository;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    private LiveData<List<YourData>> data;
    private LiveData<String> errorMessage;

    public YourViewModel(@NonNull Application application) {
        super(application);
        CricketScorerDatabase database = CricketScorerDatabase.getDatabase(application);
        repository = YourRepository.getInstance(database);
        
        this.data = repository.getData();
        this.errorMessage = repository.getErrorMessage();
    }

    public LiveData<List<YourData>> getData() {
        return data;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void loadData() {
        isLoading.setValue(true);
        repository.fetchData();
        isLoading.setValue(false);
    }

    public void addItem(YourData item) {
        isLoading.setValue(true);
        repository.addItem(item);
        isLoading.setValue(false);
    }

    public void updateItem(YourData item) {
        isLoading.setValue(true);
        repository.updateItem(item);
        isLoading.setValue(false);
    }

    public void deleteItem(int itemId) {
        isLoading.setValue(true);
        repository.deleteItem(itemId);
        isLoading.setValue(false);
    }
}
```

## Repository Template

```java
public class YourRepository {
    private static volatile YourRepository instance;
    private final ApiService apiService;
    private final CricketScorerDatabase database;
    private final MutableLiveData<List<YourData>> data = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private YourRepository(CricketScorerDatabase database) {
        this.database = database;
        this.apiService = RetrofitClient.getApiService();
    }

    public static YourRepository getInstance(CricketScorerDatabase database) {
        if (instance == null) {
            synchronized (YourRepository.class) {
                if (instance == null) {
                    instance = new YourRepository(database);
                }
            }
        }
        return instance;
    }

    public LiveData<List<YourData>> getData() {
        return data;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void fetchData() {
        // Local first
        new Thread(() -> {
            List<YourData> local = database.yourDao().getAllData();
            data.postValue(local);
        }).start();

        // API sync
        apiService.getData().enqueue(new Callback<ApiResponse<List<YourData>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<YourData>>> call, 
                                 Response<ApiResponse<List<YourData>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    List<YourData> items = response.body().data;
                    data.setValue(items);
                    
                    new Thread(() -> {
                        for (YourData item : items) {
                            database.yourDao().insertData(item);
                        }
                    }).start();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<YourData>>> call, Throwable t) {
                errorMessage.setValue("Failed to fetch data: " + t.getMessage());
            }
        });
    }

    public void addItem(YourData item) {
        apiService.addItem(item).enqueue(new Callback<ApiResponse<YourData>>() {
            @Override
            public void onResponse(Call<ApiResponse<YourData>> call, 
                                 Response<ApiResponse<YourData>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    YourData created = response.body().data;
                    new Thread(() -> database.yourDao().insertData(created)).start();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<YourData>> call, Throwable t) {
                errorMessage.setValue("Failed to add item: " + t.getMessage());
            }
        });
    }

    public void updateItem(YourData item) {
        new Thread(() -> {
            database.yourDao().updateData(item);
        }).start();
    }

    public void deleteItem(int itemId) {
        new Thread(() -> {
            YourData item = database.yourDao().getDataById(itemId);
            if (item != null) {
                database.yourDao().deleteData(item);
            }
        }).start();
    }
}
```

## Adapter Interface Template

```java
public interface OnYourItemClickListener {
    void onItemClick(YourData item);
    void onItemEdit(YourData item);
    void onItemDelete(YourData item);
}
```

## Fragment Layout Requirements

Your fragment layout XML should include:

```xml
<ProgressBar
    android:id="@+id/progressBar"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:visibility="gone" />

<RecyclerView
    android:id="@+id/recyclerView"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:visibility="visible" />

<TextView
    android:id="@+id/emptyView"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:gravity="center"
    android:text="No data available"
    android:visibility="gone" />
```

## Usage Examples

### LiveMatchesFragment
Shows how to implement live data that refreshes:
```java
matchViewModel.loadLiveMatches();  // Call in onViewCreated
// Data auto-updates via LiveData observation
```

### TeamsFragment
Shows how to implement with action buttons:
```java
createTeamButton.setOnClickListener(v -> {
    // Navigate to create team
});

// Delete handled in adapter callback
teamViewModel.deleteTeam(team.id);
```

### StatisticsFragment
Shows how to implement read-only display:
```java
playerViewModel.loadAllPlayers();  // Just display, no edit/delete
// No action buttons, just display statistics
```

## Common Patterns

### Pull-to-Refresh
```java
swipeRefreshLayout.setOnRefreshListener(() -> {
    viewModel.loadData();
});

viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
    swipeRefreshLayout.setRefreshing(isLoading);
});
```

### List Filtering
```java
searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
    @Override
    public boolean onQueryTextSubmit(String query) {
        viewModel.filterData(query);
        return true;
    }
    
    @Override
    public boolean onQueryTextChange(String newText) {
        viewModel.filterData(newText);
        return true;
    }
});
```

### Pagination
```java
recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
    @Override
    public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
        super.onScrolled(recyclerView, dx, dy);
        if (!isLoading && isLastItemVisible) {
            viewModel.loadMore();
        }
    }
});
```

## Debugging Tips

### Check LiveData Updates
```java
viewModel.getData().observe(getViewLifecycleOwner(), data -> {
    Log.d("DEBUG", "Data updated: " + (data != null ? data.size() : "null"));
});
```

### Monitor Loading State
```java
viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
    Log.d("DEBUG", "Loading: " + isLoading);
});
```

### Trace Error Messages
```java
viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
    Log.e("DEBUG", "Error: " + error);
});
```

## Best Practices

✅ Always check for null before using data
✅ Use getViewLifecycleOwner() instead of this for observers
✅ Set initial visibility to gone/hidden in layout XML
✅ Handle empty lists (show empty state)
✅ Always include ProgressBar for loading state
✅ Use Toast for error messages (user-friendly)
✅ Implement all adapter callbacks
✅ Call loadData() in onViewCreated, not onCreate
✅ Use isLoading state to prevent duplicate requests
✅ Handle configuration changes (rotation) properly

## Next Steps

After implementing a fragment:
1. Test data loading (with and without network)
2. Test empty state (delete all items)
3. Test error handling (disable network)
4. Test rotation (screen configuration change)
5. Test lifecycle (pause/resume fragment)
6. Test adapter callbacks (click, edit, delete)
7. Test offline functionality (load from DB)

## Related Files
- View implementation files in `app/src/main/java/com/cricket/scorer/ui/fragments/`
- ViewModel files in `app/src/main/java/com/cricket/scorer/viewmodels/`
- Repository files in `app/src/main/java/com/cricket/scorer/repository/`
- Adapter files in `app/src/main/java/com/cricket/scorer/adapters/`
