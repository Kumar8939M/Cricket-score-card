package com.cricket.scorer.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.models.Tournament;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TournamentAdapter extends RecyclerView.Adapter<TournamentAdapter.TournamentViewHolder> {

    public interface OnTournamentClickListener {
        void onTournamentClick(Tournament tournament);
        void onDeleteTournament(Tournament tournament);
    }

    private final List<Tournament> tournaments = new ArrayList<>();
    private final OnTournamentClickListener listener;

    public TournamentAdapter(OnTournamentClickListener listener) {
        this.listener = listener;
    }

    public void setTournaments(List<Tournament> newTournaments) {
        tournaments.clear();
        if (newTournaments != null) {
            tournaments.addAll(newTournaments);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TournamentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tournament, parent, false);
        return new TournamentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TournamentViewHolder holder, int position) {
        Tournament tournament = tournaments.get(position);
        holder.bind(tournament, listener);
    }

    @Override
    public int getItemCount() {
        return tournaments.size();
    }

    static class TournamentViewHolder extends RecyclerView.ViewHolder {
        private final TextView tournamentName;
        private final TextView tournamentStatusBadge;
        private final TextView tournamentDetails;
        private final TextView tournamentDescription;
        private final TextView tournamentDates;
        private final ImageView btnDeleteTournament;

        TournamentViewHolder(@NonNull View itemView) {
            super(itemView);
            tournamentName = itemView.findViewById(R.id.tournamentName);
            tournamentStatusBadge = itemView.findViewById(R.id.tournamentStatusBadge);
            tournamentDetails = itemView.findViewById(R.id.tournamentDetails);
            tournamentDescription = itemView.findViewById(R.id.tournamentDescription);
            tournamentDates = itemView.findViewById(R.id.tournamentDates);
            btnDeleteTournament = itemView.findViewById(R.id.btnDeleteTournament);
        }

        void bind(Tournament t, OnTournamentClickListener listener) {
            tournamentName.setText(t.name != null ? t.name : "Tournament");

            // Format & teams
            String format = t.format != null ? t.format : "League";
            int teamsCount = t.totalTeams > 0 ? t.totalTeams : 0;
            tournamentDetails.setText(format + " Format • " + (teamsCount > 0 ? teamsCount + " Teams" : "Teams"));

            if (t.description != null && !t.description.isEmpty()) {
                tournamentDescription.setVisibility(View.VISIBLE);
                tournamentDescription.setText(t.description);
            } else {
                tournamentDescription.setVisibility(View.GONE);
            }

            // Status badge color
            String status = t.status != null ? t.status : "Upcoming";
            tournamentStatusBadge.setText(status);
            if ("Ongoing".equalsIgnoreCase(status)) {
                tournamentStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(itemView.getContext(), R.color.green_50)));
                tournamentStatusBadge.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.success_green));
            } else if ("Completed".equalsIgnoreCase(status)) {
                tournamentStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(itemView.getContext(), R.color.gray_100)));
                tournamentStatusBadge.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.gray_600));
            } else {
                tournamentStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(itemView.getContext(), R.color.indigo_50)));
                tournamentStatusBadge.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.indigo_600));
            }

            if (t.createdAt > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                tournamentDates.setText("Created " + sdf.format(new Date(t.createdAt)));
            } else {
                tournamentDates.setText("");
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTournamentClick(t);
            });

            btnDeleteTournament.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteTournament(t);
            });
        }
    }
}
