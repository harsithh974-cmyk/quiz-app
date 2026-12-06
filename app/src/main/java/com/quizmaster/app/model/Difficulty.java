package com.quizmaster.app.model;

/**
 * Difficulty levels with associated score multipliers.
 */
public enum Difficulty {
    ALL("all", "Any Level", 1.0),
    EASY("easy", "Easy", 1.0),
    MEDIUM("medium", "Medium", 1.25),
    HARD("hard", "Hard", 1.5);

    private final String id;
    private final String displayName;
    private final double scoreMultiplier;

    Difficulty(String id, String displayName, double scoreMultiplier) {
        this.id = id;
        this.displayName = displayName;
        this.scoreMultiplier = scoreMultiplier;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getScoreMultiplier() {
        return scoreMultiplier;
    }

    public static Difficulty fromId(String id) {
        if (id == null) {
            return ALL;
        }
        for (Difficulty difficulty : values()) {
            if (difficulty.id.equalsIgnoreCase(id)) {
                return difficulty;
            }
        }
        return ALL;
    }
}
