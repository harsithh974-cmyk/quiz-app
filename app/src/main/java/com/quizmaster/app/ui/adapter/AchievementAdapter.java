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
import com.quizmaster.app.model.AchievementBadge;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays unlocked and locked achievement badges.
 */
public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.ViewHolder> {

    private final List<AchievementBadge> badges = new ArrayList<>();

    public void setBadges(List<AchievementBadge> list) {
        badges.clear();
        badges.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_achievement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AchievementBadge badge = badges.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvEmoji.setText(badge.getIconEmoji());
        holder.tvTitle.setText(badge.getTitle());
        holder.tvDesc.setText(badge.getDescription());

        if (badge.isUnlocked()) {
            holder.card.setAlpha(1.0f);
            holder.card.setBackgroundResource(R.drawable.bg_option_selected);
            holder.tvStatus.setText("UNLOCKED");
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.correct_green_bright));
        } else {
            holder.card.setAlpha(0.65f);
            holder.card.setBackgroundResource(R.drawable.bg_glass_card);
            holder.tvStatus.setText("LOCKED");
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
        }
    }

    @Override
    public int getItemCount() {
        return badges.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout card;
        final TextView tvEmoji;
        final TextView tvTitle;
        final TextView tvDesc;
        final TextView tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardBadge);
            tvEmoji = itemView.findViewById(R.id.tvBadgeEmoji);
            tvTitle = itemView.findViewById(R.id.tvBadgeTitle);
            tvDesc = itemView.findViewById(R.id.tvBadgeDesc);
            tvStatus = itemView.findViewById(R.id.tvBadgeStatus);
        }
    }
}
