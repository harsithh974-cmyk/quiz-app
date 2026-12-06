package com.quizmaster.app.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a completed 10-question quiz attempt stored in SQLite history.
 */
public class QuizAttempt implements Serializable {
    private final long id;
    private final String playerName;
    private final String categoryId;
    private final String categoryName;
    private final String difficultyId;
    private final int totalQuestions;
    private final int correctCount;
    private final int scorePoints;
    private final int accuracyPercent;
    private final int maxStreak;
    private final int durationSeconds;
    private final long timestampMillis;
    private final List<AnsweredQuestion> answers;

    public QuizAttempt(long id,
                       String playerName,
                       String categoryId,
                       String categoryName,
                       String difficultyId,
                       int totalQuestions,
                       int correctCount,
                       int scorePoints,
                       int accuracyPercent,
                       int maxStreak,
                       int durationSeconds,
                       long timestampMillis,
                       List<AnsweredQuestion> answers) {
        this.id = id;
        this.playerName = playerName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.difficultyId = difficultyId;
        this.totalQuestions = totalQuestions;
        this.correctCount = correctCount;
        this.scorePoints = scorePoints;
        this.accuracyPercent = accuracyPercent;
        this.maxStreak = maxStreak;
        this.durationSeconds = durationSeconds;
        this.timestampMillis = timestampMillis;
        this.answers = answers == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(answers));
    }

    public long getId() {
        return id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDifficultyId() {
        return difficultyId;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getIncorrectCount() {
        return Math.max(0, totalQuestions - correctCount);
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public int getAccuracyPercent() {
        return accuracyPercent;
    }

    public int getMaxStreak() {
        return maxStreak;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public List<AnsweredQuestion> getAnswers() {
        return answers;
    }
}
