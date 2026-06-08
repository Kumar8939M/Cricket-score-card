# Quick Reference: Backend-Frontend Integration

## 🚀 Quick Start for New Features

### Adding a New Fragment with Full Integration

**Step 1: Create ViewModel**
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

    public LiveData<List<YourData>> getData() { return data; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void loadData() {
        isLoading.setValue(true);
        repository.fetchData();
        isLoading.setValue(false);
    }
}
```

**Step 2: Create/Update Fragment**
```java
public class YourFragment extends Fragment implements YourAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView emptyView;
    private YourAdapter adapter;
    private YourViewModel viewModel;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initializeViews(view);
        viewModel = new ViewModelProvider(this).get(YourViewModel.class);
        setupRecyclerView();
        observeViewModel();
        viewModel.loadData();
    }

    private void observeViewModel() {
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

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
```

---

## 📱 Fragment Components Checklist

- [ ] RecyclerView (display data)
- [ ] ProgressBar (show loading)
- [ ] TextView (show empty state)
- [ ] FloatingActionButton (if needed for actions)
- [ ] ViewModel initialization
- [ ] Three-stream observation
- [ ] Adapter with callback interface

---

## 🏗️ Repository Methods Required

```java
// Data Fetching
public void fetchData() { /* API + DB */ }

// CRUD Operations
public void addItem(Item item) { /* API + DB */ }
public void updateItem(Item item) { /* DB */ }
public void deleteItem(int itemId) { /* DB */ }

// LiveData Exposure
public LiveData<List<Item>> getData() { return data; }
public LiveData<String> getErrorMessage() { return errorMessage; }
```

---

## 🎨 Layout XML Structure

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ProgressBar
        android:id="@+id/progressBar"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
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
        android:text="No items to display"
        android:visibility="gone" />

</FrameLayout>
```

---

## 🔧 Common Operations

### Load Data
```java
viewModel.loadData();  // In onViewCreated
```

### Refresh Data
```java
swipeRefreshLayout.setOnRefreshListener(() -> {
    viewModel.loadData();
});
```

### Delete Item
```java
viewModel.deleteItem(item.id);
```

### Add Item
```java
Item newItem = new Item(...);
viewModel.addItem(newItem);
```

---

## 📊 State Transitions

```
Initial → loadData() → isLoading=true → ProgressBar shown
       → API/DB returns data → isLoading=false
       → Check if empty
         ├→ empty → EmptyView
         └→ with data → RecyclerView
```

---

## 🐛 Debugging Quick Tips

```java
// Check ViewModel creation
Log.d("DEBUG", "ViewModel: " + viewModel.getClass().getSimpleName());

// Check data loading
viewModel.getData().observe(..., data -> {
    Log.d("DEBUG", "Data size: " + (data != null ? data.size() : "null"));
});

// Check loading state
viewModel.getIsLoading().observe(..., loading -> {
    Log.d("DEBUG", "Loading: " + loading);
});

// Check errors
viewModel.getErrorMessage().observe(..., error -> {
    Log.e("ERROR", error);
});
```

---

## 💾 DB Integration Points

```java
// Read
List<Item> items = database.itemDao().getAllItems();

// Write
database.itemDao().insertItem(item);
database.itemDao().updateItem(item);
database.itemDao().deleteItem(item);
```

---

## 🌐 API Integration Points

```java
apiService.getItems().enqueue(new Callback<ApiResponse<List<Item>>>() {
    @Override
    public void onResponse(Call<ApiResponse<List<Item>>> call,
                          Response<ApiResponse<List<Item>>> response) {
        if (response.isSuccessful() && response.body() != null) {
            List<Item> items = response.body().data;
            data.setValue(items);  // Update LiveData
        }
    }

    @Override
    public void onFailure(Call<ApiResponse<List<Item>>> call, Throwable t) {
        errorMessage.setValue("Failed: " + t.getMessage());
    }
});
```

---

## 🎯 Integration Workflow

1. ✅ Create ViewModel (extends AndroidViewModel)
2. ✅ Create/Update Fragment (extends Fragment)
3. ✅ Create/Update Repository (with getInstance())
4. ✅ Update Adapter Interface (add callbacks)
5. ✅ Implement Fragment callbacks
6. ✅ Observe three LiveData streams
7. ✅ Test all states (loading, empty, error, success)

---

## 📋 Files to Modify for New Feature

| Component | Path | Action |
|-----------|------|--------|
| ViewModel | `viewmodels/XxxViewModel.java` | Create/Update |
| Fragment | `ui/fragments/XxxFragment.java` | Create/Update |
| Repository | `repository/XxxRepository.java` | Create/Update |
| Adapter | `adapters/XxxAdapter.java` | Update interface |
| Layout | `res/layout/fragment_xxx.xml` | Create/Update |

---

## ⚡ Common Issues

| Issue | Solution |
|-------|----------|
| Data not showing | Check `getViewLifecycleOwner()`, `adapter.setData()`, `loadData()` |
| Progress bar stuck | Check `isLoading.setValue(false)` in repository |
| Empty state not shown | Check `data.isEmpty()` condition |
| Errors not displayed | Check error observer exists and `errorMessage.setValue()` called |
| Memory leaks | Use `getViewLifecycleOwner()`, not `this` |

---

**Quick Reference Version**: 1.0  
**Updated**: Current Session  
**Status**: Ready to Use
