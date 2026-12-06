package com.quizmaster.app.ui;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.quizmaster.app.R;
import com.quizmaster.app.data.QuizDatabaseHelper;
import com.quizmaster.app.data.SettingsManager;
import com.quizmaster.app.engine.AnswerReviewFilter;
import com.quizmaster.app.model.AchievementBadge;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.QuizAttempt;
import com.quizmaster.app.model.UserStats;
import com.quizmaster.app.ui.adapter.AchievementAdapter;
import com.quizmaster.app.ui.adapter.LeaderboardAdapter;
import com.quizmaster.app.ui.adapter.QuizHistoryAdapter;

import java.text.NumberFormat;
import java.util.List;
import java.util.Map;

/**
 * Screen 2: Quiz Dashboard featuring Quick Play, Performance Stats, History, Leaderboard & Badges.
 */
public class DashboardActivity extends AppCompatActivity {

    private SettingsManager settingsManager;
    private QuizDatabaseHelper dbHelper;

    private TextView tvGreeting;
    private TextView tvQuickPlayMeta;
    private TextView tvStatQuizzes;
    private TextView tvStatAccuracy;
    private TextView tvStatBestScore;
    private TextView tvStatBestStreak;
    private LinearLayout containerCategoryMastery;

    private LinearLayout panelOverview;
    private LinearLayout panelHistory;
    private LinearLayout panelLeaderboard;
    private LinearLayout panelBadges;

    private TextView tvEmptyHistory;
    private TextView tvBadgesProgress;

    private QuizHistoryAdapter historyAdapter;
    private LeaderboardAdapter leaderboardAdapter;
    private AchievementAdapter achievementAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        settingsManager = new SettingsManager(this);
        dbHelper = QuizDatabaseHelper.getInstance(this);
        dbHelper.ensureQuestionBankSeeded();

