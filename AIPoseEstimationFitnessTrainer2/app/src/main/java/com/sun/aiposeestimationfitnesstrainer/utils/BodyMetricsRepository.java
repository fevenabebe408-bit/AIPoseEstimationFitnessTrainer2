package com.sun.aiposeestimationfitnesstrainer.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stores body metrics privately on the device. */
public final class BodyMetricsRepository {

    private static final int MAX_WEIGHT_RECORDS = 120;
    private static final String FIELD_WEIGHT = "weight";
    private static final String FIELD_RECORDED_AT = "recorded_at";

    private BodyMetricsRepository() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    public static float getWeightPounds(Context context) {
        return getPreferences(context).getFloat(Constants.KEY_BODY_WEIGHT_LB, Float.NaN);
    }

    public static float getGoalWeightPounds(Context context) {
        return getPreferences(context).getFloat(Constants.KEY_BODY_GOAL_WEIGHT_LB, Float.NaN);
    }

    public static float getHeightCentimeters(Context context) {
        return getPreferences(context).getFloat(Constants.KEY_BODY_HEIGHT_CM, Float.NaN);
    }

    public static void saveWeightPounds(Context context, float weightPounds) {
        validateRange(weightPounds, 30f, 1000f, "Weight must be between 30 and 1000 pounds.");
        SharedPreferences preferences = getPreferences(context);
        long sequence = preferences.getLong(Constants.KEY_BODY_WEIGHT_RECORD_COUNT, 0L);
        int slot = (int) (sequence % MAX_WEIGHT_RECORDS);
        String prefix = getRecordPrefix(slot);

        preferences.edit()
                .putFloat(Constants.KEY_BODY_WEIGHT_LB, weightPounds)
                .putFloat(prefix + FIELD_WEIGHT, weightPounds)
                .putLong(prefix + FIELD_RECORDED_AT, System.currentTimeMillis())
                .putLong(Constants.KEY_BODY_WEIGHT_RECORD_COUNT, sequence + 1L)
                .apply();
    }

    public static void saveGoalWeightPounds(Context context, float weightPounds) {
        validateRange(weightPounds, 30f, 1000f, "Goal weight must be between 30 and 1000 pounds.");
        getPreferences(context).edit()
                .putFloat(Constants.KEY_BODY_GOAL_WEIGHT_LB, weightPounds)
                .apply();
    }

    public static void saveHeightCentimeters(Context context, float heightCentimeters) {
        validateRange(
                heightCentimeters, 100f, 250f, "Height must be between 100 and 250 centimeters.");
        getPreferences(context).edit()
                .putFloat(Constants.KEY_BODY_HEIGHT_CM, heightCentimeters)
                .apply();
    }

    public static float calculateBmi(float weightPounds, float heightCentimeters) {
        if (!isFiniteInRange(weightPounds, 30f, 1000f)
                || !isFiniteInRange(heightCentimeters, 100f, 250f)) {
            return Float.NaN;
        }
        float weightKilograms = weightPounds * 0.45359237f;
        float heightMeters = heightCentimeters / 100f;
        return weightKilograms / (heightMeters * heightMeters);
    }

    public static List<WeightRecord> getWeightRecords(Context context) {
        SharedPreferences preferences = getPreferences(context);
        long nextSequence = preferences.getLong(Constants.KEY_BODY_WEIGHT_RECORD_COUNT, 0L);
        long firstSequence = Math.max(0L, nextSequence - MAX_WEIGHT_RECORDS);
        List<WeightRecord> records = new ArrayList<>((int) (nextSequence - firstSequence));
        for (long sequence = firstSequence; sequence < nextSequence; sequence++) {
            String prefix = getRecordPrefix((int) (sequence % MAX_WEIGHT_RECORDS));
            if (!preferences.contains(prefix + FIELD_WEIGHT)) {
                continue;
            }
            records.add(new WeightRecord(
                    preferences.getFloat(prefix + FIELD_WEIGHT, Float.NaN),
                    preferences.getLong(prefix + FIELD_RECORDED_AT, 0L)));
        }
        return Collections.unmodifiableList(records);
    }

    private static SharedPreferences getPreferences(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null.");
        }
        return context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    private static String getRecordPrefix(int slot) {
        return Constants.KEY_BODY_WEIGHT_RECORD_PREFIX + slot + "_";
    }

    private static void validateRange(float value, float minimum, float maximum, String message) {
        if (!isFiniteInRange(value, minimum, maximum)) {
            throw new IllegalArgumentException(message);
        }
    }

    private static boolean isFiniteInRange(float value, float minimum, float maximum) {
        return Float.isFinite(value) && value >= minimum && value <= maximum;
    }

    public static final class WeightRecord {
        private final float weightPounds;
        private final long recordedAt;

        private WeightRecord(float weightPounds, long recordedAt) {
            this.weightPounds = weightPounds;
            this.recordedAt = recordedAt;
        }

        public float getWeightPounds() {
            return weightPounds;
        }

        public long getRecordedAt() {
            return recordedAt;
        }
    }
}
