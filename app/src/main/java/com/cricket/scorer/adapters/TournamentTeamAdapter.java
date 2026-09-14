package com.cricket.scorer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.models.TournamentTeam;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TournamentTeamAdapter extends RecyclerView.Adapter<TournamentTeamAdapter.TeamViewHolder> {
    private final List<TournamentTeam> teams = new ArrayList<>();

    public void setTeams(List<TournamentTeam> newTeams) {
        teams.clear();
        if (newTeams != null) {
            teams.addAll(newTeams);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tournament_team, parent, false);
        return new TeamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        TournamentTeam team = teams.get(position);
        holder.bind(team);
    }

    @Override
    public int getItemCount() {
        return teams.size();
    }

    static class TeamViewHolder extends RecyclerView.ViewHolder {
        private final TextView teamNameText;
        private final TextView playedText;
        private final TextView winsText;
        private final TextView lossesText;
        private final TextView pointsText;
        private final TextView nrrText;

        TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            teamNameText = itemView.findViewById(R.id.teamNameText);
            playedText = itemView.findViewById(R.id.playedText);
            winsText = itemView.findViewById(R.id.winsText);
            lossesText = itemView.findViewById(R.id.lossesText);
            pointsText = itemView.findViewById(R.id.pointsText);
            nrrText = itemView.findViewById(R.id.nrrText);
        }

        void bind(TournamentTeam team) {
            teamNameText.setText(team.teamName != null ? team.teamName : "Team");
            playedText.setText(String.valueOf(team.matchesPlayed));
            winsText.setText(String.valueOf(team.wins));
            lossesText.setText(String.valueOf(team.losses));
            pointsText.setText(String.valueOf(team.points));
            nrrText.setText(String.format(Locale.getDefault(), "%+.2f", team.netRunRate));
        }
    }
}
