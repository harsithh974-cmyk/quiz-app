package com.quizmaster.app.engine;

import com.quizmaster.app.model.AnsweredQuestion;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.Question;
import com.quizmaster.app.model.QuizAttempt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Stateful quiz controller managing a 10-question round.
 * Strictly prevents multiple submissions for the same question.
 */
public class QuizSession {
    public static final int STANDARD_QUESTION_COUNT = 10;

    public static class SubmissionOutcome {
        private final boolean accepted;
        private final AnsweredQuestion answeredQuestion;
        private final int currentStreak;

        public SubmissionOutcome(boolean accepted, AnsweredQuestion answeredQuestion, int currentStreak) {
            this.accepted = accepted;
            this.answeredQuestion = answeredQuestion;
            this.currentStreak = currentStreak;
        }

        public boolean isAccepted() {
            return accepted;
        }

        public AnsweredQuestion getAnsweredQuestion() {
            return answeredQuestion;
        }

        public int getCurrentStreak() {
            return currentStreak;
        }
    }

    private final String playerName;
    private final Category category;
    private final Difficulty difficulty;
    private final List<Question> questions;
    private final boolean timerEnabled;
    private final int timerSeconds;
    private final long startedAtMillis;

    private final List<AnsweredQuestion> answeredQuestions = new ArrayList<>();
    private final Set<Integer> submittedIndices = new HashSet<>();

    private int currentIndex = 0;
    private int correctCount = 0;
    private int totalScorePoints = 0;
    private int currentStreak = 0;
    private int maxStreak = 0;
    private int totalElapsedSeconds = 0;

    public QuizSession(String playerName,
                       Category category,
                       Difficulty difficulty,
                       List<Question> questions,
                       boolean timerEnabled,
                       int timerSeconds) {
        if (questions == null || questions.size() != STANDARD_QUESTION_COUNT) {
            throw new IllegalArgumentException(
                    "Standard quiz requires exactly " + STANDARD_QUESTION_COUNT + " questions.");
        }
        for (Question q : questions) {
            if (q.getOptions().size() != 4) {
                throw new IllegalArgumentException("Every question must have 4 options.");
            }
        }
        this.playerName = playerName;
        this.category = category;
        this.difficulty = difficulty;
        this.questions = Collections.unmodifiableList(new ArrayList<>(questions));
        this.timerEnabled = timerEnabled;
        this.timerSeconds = timerSeconds;
        this.startedAtMillis = System.currentTimeMillis();
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getCurrentQuestionNumber() {
        return currentIndex + 1;
    }

    public Question getCurrentQuestion() {
        return questions.get(currentIndex);
    }

    public boolean isCurrentQuestionSubmitted() {
        return submittedIndices.contains(currentIndex);
    }

    public boolean isLastQuestion() {
        return currentIndex >= questions.size() - 1;
    }

    public boolean isCompleted() {
        return answeredQuestions.size() == questions.size();
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getTotalScorePoints() {
        return totalScorePoints;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public int getMaxStreak() {
        return maxStreak;
    }

    public Category getCategory() {
        return category;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public List<AnsweredQuestion> getAnsweredQuestions() {
        return Collections.unmodifiableList(answeredQuestions);
    }

    /**
     * Evaluates and locks the answer for the active question.
     * Any repeat call for the same question index is rejected without modifying score or history.
     */
    public SubmissionOutcome submitAnswer(int selectedIndex, int remainingSeconds) {
        if (submittedIndices.contains(currentIndex)) {
            return new SubmissionOutcome(false, null, currentStreak);
        }
        if (selectedIndex != AnsweredQuestion.UNANSWERED_TIMEOUT
                && (selectedIndex < 0 || selectedIndex >= 4)) {
            throw new IllegalArgumentException("Selected option index must be 0..3 or UNANSWERED_TIMEOUT.");
        }

        submittedIndices.add(currentIndex);
        Question question = getCurrentQuestion();
        boolean isCorrect = question.isCorrectOption(selectedIndex);

        if (isCorrect) {
            correctCount++;
            currentStreak++;
            if (currentStreak > maxStreak) {
                maxStreak = currentStreak;
            }
        } else {
            currentStreak = 0;
        }

        int timeTaken = timerEnabled
                ? Math.max(1, timerSeconds - Math.max(0, remainingSeconds))
                : 0;
        totalElapsedSeconds += timeTaken;

        int points = ScoreCalculator.calculateQuestionPoints(
                isCorrect,
                question.getDifficultyId(),
                remainingSeconds,
                timerSeconds,
                timerEnabled,
                currentStreak
        );
        totalScorePoints += points;

        AnsweredQuestion record = new AnsweredQuestion(
                question,
                selectedIndex,
                isCorrect,
                points,
                timeTaken
        );
        answeredQuestions.add(record);
        return new SubmissionOutcome(true, record, currentStreak);
    }

    public SubmissionOutcome submitTimeout() {
        return submitAnswer(AnsweredQuestion.UNANSWERED_TIMEOUT, 0);
    }

    /**
     * Moves to the next question only if the current question has been submitted and is not the last.
     */
    public boolean advanceToNextQuestion() {
        if (!isCurrentQuestionSubmitted() || isLastQuestion()) {
            return false;
        }
        currentIndex++;
        return true;
    }

    public QuizAttempt buildFinalAttempt() {
        int accuracy = ScoreCalculator.calculateAccuracyPercent(correctCount, getTotalQuestions());
        int wallDuration = (int) Math.max(1, (System.currentTimeMillis() - startedAtMillis) / 1000L);
        int duration = timerEnabled && totalElapsedSeconds > 0 ? totalElapsedSeconds : wallDuration;

        return new QuizAttempt(
                0L,
                playerName,
                category.getId(),
                category.getDisplayName(),
                difficulty.getId(),
                getTotalQuestions(),
                correctCount,
                totalScorePoints,
                accuracy,
                maxStreak,
                duration,
                System.currentTimeMillis(),
                answeredQuestions
        );
    }
}
