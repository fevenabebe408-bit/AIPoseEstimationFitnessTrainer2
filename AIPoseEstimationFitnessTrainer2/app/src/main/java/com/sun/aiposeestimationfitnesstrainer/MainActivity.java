package com.sun.aiposeestimationfitnesstrainer;

import android.Manifest;
import android.animation.ValueAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.graphics.Matrix;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.content.pm.PackageManager;
import android.text.InputType;
import android.text.TextUtils;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.util.Patterns;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.PopupMenu;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import android.view.animation.LinearInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.sun.aiposeestimationfitnesstrainer.utils.BodyMetricsRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.BodyMetricsRepository.WeightRecord;
import com.sun.aiposeestimationfitnesstrainer.utils.CameraRecordingRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.CameraRecordingRepository.CameraRecording;
import com.sun.aiposeestimationfitnesstrainer.utils.Constants;
import com.sun.aiposeestimationfitnesstrainer.utils.DiscoverWorkoutRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.DiscoverWorkoutRepository.DiscoverWorkout;
import com.sun.aiposeestimationfitnesstrainer.utils.ExercisePreviewHistoryRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.ExercisePreviewHistoryRepository.ExercisePreviewRecord;
import com.sun.aiposeestimationfitnesstrainer.utils.MusicLibraryRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.MusicLibraryRepository.MusicTrack;
import com.sun.aiposeestimationfitnesstrainer.utils.PermissionUtils;
import com.sun.aiposeestimationfitnesstrainer.utils.WorkoutHistoryRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.WorkoutHistoryRepository.HistoryRecord;
import com.sun.aiposeestimationfitnesstrainer.utils.WorkoutPlanRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.WorkoutPlanRepository.ExerciseStep;
import com.sun.aiposeestimationfitnesstrainer.utils.WorkoutPlanRepository.WorkoutDay;

