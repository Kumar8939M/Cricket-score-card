package com.cricket.scorer.ui.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.cricket.scorer.ui.fragments.LiveMatchesFragment;
import com.cricket.scorer.ui.fragments.TeamsFragment;
import com.cricket.scorer.ui.fragments.MyMatchesFragment;
import com.cricket.scorer.ui.fragments.StatisticsFragment;
import com.cricket.scorer.ui.fragments.TournamentsFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {
    private static final int FRAGMENT_COUNT = 5;

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new LiveMatchesFragment();
            case 1:
                return new TeamsFragment();
            case 2:
                return new MyMatchesFragment();
            case 3:
                return new StatisticsFragment();
            case 4:
                return new TournamentsFragment();
            default:
                return new LiveMatchesFragment();
        }
    }

    @Override
    public int getItemCount() {
        return FRAGMENT_COUNT;
    }

    public String getTabTitle(int position) {
        switch (position) {
            case 0:
                return "Live";
            case 1:
                return "Teams";
            case 2:
                return "My Matches";
            case 3:
                return "Statistics";
            case 4:
                return "Tournaments";
            default:
                return "";
        }
    }
}
