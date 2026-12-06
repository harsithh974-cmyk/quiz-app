package com.quizmaster.app.engine;

import com.quizmaster.app.model.AchievementBadge;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.QuizAttempt;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Evaluates achievement badge unlock conditions after each completed quiz.
 */
public final class AchievementEngine {
    public static final String BADGE_FIRST_QUIZ = "first_quiz";
    public static final String BADGE_PERFECT_10 = "perfect_10";
    public static final String BADGE_HOT_STREAK = "hot_streak_5";
    public static final String BADGE_SPEED_DEMON = "speed_demon";
    public static final String BADGE_HARD_HERO = "hard_hero";
    public static final String BADGE_VETERAN = "veteran_5";
    public static final String BADGE_SCHOLAR = "scholar_80";
    public static final String BADGE_EXPLORER = "category_explorer";

    private AchievementEngine() {
    }

    public static List<AchievementBadge> defaultCatalog() {
        List<AchievementBadge> list = new ArrayList<>();
        list.add(new AchievementBadge(BADGE_FIRST_QUIZ, "First Steps", "Complete your very first 10-question quiz.", "🚀", false, 0));
        list.add(new AchievementBadge(BADGE_PERFECT_10, "Perfect 10", "Score 10 out of 10 on any quiz.", "💎", false, 0));
        list.add(new AchievementBadge(BADGE_HOT_STREAK, "On Fire", "Reach a 5-question correct streak in one round.", "🔥", false, 0));
        list.add(new AchievementBadge(BADGE_SPEED_DEMON, "Lightning Mind", "Finish a timed quiz with 7+ correct in under 90s.", "⚡", false, 0));
        list.add(new AchievementBadge(BADGE_HARD_HERO, "Hard Mode Hero", "Score 70% or higher on Hard difficulty.", "🛡️", false, 0));
        list.add(new AchievementBadge(BADGE_VETERAN, "Quiz Veteran", "Complete 5 quizzes in total.", "🏆", false, 0));
        list.add(new AchievementBadge(BADGE_SCHOLAR, "Honor Scholar", "Maintain an 80%+ score on at least 3 quizzes.", "🎓", false, 0));
        list.add(new AchievementBadge(BADGE_EXPLORER, "Polymath", "Play quizzes across at least 3 different categories.", "🧭", false, 0));
        return list;
    }

    /**
     * Returns badge IDs newly unlocked by the latest attempt given cumulative history metrics.
     */
    public static List<String> evaluateNewlyUnlocked(QuizAttempt latest,
                                                     int totalQuizzesCompleted,
                                                     int highAccuracyQuizzesCount,
                                                     int distinctCategoriesPlayed,
                                                     Set<String> alreadyUnlockedIds) {
        List<String> unlockedNow = new ArrayList<>();

        checkAndAdd(BADGE_FIRST_QUIZ, totalQuizzesCompleted >= 1, alreadyUnlockedIds, unlockedNow);
        checkAndAdd(BADGE_PERFECT_10, latest.getCorrectCount() == latest.getTotalQuestions() && latest.getTotalQuestions() >= 10, alreadyUnlockedIds, unlockedNow);
        checkAndAdd(BADGE_HOT_STREAK, latest.getMaxStreak() >= 5, alreadyUnlockedIds, unlockedNow);
        checkAndAdd(BADGE_SPEED_DEMON, latest.getCorrectCount() >= 7 && latest.getDurationSeconds() <= 90, alreadyUnlockedIds, unlockedNow);
        checkAndAdd(BADGE_HARD_HERO, Difficulty.HARD.getId().equalsIgnoreCase(latest.getDifficultyId()) && latest.getAccuracyPercent() >= 70, alreadyUnlockedIds, unlockedNow);
        checkAndAdd(BADGE_VETERAN, totalQuizzesCompleted >= 5, alreadyUnlockedIds, unlockedNow);
        checkAndAdd(BADGE_SCHOLAR, highAccuracyQuizzesCount >= 3, alreadyUnlockedIds, unlockedNow);
        checkAndAdd(BADGE_EXPLORER, distinctCategoriesPlayed >= 3, alreadyUnlockedIds, unlockedNow);

        return unlockedNow;
    }

    private static void checkAndAdd(String id, boolean condition, Set<String> alreadyUnlocked, List<String> out) {
        if (condition && !alreadyUnlocked.contains(id)) {
            out.add(id);
        }
    }
}
