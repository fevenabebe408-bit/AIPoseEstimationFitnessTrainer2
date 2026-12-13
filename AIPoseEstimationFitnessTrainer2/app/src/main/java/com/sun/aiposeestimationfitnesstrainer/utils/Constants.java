package com.sun.aiposeestimationfitnesstrainer.utils;

/**
 * Central immutable defaults, thresholds, preference keys, and intent extras
 * for the application.
 */
public final class Constants {

    // Camera and ML engine defaults

    /** Request code used when requesting camera permission. */
    public static final int CAMERA_PERMISSION_REQUEST_CODE = 1001;

    /** Default camera analysis and preview width, in pixels. */
    public static final int CAMERA_DEFAULT_WIDTH = 640;

    /** Default camera analysis and preview height, in pixels. */
    public static final int CAMERA_DEFAULT_HEIGHT = 480;

    /** Alias for {@link #CAMERA_DEFAULT_WIDTH}. */
    public static final int DEFAULT_CAMERA_WIDTH = CAMERA_DEFAULT_WIDTH;

    /** Alias for {@link #CAMERA_DEFAULT_HEIGHT}. */
    public static final int DEFAULT_CAMERA_HEIGHT = CAMERA_DEFAULT_HEIGHT;

    /** Minimum confidence required to detect a pose. */
    public static final float DEFAULT_MIN_POSE_DETECTION_CONFIDENCE = 0.5f;

    /** Minimum confidence required to track a pose between frames. */
    public static final float DEFAULT_MIN_POSE_TRACKING_CONFIDENCE = 0.5f;

    /** Minimum confidence required for pose presence in a frame. */
    public static final float DEFAULT_MIN_POSE_PRESENCE_CONFIDENCE = 0.5f;

    /** Integer delegate option selecting CPU execution for existing callers. */
    public static final int MODEL_DELEGATE_CPU = 0;

    /** Integer delegate option selecting GPU execution for existing callers. */
    public static final int MODEL_DELEGATE_GPU = 1;

    /** String identifier for CPU-based model execution. */
    public static final String DELEGATE_CPU = "CPU";

    /** String identifier for GPU-based model execution. */
    public static final String DELEGATE_GPU = "GPU";

    /** Model execution delegate used when no preference has been saved. */
    public static final String DEFAULT_MODEL_DELEGATE = DELEGATE_CPU;

    /** Default MediaPipe Pose Landmarker model bundle in the app assets. */
    public static final String POSE_LANDMARKER_MODEL_ASSET = "pose_landmarker.task";

    /** Default custom exercise classifier model in the app assets, when used. */
    public static final String EXERCISE_CLASSIFIER_MODEL_ASSET = "exercise_classifier.tflite";

    // Exercise classification thresholds, in degrees

    /** Canonical workout identifier for squats. */
    public static final String WORKOUT_TYPE_SQUAT = "SQUAT";

    /** Canonical workout identifier for push-ups. */
    public static final String WORKOUT_TYPE_PUSHUP = "PUSHUP";

    /** Canonical workout identifier for lunges. */
    public static final String WORKOUT_TYPE_LUNGE = "LUNGE";

    /** Canonical workout identifier for planks. */
    public static final String WORKOUT_TYPE_PLANK = "PLANK";

    /** Canonical workout identifier for jumping jacks. */
    public static final String WORKOUT_TYPE_JUMPING_JACKS = "JUMPING_JACKS";

    /** Canonical workout identifier for high knees. */
    public static final String WORKOUT_TYPE_HIGH_KNEES = "HIGH_KNEES";

    /** Canonical workout identifier for burpees. */
    public static final String WORKOUT_TYPE_BURPEE = "BURPEE";

    /** Canonical workout identifier for mountain climbers. */
    public static final String WORKOUT_TYPE_MOUNTAIN_CLIMBERS = "MOUNTAIN_CLIMBERS";

    /** Canonical workout identifier for a yoga flow. */
    public static final String WORKOUT_TYPE_YOGA_FLOW = "YOGA_FLOW";

    /** Knee extension threshold for the upright squat position. */
    public static final double SQUAT_KNEE_ANGLE_UP = 160.0;

    /** Knee flexion threshold for the lowered squat position. */
    public static final double SQUAT_KNEE_ANGLE_DOWN = 90.0;

    /** Elbow extension threshold for the top push-up position. */
    public static final double PUSHUP_ELBOW_ANGLE_UP = 160.0;

    /** Elbow flexion threshold for the lowered push-up position. */
    public static final double PUSHUP_ELBOW_ANGLE_DOWN = 90.0;

    /** Front-knee flexion threshold for the lowered lunge position. */
    public static final double LUNGE_KNEE_ANGLE_DOWN = 90.0;

    /** Front-knee extension threshold for the standing lunge position. */
    public static final double LUNGE_KNEE_ANGLE_UP = 160.0;

    /** Minimum landmark visibility score required for joint-angle calculations. */
    public static final float MIN_LANDMARK_VISIBILITY = 0.6f;

    // SharedPreferences names and keys. Keep stable across app upgrades.

    /** Filename for application-level SharedPreferences. */
    public static final String PREF_NAME = "ai_fitness_trainer_prefs";

    /** Key for the active user's session identifier or token. */
    public static final String KEY_USER_SESSION = "key_user_session";

    /** Key for the optional email stored in the local profile. */
    public static final String KEY_ACCOUNT_EMAIL = "key_account_email";

    /** Key indicating whether the user is signed in. */
    public static final String KEY_IS_LOGGED_IN = "key_is_logged_in";

    /** Key recording whether the camera permission prompt has previously been shown. */
    public static final String KEY_CAMERA_PERMISSION_REQUESTED = "key_camera_permission_requested";

