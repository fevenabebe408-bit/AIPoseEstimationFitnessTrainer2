package com.sun.aiposeestimationfitnesstrainer;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

public final class ExerciseMusicPlayer {

    private static final int SAMPLE_RATE = 22050;
    private static final int SAMPLE_COUNT = SAMPLE_RATE * 8;

    private final AudioTrack track;
    private boolean released;

    public ExerciseMusicPlayer() {
        short[] samples = createMusicLoop();
        AudioTrack createdTrack = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(samples.length * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();
        if (createdTrack.getState() != AudioTrack.STATE_INITIALIZED) {
            createdTrack.release();
            throw new IllegalStateException("Could not initialize exercise music playback.");
        }

        int samplesWritten = createdTrack.write(
                samples, 0, samples.length, AudioTrack.WRITE_BLOCKING);
        if (samplesWritten != samples.length) {
            createdTrack.release();
            throw new IllegalStateException("Could not load the exercise music track.");
        }
        int loopResult = createdTrack.setLoopPoints(0, samples.length, -1);
        if (loopResult != AudioTrack.SUCCESS) {
            createdTrack.release();
            throw new IllegalStateException("Could not loop the exercise music track.");
        }
        track = createdTrack;
    }

    public void setVolume(int percentage) {
        ensureNotReleased();
        int boundedPercentage = Math.max(0, Math.min(100, percentage));
        track.setVolume(boundedPercentage / 100f);
    }

    public void start() {
        ensureNotReleased();
        if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
            track.pause();
        }
        if (track.reloadStaticData() != AudioTrack.SUCCESS) {
            throw new IllegalStateException("Could not restart the exercise music track.");
        }
        track.play();
    }

    public void pause() {
        if (!released && track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
            track.pause();
        }
    }

    public void resume() {
        ensureNotReleased();
        if (track.getPlayState() == AudioTrack.PLAYSTATE_PAUSED) {
            track.play();
        }
    }

    public void release() {
        if (released) {
            return;
        }
        if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
            track.pause();
        }
        track.release();
        released = true;
    }

    private void ensureNotReleased() {
        if (released) {
            throw new IllegalStateException("Exercise music playback has been released.");
        }
    }

    private static short[] createMusicLoop() {
        short[] samples = new short[SAMPLE_COUNT];
        double[] bassNotes = {130.81, 98.00, 110.00, 87.31};
        double[][] chordNotes = {
                {261.63, 329.63, 392.00},
                {196.00, 246.94, 293.66},
                {220.00, 261.63, 329.63},
                {174.61, 220.00, 261.63}
        };
        double[] melody = {
                523.25, 659.25, 783.99, 659.25,
                587.33, 659.25, 880.00, 783.99,
                523.25, 659.25, 783.99, 1046.50,
                880.00, 783.99, 659.25, 587.33
        };
        int noiseState = 0x13579BDF;

        for (int index = 0; index < samples.length; index++) {
            double time = index / (double) SAMPLE_RATE;
            double beatPosition = time * 2.0;
            int beat = (int) beatPosition;
            double beatFraction = beatPosition - beat;
            int bar = (beat / 4) % chordNotes.length;
            double sample = 0.0;

            for (double note : chordNotes[bar]) {
                sample += Math.sin(2.0 * Math.PI * note * time) * 0.045;
            }

            double bassEnvelope = Math.exp(-5.0 * beatFraction);
            sample += Math.sin(2.0 * Math.PI * bassNotes[bar] * time)
                    * bassEnvelope * 0.18;

            int melodyIndex = beat % melody.length;
            double melodyEnvelope = Math.exp(-7.0 * beatFraction);
            sample += Math.sin(2.0 * Math.PI * melody[melodyIndex] * time)
                    * melodyEnvelope * 0.12;

            double kickEnvelope = Math.exp(-18.0 * beatFraction);
            double kickFrequency = 58.0 - 20.0 * beatFraction;
            sample += Math.sin(2.0 * Math.PI * kickFrequency * time)
                    * kickEnvelope * 0.24;

            noiseState = noiseState * 1103515245 + 12345;
            double noise = ((noiseState >>> 16) & 0x7fff) / 16384.0 - 1.0;
            if (beat % 4 == 2) {
                sample += noise * Math.exp(-28.0 * beatFraction) * 0.12;
            }
            double hatPosition = beatFraction < 0.08
                    ? beatFraction
                    : beatFraction > 0.5 && beatFraction < 0.58
                    ? beatFraction - 0.5
                    : -1.0;
            if (hatPosition >= 0.0) {
                sample += noise * Math.exp(-65.0 * hatPosition) * 0.045;
            }

            double fade = Math.min(1.0, Math.min(time / 0.05, (8.0 - time) / 0.05));
            double boundedSample = Math.max(-0.95, Math.min(0.95, sample * fade));
            samples[index] = (short) (boundedSample * Short.MAX_VALUE);
        }
        return samples;
    }
}
