package com.sun.aiposeestimationfitnesstrainer.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Persists the most recent completed workout sessions on-device. */
public final class WorkoutHistoryRepository {

    private static final int MAX_RECORDS = 100;
    private static final String FIELD_DISCOVER = "discover";
    private static final String FIELD_WORKOUT_ID = "workout_id";
    private static final String FIELD_COMPLETED_AT = "completed_at";
    private static final String FIELD_DURATION_SECONDS = "duration_seconds";

    private WorkoutHistoryRepository() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    public static void recordCompletion(
            Context context,
            boolean discoverWorkout,
            int workoutId,
            long completedAt,
            int durationSeconds) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null.");
        }
        if (workoutId < 1 || completedAt < 1L || durationSeconds < 0) {
            throw new IllegalArgumentException("Invalid workout history record.");
        }

        SharedPreferences preferences = context.getSharedPreferences(
                Constants.PREF_NAME, Context.MODE_PRIVATE);
        long sequence = preferences.getLong(Constants.KEY_WORKOUT_HISTORY_RECORD_COUNT, 0L);
        int slot = (int) (sequence % MAX_RECORDS);
        String key = getRecordPrefix(slot);

        preferences.edit()
                .putBoolean(key + FIELD_DISCOVER, discoverWorkout)
                .putInt(key + FIELD_WORKOUT_ID, workoutId)
                .putLong(key + FIELD_COMPLETED_AT, completedAt)
                .putInt(key + FIELD_DURATION_SECONDS, durationSeconds)
                .putLong(Constants.KEY_WORKOUT_HISTORY_RECORD_COUNT, sequence + 1L)
                .apply();
    }

    public static List<HistoryRecord> getRecords(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null.");
        }

        SharedPreferences preferences = context.getSharedPreferences(
                Constants.PREF_NAME, Context.MODE_PRIVATE);
        long nextSequence = preferences.getLong(Constants.KEY_WORKOUT_HISTORY_RECORD_COUNT, 0L);
        long firstSequence = Math.max(0L, nextSequence - MAX_RECORDS);
        List<HistoryRecord> records = new ArrayList<>((int) (nextSequence - firstSequence));
        for (long sequence = firstSequence; sequence < nextSequence; sequence++) {
            String key = getRecordPrefix((int) (sequence % MAX_RECORDS));
            if (!preferences.contains(key + FIELD_WORKOUT_ID)) {
                continue;
            }
            records.add(new HistoryRecord(
                    preferences.getBoolean(key + FIELD_DISCOVER, false),
                    preferences.getInt(key + FIELD_WORKOUT_ID, 0),
                    preferences.getLong(key + FIELD_COMPLETED_AT, 0L),
                    preferences.getInt(key + FIELD_DURATION_SECONDS, 0)));
        }
        Collections.sort(records, (first, second) ->
                Long.compare(second.getCompletedAt(), first.getCompletedAt()));
        return Collections.unmodifiableList(records);
    }

    private static String getRecordPrefix(int slot) {
        return Constants.KEY_WORKOUT_HISTORY_RECORD_PREFIX + slot + "_";
    }

    public static final class HistoryRecord {
        private final boolean discoverWorkout;
        private final int workoutId;
        private final long completedAt;
        private final int durationSeconds;

        public HistoryRecord(
                boolean discoverWorkout,
                int workoutId,
                long completedAt,
                int durationSeconds) {
            if (workoutId < 1 || completedAt < 0L || durationSeconds < 0) {
                throw new IllegalArgumentException("Invalid workout history record.");
            }
            this.discoverWorkout = discoverWorkout;
            this.workoutId = workoutId;
            this.completedAt = completedAt;
            this.durationSeconds = durationSeconds;
        }

        public boolean isDiscoverWorkout() {
            return discoverWorkout;
        }

        public int getWorkoutId() {
            return workoutId;
        }

        public long getCompletedAt() {
            return completedAt;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }
    }
}
