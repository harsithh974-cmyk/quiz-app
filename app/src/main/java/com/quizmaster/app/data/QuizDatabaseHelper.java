package com.quizmaster.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.quizmaster.app.engine.AchievementEngine;
import com.quizmaster.app.model.AchievementBadge;
import com.quizmaster.app.model.AnsweredQuestion;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.LeaderboardEntry;
import com.quizmaster.app.model.Question;
import com.quizmaster.app.model.QuizAttempt;
import com.quizmaster.app.model.UserStats;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * SQLite persistence layer for the question bank, quiz history, answer review details,
 * leaderboard rankings, and unlockable achievement badges.
 */
public class QuizDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "quizmaster.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_QUESTIONS = "questions";
    private static final String TABLE_HISTORY = "quiz_history";
    private static final String TABLE_ANSWERS = "quiz_answers";
    private static final String TABLE_LEADERBOARD = "leaderboard";
    private static final String TABLE_ACHIEVEMENTS = "achievements";

    private static QuizDatabaseHelper instance;
    private final Context appContext;

    public static synchronized QuizDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new QuizDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private QuizDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_QUESTIONS + " ("
                + "id INTEGER PRIMARY KEY,"
                + "category TEXT NOT NULL,"
                + "difficulty TEXT NOT NULL,"
                + "question_text TEXT NOT NULL,"
                + "option_a TEXT NOT NULL,"
                + "option_b TEXT NOT NULL,"
                + "option_c TEXT NOT NULL,"
                + "option_d TEXT NOT NULL,"
                + "correct_index INTEGER NOT NULL,"
                + "explanation TEXT NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_HISTORY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "player_name TEXT NOT NULL,"
                + "category_id TEXT NOT NULL,"
                + "category_name TEXT NOT NULL,"
                + "difficulty_id TEXT NOT NULL,"
                + "total_questions INTEGER NOT NULL,"
                + "correct_count INTEGER NOT NULL,"
                + "score_points INTEGER NOT NULL,"
                + "accuracy_percent INTEGER NOT NULL,"
                + "max_streak INTEGER NOT NULL,"
                + "duration_seconds INTEGER NOT NULL,"
                + "timestamp_millis INTEGER NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_ANSWERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "attempt_id INTEGER NOT NULL,"
                + "question_order INTEGER NOT NULL,"
                + "question_id INTEGER NOT NULL,"
                + "category_id TEXT NOT NULL,"
                + "difficulty_id TEXT NOT NULL,"
                + "question_text TEXT NOT NULL,"
                + "option_a TEXT NOT NULL,"
                + "option_b TEXT NOT NULL,"
                + "option_c TEXT NOT NULL,"
                + "option_d TEXT NOT NULL,"
                + "correct_index INTEGER NOT NULL,"
                + "selected_index INTEGER NOT NULL,"
                + "is_correct INTEGER NOT NULL,"
                + "points_earned INTEGER NOT NULL,"
                + "time_taken_seconds INTEGER NOT NULL,"
                + "explanation TEXT NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_LEADERBOARD + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "player_name TEXT NOT NULL,"
                + "category_name TEXT NOT NULL,"
                + "difficulty_label TEXT NOT NULL,"
                + "score_points INTEGER NOT NULL,"
                + "correct_count INTEGER NOT NULL,"
                + "total_questions INTEGER NOT NULL,"
                + "accuracy_percent INTEGER NOT NULL,"
                + "timestamp_millis INTEGER NOT NULL,"
                + "is_current_user INTEGER NOT NULL DEFAULT 0"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_ACHIEVEMENTS + " ("
                + "id TEXT PRIMARY KEY,"
                + "title TEXT NOT NULL,"
                + "description TEXT NOT NULL,"
                + "icon_emoji TEXT NOT NULL,"
                + "unlocked INTEGER NOT NULL DEFAULT 0,"
                + "unlocked_at INTEGER NOT NULL DEFAULT 0"
                + ")");

        seedAchievements(db);
        seedLeaderboardRivals(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ANSWERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LEADERBOARD);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACHIEVEMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        onCreate(db);
    }

    /**
     * Ensures the 150-question JSON bank is populated into SQLite before querying.
     */
    public synchronized void ensureQuestionBankSeeded() {
        SQLiteDatabase db = getWritableDatabase();
        long count = 0;
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_QUESTIONS, null)) {
            if (c.moveToFirst()) {
                count = c.getLong(0);
            }
        }
        if (count > 0) {
            return;
        }

        List<Question> questions = QuestionBankLoader.loadFromAssets(appContext);
        db.beginTransaction();
        try {
            for (Question q : questions) {
                ContentValues cv = new ContentValues();
                cv.put("id", q.getId());
                cv.put("category", q.getCategoryId());
                cv.put("difficulty", q.getDifficultyId());
                cv.put("question_text", q.getQuestionText());
                cv.put("option_a", q.getOptions().get(0));
                cv.put("option_b", q.getOptions().get(1));
                cv.put("option_c", q.getOptions().get(2));
                cv.put("option_d", q.getOptions().get(3));
                cv.put("correct_index", q.getCorrectIndex());
                cv.put("explanation", q.getExplanation());
                db.insertOrThrow(TABLE_QUESTIONS, null, cv);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void seedAchievements(SQLiteDatabase db) {
        for (AchievementBadge badge : AchievementEngine.defaultCatalog()) {
            ContentValues cv = new ContentValues();
            cv.put("id", badge.getId());
            cv.put("title", badge.getTitle());
            cv.put("description", badge.getDescription());
            cv.put("icon_emoji", badge.getIconEmoji());
            cv.put("unlocked", 0);
            cv.put("unlocked_at", 0);
            db.insert(TABLE_ACHIEVEMENTS, null, cv);
        }
    }

    private void seedLeaderboardRivals(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        Object[][] rivals = {
                {"AstraNova", "Science & Nature", "Hard", 1620, 10, 10, 100, now - 86400000L * 4},
                {"QuantumRex", "Technology & Coding", "Hard", 1410, 9, 10, 90, now - 86400000L * 3},
                {"ByteWizard", "All Mixed", "Medium", 1245, 9, 10, 90, now - 86400000L * 2},
                {"VortexMind", "Mathematics & Logic", "Medium", 1080, 8, 10, 80, now - 86400000L},
                {"PixelSage", "History & Geography", "Easy", 920, 8, 10, 80, now - 3600000L * 10},
                {"NebulaCode", "Arts & Literature", "Easy", 760, 7, 10, 70, now - 3600000L * 4}
        };
        for (Object[] r : rivals) {
            ContentValues cv = new ContentValues();
            cv.put("player_name", (String) r[0]);
            cv.put("category_name", (String) r[1]);
            cv.put("difficulty_label", (String) r[2]);
            cv.put("score_points", (Integer) r[3]);
            cv.put("correct_count", (Integer) r[4]);
            cv.put("total_questions", (Integer) r[5]);
            cv.put("accuracy_percent", (Integer) r[6]);
            cv.put("timestamp_millis", (Long) r[7]);
            cv.put("is_current_user", 0);
            db.insert(TABLE_LEADERBOARD, null, cv);
        }
    }

    public int getQuestionCount(String categoryId, String difficultyId) {
        ensureQuestionBankSeeded();
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM " + TABLE_QUESTIONS + " WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (categoryId != null && !Category.ALL_MIXED.getId().equalsIgnoreCase(categoryId)) {
            sql.append(" AND category = ?");
            args.add(categoryId);
        }
        if (difficultyId != null && !Difficulty.ALL.getId().equalsIgnoreCase(difficultyId)) {
            sql.append(" AND difficulty = ?");
            args.add(difficultyId);
        }
        try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /**
     * Fetches a randomized list of exactly `count` (10) questions matching category & difficulty.
     */
    public List<Question> getRandomizedQuizQuestions(String categoryId,
                                                     String difficultyId,
                                                     int count,
                                                     boolean shuffleOptions) {
        ensureQuestionBankSeeded();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder sql = new StringBuilder("SELECT * FROM " + TABLE_QUESTIONS + " WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (categoryId != null && !Category.ALL_MIXED.getId().equalsIgnoreCase(categoryId)) {
            sql.append(" AND category = ?");
            args.add(categoryId);
        }
        if (difficultyId != null && !Difficulty.ALL.getId().equalsIgnoreCase(difficultyId)) {
            sql.append(" AND difficulty = ?");
            args.add(difficultyId);
        }

        List<Question> pool = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                pool.add(readQuestion(c));
            }
        }

        Random random = new Random();
        Collections.shuffle(pool, random);

        // Fallback if custom filter somehow had fewer than requested
        if (pool.size() < count) {
            try (Cursor c = db.rawQuery("SELECT * FROM " + TABLE_QUESTIONS, null)) {
                List<Question> all = new ArrayList<>();
                while (c.moveToNext()) {
                    all.add(readQuestion(c));
                }
                Collections.shuffle(all, random);
                Set<Long> seenIds = new HashSet<>();
                for (Question q : pool) {
                    seenIds.add(q.getId());
                }
                for (Question q : all) {
                    if (pool.size() >= count) break;
                    if (!seenIds.contains(q.getId())) {
                        pool.add(q);
                        seenIds.add(q.getId());
                    }
                }
            }
        }

        List<Question> selected = new ArrayList<>(count);
        for (int i = 0; i < Math.min(count, pool.size()); i++) {
            Question q = pool.get(i);
            selected.add(shuffleOptions ? q.withShuffledOptions(random) : q);
        }
        return selected;
    }

    private Question readQuestion(Cursor c) {
        long id = c.getLong(c.getColumnIndexOrThrow("id"));
        String category = c.getString(c.getColumnIndexOrThrow("category"));
        String difficulty = c.getString(c.getColumnIndexOrThrow("difficulty"));
        String text = c.getString(c.getColumnIndexOrThrow("question_text"));
        List<String> options = new ArrayList<>(4);
        options.add(c.getString(c.getColumnIndexOrThrow("option_a")));
        options.add(c.getString(c.getColumnIndexOrThrow("option_b")));
        options.add(c.getString(c.getColumnIndexOrThrow("option_c")));
        options.add(c.getString(c.getColumnIndexOrThrow("option_d")));
        int correctIdx = c.getInt(c.getColumnIndexOrThrow("correct_index"));
        String explanation = c.getString(c.getColumnIndexOrThrow("explanation"));
        return new Question(id, category, difficulty, text, options, correctIdx, explanation);
    }

    /**
     * Persists a completed quiz attempt, answer breakdown, leaderboard entry,
     * and unlocks any newly earned achievement badges.
     */
    public synchronized List<AchievementBadge> saveQuizAttempt(QuizAttempt attempt) {
        SQLiteDatabase db = getWritableDatabase();
        long attemptId;
        db.beginTransaction();
        try {
            ContentValues historyCv = new ContentValues();
            historyCv.put("player_name", attempt.getPlayerName());
            historyCv.put("category_id", attempt.getCategoryId());
            historyCv.put("category_name", attempt.getCategoryName());
            historyCv.put("difficulty_id", attempt.getDifficultyId());
            historyCv.put("total_questions", attempt.getTotalQuestions());
            historyCv.put("correct_count", attempt.getCorrectCount());
            historyCv.put("score_points", attempt.getScorePoints());
            historyCv.put("accuracy_percent", attempt.getAccuracyPercent());
            historyCv.put("max_streak", attempt.getMaxStreak());
            historyCv.put("duration_seconds", attempt.getDurationSeconds());
            historyCv.put("timestamp_millis", attempt.getTimestampMillis());
            attemptId = db.insertOrThrow(TABLE_HISTORY, null, historyCv);

            List<AnsweredQuestion> answers = attempt.getAnswers();
            for (int i = 0; i < answers.size(); i++) {
                AnsweredQuestion ans = answers.get(i);
                Question q = ans.getQuestion();
                ContentValues ansCv = new ContentValues();
                ansCv.put("attempt_id", attemptId);
                ansCv.put("question_order", i);
                ansCv.put("question_id", q.getId());
                ansCv.put("category_id", q.getCategoryId());
                ansCv.put("difficulty_id", q.getDifficultyId());
                ansCv.put("question_text", q.getQuestionText());
                ansCv.put("option_a", q.getOptions().get(0));
                ansCv.put("option_b", q.getOptions().get(1));
                ansCv.put("option_c", q.getOptions().get(2));
                ansCv.put("option_d", q.getOptions().get(3));
                ansCv.put("correct_index", q.getCorrectIndex());
                ansCv.put("selected_index", ans.getSelectedIndex());
                ansCv.put("is_correct", ans.isCorrect() ? 1 : 0);
                ansCv.put("points_earned", ans.getPointsEarned());
                ansCv.put("time_taken_seconds", ans.getTimeTakenSeconds());
                ansCv.put("explanation", q.getExplanation());
                db.insertOrThrow(TABLE_ANSWERS, null, ansCv);
            }

            ContentValues lbCv = new ContentValues();
            lbCv.put("player_name", attempt.getPlayerName());
            lbCv.put("category_name", attempt.getCategoryName());
            lbCv.put("difficulty_label", Difficulty.fromId(attempt.getDifficultyId()).getDisplayName());
            lbCv.put("score_points", attempt.getScorePoints());
            lbCv.put("correct_count", attempt.getCorrectCount());
            lbCv.put("total_questions", attempt.getTotalQuestions());
            lbCv.put("accuracy_percent", attempt.getAccuracyPercent());
            lbCv.put("timestamp_millis", attempt.getTimestampMillis());
            lbCv.put("is_current_user", 1);
            db.insertOrThrow(TABLE_LEADERBOARD, null, lbCv);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        return evaluateAndUnlockAchievements(attempt);
    }

    private List<AchievementBadge> evaluateAndUnlockAchievements(QuizAttempt latest) {
        SQLiteDatabase db = getWritableDatabase();

        int totalQuizzes = 0;
        int highAccuracyCount = 0;
        Set<String> categories = new HashSet<>();
        try (Cursor c = db.rawQuery("SELECT category_id, accuracy_percent FROM " + TABLE_HISTORY, null)) {
            while (c.moveToNext()) {
                totalQuizzes++;
                categories.add(c.getString(0));
                if (c.getInt(1) >= 80) {
                    highAccuracyCount++;
                }
            }
        }

        Set<String> alreadyUnlocked = new HashSet<>();
        try (Cursor c = db.rawQuery("SELECT id FROM " + TABLE_ACHIEVEMENTS + " WHERE unlocked = 1", null)) {
            while (c.moveToNext()) {
                alreadyUnlocked.add(c.getString(0));
            }
        }

        List<String> newlyUnlockedIds = AchievementEngine.evaluateNewlyUnlocked(
                latest, totalQuizzes, highAccuracyCount, categories.size(), alreadyUnlocked);

        if (!newlyUnlockedIds.isEmpty()) {
            long now = System.currentTimeMillis();
            db.beginTransaction();
            try {
                for (String id : newlyUnlockedIds) {
                    ContentValues cv = new ContentValues();
                    cv.put("unlocked", 1);
                    cv.put("unlocked_at", now);
                    db.update(TABLE_ACHIEVEMENTS, cv, "id = ?", new String[]{id});
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        }

        List<AchievementBadge> all = getAllAchievements();
        List<AchievementBadge> result = new ArrayList<>();
        for (AchievementBadge badge : all) {
            if (newlyUnlockedIds.contains(badge.getId())) {
                result.add(badge);
            }
        }
        return result;
    }

    public List<QuizAttempt> getQuizHistory() {
        SQLiteDatabase db = getReadableDatabase();
        List<QuizAttempt> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_HISTORY + " ORDER BY timestamp_millis DESC", null)) {
            while (c.moveToNext()) {
                list.add(new QuizAttempt(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("player_name")),
                        c.getString(c.getColumnIndexOrThrow("category_id")),
                        c.getString(c.getColumnIndexOrThrow("category_name")),
                        c.getString(c.getColumnIndexOrThrow("difficulty_id")),
                        c.getInt(c.getColumnIndexOrThrow("total_questions")),
                        c.getInt(c.getColumnIndexOrThrow("correct_count")),
                        c.getInt(c.getColumnIndexOrThrow("score_points")),
                        c.getInt(c.getColumnIndexOrThrow("accuracy_percent")),
                        c.getInt(c.getColumnIndexOrThrow("max_streak")),
                        c.getInt(c.getColumnIndexOrThrow("duration_seconds")),
                        c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
                        null
                ));
            }
        }
        return list;
    }

    public QuizAttempt getAttemptWithAnswers(long attemptId) {
        SQLiteDatabase db = getReadableDatabase();
        QuizAttempt header = null;
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_HISTORY + " WHERE id = ?",
                new String[]{String.valueOf(attemptId)})) {
            if (c.moveToFirst()) {
                List<AnsweredQuestion> answers = getAnswersForAttempt(attemptId);
                header = new QuizAttempt(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("player_name")),
                        c.getString(c.getColumnIndexOrThrow("category_id")),
                        c.getString(c.getColumnIndexOrThrow("category_name")),
                        c.getString(c.getColumnIndexOrThrow("difficulty_id")),
                        c.getInt(c.getColumnIndexOrThrow("total_questions")),
                        c.getInt(c.getColumnIndexOrThrow("correct_count")),
                        c.getInt(c.getColumnIndexOrThrow("score_points")),
                        c.getInt(c.getColumnIndexOrThrow("accuracy_percent")),
                        c.getInt(c.getColumnIndexOrThrow("max_streak")),
                        c.getInt(c.getColumnIndexOrThrow("duration_seconds")),
                        c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
                        answers
                );
            }
        }
        return header;
    }

    private List<AnsweredQuestion> getAnswersForAttempt(long attemptId) {
        SQLiteDatabase db = getReadableDatabase();
        List<AnsweredQuestion> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_ANSWERS + " WHERE attempt_id = ? ORDER BY question_order ASC",
                new String[]{String.valueOf(attemptId)})) {
            while (c.moveToNext()) {
                List<String> options = new ArrayList<>(4);
                options.add(c.getString(c.getColumnIndexOrThrow("option_a")));
                options.add(c.getString(c.getColumnIndexOrThrow("option_b")));
                options.add(c.getString(c.getColumnIndexOrThrow("option_c")));
                options.add(c.getString(c.getColumnIndexOrThrow("option_d")));
                Question q = new Question(
                        c.getLong(c.getColumnIndexOrThrow("question_id")),
                        c.getString(c.getColumnIndexOrThrow("category_id")),
                        c.getString(c.getColumnIndexOrThrow("difficulty_id")),
                        c.getString(c.getColumnIndexOrThrow("question_text")),
                        options,
                        c.getInt(c.getColumnIndexOrThrow("correct_index")),
                        c.getString(c.getColumnIndexOrThrow("explanation"))
                );
                list.add(new AnsweredQuestion(
                        q,
                        c.getInt(c.getColumnIndexOrThrow("selected_index")),
                        c.getInt(c.getColumnIndexOrThrow("is_correct")) == 1,
                        c.getInt(c.getColumnIndexOrThrow("points_earned")),
                        c.getInt(c.getColumnIndexOrThrow("time_taken_seconds"))
                ));
            }
        }
        return list;
    }

    public List<LeaderboardEntry> getLeaderboard(int limit) {
        SQLiteDatabase db = getReadableDatabase();
        List<LeaderboardEntry> entries = new ArrayList<>();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_LEADERBOARD
                        + " ORDER BY score_points DESC, accuracy_percent DESC, correct_count DESC, timestamp_millis ASC LIMIT ?",
                new String[]{String.valueOf(limit)})) {
            int rank = 1;
            while (c.moveToNext()) {
                entries.add(new LeaderboardEntry(
                        rank++,
                        c.getString(c.getColumnIndexOrThrow("player_name")),
                        c.getString(c.getColumnIndexOrThrow("category_name")),
                        c.getString(c.getColumnIndexOrThrow("difficulty_label")),
                        c.getInt(c.getColumnIndexOrThrow("score_points")),
                        c.getInt(c.getColumnIndexOrThrow("correct_count")),
                        c.getInt(c.getColumnIndexOrThrow("total_questions")),
                        c.getInt(c.getColumnIndexOrThrow("accuracy_percent")),
                        c.getInt(c.getColumnIndexOrThrow("is_current_user")) == 1
                ));
            }
        }
        return entries;
    }

    public List<AchievementBadge> getAllAchievements() {
        SQLiteDatabase db = getReadableDatabase();
        List<AchievementBadge> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_ACHIEVEMENTS + " ORDER BY unlocked DESC, unlocked_at DESC", null)) {
            while (c.moveToNext()) {
                list.add(new AchievementBadge(
                        c.getString(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("description")),
                        c.getString(c.getColumnIndexOrThrow("icon_emoji")),
                        c.getInt(c.getColumnIndexOrThrow("unlocked")) == 1,
                        c.getLong(c.getColumnIndexOrThrow("unlocked_at"))
                ));
            }
        }
        return list;
    }

    public UserStats getUserStats() {
        SQLiteDatabase db = getReadableDatabase();
        int totalQuizzes = 0;
        int totalQuestions = 0;
        int totalCorrect = 0;
        int bestPoints = 0;
        int bestCorrect = 0;
        int bestStreak = 0;

        try (Cursor c = db.rawQuery(
                "SELECT total_questions, correct_count, score_points, max_streak FROM " + TABLE_HISTORY, null)) {
            while (c.moveToNext()) {
                totalQuizzes++;
                totalQuestions += c.getInt(0);
                int correct = c.getInt(1);
                totalCorrect += correct;
                int pts = c.getInt(2);
                int streak = c.getInt(3);
                if (pts > bestPoints) bestPoints = pts;
                if (correct > bestCorrect) bestCorrect = correct;
                if (streak > bestStreak) bestStreak = streak;
            }
        }

        int avgAccuracy = totalQuestions > 0
                ? (int) Math.round((totalCorrect * 100.0) / totalQuestions)
                : 0;

        Map<String, Integer> categoryAccuracy = new LinkedHashMap<>();
        for (Category cat : Category.subjectCategories()) {
            categoryAccuracy.put(cat.getDisplayName(), 0);
        }
        try (Cursor c = db.rawQuery(
                "SELECT category_id, COUNT(*), SUM(is_correct) FROM " + TABLE_ANSWERS + " GROUP BY category_id",
                null)) {
            while (c.moveToNext()) {
                String catId = c.getString(0);
                int qCount = c.getInt(1);
                int cCount = c.getInt(2);
                int pct = qCount > 0 ? (int) Math.round((cCount * 100.0) / qCount) : 0;
                categoryAccuracy.put(Category.fromId(catId).getDisplayName(), pct);
            }
        }

        return new UserStats(totalQuizzes, totalQuestions, totalCorrect, avgAccuracy,
                bestPoints, bestCorrect, bestStreak, categoryAccuracy);
    }

    public synchronized void clearUserProgress() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_ANSWERS, null, null);
            db.delete(TABLE_HISTORY, null, null);
            db.delete(TABLE_LEADERBOARD, "is_current_user = 1", null);
            ContentValues reset = new ContentValues();
            reset.put("unlocked", 0);
            reset.put("unlocked_at", 0);
            db.update(TABLE_ACHIEVEMENTS, reset, null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
