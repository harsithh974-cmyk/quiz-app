package com.quizmaster.app.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Immutable multiple-choice question with exactly 4 options and an explanation.
 */
public class Question implements Serializable {
    private final long id;
    private final String categoryId;
    private final String difficultyId;
    private final String questionText;
    private final List<String> options;
    private final int correctIndex;
    private final String explanation;

    public Question(long id,
                    String categoryId,
                    String difficultyId,
                    String questionText,
                    List<String> options,
                    int correctIndex,
                    String explanation) {
        if (options == null || options.size() != 4) {
            throw new IllegalArgumentException("Every question must have exactly 4 answer options.");
        }
        if (correctIndex < 0 || correctIndex >= 4) {
            throw new IllegalArgumentException("correctIndex must be between 0 and 3.");
        }
        this.id = id;
        this.categoryId = categoryId;
        this.difficultyId = difficultyId;
        this.questionText = questionText;
        this.options = Collections.unmodifiableList(new ArrayList<>(options));
        this.correctIndex = correctIndex;
        this.explanation = explanation == null ? "" : explanation;
    }

    public long getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getDifficultyId() {
        return difficultyId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public String getCorrectOptionText() {
        return options.get(correctIndex);
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isCorrectOption(int selectedIndex) {
        return selectedIndex == correctIndex;
    }

    /**
     * Returns a copy of this question with options randomly reordered and correctIndex updated accurately.
     */
    public Question withShuffledOptions(Random random) {
        List<Integer> order = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            order.add(i);
        }
        Collections.shuffle(order, random);

        List<String> shuffledOptions = new ArrayList<>(4);
        int newCorrectIndex = 0;
        for (int newIdx = 0; newIdx < 4; newIdx++) {
            int originalIdx = order.get(newIdx);
            shuffledOptions.add(options.get(originalIdx));
            if (originalIdx == correctIndex) {
                newCorrectIndex = newIdx;
            }
        }
        return new Question(id, categoryId, difficultyId, questionText, shuffledOptions, newCorrectIndex, explanation);
    }
}
