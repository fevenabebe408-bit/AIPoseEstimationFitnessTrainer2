package com.sun.aiposeestimationfitnesstrainer.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class MusicLibraryRepository {

    private static final String TAG = "MusicLibraryRepository";
    private static final int MAX_TRACKS = 100;
    private static final String FIELD_URI = "uri";
    private static final String FIELD_TITLE = "title";
    private static final String FIELD_DURATION = "duration_ms";

    private MusicLibraryRepository() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static MusicTrack readTrack(Context context, Uri uri) throws IOException {
        if (uri == null || !"content".equals(uri.getScheme())) {
            throw new IllegalArgumentException("Select an audio document.");
        }

        ContentResolver resolver = context.getContentResolver();
        String mimeType = resolver.getType(uri);
        if (mimeType != null && !mimeType.startsWith("audio/")) {
            throw new IllegalArgumentException("The selected document is not an audio file.");
        }

        String title = getDisplayName(resolver, uri);
        long durationMillis = 0L;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(context, uri);
            String metadataTitle = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_TITLE);
            if (metadataTitle != null && !metadataTitle.trim().isEmpty()) {
                title = metadataTitle.trim();
            }
            String duration = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (duration != null) {
                try {
                    durationMillis = Math.max(0L, Long.parseLong(duration));
                } catch (NumberFormatException exception) {
                    Log.w(TAG, "Audio provider returned an invalid duration.", exception);
                }
            }
        } catch (RuntimeException exception) {
            Log.w(TAG, "Audio metadata is unavailable; using the document name.", exception);
        } finally {
            try {
                retriever.release();
            } catch (IOException exception) {
                Log.w(TAG, "Could not release audio metadata reader.", exception);
            }
        }

        return new MusicTrack(uri.toString(), title, durationMillis);
    }

    public static synchronized List<MusicTrack> getTracks(Context context) {
        String stored = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
                .getString(Constants.KEY_IMPORTED_MUSIC_TRACKS, null);
        if (stored == null || stored.trim().isEmpty()) {
            return Collections.emptyList();
        }

        try {
            JSONArray jsonTracks = new JSONArray(stored);
            List<MusicTrack> tracks = new ArrayList<>(jsonTracks.length());
            for (int index = 0; index < jsonTracks.length(); index++) {
                JSONObject jsonTrack = jsonTracks.getJSONObject(index);
                String uri = jsonTrack.getString(FIELD_URI);
                String title = jsonTrack.getString(FIELD_TITLE);
                long durationMillis = jsonTrack.getLong(FIELD_DURATION);
                if (uri.trim().isEmpty() || title.trim().isEmpty() || durationMillis < 0L) {
                    throw new JSONException("Invalid music track entry.");
                }
                tracks.add(new MusicTrack(uri, title, durationMillis));
            }
            return tracks;
        } catch (JSONException exception) {
            throw new IllegalStateException("The saved music library could not be read.", exception);
        }
    }

    public static synchronized boolean addTrack(Context context, MusicTrack track) {
        List<MusicTrack> tracks = new ArrayList<>(getTracks(context));
        for (MusicTrack existing : tracks) {
            if (existing.getUri().equals(track.getUri())) {
                return false;
            }
        }
        if (tracks.size() >= MAX_TRACKS) {
            throw new IllegalStateException("The music library is full.");
        }
        tracks.add(track);
        saveTracks(context, tracks);
        return true;
    }

    public static synchronized boolean removeTrack(Context context, String uri) {
        List<MusicTrack> tracks = new ArrayList<>(getTracks(context));
        boolean removed = tracks.removeIf(track -> track.getUri().equals(uri));
        if (removed) {
            saveTracks(context, tracks);
        }
        return removed;
    }

    public static String formatDuration(long durationMillis) {
        if (durationMillis <= 0L) {
            return "--:--";
        }
        long totalSeconds = durationMillis / 1000L;
        return String.format(
                Locale.getDefault(), "%02d:%02d", totalSeconds / 60L, totalSeconds % 60L);
    }

    private static String getDisplayName(ContentResolver resolver, Uri uri) {
        String name = null;
        try (Cursor cursor = resolver.query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameColumn >= 0) {
                    name = cursor.getString(nameColumn);
                }
            }
        }
        if (name == null || name.trim().isEmpty()) {
            name = uri.getLastPathSegment();
        }
        return name == null || name.trim().isEmpty() ? "Imported audio" : name.trim();
    }

    private static void saveTracks(Context context, List<MusicTrack> tracks) {
        JSONArray jsonTracks = new JSONArray();
        try {
            for (MusicTrack track : tracks) {
                JSONObject jsonTrack = new JSONObject();
                jsonTrack.put(FIELD_URI, track.getUri());
                jsonTrack.put(FIELD_TITLE, track.getTitle());
                jsonTrack.put(FIELD_DURATION, track.getDurationMillis());
                jsonTracks.put(jsonTrack);
            }
        } catch (JSONException exception) {
            throw new IllegalStateException("The music library could not be saved.", exception);
        }
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(Constants.KEY_IMPORTED_MUSIC_TRACKS, jsonTracks.toString())
                .apply();
    }

    public static final class MusicTrack {
        private final String uri;
        private final String title;
        private final long durationMillis;

        public MusicTrack(String uri, String title, long durationMillis) {
            if (uri == null || uri.trim().isEmpty()
                    || title == null || title.trim().isEmpty()
                    || durationMillis < 0L) {
                throw new IllegalArgumentException("Invalid music track.");
            }
            this.uri = uri;
            this.title = title;
            this.durationMillis = durationMillis;
        }

        public String getUri() {
            return uri;
        }

        public String getTitle() {
            return title;
        }

        public long getDurationMillis() {
            return durationMillis;
        }
    }
}
