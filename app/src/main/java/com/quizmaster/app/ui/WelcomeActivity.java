package com.quizmaster.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.quizmaster.app.R;
import com.quizmaster.app.data.QuizDatabaseHelper;
import com.quizmaster.app.data.SettingsManager;

/**
 * Screen 1: Welcome Screen with QuizMaster branding and player name setup.
 */
public class WelcomeActivity extends AppCompatActivity {

    private SettingsManager settingsManager;
    private TextInputEditText etPlayerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        settingsManager = new SettingsManager(this);
        // Seed SQLite question bank early so quizzes launch instantaneously
        QuizDatabaseHelper.getInstance(this).ensureQuestionBankSeeded();

        ImageView logo = findViewById(R.id.ivWelcomeLogo);
        logo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));

        etPlayerName = findViewById(R.id.etPlayerName);
        if (settingsManager.hasSeenWelcome()) {
            etPlayerName.setText(settingsManager.getPlayerName());
        }

        MaterialButton btnGetStarted = findViewById(R.id.btnGetStarted);
        if (settingsManager.hasSeenWelcome()) {
            btnGetStarted.setText(R.string.continue_as);
        }

        btnGetStarted.setOnClickListener(v -> {
            String entered = etPlayerName.getText() != null
                    ? etPlayerName.getText().toString().trim()
                    : "";
            if (!entered.isEmpty()) {
                settingsManager.setPlayerName(entered);
            } else if (!settingsManager.hasSeenWelcome()) {
                settingsManager.setPlayerName(getString(R.string.default_player_name));
            }
            settingsManager.setWelcomeSeen(true);

            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });
    }
}
