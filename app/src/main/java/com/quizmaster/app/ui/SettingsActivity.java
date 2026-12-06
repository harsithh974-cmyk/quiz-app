package com.quizmaster.app.ui;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.quizmaster.app.R;
import com.quizmaster.app.data.QuizDatabaseHelper;
import com.quizmaster.app.data.SettingsManager;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;

/**
 * Screen 7: Settings Screen for player profile, countdown timer, difficulty defaults,
 * feedback toggles, and SQLite progress reset.
 */
public class SettingsActivity extends AppCompatActivity {

    private SettingsManager settingsManager;
    private QuizDatabaseHelper dbHelper;

    private TextInputEditText etPlayerName;
    private MaterialSwitch switchTimerEnabled;
    private ChipGroup chipGroupTimerDuration;
    private ChipGroup chipGroupDefaultDiff;
    private MaterialSwitch switchShuffleOptions;
    private MaterialSwitch switchSoundEnabled;
    private MaterialSwitch switchVibrationEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        settingsManager = new SettingsManager(this);
        dbHelper = QuizDatabaseHelper.getInstance(this);

        ImageButton btnBack = findViewById(R.id.btnBackSettings);
        btnBack.setOnClickListener(v -> finish());

        etPlayerName = findViewById(R.id.etSettingsPlayerName);
        switchTimerEnabled = findViewById(R.id.switchTimerEnabled);
        chipGroupTimerDuration = findViewById(R.id.chipGroupTimerDuration);
        chipGroupDefaultDiff = findViewById(R.id.chipGroupDefaultDiff);
        switchShuffleOptions = findViewById(R.id.switchShuffleOptions);
        switchSoundEnabled = findViewById(R.id.switchSoundEnabled);
        switchVibrationEnabled = findViewById(R.id.switchVibrationEnabled);

        TextView tvDbStatus = findViewById(R.id.tvDbStatus);
        int totalQs = dbHelper.getQuestionCount(Category.ALL_MIXED.getId(), Difficulty.ALL.getId());
        tvDbStatus.setText(totalQs + " curated questions stored locally in SQLite.");

        loadCurrentPreferences();

        MaterialButton btnSave = findViewById(R.id.btnSaveSettings);
        btnSave.setOnClickListener(v -> savePreferences());

        MaterialButton btnReset = findViewById(R.id.btnResetProgress);
        btnReset.setOnClickListener(v -> confirmResetProgress());
    }

    private void loadCurrentPreferences() {
        etPlayerName.setText(settingsManager.getPlayerName());
        switchTimerEnabled.setChecked(settingsManager.isTimerEnabled());
        switchShuffleOptions.setChecked(settingsManager.isShuffleOptions());
        switchSoundEnabled.setChecked(settingsManager.isSoundEnabled());
        switchVibrationEnabled.setChecked(settingsManager.isVibrationEnabled());

        int seconds = settingsManager.getTimerSeconds();
        if (seconds <= 15) {
            chipGroupTimerDuration.check(R.id.chipTimer15);
        } else if (seconds >= 30) {
            chipGroupTimerDuration.check(R.id.chipTimer30);
        } else {
            chipGroupTimerDuration.check(R.id.chipTimer20);
        }

        Difficulty diff = settingsManager.getDefaultDifficulty();
        switch (diff) {
            case EASY:
                chipGroupDefaultDiff.check(R.id.chipSettingsDiffEasy);
                break;
            case MEDIUM:
                chipGroupDefaultDiff.check(R.id.chipSettingsDiffMedium);
                break;
            case HARD:
                chipGroupDefaultDiff.check(R.id.chipSettingsDiffHard);
                break;
            case ALL:
            default:
                chipGroupDefaultDiff.check(R.id.chipSettingsDiffAll);
                break;
        }
    }

    private void savePreferences() {
        String name = etPlayerName.getText() != null
                ? etPlayerName.getText().toString().trim()
                : "";
        settingsManager.setPlayerName(name);
        settingsManager.setTimerEnabled(switchTimerEnabled.isChecked());
        settingsManager.setShuffleOptions(switchShuffleOptions.isChecked());
        settingsManager.setSoundEnabled(switchSoundEnabled.isChecked());
        settingsManager.setVibrationEnabled(switchVibrationEnabled.isChecked());

        int timerChip = chipGroupTimerDuration.getCheckedChipId();
        if (timerChip == R.id.chipTimer15) {
            settingsManager.setTimerSeconds(15);
        } else if (timerChip == R.id.chipTimer30) {
            settingsManager.setTimerSeconds(30);
        } else {
            settingsManager.setTimerSeconds(20);
        }

        int diffChip = chipGroupDefaultDiff.getCheckedChipId();
        if (diffChip == R.id.chipSettingsDiffEasy) {
            settingsManager.setDefaultDifficulty(Difficulty.EASY);
        } else if (diffChip == R.id.chipSettingsDiffMedium) {
            settingsManager.setDefaultDifficulty(Difficulty.MEDIUM);
        } else if (diffChip == R.id.chipSettingsDiffHard) {
            settingsManager.setDefaultDifficulty(Difficulty.HARD);
        } else {
            settingsManager.setDefaultDifficulty(Difficulty.ALL);
        }

        Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmResetProgress() {
        new AlertDialog.Builder(this)
                .setTitle("Reset History & Stats?")
                .setMessage("This will erase your quiz history, personal leaderboard entries, and achievement progress. The 150-question bank will remain intact.")
                .setPositiveButton("Reset", (dialog, which) -> {
                    dbHelper.clearUserProgress();
                    Toast.makeText(this, "Progress cleared.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
