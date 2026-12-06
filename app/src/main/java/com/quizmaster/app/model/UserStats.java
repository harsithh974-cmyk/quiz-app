package com.quizmaster.app.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated performance metrics across completed quiz attempts.
 */
public class UserStats {
    private final int totalQuizzes;
    private final int totalQuestions;
    private final int totalCorrect;
    private final int averageAccuracy;
    private final int bestScorePoints;
    private final int bestCorrectCount;
    private final int bestStreak;
    private final Map<String, Integer> categoryAccuracy;

    public UserStats(int totalQuizzes,
                     int totalQuestions,
                     int totalCorrect,
                     int averageAccuracy,
                     int bestScorePoints,
                     int bestCorrectCount,
                     int bestStreak,
                     Map<String, Integer> categoryAccuracy) {
        this.totalQuizzes = totalQuizzes;
        this.totalQuestions = totalQuestions;
        this.totalCorrect = totalCorrect;
        this.averageAccuracy = averageAccuracy;
        this.bestScorePoints = bestScorePoints;
        this.bestCorrectCount = bestCorrectCount;
        this.bestStreak = bestStreak;
        this.categoryAccuracy = categoryAccuracy == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(categoryAccuracy));
    }

    public int getTotalQuizzes() {
        return totalQuizzes;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getTotalCorrect() {
        return totalCorrect;
    }

    public int getAverageAccuracy() {
        return averageAccuracy;
    }

    public int getBestScorePoints() {
        return bestScorePoints;
    }

    public int getBestCorrectCount() {
        return bestCorrectCount;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public Map<String, Integer> getCategoryAccuracy() {
        return categoryAccuracy;
    }
}
