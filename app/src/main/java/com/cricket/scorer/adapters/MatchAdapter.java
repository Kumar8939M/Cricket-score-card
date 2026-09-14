package com.cricket.scorer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.models.Match;
import com.cricket.scorer.R;
import com.cricket.scorer.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {
    private List<Match> matches;
    private OnMatchClickListener listener;

    public interface OnMatchClickListener {
        void onMatchClick(Match match);

        void onEditMatch(Match match);

        void onDeleteMatch(Match match);
    }

    public MatchAdapter(OnMatchClickListener listener) {
        this.matches = new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_match, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matches.get(position);
        holder.team1TextView.setText(match.team1Name != null ? match.team1Name : "Team 1");
        holder.team2TextView.setText(match.team2Name != null ? match.team2Name : "Team 2");
        
        String formatText = match.matchType != null ? match.matchType : "Match";
        if (match.customOvers > 0) {
            formatText += " • " + match.customOvers + " Overs";
        }
        holder.matchTypeTextView.setText(formatText);
        holder.dateTextView.setText(DateTimeUtils.formatDate(match.matchDate));
        
        String venue = match.groundName != null && !match.groundName.isEmpty() ? match.groundName : match.location;
        if (venue != null && !venue.isEmpty()) {
            holder.venueTextView.setText("📍 " + venue);
            holder.venueTextView.setVisibility(View.VISIBLE);
        } else {
            holder.venueTextView.setVisibility(View.GONE);
        }

        if ("Live".equalsIgnoreCase(match.status)) {
            holder.statusTextView.setText("🔴 LIVE");
            holder.statusTextView.setBackgroundResource(R.drawable.bg_pill_red);
            holder.statusTextView.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.red_600));
            holder.btnViewMatch.setText("Score Match ⚡");
        } else if ("Completed".equalsIgnoreCase(match.status)) {
            holder.statusTextView.setText("✅ COMPLETED");
            holder.statusTextView.setBackgroundResource(R.drawable.bg_pill_green);
            holder.statusTextView.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.green_600));
            holder.btnViewMatch.setText("Scorecard 📊");
        } else {
            holder.statusTextView.setText(match.status != null ? match.status : "Upcoming");
            holder.statusTextView.setBackgroundResource(R.drawable.bg_pill_gray);
            holder.statusTextView.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.gray_600));
            holder.btnViewMatch.setText("View Details");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onMatchClick(match);
        });

        holder.btnViewMatch.setOnClickListener(v -> {
            if (listener != null) listener.onMatchClick(match);
        });

        holder.btnDeleteMatch.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteMatch(match);
        });
    }

    @Override
    public int getItemCount() {
        return matches != null ? matches.size() : 0;
    }

    public void setMatches(List<Match> matches) {
        this.matches = matches != null ? matches : new ArrayList<>();
        notifyDataSetChanged();
    }

    public static class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView team1TextView;
        TextView team2TextView;
        TextView matchTypeTextView;
        TextView dateTextView;
        TextView venueTextView;
        TextView statusTextView;
        android.widget.ImageButton btnDeleteMatch;
        android.widget.Button btnViewMatch;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            team1TextView = itemView.findViewById(R.id.team1TextView);
            team2TextView = itemView.findViewById(R.id.team2TextView);
            matchTypeTextView = itemView.findViewById(R.id.matchTypeTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            venueTextView = itemView.findViewById(R.id.venueTextView);
            statusTextView = itemView.findViewById(R.id.statusTextView);
            btnDeleteMatch = itemView.findViewById(R.id.btnDeleteMatch);
            btnViewMatch = itemView.findViewById(R.id.btnViewMatch);
        }
    }
}
