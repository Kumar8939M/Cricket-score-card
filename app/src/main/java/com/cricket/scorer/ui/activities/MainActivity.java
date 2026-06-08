package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.cricket.scorer.R;
import com.cricket.scorer.ui.fragments.LiveMatchesFragment;
import com.cricket.scorer.ui.fragments.LiveOnlyFragment;
import com.cricket.scorer.ui.fragments.MyMatchesFragment;
import com.cricket.scorer.ui.fragments.StatisticsFragment;
import com.cricket.scorer.ui.fragments.TeamsFragment;
import com.cricket.scorer.ui.fragments.TournamentsFragment;
import com.cricket.scorer.utils.SessionManager;
import com.cricket.scorer.viewmodels.AuthViewModel;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private SessionManager sessionManager;
    private boolean isBackVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        initializeViews();
        updateNavHeader();

        // Handle back press (replaces deprecated onBackPressed)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (isBackVisible) {
                    showHomeFragment();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // Load home fragment by default
        if (savedInstanceState == null) {
            loadFragment(new LiveMatchesFragment());
            navigationView.setCheckedItem(R.id.nav_home);
            setHomeHeaderMode();
        }
    }

    private void initializeViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(this);
        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("");
        toolbar.inflateMenu(R.menu.toolbar_menu);

        MenuItem profileItem = toolbar.getMenu().findItem(R.id.action_profile);
        if (profileItem != null && profileItem.getActionView() != null) {
            profileItem.getActionView().setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            });
        }

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
        toolbar.setNavigationOnClickListener(v -> {
            if (isBackVisible) {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else {
                    showHomeFragment();
                }
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
    }

    private void updateNavHeader() {
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView navUserName = headerView.findViewById(R.id.navUserName);
            TextView navUserEmail = headerView.findViewById(R.id.navUserEmail);

            String userName = sessionManager.getUserName();
            String userEmail = sessionManager.getUserEmail();

            if (navUserName != null && userName != null && !userName.isEmpty()) {
                navUserName.setText(userName);
            }
            if (navUserEmail != null && userEmail != null && !userEmail.isEmpty()) {
                navUserEmail.setText(userEmail);
            }
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            showHomeFragment();
        } else if (id == R.id.nav_live) {
            navigateToFragment(new LiveOnlyFragment(), false);
            navigationView.setCheckedItem(R.id.nav_live);
            setSubPageHeaderMode();
        } else if (id == R.id.nav_teams) {
            navigateToFragment(new TeamsFragment(), false);
            setSubPageHeaderMode();
        } else if (id == R.id.nav_my_matches) {
            navigateToFragment(new MyMatchesFragment(), false);
            setSubPageHeaderMode();
        } else if (id == R.id.nav_statistics) {
            navigateToFragment(new StatisticsFragment(), false);
            setSubPageHeaderMode();
        } else if (id == R.id.nav_tournaments) {
            navigateToFragment(new TournamentsFragment(), false);
            setSubPageHeaderMode();
        } else if (id == R.id.nav_logout) {
            // Sign out from Firebase Auth + clear local session
            AuthViewModel.signOut();
            sessionManager.logout();
            Intent loginIntent = new Intent(MainActivity.this, LoginActivity.class);
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        } else if (id == R.id.nav_settings) {
            Intent settingsIntent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(settingsIntent);
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void loadFragment(Fragment fragment) {
        navigateToFragment(fragment, false);
    }

    public void navigateToFragment(Fragment fragment, boolean addToBackStack) {
        androidx.fragment.app.FragmentTransaction tx = getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right)
                .replace(R.id.contentFrame, fragment);

        if (addToBackStack) tx.addToBackStack(null);
        tx.commit();

        // Show back icon when fragment is on back stack
        setToolbarBackVisible(addToBackStack);
    }

    public void showHomeFragment() {
        navigateToFragment(new LiveMatchesFragment(), false);
        navigationView.setCheckedItem(R.id.nav_home);
        setHomeHeaderMode();
    }

    public void setToolbarBackVisible(boolean visible) {
        isBackVisible = visible;
        if (visible) {
            toolbar.setNavigationIcon(R.drawable.bg_back_button_blue);
        } else {
            toolbar.setNavigationIcon(R.drawable.ic_hamburger);
        }
    }

    private void setProfileVisible(boolean visible) {
        MenuItem profileItem = toolbar.getMenu().findItem(R.id.action_profile);
        if (profileItem != null) {
            profileItem.setVisible(visible);
            View actionView = profileItem.getActionView();
            if (actionView != null) {
                actionView.setVisibility(visible ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void setHomeHeaderMode() {
        setToolbarBackVisible(false);
        setProfileVisible(true);
    }

    private void setSubPageHeaderMode() {
        setToolbarBackVisible(true);
        setProfileVisible(false);
    }

    public void openDrawer() {
        drawerLayout.openDrawer(GravityCompat.START);
    }
}
