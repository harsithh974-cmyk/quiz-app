package com.quizmaster.app.ui;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.quizmaster.app.R;
import com.quizmaster.app.engine.AnswerReviewFilter;
import com.quizmaster.app.engine.ScoreCalculator;
import com.quizmaster.app.model.AchievementBadge;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.QuizAttempt;

import java.text.NumberFormat;
import java.util.ArrayList;

/**
 * Screen 5: Final Results Dashboard with animated score gauge, point count-up,
 * unlocked badges, and direct links to Answer Review, Play Again, and Dashboard.
 */
public class ResultsActivity extends AppCompatActivity {

    public static final String EXTRA_ATTEMPT = "extra_attempt";
    public static final String EXTRA_UNLOCKED_BADGES = "extra_unlocked_badges";

    private QuizAttempt attempt;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        attempt = (QuizAttempt) getIntent().getSerializableExtra(EXTRA_ATTEMPT);
        if (attempt == null) {
            finish();
            return;
        }

        ArrayList<AchievementBadge> unlockedBadges =
                (ArrayList<AchievementBadge>) getIntent().getSerializableExtra(EXTRA_UNLOCKED_BADGES);

        ImageView trophy = findViewById(R.id.ivResultsTrophy);
        trophy.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));

        TextView tvGrade = findViewById(R.id.tvResultsGrade);
        TextView tvSubtitle = findViewById(R.id.tvResultsSubtitle);
        ProgressBar ring = findViewById(R.id.progressResultsRing);
        TextView tvRawScore = findViewById(R.id.tvResultsRawScore);
        TextView tvAccuracy = findViewById(R.id.tvResultsAccuracy);
        TextView tvPoints = findViewById(R.id.tvResultsPoints);
        TextView tvCorrect = findViewById(R.id.tvResultCorrectCount);
        TextView tvWrong = findViewById(R.id.tvResultWrongCount);
        TextView tvStreak = findViewById(R.id.tvResultStreak);
        TextView tvDuration = findViewById(R.id.tvResultDuration);

        tvGrade.setText(ScoreCalculator.getPerformanceGrade(attempt.getAccuracyPercent()));
        tvSubtitle.setText(attempt.getCategoryName() + " • "
                + Difficulty.fromId(attempt.getDifficultyId()).getDisplayName());

        tvRawScore.setText(attempt.getCorrectCount() + " / " + attempt.getTotalQuestions());
        tvAccuracy.setText(attempt.getAccuracyPercent() + "% Accuracy");
        tvCorrect.setText(String.valueOf(attempt.getCorrectCount()));
        tvWrong.setText(String.valueOf(attempt.getIncorrectCount()));
        tvStreak.setText(String.valueOf(attempt.getMaxStreak()));
        tvDuration.setText(attempt.getDurationSeconds() + "s");

        ObjectAnimator.ofInt(ring, "progress", 0, attempt.getAccuracyPercent())
                .setDuration(900)
                .start();

        ValueAnimator pointsAnim = ValueAnimator.ofInt(0, attempt.getScorePoints());
        pointsAnim.setDuration(900);
        pointsAnim.addUpdateListener(anim -> {
            int val = (Integer) anim.getAnimatedValue();
            tvPoints.setText(NumberFormat.getIntegerInstance().format(val) + " pts");
        });
        pointsAnim.start();

        LinearLayout cardBadges = findViewById(R.id.cardUnlockedBadges);
        TextView tvBadgesList = findViewById(R.id.tvUnlockedBadgesList);
        if (unlockedBadges != null && !unlockedBadges.isEmpty()) {
            cardBadges.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < unlockedBadges.size(); i++) {
                AchievementBadge b = unlockedBadges.get(i);
                if (i > 0) sb.append("\n");
                sb.append(b.getIconEmoji()).append("  ").append(b.getTitle())
                        .append(" — ").append(b.getDescription());
            }
            tvBadgesList.setText(sb.toString());
        }

        MaterialButton btnReviewIncorrect = findViewById(R.id.btnReviewIncorrect);
        int incorrectCount = attempt.getIncorrectCount();
        if (incorrectCount > 0) {
            btnReviewIncorrect.setText("Review Incorrect Answers (" + incorrectCount + ")");
            btnReviewIncorrect.setOnClickListener(v -> openReview(AnswerReviewFilter.Mode.INCORRECT));
        } else {
            btnReviewIncorrect.setText("Perfect Score! Inspect Answers");
            btnReviewIncorrect.setOnClickListener(v -> openReview(AnswerReviewFilter.Mode.ALL));
        }

        MaterialButton btnReviewAll = findViewById(R.id.btnReviewAll);
        btnReviewAll.setOnClickListener(v -> openReview(AnswerReviewFilter.Mode.ALL));

        MaterialButton btnPlayAgain = findViewById(R.id.btnPlayAgain);
        btnPlayAgain.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(QuizActivity.EXTRA_CATEGORY_ID, attempt.getCategoryId());
            intent.putExtra(QuizActivity.EXTRA_DIFFICULTY_ID, attempt.getDifficultyId());
            startActivity(intent);
            finish();
        });

        MaterialButton btnDashboard = findViewById(R.id.btnBackDashboard);
        btnDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void openReview(AnswerReviewFilter.Mode mode) {
        Intent intent = new Intent(this, AnswerReviewActivity.class);
        intent.putExtra(AnswerReviewActivity.EXTRA_ATTEMPT, attempt);
        intent.putExtra(AnswerReviewActivity.EXTRA_FILTER_MODE, mode.name());
        startActivity(intent);
    }
}
