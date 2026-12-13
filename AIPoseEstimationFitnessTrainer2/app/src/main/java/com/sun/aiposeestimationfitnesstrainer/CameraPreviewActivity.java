package com.sun.aiposeestimationfitnesstrainer;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.view.CameraController;
import androidx.camera.view.LifecycleCameraController;
import androidx.camera.view.PreviewView;
import androidx.camera.view.video.AudioConfig;
import androidx.camera.video.FileOutputOptions;
import androidx.camera.video.Recording;
import androidx.camera.video.VideoRecordEvent;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sun.aiposeestimationfitnesstrainer.utils.CameraRecordingRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.PermissionUtils;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/** Provides a silent camera preview and opt-in clips saved locally for History. */
public final class CameraPreviewActivity extends AppCompatActivity {

    private static final String TAG = "CameraPreviewActivity";
    private static final long MAX_RECORDING_MILLIS = TimeUnit.SECONDS.toMillis(60);

    private LifecycleCameraController cameraController;
    private Recording activeRecording;
    private File activeOutputFile;
    private CountDownTimer recordingTimer;
    private MaterialButton recordButton;
    private TextView statusView;
    private TextView timerView;
    private boolean closeAfterRecording;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera_preview);

        recordButton = findViewById(R.id.camera_record_button);
        statusView = findViewById(R.id.camera_recording_status);
        timerView = findViewById(R.id.camera_recording_timer);
        recordButton.setEnabled(false);
        recordButton.setOnClickListener(view -> {
            if (activeRecording == null) {
                startRecording();
            } else {
                stopRecording();
            }
        });

        findViewById(R.id.camera_preview_close).setOnClickListener(
                view -> requestCloseCamera());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                requestCloseCamera();
            }
        });

        if (!PermissionUtils.hasCameraAndAudioPermissions(this)) {
            Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        PreviewView previewView = findViewById(R.id.camera_preview_view);
        previewView.getPreviewStreamState().observe(this, streamState -> {
            if (activeRecording == null) {
                boolean streaming = streamState == PreviewView.StreamState.STREAMING;
                recordButton.setEnabled(streaming);
                statusView.setText(streaming
                        ? R.string.camera_preview_guidance
                        : R.string.camera_preview_starting);
            }
        });
        cameraController = new LifecycleCameraController(this);
        cameraController.setCameraSelector(CameraSelector.DEFAULT_BACK_CAMERA);
        cameraController.setEnabledUseCases(CameraController.VIDEO_CAPTURE);
        previewView.setController(cameraController);
        try {
            cameraController.bindToLifecycle(this);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            Log.e(TAG, "Unable to start the camera preview.", exception);
            Toast.makeText(this, R.string.camera_preview_unavailable, Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void startRecording() {
        if (cameraController == null || activeRecording != null) {
            return;
        }
        File outputFile;
        try {
            outputFile = CameraRecordingRepository.createOutputFile(this);
        } catch (IOException exception) {
            Log.e(TAG, "Unable to create a private camera recording file.", exception);
            Toast.makeText(this, R.string.camera_recording_start_failed, Toast.LENGTH_LONG).show();
            return;
        }

        activeOutputFile = outputFile;
        recordButton.setEnabled(false);
        try {
            activeRecording = cameraController.startRecording(
                    new FileOutputOptions.Builder(outputFile).build(),
                    AudioConfig.create(true),
                    ContextCompat.getMainExecutor(this),
                    this::handleRecordingEvent);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            Log.e(TAG, "Unable to start camera recording.", exception);
            activeRecording = null;
            activeOutputFile = null;
            if (outputFile.exists() && !outputFile.delete()) {
                Log.w(TAG, "Unable to remove the empty camera recording file.");
            }
            recordButton.setEnabled(true);
            Toast.makeText(this, R.string.camera_recording_start_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void handleRecordingEvent(VideoRecordEvent event) {
        if (event instanceof VideoRecordEvent.Start) {
            recordButton.setEnabled(true);
            recordButton.setText(R.string.camera_recording_stop);
            statusView.setText(R.string.camera_recording_in_progress);
            startRecordingTimer();
        } else if (event instanceof VideoRecordEvent.Status) {
            long recordedMillis = event.getRecordingStats().getRecordedDurationNanos()
                    / TimeUnit.MILLISECONDS.toNanos(1);
            updateRecordingTimer(Math.max(0L, MAX_RECORDING_MILLIS - recordedMillis));
        } else if (event instanceof VideoRecordEvent.Finalize) {
            finishRecording((VideoRecordEvent.Finalize) event);
        }
    }

    private void startRecordingTimer() {
        cancelRecordingTimer();
        recordingTimer = new CountDownTimer(MAX_RECORDING_MILLIS, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateRecordingTimer(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                updateRecordingTimer(0L);
                stopRecording();
            }
        }.start();
    }

    private void updateRecordingTimer(long remainingMillis) {
        long remainingSeconds = (remainingMillis + 999L) / 1000L;
        timerView.setText(getString(
                R.string.camera_recording_countdown_format,
                remainingSeconds / 60L,
                remainingSeconds % 60L));
    }

    private void stopRecording() {
        if (activeRecording == null) {
            return;
        }
        cancelRecordingTimer();
        recordButton.setEnabled(false);
        statusView.setText(R.string.camera_recording_saving);
        activeRecording.stop();
    }

    private void finishRecording(VideoRecordEvent.Finalize event) {
        cancelRecordingTimer();
        activeRecording = null;
        recordButton.setEnabled(true);
        recordButton.setText(R.string.camera_recording_start);

        File outputFile = activeOutputFile;
        activeOutputFile = null;
        if (outputFile == null) {
            Log.e(TAG, "Camera recording finalized without an output file.");
            statusView.setText(R.string.camera_recording_start_failed);
            closeAfterRecording = false;
            return;
        }
        if (event.getError() != VideoRecordEvent.Finalize.ERROR_NONE
                || !outputFile.isFile() || outputFile.length() == 0L) {
            Log.e(TAG, "Camera recording failed with error code " + event.getError(),
                    event.getCause());
            if (outputFile.exists() && !outputFile.delete()) {
                Log.w(TAG, "Unable to delete an incomplete camera recording.");
            }
            statusView.setText(R.string.camera_recording_start_failed);
            Toast.makeText(this, R.string.camera_recording_start_failed, Toast.LENGTH_LONG).show();
            closeAfterRecording = false;
            return;
        }

        long durationMillis = event.getRecordingStats().getRecordedDurationNanos()
                / TimeUnit.MILLISECONDS.toNanos(1);
        try {
            CameraRecordingRepository.addRecording(this, outputFile, durationMillis);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            Log.e(TAG, "Unable to add the saved video to History.", exception);
            statusView.setText(R.string.camera_recording_save_failed);
            Toast.makeText(this, R.string.camera_recording_save_failed, Toast.LENGTH_LONG).show();
            closeAfterRecording = false;
            return;
        }

        timerView.setText(R.string.camera_recording_ready);
        statusView.setText(R.string.camera_recording_saved);
        Toast.makeText(this, R.string.camera_recording_saved, Toast.LENGTH_SHORT).show();
        if (closeAfterRecording) {
            finish();
        }
    }

    private void requestCloseCamera() {
        if (activeRecording == null) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.camera_recording_stop_title)
                .setMessage(R.string.camera_recording_stop_message)
                .setNegativeButton(R.string.camera_recording_continue, null)
                .setPositiveButton(R.string.camera_recording_stop_close, (dialog, which) -> {
                    closeAfterRecording = true;
                    stopRecording();
                })
                .show();
    }

    private void cancelRecordingTimer() {
        if (recordingTimer != null) {
            recordingTimer.cancel();
            recordingTimer = null;
        }
    }

    @Override
    protected void onStop() {
        if (activeRecording != null) {
            stopRecording();
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        cancelRecordingTimer();
        if (cameraController != null) {
            cameraController.unbind();
            cameraController = null;
        }
        super.onDestroy();
    }
}
