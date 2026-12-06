package com.quizmaster.app.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a quiz subject category with visual styling metadata.
 */
public enum Category {
    ALL_MIXED("all", "All Mixed", "A randomized blend across every subject", "#7C3AED", "#2563EB"),
    SCIENCE("science", "Science & Nature", "Physics, chemistry, biology, and cosmos", "#2563EB", "#06B6D4"),
    HISTORY("history", "History & Geography", "World civilizations, landmarks, and eras", "#6D28D9", "#EC4899"),
    TECH("tech", "Technology & Coding", "Computing, algorithms, web, and AI", "#4F46E5", "#0EA5E9"),
    MATH("math", "Mathematics & Logic", "Numbers, geometry, probability, and puzzles", "#7E22CE", "#4338CA"),
    ARTS("arts", "Arts & Literature", "Classic books, music, painting, and culture", "#9333EA", "#3B82F6");

    private final String id;
    private final String displayName;
    private final String description;
    private final String startColorHex;
    private final String endColorHex;

    Category(String id, String displayName, String description, String startColorHex, String endColorHex) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.startColorHex = startColorHex;
        this.endColorHex = endColorHex;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getStartColorHex() {
        return startColorHex;
    }

    public String getEndColorHex() {
        return endColorHex;
    }

    public static Category fromId(String id) {
        if (id == null) {
            return ALL_MIXED;
        }
        for (Category category : values()) {
            if (category.id.equalsIgnoreCase(id)) {
                return category;
            }
        }
        return ALL_MIXED;
    }

    public static List<Category> selectableCategories() {
        List<Category> list = new ArrayList<>();
        for (Category c : values()) {
            list.add(c);
        }
        return list;
    }

    public static List<Category> subjectCategories() {
        List<Category> list = new ArrayList<>();
        for (Category c : values()) {
            if (c != ALL_MIXED) {
                list.add(c);
            }
        }
        return list;
    }
}
