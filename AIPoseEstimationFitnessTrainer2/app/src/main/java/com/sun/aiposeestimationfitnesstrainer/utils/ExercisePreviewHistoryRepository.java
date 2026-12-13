package com.sun.aiposeestimationfitnesstrainer.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stores locally completed exercise-video previews for the History screen. */
public final class ExercisePreviewHistoryRepository {

    private static final int MAX_RECORDS = 100;
    private static final String FIELD_NAME = "name";
    private static final String FIELD_COMPLETED_AT = "completed_at";
    private static final String FIELD_DURATION_SECONDS = "duration_seconds";

    private ExercisePreviewHistoryRepository() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    public static void recordCompletion(
            Context context, String exerciseName, long completedAt, int durationSeconds) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null.");
        }
        if (exerciseName == null || exerciseName.trim().isEmpty()
                || completedAt < 1L || durationSeconds < 1) {
            throw new IllegalArgumentException("Invalid exercise preview history record.");
        }

        SharedPreferences preferences = context.getSharedPreferences(
                Constants.PREF_NAME, Context.MODE_PRIVATE);
        long sequence = preferences.getLong(
                Constants.KEY_EXERCISE_PREVIEW_RECORD_COUNT, 0L);
        String key = getRecordPrefix((int) (sequence % MAX_RECORDS));
        preferences.edit()
                .putString(key + FIELD_NAME, exerciseName.trim())
                .putLong(key + FIELD_COMPLETED_AT, completedAt)
                .putInt(key + FIELD_DURATION_SECONDS, durationSeconds)
                .putLong(Constants.KEY_EXERCISE_PREVIEW_RECORD_COUNT, sequence + 1L)
                .apply();
    }

    public static List<ExercisePreviewRecord> getRecords(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null.");
        }

        SharedPreferences preferences = context.getSharedPreferences(
                Constants.PREF_NAME, Context.MODE_PRIVATE);
        long nextSequence = preferences.getLong(
                Constants.KEY_EXERCISE_PREVIEW_RECORD_COUNT, 0L);
        long firstSequence = Math.max(0L, nextSequence - MAX_RECORDS);
        List<ExercisePreviewRecord> records =
                new ArrayList<>((int) (nextSequence - firstSequence));
        for (long sequence = firstSequence; sequence < nextSequence; sequence++) {
            String key = getRecordPrefix((int) (sequence % MAX_RECORDS));
            String name = preferences.getString(key + FIELD_NAME, null);
            long completedAt = preferences.getLong(key + FIELD_COMPLETED_AT, 0L);
            int durationSeconds = preferences.getInt(key + FIELD_DURATION_SECONDS, 0);
            if (name != null && completedAt > 0L && durationSeconds > 0) {
                records.add(new ExercisePreviewRecord(name, completedAt, durationSeconds));
            }
        }
        Collections.sort(records, (first, second) ->
                Long.compare(second.getCompletedAt(), first.getCompletedAt()));
        return Collections.unmodifiableList(records);
    }

    private static String getRecordPrefix(int slot) {
        return Constants.KEY_EXERCISE_PREVIEW_RECORD_PREFIX + slot + "_";
    }

    public static final class ExercisePreviewRecord {
        private final String exerciseName;
        private final long completedAt;
        private final int durationSeconds;

        private ExercisePreviewRecord(String exerciseName, long completedAt, int durationSeconds) {
            this.exerciseName = exerciseName;
            this.completedAt = completedAt;
            this.durationSeconds = durationSeconds;
        }

        public String getExerciseName() {
            return exerciseName;
        }

        public long getCompletedAt() {
            return completedAt;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }
    }
}