import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int DEFAULT_EXERCISE_MUSIC_VOLUME = 80;
    private static final int MAX_BACKUP_BYTES = 2 * 1024 * 1024;
    private static final String EXERCISE_VIDEO_URI_KEY_PREFIX = "exercise_video_uri_";

    private BottomNavigationView bottomNavigation;
    private ActivityResultLauncher<String> backupExportLauncher;
    private ActivityResultLauncher<String[]> backupImportLauncher;
    private ActivityResultLauncher<String[]> musicImportLauncher;
    private ActivityResultLauncher<String[]> exerciseVideoImportLauncher;
    private ActivityResultLauncher<String> notificationPermissionLauncher;
    private final ExecutorService musicImportExecutor = Executors.newSingleThreadExecutor();
    private MediaPlayer importedMusicPlayer;
    private String activeImportedTrackUri;
    private boolean importedMusicPrepared;
    private boolean importedMusicPlaying;
    private Page currentPage = Page.HOME;
    private Page dayDetailOriginPage = Page.PLAN;
    private Page discoverDetailOriginPage = Page.DISCOVER;
    private int discoverListCategoryResource;
    private WorkoutDay activeDay;
    private DiscoverWorkout activeDiscoverWorkout;
    private List<ExerciseStep> activeExercises = Collections.emptyList();
    private CountDownTimer sessionTimer;
    private int activeExerciseIndex;
    private long remainingMillis;
    private boolean restPeriod;
    private boolean timerRunning;
    private boolean sessionStarted;
    private boolean planSession;
    private boolean pendingCameraPreview;
    private boolean cameraSettingsLaunched;
    private boolean cameraActivityLaunched;
    private boolean resumeSessionAfterCamera;
    private boolean[] completedSessionSteps;
    private boolean voiceGuidanceEnabled = true;
    private boolean voiceGuidanceReady;
    private boolean voiceGuidanceUnavailable;
    private TextToSpeech voiceGuidance;
    private ValueAnimator exerciseMotionAnimator;
    private int pendingExerciseVideoNameResource;
    private int pendingExerciseVideoPreviewButtonId;
    private int pendingExerciseVideoButtonId;
    private int pendingExerciseVideoStatusId;
    private String activeSessionVideoUri;
    private boolean splashVisible = true;
    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private ExerciseMusicPlayer sessionMusicPlayer;
    private final Calendar historyMonth = Calendar.getInstance();
    private int selectedHistoryDay = -1;
    private HistoryMode historyMode = HistoryMode.CALENDAR;
    private Long historyAllFilterMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        registerBackupLaunchers();
        if (savedInstanceState != null) {
            pendingExerciseVideoNameResource = savedInstanceState.getInt(
                    "pending_exercise_video_name_resource");
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.d(TAG, "Default camera resolution: "
                + Constants.DEFAULT_CAMERA_WIDTH + "x" + Constants.DEFAULT_CAMERA_HEIGHT);
        voiceGuidanceEnabled = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getBoolean(Constants.KEY_VOICE_GUIDANCE_ENABLED, true);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_plan) {
                showPlanPage();
            } else if (item.getItemId() == R.id.nav_discover) {
                showDiscoverPage();
            } else if (item.getItemId() == R.id.nav_history) {
                showHistoryPage();
            } else if (item.getItemId() == R.id.nav_me) {
                showMePage();
            } else {
                return false;
            }
            return true;
        });
        bottomNavigation.setOnItemReselectedListener(item -> {
            if (item.getItemId() == R.id.nav_plan && currentPage != Page.PLAN) {
                showPlanPage();
            } else if (item.getItemId() == R.id.nav_discover
                    && currentPage != Page.DISCOVER) {
                showDiscoverPage();
            } else if (item.getItemId() == R.id.nav_history
                    && currentPage != Page.HISTORY) {
                showHistoryPage();
            } else if (item.getItemId() == R.id.nav_me && currentPage != Page.ME) {
                showMePage();
            }
        });

        showLaunchSplash();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (splashVisible) {
                    return;
                } else if (currentPage == Page.SESSION) {
                    confirmEndSession();
                } else if (currentPage == Page.DAY_DETAIL) {
                    returnFromPlanDayDetail();
                } else if (currentPage == Page.DISCOVER_DETAIL) {
                    returnFromDiscoverDetail();
                } else if (currentPage == Page.DISCOVER_LIST) {
                    showDiscoverPage();
                } else if (currentPage == Page.HISTORY_ALL) {
                    showHistoryPage();
                } else if (currentPage == Page.NUTRITION_ARTICLE) {
                    showNutritionPage();
                } else if (currentPage == Page.NUTRITION) {
                    showMePage();
                } else if (currentPage == Page.MUSIC) {
                    showMePage();
                } else if (currentPage == Page.SETTINGS) {
                    showMePage();
                } else if (currentPage == Page.SESSION_COMPLETE) {
                    if (planSession) {
                        returnFromPlanSession();
                    } else {
                        returnFromDiscoverDetail();
                    }
                } else if (currentPage != Page.HOME) {
                    showHomePage();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void showNutritionPage() {
        cancelSessionTimer();
        currentPage = Page.NUTRITION;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(R.id.nav_me).setChecked(true);
        inflatePage(R.layout.page_nutrition);
        findViewById(R.id.nutrition_back).setOnClickListener(view -> showMePage());
        findViewById(R.id.nutrition_article_fuel).setOnClickListener(
                view -> showNutritionArticle(1));
        findViewById(R.id.nutrition_article_fruit).setOnClickListener(
                view -> showNutritionArticle(2));
        findViewById(R.id.nutrition_article_recovery).setOnClickListener(
                view -> showNutritionArticle(3));
    }

    private void showNutritionArticle(int articleId) {
        cancelSessionTimer();
        NutritionArticle article = getNutritionArticle(articleId);
        currentPage = Page.NUTRITION_ARTICLE;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(R.id.nav_me).setChecked(true);
        inflatePage(R.layout.page_nutrition_article);
        findViewById(R.id.nutrition_article_back).setOnClickListener(
                view -> showNutritionPage());

        ImageView image = findViewById(R.id.nutrition_article_image);
        image.setImageResource(article.imageResource);
        image.setContentDescription(getString(article.titleResource));
        ((TextView) findViewById(R.id.nutrition_article_title))
                .setText(article.titleResource);
        ((TextView) findViewById(R.id.nutrition_article_summary))
                .setText(article.summaryResource);

        LinearLayout steps = findViewById(R.id.nutrition_article_steps);
        for (int index = 0; index < article.stepResources.length; index++) {
            steps.addView(createNutritionStepCard(index + 1, article.stepResources[index]));
        }
    }

    private NutritionArticle getNutritionArticle(int articleId) {
        if (articleId == 1) {
            return new NutritionArticle(
                    R.string.nutrition_fuel_title,
                    R.string.nutrition_fuel_summary,
                    R.drawable.nutrition_fuel,
                    new int[]{
                            R.string.nutrition_fuel_step_1,
                            R.string.nutrition_fuel_step_2,
                            R.string.nutrition_fuel_step_3
                    });
        }
        if (articleId == 2) {
            return new NutritionArticle(
                    R.string.nutrition_fruit_title,
                    R.string.nutrition_fruit_summary,
                    R.drawable.nutrition_article_fruit,
                    new int[]{
                            R.string.nutrition_fruit_step_1,
                            R.string.nutrition_fruit_step_2,
                            R.string.nutrition_fruit_step_3
                    });
        }
        if (articleId == 3) {
            return new NutritionArticle(
                    R.string.nutrition_recovery_title,
                    R.string.nutrition_recovery_summary,
                    R.drawable.nutrition_recovery,
                    new int[]{
                            R.string.nutrition_recovery_step_1,
                            R.string.nutrition_recovery_step_2,
                            R.string.nutrition_recovery_step_3
                    });
        }
        throw new IllegalArgumentException("Unknown nutrition article ID: " + articleId);
    }

    private MaterialCardView createNutritionStepCard(int stepNumber, int textResource) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(10);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(16));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.workout_card));

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(14), dp(14), dp(14), dp(14));

        TextView number = new TextView(this);
        number.setText(String.format(Locale.getDefault(), "%02d", stepNumber));
        number.setTextColor(ContextCompat.getColor(this, R.color.fitness_green));
        number.setTextSize(15);
        number.setTypeface(null, android.graphics.Typeface.BOLD);
        row.addView(number, new LinearLayout.LayoutParams(dp(34), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView text = new TextView(this);
        text.setText(textResource);
        text.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        text.setTextSize(14);
        row.addView(text, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(row);
        return card;
    }

    private void showLaunchSplash() {
        bottomNavigation.setVisibility(View.GONE);
        View splash = findViewById(R.id.launch_splash);
        View textContainer = findViewById(R.id.splash_text_container);
        View firstImage = findViewById(R.id.splash_image_first);
        View secondImage = findViewById(R.id.splash_image_second);

        textContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();

        splashHandler.postDelayed(() -> {
            firstImage.animate().alpha(0f).setDuration(900).start();
            secondImage.animate().alpha(1f).setDuration(900).start();
            textContainer.animate()
                    .scaleX(1.04f)
                    .scaleY(1.04f)
                    .setDuration(700)
                    .withEndAction(() -> textContainer.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(500)
                            .start())
                    .start();
        }, 1400);

        splashHandler.postDelayed(() -> splash.animate()
                        .alpha(0f)
                        .setDuration(600)
                        .withEndAction(() -> {
                            splashVisible = false;
                            splash.setVisibility(View.GONE);
                            bottomNavigation.setVisibility(View.VISIBLE);
                            showHomePage();
                        })
                        .start(),
                3500);
    }

    private void showHomePage() {
        cancelSessionTimer();
        activeDay = null;
        currentPage = Page.HOME;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(R.id.nav_plan).setChecked(true);
        inflatePage(R.layout.page_home);
        ((TextView) findViewById(R.id.home_greeting_text))
                .setText(getTimeBasedGreeting());
        MaterialButton startWorkoutButton = findViewById(R.id.button_start_workout);
        startWorkoutButton.setOnClickListener(view -> navigateToPlan());
    }

    private String getTimeBasedGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 12) {
            return getString(R.string.good_morning);
        }
        if (hour >= 12 && hour < 17) {
            return getString(R.string.good_afternoon);
        }
        return getString(R.string.good_evening);
    }

    private void navigateToPlan() {
        if (bottomNavigation.getSelectedItemId() == R.id.nav_plan) {
            showPlanPage();
        } else {
            bottomNavigation.setSelectedItemId(R.id.nav_plan);
        }
    }

    private void showPlanPage() {
        cancelSessionTimer();
        activeDay = null;
        currentPage = Page.PLAN;
        bottomNavigation.setVisibility(View.VISIBLE);
        inflatePage(R.layout.page_plan);

        int completedMask = getCompletedDayMask();
        int completedCount = Integer.bitCount(completedMask);
        TextView percent = findViewById(R.id.plan_progress_percent);
        percent.setText(getString(
                R.string.plan_progress_format,
                Math.round(completedCount * 100f / WorkoutPlanRepository.getProgram().size())));
        ProgressBar progress = findViewById(R.id.plan_progress_bar);
        progress.setMax(WorkoutPlanRepository.getProgram().size());
        progress.setProgress(completedCount);

        LinearLayout daysContainer = findViewById(R.id.plan_days_container);
        int currentWeek = 0;
        for (WorkoutDay day : WorkoutPlanRepository.getProgram()) {
            if (day.getWeekNumber() != currentWeek) {
                currentWeek = day.getWeekNumber();
                addWeekHeader(daysContainer, day);
            }
            daysContainer.addView(createDayCard(day, isDayCompleted(day.getDayNumber())));
        }
    }

    private void addWeekHeader(LinearLayout container, WorkoutDay day) {
        TextView weekTitle = new TextView(this);
        weekTitle.setText(getString(day.getWeekTitleResource(), day.getWeekNumber()));
        weekTitle.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        weekTitle.setTextSize(20);
        weekTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (day.getWeekNumber() > 1) {
            titleParams.topMargin = dp(20);
        }
        container.addView(weekTitle, titleParams);

        TextView subtitle = new TextView(this);
        subtitle.setText(day.getWeekSubtitleResource());
        subtitle.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        subtitle.setTextSize(14);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(3);
        subtitleParams.bottomMargin = dp(12);
        container.addView(subtitle, subtitleParams);
    }

    private MaterialCardView createDayCard(WorkoutDay day, boolean completed) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(108));
        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(22));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(completed ? 2 : 1));
        card.setStrokeColor(ContextCompat.getColor(this, completed
                ? R.color.workout_card_selected_border
                : R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, completed
                ? R.color.workout_card_selected
                : R.color.workout_card));
        card.setClickable(true);
        card.setFocusable(true);

        String dayTitle = getString(R.string.day_title_format, day.getDayNumber());
        String summary = getDaySummary(day, completed);
        card.setContentDescription(dayTitle + ", " + summary);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(9), dp(9), dp(16), dp(9));

        MaterialCardView imageCard = new MaterialCardView(this);
        imageCard.setRadius(dp(19));
        imageCard.setCardElevation(0f);
        imageCard.setStrokeWidth(0);
        ImageView thumbnail = new ImageView(this);
        thumbnail.setImageResource(day.getThumbnailResource());
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setContentDescription(getString(
                R.string.day_workout_image_description, day.getDayNumber()));
        imageCard.addView(thumbnail);
        row.addView(imageCard, new LinearLayout.LayoutParams(dp(88), dp(88)));

        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        textParams.setMarginStart(dp(16));

        TextView title = new TextView(this);
        title.setText(dayTitle);
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(21);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        textColumn.addView(title);

        TextView details = new TextView(this);
        details.setText(summary);
        details.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        details.setTextSize(13);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailParams.topMargin = dp(4);
        textColumn.addView(details, detailParams);
        row.addView(textColumn, textParams);

        TextView trailing = new TextView(this);
        trailing.setText(completed ? "✓" : "›");
        trailing.setTextColor(ContextCompat.getColor(this,
                completed ? R.color.fitness_green : R.color.home_text_secondary));
        trailing.setTextSize(23);
        trailing.setGravity(Gravity.CENTER);
        row.addView(trailing, new LinearLayout.LayoutParams(dp(26), dp(48)));

        card.addView(row);
        card.setOnClickListener(view -> showDayDetails(day.getDayNumber()));
        return card;
    }

    private String getDaySummary(WorkoutDay day, boolean completed) {
        String summary = day.isRestDay()
                ? getString(R.string.day_rest)
                : getString(R.string.day_summary_format,
                day.getDurationMinutes(), day.getExerciseCount());
        if (completed) {
            summary += "  ·  " + getString(R.string.day_completed);
        }
        return summary;
    }

    private void showDayDetails(int dayNumber) {
        cancelSessionTimer();
        if (currentPage != Page.SESSION) {
            dayDetailOriginPage = currentPage;
        }
        activeDay = WorkoutPlanRepository.getDay(dayNumber);
        activeDiscoverWorkout = null;
        activeExercises = activeDay.getExercises();
        planSession = true;
        currentPage = Page.DAY_DETAIL;
        bottomNavigation.setVisibility(View.VISIBLE);
        inflatePage(R.layout.page_day_detail);
        bindCameraAccessButton(R.id.button_camera_access_workout);

        TextView week = findViewById(R.id.day_detail_week);
        week.setText(getString(
                R.string.day_detail_week_format,
                getString(activeDay.getWeekTitleResource(), activeDay.getWeekNumber()),
                getString(activeDay.getWeekSubtitleResource())));

        TextView title = findViewById(R.id.day_detail_title);
        title.setText(getString(R.string.day_title_format, activeDay.getDayNumber()));

        TextView subtitle = findViewById(R.id.day_detail_subtitle);
        subtitle.setText(activeDay.isRestDay()
                ? getString(R.string.day_rest)
                : getString(R.string.day_summary_format,
                activeDay.getDurationMinutes(), activeDay.getExerciseCount()));

        ImageView image = findViewById(R.id.day_detail_image);
        image.setImageResource(activeDay.getThumbnailResource());
        image.setContentDescription(getString(
                R.string.day_workout_image_description, activeDay.getDayNumber()));

        LinearLayout steps = findViewById(R.id.day_exercise_steps);
        MaterialCardView restMessage = findViewById(R.id.rest_day_message_card);
        TextView sectionTitle = findViewById(R.id.day_detail_section_title);
        MaterialButton startButton = findViewById(R.id.button_day_start);
        if (activeDay.isRestDay()) {
            sectionTitle.setVisibility(View.GONE);
            steps.setVisibility(View.GONE);
            restMessage.setVisibility(View.VISIBLE);
            startButton.setText(isDayCompleted(dayNumber)
                    ? R.string.day_completed
                    : R.string.mark_rest_complete);
            startButton.setOnClickListener(view -> {
                markDayCompleted(dayNumber);
                showSessionComplete(activeDay, true);
            });
        } else {
            sectionTitle.setVisibility(View.VISIBLE);
            steps.setVisibility(View.VISIBLE);
            restMessage.setVisibility(View.GONE);
            for (ExerciseStep exercise : activeDay.getExercises()) {
                steps.addView(createExercisePreview(exercise));
            }
            startButton.setText(isDayCompleted(dayNumber)
                    ? R.string.repeat_workout
                    : R.string.start_day_workout);
            startButton.setOnClickListener(view -> startSession(dayNumber));
        }
    }

    private void returnFromPlanDayDetail() {
        if (dayDetailOriginPage == Page.HISTORY_ALL) {
            showAllHistory(historyAllFilterMillis);
        } else if (dayDetailOriginPage == Page.HISTORY) {
            showHistoryPage();
        } else {
            showPlanPage();
        }
    }

    private void returnFromPlanSession() {
        if (dayDetailOriginPage == Page.HISTORY_ALL) {
            showAllHistory(historyAllFilterMillis);
        } else if (dayDetailOriginPage == Page.HISTORY) {
            showHistoryPage();
        } else {
            showPlanPage();
        }
    }

    private MaterialCardView createExercisePreview(ExerciseStep exercise) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(8);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(16));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.workout_card));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(getString(exercise.getNameResource()) + ", "
                + getString(exercise.getInstructionResource()) + ", "
                + getString(R.string.exercise_preview_button));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13), dp(12), dp(13), dp(12));

        ImageView thumbnail = new ImageView(this);
        thumbnail.setImageResource(exercise.getImageResource());
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setContentDescription(getString(exercise.getNameResource()));
        row.addView(thumbnail, new LinearLayout.LayoutParams(dp(62), dp(62)));

        TextView number = new TextView(this);
        number.setText(getString(R.string.exercise_step_title_format, exercise.getNumber()));
        number.setTextColor(ContextCompat.getColor(this, R.color.fitness_green));
        number.setTextSize(12);
        number.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams numberParams = new LinearLayout.LayoutParams(
                dp(48), ViewGroup.LayoutParams.WRAP_CONTENT);
        numberParams.setMarginStart(dp(10));
        row.addView(number, numberParams);

        LinearLayout description = new LinearLayout(this);
        description.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);

        TextView name = new TextView(this);
        name.setText(exercise.getNameResource());
        name.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        name.setTextSize(14);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        description.addView(name);

        TextView instruction = new TextView(this);
        instruction.setText(exercise.getInstructionResource());
        instruction.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        instruction.setTextSize(12);
        LinearLayout.LayoutParams instructionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        instructionParams.topMargin = dp(4);
        description.addView(instruction, instructionParams);
        row.addView(description, descriptionParams);

        TextView duration = new TextView(this);
        duration.setText(getString(
                R.string.exercise_step_duration_format, exercise.getDurationSeconds()));
        duration.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        duration.setTextSize(12);
        LinearLayout.LayoutParams durationParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        durationParams.setMarginStart(dp(8));
        row.addView(duration, durationParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(row);

        Uri selectedVideo = getExerciseVideoUri(exercise.getNameResource());
        card.setContentDescription(getString(exercise.getNameResource()) + ", "
                + getString(exercise.getInstructionResource()) + ", "
                + getString(selectedVideo == null
                        ? R.string.exercise_preview_button
                        : R.string.exercise_preview_video_button));
        TextView videoStatus = new TextView(this);
        videoStatus.setId(View.generateViewId());
        videoStatus.setText(selectedVideo == null
                ? R.string.exercise_video_not_selected
                : R.string.exercise_video_selected);
        videoStatus.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        videoStatus.setTextSize(12);
        LinearLayout.LayoutParams videoStatusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        videoStatusParams.setMarginStart(dp(13));
        videoStatusParams.setMarginEnd(dp(13));
        content.addView(videoStatus, videoStatusParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        MaterialButton previewButton = new MaterialButton(this);
        previewButton.setId(View.generateViewId());
        previewButton.setText(selectedVideo == null
                ? R.string.exercise_preview_button
                : R.string.exercise_preview_video_button);
        previewButton.setAllCaps(false);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        buttonParams.setMarginEnd(dp(8));
        previewButton.setLayoutParams(buttonParams);
        actions.addView(previewButton);

        MaterialButton videoButton = new MaterialButton(
                this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        videoButton.setId(View.generateViewId());
        videoButton.setText(selectedVideo == null
                ? R.string.exercise_video_add_button
                : R.string.exercise_video_change_button);
        videoButton.setAllCaps(false);
        actions.addView(videoButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = dp(4);
        content.addView(actions, actionsParams);

        card.addView(content);
        previewButton.setOnClickListener(view -> showExerciseVideoPreview(exercise));
        videoButton.setOnClickListener(view -> showExerciseVideoOptions(
                exercise, previewButton, videoButton, videoStatus));
        card.setOnClickListener(view -> showExerciseVideoPreview(exercise));
        return card;
    }

    private void showExerciseVideoOptions(
            ExerciseStep exercise,
            MaterialButton previewButton,
            MaterialButton videoButton,
            TextView videoStatus) {
        Uri selectedVideo = getExerciseVideoUri(exercise.getNameResource());
        if (selectedVideo == null) {
            launchExerciseVideoPicker(exercise, previewButton, videoButton, videoStatus);
            return;
        }

        String[] options = {
                getString(R.string.exercise_video_change_button),
                getString(R.string.exercise_video_remove_button)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(exercise.getNameResource())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        launchExerciseVideoPicker(exercise, previewButton, videoButton, videoStatus);
                    } else {
                        removeExerciseVideo(
                                exercise.getNameResource(),
                                previewButton,
                                videoButton,
                                videoStatus);
                    }
                })
                .show();
    }

    private void launchExerciseVideoPicker(
            ExerciseStep exercise,
            MaterialButton previewButton,
            MaterialButton videoButton,
            TextView videoStatus) {
        pendingExerciseVideoNameResource = exercise.getNameResource();
        pendingExerciseVideoPreviewButtonId = previewButton.getId();
        pendingExerciseVideoButtonId = videoButton.getId();
        pendingExerciseVideoStatusId = videoStatus.getId();
        exerciseVideoImportLauncher.launch(new String[]{"video/*"});
    }

    private void handleExerciseVideoSelected(Uri uri) {
        int exerciseNameResource = pendingExerciseVideoNameResource;
        if (uri == null) {
            clearPendingExerciseVideoSelection();
            return;
        }
        if (exerciseNameResource <= 0) {
            Log.e(TAG, "Exercise video picker returned a video without an exercise selection.");
            Toast.makeText(this, R.string.exercise_video_selection_failed, Toast.LENGTH_LONG)
                    .show();
            clearPendingExerciseVideoSelection();
            return;
        }

        try {
            getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException | IllegalArgumentException exception) {
            Log.e(TAG, "Could not keep access to the selected exercise video.", exception);
            Toast.makeText(this, R.string.exercise_video_selection_failed, Toast.LENGTH_LONG)
                    .show();
            clearPendingExerciseVideoSelection();
            return;
        }

        SharedPreferences preferences = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE);
        String preferenceKey = getExerciseVideoPreferenceKey(exerciseNameResource);
        String previousUri = preferences.getString(preferenceKey, null);
        preferences.edit().putString(preferenceKey, uri.toString()).apply();
        releaseExerciseVideoPermission(previousUri, uri.toString());

        MaterialButton previewButton = findViewById(pendingExerciseVideoPreviewButtonId);
        if (previewButton != null) {
            previewButton.setText(R.string.exercise_preview_video_button);
        }
        MaterialButton videoButton = findViewById(pendingExerciseVideoButtonId);
        if (videoButton != null) {
            videoButton.setText(R.string.exercise_video_change_button);
        }
        TextView videoStatus = findViewById(pendingExerciseVideoStatusId);
        if (videoStatus != null) {
            videoStatus.setText(R.string.exercise_video_selected);
        }
        Toast.makeText(this, R.string.exercise_video_selection_saved, Toast.LENGTH_SHORT).show();
        clearPendingExerciseVideoSelection();
    }

    private void removeExerciseVideo(
            int exerciseNameResource,
            MaterialButton previewButton,
            MaterialButton videoButton,
            TextView videoStatus) {
        String preferenceKey = getExerciseVideoPreferenceKey(exerciseNameResource);
        String previousUri = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getString(preferenceKey, null);
        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .edit()
                .remove(preferenceKey)
                .apply();
        releaseExerciseVideoPermission(previousUri, null);
        previewButton.setText(R.string.exercise_preview_button);
        videoButton.setText(R.string.exercise_video_add_button);
        videoStatus.setText(R.string.exercise_video_not_selected);
        Toast.makeText(this, R.string.exercise_video_selection_removed, Toast.LENGTH_SHORT).show();
    }

    private void releaseExerciseVideoPermission(String previousUri, String retainedUri) {
        if (TextUtils.isEmpty(previousUri) || previousUri.equals(retainedUri)) {
            return;
        }
        for (Map.Entry<String, ?> entry : getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getAll()
                .entrySet()) {
            if (entry.getKey().startsWith(EXERCISE_VIDEO_URI_KEY_PREFIX)
                    && previousUri.equals(entry.getValue())) {
                return;
            }
        }
        try {
            getContentResolver().releasePersistableUriPermission(
                    Uri.parse(previousUri), Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException | IllegalArgumentException exception) {
            Log.w(TAG, "Could not release the previous exercise video access.", exception);
        }
    }

    private Uri getExerciseVideoUri(int exerciseNameResource) {
        String uri = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getString(getExerciseVideoPreferenceKey(exerciseNameResource), null);
        return TextUtils.isEmpty(uri) ? null : Uri.parse(uri);
    }

    private String getExerciseVideoPreferenceKey(int exerciseNameResource) {
        return EXERCISE_VIDEO_URI_KEY_PREFIX
                + getResources().getResourceEntryName(exerciseNameResource);
    }

    private void clearPendingExerciseVideoSelection() {
        pendingExerciseVideoNameResource = 0;
        pendingExerciseVideoPreviewButtonId = 0;
        pendingExerciseVideoButtonId = 0;
        pendingExerciseVideoStatusId = 0;
    }

    private void showExerciseVideoPreview(ExerciseStep exercise) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(16);
        content.setPadding(padding, padding, padding, dp(8));

        ExerciseAnimationView animationView = new ExerciseAnimationView(this);
        animationView.setMovement(
                getResources().getResourceEntryName(exercise.getNameResource()));
        FrameLayout mediaFrame = new FrameLayout(this);
        LinearLayout.LayoutParams mediaFrameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(230));
        mediaFrame.addView(animationView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        Uri selectedVideo = getExerciseVideoUri(exercise.getNameResource());
        VideoView videoView = new VideoView(this);
        boolean[] usingSelectedVideo = {selectedVideo != null};
        if (usingSelectedVideo[0]) {
            animationView.setVisibility(View.GONE);
            videoView.setVisibility(View.VISIBLE);
            videoView.setContentDescription(getString(exercise.getNameResource()));
            videoView.setVideoURI(selectedVideo);
        } else {
            videoView.setVisibility(View.GONE);
        }
        mediaFrame.addView(videoView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        content.addView(mediaFrame, mediaFrameParams);

        TextView instruction = new TextView(this);
        instruction.setText(exercise.getInstructionResource());
        instruction.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        instruction.setTextSize(14);
        LinearLayout.LayoutParams instructionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        instructionParams.topMargin = dp(12);
        content.addView(instruction, instructionParams);

        TextView musicLabel = new TextView(this);
        int savedMusicVolume = getExerciseMusicVolume();
        musicLabel.setText(getString(
                R.string.exercise_animation_music_volume, savedMusicVolume));
        musicLabel.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        musicLabel.setTextSize(13);
        LinearLayout.LayoutParams musicLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        musicLabelParams.topMargin = dp(10);
        content.addView(musicLabel, musicLabelParams);

        SeekBar musicVolume = new SeekBar(this);
        musicVolume.setMax(100);
        musicVolume.setProgress(savedMusicVolume);
        musicVolume.setContentDescription(getString(R.string.exercise_animation_music_label));
        content.addView(musicVolume, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        progressParams.topMargin = dp(12);
        content.addView(progress, progressParams);

        MaterialButton control = new MaterialButton(this);
        control.setText(R.string.exercise_animation_pause);
        control.setAllCaps(false);
        LinearLayout.LayoutParams controlParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        controlParams.topMargin = dp(8);
        content.addView(control, controlParams);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(exercise.getNameResource())
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(9000L);
        animator.setInterpolator(new LinearInterpolator());
        videoView.setOnPreparedListener(mediaPlayer -> {
            mediaPlayer.setLooping(true);
            if (animator.isRunning() && usingSelectedVideo[0]) {
                videoView.start();
            }
        });
        videoView.setOnErrorListener((mediaPlayer, what, extra) -> {
            usingSelectedVideo[0] = false;
            videoView.setVisibility(View.GONE);
            animationView.setVisibility(View.VISIBLE);
            Toast.makeText(
                    MainActivity.this,
                    R.string.exercise_video_playback_failed,
                    Toast.LENGTH_LONG).show();
            return true;
        });
        animator.addUpdateListener(valueAnimator -> {
            float value = (float) valueAnimator.getAnimatedValue();
            animationView.setProgress(value);
            progress.setProgress(Math.round(value * 100));
        });

        boolean[] cancelled = {false};
        boolean[] completionSaved = {false};
        boolean[] completed = {false};
        ExerciseMusicPlayer[] musicPlayer = {null};
        musicVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int volume, boolean fromUser) {
                musicLabel.setText(getString(R.string.exercise_animation_music_volume, volume));
                getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                        .edit()
                        .putInt(Constants.KEY_EXERCISE_MUSIC_VOLUME, volume)
                        .apply();
                if (musicPlayer[0] != null) {
                    try {
                        musicPlayer[0].setVolume(volume);
                    } catch (RuntimeException exception) {
                        handleExerciseMusicError(musicPlayer, exception);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                cancelled[0] = false;
                completionSaved[0] = false;
                completed[0] = false;
                control.setText(R.string.exercise_animation_pause);
                startExerciseMusic(musicPlayer);
                if (usingSelectedVideo[0]) {
                    videoView.start();
                }
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled[0] = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (cancelled[0] || completionSaved[0]) {
                    return;
                }
                completionSaved[0] = true;
                completed[0] = true;
                if (musicPlayer[0] != null) {
                    musicPlayer[0].pause();
                }
                if (videoView.isPlaying()) {
                    videoView.pause();
                }
                ExercisePreviewHistoryRepository.recordCompletion(
                        MainActivity.this,
                        getString(exercise.getNameResource()),
                        System.currentTimeMillis(),
                        9);
                control.setText(R.string.exercise_animation_replay);
                Toast.makeText(
                        MainActivity.this, R.string.exercise_preview_saved, Toast.LENGTH_SHORT)
                        .show();
            }
        });
        control.setOnClickListener(view -> {
            if (animator.isRunning()) {
                animator.pause();
                if (videoView.isPlaying()) {
                    videoView.pause();
                }
                if (musicPlayer[0] != null) {
                    musicPlayer[0].pause();
                }
                control.setText(R.string.exercise_animation_resume);
            } else if (animator.isPaused()) {
                animator.resume();
                if (usingSelectedVideo[0]) {
                    videoView.start();
                }
                if (musicPlayer[0] != null) {
                    try {
                        musicPlayer[0].resume();
                    } catch (RuntimeException exception) {
                        handleExerciseMusicError(musicPlayer, exception);
                    }
                }
                control.setText(R.string.exercise_animation_pause);
            } else if (completed[0]) {
                animationView.setProgress(0f);
                progress.setProgress(0);
                if (usingSelectedVideo[0]) {
                    videoView.seekTo(0);
                }
                animator.start();
            }
        });
        dialog.setOnDismissListener(ignored -> {
            if (animator.isStarted()) {
                animator.cancel();
            }
            if (musicPlayer[0] != null) {
                musicPlayer[0].release();
                musicPlayer[0] = null;
            }
            videoView.stopPlayback();
        });
        dialog.show();
        try {
            musicPlayer[0] = new ExerciseMusicPlayer();
            musicPlayer[0].setVolume(musicVolume.getProgress());
        } catch (RuntimeException exception) {
            handleExerciseMusicError(musicPlayer, exception);
        }
        animator.start();
    }

    private void startExerciseMusic(ExerciseMusicPlayer[] musicPlayer) {
        if (musicPlayer[0] == null) {
            return;
        }
        try {
            musicPlayer[0].start();
        } catch (RuntimeException exception) {
            handleExerciseMusicError(musicPlayer, exception);
        }
    }

    private void handleExerciseMusicError(
            ExerciseMusicPlayer[] musicPlayer, RuntimeException exception) {
        Log.e(TAG, "Exercise animation music playback failed.", exception);
        if (musicPlayer[0] != null) {
            musicPlayer[0].release();
            musicPlayer[0] = null;
        }
        Toast.makeText(this, R.string.exercise_animation_music_unavailable, Toast.LENGTH_LONG)
                .show();
    }

    private void startSession(int dayNumber) {
        cancelSessionTimer();
        activeDay = WorkoutPlanRepository.getDay(dayNumber);
        if (activeDay.isRestDay() || activeDay.getExerciseCount() == 0) {
            return;
        }

        activeDiscoverWorkout = null;
        activeExercises = activeDay.getExercises();
        planSession = true;
        openSessionScreen();
    }

    private void startDiscoverSession(DiscoverWorkout workout) {
        cancelSessionTimer();
        activeDay = null;
        activeDiscoverWorkout = workout;
        activeExercises = workout.getExercises();
        planSession = false;
        openSessionScreen();
    }

    private void openSessionScreen() {
        if (activeExercises.isEmpty()) {
            throw new IllegalStateException("A workout session must contain at least one step.");
        }
        currentPage = Page.SESSION;
        activeExerciseIndex = 0;
        restPeriod = false;
        timerRunning = false;
        sessionStarted = false;
        completedSessionSteps = new boolean[activeExercises.size()];
        remainingMillis = activeExercises.get(0).getDurationSeconds() * 1000L;
        bottomNavigation.setVisibility(View.GONE);
        inflatePage(R.layout.page_training_session);
        bindCameraAccessButton(R.id.button_camera_access_session);

        MaterialButton previous = findViewById(R.id.session_previous_button);
        MaterialButton toggle = findViewById(R.id.session_toggle_button);
        MaterialButton next = findViewById(R.id.session_next_button);
        MaterialButton end = findViewById(R.id.session_end_button);
        ImageButton voice = findViewById(R.id.session_voice_button);
        previous.setOnClickListener(view -> showPreviousExercise());
        toggle.setOnClickListener(view -> {
            if (timerRunning) {
                pauseSessionTimer();
            } else {
                startSessionTimer();
            }
        });
        next.setOnClickListener(view -> skipToNextExercise());
        end.setOnClickListener(view -> confirmEndSession());
        voice.setOnClickListener(view -> toggleVoiceGuidance());
        updateSessionVoiceButton();
        updateSessionScreen();
    }

    private void updateSessionScreen() {
        ExerciseStep exercise = activeExercises.get(activeExerciseIndex);
        TextView dayTitle = findViewById(R.id.session_day_title);
        if (planSession) {
            dayTitle.setText(getString(
                    R.string.session_day_title_format,
                    activeDay.getDayNumber(), activeDay.getWeekNumber()));
        } else {
            dayTitle.setText(getString(
                    R.string.discover_session_heading,
                    getString(activeDiscoverWorkout.getTitleResource())));
        }

        TextView counter = findViewById(R.id.session_step_counter);
        counter.setText(getString(
                R.string.session_step_counter_format,
                activeExerciseIndex + 1, activeExercises.size()));

        ProgressBar progress = findViewById(R.id.session_progress_bar);
        progress.setMax(activeExercises.size());
        progress.setProgress(activeExerciseIndex + 1);

        ExerciseAnimationView animationView = findViewById(R.id.session_exercise_image);
        VideoView videoView = findViewById(R.id.session_exercise_video);
        updateSessionExerciseMedia(exercise, animationView, videoView);

        TextView stage = findViewById(R.id.session_stage_label);
        stage.setText(restPeriod ? R.string.session_stage_rest : R.string.session_stage_work);

        TextView name = findViewById(R.id.session_exercise_name);
        name.setText(restPeriod ? R.string.session_rest_name : exercise.getNameResource());

        TextView instruction = findViewById(R.id.session_exercise_instruction);
        instruction.setText(restPeriod
                ? R.string.session_rest_instruction
                : exercise.getInstructionResource());

        TextView timer = findViewById(R.id.session_timer_text);
        timer.setText(formatTime(remainingMillis));

        MaterialButton toggle = findViewById(R.id.session_toggle_button);
        toggle.setText(timerRunning
                ? R.string.session_pause
                : sessionStarted ? R.string.session_resume : R.string.session_start);

        MaterialButton previous = findViewById(R.id.session_previous_button);
        previous.setEnabled(activeExerciseIndex > 0);

        MaterialButton next = findViewById(R.id.session_next_button);
        next.setEnabled(restPeriod || activeExerciseIndex < activeExercises.size() - 1);
        if (timerRunning && !restPeriod) {
            if (videoView.getVisibility() == View.VISIBLE) {
                pauseExerciseMotion();
                startSessionMusic();
            } else {
                startExerciseMotion(exercise);
            }
        } else {
            pauseExerciseMotion();
        }
    }

    private void updateSessionExerciseMedia(
            ExerciseStep exercise, ExerciseAnimationView animationView, VideoView videoView) {
        String movement = restPeriod
                ? "exercise_rest"
                : getResources().getResourceEntryName(exercise.getNameResource());
        animationView.setMovement(movement);
        animationView.setProgress(0f);
        animationView.setContentDescription(restPeriod
                ? getString(R.string.session_rest_name)
                : getString(exercise.getNameResource()));

        Uri selectedVideo = restPeriod ? null : getExerciseVideoUri(exercise.getNameResource());
        if (selectedVideo == null) {
            if (videoView.isPlaying()) {
                videoView.pause();
            }
            videoView.setVisibility(View.GONE);
            animationView.setVisibility(View.VISIBLE);
            activeSessionVideoUri = null;
            return;
        }

        String selectedVideoString = selectedVideo.toString();
        animationView.setVisibility(View.GONE);
        videoView.setVisibility(View.VISIBLE);
        videoView.setContentDescription(getString(exercise.getNameResource()));
        if (!selectedVideoString.equals(activeSessionVideoUri)) {
            activeSessionVideoUri = selectedVideoString;
            videoView.setOnPreparedListener(mediaPlayer -> {
                mediaPlayer.setLooping(true);
                if (timerRunning
                        && !restPeriod
                        && selectedVideoString.equals(activeSessionVideoUri)) {
                    videoView.start();
                }
            });
            videoView.setOnErrorListener((mediaPlayer, what, extra) -> {
                if (selectedVideoString.equals(activeSessionVideoUri)) {
                    activeSessionVideoUri = null;
                    videoView.setVisibility(View.GONE);
                    animationView.setVisibility(View.VISIBLE);
                    Toast.makeText(
                            MainActivity.this,
                            R.string.exercise_video_playback_failed,
                            Toast.LENGTH_LONG).show();
                    if (timerRunning && !restPeriod) {
                        startExerciseMotion(exercise);
                    }
                }
                return true;
            });
            try {
                videoView.setVideoURI(selectedVideo);
            } catch (IllegalArgumentException | SecurityException exception) {
                activeSessionVideoUri = null;
                videoView.setVisibility(View.GONE);
                animationView.setVisibility(View.VISIBLE);
                Log.e(TAG, "Could not open the selected exercise video.", exception);
                Toast.makeText(
                        this,
                        R.string.exercise_video_playback_failed,
                        Toast.LENGTH_LONG).show();
                return;
            }
        }

        if (timerRunning) {
            videoView.start();
        } else if (videoView.isPlaying()) {
            videoView.pause();
        }
    }

    private String formatTime(long millis) {
        long seconds = Math.max(0, (millis + 999) / 1000);
        return getString(R.string.session_timer_format, seconds / 60, seconds % 60);
    }

    private void startSessionTimer() {
        if (timerRunning || activeExercises.isEmpty() || currentPage != Page.SESSION) {
            return;
        }
        if (remainingMillis <= 0) {
            ExerciseStep exercise = activeExercises.get(activeExerciseIndex);
            remainingMillis = (restPeriod ? exercise.getRestSeconds()
                    : exercise.getDurationSeconds()) * 1000L;
        }

        sessionStarted = true;
        timerRunning = true;
        updateSessionScreen();
        speakCurrentSessionStep();
        sessionTimer = new CountDownTimer(remainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                TextView timer = findViewById(R.id.session_timer_text);
                if (timer != null && currentPage == Page.SESSION) {
                    timer.setText(formatTime(remainingMillis));
                }
            }

            @Override
            public void onFinish() {
                sessionTimer = null;
                timerRunning = false;
                remainingMillis = 0;
                finishCurrentTimerStage();
            }
        }.start();
    }

    private void pauseSessionTimer() {
        if (sessionTimer != null) {
            sessionTimer.cancel();
            sessionTimer = null;
        }
        timerRunning = false;
        sessionStarted = true;
        stopVoiceGuidance();
        updateSessionScreen();
    }

    private void toggleVoiceGuidance() {
        voiceGuidanceEnabled = !voiceGuidanceEnabled;
        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.KEY_VOICE_GUIDANCE_ENABLED, voiceGuidanceEnabled)
                .apply();

        if (voiceGuidanceEnabled) {
            if (voiceGuidanceUnavailable && voiceGuidance != null) {
                voiceGuidance.shutdown();
                voiceGuidance = null;
                voiceGuidanceUnavailable = false;
                voiceGuidanceReady = false;
            }
            if (timerRunning) {
                speakCurrentSessionStep();
            }
        } else {
            stopVoiceGuidance();
        }
        updateSessionVoiceButton();
    }

    private void updateSessionVoiceButton() {
        ImageButton button = findViewById(R.id.session_voice_button);
        if (button == null) {
            return;
        }
        if (voiceGuidanceUnavailable) {
            button.setImageResource(R.drawable.ic_volume_off);
            button.setContentDescription(getString(R.string.session_voice_unavailable));
        } else if (voiceGuidanceEnabled) {
            button.setImageResource(R.drawable.ic_volume_up);
            button.setContentDescription(getString(R.string.session_voice_turn_off));
        } else {
            button.setImageResource(R.drawable.ic_volume_off);
            button.setContentDescription(getString(R.string.session_voice_turn_on));
        }
    }

    private void speakCurrentSessionStep() {
        if (!voiceGuidanceEnabled || currentPage != Page.SESSION) {
            return;
        }
        if (voiceGuidance == null) {
            voiceGuidance = new TextToSpeech(getApplicationContext(), status -> {
                if (status != TextToSpeech.SUCCESS) {
                    onVoiceGuidanceUnavailable("Text-to-speech initialization failed.");
                    return;
                }

                int languageStatus = voiceGuidance.setLanguage(Locale.getDefault());
                if (languageStatus < 0) {
                    languageStatus = voiceGuidance.setLanguage(Locale.US);
                }
                if (languageStatus < 0) {
                    onVoiceGuidanceUnavailable("No supported text-to-speech voice is installed.");
                    return;
                }

                voiceGuidance.setSpeechRate(0.95f);
                voiceGuidanceReady = true;
                voiceGuidanceUnavailable = false;
                updateSessionVoiceButton();
                speakCurrentSessionStep();
            });
            return;
        }
        if (!voiceGuidanceReady || !timerRunning) {
            return;
        }

        int nameResource = restPeriod
                ? R.string.session_rest_name
                : activeExercises.get(activeExerciseIndex).getNameResource();
        int instructionResource = restPeriod
                ? R.string.session_rest_instruction
                : activeExercises.get(activeExerciseIndex).getInstructionResource();
        String prompt = getString(nameResource) + ". " + getString(instructionResource);
        int speechStatus = voiceGuidance.speak(
                prompt,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "session-step-" + activeExerciseIndex + "-" + restPeriod);
        if (speechStatus == TextToSpeech.ERROR) {
            onVoiceGuidanceUnavailable("Text-to-speech could not speak the exercise prompt.");
        }
    }

    private void onVoiceGuidanceUnavailable(String message) {
        voiceGuidanceReady = false;
        voiceGuidanceUnavailable = true;
        Log.w(TAG, message);
        updateSessionVoiceButton();
        if (!isFinishing()) {
            Toast.makeText(this, R.string.session_voice_unavailable_notice, Toast.LENGTH_LONG)
                    .show();
        }
    }

    private void stopVoiceGuidance() {
        if (voiceGuidance != null) {
            voiceGuidance.stop();
        }
    }

    private void startExerciseMotion(ExerciseStep exercise) {
        ExerciseAnimationView animationView = findViewById(R.id.session_exercise_image);
        if (animationView == null) {
            return;
        }
        if (exerciseMotionAnimator != null) {
            if (exerciseMotionAnimator.isPaused()) {
                exerciseMotionAnimator.resume();
                if (sessionMusicPlayer != null) {
                    sessionMusicPlayer.resume();
                }
            } else if (!exerciseMotionAnimator.isRunning()) {
                exerciseMotionAnimator.start();
                startSessionMusic();
            }
            return;
        }
        stopExerciseMotion();

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(9000L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            animationView.setProgress((float) animation.getAnimatedValue());
        });
        exerciseMotionAnimator = animator;
        animator.start();
        startSessionMusic();
    }

    private void stopExerciseMotion() {
        if (exerciseMotionAnimator != null) {
            exerciseMotionAnimator.cancel();
            exerciseMotionAnimator = null;
        }
        if (sessionMusicPlayer != null) {
            sessionMusicPlayer.pause();
        }
    }

    private void pauseExerciseMotion() {
        if (exerciseMotionAnimator != null && exerciseMotionAnimator.isRunning()) {
            exerciseMotionAnimator.pause();
        }
        if (sessionMusicPlayer != null) {
            sessionMusicPlayer.pause();
        }
    }

    private void startSessionMusic() {
        if (sessionMusicPlayer == null) {
            try {
                sessionMusicPlayer = new ExerciseMusicPlayer();
                sessionMusicPlayer.setVolume(getExerciseMusicVolume());
                sessionMusicPlayer.start();
            } catch (RuntimeException exception) {
                handleSessionMusicError(exception);
                return;
            }
        } else {
            try {
                sessionMusicPlayer.resume();
            } catch (RuntimeException exception) {
                handleSessionMusicError(exception);
            }
        }
    }

    private void handleSessionMusicError(RuntimeException exception) {
        Log.e(TAG, "Exercise session music playback failed.", exception);
        if (sessionMusicPlayer != null) {
            sessionMusicPlayer.release();
            sessionMusicPlayer = null;
        }
        Toast.makeText(this, R.string.exercise_animation_music_unavailable, Toast.LENGTH_LONG)
                .show();
    }

    private void releaseSessionMusic() {
        if (sessionMusicPlayer != null) {
            sessionMusicPlayer.release();
            sessionMusicPlayer = null;
        }
    }

    private void finishCurrentTimerStage() {
        if (restPeriod) {
            restPeriod = false;
            activeExerciseIndex++;
            if (activeExerciseIndex >= activeExercises.size()) {
                showSessionComplete(false);
                return;
            }
            remainingMillis = activeExercises.get(activeExerciseIndex).getDurationSeconds() * 1000L;
            updateSessionScreen();
            startSessionTimer();
            return;
        }

        completedSessionSteps[activeExerciseIndex] = true;
        if (activeExerciseIndex == activeExercises.size() - 1) {
            if (areAllSessionStepsComplete()) {
                markActiveWorkoutCompleted();
                showSessionComplete(false);
            } else {
                promptForSkippedExercises();
            }
            return;
        }

        restPeriod = true;
        remainingMillis = activeExercises.get(activeExerciseIndex).getRestSeconds() * 1000L;
        updateSessionScreen();
        startSessionTimer();
    }

    private void showPreviousExercise() {
        if (activeExerciseIndex <= 0) {
            return;
        }
        cancelSessionTimer();
        activeExerciseIndex--;
        restPeriod = false;
        sessionStarted = false;
        remainingMillis = activeExercises.get(activeExerciseIndex).getDurationSeconds() * 1000L;
        updateSessionScreen();
    }

    private void skipToNextExercise() {
        if (restPeriod) {
            cancelSessionTimer();
            restPeriod = false;
            activeExerciseIndex++;
            sessionStarted = false;
            remainingMillis = activeExercises.get(activeExerciseIndex).getDurationSeconds() * 1000L;
            updateSessionScreen();
            return;
        }
        if (activeExerciseIndex < activeExercises.size() - 1) {
            cancelSessionTimer();
            activeExerciseIndex++;
            sessionStarted = false;
            remainingMillis = activeExercises.get(activeExerciseIndex).getDurationSeconds() * 1000L;
            updateSessionScreen();
        }
    }

    private boolean areAllSessionStepsComplete() {
        for (boolean completed : completedSessionSteps) {
            if (!completed) {
                return false;
            }
        }
        return true;
    }

    private void promptForSkippedExercises() {
        int firstIncomplete = 0;
        while (firstIncomplete < completedSessionSteps.length
                && completedSessionSteps[firstIncomplete]) {
            firstIncomplete++;
        }
        if (firstIncomplete >= completedSessionSteps.length) {
            markActiveWorkoutCompleted();
            showSessionComplete(false);
            return;
        }

        activeExerciseIndex = firstIncomplete;
        restPeriod = false;
        sessionStarted = false;
        remainingMillis = activeExercises.get(activeExerciseIndex).getDurationSeconds() * 1000L;
        updateSessionScreen();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.session_incomplete_title)
                .setMessage(R.string.session_incomplete_message)
                .setNegativeButton(R.string.session_incomplete_action,
                        (dialog, which) -> {
                            if (planSession) {
                                showDayDetails(activeDay.getDayNumber());
                            } else {
                                showDiscoverWorkoutDetails(activeDiscoverWorkout);
                            }
                        })
                .setPositiveButton(R.string.session_continue,
                        (dialog, which) -> startSessionTimer())
                .show();
    }

    private void confirmEndSession() {
        if (activeExercises.isEmpty()) {
            return;
        }
        if (timerRunning) {
            pauseSessionTimer();
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.session_end_title)
                .setMessage(R.string.session_end_message)
                .setNegativeButton(R.string.session_end_cancel, null)
                .setPositiveButton(R.string.session_end_confirm,
                        (dialog, which) -> {
                            if (planSession) {
                                showDayDetails(activeDay.getDayNumber());
                            } else {
                                showDiscoverWorkoutDetails(activeDiscoverWorkout);
                            }
                        })
                .show();
    }

    private void showSessionComplete(WorkoutDay day, boolean restDay) {
        activeDay = day;
        activeDiscoverWorkout = null;
        activeExercises = day.getExercises();
        planSession = true;
        showSessionComplete(restDay);
    }

    private void showSessionComplete(boolean restDay) {
        cancelSessionTimer();
        currentPage = Page.SESSION_COMPLETE;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(
                planSession ? R.id.nav_plan : R.id.nav_discover).setChecked(true);
        inflatePage(R.layout.page_session_complete);

        TextView summary = findViewById(R.id.session_complete_summary);
        if (restDay) {
            summary.setText(getString(
                    R.string.session_rest_complete_summary_format, activeDay.getDayNumber()));
        } else if (planSession) {
            summary.setText(getString(
                    R.string.session_complete_summary_format,
                    activeDay.getDayNumber(), activeExercises.size()));
        } else {
            summary.setText(getString(
                    R.string.discover_session_complete_format,
                    getString(activeDiscoverWorkout.getTitleResource()), activeExercises.size()));
        }

        MaterialButton backToPlan = findViewById(R.id.session_complete_plan_button);
        if (planSession) {
            if (dayDetailOriginPage == Page.HISTORY
                    || dayDetailOriginPage == Page.HISTORY_ALL) {
                backToPlan.setText(R.string.session_back_to_history);
                backToPlan.setOnClickListener(view -> {
                    if (dayDetailOriginPage == Page.HISTORY_ALL) {
                        showAllHistory(historyAllFilterMillis);
                    } else {
                        showHistoryPage();
                    }
                });
            } else {
                backToPlan.setText(R.string.session_back_to_plan);
                backToPlan.setOnClickListener(view -> showPlanPage());
            }
        } else {
            if (discoverDetailOriginPage == Page.HISTORY
                    || discoverDetailOriginPage == Page.HISTORY_ALL) {
                backToPlan.setText(R.string.session_back_to_history);
                backToPlan.setOnClickListener(view -> {
                    if (discoverDetailOriginPage == Page.HISTORY_ALL) {
                        showAllHistory(historyAllFilterMillis);
                    } else {
                        showHistoryPage();
                    }
                });
            } else if (discoverDetailOriginPage == Page.ME) {
                backToPlan.setText(R.string.session_back_to_me);
                backToPlan.setOnClickListener(view -> returnFromDiscoverDetail());
            } else {
                backToPlan.setText(R.string.session_back_to_discover);
                backToPlan.setOnClickListener(view -> returnFromDiscoverDetail());
            }
        }
    }

    private void markActiveWorkoutCompleted() {
        if (planSession) {
            markDayCompleted(activeDay.getDayNumber());
            return;
        }

        int mask = getCompletedDiscoverWorkoutMask();
        mask |= 1 << (activeDiscoverWorkout.getId() - 1);
        long completedAt = System.currentTimeMillis();
        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .edit()
                .putInt(Constants.KEY_COMPLETED_DISCOVER_WORKOUTS, mask)
                .putInt(Constants.KEY_LAST_DISCOVER_WORKOUT, activeDiscoverWorkout.getId())
                .putLong(Constants.KEY_DISCOVER_COMPLETED_AT_PREFIX
                        + activeDiscoverWorkout.getId(), completedAt)
                .apply();
        WorkoutHistoryRepository.recordCompletion(
                this, true, activeDiscoverWorkout.getId(), completedAt,
                getPlannedDurationSeconds(activeExercises));
    }

    private void showDiscoverPage() {
        cancelSessionTimer();
        activeDay = null;
        activeDiscoverWorkout = null;
        activeExercises = Collections.emptyList();
        currentPage = Page.DISCOVER;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(R.id.nav_discover).setChecked(true);
        inflatePage(R.layout.page_discover);
        LinearLayout content = findViewById(R.id.discover_categories);
        addRecentDiscoverCard(content);
        addDiscoverFocusAreas(content);
        for (int categoryResource : getDiscoverCategoryResources()) {
            addDiscoverCategory(content, categoryResource);
        }
    }

    private int[] getDiscoverCategoryResources() {
        return new int[]{
                R.string.discover_category_hiit,
                R.string.discover_category_beginner,
                R.string.discover_category_hottest,
                R.string.discover_category_burn_fat,
                R.string.discover_category_stretch,
                R.string.discover_category_muscle,
                R.string.discover_category_killer,
                R.string.discover_category_equipment,
                R.string.discover_category_core,
                R.string.discover_category_chest
        };
    }

    private void addRecentDiscoverCard(LinearLayout container) {
        addDiscoverSectionHeader(
                container, R.string.discover_recent_title, R.string.discover_view_all,
                this::showDiscoverAllWorkouts);
        DiscoverWorkout recent = getRecentDiscoverWorkout();
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(112));
        params.bottomMargin = dp(24);
        card.setLayoutParams(params);
        card.setRadius(dp(22));
        card.setCardElevation(0f);
        card.setStrokeWidth(0);
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.tip_background));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(16), dp(12));

        ImageView image = new ImageView(this);
        image.setImageResource(recent.getImageResource());
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription(getString(recent.getTitleResource()));
        row.addView(image, new LinearLayout.LayoutParams(dp(84), dp(84)));

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.setMarginStart(dp(14));

        TextView title = new TextView(this);
        title.setText(recent.getTitleResource());
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(17);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        text.addView(title);

        TextView status = new TextView(this);
        status.setText(isDiscoverWorkoutCompleted(recent.getId())
                ? getString(R.string.discover_recent_completed)
                : getString(R.string.discover_duration_exercises_format,
                recent.getDurationMinutes(), recent.getExerciseCount()));
        status.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        status.setTextSize(14);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(5);
        text.addView(status, statusParams);
        row.addView(text, textParams);

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextSize(26);
        arrow.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        row.addView(arrow);

        card.addView(row);
        card.setOnClickListener(view -> showDiscoverWorkoutDetails(recent));
        container.addView(card);
    }

    private DiscoverWorkout getRecentDiscoverWorkout() {
        int lastWorkoutId = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getInt(Constants.KEY_LAST_DISCOVER_WORKOUT, 1);
        for (DiscoverWorkout workout : DiscoverWorkoutRepository.getWorkouts()) {
            if (workout.getId() == lastWorkoutId) {
                return workout;
            }
        }
        return DiscoverWorkoutRepository.getWorkout(1);
    }

    private void addDiscoverFocusAreas(LinearLayout container) {
        TextView title = new TextView(this);
        title.setText(R.string.discover_focus_title);
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(21);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = dp(14);
        container.addView(title, titleParams);

        int[] labels = {
                R.string.discover_focus_full_body,
                R.string.discover_focus_core,
                R.string.discover_focus_chest,
                R.string.discover_focus_legs,
                R.string.discover_focus_flexibility
        };
        int[] images = {
                R.drawable.exercise_full_body,
                R.drawable.exercise_core,
                R.drawable.exercise_pushup,
                R.drawable.exercise_lunge,
                R.drawable.exercise_yoga
        };
        int[] categories = {
                R.string.discover_category_muscle,
                R.string.discover_category_core,
                R.string.discover_category_chest,
                R.string.discover_category_burn_fat,
                R.string.discover_category_stretch
        };

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int index = 0; index < labels.length; index++) {
            final int category = categories[index];
            LinearLayout focus = new LinearLayout(this);
            focus.setGravity(Gravity.CENTER_HORIZONTAL);
            focus.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams focusParams = new LinearLayout.LayoutParams(
                    dp(94), ViewGroup.LayoutParams.WRAP_CONTENT);
            focusParams.setMarginEnd(dp(8));

            MaterialCardView imageCard = new MaterialCardView(this);
            imageCard.setRadius(dp(42));
            imageCard.setCardElevation(0f);
            imageCard.setStrokeWidth(0);
            ImageView image = new ImageView(this);
            image.setImageResource(images[index]);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setContentDescription(getString(labels[index]));
            imageCard.addView(image, new ViewGroup.LayoutParams(dp(82), dp(82)));
            focus.addView(imageCard, new LinearLayout.LayoutParams(dp(82), dp(82)));

            TextView label = new TextView(this);
            label.setText(labels[index]);
            label.setGravity(Gravity.CENTER);
            label.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
            label.setTextSize(13);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            labelParams.topMargin = dp(8);
            focus.addView(label, labelParams);
            focus.setClickable(true);
            focus.setFocusable(true);
            focus.setOnClickListener(view -> showDiscoverCategory(category));
            row.addView(focus, focusParams);
        }
        scroll.addView(row, new HorizontalScrollView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollParams.bottomMargin = dp(26);
        container.addView(scroll, scrollParams);
    }

    private void addDiscoverCategory(LinearLayout container, int categoryResource) {
        List<DiscoverWorkout> workouts =
                DiscoverWorkoutRepository.getWorkoutsForCategory(categoryResource);
        if (workouts.isEmpty()) {
            return;
        }
        addDiscoverSectionHeader(container, categoryResource, R.string.discover_view_all,
                () -> showDiscoverCategory(categoryResource));

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (DiscoverWorkout workout : workouts) {
            row.addView(createDiscoverWorkoutCard(workout));
        }
        scroll.addView(row, new HorizontalScrollView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollParams.bottomMargin = dp(24);
        container.addView(scroll, scrollParams);
    }

    private void addDiscoverSectionHeader(
            LinearLayout container, int titleResource, int actionResource, Runnable onAction) {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headerParams.bottomMargin = dp(12);

        TextView title = new TextView(this);
        title.setText(titleResource);
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(21);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView action = new TextView(this);
        action.setText(actionResource);
        action.setTextColor(ContextCompat.getColor(this, R.color.fitness_green));
        action.setTextSize(15);
        action.setClickable(true);
        action.setFocusable(true);
        action.setOnClickListener(view -> onAction.run());
        header.addView(action);
        container.addView(header, headerParams);
    }

    private MaterialCardView createDiscoverWorkoutCard(DiscoverWorkout workout) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                dp(270), ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMarginEnd(dp(12));
        card.setLayoutParams(cardParams);
        card.setRadius(dp(18));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.workout_card));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(getString(workout.getTitleResource()) + ", "
                + getString(R.string.discover_duration_exercises_format,
                workout.getDurationMinutes(), workout.getExerciseCount()));

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        ImageView image = new ImageView(this);
        image.setImageResource(workout.getImageResource());
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription(getString(workout.getTitleResource()));
        column.addView(image, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(148)));

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setPadding(dp(13), dp(11), dp(13), dp(13));
        TextView title = new TextView(this);
        title.setText(workout.getTitleResource());
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(16);
        title.setMaxLines(2);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        text.addView(title);
        TextView meta = new TextView(this);
        meta.setText(getString(
                R.string.discover_duration_exercises_format,
                workout.getDurationMinutes(), workout.getExerciseCount()));
        meta.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        meta.setTextSize(13);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        metaParams.topMargin = dp(4);
        text.addView(meta, metaParams);
        column.addView(text);
        card.addView(column);
        card.setOnClickListener(view -> showDiscoverWorkoutDetails(workout));
        return card;
    }

    private void showDiscoverCategory(int categoryResource) {
        cancelSessionTimer();
        discoverListCategoryResource = categoryResource;
        currentPage = Page.DISCOVER_LIST;
        bottomNavigation.setVisibility(View.VISIBLE);
        inflatePage(R.layout.page_discover_list);
        TextView title = findViewById(R.id.discover_list_title);
        title.setText(getString(R.string.discover_all_workouts_format,
                getString(categoryResource)));
        LinearLayout list = findViewById(R.id.discover_list_items);
        List<DiscoverWorkout> workouts =
                DiscoverWorkoutRepository.getWorkoutsForCategory(categoryResource);
        TextView empty = findViewById(R.id.discover_list_empty);
        empty.setVisibility(workouts.isEmpty() ? View.VISIBLE : View.GONE);
        for (DiscoverWorkout workout : workouts) {
            list.addView(createDiscoverWorkoutListCard(workout));
        }
    }

    private void showDiscoverAllWorkouts() {
        cancelSessionTimer();
        discoverListCategoryResource = 0;
        currentPage = Page.DISCOVER_LIST;
        bottomNavigation.setVisibility(View.VISIBLE);
        inflatePage(R.layout.page_discover_list);
        TextView title = findViewById(R.id.discover_list_title);
        title.setText(R.string.discover_title);
        LinearLayout list = findViewById(R.id.discover_list_items);
        for (DiscoverWorkout workout : DiscoverWorkoutRepository.getWorkouts()) {
            list.addView(createDiscoverWorkoutListCard(workout));
        }
        findViewById(R.id.discover_list_empty).setVisibility(View.GONE);
    }

    private MaterialCardView createDiscoverWorkoutListCard(DiscoverWorkout workout) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(14);
        card.setLayoutParams(params);
        card.setRadius(dp(18));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.workout_card));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        ImageView image = new ImageView(this);
        image.setImageResource(workout.getImageResource());
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription(getString(workout.getTitleResource()));
        column.addView(image, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(178)));
        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setPadding(dp(15), dp(12), dp(15), dp(14));
        TextView name = new TextView(this);
        name.setText(workout.getTitleResource());
        name.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        name.setTextSize(18);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        text.addView(name);
        TextView detail = new TextView(this);
        detail.setText(workout.getDetailResource());
        detail.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        detail.setTextSize(14);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailParams.topMargin = dp(4);
        text.addView(detail, detailParams);
        TextView meta = new TextView(this);
        meta.setText(getString(R.string.discover_duration_exercises_format,
                workout.getDurationMinutes(), workout.getExerciseCount()));
        meta.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        meta.setTextSize(13);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        metaParams.topMargin = dp(6);
        text.addView(meta, metaParams);
        column.addView(text);
        card.addView(column);
        card.setOnClickListener(view -> showDiscoverWorkoutDetails(workout));
        return card;
    }

    private void showDiscoverWorkoutDetails(DiscoverWorkout workout) {
        cancelSessionTimer();
        if (currentPage != Page.SESSION) {
            discoverDetailOriginPage = currentPage;
        }
        activeDay = null;
        activeDiscoverWorkout = workout;
        activeExercises = workout.getExercises();
        planSession = false;
        currentPage = Page.DISCOVER_DETAIL;
        bottomNavigation.setVisibility(View.VISIBLE);
        inflatePage(R.layout.page_day_detail);
        bindCameraAccessButton(R.id.button_camera_access_workout);

        TextView category = findViewById(R.id.day_detail_week);
        category.setText(workout.getCategoryResource());
        TextView title = findViewById(R.id.day_detail_title);
        title.setText(workout.getTitleResource());
        TextView subtitle = findViewById(R.id.day_detail_subtitle);
        subtitle.setText(workout.getDetailResource());
        ImageView image = findViewById(R.id.day_detail_image);
        image.setImageResource(workout.getImageResource());
        image.setContentDescription(getString(workout.getTitleResource()));

        TextView section = findViewById(R.id.day_detail_section_title);
        section.setText(getString(R.string.discover_detail_steps_format,
                workout.getDurationMinutes(), workout.getExerciseCount()));
        LinearLayout steps = findViewById(R.id.day_exercise_steps);
        steps.setVisibility(View.VISIBLE);
        steps.removeAllViews();
        for (ExerciseStep exercise : activeExercises) {
            steps.addView(createExercisePreview(exercise));
        }
        findViewById(R.id.rest_day_message_card).setVisibility(View.GONE);
        MaterialButton start = findViewById(R.id.button_day_start);
        start.setText(isDiscoverWorkoutCompleted(workout.getId())
                ? R.string.repeat_workout
                : R.string.discover_start_workout);
        start.setOnClickListener(view -> startDiscoverSession(workout));
    }

    private void returnFromDiscoverDetail() {
        if (discoverDetailOriginPage == Page.DISCOVER_LIST) {
            if (discoverListCategoryResource == 0) {
                showDiscoverAllWorkouts();
            } else {
                showDiscoverCategory(discoverListCategoryResource);
            }
        } else if (discoverDetailOriginPage == Page.HISTORY_ALL) {
            showAllHistory(historyAllFilterMillis);
        } else if (discoverDetailOriginPage == Page.HISTORY) {
            showHistoryPage();
        } else if (discoverDetailOriginPage == Page.ME) {
            showMePage();
        } else {
            showDiscoverPage();
        }
    }

    private boolean isDiscoverWorkoutCompleted(int workoutId) {
        return (getCompletedDiscoverWorkoutMask() & (1 << (workoutId - 1))) != 0;
    }

    private int getCompletedDiscoverWorkoutMask() {
        int mask = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getInt(Constants.KEY_COMPLETED_DISCOVER_WORKOUTS, 0);
        return mask & ((1 << DiscoverWorkoutRepository.getWorkouts().size()) - 1);
    }

    private void showHistoryPage() {
        cancelSessionTimer();
        historyAllFilterMillis = null;
        currentPage = Page.HISTORY;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(R.id.nav_history).setChecked(true);
        inflatePage(R.layout.page_history);

        TextView previousMonth = findViewById(R.id.history_previous_month);
        TextView nextMonth = findViewById(R.id.history_next_month);
        previousMonth.setOnClickListener(view -> {
            historyMonth.add(Calendar.MONTH, -1);
            selectedHistoryDay = -1;
            showHistoryPage();
        });
        nextMonth.setOnClickListener(view -> {
            historyMonth.add(Calendar.MONTH, 1);
            selectedHistoryDay = -1;
            showHistoryPage();
        });
        Calendar currentMonth = Calendar.getInstance();
        boolean atOrBeyondCurrentMonth =
                historyMonth.get(Calendar.YEAR) > currentMonth.get(Calendar.YEAR)
                        || (historyMonth.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR)
                        && historyMonth.get(Calendar.MONTH) >= currentMonth.get(Calendar.MONTH));
        nextMonth.setEnabled(!atOrBeyondCurrentMonth);
        findViewById(R.id.history_tab_calendar).setOnClickListener(
                view -> selectHistoryMode(HistoryMode.CALENDAR));
        findViewById(R.id.history_tab_duration).setOnClickListener(
                view -> selectHistoryMode(HistoryMode.DURATION));
        findViewById(R.id.history_tab_calories).setOnClickListener(
                view -> selectHistoryMode(HistoryMode.CALORIES));
        findViewById(R.id.history_all_button).setOnClickListener(view -> showAllHistory(null));

        renderHistoryPage();
    }

    private void selectHistoryMode(HistoryMode mode) {
        historyMode = mode;
        showHistoryPage();
    }

    private void renderHistoryPage() {
        List<HistoryRecord> allRecords = getHistoryRecords();
        List<HistoryRecord> monthRecords = getHistoryRecordsForMonth(allRecords);
        List<HistoryRecord> visibleRecords = getVisibleMonthRecords(monthRecords);
        List<ExercisePreviewRecord> allPreviewRecords =
                ExercisePreviewHistoryRepository.getRecords(this);
        List<ExercisePreviewRecord> monthPreviewRecords =
                getExercisePreviewRecordsForMonth(allPreviewRecords);
        List<ExercisePreviewRecord> visiblePreviewRecords =
                getVisibleExercisePreviewRecords(monthPreviewRecords);
        List<CameraRecording> allCameraRecordings =
                CameraRecordingRepository.getRecordings(this);
        List<CameraRecording> monthCameraRecordings =
                getCameraRecordingsForMonth(allCameraRecordings);
        List<CameraRecording> visibleCameraRecordings =
                getVisibleCameraRecordings(monthCameraRecordings);
        TextView monthTitle = findViewById(R.id.history_month_title);
        monthTitle.setText(new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                .format(historyMonth.getTime()));

        View calendarCard = findViewById(R.id.history_calendar_card);
        View durationCard = findViewById(R.id.history_duration_card);
        View caloriesCard = findViewById(R.id.history_calories_card);
        calendarCard.setVisibility(historyMode == HistoryMode.CALENDAR ? View.VISIBLE : View.GONE);
        durationCard.setVisibility(historyMode == HistoryMode.DURATION ? View.VISIBLE : View.GONE);
        caloriesCard.setVisibility(historyMode == HistoryMode.CALORIES ? View.VISIBLE : View.GONE);
        setHistoryTabState(R.id.history_tab_calendar, historyMode == HistoryMode.CALENDAR);
        setHistoryTabState(R.id.history_tab_duration, historyMode == HistoryMode.DURATION);
        setHistoryTabState(R.id.history_tab_calories, historyMode == HistoryMode.CALORIES);

        LinearLayout calendar = findViewById(R.id.history_calendar_grid);
        calendar.removeAllViews();
        if (historyMode == HistoryMode.CALENDAR) {
            renderHistoryCalendar(
                    calendar, allRecords, allCameraRecordings, allPreviewRecords);
        } else if (historyMode == HistoryMode.DURATION) {
            int totalSeconds = getTotalDurationSeconds(monthRecords)
                    + getTotalPreviewDurationSeconds(monthPreviewRecords);
            TextView durationSummary = findViewById(R.id.history_duration_summary);
            durationSummary.setText(getString(
                    R.string.history_duration_summary_format,
                    monthRecords.size() + monthCameraRecordings.size()
                            + monthPreviewRecords.size(),
                    formatHistoryDuration(totalSeconds)));
        }

        String title = new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                .format(historyMonth.getTime());
        if (historyMode == HistoryMode.CALENDAR && selectedHistoryDay > 0) {
            Calendar selectedDate = (Calendar) historyMonth.clone();
            selectedDate.set(Calendar.DAY_OF_MONTH, selectedHistoryDay);
            title = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
                    .format(selectedDate.getTime());
        }
        TextView summaryTitle = findViewById(R.id.history_summary_title);
        summaryTitle.setText(title);
        TextView summary = findViewById(R.id.history_summary);
        summary.setText(getString(R.string.history_month_activity_count_format,
                visibleRecords.size() + visibleCameraRecordings.size()
                        + visiblePreviewRecords.size())
                + " · " + getString(R.string.history_month_duration_format,
                formatHistoryDuration(getTotalDurationSeconds(visibleRecords)
                        + getTotalPreviewDurationSeconds(visiblePreviewRecords))));

        boolean noVisibleRecords = visibleRecords.isEmpty()
                && visibleCameraRecordings.isEmpty() && visiblePreviewRecords.isEmpty();
        TextView empty = findViewById(R.id.history_empty_message);
        empty.setVisibility(noVisibleRecords ? View.VISIBLE : View.GONE);
        MaterialButton browse = findViewById(R.id.history_browse_button);
        browse.setVisibility(noVisibleRecords ? View.VISIBLE : View.GONE);
        browse.setOnClickListener(view -> bottomNavigation.setSelectedItemId(R.id.nav_discover));

        LinearLayout activities = findViewById(R.id.history_month_activities);
        activities.removeAllViews();
        for (HistoryRecord record : visibleRecords) {
            activities.addView(createHistoryCard(record));
        }

        LinearLayout previewRecordsView = findViewById(R.id.history_preview_records);
        previewRecordsView.removeAllViews();
        for (ExercisePreviewRecord record : visiblePreviewRecords) {
            previewRecordsView.addView(createExercisePreviewHistoryCard(record));
        }
        findViewById(R.id.history_preview_section_title).setVisibility(
                visiblePreviewRecords.isEmpty() ? View.GONE : View.VISIBLE);

        LinearLayout cameraRecordingsView = findViewById(R.id.history_camera_recordings);
        cameraRecordingsView.removeAllViews();
        for (CameraRecording recording : visibleCameraRecordings) {
            cameraRecordingsView.addView(createCameraRecordingCard(recording));
        }
        findViewById(R.id.history_camera_empty).setVisibility(
                visibleCameraRecordings.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setHistoryTabState(int tabId, boolean selected) {
        TextView tab = findViewById(tabId);
        tab.setTextColor(ContextCompat.getColor(this,
                selected ? R.color.fitness_green : R.color.home_text_secondary));
        tab.setTypeface(null, selected
                ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    private List<HistoryRecord> getHistoryRecords() {
        List<HistoryRecord> records = new ArrayList<>(WorkoutHistoryRepository.getRecords(this));
        Set<String> knownItems = new HashSet<>();
        for (HistoryRecord record : records) {
            knownItems.add(getHistoryItemKey(
                    record.isDiscoverWorkout(), record.getWorkoutId()));
        }

        android.content.SharedPreferences preferences =
                getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE);
        int completedPlanMask = getCompletedDayMask();
        for (WorkoutDay day : WorkoutPlanRepository.getProgram()) {
            String itemKey = getHistoryItemKey(false, day.getDayNumber());
            if (!isDayCompleted(completedPlanMask, day.getDayNumber())
                    || !knownItems.add(itemKey)) {
                continue;
            }
            records.add(new HistoryRecord(
                    false,
                    day.getDayNumber(),
                    preferences.getLong(Constants.KEY_PLAN_DAY_COMPLETED_AT_PREFIX
                            + day.getDayNumber(), 0L),
                    getPlannedDurationSeconds(day.getExercises())));
        }
        for (DiscoverWorkout workout : DiscoverWorkoutRepository.getWorkouts()) {
            String itemKey = getHistoryItemKey(true, workout.getId());
            if (!isDiscoverWorkoutCompleted(workout.getId()) || !knownItems.add(itemKey)) {
                continue;
            }
            records.add(new HistoryRecord(
                    true,
                    workout.getId(),
                    preferences.getLong(Constants.KEY_DISCOVER_COMPLETED_AT_PREFIX
                            + workout.getId(), 0L),
                    getPlannedDurationSeconds(workout.getExercises())));
        }
        Collections.sort(records, (first, second) ->
                Long.compare(second.getCompletedAt(), first.getCompletedAt()));
        return records;
    }

    private String getHistoryItemKey(boolean discoverWorkout, int workoutId) {
        return (discoverWorkout ? "discover:" : "plan:") + workoutId;
    }

    private List<HistoryRecord> getHistoryRecordsForMonth(List<HistoryRecord> records) {
        List<HistoryRecord> monthRecords = new ArrayList<>();
        for (HistoryRecord record : records) {
            if (isInHistoryMonth(record)) {
                monthRecords.add(record);
            }
        }
        return monthRecords;
    }

    private List<HistoryRecord> getVisibleMonthRecords(List<HistoryRecord> records) {
        if (historyMode != HistoryMode.CALENDAR || selectedHistoryDay < 1) {
            return records;
        }
        List<HistoryRecord> selectedDayRecords = new ArrayList<>();
        for (HistoryRecord record : records) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(record.getCompletedAt());
            if (date.get(Calendar.DAY_OF_MONTH) == selectedHistoryDay) {
                selectedDayRecords.add(record);
            }
        }
        return selectedDayRecords;
    }

    private List<ExercisePreviewRecord> getExercisePreviewRecordsForMonth(
            List<ExercisePreviewRecord> records) {
        List<ExercisePreviewRecord> monthRecords = new ArrayList<>();
        for (ExercisePreviewRecord record : records) {
            if (isInHistoryMonth(record)) {
                monthRecords.add(record);
            }
        }
        return monthRecords;
    }

    private List<ExercisePreviewRecord> getVisibleExercisePreviewRecords(
            List<ExercisePreviewRecord> records) {
        if (historyMode != HistoryMode.CALENDAR || selectedHistoryDay < 1) {
            return records;
        }
        List<ExercisePreviewRecord> selectedDayRecords = new ArrayList<>();
        for (ExercisePreviewRecord record : records) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(record.getCompletedAt());
            if (date.get(Calendar.DAY_OF_MONTH) == selectedHistoryDay) {
                selectedDayRecords.add(record);
            }
        }
        return selectedDayRecords;
    }

    private List<CameraRecording> getCameraRecordingsForMonth(
            List<CameraRecording> recordings) {
        List<CameraRecording> monthRecordings = new ArrayList<>();
        for (CameraRecording recording : recordings) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(recording.getCreatedAt());
            if (date.get(Calendar.YEAR) == historyMonth.get(Calendar.YEAR)
                    && date.get(Calendar.MONTH) == historyMonth.get(Calendar.MONTH)) {
                monthRecordings.add(recording);
            }
        }
        return monthRecordings;
    }

    private List<CameraRecording> getVisibleCameraRecordings(
            List<CameraRecording> recordings) {
        if (historyMode != HistoryMode.CALENDAR || selectedHistoryDay < 1) {
            return recordings;
        }
        List<CameraRecording> selectedDayRecordings = new ArrayList<>();
        for (CameraRecording recording : recordings) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(recording.getCreatedAt());
            if (date.get(Calendar.DAY_OF_MONTH) == selectedHistoryDay) {
                selectedDayRecordings.add(recording);
            }
        }
        return selectedDayRecordings;
    }

    private boolean isInHistoryMonth(HistoryRecord record) {
        if (record.getCompletedAt() <= 0L) {
            return false;
        }
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(record.getCompletedAt());
        return date.get(Calendar.YEAR) == historyMonth.get(Calendar.YEAR)
                && date.get(Calendar.MONTH) == historyMonth.get(Calendar.MONTH);
    }

    private boolean isInHistoryMonth(ExercisePreviewRecord record) {
        if (record.getCompletedAt() <= 0L) {
            return false;
        }
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(record.getCompletedAt());
        return date.get(Calendar.YEAR) == historyMonth.get(Calendar.YEAR)
                && date.get(Calendar.MONTH) == historyMonth.get(Calendar.MONTH);
    }

    private void renderHistoryCalendar(
            LinearLayout container,
            List<HistoryRecord> records,
            List<CameraRecording> cameraRecordings,
            List<ExercisePreviewRecord> previewRecords) {
        Calendar month = (Calendar) historyMonth.clone();
        month.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = month.getFirstDayOfWeek();
        int offset = (month.get(Calendar.DAY_OF_WEEK) - firstDayOfWeek + 7) % 7;
        int daysInMonth = month.getActualMaximum(Calendar.DAY_OF_MONTH);
        int cells = ((offset + daysInMonth + 6) / 7) * 7;
        String[] dayNames = new DateFormatSymbols(Locale.getDefault()).getShortWeekdays();

        LinearLayout weekdays = new LinearLayout(this);
        weekdays.setOrientation(LinearLayout.HORIZONTAL);
        for (int index = 0; index < 7; index++) {
            int dayOfWeek = ((firstDayOfWeek - 1 + index) % 7) + 1;
            TextView weekday = new TextView(this);
            weekday.setText(dayNames[dayOfWeek]);
            weekday.setGravity(Gravity.CENTER);
            weekday.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
            weekday.setTextSize(12);
            weekdays.addView(weekday, new LinearLayout.LayoutParams(
                    0, dp(34), 1f));
        }
        container.addView(weekdays);

        Set<Integer> activityDays = new HashSet<>();
        for (HistoryRecord record : records) {
            if (!isInHistoryMonth(record)) {
                continue;
            }
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(record.getCompletedAt());
            activityDays.add(date.get(Calendar.DAY_OF_MONTH));
        }
        for (CameraRecording recording : cameraRecordings) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(recording.getCreatedAt());
            if (date.get(Calendar.YEAR) == historyMonth.get(Calendar.YEAR)
                    && date.get(Calendar.MONTH) == historyMonth.get(Calendar.MONTH)) {
                activityDays.add(date.get(Calendar.DAY_OF_MONTH));
            }
        }
        for (ExercisePreviewRecord record : previewRecords) {
            if (!isInHistoryMonth(record)) {
                continue;
            }
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(record.getCompletedAt());
            activityDays.add(date.get(Calendar.DAY_OF_MONTH));
        }

        for (int rowStart = 0; rowStart < cells; rowStart += 7) {
            LinearLayout week = new LinearLayout(this);
            week.setOrientation(LinearLayout.HORIZONTAL);
            for (int column = 0; column < 7; column++) {
                int cell = rowStart + column;
                int day = cell - offset + 1;
                TextView dayCell = new TextView(this);
                dayCell.setGravity(Gravity.CENTER);
                dayCell.setTextSize(14);
                dayCell.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
                LinearLayout.LayoutParams dayParams = new LinearLayout.LayoutParams(
                        0, dp(48), 1f);
                if (day < 1 || day > daysInMonth) {
                    dayCell.setText("");
                } else {
                    boolean hasActivity = activityDays.contains(day);
                    dayCell.setText(hasActivity ? day + "\n•" : Integer.toString(day));
                    if (hasActivity) {
                        dayCell.setTextColor(ContextCompat.getColor(this, R.color.fitness_green));
                        dayCell.setTypeface(null, android.graphics.Typeface.BOLD);
                    }
                    if (day == selectedHistoryDay) {
                        GradientDrawable selected = new GradientDrawable();
                        selected.setShape(GradientDrawable.OVAL);
                        selected.setColor(ContextCompat.getColor(this, R.color.fitness_green));
                        dayCell.setBackground(selected);
                        dayCell.setTextColor(ContextCompat.getColor(this, R.color.white));
                    }
                    Calendar date = (Calendar) month.clone();
                    date.set(Calendar.DAY_OF_MONTH, day);
                    int dailyActivityCount = 0;
                    for (HistoryRecord record : records) {
                        if (record.getCompletedAt() <= 0L) {
                            continue;
                        }
                        Calendar recordDate = Calendar.getInstance();
                        recordDate.setTimeInMillis(record.getCompletedAt());
                        if (recordDate.get(Calendar.YEAR) == date.get(Calendar.YEAR)
                                && recordDate.get(Calendar.DAY_OF_YEAR)
                                == date.get(Calendar.DAY_OF_YEAR)) {
                            dailyActivityCount++;
                        }
                    }
                    for (CameraRecording recording : cameraRecordings) {
                        Calendar recordingDate = Calendar.getInstance();
                        recordingDate.setTimeInMillis(recording.getCreatedAt());
                        if (recordingDate.get(Calendar.YEAR) == date.get(Calendar.YEAR)
                                && recordingDate.get(Calendar.DAY_OF_YEAR)
                                == date.get(Calendar.DAY_OF_YEAR)) {
                            dailyActivityCount++;
                        }
                    }
                    for (ExercisePreviewRecord record : previewRecords) {
                        if (record.getCompletedAt() <= 0L) {
                            continue;
                        }
                        Calendar previewDate = Calendar.getInstance();
                        previewDate.setTimeInMillis(record.getCompletedAt());
                        if (previewDate.get(Calendar.YEAR) == date.get(Calendar.YEAR)
                                && previewDate.get(Calendar.DAY_OF_YEAR)
                                == date.get(Calendar.DAY_OF_YEAR)) {
                            dailyActivityCount++;
                        }
                    }
                    String dateLabel = DateFormat.getDateInstance(
                            DateFormat.MEDIUM, Locale.getDefault()).format(date.getTime());
                    dayCell.setContentDescription(getString(
                            R.string.history_day_activity_count_format,
                            dailyActivityCount, dateLabel));
                    dayCell.setClickable(true);
                    dayCell.setFocusable(true);
                    dayCell.setOnClickListener(view -> {
                        selectedHistoryDay = day;
                        showHistoryPage();
                    });
                }
                week.addView(dayCell, dayParams);
            }
            container.addView(week);
        }
    }

    private int getTotalDurationSeconds(List<HistoryRecord> records) {
        int seconds = 0;
        for (HistoryRecord record : records) {
            seconds += record.getDurationSeconds();
        }
        return seconds;
    }

    private int getTotalPreviewDurationSeconds(List<ExercisePreviewRecord> records) {
        int seconds = 0;
        for (ExercisePreviewRecord record : records) {
            seconds += record.getDurationSeconds();
        }
        return seconds;
    }

    private String formatHistoryDuration(int totalSeconds) {
        return getString(R.string.session_timer_format,
                totalSeconds / 60, totalSeconds % 60);
    }

    private void showAllHistory(Long dateFilterMillis) {
        cancelSessionTimer();
        historyAllFilterMillis = dateFilterMillis;
        currentPage = Page.HISTORY_ALL;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(R.id.nav_history).setChecked(true);
        inflatePage(R.layout.page_history_all);
        TextView title = findViewById(R.id.history_all_title);
        if (dateFilterMillis == null) {
            title.setText(R.string.history_all);
        } else {
            title.setText(DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
                    .format(new Date(dateFilterMillis)));
        }
        findViewById(R.id.history_all_back).setOnClickListener(view -> showHistoryPage());

        List<HistoryRecord> records = getHistoryRecords();
        List<ExercisePreviewRecord> previewRecords =
                ExercisePreviewHistoryRepository.getRecords(this);
        if (dateFilterMillis != null) {
            Calendar selected = Calendar.getInstance();
            selected.setTimeInMillis(dateFilterMillis);
            List<HistoryRecord> filtered = new ArrayList<>();
            for (HistoryRecord record : records) {
                Calendar recordDate = Calendar.getInstance();
                recordDate.setTimeInMillis(record.getCompletedAt());
                if (record.getCompletedAt() > 0L
                        && recordDate.get(Calendar.YEAR) == selected.get(Calendar.YEAR)
                        && recordDate.get(Calendar.DAY_OF_YEAR)
                        == selected.get(Calendar.DAY_OF_YEAR)) {
                    filtered.add(record);
                }
            }
            records = filtered;

            List<ExercisePreviewRecord> filteredPreviews = new ArrayList<>();
            for (ExercisePreviewRecord record : previewRecords) {
                Calendar recordDate = Calendar.getInstance();
                recordDate.setTimeInMillis(record.getCompletedAt());
                if (record.getCompletedAt() > 0L
                        && recordDate.get(Calendar.YEAR) == selected.get(Calendar.YEAR)
                        && recordDate.get(Calendar.DAY_OF_YEAR)
                        == selected.get(Calendar.DAY_OF_YEAR)) {
                    filteredPreviews.add(record);
                }
            }
            previewRecords = filteredPreviews;
        }

        List<CameraRecording> cameraRecordings =
                CameraRecordingRepository.getRecordings(this);
        if (dateFilterMillis != null) {
            Calendar selected = Calendar.getInstance();
            selected.setTimeInMillis(dateFilterMillis);
            List<CameraRecording> filtered = new ArrayList<>();
            for (CameraRecording recording : cameraRecordings) {
                Calendar recordingDate = Calendar.getInstance();
                recordingDate.setTimeInMillis(recording.getCreatedAt());
                if (recordingDate.get(Calendar.YEAR) == selected.get(Calendar.YEAR)
                        && recordingDate.get(Calendar.DAY_OF_YEAR)
                        == selected.get(Calendar.DAY_OF_YEAR)) {
                    filtered.add(recording);
                }
            }
            cameraRecordings = filtered;
        }

        TextView summary = findViewById(R.id.history_all_summary);
        summary.setText(getString(
                R.string.history_all_count_format,
                records.size() + cameraRecordings.size() + previewRecords.size()));
        TextView empty = findViewById(R.id.history_all_empty);
        empty.setVisibility(records.isEmpty() && cameraRecordings.isEmpty()
                && previewRecords.isEmpty()
                ? View.VISIBLE : View.GONE);
        LinearLayout list = findViewById(R.id.history_all_sessions);
        for (HistoryRecord record : records) {
            list.addView(createHistoryCard(record));
        }
        LinearLayout previewList = findViewById(R.id.history_all_preview_records);
        previewList.removeAllViews();
        for (ExercisePreviewRecord record : previewRecords) {
            previewList.addView(createExercisePreviewHistoryCard(record));
        }
        findViewById(R.id.history_all_preview_title).setVisibility(
                previewRecords.isEmpty() ? View.GONE : View.VISIBLE);
        LinearLayout cameraList = findViewById(R.id.history_all_camera_recordings);
        for (CameraRecording recording : cameraRecordings) {
            cameraList.addView(createCameraRecordingCard(recording));
        }
        findViewById(R.id.history_all_camera_title).setVisibility(
                cameraRecordings.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private String getHistoryRecordTitle(HistoryRecord record) {
        if (record.isDiscoverWorkout()) {
            return getString(DiscoverWorkoutRepository.getWorkout(
                    record.getWorkoutId()).getTitleResource());
        }
        return getString(R.string.plan_program_title);
    }

    private String getHistoryRecordSubtitle(HistoryRecord record) {
        String completedAt = record.getCompletedAt() > 0L
                ? DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT,
                Locale.getDefault()).format(new Date(record.getCompletedAt()))
                : getString(R.string.history_completed_legacy);
        if (record.isDiscoverWorkout()) {
            DiscoverWorkout workout = DiscoverWorkoutRepository.getWorkout(record.getWorkoutId());
            return getString(R.string.history_record_metrics_format,
                    getString(workout.getCategoryResource()),
                    completedAt + " · " + formatHistoryDuration(record.getDurationSeconds()),
                    workout.getExerciseCount());
        }

        WorkoutDay day = WorkoutPlanRepository.getDay(record.getWorkoutId());
        if (day.isRestDay()) {
            return getString(R.string.history_record_rest) + " · " + completedAt;
        }
        return getString(R.string.history_record_metrics_format,
                getString(R.string.history_day_line_format,
                        day.getDayNumber(), day.getWeekNumber()),
                completedAt + " · " + formatHistoryDuration(record.getDurationSeconds()),
                day.getExerciseCount());
    }

    private int getHistoryRecordImage(HistoryRecord record) {
        return record.isDiscoverWorkout()
                ? DiscoverWorkoutRepository.getWorkout(record.getWorkoutId()).getImageResource()
                : WorkoutPlanRepository.getDay(record.getWorkoutId()).getThumbnailResource();
    }

    private MaterialCardView createHistoryCard(HistoryRecord record) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(112));
        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(20));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.workout_card));
        card.setClickable(true);
        card.setFocusable(true);

        String titleText = getHistoryRecordTitle(record);
        String subtitleText = getHistoryRecordSubtitle(record);
        card.setContentDescription(titleText + ", " + subtitleText
                + ", " + getString(R.string.history_review_steps));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(10), dp(14), dp(10));
        ImageView image = new ImageView(this);
        image.setImageResource(getHistoryRecordImage(record));
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription(titleText);
        row.addView(image, new LinearLayout.LayoutParams(dp(88), dp(88)));

        LinearLayout details = new LinearLayout(this);
        details.setGravity(Gravity.CENTER_VERTICAL);
        details.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        detailsParams.setMarginStart(dp(13));
        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(16);
        title.setMaxLines(1);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        details.addView(title);
        TextView subtitle = new TextView(this);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        subtitle.setTextSize(11);
        subtitle.setMaxLines(2);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(4);
        details.addView(subtitle, subtitleParams);
        row.addView(details, detailsParams);
        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        arrow.setTextSize(24);
        row.addView(arrow);
        card.addView(row);
        card.setOnClickListener(view -> openHistoryRecord(record));
        return card;
    }

    private MaterialCardView createExercisePreviewHistoryCard(ExercisePreviewRecord record) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(10);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(16));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.workout_card));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(12), dp(14), dp(12));

        TextView name = new TextView(this);
        name.setText(record.getExerciseName());
        name.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        name.setTextSize(15);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(name);

        String completedAt = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
                .format(new Date(record.getCompletedAt()));
        TextView details = new TextView(this);
        details.setText(getString(
                R.string.history_preview_meta_format,
                completedAt,
                formatHistoryDuration(record.getDurationSeconds())));
        details.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        details.setTextSize(12);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailsParams.topMargin = dp(4);
        content.addView(details, detailsParams);

        card.setContentDescription(name.getText() + ", " + details.getText());
        card.addView(content);
        return card;
    }

    private MaterialCardView createCameraRecordingCard(CameraRecording recording) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(18));
        card.setCardElevation(0f);
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.workout_card_border));
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.workout_card));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(13), dp(12), dp(13), dp(12));

        LinearLayout details = new LinearLayout(this);
        details.setGravity(Gravity.CENTER_VERTICAL);
        details.setOrientation(LinearLayout.HORIZONTAL);
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_camera_access);
        icon.setColorFilter(ContextCompat.getColor(this, R.color.nutrition_purple));
        icon.setContentDescription(getString(R.string.camera_video_title));
        details.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsParams.setMarginStart(dp(12));
        TextView title = new TextView(this);
        title.setText(getString(
                R.string.history_camera_duration_format,
                formatHistoryDuration((int) (recording.getDurationMillis() / 1000L))));
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(15);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        labels.addView(title);

        TextView date = new TextView(this);
        date.setText(DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
                .format(new Date(recording.getCreatedAt())));
        date.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        date.setTextSize(12);
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dateParams.topMargin = dp(4);
        labels.addView(date, dateParams);
        details.addView(labels, labelsParams);
        content.addView(details);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = dp(8);

        MaterialButton play = new MaterialButton(this);
        play.setText(R.string.history_camera_play);
        play.setAllCaps(false);
        play.setIconResource(R.drawable.ic_video_play);
        play.setIconGravity(MaterialButton.ICON_GRAVITY_TEXT_START);
        play.setOnClickListener(view -> playCameraRecording(recording));
        actions.addView(play);

        MaterialButton delete = new MaterialButton(
                this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        delete.setText(R.string.history_camera_delete);
        delete.setAllCaps(false);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        deleteParams.setMarginStart(dp(8));
        actions.addView(delete, deleteParams);
        delete.setOnClickListener(view -> confirmDeleteCameraRecording(recording));

        content.addView(actions, actionsParams);
        card.addView(content);
        card.setContentDescription(getString(R.string.camera_video_title) + ", "
                + title.getText() + ", " + date.getText());
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(view -> playCameraRecording(recording));
        return card;
    }

    private void playCameraRecording(CameraRecording recording) {
        Intent intent = new Intent(this, CameraPlaybackActivity.class);
        intent.putExtra(Constants.EXTRA_CAMERA_RECORDING_ID, recording.getId());
        startActivity(intent);
    }

    private void confirmDeleteCameraRecording(CameraRecording recording) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.history_camera_delete_title)
                .setMessage(R.string.history_camera_delete_message)
                .setNegativeButton(R.string.camera_rationale_cancel, null)
                .setPositiveButton(R.string.history_camera_delete_confirm, (dialog, which) -> {
                    try {
                        CameraRecordingRepository.deleteRecording(this, recording);
                        Toast.makeText(
                                this, R.string.history_camera_deleted, Toast.LENGTH_SHORT)
                                .show();
                        if (currentPage == Page.HISTORY_ALL) {
                            showAllHistory(historyAllFilterMillis);
                        } else {
                            showHistoryPage();
                        }
                    } catch (IOException | IllegalStateException exception) {
                        Log.e(TAG, "Unable to delete camera recording from History.", exception);
                        Toast.makeText(
                                this, R.string.history_camera_delete_failed, Toast.LENGTH_LONG)
                                .show();
                    }
                })
                .show();
    }

    private void openHistoryRecord(HistoryRecord record) {
        if (record.isDiscoverWorkout()) {
            showDiscoverWorkoutDetails(
                    DiscoverWorkoutRepository.getWorkout(record.getWorkoutId()));
        } else {
            showDayDetails(record.getWorkoutId());
        }
    }

    private void showMePage() {
        cancelSessionTimer();
        currentPage = Page.ME;
        bottomNavigation.setVisibility(View.VISIBLE);
        bottomNavigation.getMenu().findItem(R.id.nav_me).setChecked(true);
        inflatePage(R.layout.page_me);
        setupNutritionCardImage();
        updateAccountEmailDisplay();
        updateProfileStatus();
        List<HistoryRecord> records = getHistoryRecords();
        int totalDurationSeconds = 0;
        for (HistoryRecord record : records) {
            totalDurationSeconds += record.getDurationSeconds();
        }
        ((TextView) findViewById(R.id.me_workout_count)).setText(
                Integer.toString(records.size()));
        int totalMinutes = totalDurationSeconds / 60;
        ((TextView) findViewById(R.id.me_calories_count)).setText(
                Integer.toString(totalMinutes * 5));
        ((TextView) findViewById(R.id.me_minutes_count)).setText(Integer.toString(totalMinutes));
        updateBodyMetricsDisplay();

        LinearLayout workouts = findViewById(R.id.me_workouts_container);
        for (DiscoverWorkout workout : DiscoverWorkoutRepository.getWorkouts()) {
            workouts.addView(createDiscoverWorkoutCard(workout));
        }
        findViewById(R.id.me_workouts_view_all).setOnClickListener(
                view -> bottomNavigation.setSelectedItemId(R.id.nav_discover));
        findViewById(R.id.me_settings_row).setOnClickListener(
                view -> showSettingsPage());
        findViewById(R.id.me_backup_row).setOnClickListener(
                view -> showBackupRestoreOptions());
        findViewById(R.id.me_music_row).setOnClickListener(
                view -> showMusicPage());
        findViewById(R.id.me_weight_edit_current).setOnClickListener(
                view -> showBodyWeightInputDialog(false));
        findViewById(R.id.me_weight_edit_goal).setOnClickListener(
                view -> showBodyWeightInputDialog(true));
        findViewById(R.id.me_bmi_edit_height).setOnClickListener(
                view -> showBodyHeightInputDialog());
        findViewById(R.id.me_nutrition_button).setOnClickListener(
                view -> showNutritionPage());

        bindCameraAccessButton(R.id.button_camera_settings);
    }

    private void showSettingsPage() {
        cancelSessionTimer();
        currentPage = Page.SETTINGS;
        bottomNavigation.setVisibility(View.GONE);
        bottomNavigation.getMenu().findItem(R.id.nav_me).setChecked(true);
        inflatePage(R.layout.page_settings);
        findViewById(R.id.settings_back).setOnClickListener(view -> showMePage());
        findViewById(R.id.settings_profile).setOnClickListener(view -> showAccountSettings());
        findViewById(R.id.settings_workout).setOnClickListener(view -> showWorkoutSettings());
        findViewById(R.id.settings_language).setOnClickListener(view -> showLanguageSettings());
        findViewById(R.id.settings_reminder).setOnClickListener(view -> showReminderSettings());
        findViewById(R.id.settings_share).setOnClickListener(view -> shareApp());
        findViewById(R.id.settings_rate).setOnClickListener(view -> openStoreListing());
        findViewById(R.id.settings_feedback).setOnClickListener(view -> sendFeedback());
        findViewById(R.id.settings_privacy).setOnClickListener(view -> showPrivacyInformation());
    }

    private void showMusicPage() {
        cancelSessionTimer();
        currentPage = Page.MUSIC;
        bottomNavigation.setVisibility(View.GONE);
        bottomNavigation.getMenu().findItem(R.id.nav_me).setChecked(true);
        inflatePage(R.layout.page_music);
        findViewById(R.id.music_back).setOnClickListener(view -> showMePage());
        findViewById(R.id.music_settings).setOnClickListener(view -> showMusicSettings());
        findViewById(R.id.music_import).setOnClickListener(view -> {
            releaseImportedMusicPlayer();
            renderMusicTracks();
            musicImportLauncher.launch(new String[]{"audio/*"});
        });
        renderMusicTracks();
    }

    private void renderMusicTracks() {
        LinearLayout tracksContainer = findViewById(R.id.music_tracks_container);
        TextView emptyMessage = findViewById(R.id.music_empty_message);
        tracksContainer.removeAllViews();

        List<MusicTrack> tracks;
        try {
            tracks = MusicLibraryRepository.getTracks(this);
        } catch (IllegalStateException exception) {
            Log.e(TAG, "Could not load imported music.", exception);
            emptyMessage.setText(R.string.music_load_failed);
            emptyMessage.setVisibility(View.VISIBLE);
            return;
        }

        emptyMessage.setText(R.string.music_empty);
        emptyMessage.setVisibility(tracks.isEmpty() ? View.VISIBLE : View.GONE);
        for (int index = 0; index < tracks.size(); index++) {
            MusicTrack track = tracks.get(index);
            tracksContainer.addView(createMusicTrackRow(track));
            if (index < tracks.size() - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(ContextCompat.getColor(
                        this, R.color.workout_card_border));
                tracksContainer.addView(divider, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            }
        }
    }

    private View createMusicTrackRow(MusicTrack track) {
        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(76)));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(getString(R.string.music_track_play_description, track.getTitle()));

        ImageView note = new ImageView(this);
        note.setImageResource(R.drawable.ic_music_note);
        note.setContentDescription(null);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(dp(28), dp(28));
        noteParams.setMarginEnd(dp(12));
        row.addView(note, noteParams);

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);

        TextView title = new TextView(this);
        title.setText(track.getTitle());
        title.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        title.setTextSize(16);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView(title);

        TextView duration = new TextView(this);
        duration.setText(MusicLibraryRepository.formatDuration(track.getDurationMillis()));
        duration.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
        duration.setTextSize(13);
        LinearLayout.LayoutParams durationParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        durationParams.topMargin = dp(3);
        labels.addView(duration, durationParams);
        row.addView(labels, labelsParams);

        ImageButton playButton = new ImageButton(this);
        playButton.setBackgroundResource(android.R.drawable.list_selector_background);
        playButton.setPadding(dp(10), dp(10), dp(10), dp(10));
        boolean playing = track.getUri().equals(activeImportedTrackUri) && importedMusicPlaying;
        playButton.setImageResource(
                playing ? R.drawable.ic_music_pause : R.drawable.ic_music_play);
        playButton.setContentDescription(getString(
                playing ? R.string.music_track_pause_description
                        : R.string.music_track_play_description,
                track.getTitle()));
        row.addView(playButton, new LinearLayout.LayoutParams(dp(44), dp(48)));
        playButton.setOnClickListener(view -> toggleImportedMusic(track));

        ImageButton moreButton = new ImageButton(this);
        moreButton.setImageResource(R.drawable.ic_music_more);
        moreButton.setBackgroundResource(android.R.drawable.list_selector_background);
        moreButton.setPadding(dp(10), dp(10), dp(10), dp(10));
        moreButton.setContentDescription(getString(R.string.music_track_options, track.getTitle()));
        row.addView(moreButton, new LinearLayout.LayoutParams(dp(44), dp(48)));
        moreButton.setOnClickListener(view -> showMusicTrackMenu(track, moreButton));
        row.setOnClickListener(view -> toggleImportedMusic(track));
        return row;
    }

    private void toggleImportedMusic(MusicTrack track) {
        if (track.getUri().equals(activeImportedTrackUri)) {
            if (importedMusicPlayer == null || !importedMusicPrepared) {
                return;
            }
            try {
                if (importedMusicPlayer.isPlaying()) {
                    importedMusicPlayer.pause();
                    importedMusicPlaying = false;
                } else {
                    importedMusicPlayer.start();
                    importedMusicPlaying = true;
                }
                renderMusicTracks();
            } catch (IllegalStateException exception) {
                Log.e(TAG, "Could not toggle imported music playback.", exception);
                releaseImportedMusicPlayer();
                Toast.makeText(this, R.string.music_play_failed, Toast.LENGTH_LONG).show();
                renderMusicTracks();
            }
            return;
        }

        releaseImportedMusicPlayer();
        try {
            MediaPlayer player = new MediaPlayer();
            importedMusicPlayer = player;
            activeImportedTrackUri = track.getUri();
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            int volumePercent = Math.max(0, Math.min(100, getExerciseMusicVolume()));
            float volume = volumePercent / 100f;
            player.setVolume(volume, volume);
            player.setDataSource(this, Uri.parse(track.getUri()));
            player.setOnPreparedListener(preparedPlayer -> {
                if (preparedPlayer != importedMusicPlayer) {
                    return;
                }
                importedMusicPrepared = true;
                try {
                    preparedPlayer.start();
                    importedMusicPlaying = true;
                    renderMusicTracks();
                } catch (IllegalStateException exception) {
                    Log.e(TAG, "Imported music could not start.", exception);
                    releaseImportedMusicPlayer();
                    Toast.makeText(this, R.string.music_play_failed, Toast.LENGTH_LONG).show();
                    renderMusicTracks();
                }
            });
            player.setOnCompletionListener(completedPlayer -> {
                if (completedPlayer == importedMusicPlayer) {
                    releaseImportedMusicPlayer();
                    renderMusicTracks();
                }
            });
            player.setOnErrorListener((failedPlayer, what, extra) -> {
                Log.e(TAG, "Imported music playback failed (what=" + what + ", extra=" + extra + ").");
                if (failedPlayer == importedMusicPlayer) {
                    releaseImportedMusicPlayer();
                    Toast.makeText(this, R.string.music_play_failed, Toast.LENGTH_LONG).show();
                    renderMusicTracks();
                }
                return true;
            });
            player.prepareAsync();
            renderMusicTracks();
        } catch (IOException | IllegalArgumentException | IllegalStateException
                 | SecurityException exception) {
            Log.e(TAG, "Could not open imported music.", exception);
            releaseImportedMusicPlayer();
            Toast.makeText(this, R.string.music_play_failed, Toast.LENGTH_LONG).show();
            renderMusicTracks();
        }
    }

    private void showMusicTrackMenu(MusicTrack track, View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, R.string.music_play);
        menu.getMenu().add(0, 2, 1, R.string.music_remove);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                toggleImportedMusic(track);
                return true;
            }
            if (item.getItemId() == 2) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.music_remove_title)
                        .setMessage(getString(R.string.music_remove_message, track.getTitle()))
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.music_remove, (dialog, which) ->
                                removeMusicTrack(track))
                        .show();
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void removeMusicTrack(MusicTrack track) {
        if (track.getUri().equals(activeImportedTrackUri)) {
            releaseImportedMusicPlayer();
        }
        try {
            if (!MusicLibraryRepository.removeTrack(this, track.getUri())) {
                Toast.makeText(this, R.string.music_remove_failed, Toast.LENGTH_LONG).show();
                return;
            }
            try {
                getContentResolver().releasePersistableUriPermission(
                        Uri.parse(track.getUri()), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException | IllegalArgumentException exception) {
                Log.w(TAG, "Persisted access to removed music could not be released.", exception);
            }
            renderMusicTracks();
            Toast.makeText(this, R.string.music_removed, Toast.LENGTH_SHORT).show();
        } catch (IllegalStateException exception) {
            Log.e(TAG, "Could not remove imported music.", exception);
            Toast.makeText(this, R.string.music_remove_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void importMusic(Uri uri) {
        try {
            getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException | IllegalArgumentException exception) {
            Log.e(TAG, "Could not keep access to the selected audio document.", exception);
            Toast.makeText(this, R.string.music_import_failed, Toast.LENGTH_LONG).show();
            return;
        }

        musicImportExecutor.execute(() -> {
            MusicTrack track;
            try {
                track = MusicLibraryRepository.readTrack(getApplicationContext(), uri);
            } catch (IOException | IllegalArgumentException | SecurityException exception) {
                Log.e(TAG, "Could not read the selected audio document.", exception);
                runOnUiThread(() ->
                        Toast.makeText(this, R.string.music_import_failed, Toast.LENGTH_LONG).show());
                return;
            }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || currentPage != Page.MUSIC) {
                    return;
                }
                try {
                    boolean added = MusicLibraryRepository.addTrack(this, track);
                    if (currentPage == Page.MUSIC) {
                        renderMusicTracks();
                    }
                    Toast.makeText(
                            this,
                            added ? R.string.music_imported : R.string.music_already_added,
                            Toast.LENGTH_SHORT)
                            .show();
                } catch (IllegalStateException exception) {
                    Log.e(TAG, "Could not save imported music.", exception);
                    Toast.makeText(this, R.string.music_import_failed, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void releaseImportedMusicPlayer() {
        MediaPlayer player = importedMusicPlayer;
        importedMusicPlayer = null;
        activeImportedTrackUri = null;
        importedMusicPrepared = false;
        importedMusicPlaying = false;
        if (player != null) {
            player.release();
        }
    }

    private void showWorkoutSettings() {
        String[] options = {
                getString(R.string.settings_workout_voice),
                getString(R.string.me_action_music)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.settings_workout_title)
                .setMessage(R.string.settings_workout_options)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showVoiceGuidanceSettings();
                    } else {
                        showMusicPage();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showVoiceGuidanceSettings() {
        SwitchMaterial voiceSwitch = new SwitchMaterial(this);
        voiceSwitch.setText(R.string.settings_workout_voice);
        voiceSwitch.setChecked(getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getBoolean(Constants.KEY_VOICE_GUIDANCE_ENABLED, true));
        int horizontalPadding = dp(24);
        voiceSwitch.setPadding(
                horizontalPadding, dp(12), horizontalPadding, dp(12));

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.settings_workout_title)
                .setView(voiceSwitch)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    voiceGuidanceEnabled = voiceSwitch.isChecked();
                    getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                            .edit()
                            .putBoolean(
                                    Constants.KEY_VOICE_GUIDANCE_ENABLED,
                                    voiceGuidanceEnabled)
                            .apply();
                    if (!voiceGuidanceEnabled) {
                        stopVoiceGuidance();
                    }
                    Toast.makeText(
                            this, R.string.settings_workout_voice_saved, Toast.LENGTH_SHORT)
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showLanguageSettings() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.settings_language_title)
                .setMessage(R.string.settings_language_only_english)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void showReminderSettings() {
        SharedPreferences preferences = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE);
        boolean enabled = preferences.getBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, false);
        int hour = preferences.getInt(Constants.KEY_DAILY_REMINDER_HOUR, 8);
        int minute = preferences.getInt(Constants.KEY_DAILY_REMINDER_MINUTE, 0);
        String message = enabled
                ? getString(R.string.settings_reminder_enabled_format,
                        formatReminderTime(hour, minute))
                : getString(R.string.settings_reminder_disabled);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.settings_reminder_title)
                .setMessage(message)
                .setPositiveButton(
                        enabled ? R.string.settings_reminder_change : R.string.settings_reminder_set,
                        (dialog, which) -> showReminderTimePicker(hour, minute))
                .setNegativeButton(android.R.string.cancel, null);
        if (enabled) {
            builder.setNeutralButton(
                    R.string.settings_reminder_turn_off,
                    (dialog, which) -> disableDailyReminder());
        }
        builder.show();
    }

    private void showReminderTimePicker(int hour, int minute) {
        new TimePickerDialog(
                this,
                (picker, selectedHour, selectedMinute) ->
                        requestPermissionAndScheduleReminder(selectedHour, selectedMinute),
                hour,
                minute,
                android.text.format.DateFormat.is24HourFormat(this))
                .show();
    }

    private String formatReminderTime(int hour, int minute) {
        Calendar time = Calendar.getInstance();
        time.set(Calendar.HOUR_OF_DAY, hour);
        time.set(Calendar.MINUTE, minute);
        return DateFormat.getTimeInstance(DateFormat.SHORT, Locale.getDefault())
                .format(time.getTime());
    }

    private void requestPermissionAndScheduleReminder(int hour, int minute) {
        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, true)
                .putInt(Constants.KEY_DAILY_REMINDER_HOUR, hour)
                .putInt(Constants.KEY_DAILY_REMINDER_MINUTE, minute)
                .apply();

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            return;
        }
        enableDailyReminder(hour, minute);
    }

    private void enableDailyReminder(int hour, int minute) {
        try {
            getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                    .edit()
                    .putBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, true)
                    .putInt(Constants.KEY_DAILY_REMINDER_HOUR, hour)
                    .putInt(Constants.KEY_DAILY_REMINDER_MINUTE, minute)
                    .apply();
            DailyReminderScheduler.schedule(this, hour, minute);
            Toast.makeText(this, R.string.settings_reminder_scheduled, Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException exception) {
            getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                    .edit()
                    .putBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, false)
                    .apply();
            Log.e(TAG, "Could not schedule daily workout reminder.", exception);
            Toast.makeText(this, R.string.settings_reminder_permission_needed, Toast.LENGTH_LONG)
                    .show();
        }
    }

    private void disableDailyReminder() {
        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, false)
                .apply();
        DailyReminderScheduler.cancel(this);
        Toast.makeText(this, R.string.settings_reminder_cancelled, Toast.LENGTH_SHORT).show();
    }

    private void shareApp() {
        Intent share = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.settings_share_message));
        try {
            startActivity(Intent.createChooser(share, getString(R.string.settings_share)));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.settings_share_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    private void openStoreListing() {
        Uri storeUri = Uri.parse("market://details?id=" + getPackageName());
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, storeUri));
        } catch (ActivityNotFoundException exception) {
            Uri webUri = Uri.parse(
                    "https://play.google.com/store/apps/details?id=" + getPackageName());
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            } catch (ActivityNotFoundException unavailable) {
                Log.w(TAG, "No app store or browser is available.", unavailable);
                Toast.makeText(this, R.string.settings_rate_unavailable, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void sendFeedback() {
        Intent feedback = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.settings_feedback_subject))
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.settings_feedback_body));
        try {
            startActivity(Intent.createChooser(
                    feedback, getString(R.string.settings_feedback)));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.settings_feedback_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    private void showPrivacyInformation() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.settings_privacy_title)
                .setMessage(R.string.settings_privacy_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void updateBodyMetricsDisplay() {
        float weight = BodyMetricsRepository.getWeightPounds(this);
        float goalWeight = BodyMetricsRepository.getGoalWeightPounds(this);
        float height = BodyMetricsRepository.getHeightCentimeters(this);
        TextView currentWeight = findViewById(R.id.me_weight_current);
        TextView goal = findViewById(R.id.me_weight_goal);
        WeightTrendView trend = findViewById(R.id.me_weight_trend);
        TextView bmiValue = findViewById(R.id.me_bmi_value);
        TextView bmiCategory = findViewById(R.id.me_bmi_category);
        BmiScaleView bmiScale = findViewById(R.id.me_bmi_scale);

        if (Float.isFinite(weight)) {
            currentWeight.setText(getString(R.string.me_weight_current_format, weight));
        } else {
            currentWeight.setText(R.string.me_weight_current_empty);
        }
        if (Float.isFinite(goalWeight)) {
            goal.setText(getString(R.string.me_weight_goal_format, goalWeight));
        } else {
            goal.setText(R.string.me_weight_goal_empty);
        }
        trend.setData(BodyMetricsRepository.getWeightRecords(this), goalWeight);

        float bmi = BodyMetricsRepository.calculateBmi(weight, height);
        bmiScale.setBmi(bmi);
        if (!Float.isFinite(bmi)) {
            bmiValue.setText(R.string.bmi_not_available);
            bmiCategory.setText(Float.isFinite(weight)
                    ? R.string.bmi_height_missing
                    : R.string.bmi_weight_missing);
            bmiCategory.setTextColor(ContextCompat.getColor(this, R.color.home_text_secondary));
            return;
        }

        bmiValue.setText(getString(R.string.bmi_value_format, bmi));
        int categoryResource = bmi < 18.5f ? R.string.bmi_category_underweight
                : bmi < 25f ? R.string.bmi_category_normal
                : bmi < 30f ? R.string.bmi_category_overweight
                : R.string.bmi_category_obesity;
        bmiCategory.setText(categoryResource);
        bmiCategory.setTextColor(ContextCompat.getColor(
                this, categoryResource == R.string.bmi_category_normal
                        ? R.color.fitness_green
                        : R.color.home_text_secondary));
    }

    private void showBodyWeightInputDialog(boolean goalWeight) {
        float savedValue = goalWeight
                ? BodyMetricsRepository.getGoalWeightPounds(this)
                : BodyMetricsRepository.getWeightPounds(this);
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint(R.string.body_weight_input_hint);
        if (Float.isFinite(savedValue)) {
            input.setText(String.format(Locale.US, "%.1f", savedValue));
            input.setSelection(input.length());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(goalWeight
                        ? R.string.body_weight_goal_input_title
                        : R.string.body_weight_input_title)
                .setView(input)
                .setPositiveButton(R.string.account_email_save, null)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    try {
                        float value = Float.parseFloat(
                                input.getText().toString().trim().replace(',', '.'));
                        if (goalWeight) {
                            BodyMetricsRepository.saveGoalWeightPounds(this, value);
                        } else {
                            BodyMetricsRepository.saveWeightPounds(this, value);
                        }
                        updateBodyMetricsDisplay();
                        Toast.makeText(this, R.string.body_metrics_saved, Toast.LENGTH_SHORT)
                                .show();
                        dialog.dismiss();
                    } catch (IllegalArgumentException exception) {
                        input.setError(getString(R.string.body_weight_invalid));
                    }
                }));
        dialog.show();
    }

    private void showBodyHeightInputDialog() {
        float savedHeight = BodyMetricsRepository.getHeightCentimeters(this);
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint(R.string.bmi_height_input_hint);
        if (Float.isFinite(savedHeight)) {
            input.setText(String.format(Locale.US, "%.1f", savedHeight));
            input.setSelection(input.length());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.bmi_height_input_title)
                .setView(input)
                .setPositiveButton(R.string.account_email_save, null)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    try {
                        float value = Float.parseFloat(
                                input.getText().toString().trim().replace(',', '.'));
                        BodyMetricsRepository.saveHeightCentimeters(this, value);
                        updateBodyMetricsDisplay();
                        Toast.makeText(this, R.string.body_metrics_saved, Toast.LENGTH_SHORT)
                                .show();
                        dialog.dismiss();
                    } catch (IllegalArgumentException exception) {
                        input.setError(getString(R.string.bmi_height_invalid));
                    }
                }));
        dialog.show();
    }

    private void showMusicSettings() {
        releaseImportedMusicPlayer();
        int savedVolume = getExerciseMusicVolume();
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(8), dp(24), dp(8));

        TextView volumeLabel = new TextView(this);
        volumeLabel.setText(getString(R.string.me_music_volume_format, savedVolume));
        volumeLabel.setTextColor(ContextCompat.getColor(this, R.color.home_text_primary));
        content.addView(volumeLabel);

        SeekBar volume = new SeekBar(this);
        volume.setMax(100);
        volume.setProgress(savedVolume);
        volume.setContentDescription(getString(R.string.exercise_animation_music_label));
        content.addView(volume, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        MaterialButton preview = new MaterialButton(this);
        preview.setText(R.string.me_music_play);
        preview.setAllCaps(false);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        previewParams.topMargin = dp(8);
        content.addView(preview, previewParams);

        ExerciseMusicPlayer[] player = {null};
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.me_music_title)
                .setMessage(R.string.me_music_message)
                .setView(content)
                .setNegativeButton(android.R.string.ok, null)
                .create();
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                volumeLabel.setText(getString(R.string.me_music_volume_format, progress));
                getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                        .edit()
                        .putInt(Constants.KEY_EXERCISE_MUSIC_VOLUME, progress)
                        .apply();
                if (player[0] != null) {
                    try {
                        player[0].setVolume(progress);
                    } catch (RuntimeException exception) {
                        handleExerciseMusicError(player, exception);
                        preview.setText(R.string.me_music_play);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        preview.setOnClickListener(view -> {
            if (player[0] != null) {
                player[0].pause();
                player[0].release();
                player[0] = null;
                preview.setText(R.string.me_music_play);
                return;
            }
            try {
                player[0] = new ExerciseMusicPlayer();
                player[0].setVolume(volume.getProgress());
                player[0].start();
                preview.setText(R.string.me_music_stop);
            } catch (RuntimeException exception) {
                handleExerciseMusicError(player, exception);
                preview.setText(R.string.me_music_play);
            }
        });
        dialog.setOnDismissListener(ignored -> {
            if (player[0] != null) {
                player[0].release();
                player[0] = null;
            }
            if (currentPage == Page.MUSIC) {
                renderMusicTracks();
            }
        });
        dialog.show();
    }

    private int getExerciseMusicVolume() {
        return getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getInt(Constants.KEY_EXERCISE_MUSIC_VOLUME, DEFAULT_EXERCISE_MUSIC_VOLUME);
    }

    private void registerBackupLaunchers() {
        backupExportLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("application/json"),
                uri -> {
                    if (uri != null) {
                        writeBackupFile(uri);
                    }
                });
        backupImportLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        confirmBackupRestore(uri);
                    }
                });
        musicImportLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        importMusic(uri);
                    }
                });
        exerciseVideoImportLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                this::handleExerciseVideoSelected);
        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        SharedPreferences preferences = getSharedPreferences(
                                Constants.PREF_NAME, MODE_PRIVATE);
                        enableDailyReminder(
                                preferences.getInt(Constants.KEY_DAILY_REMINDER_HOUR, 8),
                                preferences.getInt(Constants.KEY_DAILY_REMINDER_MINUTE, 0));
                    } else {
                        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                                .edit()
                                .putBoolean(Constants.KEY_DAILY_REMINDER_ENABLED, false)
                                .apply();
                        DailyReminderScheduler.cancel(this);
                        Toast.makeText(
                                this,
                                R.string.settings_reminder_permission_needed,
                                Toast.LENGTH_LONG)
                                .show();
                    }
                });
    }

    private void showBackupRestoreOptions() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(R.layout.dialog_backup_restore);
        dialog.findViewById(R.id.backup_sheet_close).setOnClickListener(
                view -> dialog.dismiss());
        dialog.findViewById(R.id.backup_sheet_create).setOnClickListener(view -> {
            dialog.dismiss();
            backupExportLauncher.launch(getString(R.string.backup_file_name));
        });
        dialog.findViewById(R.id.backup_sheet_restore).setOnClickListener(view -> {
            dialog.dismiss();
            backupImportLauncher.launch(new String[]{"application/json"});
        });
        dialog.show();
    }

    private void writeBackupFile(Uri uri) {
        try (OutputStream output = getContentResolver().openOutputStream(uri, "wt")) {
            if (output == null) {
                throw new IOException("Could not open the selected backup destination.");
            }
            output.write(createBackupJson().toString(2).getBytes(StandardCharsets.UTF_8));
            output.flush();
            Toast.makeText(this, R.string.backup_exported, Toast.LENGTH_SHORT).show();
        } catch (IOException | JSONException | SecurityException exception) {
            Log.e(TAG, "Could not write app backup.", exception);
            Toast.makeText(this, R.string.backup_failed, Toast.LENGTH_LONG).show();
        }
    }

    private JSONObject createBackupJson() throws JSONException {
        JSONObject backup = new JSONObject();
        backup.put("format_version", 1);
        backup.put("created_at", System.currentTimeMillis());
        backup.put("preferences", encodePreferences(getSharedPreferences(
                Constants.PREF_NAME, MODE_PRIVATE).getAll()));
        return backup;
    }

    private JSONObject encodePreferences(Map<String, ?> preferences) throws JSONException {
        JSONObject encoded = new JSONObject();
        for (Map.Entry<String, ?> preference : preferences.entrySet()) {
            String key = preference.getKey();
            Object value = preference.getValue();
            if (isBackupExcludedKey(key) || value == null) {
                continue;
            }

            JSONObject item = new JSONObject();
            if (value instanceof String) {
                item.put("type", "string");
                item.put("value", value);
            } else if (value instanceof Boolean) {
                item.put("type", "boolean");
                item.put("value", value);
            } else if (value instanceof Integer) {
                item.put("type", "int");
                item.put("value", value);
            } else if (value instanceof Long) {
                item.put("type", "long");
                item.put("value", value.toString());
            } else if (value instanceof Float) {
                item.put("type", "float");
                item.put("value", value.toString());
            } else if (value instanceof Set<?>) {
                JSONArray values = new JSONArray();
                boolean validSet = true;
                for (Object member : (Set<?>) value) {
                    if (!(member instanceof String)) {
                        validSet = false;
                        break;
                    }
                    values.put(member);
                }
                if (!validSet) {
                    Log.w(TAG, "Skipping unsupported preference set: " + key);
                    continue;
                }
                item.put("type", "string_set");
                item.put("value", values);
            } else {
                Log.w(TAG, "Skipping unsupported preference value: " + key);
                continue;
            }
            encoded.put(key, item);
        }
        return encoded;
    }

    private void confirmBackupRestore(Uri uri) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.backup_restore_confirm_title)
                .setMessage(R.string.backup_restore_confirm_message)
                .setPositiveButton(R.string.backup_restore,
                        (dialog, which) -> restoreBackupFile(uri))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void restoreBackupFile(Uri uri) {
        try (InputStream input = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            if (input == null) {
                throw new IOException("Could not open the selected backup file.");
            }
            byte[] buffer = new byte[8192];
            int totalBytes = 0;
            int count;
            while ((count = input.read(buffer)) != -1) {
                totalBytes += count;
                if (totalBytes > MAX_BACKUP_BYTES) {
                    throw new IOException("Backup file is too large.");
                }
                bytes.write(buffer, 0, count);
            }
            JSONObject backup = new JSONObject(
                    new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            applyBackupJson(backup);
            Toast.makeText(this, R.string.backup_restored, Toast.LENGTH_SHORT).show();
            showMePage();
        } catch (JSONException | IllegalArgumentException exception) {
            Log.e(TAG, "Selected file is not a supported app backup.", exception);
            Toast.makeText(this, R.string.backup_invalid_file, Toast.LENGTH_LONG).show();
        } catch (IOException | SecurityException exception) {
            Log.e(TAG, "Could not restore app backup.", exception);
            Toast.makeText(this, R.string.backup_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void applyBackupJson(JSONObject backup) throws JSONException {
        if (backup.getInt("format_version") != 1) {
            throw new JSONException("Unsupported backup version.");
        }
        JSONObject encoded = backup.getJSONObject("preferences");
        Map<String, Object> values = new HashMap<>();
        java.util.Iterator<String> keys = encoded.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (isBackupExcludedKey(key)) {
                continue;
            }
            JSONObject item = encoded.getJSONObject(key);
            String expectedType = getBackupPreferenceType(key);
            if (expectedType == null) {
                Log.w(TAG, "Ignoring unknown preference in app backup: " + key);
                continue;
            }
            if (!expectedType.equals(item.optString("type"))) {
                throw new JSONException("Preference type does not match the app schema.");
            }
            values.put(key, decodePreference(item));
        }

        SharedPreferences.Editor editor = getSharedPreferences(
                Constants.PREF_NAME, MODE_PRIVATE).edit();
        for (Map.Entry<String, Object> value : values.entrySet()) {
            Object decoded = value.getValue();
            if (decoded instanceof String) {
                editor.putString(value.getKey(), (String) decoded);
            } else if (decoded instanceof Boolean) {
                editor.putBoolean(value.getKey(), (Boolean) decoded);
            } else if (decoded instanceof Integer) {
                editor.putInt(value.getKey(), (Integer) decoded);
            } else if (decoded instanceof Long) {
                editor.putLong(value.getKey(), (Long) decoded);
            } else if (decoded instanceof Float) {
                editor.putFloat(value.getKey(), (Float) decoded);
            } else if (decoded instanceof Set<?>) {
                @SuppressWarnings("unchecked")
                Set<String> stringSet = (Set<String>) decoded;
                editor.putStringSet(value.getKey(), stringSet);
            }
        }
        editor.apply();
    }

    private Object decodePreference(JSONObject item) throws JSONException {
        String type = item.getString("type");
        Object value = item.get("value");
        switch (type) {
            case "string":
                if (value instanceof String) {
                    return value;
                }
                break;
            case "boolean":
                if (value instanceof Boolean) {
                    return value;
                }
                break;
            case "int":
                if (value instanceof Number) {
                    double number = ((Number) value).doubleValue();
                    if (Double.isFinite(number)
                            && number == Math.rint(number)
                            && number >= Integer.MIN_VALUE
                            && number <= Integer.MAX_VALUE) {
                        return (int) number;
                    }
                }
                break;
            case "long":
                if (value instanceof String) {
                    try {
                        return Long.parseLong((String) value);
                    } catch (NumberFormatException exception) {
                        throw new JSONException("Invalid long preference value.");
                    }
                }
                break;
            case "float":
                if (value instanceof String) {
                    try {
                        float number = Float.parseFloat((String) value);
                        if (Float.isFinite(number)) {
                            return number;
                        }
                    } catch (NumberFormatException exception) {
                        throw new JSONException("Invalid float preference value.");
                    }
                }
                break;
            case "string_set":
                if (value instanceof JSONArray) {
                    Set<String> members = new HashSet<>();
                    JSONArray array = (JSONArray) value;
                    for (int index = 0; index < array.length(); index++) {
                        Object member = array.get(index);
                        if (!(member instanceof String)) {
                            throw new JSONException("Invalid string set value.");
                        }
                        members.add((String) member);
                    }
                    return members;
                }
                break;
            default:
                throw new JSONException("Unsupported preference type.");
        }
        throw new JSONException("Invalid preference value.");
    }

    private boolean isBackupExcludedKey(String key) {
        return Constants.KEY_USER_SESSION.equals(key)
                || Constants.KEY_IS_LOGGED_IN.equals(key)
                || Constants.KEY_CAMERA_RECORDINGS.equals(key)
                || Constants.KEY_IMPORTED_MUSIC_TRACKS.equals(key);
    }

    private String getBackupPreferenceType(String key) {
        if (Constants.KEY_ACCOUNT_EMAIL.equals(key)
                || Constants.KEY_SELECTED_WORKOUT_TYPE.equals(key)
                || Constants.KEY_MODEL_DELEGATE.equals(key)) {
            return "string";
        }
        if (Constants.KEY_CAMERA_PERMISSION_REQUESTED.equals(key)
                || Constants.KEY_VOICE_GUIDANCE_ENABLED.equals(key)
                || Constants.KEY_DAILY_REMINDER_ENABLED.equals(key)) {
            return "boolean";
        }
        if (Constants.KEY_COMPLETED_PLAN_DAYS.equals(key)
                || Constants.KEY_COMPLETED_DISCOVER_WORKOUTS.equals(key)
                || Constants.KEY_LAST_DISCOVER_WORKOUT.equals(key)
                || Constants.KEY_EXERCISE_MUSIC_VOLUME.equals(key)
                || Constants.KEY_DAILY_REMINDER_HOUR.equals(key)
                || Constants.KEY_DAILY_REMINDER_MINUTE.equals(key)) {
            return "int";
        }
        if (Constants.KEY_EXERCISE_PREVIEW_RECORD_COUNT.equals(key)
                || Constants.KEY_WORKOUT_HISTORY_RECORD_COUNT.equals(key)
                || Constants.KEY_BODY_WEIGHT_RECORD_COUNT.equals(key)) {
            return "long";
        }
        if (Constants.KEY_BODY_WEIGHT_LB.equals(key)
                || Constants.KEY_BODY_GOAL_WEIGHT_LB.equals(key)
                || Constants.KEY_BODY_HEIGHT_CM.equals(key)) {
            return "float";
        }
        if (hasNumericSuffix(key, Constants.KEY_PLAN_DAY_COMPLETED_AT_PREFIX)
                || hasNumericSuffix(key, Constants.KEY_DISCOVER_COMPLETED_AT_PREFIX)) {
            return "long";
        }

        String field = getRecordField(key, Constants.KEY_WORKOUT_HISTORY_RECORD_PREFIX);
        if ("discover".equals(field)) {
            return "boolean";
        }
        if ("workout_id".equals(field) || "duration_seconds".equals(field)) {
            return "int";
        }
        if ("completed_at".equals(field)) {
            return "long";
        }

        field = getRecordField(key, Constants.KEY_EXERCISE_PREVIEW_RECORD_PREFIX);
        if ("name".equals(field)) {
            return "string";
        }
        if ("duration_seconds".equals(field)) {
            return "int";
        }
        if ("completed_at".equals(field)) {
            return "long";
        }

        field = getRecordField(key, Constants.KEY_BODY_WEIGHT_RECORD_PREFIX);
        if ("weight".equals(field)) {
            return "float";
        }
        if ("recorded_at".equals(field)) {
            return "long";
        }
        return null;
    }

    private boolean hasNumericSuffix(String key, String prefix) {
        if (!key.startsWith(prefix)) {
            return false;
        }
        String suffix = key.substring(prefix.length());
        if (suffix.isEmpty()) {
            return false;
        }
        for (int index = 0; index < suffix.length(); index++) {
            if (!Character.isDigit(suffix.charAt(index))) {
                return false;
            }
        }
        return true;
    }

    private String getRecordField(String key, String prefix) {
        if (!key.startsWith(prefix)) {
            return null;
        }
        String suffix = key.substring(prefix.length());
        int separator = suffix.indexOf('_');
        if (separator <= 0) {
            return null;
        }
        for (int index = 0; index < separator; index++) {
            if (!Character.isDigit(suffix.charAt(index))) {
                return null;
            }
        }
        return suffix.substring(separator + 1);
    }

    private void showAccountSettings() {
        String savedEmail = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getString(Constants.KEY_ACCOUNT_EMAIL, "");
        EditText emailInput = new EditText(this);
        emailInput.setSingleLine(true);
        emailInput.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailInput.setHint(R.string.account_email_hint);
        emailInput.setText(savedEmail);
        emailInput.setSelection(emailInput.length());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.account_settings_title)
                .setMessage(R.string.account_settings_local_only)
                .setView(emailInput)
                .setPositiveButton(R.string.account_email_save, null)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.account_email_remove, null)
                .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view ->
                    saveAccountEmail(emailInput.getText().toString(), emailInput, dialog));
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setEnabled(!savedEmail.isEmpty());
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view ->
                    saveAccountEmail("", emailInput, dialog));
        });
        dialog.show();
    }

    private void saveAccountEmail(String email, EditText emailInput, AlertDialog dialog) {
        String normalizedEmail = email.trim();
        if (!normalizedEmail.isEmpty()
                && !Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            emailInput.setError(getString(R.string.account_email_invalid));
            return;
        }

        if (normalizedEmail.isEmpty()) {
            getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                    .edit()
                    .remove(Constants.KEY_ACCOUNT_EMAIL)
                    .apply();
            Toast.makeText(this, R.string.account_email_removed, Toast.LENGTH_SHORT).show();
        } else {
            getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                    .edit()
                    .putString(Constants.KEY_ACCOUNT_EMAIL, normalizedEmail)
                    .apply();
            Toast.makeText(this, R.string.account_email_saved, Toast.LENGTH_SHORT).show();
        }
        updateAccountEmailDisplay();
        dialog.dismiss();
    }

    private void updateAccountEmailDisplay() {
        TextView email = findViewById(R.id.me_account_email);
        if (email == null) {
            return;
        }
        String savedEmail = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getString(Constants.KEY_ACCOUNT_EMAIL, "");
        email.setText(savedEmail.isEmpty() ? getString(R.string.me_email_not_set) : savedEmail);
    }

    private void setupNutritionCardImage() {
        ImageView image = findViewById(R.id.me_nutrition_image);
        image.addOnLayoutChangeListener((view, left, top, right, bottom,
                                         oldLeft, oldTop, oldRight, oldBottom) -> {
            int width = right - left;
            int height = bottom - top;
            if (width <= 0 || height <= 0) {
                return;
            }

            float photoLeft = 4f;
            float photoTop = 22f;
            float photoWidth = 503f;
            float photoHeight = 293f;
            float scale = Math.max(width / photoWidth, height / photoHeight);
            float translateX = (width - photoWidth * scale) / 2f - photoLeft * scale;
            float translateY = (height - photoHeight * scale) / 2f - photoTop * scale;

            Matrix matrix = new Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate(translateX, translateY);
            image.setImageMatrix(matrix);
        });
    }

    private void updateProfileStatus() {
        TextView currentPlan = findViewById(R.id.profile_selected_workout);
        TextView cameraStatus = findViewById(R.id.profile_camera_status);
        if (currentPlan == null || cameraStatus == null) {
            return;
        }
        currentPlan.setText(getString(
                R.string.profile_plan_format, getString(R.string.plan_program_title)));
        cameraStatus.setText(PermissionUtils.hasCameraAndAudioPermissions(this)
                ? R.string.profile_camera_granted
                : R.string.profile_camera_not_granted);
    }

    private void requestCameraPermissionWithRationale() {
        if (PermissionUtils.hasCameraAndAudioPermissions(this)) {
            pendingCameraPreview = false;
            launchCameraPreview();
            return;
        }
        if (PermissionUtils.shouldShowCameraRationale(this)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.camera_rationale_title)
                    .setMessage(R.string.camera_rationale_message)
                    .setNegativeButton(R.string.camera_rationale_cancel,
                            (dialog, which) -> cancelPendingCameraPreview())
                    .setPositiveButton(R.string.camera_rationale_continue,
                            (dialog, which) -> requestCameraPermission())
                    .setOnCancelListener(dialog -> cancelPendingCameraPreview())
                    .show();
        } else if (getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getBoolean(Constants.KEY_CAMERA_PERMISSION_REQUESTED, false)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.camera_permission_settings_title)
                    .setMessage(R.string.camera_permission_settings_message)
                    .setNegativeButton(R.string.camera_rationale_cancel,
                            (dialog, which) -> cancelPendingCameraPreview())
                    .setPositiveButton(R.string.camera_permission_open_settings,
                            (dialog, which) -> openCameraPermissionSettings())
                    .setOnCancelListener(dialog -> cancelPendingCameraPreview())
                    .show();
        } else {
            requestCameraPermission();
        }
    }

    private void requestCameraPermission() {
        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.KEY_CAMERA_PERMISSION_REQUESTED, true)
                .apply();
        PermissionUtils.requestCameraAndAudioPermissions(
                this, Constants.CAMERA_PERMISSION_REQUEST_CODE);
    }

    private void checkCameraAccess() {
        pendingCameraPreview = true;
        if (currentPage == Page.SESSION && timerRunning) {
            resumeSessionAfterCamera = true;
            pauseSessionTimer();
        }
        requestCameraPermissionWithRationale();
    }

    private void cancelPendingCameraPreview() {
        pendingCameraPreview = false;
        resumeWorkoutAfterCameraIfNeeded();
    }

    private void resumeWorkoutAfterCameraIfNeeded() {
        if (resumeSessionAfterCamera && currentPage == Page.SESSION) {
            resumeSessionAfterCamera = false;
            startSessionTimer();
        }
    }

    private void bindCameraAccessButton(int buttonId) {
        View cameraButton = findViewById(buttonId);
        if (cameraButton != null) {
            cameraButton.setOnClickListener(view -> checkCameraAccess());
        }
    }

    private void openCameraPermissionSettings() {
        cameraSettingsLaunched = true;
        Intent settingsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        settingsIntent.setData(Uri.fromParts("package", getPackageName(), null));
        startActivity(settingsIntent);
    }

    private void launchCameraPreview() {
        if (!PermissionUtils.hasCameraAndAudioPermissions(this)) {
            pendingCameraPreview = true;
            requestCameraPermissionWithRationale();
            return;
        }
        if (currentPage == Page.SESSION && timerRunning) {
            resumeSessionAfterCamera = true;
            pauseSessionTimer();
        }
        cameraActivityLaunched = true;
        startActivity(new Intent(this, CameraPreviewActivity.class));
    }

    private void markDayCompleted(int dayNumber) {
        int mask = getCompletedDayMask();
        mask |= (1 << (dayNumber - 1));
        long completedAt = System.currentTimeMillis();
        WorkoutDay day = WorkoutPlanRepository.getDay(dayNumber);
        getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .edit()
                .putInt(Constants.KEY_COMPLETED_PLAN_DAYS, mask)
                .putLong(Constants.KEY_PLAN_DAY_COMPLETED_AT_PREFIX + dayNumber, completedAt)
                .apply();
        WorkoutHistoryRepository.recordCompletion(
                this, false, dayNumber, completedAt, getPlannedDurationSeconds(day.getExercises()));
    }

    private int getPlannedDurationSeconds(List<ExerciseStep> exercises) {
        int durationSeconds = 0;
        for (int index = 0; index < exercises.size(); index++) {
            ExerciseStep exercise = exercises.get(index);
            durationSeconds += exercise.getDurationSeconds();
            if (index < exercises.size() - 1) {
                durationSeconds += exercise.getRestSeconds();
            }
        }
        return durationSeconds;
    }

    private int getCompletedDayMask() {
        int mask = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getInt(Constants.KEY_COMPLETED_PLAN_DAYS, 0);
        return mask & ((1 << WorkoutPlanRepository.getProgram().size()) - 1);
    }

    private boolean isDayCompleted(int dayNumber) {
        return isDayCompleted(getCompletedDayMask(), dayNumber);
    }

    private boolean isDayCompleted(int mask, int dayNumber) {
        return (mask & (1 << (dayNumber - 1))) != 0;
    }

    private void inflatePage(int layoutResource) {
        if (currentPage != Page.MUSIC) {
            releaseImportedMusicPlayer();
        }
        FrameLayout container = findViewById(R.id.page_container);
        container.removeAllViews();
        View page = LayoutInflater.from(this).inflate(layoutResource, container, false);
        container.addView(page);
    }

    private void cancelSessionTimer() {
        if (sessionTimer != null) {
            sessionTimer.cancel();
            sessionTimer = null;
        }
        VideoView videoView = findViewById(R.id.session_exercise_video);
        if (videoView != null) {
            videoView.stopPlayback();
        }
        activeSessionVideoUri = null;
        timerRunning = false;
        stopVoiceGuidance();
        stopExerciseMotion();
        releaseSessionMusic();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (cameraSettingsLaunched) {
            cameraSettingsLaunched = false;
            if (pendingCameraPreview && PermissionUtils.hasCameraAndAudioPermissions(this)) {
                pendingCameraPreview = false;
                launchCameraPreview();
                return;
            } else if (pendingCameraPreview) {
                pendingCameraPreview = false;
                Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_LONG).show();
                resumeWorkoutAfterCameraIfNeeded();
            }
        }
        if (cameraActivityLaunched) {
            cameraActivityLaunched = false;
            if (resumeSessionAfterCamera && currentPage == Page.SESSION) {
                resumeSessionAfterCamera = false;
                startSessionTimer();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(
                "pending_exercise_video_name_resource",
                pendingExerciseVideoNameResource);
    }

    @Override
    protected void onDestroy() {
        cancelSessionTimer();
        releaseImportedMusicPlayer();
        musicImportExecutor.shutdownNow();
        if (voiceGuidance != null) {
            voiceGuidance.shutdown();
            voiceGuidance = null;
        }
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != Constants.CAMERA_PERMISSION_REQUEST_CODE) {
            return;
        }

        if (PermissionUtils.hasCameraAndAudioPermissions(this)) {
            Log.i(TAG, "Camera permission granted.");
            Toast.makeText(this, R.string.camera_permission_granted, Toast.LENGTH_SHORT).show();
            if (pendingCameraPreview) {
                pendingCameraPreview = false;
                launchCameraPreview();
            }
        } else {
            pendingCameraPreview = false;
            Log.w(TAG, "Camera permission was denied.");
            Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_LONG).show();
            resumeWorkoutAfterCameraIfNeeded();
        }
        if (currentPage == Page.ME) {
            updateProfileStatus();
        }
    }

    private static final class NutritionArticle {
        private final int titleResource;
        private final int summaryResource;
        private final int imageResource;
        private final int[] stepResources;

        private NutritionArticle(
                int titleResource,
                int summaryResource,
                int imageResource,
                int[] stepResources) {
            this.titleResource = titleResource;
            this.summaryResource = summaryResource;
            this.imageResource = imageResource;
            this.stepResources = stepResources;
        }
    }

    private enum Page {
        HOME,
        PLAN,
        DAY_DETAIL,
        DISCOVER_DETAIL,
        DISCOVER_LIST,
        SESSION,
        SESSION_COMPLETE,
        DISCOVER,
        HISTORY,
        HISTORY_ALL,
        ME,
        SETTINGS,
        MUSIC,
        NUTRITION,
        NUTRITION_ARTICLE
    }

    private enum HistoryMode {
        CALENDAR,
        DURATION,
        CALORIES
    }
}
