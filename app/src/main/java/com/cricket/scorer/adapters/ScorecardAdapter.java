package com.cricket.scorer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.models.BattingScorecard;
import com.cricket.scorer.models.BowlingScorecard;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScorecardAdapter {

    // ==================== BATTING ADAPTER ====================
    public static class BattingAdapter extends RecyclerView.Adapter<BattingAdapter.BattingViewHolder> {
        private final List<BattingScorecard> items = new ArrayList<>();

        public void setItems(List<BattingScorecard> newItems) {
            items.clear();
            if (newItems != null) {
                items.addAll(newItems);
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public BattingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_batting_card, parent, false);
            return new BattingViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull BattingViewHolder holder, int position) {
            BattingScorecard card = items.get(position);
            holder.bind(card);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class BattingViewHolder extends RecyclerView.ViewHolder {
            private final TextView batsmanName;
            private final TextView dismissalInfo;
            private final TextView runsText;
            private final TextView ballsText;
            private final TextView foursText;
            private final TextView sixesText;
            private final TextView strikeRateText;

            BattingViewHolder(@NonNull View itemView) {
                super(itemView);
                batsmanName = itemView.findViewById(R.id.batsmanName);
                dismissalInfo = itemView.findViewById(R.id.dismissalInfo);
                runsText = itemView.findViewById(R.id.runsText);
                ballsText = itemView.findViewById(R.id.ballsText);
                foursText = itemView.findViewById(R.id.foursText);
                sixesText = itemView.findViewById(R.id.sixesText);
                strikeRateText = itemView.findViewById(R.id.strikeRateText);
            }

            void bind(BattingScorecard card) {
                batsmanName.setText(card.playerName != null ? card.playerName : "Batsman");
                if (card.isOut) {
                    String dismissal = card.outType != null ? card.outType : "out";
                    if (card.bowledBy != null && !card.bowledBy.isEmpty()) {
                        dismissal += " b " + card.bowledBy;
                    }
                    dismissalInfo.setText(dismissal);
                } else {
                    dismissalInfo.setText("not out");
                }
                runsText.setText(String.valueOf(card.runs));
                ballsText.setText(String.valueOf(card.ballsFaced));
                foursText.setText(String.valueOf(card.fours));
                sixesText.setText(String.valueOf(card.sixes));
                strikeRateText.setText(String.format(Locale.getDefault(), "%.1f", card.strikeRate));
            }
        }
    }

    // ==================== BOWLING ADAPTER ====================
    public static class BowlingAdapter extends RecyclerView.Adapter<BowlingAdapter.BowlingViewHolder> {
        private final List<BowlingScorecard> items = new ArrayList<>();

        public void setItems(List<BowlingScorecard> newItems) {
            items.clear();
            if (newItems != null) {
                items.addAll(newItems);
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public BowlingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bowling_card, parent, false);
            return new BowlingViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull BowlingViewHolder holder, int position) {
            BowlingScorecard card = items.get(position);
            holder.bind(card);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class BowlingViewHolder extends RecyclerView.ViewHolder {
            private final TextView bowlerName;
            private final TextView oversText;
            private final TextView maidensText;
            private final TextView runsConcededText;
            private final TextView wicketsText;
            private final TextView economyText;

            BowlingViewHolder(@NonNull View itemView) {
                super(itemView);
                bowlerName = itemView.findViewById(R.id.bowlerName);
                oversText = itemView.findViewById(R.id.oversText);
                maidensText = itemView.findViewById(R.id.maidensText);
                runsConcededText = itemView.findViewById(R.id.runsConcededText);
                wicketsText = itemView.findViewById(R.id.wicketsText);
                economyText = itemView.findViewById(R.id.economyText);
            }

            void bind(BowlingScorecard card) {
                bowlerName.setText(card.playerName != null ? card.playerName : "Bowler");
                int fullOvers = card.balls / 6;
                int remBalls = card.balls % 6;
                oversText.setText(String.format(Locale.getDefault(), "%d.%d", fullOvers, remBalls));
                maidensText.setText(String.valueOf(card.maidens));
                runsConcededText.setText(String.valueOf(card.runsConceded));
                wicketsText.setText(String.valueOf(card.wickets));
                economyText.setText(String.format(Locale.getDefault(), "%.1f", card.economy));
            }
        }
    }
}
