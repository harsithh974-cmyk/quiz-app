package com.quizmaster.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.quizmaster.app.R;
import com.quizmaster.app.data.QuizDatabaseHelper;
import com.quizmaster.app.data.SettingsManager;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.ui.adapter.CategoryAdapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Screen 3: Category and Difficulty Selection screen.
 */
public class CategorySelectionActivity extends AppCompatActivity {

    private QuizDatabaseHelper dbHelper;
    private Category selectedCategory = Category.ALL_MIXED;
    private Difficulty selectedDifficulty = Difficulty.ALL;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_selection);

        dbHelper = QuizDatabaseHelper.getInstance(this);
        dbHelper.ensureQuestionBankSeeded();

        SettingsManager settings = new SettingsManager(this);
        selectedDifficulty = settings.getDefaultDifficulty();

        ImageButton btnBack = findViewById(R.id.btnBackCategories);
        btnBack.setOnClickListener(v -> finish());

        List<Category> categories = Category.selectableCategories();
        adapter = new CategoryAdapter(
                categories,
                buildCountsForDifficulty(selectedDifficulty),
                selectedCategory.getId(),
                category -> selectedCategory = category
        );

        RecyclerView rvCategories = findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        rvCategories.setAdapter(adapter);

        setupDifficultyChips();

        MaterialButton btnStart = findViewById(R.id.btnStartCategoryQuiz);
        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(QuizActivity.EXTRA_CATEGORY_ID, selectedCategory.getId());
            intent.putExtra(QuizActivity.EXTRA_DIFFICULTY_ID, selectedDifficulty.getId());
            startActivity(intent);
        });
    }

    private void setupDifficultyChips() {
        ChipGroup diffGroup = findViewById(R.id.chipGroupDifficulty);
        switch (selectedDifficulty) {
            case EASY:
                diffGroup.check(R.id.chipDiffEasy);
                break;
            case MEDIUM:
                diffGroup.check(R.id.chipDiffMedium);
                break;
            case HARD:
                diffGroup.check(R.id.chipDiffHard);
                break;
            case ALL:
            default:
                diffGroup.check(R.id.chipDiffAll);
                break;
        }

        diffGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipDiffEasy) {
                selectedDifficulty = Difficulty.EASY;
            } else if (id == R.id.chipDiffMedium) {
                selectedDifficulty = Difficulty.MEDIUM;
            } else if (id == R.id.chipDiffHard) {
                selectedDifficulty = Difficulty.HARD;
            } else {
                selectedDifficulty = Difficulty.ALL;
            }
            adapter.updateCounts(buildCountsForDifficulty(selectedDifficulty));
        });
    }

    private Map<String, Integer> buildCountsForDifficulty(Difficulty diff) {
        Map<String, Integer> counts = new HashMap<>();
        for (Category c : Category.selectableCategories()) {
            counts.put(c.getId(), dbHelper.getQuestionCount(c.getId(), diff.getId()));
        }
        return counts;
    }
}
