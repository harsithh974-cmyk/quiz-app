package com.quizmaster.app.model;

import java.io.Serializable;

/**
 * Unlockable achievement badge metadata and unlock state.
 */
public class AchievementBadge implements Serializable {
    private final String id;
    private final String title;
    private final String description;
    private final String iconEmoji;
    private final boolean unlocked;
    private final long unlockedAtMillis;

    public AchievementBadge(String id,
                            String title,
                            String description,
                            String iconEmoji,
                            boolean unlocked,
                            long unlockedAtMillis) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconEmoji = iconEmoji;
        this.unlocked = unlocked;
        this.unlockedAtMillis = unlockedAtMillis;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getIconEmoji() {
        return iconEmoji;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public long getUnlockedAtMillis() {
        return unlockedAtMillis;
    }
}
