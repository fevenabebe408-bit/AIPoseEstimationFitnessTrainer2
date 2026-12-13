package com.sun.aiposeestimationfitnesstrainer;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.sun.aiposeestimationfitnesstrainer.utils.CameraRecordingRepository;
import com.sun.aiposeestimationfitnesstrainer.utils.CameraRecordingRepository.CameraRecording;
import com.sun.aiposeestimationfitnesstrainer.utils.Constants;

import java.io.File;
import java.io.IOException;

/** Plays a locally saved workout camera clip. */
public final class CameraPlaybackActivity extends AppCompatActivity {

    private static final String TAG = "CameraPlaybackActivity";
    private VideoView videoView;
    private int playbackPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera_playback);
        findViewById(R.id.camera_playback_close).setOnClickListener(view -> finish());

        String recordingId = getIntent().getStringExtra(Constants.EXTRA_CAMERA_RECORDING_ID);
        CameraRecording recording = CameraRecordingRepository.getRecording(this, recordingId);
        if (recording == null) {
            Toast.makeText(this, R.string.history_camera_file_missing, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        File recordingFile;
        try {
            recordingFile = CameraRecordingRepository.getFile(this, recording);
        } catch (IOException exception) {
            Log.e(TAG, "Unable to resolve the private camera recording.", exception);
            Toast.makeText(this, R.string.history_camera_file_missing, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        if (!recordingFile.isFile()) {
            Toast.makeText(this, R.string.history_camera_file_missing, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        TextView title = findViewById(R.id.camera_playback_title);
        title.setText(R.string.camera_video_title);

        videoView = findViewById(R.id.camera_playback_view);
        MediaController mediaController = new MediaController(this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);
        videoView.setVideoURI(Uri.fromFile(recordingFile));
        videoView.setOnPreparedListener(mediaPlayer -> {
            if (playbackPosition > 0) {
                videoView.seekTo(playbackPosition);
            }
            videoView.start();
        });
        videoView.setOnErrorListener((mediaPlayer, what, extra) -> {
            Log.e(TAG, "Unable to play the saved camera recording: " + what + ", " + extra);
            Toast.makeText(this, R.string.history_camera_file_missing, Toast.LENGTH_LONG).show();
            return true;
        });
    }

    @Override
    protected void onPause() {
        if (videoView != null && videoView.isPlaying()) {
            playbackPosition = videoView.getCurrentPosition();
            videoView.pause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (videoView != null && playbackPosition > 0) {
            videoView.seekTo(playbackPosition);
            videoView.start();
        }
    }

    @Override
    protected void onDestroy() {
        if (videoView != null) {
            videoView.stopPlayback();
        }
        super.onDestroy();
    }
}
