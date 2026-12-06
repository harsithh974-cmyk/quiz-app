package com.quizmaster.app;

import com.quizmaster.app.engine.ScoreCalculator;
import com.quizmaster.app.model.Difficulty;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ScoreCalculatorTest {

    @Test
    public void incorrectAnswerAlwaysScoresZero() {
        int pts = ScoreCalculator.calculateQuestionPoints(false, Difficulty.HARD.getId(), 20, 20, true, 5);
        assertEquals(0, pts);
    }

    @Test
    public void difficultyMultipliersScaleBasePointsCorrectly() {
        int easy = ScoreCalculator.calculateQuestionPoints(true, Difficulty.EASY.getId(), 0, 20, false, 1);
        int medium = ScoreCalculator.calculateQuestionPoints(true, Difficulty.MEDIUM.getId(), 0, 20, false, 1);
        int hard = ScoreCalculator.calculateQuestionPoints(true, Difficulty.HARD.getId(), 0, 20, false, 1);

        assertEquals(100, easy);
        assertEquals(125, medium);
        assertEquals(150, hard);
    }

    @Test
    public void speedAndStreakBonusesAreAppliedAndCapped() {
        int fastWithStreak = ScoreCalculator.calculateQuestionPoints(
                true, Difficulty.EASY.getId(), 20, 20, true, 10);
        // 100 base + 40 max speed + 60 max streak = 200
        assertEquals(200, fastWithStreak);
    }

    @Test
    public void accuracyAndGradesWorkCorrectly() {
        assertEquals(90, ScoreCalculator.calculateAccuracyPercent(9, 10));
        assertEquals(0, ScoreCalculator.calculateAccuracyPercent(0, 0));
        assertTrue(ScoreCalculator.getPerformanceGrade(100).contains("Grandmaster"));
        assertTrue(ScoreCalculator.getPerformanceGrade(75).contains("Mastery"));
        assertTrue(ScoreCalculator.getPerformanceGrade(50).contains("Solid"));
        assertTrue(ScoreCalculator.getPerformanceGrade(30).contains("Practicing"));
    }
}
