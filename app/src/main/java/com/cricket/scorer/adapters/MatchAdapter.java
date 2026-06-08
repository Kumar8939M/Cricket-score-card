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
        holder.team1TextView.setText(match.team1Name);
        holder.team2TextView.setText(match.team2Name);
        holder.matchTypeTextView.setText(match.matchType);
        holder.dateTextView.setText(DateTimeUtils.formatDate(match.matchDate));
        holder.statusTextView.setText(match.status);
        holder.itemView.setOnClickListener(v -> listener.onMatchClick(match));
    }

    @Override
    public int getItemCount() {
        return matches.size();
    }

    public void setMatches(List<Match> matches) {
        this.matches = matches;
        notifyDataSetChanged();
    }

    public static class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView team1TextView;
        TextView team2TextView;
        TextView matchTypeTextView;
        TextView dateTextView;
        TextView statusTextView;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            team1TextView = itemView.findViewById(R.id.team1TextView);
            team2TextView = itemView.findViewById(R.id.team2TextView);
            matchTypeTextView = itemView.findViewById(R.id.matchTypeTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            statusTextView = itemView.findViewById(R.id.statusTextView);
        }
    }
}
