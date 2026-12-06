package com.quizmaster.app;

import com.quizmaster.app.engine.QuizSession;
import com.quizmaster.app.model.AnsweredQuestion;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.Question;
import com.quizmaster.app.model.QuizAttempt;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class QuizSessionTest {

    private List<Question> createSampleQuestions(int count) {
        List<Question> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            list.add(new Question(
                    i,
                    Category.SCIENCE.getId(),
                    Difficulty.MEDIUM.getId(),
                    "Sample question " + i,
                    Arrays.asList("Option 0", "Option 1", "Option 2", "Option 3"),
                    i % 4,
                    "Explanation " + i
            ));
        }
        return list;
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsFewerThanTenQuestions() {
        new QuizSession("Tester", Category.SCIENCE, Difficulty.MEDIUM, createSampleQuestions(9), true, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsMoreThanTenQuestions() {
        new QuizSession("Tester", Category.SCIENCE, Difficulty.MEDIUM, createSampleQuestions(11), true, 20);
    }

    @Test
    public void preventsMultipleSubmissionsForSameQuestion() {
        QuizSession session = new QuizSession(
                "Harsith", Category.SCIENCE, Difficulty.MEDIUM, createSampleQuestions(10), true, 20);

        int correctIdx = session.getCurrentQuestion().getCorrectIndex();
        QuizSession.SubmissionOutcome first = session.submitAnswer(correctIdx, 15);
        assertTrue(first.isAccepted());
        assertTrue(first.getAnsweredQuestion().isCorrect());
        int scoreAfterFirst = session.getTotalScorePoints();
        assertTrue(scoreAfterFirst > 0);
        assertEquals(1, session.getCorrectCount());
        assertEquals(1, session.getAnsweredQuestions().size());

        // Attempt duplicate submission (wrong or right) on the same question
        int wrongIdx = (correctIdx + 1) % 4;
        QuizSession.SubmissionOutcome duplicate = session.submitAnswer(wrongIdx, 10);
        assertFalse(duplicate.isAccepted());
        assertNull(duplicate.getAnsweredQuestion());

        // State must remain completely unchanged
        assertEquals(scoreAfterFirst, session.getTotalScorePoints());
        assertEquals(1, session.getCorrectCount());
        assertEquals(1, session.getAnsweredQuestions().size());
        assertEquals(1, session.getCurrentStreak());
    }

    @Test
    public void cannotAdvanceWithoutSubmittingCurrentQuestion() {
        QuizSession session = new QuizSession(
                "Harsith", Category.TECH, Difficulty.EASY, createSampleQuestions(10), false, 20);

        assertFalse(session.advanceToNextQuestion());
        assertEquals(0, session.getCurrentIndex());
    }

    @Test
    public void fullTenQuestionFlowCalculatesScoreAndAccuracyAccurately() {
        QuizSession session = new QuizSession(
                "Harsith", Category.ALL_MIXED, Difficulty.ALL, createSampleQuestions(10), true, 20);

        // Answer 7 right, 2 wrong, 1 timeout
        for (int i = 0; i < 10; i++) {
            Question q = session.getCurrentQuestion();
            if (i < 7) {
                assertTrue(session.submitAnswer(q.getCorrectIndex(), 18).isAccepted());
            } else if (i < 9) {
                int wrong = (q.getCorrectIndex() + 1) % 4;
                assertTrue(session.submitAnswer(wrong, 12).isAccepted());
            } else {
                QuizSession.SubmissionOutcome timeout = session.submitTimeout();
                assertTrue(timeout.isAccepted());
                assertTrue(timeout.getAnsweredQuestion().isTimedOut());
                // Late tap after timeout must be rejected
                assertFalse(session.submitAnswer(q.getCorrectIndex(), 0).isAccepted());
            }

            if (i < 9) {
                assertTrue(session.advanceToNextQuestion());
            } else {
                assertFalse(session.advanceToNextQuestion());
            }
        }

        assertTrue(session.isCompleted());
        QuizAttempt attempt = session.buildFinalAttempt();
        assertNotNull(attempt);
        assertEquals(10, attempt.getTotalQuestions());
        assertEquals(7, attempt.getCorrectCount());
        assertEquals(3, attempt.getIncorrectCount());
        assertEquals(70, attempt.getAccuracyPercent());
        assertEquals(7, attempt.getMaxStreak());
        assertEquals(10, attempt.getAnswers().size());
        assertTrue(attempt.getScorePoints() > 700);
    }
}
