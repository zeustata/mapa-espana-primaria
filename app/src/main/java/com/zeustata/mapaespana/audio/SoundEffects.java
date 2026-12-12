package com.zeustata.mapaespana.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

import com.zeustata.mapaespana.R;

/**
 * Motor de sonido nativo basado en SoundPool (latencia cero, 100 % offline).
 * Precarga efectos polifónicos de marimba/campanilla en RAM para animar a los niños sin cortes.
 */
public final class SoundEffects {

    private static final float BGM_VOL_NORMAL = 0.20f;
    private static final float BGM_VOL_DUCKED = 0.06f;

    private final Context appContext;
    private final SoundPool soundPool;
    private MediaPlayer voicePlayer;
    private MediaPlayer bgmPlayer;
    private final int idTap;
    private final int idCorrect;
    private final int idStreak;
    private final int idWrong;
    private final int idVictory;
    private final int idGameOver;
    private volatile boolean muted = false;
    private volatile boolean musicEnabled = true;
    private volatile boolean musicActive = false;

    public SoundEffects(Context context) {
        this.appContext = context.getApplicationContext();
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build();

        idTap = soundPool.load(context, R.raw.sfx_tap, 1);
        idCorrect = soundPool.load(context, R.raw.sfx_correct, 1);
        idStreak = soundPool.load(context, R.raw.sfx_streak, 1);
        idWrong = soundPool.load(context, R.raw.sfx_wrong, 1);
        idVictory = soundPool.load(context, R.raw.sfx_victory, 1);
        idGameOver = soundPool.load(context, R.raw.sfx_gameover, 1);
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (muted) {
            stopVoice();
            pauseBgmInternal();
        } else if (musicActive && musicEnabled) {
            ensureBgmPlaying();
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled) {
            releaseBgmInternal();
        } else if (musicActive && !muted) {
            ensureBgmPlaying();
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public void preparePlayMusic() {
        if (muted || !musicEnabled || bgmPlayer != null) return;
        try {
            bgmPlayer = MediaPlayer.create(appContext, R.raw.bgm_play);
            if (bgmPlayer != null) {
                bgmPlayer.setLooping(true);
                bgmPlayer.setVolume(BGM_VOL_NORMAL, BGM_VOL_NORMAL);
            }
        } catch (Exception ignored) {
        }
    }

    public void playCountdownBeep(boolean isGo) {
        if (muted) return;
        if (isGo && idCorrect != 0) {
            soundPool.play(idCorrect, 0.90f, 0.90f, 3, 0, 1.25f);
        } else if (idTap != 0) {
            soundPool.play(idTap, 0.85f, 0.85f, 3, 0, 1.35f);
        }
    }

    public void startPlayMusic() {
        musicActive = true;
        if (!muted && musicEnabled) {
            ensureBgmPlaying();
        }
    }

    public void stopPlayMusic() {
        musicActive = false;
        releaseBgmInternal();
    }

    public void onPause() {
        pauseBgmInternal();
        stopVoice();
    }

    public void onResume() {
        if (musicActive && musicEnabled && !muted) {
            ensureBgmPlaying();
        }
    }

    private void ensureBgmPlaying() {
        try {
            if (bgmPlayer == null) {
                bgmPlayer = MediaPlayer.create(appContext, R.raw.bgm_play);
                if (bgmPlayer != null) {
                    bgmPlayer.setLooping(true);
                    float vol = (voicePlayer != null) ? BGM_VOL_DUCKED : BGM_VOL_NORMAL;
                    bgmPlayer.setVolume(vol, vol);
                    bgmPlayer.start();
                }
            } else if (!bgmPlayer.isPlaying()) {
                float vol = (voicePlayer != null) ? BGM_VOL_DUCKED : BGM_VOL_NORMAL;
                bgmPlayer.setVolume(vol, vol);
                bgmPlayer.start();
            }
        } catch (Exception ignored) {
        }
    }

    private void pauseBgmInternal() {
        if (bgmPlayer != null) {
            try {
                if (bgmPlayer.isPlaying()) bgmPlayer.pause();
            } catch (Exception ignored) {
            }
        }
    }

    private void releaseBgmInternal() {
        if (bgmPlayer != null) {
            try {
                if (bgmPlayer.isPlaying()) bgmPlayer.stop();
                bgmPlayer.release();
            } catch (Exception ignored) {
            }
            bgmPlayer = null;
        }
    }

    private void duckMusic(boolean duck) {
        if (bgmPlayer != null) {
            try {
                float vol = duck ? BGM_VOL_DUCKED : BGM_VOL_NORMAL;
                bgmPlayer.setVolume(vol, vol);
            } catch (Exception ignored) {
            }
        }
    }

    public void playTap() {
        if (muted || idTap == 0) return;
        soundPool.play(idTap, 0.55f, 0.55f, 1, 0, 1.0f);
    }

    public void playCorrect() {
        playCorrect(1);
    }

    public void playCorrect(int streak) {
        if (muted) return;
        if (streak >= 3 && idStreak != 0) {
            float rate = Math.min(1.16f, 1.0f + (streak - 3) * 0.03f);
            soundPool.play(idStreak, 0.90f, 0.90f, 2, 0, rate);
        } else if (idCorrect != 0) {
            soundPool.play(idCorrect, 0.85f, 0.85f, 2, 0, 1.0f);
        }
    }

    public void playWrong() {
        if (muted || idWrong == 0) return;
        soundPool.play(idWrong, 0.80f, 0.80f, 2, 0, 1.0f);
    }

    public void playVictory() {
        if (muted || idVictory == 0) return;
        soundPool.play(idVictory, 0.95f, 0.95f, 3, 0, 1.0f);
    }

    public void playGameOver() {
        if (muted || idGameOver == 0) return;
        soundPool.play(idGameOver, 0.85f, 0.85f, 3, 0, 1.0f);
    }

    public void playVoice(int rawResId) {
        if (muted || rawResId == 0) return;
        stopVoice();
        try {
            voicePlayer = MediaPlayer.create(appContext, rawResId);
            if (voicePlayer != null) {
                duckMusic(true);
                voicePlayer.setVolume(1.0f, 1.0f);
                voicePlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    if (voicePlayer == mp) {
                        voicePlayer = null;
                        duckMusic(false);
                    }
                });
                voicePlayer.setOnErrorListener((mp, what, extra) -> {
                    try { mp.release(); } catch (Exception ignored) {}
                    if (voicePlayer == mp) {
                        voicePlayer = null;
                        duckMusic(false);
                    }
                    return true;
                });
                voicePlayer.start();
            }
        } catch (Exception ignored) {
            stopVoice();
            duckMusic(false);
        }
    }

    public void stopVoice() {
        if (voicePlayer != null) {
            try {
                if (voicePlayer.isPlaying()) voicePlayer.stop();
                voicePlayer.release();
            } catch (Exception ignored) {
            }
            voicePlayer = null;
        }
        duckMusic(false);
    }

    public void release() {
        stopPlayMusic();
        stopVoice();
        soundPool.release();
    }
}
