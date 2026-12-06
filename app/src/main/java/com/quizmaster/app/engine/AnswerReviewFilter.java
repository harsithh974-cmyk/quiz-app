package com.quizmaster.app.engine;

import com.quizmaster.app.model.AnsweredQuestion;

import java.util.ArrayList;
import java.util.List;

/**
 * Filters answered quiz questions for the Answer Review screen.
 */
public final class AnswerReviewFilter {
    public enum Mode {
        INCORRECT,
        ALL,
        CORRECT
    }

    private AnswerReviewFilter() {
    }

    public static List<AnsweredQuestion> filter(List<AnsweredQuestion> source, Mode mode) {
        if (source == null || source.isEmpty()) {
            return new ArrayList<>();
        }
        if (mode == Mode.ALL) {
            return new ArrayList<>(source);
        }
        List<AnsweredQuestion> result = new ArrayList<>();
        for (AnsweredQuestion item : source) {
            if (mode == Mode.INCORRECT && !item.isCorrect()) {
                result.add(item);
            } else if (mode == Mode.CORRECT && item.isCorrect()) {
                result.add(item);
            }
        }
        return result;
    }
}