        bindViews();
        setupRecyclerViews();
        setupActions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboardData();
    }

    private void bindViews() {
        tvGreeting = findViewById(R.id.tvDashboardGreeting);
        tvQuickPlayMeta = findViewById(R.id.tvQuickPlayMeta);
        tvStatQuizzes = findViewById(R.id.tvStatQuizzes);
        tvStatAccuracy = findViewById(R.id.tvStatAccuracy);
        tvStatBestScore = findViewById(R.id.tvStatBestScore);
        tvStatBestStreak = findViewById(R.id.tvStatBestStreak);
        containerCategoryMastery = findViewById(R.id.containerCategoryMastery);

        panelOverview = findViewById(R.id.panelOverview);
        panelHistory = findViewById(R.id.panelHistory);
        panelLeaderboard = findViewById(R.id.panelLeaderboard);
        panelBadges = findViewById(R.id.panelBadges);

        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        tvBadgesProgress = findViewById(R.id.tvBadgesProgress);
    }

    private void setupRecyclerViews() {
        RecyclerView rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new QuizHistoryAdapter(attempt -> {
            QuizAttempt full = dbHelper.getAttemptWithAnswers(attempt.getId());
            if (full != null) {
                Intent intent = new Intent(this, AnswerReviewActivity.class);
                intent.putExtra(AnswerReviewActivity.EXTRA_ATTEMPT, full);
                intent.putExtra(AnswerReviewActivity.EXTRA_FILTER_MODE, AnswerReviewFilter.Mode.ALL.name());
                startActivity(intent);
            }
        });
        rvHistory.setAdapter(historyAdapter);

        RecyclerView rvLeaderboard = findViewById(R.id.rvLeaderboard);
        rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));
        leaderboardAdapter = new LeaderboardAdapter();
        rvLeaderboard.setAdapter(leaderboardAdapter);

        RecyclerView rvBadges = findViewById(R.id.rvBadges);
        rvBadges.setLayoutManager(new LinearLayoutManager(this));
        achievementAdapter = new AchievementAdapter();
        rvBadges.setAdapter(achievementAdapter);
    }

    private void setupActions() {
        ImageButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        MaterialButton btnQuickPlay = findViewById(R.id.btnQuickPlay);
        btnQuickPlay.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(QuizActivity.EXTRA_CATEGORY_ID, Category.ALL_MIXED.getId());
            intent.putExtra(QuizActivity.EXTRA_DIFFICULTY_ID, settingsManager.getDefaultDifficulty().getId());
            startActivity(intent);
        });

        MaterialButton btnChooseCategory = findViewById(R.id.btnChooseCategory);
        btnChooseCategory.setOnClickListener(v ->
                startActivity(new Intent(this, CategorySelectionActivity.class)));

        ChipGroup tabs = findViewById(R.id.chipGroupDashboardTabs);
        tabs.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            panelOverview.setVisibility(id == R.id.chipTabOverview ? View.VISIBLE : View.GONE);
            panelHistory.setVisibility(id == R.id.chipTabHistory ? View.VISIBLE : View.GONE);
            panelLeaderboard.setVisibility(id == R.id.chipTabLeaderboard ? View.VISIBLE : View.GONE);
            panelBadges.setVisibility(id == R.id.chipTabBadges ? View.VISIBLE : View.GONE);
        });
    }

    private void refreshDashboardData() {
        String name = settingsManager.getPlayerName();
        tvGreeting.setText("Welcome, " + name);

        Difficulty defaultDiff = settingsManager.getDefaultDifficulty();
        String timerDesc = settingsManager.isTimerEnabled()
                ? settingsManager.getTimerSeconds() + "s per question"
                : "Untimed mode";
        tvQuickPlayMeta.setText("All Mixed • " + defaultDiff.getDisplayName() + " • " + timerDesc);

        UserStats stats = dbHelper.getUserStats();
        tvStatQuizzes.setText(String.valueOf(stats.getTotalQuizzes()));
        tvStatAccuracy.setText(stats.getAverageAccuracy() + "%");
        tvStatBestScore.setText(NumberFormat.getIntegerInstance().format(stats.getBestScorePoints()));
        tvStatBestStreak.setText(String.valueOf(stats.getBestStreak()));

        renderCategoryMastery(stats.getCategoryAccuracy());

        List<QuizAttempt> history = dbHelper.getQuizHistory();
        historyAdapter.setItems(history);
        tvEmptyHistory.setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);

        leaderboardAdapter.setEntries(dbHelper.getLeaderboard(20));

        List<AchievementBadge> badges = dbHelper.getAllAchievements();
        int unlockedCount = 0;
        for (AchievementBadge b : badges) {
            if (b.isUnlocked()) unlockedCount++;
        }
        tvBadgesProgress.setText("Achievement Badges (" + unlockedCount + "/" + badges.size() + ")");
        achievementAdapter.setBadges(badges);
    }

    private void renderCategoryMastery(Map<String, Integer> masteryMap) {
        containerCategoryMastery.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Map.Entry<String, Integer> entry : masteryMap.entrySet()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            row.setLayoutParams(lp);

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);

            TextView label = new TextView(this);
            label.setText(entry.getKey());
            label.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            label.setTextSize(13f);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            label.setLayoutParams(labelLp);

            TextView pctView = new TextView(this);
            pctView.setText(entry.getValue() + "%");
            pctView.setTextColor(ContextCompat.getColor(this, R.color.electric_sky));
            pctView.setTextSize(13f);
            pctView.setTypeface(null, android.graphics.Typeface.BOLD);

            header.addView(label);
            header.addView(pctView);

            ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.progress_quiz_bar));
            bar.setMax(100);
            bar.setProgress(0);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (int) (8 * getResources().getDisplayMetrics().density));
            barLp.topMargin = (int) (4 * getResources().getDisplayMetrics().density);
            bar.setLayoutParams(barLp);

            row.addView(header);
            row.addView(bar);
            containerCategoryMastery.addView(row);

            ObjectAnimator.ofInt(bar, "progress", 0, entry.getValue())
                    .setDuration(600)
                    .start();
        }
        // Keep unused inflater reference avoided
        if (inflater == null) {
            containerCategoryMastery.invalidate();
        }
    }
}
