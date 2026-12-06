package com.quizmaster.app.model;

/**
 * Leaderboard row representing a ranked quiz performance.
 */
public class LeaderboardEntry {
    private final int rank;
    private final String playerName;
    private final String categoryName;
    private final String difficultyLabel;
    private final int scorePoints;
    private final int correctCount;
    private final int totalQuestions;
    private final int accuracyPercent;
    private final boolean currentUser;

    public LeaderboardEntry(int rank,
                            String playerName,
                            String categoryName,
                            String difficultyLabel,
                            int scorePoints,
                            int correctCount,
                            int totalQuestions,
                            int accuracyPercent,
                            boolean currentUser) {
        this.rank = rank;
        this.playerName = playerName;
        this.categoryName = categoryName;
        this.difficultyLabel = difficultyLabel;
        this.scorePoints = scorePoints;
        this.correctCount = correctCount;
        this.totalQuestions = totalQuestions;
        this.accuracyPercent = accuracyPercent;
        this.currentUser = currentUser;
    }

    public int getRank() {
        return rank;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDifficultyLabel() {
        return difficultyLabel;
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getAccuracyPercent() {
        return accuracyPercent;
    }

    public boolean isCurrentUser() {
        return currentUser;
    }
}
