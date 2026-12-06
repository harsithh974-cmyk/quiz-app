package com.quizmaster.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.quizmaster.app.R;
import com.quizmaster.app.engine.AnswerReviewFilter;
import com.quizmaster.app.model.AnsweredQuestion;
import com.quizmaster.app.model.QuizAttempt;
import com.quizmaster.app.ui.adapter.AnswerReviewAdapter;

import java.util.List;

/**
 * Screen 6: Answer Review screen allowing users to inspect incorrect, correct, or all answers
 * along with educational explanations.
 */
public class AnswerReviewActivity extends AppCompatActivity {

    public static final String EXTRA_ATTEMPT = "extra_attempt";
    public static final String EXTRA_FILTER_MODE = "extra_filter_mode";

    private QuizAttempt attempt;
    private AnswerReviewAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_answer_review);

        attempt = (QuizAttempt) getIntent().getSerializableExtra(EXTRA_ATTEMPT);
        if (attempt == null) {
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnBackReview);
        btnBack.setOnClickListener(v -> finish());

        TextView tvSummary = findViewById(R.id.tvReviewSummary);
        tvSummary.setText(attempt.getCategoryName() + " • "
                + attempt.getCorrectCount() + "/" + attempt.getTotalQuestions()
                + " Correct (" + attempt.getAccuracyPercent() + "%)");

        tvEmpty = findViewById(R.id.tvReviewEmpty);

        RecyclerView rv = findViewById(R.id.rvAnswerReview);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AnswerReviewAdapter();
        rv.setAdapter(adapter);

        Chip chipIncorrect = findViewById(R.id.chipFilterIncorrect);
        Chip chipAll = findViewById(R.id.chipFilterAll);
        Chip chipCorrect = findViewById(R.id.chipFilterCorrect);

        chipIncorrect.setText("Incorrect (" + attempt.getIncorrectCount() + ")");
        chipAll.setText("All (" + attempt.getTotalQuestions() + ")");
        chipCorrect.setText("Correct (" + attempt.getCorrectCount() + ")");

        ChipGroup filterGroup = findViewById(R.id.chipGroupReviewFilter);
        String modeExtra = getIntent().getStringExtra(EXTRA_FILTER_MODE);
        AnswerReviewFilter.Mode initialMode = AnswerReviewFilter.Mode.ALL;
        if (AnswerReviewFilter.Mode.INCORRECT.name().equals(modeExtra)) {
            initialMode = AnswerReviewFilter.Mode.INCORRECT;
            filterGroup.check(R.id.chipFilterIncorrect);
        } else if (AnswerReviewFilter.Mode.CORRECT.name().equals(modeExtra)) {
            initialMode = AnswerReviewFilter.Mode.CORRECT;
            filterGroup.check(R.id.chipFilterCorrect);
        } else {
            filterGroup.check(R.id.chipFilterAll);
        }

        applyFilter(initialMode);

        filterGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipFilterIncorrect) {
                applyFilter(AnswerReviewFilter.Mode.INCORRECT);
            } else if (id == R.id.chipFilterCorrect) {
                applyFilter(AnswerReviewFilter.Mode.CORRECT);
            } else {
                applyFilter(AnswerReviewFilter.Mode.ALL);
            }
        });
    }

    private void applyFilter(AnswerReviewFilter.Mode mode) {
        List<AnsweredQuestion> filtered = AnswerReviewFilter.filter(attempt.getAnswers(), mode);
        adapter.setItems(filtered);
        if (filtered.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            if (mode == AnswerReviewFilter.Mode.INCORRECT) {
                tvEmpty.setText("Flawless round! Zero incorrect answers to review.");
            } else {
                tvEmpty.setText("No answers match this filter.");
            }
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }
}
