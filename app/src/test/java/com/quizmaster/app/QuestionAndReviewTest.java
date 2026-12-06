package com.quizmaster.app;

import com.quizmaster.app.engine.AchievementEngine;
import com.quizmaster.app.engine.AnswerReviewFilter;
import com.quizmaster.app.model.AnsweredQuestion;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.Question;
import com.quizmaster.app.model.QuizAttempt;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class QuestionAndReviewTest {

    @Test
    public void shufflingOptionsPreservesCorrectOptionText() {
        Question original = new Question(
                1L,
                Category.SCIENCE.getId(),
                Difficulty.EASY.getId(),
                "What planet is known as the Red Planet?",
                Arrays.asList("Venus", "Mars", "Jupiter", "Mercury"),
                1,
                "Iron oxide gives Mars its color."
        );

        Random random = new Random(42L);
        for (int i = 0; i < 30; i++) {
            Question shuffled = original.withShuffledOptions(random);
            assertEquals(4, shuffled.getOptions().size());
            assertEquals("Mars", shuffled.getCorrectOptionText());
            assertTrue(shuffled.isCorrectOption(shuffled.getCorrectIndex()));
        }
    }

    @Test
    public void answerReviewFilterSeparatesIncorrectAndCorrect() {
        Question q1 = new Question(1, "science", "easy", "Q1",
                Arrays.asList("A", "B", "C", "D"), 0, "Exp1");
        Question q2 = new Question(2, "science", "easy", "Q2",
                Arrays.asList("A", "B", "C", "D"), 1, "Exp2");
        Question q3 = new Question(3, "science", "easy", "Q3",
                Arrays.asList("A", "B", "C", "D"), 2, "Exp3");

        List<AnsweredQuestion> answers = Arrays.asList(
                new AnsweredQuestion(q1, 0, true, 120, 4),
                new AnsweredQuestion(q2, 0, false, 0, 8),
                new AnsweredQuestion(q3, AnsweredQuestion.UNANSWERED_TIMEOUT, false, 0, 20)
        );

        assertEquals(3, AnswerReviewFilter.filter(answers, AnswerReviewFilter.Mode.ALL).size());
        assertEquals(2, AnswerReviewFilter.filter(answers, AnswerReviewFilter.Mode.INCORRECT).size());
        assertEquals(1, AnswerReviewFilter.filter(answers, AnswerReviewFilter.Mode.CORRECT).size());
    }

    @Test
    public void achievementEngineUnlocksEarnedBadgesWithoutDuplicates() {
        QuizAttempt perfectHard = new QuizAttempt(
                1L, "Harsith", "science", "Science & Nature", "hard",
                10, 10, 1650, 100, 10, 75, System.currentTimeMillis(), Collections.emptyList()
        );

        Set<String> alreadyUnlocked = new HashSet<>();
        alreadyUnlocked.add(AchievementEngine.BADGE_FIRST_QUIZ);

        List<String> newlyUnlocked = AchievementEngine.evaluateNewlyUnlocked(
                perfectHard, 5, 3, 3, alreadyUnlocked);

        assertFalse(newlyUnlocked.contains(AchievementEngine.BADGE_FIRST_QUIZ));
        assertTrue(newlyUnlocked.contains(AchievementEngine.BADGE_PERFECT_10));
        assertTrue(newlyUnlocked.contains(AchievementEngine.BADGE_HOT_STREAK));
        assertTrue(newlyUnlocked.contains(AchievementEngine.BADGE_SPEED_DEMON));
        assertTrue(newlyUnlocked.contains(AchievementEngine.BADGE_HARD_HERO));
        assertTrue(newlyUnlocked.contains(AchievementEngine.BADGE_VETERAN));
        assertTrue(newlyUnlocked.contains(AchievementEngine.BADGE_SCHOLAR));
        assertTrue(newlyUnlocked.contains(AchievementEngine.BADGE_EXPLORER));
    }
}
