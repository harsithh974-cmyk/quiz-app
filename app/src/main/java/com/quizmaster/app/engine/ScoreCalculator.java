package com.quizmaster.app.engine;

import com.quizmaster.app.model.Difficulty;

/**
 * Pure Java scoring calculator combining accuracy, difficulty multiplier, speed bonus, and streak bonus.
 */
public final class ScoreCalculator {
    public static final int BASE_POINTS_PER_CORRECT = 100;
    public static final int MAX_SPEED_BONUS = 40;
    public static final int STREAK_BONUS_STEP = 15;
    public static final int MAX_STREAK_BONUS = 60;

    private ScoreCalculator() {
    }

    public static int calculateQuestionPoints(boolean isCorrect,
                                              String difficultyId,
                                              int remainingSeconds,
                                              int totalTimerSeconds,
                                              boolean timerEnabled,
                                              int newStreakCount) {
        if (!isCorrect) {
            return 0;
        }
        Difficulty difficulty = Difficulty.fromId(difficultyId);
        double base = BASE_POINTS_PER_CORRECT * difficulty.getScoreMultiplier();

        int speedBonus = 0;
        if (timerEnabled && totalTimerSeconds > 0 && remainingSeconds > 0) {
            double ratio = Math.min(1.0, (double) remainingSeconds / totalTimerSeconds);
            speedBonus = (int) Math.round(MAX_SPEED_BONUS * ratio);
        }

        int streakBonus = 0;
        if (newStreakCount >= 2) {
            streakBonus = Math.min(MAX_STREAK_BONUS, (newStreakCount - 1) * STREAK_BONUS_STEP);
        }

        return (int) Math.round(base) + speedBonus + streakBonus;
    }

    public static int calculateAccuracyPercent(int correctCount, int totalQuestions) {
        if (totalQuestions <= 0) {
            return 0;
        }
        return (int) Math.round((correctCount * 100.0) / totalQuestions);
    }

    public static String getPerformanceGrade(int accuracyPercent) {
        if (accuracyPercent >= 90) {
            return "Grandmaster!";
        } else if (accuracyPercent >= 70) {
            return "Great Mastery!";
        } else if (accuracyPercent >= 50) {
            return "Solid Effort!";
        } else {
            return "Keep Practicing!";
        }
    }
}
