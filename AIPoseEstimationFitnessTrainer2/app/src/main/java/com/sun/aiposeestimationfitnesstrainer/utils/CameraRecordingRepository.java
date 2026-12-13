package com.sun.aiposeestimationfitnesstrainer.utils;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Stores silent workout camera clips in app-private storage and indexes them for History. */
public final class CameraRecordingRepository {

    private static final String RECORDING_DIRECTORY = "camera_recordings";
    private static final String FIELD_ID = "id";
    private static final String FIELD_CREATED_AT = "created_at";
    private static final String FIELD_DURATION_MILLIS = "duration_millis";

    private CameraRecordingRepository() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    public static File createOutputFile(Context context) throws IOException {
        File directory = getRecordingDirectory(context);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create the private camera recordings directory.");
        }
        return new File(directory, UUID.randomUUID().toString() + ".mp4");
    }

    public static void addRecording(Context context, File outputFile, long durationMillis) {
        if (outputFile == null || !outputFile.isFile() || outputFile.length() == 0L) {
            throw new IllegalArgumentException("A completed, non-empty video file is required.");
        }
        if (durationMillis <= 0L) {
            throw new IllegalArgumentException("Recording duration must be positive.");
        }

        List<CameraRecording> records = getRecordings(context);
        records.add(new CameraRecording(
                outputFile.getName().replace(".mp4", ""),
                outputFile.getName(),
                System.currentTimeMillis(),
                durationMillis));
        saveRecordings(context, records);
    }

    public static List<CameraRecording> getRecordings(Context context) {
        String stored = getPreferences(context).getString(Constants.KEY_CAMERA_RECORDINGS, "[]");
        try {
            JSONArray jsonRecords = new JSONArray(stored);
            List<CameraRecording> records = new ArrayList<>(jsonRecords.length());
            for (int index = 0; index < jsonRecords.length(); index++) {
                JSONObject jsonRecord = jsonRecords.getJSONObject(index);
                records.add(new CameraRecording(
                        jsonRecord.getString(FIELD_ID),
                        jsonRecord.getString("file_name"),
                        jsonRecord.getLong(FIELD_CREATED_AT),
                        jsonRecord.getLong(FIELD_DURATION_MILLIS)));
            }
            Collections.sort(records, Comparator.comparingLong(
                    CameraRecording::getCreatedAt).reversed());
            return records;
        } catch (JSONException exception) {
            throw new IllegalStateException("Saved camera recording history is invalid.", exception);
        }
    }

    public static CameraRecording getRecording(Context context, String recordingId) {
        for (CameraRecording recording : getRecordings(context)) {
            if (recording.getId().equals(recordingId)) {
                return recording;
            }
        }
        return null;
    }

    public static File getFile(Context context, CameraRecording recording) throws IOException {
        File directory = getRecordingDirectory(context).getCanonicalFile();
        File file = new File(directory, recording.getFileName()).getCanonicalFile();
        if (!directory.equals(file.getParentFile())) {
            throw new IOException("Camera recording path is outside private storage.");
        }
        return file;
    }

    public static void deleteRecording(Context context, CameraRecording recording)
            throws IOException {
        File file = getFile(context, recording);
        if (file.exists() && !file.delete()) {
            throw new IOException("Unable to delete the camera recording.");
        }

        List<CameraRecording> remaining = new ArrayList<>();
        for (CameraRecording item : getRecordings(context)) {
            if (!item.getId().equals(recording.getId())) {
                remaining.add(item);
            }
        }
        saveRecordings(context, remaining);
    }

    private static File getRecordingDirectory(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), RECORDING_DIRECTORY);
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(
                Constants.CAMERA_RECORDINGS_PREF_NAME, Context.MODE_PRIVATE);
    }

    private static void saveRecordings(Context context, List<CameraRecording> records) {
        JSONArray jsonRecords = new JSONArray();
        try {
            for (CameraRecording recording : records) {
                JSONObject jsonRecord = new JSONObject();
                jsonRecord.put(FIELD_ID, recording.getId());
                jsonRecord.put("file_name", recording.getFileName());
                jsonRecord.put(FIELD_CREATED_AT, recording.getCreatedAt());
                jsonRecord.put(FIELD_DURATION_MILLIS, recording.getDurationMillis());
                jsonRecords.put(jsonRecord);
            }
        } catch (JSONException exception) {
            throw new IllegalStateException("Unable to encode camera recording history.", exception);
        }
        getPreferences(context).edit()
                .putString(Constants.KEY_CAMERA_RECORDINGS, jsonRecords.toString())
                .apply();
    }

    public static final class CameraRecording {
        private final String id;
        private final String fileName;
        private final long createdAt;
        private final long durationMillis;

        private CameraRecording(String id, String fileName, long createdAt, long durationMillis) {
            this.id = id;
            this.fileName = fileName;
            this.createdAt = createdAt;
            this.durationMillis = durationMillis;
        }

        public String getId() {
            return id;
        }

        public String getFileName() {
            return fileName;
        }

        public long getCreatedAt() {
            return createdAt;
        }

        public long getDurationMillis() {
            return durationMillis;
        }
    }
}
