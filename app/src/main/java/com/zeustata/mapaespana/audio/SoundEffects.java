package com.zeustata.mapaespana.audio;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Sintetizador ligero 100 % offline de efectos arcade suaves para Primaria.
 * Sin archivos externos ni licencias de terceros.
 */
public final class SoundEffects {

    private static final int SAMPLE_RATE = 22050;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean muted = false;

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void playCorrect() {
        if (muted) return;
        playSequence(new double[]{523.25, 659.25, 783.99}, new int[]{65, 65, 110}, 0.28);
    }

    public void playWrong() {
        if (muted) return;
        playSequence(new double[]{260.0, 195.0}, new int[]{95, 140}, 0.24);
    }

    public void playVictory() {
        if (muted) return;
        playSequence(new double[]{523.25, 659.25, 783.99, 1046.50}, new int[]{90, 90, 100, 260}, 0.30);
    }

    public void playGameOver() {
        if (muted) return;
        playSequence(new double[]{392.0, 329.63, 261.63}, new int[]{110, 110, 220}, 0.25);
    }

    public void release() {
        executor.shutdownNow();
    }

    private void playSequence(double[] freqs, int[] durationsMs, double volume) {
        executor.execute(() -> {
            if (muted) return;
            try {
                int totalSamples = 0;
                for (int d : durationsMs) {
                    totalSamples += (SAMPLE_RATE * d) / 1000;
                }
                short[] pcm = new short[totalSamples];
                int offset = 0;
                for (int n = 0; n < freqs.length; n++) {
                    int count = (SAMPLE_RATE * durationsMs[n]) / 1000;
                    double freq = freqs[n];
                    for (int i = 0; i < count; i++) {
                        double t = (double) i / SAMPLE_RATE;
                        double env = 1.0;
                        int attack = Math.min(200, count / 6);
                        if (i < attack) {
                            env = (double) i / attack;
                        } else {
                            env = Math.pow(1.0 - (double) (i - attack) / Math.max(1, count - attack), 1.4);
                        }
                        double sample = Math.sin(2.0 * Math.PI * freq * t) * 0.85
                                + Math.sin(4.0 * Math.PI * freq * t) * 0.15;
                        pcm[offset + i] = (short) (sample * env * volume * Short.MAX_VALUE);
                    }
                    offset += count;
                }

                int minBuf = AudioTrack.getMinBufferSize(
                        SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
                int bufSize = Math.max(minBuf, pcm.length * 2);

                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(SAMPLE_RATE)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(bufSize)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();

                track.write(pcm, 0, pcm.length);
                track.play();
                long totalMs = 0;
                for (int d : durationsMs) totalMs += d;
                Thread.sleep(totalMs + 40);
                track.stop();
                track.release();
            } catch (Exception ignored) {
            }
        });
    }
}
