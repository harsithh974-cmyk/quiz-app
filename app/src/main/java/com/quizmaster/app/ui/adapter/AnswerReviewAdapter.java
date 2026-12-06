package com.quizmaster.app.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.quizmaster.app.R;
import com.quizmaster.app.model.AnsweredQuestion;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays reviewed questions, user responses, correct answers, and explanations.
 */
public class AnswerReviewAdapter extends RecyclerView.Adapter<AnswerReviewAdapter.ViewHolder> {

    private final List<AnsweredQuestion> items = new ArrayList<>();

    public void setItems(List<AnsweredQuestion> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review_answer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnsweredQuestion ans = items.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvNumber.setText("Question " + (position + 1));
        holder.tvQuestion.setText(ans.getQuestion().getQuestionText());

        if (ans.isCorrect()) {
            holder.tvStatus.setText("CORRECT  +" + ans.getPointsEarned() + " pts");
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.correct_green_bright));
            holder.tvYourAnswer.setText("Your Answer: " + ans.getSelectedOptionText());
            holder.tvYourAnswer.setTextColor(ContextCompat.getColor(ctx, R.color.correct_green_bright));
            holder.tvCorrectAnswer.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setText(ans.isTimedOut() ? "TIMED OUT" : "INCORRECT");
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx,
                    ans.isTimedOut() ? R.color.amber_bright : R.color.incorrect_red_bright));
            holder.tvYourAnswer.setText("Your Answer: " + ans.getSelectedOptionText());
            holder.tvYourAnswer.setTextColor(ContextCompat.getColor(ctx,
                    ans.isTimedOut() ? R.color.amber_bright : R.color.incorrect_red_bright));
            holder.tvCorrectAnswer.setVisibility(View.VISIBLE);
            holder.tvCorrectAnswer.setText("Correct Answer: " + ans.getQuestion().getCorrectOptionText());
        }

        String explanation = ans.getQuestion().getExplanation();
        if (explanation != null && !explanation.isEmpty()) {
            holder.tvExplanation.setVisibility(View.VISIBLE);
            holder.tvExplanation.setText("Why: " + explanation);
        } else {
            holder.tvExplanation.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNumber;
        final TextView tvStatus;
        final TextView tvQuestion;
        final TextView tvYourAnswer;
        final TextView tvCorrectAnswer;
        final TextView tvExplanation;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tvReviewNumber);
            tvStatus = itemView.findViewById(R.id.tvReviewStatus);
            tvQuestion = itemView.findViewById(R.id.tvReviewQuestion);
            tvYourAnswer = itemView.findViewById(R.id.tvReviewYourAnswer);
            tvCorrectAnswer = itemView.findViewById(R.id.tvReviewCorrectAnswer);
            tvExplanation = itemView.findViewById(R.id.tvReviewExplanation);
        }
    }
}
