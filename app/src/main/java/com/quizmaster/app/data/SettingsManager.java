package com.quizmaster.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.quizmaster.app.model.Difficulty;

/**
 * Manages user preferences and settings backed by SharedPreferences.
 */
public class SettingsManager {
    private static final String PREFS_NAME = "quizmaster_prefs";

    private static final String KEY_PLAYER_NAME = "player_name";
    private static final String KEY_TIMER_ENABLED = "timer_enabled";
    private static final String KEY_TIMER_SECONDS = "timer_seconds";
    private static final String KEY_DEFAULT_DIFFICULTY = "default_difficulty";
    private static final String KEY_SHUFFLE_OPTIONS = "shuffle_options";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_VIBRATION_ENABLED = "vibration_enabled";
    private static final String KEY_WELCOME_SEEN = "welcome_seen";

    public static final int DEFAULT_TIMER_SECONDS = 20;

    private final SharedPreferences prefs;

    public SettingsManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getPlayerName() {
        String name = prefs.getString(KEY_PLAYER_NAME, "Challenger");
        if (name == null || name.trim().isEmpty()) {
            return "Challenger";
        }
        return name.trim();
    }

    public void setPlayerName(String name) {
        String clean = (name == null || name.trim().isEmpty()) ? "Challenger" : name.trim();
        prefs.edit().putString(KEY_PLAYER_NAME, clean).apply();
    }

    public boolean isTimerEnabled() {
        return prefs.getBoolean(KEY_TIMER_ENABLED, true);
    }

    public void setTimerEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_TIMER_ENABLED, enabled).apply();
    }

    public int getTimerSeconds() {
        return prefs.getInt(KEY_TIMER_SECONDS, DEFAULT_TIMER_SECONDS);
    }

    public void setTimerSeconds(int seconds) {
        int clamped = Math.max(10, Math.min(60, seconds));
        prefs.edit().putInt(KEY_TIMER_SECONDS, clamped).apply();
    }

    public Difficulty getDefaultDifficulty() {
        String id = prefs.getString(KEY_DEFAULT_DIFFICULTY, Difficulty.ALL.getId());
        return Difficulty.fromId(id);
    }

    public void setDefaultDifficulty(Difficulty difficulty) {
        prefs.edit().putString(KEY_DEFAULT_DIFFICULTY, difficulty.getId()).apply();
    }

    public boolean isShuffleOptions() {
        return prefs.getBoolean(KEY_SHUFFLE_OPTIONS, true);
    }

    public void setShuffleOptions(boolean shuffle) {
        prefs.edit().putBoolean(KEY_SHUFFLE_OPTIONS, shuffle).apply();
    }

    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    public boolean isVibrationEnabled() {
        return prefs.getBoolean(KEY_VIBRATION_ENABLED, true);
    }

    public void setVibrationEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply();
    }

    public boolean hasSeenWelcome() {
        return prefs.getBoolean(KEY_WELCOME_SEEN, false);
    }

    public void setWelcomeSeen(boolean seen) {
        prefs.edit().putBoolean(KEY_WELCOME_SEEN, seen).apply();
    }
}
