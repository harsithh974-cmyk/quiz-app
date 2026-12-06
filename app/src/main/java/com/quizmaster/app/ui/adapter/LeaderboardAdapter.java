package com.quizmaster.app.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.quizmaster.app.R;
import com.quizmaster.app.model.LeaderboardEntry;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Displays top ranked players and current user's high scores.
 */
public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    private final List<LeaderboardEntry> entries = new ArrayList<>();

    public void setEntries(List<LeaderboardEntry> list) {
        entries.clear();
        entries.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_leaderboard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LeaderboardEntry entry = entries.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvRank.setText("#" + entry.getRank());
        String displayName = entry.isCurrentUser() ? entry.getPlayerName() + " (You)" : entry.getPlayerName();
        holder.tvName.setText(displayName);
        holder.tvName.setTextColor(ContextCompat.getColor(ctx,
                entry.isCurrentUser() ? R.color.electric_sky : R.color.text_primary));

        holder.tvDetail.setText(entry.getCategoryName() + " • " + entry.getDifficultyLabel()
                + " • " + entry.getCorrectCount() + "/" + entry.getTotalQuestions());

        holder.tvPoints.setText(NumberFormat.getIntegerInstance().format(entry.getScorePoints()));

        holder.rowContainer.setBackgroundResource(entry.isCurrentUser()
                ? R.drawable.bg_option_selected
                : R.drawable.bg_glass_card);
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout rowContainer;
        final TextView tvRank;
        final TextView tvName;
        final TextView tvDetail;
        final TextView tvPoints;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            rowContainer = itemView.findViewById(R.id.rowLeaderboard);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvName = itemView.findViewById(R.id.tvLeaderName);
            tvDetail = itemView.findViewById(R.id.tvLeaderDetail);
            tvPoints = itemView.findViewById(R.id.tvLeaderPoints);
        }
    }
}
