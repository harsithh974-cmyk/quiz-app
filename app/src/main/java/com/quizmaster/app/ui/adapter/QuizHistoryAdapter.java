package com.quizmaster.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.quizmaster.app.R;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.QuizAttempt;

import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Displays completed quiz attempts in chronological history.
 */
public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.ViewHolder> {

    public interface OnAttemptClickListener {
        void onAttemptClicked(QuizAttempt attempt);
    }

    private final List<QuizAttempt> items = new ArrayList<>();
    private final OnAttemptClickListener listener;

    public QuizHistoryAdapter(OnAttemptClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<QuizAttempt> attempts) {
        items.clear();
        items.addAll(attempts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuizAttempt attempt = items.get(position);
        holder.tvCategory.setText(attempt.getCategoryName());

        String diffLabel = Difficulty.fromId(attempt.getDifficultyId()).getDisplayName();
        String dateText = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(new Date(attempt.getTimestampMillis()));
        holder.tvMeta.setText(diffLabel + " • " + dateText);

        holder.tvScore.setText(attempt.getCorrectCount() + "/" + attempt.getTotalQuestions());
        String formattedPts = NumberFormat.getIntegerInstance().format(attempt.getScorePoints());
        holder.tvPoints.setText(formattedPts + " pts • " + attempt.getAccuracyPercent() + "% accuracy");

        holder.itemView.setOnClickListener(v -> listener.onAttemptClicked(attempt));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategory;
        final TextView tvMeta;
        final TextView tvScore;
        final TextView tvPoints;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvHistoryCategory);
            tvMeta = itemView.findViewById(R.id.tvHistoryMeta);
            tvScore = itemView.findViewById(R.id.tvHistoryScore);
            tvPoints = itemView.findViewById(R.id.tvHistoryPoints);
        }
    }
}
