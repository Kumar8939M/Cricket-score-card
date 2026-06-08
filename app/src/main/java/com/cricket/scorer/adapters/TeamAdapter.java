package com.cricket.scorer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.models.Team;
import com.cricket.scorer.R;

import java.util.ArrayList;
import java.util.List;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder> {
    private List<Team> teams;
    private OnTeamClickListener listener;

    public interface OnTeamClickListener {
        void onTeamClick(Team team);

        void onTeamEdit(Team team);

        void onTeamDelete(Team team);
    }

    public TeamAdapter(OnTeamClickListener listener) {
        this.teams = new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_team, parent, false);
        return new TeamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        Team team = teams.get(position);
        holder.teamNameTextView.setText(team.teamName);
        holder.captainTextView.setText("Captain: " + team.captainName);
        holder.statsTextView.setText(team.wins + " wins, " + team.losses + " losses");
        holder.itemView.setOnClickListener(v -> listener.onTeamClick(team));
        holder.editButton.setOnClickListener(v -> listener.onTeamEdit(team));
        holder.deleteButton.setOnClickListener(v -> listener.onTeamDelete(team));
    }

    @Override
    public int getItemCount() {
        return teams.size();
    }

    public void setTeams(List<Team> teams) {
        this.teams = teams;
        notifyDataSetChanged();
    }

    public static class TeamViewHolder extends RecyclerView.ViewHolder {
        TextView teamNameTextView;
        TextView captainTextView;
        TextView statsTextView;
        ImageView editButton;
        ImageView deleteButton;

        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            teamNameTextView = itemView.findViewById(R.id.teamNameTextView);
            captainTextView = itemView.findViewById(R.id.captainTextView);
            statsTextView = itemView.findViewById(R.id.statsTextView);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
