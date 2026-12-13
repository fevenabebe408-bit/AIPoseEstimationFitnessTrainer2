package com.sun.aiposeestimationfitnesstrainer.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * Helpers for checking and requesting runtime permissions.
 */
public final class PermissionUtils {

    /** Android system permission required to access the camera. */
    public static final String CAMERA_PERMISSION = Manifest.permission.CAMERA;
    public static final String RECORD_AUDIO_PERMISSION = Manifest.permission.RECORD_AUDIO;

    /**
     * Returns whether camera access is currently granted.
     *
     * @param context context used to check the permission
     * @return {@code true} when granted; {@code false} for a null context or denied permission
     */
    public static boolean hasCameraPermission(Context context) {
        return hasPermissions(context, CAMERA_PERMISSION);
    }

    public static boolean hasCameraAndAudioPermissions(Context context) {
        return hasPermissions(context, CAMERA_PERMISSION, RECORD_AUDIO_PERMISSION);
    }

    /**
     * Opens the system prompt for camera permission.
     *
     * @param activity activity receiving the permission result
     * @param requestCode request code to identify the result callback
     * @throws IllegalArgumentException if {@code requestCode} is negative
     */
    public static void requestCameraPermission(Activity activity, int requestCode) {
        if (activity == null) {
            return;
        }
        if (requestCode < 0) {
            throw new IllegalArgumentException("requestCode must be non-negative.");
        }
        ActivityCompat.requestPermissions(activity, new String[]{CAMERA_PERMISSION}, requestCode);
    }

    public static void requestCameraAndAudioPermissions(Activity activity, int requestCode) {
        if (activity == null) {
            return;
        }
        if (requestCode < 0) {
            throw new IllegalArgumentException("requestCode must be non-negative.");
        }
        ActivityCompat.requestPermissions(
                activity,
                new String[]{CAMERA_PERMISSION, RECORD_AUDIO_PERMISSION},
                requestCode);
    }

    /**
     * Returns whether an explanatory camera-permission rationale should be shown.
     *
     * @param activity activity that will request the permission
     * @return {@code true} if a rationale is recommended; {@code false} for a null activity
     */
    public static boolean shouldShowCameraRationale(Activity activity) {
        return activity != null
                && ActivityCompat.shouldShowRequestPermissionRationale(activity, CAMERA_PERMISSION);
    }

    /**
     * Returns whether every supplied permission is granted.
     *
     * @param context context used to check permissions
     * @param permissions permission names to check
     * @return {@code true} when all non-empty permissions are granted; {@code false} for invalid input
     */
    public static boolean hasPermissions(Context context, String... permissions) {
        if (context == null || permissions == null || permissions.length == 0) {
            return false;
        }

        for (String permission : permissions) {
            if (permission == null || permission.trim().isEmpty()
                    || ContextCompat.checkSelfPermission(context, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private PermissionUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }
}
