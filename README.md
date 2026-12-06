# QuizMaster – Interactive Quiz Application

A native Android educational quiz application built in **Java** and **XML** for **Android Studio**, styled with a **purple, indigo, and electric-blue** palette and backed by **SQLite** and **SharedPreferences**.

---

## Core & Advanced Features

### Standard Quiz Mechanics
- **Exactly 10 multiple-choice questions** per round, each with **4 answer options** (`A`, `B`, `C`, `D`).
- **Strict single-submission protection** enforced in both UI (`QuizActivity`) and state machine (`QuizSession`): once an option is selected (or the timer expires), further taps are ignored so a question can never be scored twice.
- **Accurate evaluation & scoring**: combines base accuracy (`100` pts), difficulty multiplier (`Easy 1.0x`, `Medium 1.25x`, `Hard 1.5x`), countdown speed bonus (up to `+40` pts), and streak bonus (up to `+60` pts), alongside raw score (`X / 10`) and accuracy percentage.
- **Immediate animated feedback**: correct answers pulse in emerald green with a checkmark; incorrect answers shake horizontally in coral red while revealing the correct answer in green, accompanied by an explanation card and optional tone/haptic feedback.

### Advanced Features
- **Countdown Timer**: Per-question `CountDownTimer` with circular ring + color shift (electric blue → amber → red under 5s); configurable `15s`, `20s`, `30s`, or untimed mode.
- **Quiz Categories**: `All Mixed`, `Science & Nature`, `History & Geography`, `Technology & Coding`, `Mathematics & Logic`, and `Arts & Literature`.
- **Difficulty Levels**: `Any Level`, `Easy`, `Medium`, and `Hard`.
- **Randomized Questions & Options**: SQLite query + `Collections.shuffle` selects 10 fresh questions per round, plus optional option-order shuffling (`Question.withShuffledOptions`) that remaps `correctIndex` accurately.
- **Animated Progress Indicators**: Smoothly animated quiz progress bar, circular timer ring, category mastery bars, and results score gauge/count-up.
- **Answer Review (Incorrect / All / Correct)**: Filterable review screen showing user selection, correct answer, and explanation—accessible right after a quiz or from any past attempt in History.
- **Quiz History**: Persisted in SQLite (`quiz_history` and `quiz_answers` tables).
- **Leaderboard**: SQLite-backed leaderboard pre-seeded with rival challengers and updated automatically with the user's completed rounds.
- **Achievement Badges**: 8 unlockable badges (`First Steps`, `Perfect 10`, `On Fire`, `Lightning Mind`, `Hard Mode Hero`, `Quiz Veteran`, `Honor Scholar`, `Polymath`) evaluated automatically on quiz completion.
- **Performance Statistics**: Total quizzes, average accuracy, best score, best streak, and per-category mastery percentages.

---

## Application Screens (7 Activities)

1. **Welcome Screen (`WelcomeActivity`)**: Animated branding, feature highlights, and player name setup (`activity_welcome.xml`).
2. **Quiz Dashboard (`DashboardActivity`)**: Personalized greeting, Quick Play blitz card, and 4 interactive tabs for **Overview & Stats**, **Quiz History**, **Leaderboard**, and **Achievement Badges** (`activity_dashboard.xml`).
3. **Category Selection (`CategorySelectionActivity`)**: Gradient category cards with live SQLite question counts and difficulty selector chips (`activity_category_selection.xml`).
4. **Quiz Question Screen (`QuizActivity`)**: Progress bar, countdown timer ring, streak/score pills, 4 option cards, animated feedback banner, and Next/Finish CTA (`activity_quiz.xml`).
5. **Results Screen (`ResultsActivity`)**: Animated circular accuracy ring, point count-up, round stats, newly unlocked badges, and review/replay actions (`activity_results.xml`).
6. **Answer Review (`AnswerReviewActivity`)**: Filter chips (`Incorrect`, `All`, `Correct`) with per-question explanations (`activity_answer_review.xml`).
7. **Settings (`SettingsActivity`)**: Player name, timer toggle & duration, default difficulty, option shuffling, sound/vibration toggles, and progress reset (`activity_settings.xml`).

---

## Project Architecture & Question Database

- `app/src/main/assets/questions.json`: **150 curated questions** (**30 per category**: 10 Easy, 10 Medium, 10 Hard across all 5 subject categories) with 4 options and an educational explanation per question.
- `com.quizmaster.app.model`: `Category`, `Difficulty`, `Question`, `AnsweredQuestion`, `QuizAttempt`, `LeaderboardEntry`, `AchievementBadge`, `UserStats`.
- `com.quizmaster.app.data`:
  - `QuizDatabaseHelper` (`SQLiteOpenHelper`): tables `questions`, `quiz_history`, `quiz_answers`, `leaderboard`, `achievements`.
  - `QuestionBankLoader`: loads and parses `assets/questions.json`.
  - `SettingsManager` (`SharedPreferences`): stores player profile and gameplay toggles.
- `com.quizmaster.app.engine`: `QuizSession`, `ScoreCalculator`, `AchievementEngine`, `AnswerReviewFilter`.
- `com.quizmaster.app.ui` & `com.quizmaster.app.ui.adapter`: 7 Activities and 5 `RecyclerView` adapters.

---

## Unit Tests

Located under `app/src/test/java/com/quizmaster/app/`:
- `QuizSessionTest` (5 tests): enforces 10-question round length, blocks duplicate submissions for the same question, enforces submission before advancing, handles timeouts, and verifies end-to-end score/accuracy calculation.
- `ScoreCalculatorTest` (4 tests): verifies 0 points on wrong answers, difficulty multipliers (`1.0x`/`1.25x`/`1.5x`), speed/streak bonus caps, accuracy, and performance grades.
- `QuestionAndReviewTest` (3 tests): verifies option shuffling preserves the correct answer index, answer review filtering (`INCORRECT`/`ALL`/`CORRECT`), and badge unlock rules without duplicates.
- `QuestionBankIntegrityTest` (1 test): validates `assets/questions.json` contains 150 unique questions with 4 non-empty options, valid `correctIndex`, non-empty explanations, and 10 questions for every `(category, difficulty)` combination.

Run unit tests from the project root:

```powershell
.\gradlew.bat test
```

---

## APK Build & Run Instructions

### Option 1: Android Studio
1. Open Android Studio and select **File → Open**, then choose this project root folder.
2. Allow Gradle Sync to finish (uses `compileSdk 37`, `targetSdk 36`, `minSdk 24`, Java 11).
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)** (or click **Run ▶** to launch on an emulator or USB-debugging Android device).

### Option 2: Command Line (Gradle Wrapper)
From the project root:

```powershell
# Run all unit tests and build the debug APK
.\gradlew.bat test assembleDebug
```

Generated Debug APK path:
```
app/build/outputs/apk/debug/app-debug.apk
```

Install onto a connected Android device/emulator via ADB:
```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