    /** JSON array containing private camera recordings shown in History. */
    public static final String KEY_CAMERA_RECORDINGS = "key_camera_recordings";

    /** Separate preferences file for local-only camera recording metadata. */
    public static final String CAMERA_RECORDINGS_PREF_NAME = "ai_fitness_camera_recordings";

    /** Key for the last selected workout type. */
    public static final String KEY_SELECTED_WORKOUT_TYPE = "key_selected_workout_type";

    /** Key storing a completion bitmask for the four-week workout plan. */
    public static final String KEY_COMPLETED_PLAN_DAYS = "key_completed_plan_days";

    /** Key storing a completion bitmask for Discover workouts. */
    public static final String KEY_COMPLETED_DISCOVER_WORKOUTS = "key_completed_discover_workouts";

    /** Key storing the most recently completed Discover workout ID. */
    public static final String KEY_LAST_DISCOVER_WORKOUT = "key_last_discover_workout";

    /** Sequence counter for completed exercise-video preview history records. */
    public static final String KEY_EXERCISE_PREVIEW_RECORD_COUNT =
            "key_exercise_preview_record_count";

    /** Prefix for completed exercise-video preview records in SharedPreferences. */
    public static final String KEY_EXERCISE_PREVIEW_RECORD_PREFIX =
            "key_exercise_preview_record_";

    /** Prefix for per-day completion timestamps in workout history. */
    public static final String KEY_PLAN_DAY_COMPLETED_AT_PREFIX = "key_plan_day_completed_at_";

    /** Prefix for per-workout completion timestamps in workout history. */
    public static final String KEY_DISCOVER_COMPLETED_AT_PREFIX = "key_discover_completed_at_";

    /** Sequence counter and record prefix for the bounded workout-history log. */
    public static final String KEY_WORKOUT_HISTORY_RECORD_COUNT = "key_workout_history_record_count";
    public static final String KEY_WORKOUT_HISTORY_RECORD_PREFIX = "key_workout_history_record_";

    /** Key for the selected ML model execution delegate. */
    public static final String KEY_MODEL_DELEGATE = "key_model_delegate";

    /** Key indicating whether voice guidance is enabled. */
    public static final String KEY_VOICE_GUIDANCE_ENABLED = "key_voice_guidance_enabled";

    /** Default saved exercise music volume percentage. */
    public static final String KEY_EXERCISE_MUSIC_VOLUME = "key_exercise_music_volume";

    /** JSON list of user-imported audio document references for the local music page. */
    public static final String KEY_IMPORTED_MUSIC_TRACKS = "key_imported_music_tracks";

    /** URI of the imported track used as the default soundtrack for exercise previews/sessions. */
    public static final String KEY_SELECTED_MUSIC_TRACK_URI = "key_selected_music_track_uri";

    /** Current locally tracked body weight, in pounds. */
    public static final String KEY_BODY_WEIGHT_LB = "key_body_weight_lb";

    /** User's body-weight goal, in pounds. */
    public static final String KEY_BODY_GOAL_WEIGHT_LB = "key_body_goal_weight_lb";

    /** User's height, in centimeters, used for BMI estimates. */
    public static final String KEY_BODY_HEIGHT_CM = "key_body_height_cm";

    /** Sequence counter and record prefix for the bounded body-weight history. */
    public static final String KEY_BODY_WEIGHT_RECORD_COUNT = "key_body_weight_record_count";
    public static final String KEY_BODY_WEIGHT_RECORD_PREFIX = "key_body_weight_record_";

    /** Whether a daily local workout reminder is enabled. */
    public static final String KEY_DAILY_REMINDER_ENABLED = "key_daily_reminder_enabled";

    /** Local reminder time, stored as hour-of-day and minute. */
    public static final String KEY_DAILY_REMINDER_HOUR = "key_daily_reminder_hour";
    public static final String KEY_DAILY_REMINDER_MINUTE = "key_daily_reminder_minute";

    /** Filename for the Room database. */
    public static final String DATABASE_NAME = "ai_fitness_trainer_db";

    // Intent and Bundle keys shared between workout and history screens

    /** Extra containing the selected workout type. */
    public static final String EXTRA_WORKOUT_TYPE = "extra_workout_type";

    /** Extra containing a serialized or Parcelable workout summary. */
    public static final String EXTRA_WORKOUT_SUMMARY = "extra_workout_summary";

    /** Summary field containing the completed repetition count. */
    public static final String EXTRA_SUMMARY_REPETITIONS = "extra_summary_repetitions";

    /** Summary field containing workout duration in seconds. */
    public static final String EXTRA_SUMMARY_DURATION_SECONDS = "extra_summary_duration_seconds";

    /** Summary field containing estimated calories burned. */
    public static final String EXTRA_SUMMARY_CALORIES = "extra_summary_calories";

    /** Summary field containing the completion timestamp in epoch milliseconds. */
    public static final String EXTRA_SUMMARY_COMPLETED_AT_MILLIS = "extra_summary_completed_at_millis";

    /** Extra containing the completed repetition count. */
    public static final String EXTRA_REP_COUNT = "extra_rep_count";

    /** Extra containing workout duration in seconds. */
    public static final String EXTRA_WORKOUT_DURATION_SEC = "extra_workout_duration_sec";

    /** Extra containing estimated calories burned. */
    public static final String EXTRA_CALORIES_BURNED = "extra_calories_burned";

    /** Extra containing the identifier of a locally saved camera recording. */
    public static final String EXTRA_CAMERA_RECORDING_ID = "extra_camera_recording_id";

    /** Argument key used to filter workout history by workout type. */
    public static final String ARG_HISTORY_FILTER_TYPE = "arg_history_filter_type";

    private Constants() {
        throw new UnsupportedOperationException("Constants cannot be instantiated.");
    }
}
