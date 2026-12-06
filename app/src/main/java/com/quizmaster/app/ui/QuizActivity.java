package com.quizmaster.app.ui;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.quizmaster.app.R;
import com.quizmaster.app.data.QuizDatabaseHelper;
import com.quizmaster.app.data.SettingsManager;
import com.quizmaster.app.engine.QuizSession;
import com.quizmaster.app.model.AchievementBadge;
import com.quizmaster.app.model.AnsweredQuestion;
import com.quizmaster.app.model.Category;
import com.quizmaster.app.model.Difficulty;
import com.quizmaster.app.model.Question;
import com.quizmaster.app.model.QuizAttempt;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen 4: Interactive 10-Question Quiz Screen with Countdown Timer,
 * Single-Submission Protection, Animated Feedback, and Live Score.
 */
public class QuizActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_DIFFICULTY_ID = "extra_difficulty_id";

    private SettingsManager settingsManager;
    private QuizDatabaseHelper dbHelper;
    private QuizSession session;

    private TextView tvQuestionCounter;
    private TextView tvQuizMeta;
    private FrameLayout timerContainer;
    private ProgressBar progressTimerRing;
    private TextView tvTimerSeconds;
    private ProgressBar progressQuiz;
    private TextView tvStreakPill;
    private TextView tvLiveScore;
    private TextView tvQuestionDifficultyTag;
    private TextView tvQuestionText;
    private ScrollView scrollQuizContent;

    private final LinearLayout[] optionCards = new LinearLayout[4];
    private final TextView[] optionBadges = new TextView[4];
    private final TextView[] optionTexts = new TextView[4];
    private final ImageView[] optionIcons = new ImageView[4];

    private LinearLayout cardFeedback;
    private TextView tvFeedbackTitle;
    private TextView tvFeedbackExplanation;
    private MaterialButton btnNextQuestion;

    private CountDownTimer countDownTimer;
    private int remainingSeconds;
    private int totalTimerSeconds;
    private boolean timerEnabled;
    private boolean optionsLocked = false;
    private ToneGenerator toneGenerator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        settingsManager = new SettingsManager(this);
        dbHelper = QuizDatabaseHelper.getInstance(this);

        String catId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        String diffId = getIntent().getStringExtra(EXTRA_DIFFICULTY_ID);
        Category category = Category.fromId(catId);
        Difficulty difficulty = Difficulty.fromId(diffId);

        timerEnabled = settingsManager.isTimerEnabled();
        totalTimerSeconds = settingsManager.getTimerSeconds();

        List<Question> quizQuestions = dbHelper.getRandomizedQuizQuestions(
                category.getId(),
                difficulty.getId(),
                QuizSession.STANDARD_QUESTION_COUNT,
                settingsManager.isShuffleOptions()
        );

        session = new QuizSession(
                settingsManager.getPlayerName(),
                category,
                difficulty,
                quizQuestions,
                timerEnabled,
                totalTimerSeconds
        );

        bindViews();
        setupListeners();
        initToneGenerator();
        renderCurrentQuestion();
    }

    private void bindViews() {
        tvQuestionCounter = findViewById(R.id.tvQuestionCounter);
        tvQuizMeta = findViewById(R.id.tvQuizMeta);
        timerContainer = findViewById(R.id.timerContainer);
        progressTimerRing = findViewById(R.id.progressTimerRing);
        tvTimerSeconds = findViewById(R.id.tvTimerSeconds);
        progressQuiz = findViewById(R.id.progressQuiz);
        tvStreakPill = findViewById(R.id.tvStreakPill);
        tvLiveScore = findViewById(R.id.tvLiveScore);
        tvQuestionDifficultyTag = findViewById(R.id.tvQuestionDifficultyTag);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        scrollQuizContent = findViewById(R.id.scrollQuizContent);

        optionCards[0] = findViewById(R.id.optionA);
        optionCards[1] = findViewById(R.id.optionB);
        optionCards[2] = findViewById(R.id.optionC);
        optionCards[3] = findViewById(R.id.optionD);

        optionBadges[0] = findViewById(R.id.badgeA);
        optionBadges[1] = findViewById(R.id.badgeB);
        optionBadges[2] = findViewById(R.id.badgeC);
        optionBadges[3] = findViewById(R.id.badgeD);

        optionTexts[0] = findViewById(R.id.textOptionA);
        optionTexts[1] = findViewById(R.id.textOptionB);
        optionTexts[2] = findViewById(R.id.textOptionC);
        optionTexts[3] = findViewById(R.id.textOptionD);

        optionIcons[0] = findViewById(R.id.iconOptionA);
        optionIcons[1] = findViewById(R.id.iconOptionB);
        optionIcons[2] = findViewById(R.id.iconOptionC);
        optionIcons[3] = findViewById(R.id.iconOptionD);

        cardFeedback = findViewById(R.id.cardFeedback);
        tvFeedbackTitle = findViewById(R.id.tvFeedbackTitle);
        tvFeedbackExplanation = findViewById(R.id.tvFeedbackExplanation);
        btnNextQuestion = findViewById(R.id.btnNextQuestion);

        tvQuizMeta.setText(session.getCategory().getDisplayName()
                + " • " + session.getDifficulty().getDisplayName());
        timerContainer.setVisibility(timerEnabled ? View.VISIBLE : View.GONE);
    }

    private void setupListeners() {
        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            optionCards[i].setOnClickListener(v -> handleOptionSelected(optionIndex));
        }

        btnNextQuestion.setOnClickListener(v -> {
            if (!session.isCurrentQuestionSubmitted()) {
                return;
            }
            if (session.isLastQuestion()) {
                completeQuiz();
            } else if (session.advanceToNextQuestion()) {
                renderCurrentQuestion();
            }
        });

        ImageButton btnExit = findViewById(R.id.btnExitQuiz);
        btnExit.setOnClickListener(v -> confirmExitQuiz());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmExitQuiz();
            }
        });
    }

    private void initToneGenerator() {
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 65);
        } catch (RuntimeException ignored) {
            toneGenerator = null;
        }
    }

    private void renderCurrentQuestion() {
        cancelTimer();
        optionsLocked = false;
        Question q = session.getCurrentQuestion();

        int qNum = session.getCurrentQuestionNumber();
        int total = session.getTotalQuestions();
        tvQuestionCounter.setText("Question " + qNum + " of " + total);

        int targetProgress = (qNum * 1000) / total;
        ObjectAnimator.ofInt(progressQuiz, "progress", progressQuiz.getProgress(), targetProgress)
                .setDuration(350)
                .start();

        tvQuestionDifficultyTag.setText(q.getDifficultyId().toUpperCase());
        tvQuestionText.setText(q.getQuestionText());
        updateStatsPills();

        List<String> opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            optionCards[i].setBackgroundResource(R.drawable.bg_option_default);
            optionCards[i].setEnabled(true);
            optionCards[i].setClickable(true);
            optionCards[i].setScaleX(1.0f);
            optionCards[i].setScaleY(1.0f);
            optionBadges[i].setBackgroundResource(R.drawable.bg_badge_letter_default);
            optionTexts[i].setText(opts.get(i));
            optionIcons[i].setVisibility(View.GONE);
        }

        cardFeedback.setVisibility(View.GONE);
        btnNextQuestion.setEnabled(false);
        btnNextQuestion.setAlpha(0.45f);
        btnNextQuestion.setText(session.isLastQuestion() ? R.string.finish_quiz : R.string.next_question);

        scrollQuizContent.smoothScrollTo(0, 0);

        if (timerEnabled) {
            startQuestionTimer();
        }
    }

    private void startQuestionTimer() {
        remainingSeconds = totalTimerSeconds;
        progressTimerRing.setMax(totalTimerSeconds * 10);
        progressTimerRing.setProgress(totalTimerSeconds * 10);
        tvTimerSeconds.setText(totalTimerSeconds + "s");
        tvTimerSeconds.setTextColor(ContextCompat.getColor(this, R.color.electric_sky));

        countDownTimer = new CountDownTimer(totalTimerSeconds * 1000L, 100L) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingSeconds = (int) Math.ceil(millisUntilFinished / 1000.0);
                int tenths = (int) Math.max(0, millisUntilFinished / 100L);
                progressTimerRing.setProgress(tenths);
                tvTimerSeconds.setText(remainingSeconds + "s");

                if (remainingSeconds <= 5) {
                    tvTimerSeconds.setTextColor(ContextCompat.getColor(QuizActivity.this, R.color.incorrect_red_bright));
                } else if (remainingSeconds <= 10) {
                    tvTimerSeconds.setTextColor(ContextCompat.getColor(QuizActivity.this, R.color.amber_bright));
                }
            }

            @Override
            public void onFinish() {
                remainingSeconds = 0;
                progressTimerRing.setProgress(0);
                tvTimerSeconds.setText("0s");
                handleTimeout();
            }
        }.start();
    }

    private void handleOptionSelected(int selectedIndex) {
        // Strict multiple-submission prevention in both UI and QuizSession
        if (optionsLocked || session.isCurrentQuestionSubmitted()) {
            return;
        }
        optionsLocked = true;
        cancelTimer();
        lockOptionViews();

        QuizSession.SubmissionOutcome outcome = session.submitAnswer(selectedIndex, remainingSeconds);
        if (!outcome.isAccepted()) {
            return;
        }
        showEvaluatedFeedback(outcome.getAnsweredQuestion());
    }

    private void handleTimeout() {
        if (optionsLocked || session.isCurrentQuestionSubmitted()) {
            return;
        }
        optionsLocked = true;
        lockOptionViews();

        QuizSession.SubmissionOutcome outcome = session.submitTimeout();
        if (!outcome.isAccepted()) {
            return;
        }
        showEvaluatedFeedback(outcome.getAnsweredQuestion());
    }

    private void lockOptionViews() {
        for (LinearLayout card : optionCards) {
            card.setEnabled(false);
            card.setClickable(false);
        }
    }

    private void showEvaluatedFeedback(AnsweredQuestion answered) {
        int correctIdx = answered.getQuestion().getCorrectIndex();
        int selectedIdx = answered.getSelectedIndex();

        // Highlight correct option
        optionCards[correctIdx].setBackgroundResource(R.drawable.bg_option_correct);
        optionBadges[correctIdx].setBackgroundResource(R.drawable.bg_badge_letter_correct);
        optionIcons[correctIdx].setImageResource(R.drawable.ic_check);
        optionIcons[correctIdx].setVisibility(View.VISIBLE);

        if (answered.isCorrect()) {
            animateCorrectPulse(optionCards[correctIdx]);
            tvFeedbackTitle.setText("Spot On!  +" + answered.getPointsEarned() + " pts");
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this, R.color.correct_green_bright));
            playFeedbackEffects(true);
        } else {
            if (selectedIdx >= 0 && selectedIdx < 4) {
                optionCards[selectedIdx].setBackgroundResource(R.drawable.bg_option_incorrect);
                optionBadges[selectedIdx].setBackgroundResource(R.drawable.bg_badge_letter_incorrect);
                optionIcons[selectedIdx].setImageResource(R.drawable.ic_close);
                optionIcons[selectedIdx].setVisibility(View.VISIBLE);
                optionCards[selectedIdx].startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake_error));
            }
            tvFeedbackTitle.setText(answered.isTimedOut() ? R.string.time_up_title : R.string.incorrect_title);
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this,
                    answered.isTimedOut() ? R.color.amber_bright : R.color.incorrect_red_bright));
            playFeedbackEffects(false);
        }

        String explanation = answered.getQuestion().getExplanation();
        tvFeedbackExplanation.setText(explanation.isEmpty()
                ? "Correct answer: " + answered.getQuestion().getCorrectOptionText()
                : explanation);

        cardFeedback.setVisibility(View.VISIBLE);
        cardFeedback.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));

        updateStatsPills();
        btnNextQuestion.setEnabled(true);
        btnNextQuestion.setAlpha(1.0f);
    }

    private void animateCorrectPulse(View target) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(target, View.SCALE_X, 1.0f, 1.03f, 1.0f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(target, View.SCALE_Y, 1.0f, 1.03f, 1.0f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sx, sy);
        set.setDuration(280);
        set.start();
    }

    private void playFeedbackEffects(boolean correct) {
        if (settingsManager.isSoundEnabled() && toneGenerator != null) {
            try {
                toneGenerator.startTone(
                        correct ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_NACK,
                        140);
            } catch (RuntimeException ignored) {
            }
        }
        if (settingsManager.isVibrationEnabled()) {
            Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                long duration = correct ? 40L : 110L;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(duration);
                }
            }
        }
    }

    private void updateStatsPills() {
        tvStreakPill.setText("🔥 Streak: " + session.getCurrentStreak());
        String pts = NumberFormat.getIntegerInstance().format(session.getTotalScorePoints());
        tvLiveScore.setText("Score: " + pts + " pts");
    }

    private void completeQuiz() {
        cancelTimer();
        QuizAttempt attempt = session.buildFinalAttempt();
        List<AchievementBadge> newlyUnlocked = dbHelper.saveQuizAttempt(attempt);

        Intent intent = new Intent(this, ResultsActivity.class);
        intent.putExtra(ResultsActivity.EXTRA_ATTEMPT, attempt);
        intent.putExtra(ResultsActivity.EXTRA_UNLOCKED_BADGES, new ArrayList<>(newlyUnlocked));
        startActivity(intent);
        finish();
    }

    private void confirmExitQuiz() {
        new AlertDialog.Builder(this)
                .setTitle("Leave Quiz?")
                .setMessage("Your progress in this 10-question round will not be saved.")
                .setPositiveButton("Leave", (dialog, which) -> {
                    cancelTimer();
                    finish();
                })
                .setNegativeButton("Continue Quiz", null)
                .show();
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
        super.onDestroy();
    }
}
