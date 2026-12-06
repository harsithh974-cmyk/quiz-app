package com.quizmaster.app.model;

import java.io.Serializable;

/**
 * Captures the user's response and evaluation outcome for a single question in a quiz round.
 */
public class AnsweredQuestion implements Serializable {
    public static final int UNANSWERED_TIMEOUT = -1;

    private final Question question;
    private final int selectedIndex;
    private final boolean correct;
    private final int pointsEarned;
    private final int timeTakenSeconds;

    public AnsweredQuestion(Question question,
                            int selectedIndex,
                            boolean correct,
                            int pointsEarned,
                            int timeTakenSeconds) {
        this.question = question;
        this.selectedIndex = selectedIndex;
        this.correct = correct;
        this.pointsEarned = pointsEarned;
        this.timeTakenSeconds = timeTakenSeconds;
    }

    public Question getQuestion() {
        return question;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public boolean isTimedOut() {
        return selectedIndex == UNANSWERED_TIMEOUT;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getPointsEarned() {
        return pointsEarned;
    }

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public String getSelectedOptionText() {
        if (selectedIndex < 0 || selectedIndex >= question.getOptions().size()) {
            return "Timed Out (No Answer)";
        }
        return question.getOptions().get(selectedIndex);
    }
}
