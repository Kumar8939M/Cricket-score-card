package com.cricket.scorer.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.models.Player;
import com.cricket.scorer.R;
import com.cricket.scorer.ui.activities.PlayerDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder> {
    private List<Player> players;
    private OnPlayerClickListener listener;

    public interface OnPlayerClickListener {
        void onPlayerClick(Player player);
    }

    public PlayerAdapter(OnPlayerClickListener listener) {
        this.players = new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        Player player = players.get(position);

        // Player name
        holder.playerNameTextView.setText(player.playerName);

        // Country flag + country code
        if (player.countryFlag != null && !player.countryFlag.isEmpty()) {
            holder.countryFlagTextView.setText(player.countryFlag);
        } else {
            holder.countryFlagTextView.setText("");
        }

        // Role / Country code as subtitle
        String subtitle = "";
        if (player.country != null && !player.country.isEmpty()) {
            subtitle = player.country;
        } else if (player.role != null) {
            subtitle = player.role;
        }
        holder.roleTextView.setText(subtitle);

        // Rank change arrow and value
        if (player.rankChange > 0) {
            holder.rankChangeIcon.setImageResource(R.drawable.ic_arrow_up);
            holder.rankChangeIcon.setVisibility(View.VISIBLE);
            holder.rankChangeTextView.setText("+" + player.rankChange);
            holder.rankChangeTextView.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.rank_up_green));
        } else if (player.rankChange < 0) {
            holder.rankChangeIcon.setImageResource(R.drawable.ic_arrow_down);
            holder.rankChangeIcon.setVisibility(View.VISIBLE);
            holder.rankChangeTextView.setText(String.valueOf(player.rankChange));
            holder.rankChangeTextView.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.rank_down_red));
        } else {
            holder.rankChangeIcon.setVisibility(View.GONE);
            holder.rankChangeTextView.setText("");
        }

        // Points
        if (player.rankingPoints > 0) {
            holder.pointsTextView.setText(player.rankingPoints + " pts");
        } else {
            holder.pointsTextView.setText(player.totalRuns + " runs");
        }

        // Click to open player detail
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlayerClick(player);
            }
            // Also launch PlayerDetailActivity
            Intent intent = new Intent(v.getContext(), PlayerDetailActivity.class);
            intent.putExtra("player_name", player.playerName);
            intent.putExtra("jersey_number", player.jerseyNumber);
            intent.putExtra("total_matches", player.totalMatches);
            intent.putExtra("total_hundreds", player.totalHundreds);
            intent.putExtra("ranking", player.ranking);
            intent.putExtra("total_runs", player.totalRuns);
            intent.putExtra("image", player.image);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
        notifyDataSetChanged();
    }

    public static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView playerNameTextView;
        TextView countryFlagTextView;
        TextView roleTextView;
        ImageView rankChangeIcon;
        TextView rankChangeTextView;
        TextView pointsTextView;
        ImageView playerAvatarImageView;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            playerNameTextView = itemView.findViewById(R.id.playerNameTextView);
            countryFlagTextView = itemView.findViewById(R.id.countryFlagTextView);
            roleTextView = itemView.findViewById(R.id.roleTextView);
            rankChangeIcon = itemView.findViewById(R.id.rankChangeIcon);
            rankChangeTextView = itemView.findViewById(R.id.rankChangeTextView);
            pointsTextView = itemView.findViewById(R.id.pointsTextView);
            playerAvatarImageView = itemView.findViewById(R.id.playerAvatarImageView);
        }
    }
}
