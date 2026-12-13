package com.zeustata.mapaespana;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.zeustata.mapaespana.audio.SoundEffects;
import com.zeustata.mapaespana.ProfileStore.ExplorerProfile;
import com.zeustata.mapaespana.data.SpainMapData;
import com.zeustata.mapaespana.data.SpainMapData.RegionItem;
import com.zeustata.mapaespana.ui.SpainMapView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla principal horizontal (móvil y tablet) del Juego Mapa de España para Primaria.
 * 100 % offline, cero publicidad, cero recogida de datos.
 */
public class MainActivity extends AppCompatActivity {

    private SpainMapView mapView;
    private MaterialButton btnModePlay;
    private MaterialButton btnTopicPicker;
    private MaterialButton btnAskMode;
    private MaterialButton btnProvinceZone;
    private MaterialButton btnRiverWatershed;
    private MaterialButton btnDifficultyLevel;
    private MaterialButton btnExitCommunity;
    private MaterialButton btnSettings;
    private MaterialButton btnResultReview;
    private MaterialButton btnResetZoom;
    private MaterialButton btnHint;
    private MaterialButton btnKnowMore;
    private RegionItem lastExploredItem = null;
    private FactsManager factsManager;
    private MaterialButton btnBackTopics;
    private View containerExploreTopics;
    private View containerPlayHud;
    private SoundEffects soundEffects;
    private SharedPreferences prefs;
    private TextView tvPromptLabel;
    private TextView tvPromptMain;
    private TextView tvPromptSub;
    private TextView tvScore;
    private TextView tvTimer;
    private ProgressBar pbProgress;
    private View resultOverlay;
    private MaterialCardView cardResultBanner;
    private TextView tvResultEmoji;
    private TextView tvResultTitle;
    private TextView tvResultGrade;
    private TextView tvResultTime;
    private View countdownOverlay;
    private TextView tvCountdownText;
    private TextView tvResultDetail;

    private List<RegionItem> allRegions;
    private List<RegionItem> activeRegions = new ArrayList<>();
    private final List<RegionItem> quizQueue = new ArrayList<>();
    private final java.util.LinkedHashSet<String> missedNames = new java.util.LinkedHashSet<>();
    private final List<RegionItem> missedItems = new ArrayList<>();
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean voiceEnabled = true;
    private int lastStreakVoiceId = 0;
    private String playerName = "";
    private String playerAvatar = "👦";
    private String homeCommunityId = "";
    private String activeProfileId = "p_1";
    private final List<ExplorerProfile> profiles = new ArrayList<>();
    private RegionItem currentTarget = null;
    private final java.util.Map<RegionItem, Integer> examItemCats = new java.util.IdentityHashMap<>();
    private final java.util.Map<Integer, List<RegionItem>> examLayerCache = new java.util.HashMap<>();
    private List<RegionItem> examBaseSpain = null;
    private boolean playMode = false;
    private android.media.MediaPlayer ambientPlayer;
    private android.media.MediaPlayer ambientNextPlayer;
    private int currentAmbientResId = 0;
    private boolean ambientCrossfading = false;
    private long ambientCrossfadeStartMs = 0L;
    private final android.os.Handler ambientHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final float AMBIENT_VOL = 0.26f;
    private final Runnable ambientCrossfadeRunnable = new Runnable() {
        @Override
        public void run() {
            if (ambientPlayer == null) return;
            try {
                if (!ambientCrossfading) {
                    if (!ambientPlayer.isPlaying()) return;
                    int dur = ambientPlayer.getDuration();
                    int pos = ambientPlayer.getCurrentPosition();
                    if (dur > 3000 && pos >= dur - 1600 && ambientNextPlayer != null) {
                        ambientNextPlayer.seekTo(0);
                        ambientNextPlayer.setVolume(0f, 0f);
                        ambientNextPlayer.start();
                        ambientCrossfading = true;
                        ambientCrossfadeStartMs = System.currentTimeMillis();
                    }
                    ambientHandler.postDelayed(this, 180L);
                } else {
                    float u = (System.currentTimeMillis() - ambientCrossfadeStartMs) / 1500f;
                    if (u >= 1f) {
                        if (ambientPlayer != null && ambientPlayer.isPlaying()) {
                            ambientPlayer.pause();
                            ambientPlayer.seekTo(0);
                        }
                        if (ambientNextPlayer != null) {
                            ambientNextPlayer.setVolume(AMBIENT_VOL, AMBIENT_VOL);
                        }
                        android.media.MediaPlayer tmp = ambientPlayer;
                        ambientPlayer = ambientNextPlayer;
                        ambientNextPlayer = tmp;
                        ambientCrossfading = false;
                        ambientHandler.postDelayed(this, 400L);
                    } else {
                        float outV = AMBIENT_VOL * (1f - u);
                        float inV = AMBIENT_VOL * u;
                        if (ambientPlayer != null) ambientPlayer.setVolume(outV, outV);
                        if (ambientNextPlayer != null) ambientNextPlayer.setVolume(inV, inV);
                        ambientHandler.postDelayed(this, 50L);
                    }
                }
            } catch (Exception ignored) {
            }
        }
    };
    private int categoryMode = 0; // 0 = CCAA, 1 = Provincias, 2 = Ríos
    private String selectedCcaaFilter = null;
    private String selectedCcaaLabel = "Toda España (50)";
    private int score = 0;
    private double weightedScore = 0.0;
    private int mistakes = 0;
    private int maxAllowedMistakes = 9;
    private int streak = 0;
    private int difficultyLevel = 0; // 0 = Básico, 1 = Normal, 2 = Experto
    private boolean askCapitalsMode = false;
    private boolean jokerUsedThisQuestion = false;
    private int hintStageThisQuestion = 0;
    private long playAccumulatedMs = 0L;
    private long playResumeRealtimeMs = 0L;
    private boolean timerRunning = false;
    private final android.os.Handler timerHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable timerTickRunnable = new Runnable() {
        @Override
        public void run() {
            if (timerRunning) {
                updateTimerLabel();
                timerHandler.postDelayed(this, 500L);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.root_landscape);
        View sidePanel = findViewById(R.id.side_panel);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int availW = (r - l) - v.getPaddingLeft() - v.getPaddingRight();
            int availH = (b - t) - v.getPaddingTop() - v.getPaddingBottom();
            if (availW <= 0 || availH <= 0 || sidePanel == null) return;
            float d = getResources().getDisplayMetrics().density;
            int idealMapW = Math.round(availH * (866f / 662f));
            int marginPx = Math.round(10f * d);
            int targetPanelW = Math.max(Math.round(230f * d), Math.min(Math.round(310f * d), availW - idealMapW - marginPx * 2));
            if (targetPanelW > availW * 0.44f) targetPanelW = Math.round(availW * 0.42f);
            android.widget.FrameLayout.LayoutParams lp = (android.widget.FrameLayout.LayoutParams) sidePanel.getLayoutParams();
            if (lp.width != targetPanelW) {
                lp.width = targetPanelW;
                sidePanel.setLayoutParams(lp);
            }
            if (mapView != null) {
                mapView.setRightInsetPx(targetPanelW + marginPx * 2);
            }
        });

        mapView = findViewById(R.id.spain_map_view);
        factsManager = new FactsManager(this);
        mapView.setNeighbors(SpainMapData.loadNeighbors(this));
        btnModePlay = findViewById(R.id.btn_mode_play);
        btnTopicPicker = findViewById(R.id.btn_topic_picker);
        btnAskMode = findViewById(R.id.btn_ask_mode);
        btnProvinceZone = findViewById(R.id.btn_province_zone);
        btnRiverWatershed = findViewById(R.id.btn_river_watershed);
        btnDifficultyLevel = findViewById(R.id.btn_difficulty_level);
        btnExitCommunity = findViewById(R.id.btn_exit_community);
        if (btnExitCommunity != null) {
            attachAliveTouch(btnExitCommunity);
            btnExitCommunity.setOnClickListener(v -> setCategory(0));
        }
        btnSettings = findViewById(R.id.btn_settings);
        btnResultReview = findViewById(R.id.btn_result_review);
        btnResetZoom = findViewById(R.id.btn_reset_zoom);
        btnHint = findViewById(R.id.btn_hint);
        btnKnowMore = findViewById(R.id.btn_know_more);
        if (btnKnowMore != null) {
            attachAliveTouch(btnKnowMore);
            btnKnowMore.setOnClickListener(v -> {
                if (lastExploredItem != null) showFactDialog(lastExploredItem);
            });
        }
        btnBackTopics = findViewById(R.id.btn_back_topics);
        containerExploreTopics = findViewById(R.id.container_explore_topics);
        containerPlayHud = findViewById(R.id.container_play_hud);
        prefs = getSharedPreferences("mapa_espana_prefs", MODE_PRIVATE);
        soundEffects = new SoundEffects(this);
        boolean isMuted = prefs.getBoolean("sound_muted", false);
        soundEffects.setMuted(isMuted);
        boolean isMusicEnabled = prefs.getBoolean("music_enabled_v1", true);
        soundEffects.setMusicEnabled(isMusicEnabled);
        voiceEnabled = prefs.getBoolean("voice_enabled_v3", true);
        loadProfiles();
        updateProfileButton();
        btnSettings.setOnClickListener(v -> showSettingsDialog());

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                Locale es = Locale.forLanguageTag("es-ES");
                int res = tts.setLanguage(es);
                ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
                try {
                    Voice bestVoice = null;
                    int bestQuality = -1;
                    if (tts.getVoices() != null) {
                        for (Voice v : tts.getVoices()) {
                            if (v == null || v.getLocale() == null) continue;
                            if (!"es".equalsIgnoreCase(v.getLocale().getLanguage())) continue;
                            if (v.isNetworkConnectionRequired()) continue;
                            int score = v.getQuality();
                            if ("ES".equalsIgnoreCase(v.getLocale().getCountry())) score += 50;
                            String vn = v.getName() != null ? v.getName().toLowerCase(Locale.ROOT) : "";
                            if (vn.contains("local") || vn.contains("network") == false) score += 10;
                            if (score > bestQuality) {
                                bestQuality = score;
                                bestVoice = v;
                            }
                        }
                    }
                    if (bestVoice != null) {
                        tts.setVoice(bestVoice);
                    }
                } catch (Exception ignored) {
                }
                tts.setPitch(1.00f);
                tts.setSpeechRate(1.02f);
            }
        });
        tvPromptLabel = findViewById(R.id.tv_prompt_label);
        tvPromptMain = findViewById(R.id.tv_prompt_main);
        tvPromptSub = findViewById(R.id.tv_prompt_sub);
        tvScore = findViewById(R.id.tv_score);
        tvTimer = findViewById(R.id.tv_timer);
        pbProgress = findViewById(R.id.pb_game_progress);
        resultOverlay = findViewById(R.id.result_overlay);
        cardResultBanner = findViewById(R.id.card_result_banner);
        tvResultEmoji = findViewById(R.id.tv_result_emoji);
        tvResultTitle = findViewById(R.id.tv_result_title);
        tvResultGrade = findViewById(R.id.tv_result_grade);
        tvResultTime = findViewById(R.id.tv_result_time);
        countdownOverlay = findViewById(R.id.countdown_overlay);
        tvCountdownText = findViewById(R.id.tv_countdown_text);
        tvResultDetail = findViewById(R.id.tv_result_detail);

        findViewById(R.id.btn_result_retry).setOnClickListener(v -> {
            resultOverlay.setVisibility(View.GONE);
            setMode(true);
        });
        findViewById(R.id.btn_result_explore).setOnClickListener(v -> {
            resultOverlay.setVisibility(View.GONE);
            setMode(false);
        });
        btnResultReview.setOnClickListener(v -> {
            resultOverlay.setVisibility(View.GONE);
            startMissedReviewGame();
        });

        TextView tvVersion = findViewById(R.id.tv_version);
        tvVersion.setText("Primaria y ESO · v" + BuildConfig.VERSION_NAME);

        mapView.setOnRegionTapListener(this::onRegionTapped);
        mapView.setOnZoomStateListener(isZoomed ->
                btnResetZoom.setVisibility(isZoomed ? View.VISIBLE : View.GONE));

        btnResetZoom.setOnClickListener(v -> mapView.resetZoom());
        btnModePlay.setOnClickListener(v -> {
            if (!prefs.getBoolean("hide_rules_prompt", false)) {
                showRulesDialog(true);
            } else {
                setMode(true);
            }
        });
        btnBackTopics.setOnClickListener(v -> setMode(false));
        btnHint.setOnClickListener(v -> {
            if (playMode && currentTarget != null && !jokerUsedThisQuestion) {
                jokerUsedThisQuestion = true;
                tvPromptSub.setVisibility(View.VISIBLE);
                tvPromptSub.setTextColor(Color.parseColor("#FACC15"));
                if (categoryMode == 1) {
                    java.util.LinkedHashSet<String> otherCcaaSet = new java.util.LinkedHashSet<>();
                    for (RegionItem r : activeRegions) {
                        if (r.ccaa != null && !r.ccaa.equals(currentTarget.ccaa)) {
                            otherCcaaSet.add(r.ccaa);
                        }
                    }
                    List<String> otherCcaas = new ArrayList<>(otherCcaaSet);
                    if (!otherCcaas.isEmpty()) {
                        Collections.shuffle(otherCcaas);
                        int toEliminateCcaas = Math.max(1, otherCcaas.size() / 2);
                        java.util.HashSet<String> eliminatedCcaas = new java.util.HashSet<>(otherCcaas.subList(0, toEliminateCcaas));
                        java.util.HashSet<String> eliminated = new java.util.HashSet<>();
                        for (RegionItem r : activeRegions) {
                            if (r.ccaa != null && eliminatedCcaas.contains(r.ccaa)) {
                                eliminated.add(r.id);
                            }
                        }
                        mapView.setEliminatedIds(eliminated);
                    }
                    tvPromptSub.setText("🃏 Comodín 50%: descartada la mitad de las Comunidades");
                } else {
                    List<RegionItem> hintPool = (categoryMode == 8 && examItemCats.containsKey(currentTarget) && examLayerCache.containsKey(examItemCats.get(currentTarget)))
                            ? examLayerCache.get(examItemCats.get(currentTarget))
                            : activeRegions;
                    List<String> wrongCandidates = new ArrayList<>();
                    for (RegionItem r : hintPool) {
                        if (!r.id.equals(currentTarget.id)) {
                            wrongCandidates.add(r.id);
                        }
                    }
                    if (!wrongCandidates.isEmpty()) {
                        Collections.shuffle(wrongCandidates);
                        int toEliminate = Math.max(1, wrongCandidates.size() / 2);
                        java.util.HashSet<String> eliminated = new java.util.HashSet<>(wrongCandidates.subList(0, toEliminate));
                        mapView.setEliminatedIds(eliminated);
                    }
                    tvPromptSub.setText("🃏 Comodín 50%: descartada la mitad del mapa");
                }
            }
        });

        btnTopicPicker.setOnClickListener(v -> showTopicPicker());
        if (btnAskMode != null) {
            btnAskMode.setOnClickListener(v -> {
                askCapitalsMode = !askCapitalsMode;
                updateAskModeButton();
                refreshRankingCard();
            });
        }
        btnProvinceZone.setOnClickListener(v -> showProvinceZonePicker());
        btnRiverWatershed.setOnClickListener(v -> showRiverVertientePicker());
        btnDifficultyLevel.setOnClickListener(v -> showDifficultyPicker());

        refreshCategoryMedals();
        setupAliveUi();
        mapView.setCcaaOutlines(SpainMapData.loadAutonomousCommunities(this));
        setCategory(0);
        if (!prefs.getBoolean("welcome_video_seen_v1", false)) {
            mapView.postDelayed(() -> showWelcomeVideoDialog(true), 300L);
        } else if (playerName.isEmpty()) {
            mapView.postDelayed(() -> showProfileDialog(true), 450L);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        View welcomeOverlay = findViewById(R.id.welcome_video_overlay);
        VideoView welcomeVideo = findViewById(R.id.welcome_video_view);
        if (welcomeVideo != null && welcomeVideo.isPlaying()) {
            welcomeVideo.stopPlayback();
        }
        if (welcomeOverlay != null && welcomeOverlay.getVisibility() == View.VISIBLE) {
            welcomeOverlay.setVisibility(View.GONE);
        }
        cancelCountdown();
        pausePlayTimer();
        if (factsManager != null) {
            factsManager.stopAudio();
        }
        if (soundEffects != null) {
            soundEffects.onPause();
        }
        pauseAmbientAudio();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumePlayTimer();
        if (soundEffects != null) {
            soundEffects.onResume();
        }
        updateAmbientAudio();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelCountdown();
        timerRunning = false;
        timerHandler.removeCallbacks(timerTickRunnable);
        if (factsManager != null) {
            factsManager.stopAudio();
        }
        if (soundEffects != null) {
            soundEffects.release();
        }
        releaseAmbientAudio();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }

    private void updateAmbientAudio() {
        View welcomeOverlay = findViewById(R.id.welcome_video_overlay);
        boolean videoShowing = welcomeOverlay != null && welcomeOverlay.getVisibility() == View.VISIBLE;
        boolean muted = prefs != null && prefs.getBoolean("sound_muted", false);
        if (playMode || muted || videoShowing) {
            pauseAmbientAudio();
            return;
        }
        boolean isLandlocked = "aragon".equals(activeWorldId)
                || "castilla_leon".equals(activeWorldId)
                || "castilla_mancha".equals(activeWorldId)
                || "extremadura".equals(activeWorldId)
                || "madrid".equals(activeWorldId)
                || "navarra".equals(activeWorldId)
                || "rioja".equals(activeWorldId);
        int targetRes = isLandlocked ? R.raw.ambient_inland : R.raw.ambient_coast;
        try {
            if (ambientPlayer == null || currentAmbientResId != targetRes) {
                releaseAmbientAudio();
                ambientPlayer = android.media.MediaPlayer.create(this, targetRes);
                ambientNextPlayer = android.media.MediaPlayer.create(this, targetRes);
                currentAmbientResId = targetRes;
                if (ambientPlayer != null) {
                    ambientPlayer.setLooping(false);
                    ambientPlayer.setVolume(AMBIENT_VOL, AMBIENT_VOL);
                }
                if (ambientNextPlayer != null) {
                    ambientNextPlayer.setLooping(false);
                    ambientNextPlayer.setVolume(0f, 0f);
                }
            }
            if (ambientPlayer != null && !ambientPlayer.isPlaying()) {
                ambientPlayer.setVolume(AMBIENT_VOL, AMBIENT_VOL);
                ambientPlayer.start();
            }
            ambientHandler.removeCallbacks(ambientCrossfadeRunnable);
            ambientHandler.postDelayed(ambientCrossfadeRunnable, 200L);
        } catch (Exception ignored) {
        }
    }

    private void pauseAmbientAudio() {
        ambientHandler.removeCallbacks(ambientCrossfadeRunnable);
        ambientCrossfading = false;
        try {
            if (ambientPlayer != null && ambientPlayer.isPlaying()) {
                ambientPlayer.pause();
            }
            if (ambientNextPlayer != null && ambientNextPlayer.isPlaying()) {
                ambientNextPlayer.pause();
                ambientNextPlayer.seekTo(0);
            }
        } catch (Exception ignored) {
        }
    }

    private void releaseAmbientAudio() {
        ambientHandler.removeCallbacks(ambientCrossfadeRunnable);
        ambientCrossfading = false;
        try {
            if (ambientPlayer != null) {
                if (ambientPlayer.isPlaying()) ambientPlayer.stop();
                ambientPlayer.release();
            }
            if (ambientNextPlayer != null) {
                if (ambientNextPlayer.isPlaying()) ambientNextPlayer.stop();
                ambientNextPlayer.release();
            }
        } catch (Exception ignored) {
        }
        ambientPlayer = null;
        ambientNextPlayer = null;
        currentAmbientResId = 0;
    }

    private void refreshCategoryMedals() {
        // Las medallas ahora viven exclusivamente en la tarjeta de Ranking
    }

    private void showTopicPicker() {
        View overlay = findViewById(R.id.topic_overlay);
        View card = findViewById(R.id.topic_overlay_card);
        if (overlay == null) return;
        boolean regional = isRegionalWorld();
        EcosystemSpec activeSpec = getActiveSpec();
        int[] btnIds = {R.id.btn_pick_ccaa, R.id.btn_pick_provinces, R.id.btn_pick_rivers, R.id.btn_pick_mountains, R.id.btn_pick_coasts, R.id.btn_pick_peaks, R.id.btn_pick_islands, R.id.btn_pick_exam, R.id.btn_pick_parks};
        int[] btnCats = {0, 1, 2, 3, 4, 6, 7, 8, 9};
        String[] spainLabels = {"🗺️ Comunidades", "📍 Provincias", "🌊 Ríos", "⛰️ Cordilleras", "⚓ Cabos y Golfos", "🏔️ Picos", "🏝️ Islas", "🎓 Examen Final · Reto Mixto Nacional", "🌲 Parques Nac."};
        for (int i = 0; i < btnIds.length; i++) {
            final int cat = btnCats[i];
            MaterialButton b = findViewById(btnIds[i]);
            if (b == null) continue;
            if (regional) {
                if (cat == 0 && activeSpec.hasTopic(0)) {
                    b.setVisibility(View.VISIBLE);
                    b.setText("🏛️ " + activeSpec.getBaseLabel());
                } else if (cat == 2 && activeSpec.hasTopic(2)) {
                    b.setVisibility(View.VISIBLE);
                    b.setText("🌊 Ríos");
                } else if (cat == 3 && activeSpec.hasTopic(3)) {
                    b.setVisibility(View.VISIBLE);
                    b.setText("⛰️ Cordilleras");
                } else if (cat == 4 && activeSpec.hasTopic(4)) {
                    b.setVisibility(View.VISIBLE);
                    b.setText("⚓ " + activeSpec.getCoastLabel());
                } else if (cat == 6 && activeSpec.hasTopic(6)) {
                    b.setVisibility(View.VISIBLE);
                    b.setText("🏔️ Picos");
                } else if (cat == 7 && activeSpec.hasTopic(7)) {
                    b.setVisibility(View.VISIBLE);
                    b.setText("🏝️ Islas");
                } else if (cat == 8 && activeSpec.topics.size() > 1) {
                    b.setVisibility(View.VISIBLE);
                    b.setText("🎓 Examen Final · " + activeSpec.name);
                } else {
                    b.setVisibility(View.GONE);
                    continue;
                }
            } else {
                b.setVisibility(View.VISIBLE);
                b.setText(spainLabels[i]);
            }
            boolean active = (cat == categoryMode);
            b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(active ? "#0284C7" : "#1E293B")));
            attachAliveTouch(b);
            b.setOnClickListener(v -> {
                overlay.setVisibility(View.GONE);
                setCategory(cat);
            });
        }
        MaterialButton btnMyComm = findViewById(R.id.btn_pick_my_community);
        if (btnMyComm != null) {
            btnMyComm.setVisibility(View.VISIBLE);
            btnMyComm.setAlpha(1.0f);
            btnMyComm.setText(regional ? "🇪🇸 Volver a España" : "⭐ Mi Comunidad");
            attachAliveTouch(btnMyComm);
            btnMyComm.setOnClickListener(v -> {
                overlay.setVisibility(View.GONE);
                if (regional) {
                    enterWorld(GeoDimension.WORLD_SPAIN);
                } else {
                    showDimensionPicker(true);
                }
            });
        }
        MaterialButton btnMyWorld = findViewById(R.id.btn_pick_my_world);
        if (btnMyWorld != null) {
            btnMyWorld.setVisibility(regional ? View.GONE : View.VISIBLE);
            btnMyWorld.setAlpha(1.0f);
            btnMyWorld.setText("🌍 Mi Mundo");
            attachAliveTouch(btnMyWorld);
            btnMyWorld.setOnClickListener(v -> {
                overlay.setVisibility(View.GONE);
                showDimensionPicker(false);
            });
        }
        MaterialButton btnClose = findViewById(R.id.btn_pick_close);
        if (btnClose != null) {
            attachAliveTouch(btnClose);
            btnClose.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        }
        overlay.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        showOverlayAnimated(overlay, card);
    }

    private void showOverlayAnimated(View overlay, View card) {
        overlay.setAlpha(0f);
        overlay.setVisibility(View.VISIBLE);
        overlay.animate().alpha(1f).setDuration(180).start();
        if (card != null) {
            card.setScaleX(0.92f);
            card.setScaleY(0.92f);
            card.animate().scaleX(1f).scaleY(1f).setDuration(220)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.3f)).start();
        }
    }

    private android.animation.AnimatorSet playBreathAnim;

    private void setupAliveUi() {
        // Pulso suave de invitación en el botón Jugar
        if (btnModePlay != null) {
            android.animation.ObjectAnimator pulseX = android.animation.ObjectAnimator.ofFloat(btnModePlay, "scaleX", 1f, 1.045f, 1f);
            android.animation.ObjectAnimator pulseY = android.animation.ObjectAnimator.ofFloat(btnModePlay, "scaleY", 1f, 1.045f, 1f);
            pulseX.setDuration(1400L);
            pulseY.setDuration(1400L);
            pulseX.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            pulseY.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            pulseX.start();
            pulseY.start();
        }
        // Estrella ✦ y título LodeGeoQuest respirando sincronizados en tonos amarillo suave ↔ dorado
        TextView tvStar = findViewById(R.id.tv_app_star);
        TextView tvAppTitle = findViewById(R.id.tv_app_title);
        if (tvAppTitle != null) {
            tvAppTitle.post(() -> {
                float w = tvAppTitle.getPaint().measureText(tvAppTitle.getText().toString());
                if (w > 0f) {
                    tvAppTitle.getPaint().setShader(new android.graphics.LinearGradient(
                            0f, 0f, w, 0f,
                            new int[]{Color.parseColor("#38BDF8"), Color.parseColor("#FFFFFF"), Color.parseColor("#FACC15")},
                            new float[]{0f, 0.52f, 1f},
                            android.graphics.Shader.TileMode.CLAMP
                    ));
                    tvAppTitle.invalidate();
                }
            });
        }
        if (tvStar != null || tvAppTitle != null) {
            android.animation.ValueAnimator headerAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            headerAnim.setDuration(1800);
            headerAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            headerAnim.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            headerAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            final android.animation.ArgbEvaluator argb = new android.animation.ArgbEvaluator();
            final int lightYellow = Color.parseColor("#FEF9C3");
            final int deepGold = Color.parseColor("#F59E0B");
            headerAnim.addUpdateListener(anim -> {
                float f = (float) anim.getAnimatedValue();
                int col = (int) argb.evaluate(f, lightYellow, deepGold);
                if (tvStar != null) {
                    float s = 0.92f + f * 0.22f;
                    tvStar.setScaleX(s);
                    tvStar.setScaleY(s);
                    tvStar.setTextColor(col);
                }
                if (tvAppTitle != null) {
                    tvAppTitle.setTextColor(col);
                }
            });
            headerAnim.start();
        }
        // Respiración sedosa continua en el botón protagonista JUGAR (sin tirones ni recortes)
        if (btnModePlay != null) {
            android.animation.ObjectAnimator sx = android.animation.ObjectAnimator.ofFloat(btnModePlay, "scaleX", 1f, 1.022f);
            sx.setDuration(1800);
            sx.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            sx.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            android.animation.ObjectAnimator sy = android.animation.ObjectAnimator.ofFloat(btnModePlay, "scaleY", 1f, 1.022f);
            sy.setDuration(1800);
            sy.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            sy.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            playBreathAnim = new android.animation.AnimatorSet();
            playBreathAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            playBreathAnim.playTogether(sx, sy);
            playBreathAnim.start();

            btnModePlay.setOnTouchListener((view, ev) -> {
                int action = ev.getActionMasked();
                if (action == android.view.MotionEvent.ACTION_DOWN) {
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    if (playBreathAnim != null) playBreathAnim.pause();
                    view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).start();
                } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(150).withEndAction(() -> {
                        if (playBreathAnim != null) playBreathAnim.resume();
                    }).start();
                }
                return false;
            });
        }
        // Efecto muelle + vibración háptica táctil en los demás botones principales
        attachAliveTouch(btnTopicPicker);
        attachAliveTouch(btnSettings);
        attachAliveTouch(findViewById(R.id.btn_profile_chip));
        attachAliveTouch(btnHint);
        attachAliveTouch(btnBackTopics);
        attachAliveTouch(btnResetZoom);
        attachAliveTouch(btnProvinceZone);
        attachAliveTouch(btnAskMode);
        attachAliveTouch(btnRiverWatershed);
        attachAliveTouch(btnDifficultyLevel);
    }

    private void attachAliveTouch(View v) {
        if (v == null) return;
        v.setOnTouchListener((view, ev) -> {
            int action = ev.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).start();
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(160)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(1.5f)).start();
            }
            return false;
        });
    }

    private String medalSuffix(int cat) {
        ExplorerProfile ap = getActiveProfile();
        float best = (ap != null && cat >= 0 && cat < 4) ? ap.grades[cat] : -1f;
        if (best >= 9.0f) return " 🥇";
        if (best >= 7.0f) return " 🥈";
        if (best >= 5.0f) return " 🥉";
        return "";
    }

    private String activeWorldId = GeoDimension.WORLD_SPAIN;

    private boolean isAsturiasWorld() {
        return GeoDimension.WORLD_ASTURIAS.equals(activeWorldId);
    }

    private boolean isGaliciaWorld() {
        return GeoDimension.WORLD_GALICIA.equals(activeWorldId);
    }

    private boolean isRegionalWorld() {
        return !GeoDimension.WORLD_SPAIN.equals(activeWorldId);
    }

    private EcosystemSpec getActiveSpec() {
        return EcosystemSpec.forWorld(activeWorldId);
    }

    private void enterWorld(String worldId) {
        activeWorldId = (worldId == null) ? GeoDimension.WORLD_SPAIN : worldId;
        difficultyLevel = 0;
        if (isRegionalWorld()) {
            EcosystemSpec spec = getActiveSpec();
            mapView.setSpainDecorations(false);
            boolean isCantabrian = "asturias".equals(activeWorldId)
                    || "cantabria".equals(activeWorldId)
                    || "pais_vasco".equals(activeWorldId);
            boolean isLandlocked = "aragon".equals(activeWorldId)
                    || "castilla_leon".equals(activeWorldId)
                    || "castilla_mancha".equals(activeWorldId)
                    || "extremadura".equals(activeWorldId)
                    || "madrid".equals(activeWorldId)
                    || "navarra".equals(activeWorldId)
                    || "rioja".equals(activeWorldId);
            mapView.setSeaMode(isCantabrian ? SpainMapView.SEA_NORTH_ONLY
                    : (isLandlocked ? SpainMapView.SEA_NONE : SpainMapView.SEA_ALL));
            mapView.setCustomTopSeaLabel(isCantabrian ? "MAR CANTÁBRICO" : null);
            mapView.setNeighbors(SpainMapData.loadFromAsset(this, spec.neighborsAsset));
        } else {
            mapView.setSpainDecorations(true);
            mapView.setSeaMode(SpainMapView.SEA_ALL);
            mapView.setCustomTopSeaLabel(null);
            mapView.setNeighbors(SpainMapData.loadNeighbors(this));
        }
        mapView.resetZoom();
        setCategory(getActiveSpec().getDefaultTopicIndex());
        updateAmbientAudio();
    }

    private void updateDimensionHeader() {
        android.widget.ImageView ivFlag = findViewById(R.id.iv_dimension_flag);
        MaterialButton btnBackSpain = findViewById(R.id.btn_back_spain);
        boolean regional = isRegionalWorld();
        if (ivFlag != null) {
            ivFlag.setImageResource(getActiveSpec().flagDrawableRes);
        }
        if (btnBackSpain != null) {
            btnBackSpain.setVisibility(regional ? View.VISIBLE : View.GONE);
            btnBackSpain.setOnClickListener(v -> enterWorld(GeoDimension.WORLD_SPAIN));
        }
    }

    private void showDimensionPicker(boolean isCommunity) {
        View overlay = findViewById(R.id.dimension_overlay);
        View card = findViewById(R.id.dimension_overlay_card);
        TextView tvTitle = findViewById(R.id.tv_dimension_title);
        LinearLayout grid = findViewById(R.id.dimension_grid_container);
        MaterialButton btnClose = findViewById(R.id.btn_dimension_close);
        if (overlay == null || grid == null) return;

        List<GeoDimension.DimensionItem> items = isCommunity
                ? GeoDimension.getCommunities()
                : GeoDimension.getWorldRegions();
        if (tvTitle != null) {
            tvTitle.setText(isCommunity
                    ? "⭐ Mi Comunidad · Elige tu territorio"
                    : "🌍 Mi Mundo · Elige tu continente");
        }
        grid.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        int cols = isCommunity ? 3 : 2;
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % cols == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = Math.round(6f * d);
                row.setLayoutParams(rlp);
                grid.addView(row);
            }
            GeoDimension.DimensionItem it = items.get(i);
            MaterialButton b = new MaterialButton(this);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, Math.round(42f * d), 1f);
            if (i % cols != cols - 1) blp.rightMargin = Math.round(6f * d);
            b.setLayoutParams(blp);
            b.setInsetTop(0);
            b.setInsetBottom(0);
            b.setPadding(Math.round(8f * d), 0, Math.round(8f * d), 0);
            b.setAllCaps(false);
            b.setMaxLines(1);
            b.setEllipsize(android.text.TextUtils.TruncateAt.END);
            b.setTextSize(11.5f);
            b.setTextColor(Color.parseColor(it.ready ? "#FFFFFF" : "#CBD5E1"));
            b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(it.ready ? "#0F2942" : "#1E293B")));
            b.setStrokeColor(ColorStateList.valueOf(Color.parseColor(
                    it.ready ? (isCommunity ? "#38BDF8" : "#A855F7") : "#334155")));
            b.setStrokeWidth(Math.round((it.ready ? 1.5f : 1f) * d));
            b.setCornerRadius(Math.round(10f * d));
            b.setText(it.ready ? (it.flagEmoji + " " + it.name) : ("🔒 " + it.name));
            b.setAlpha(it.ready ? 1.0f : 0.72f);
            attachAliveTouch(b);
            b.setOnClickListener(v -> {
                if (it.ready) {
                    overlay.setVisibility(View.GONE);
                    if (isCommunity) {
                        homeCommunityId = it.id;
                        ExplorerProfile active = getActiveProfile();
                        if (active != null) {
                            active.homeCommunityId = it.id;
                            saveProfiles();
                        }
                    }
                    enterWorld(it.id);
                } else {
                    Toast.makeText(
                            this,
                            "🔒 " + it.name + " · Próximamente disponible",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
            row.addView(b);
        }
        int rem = items.size() % cols;
        if (rem != 0 && row != null) {
            for (int k = rem; k < cols; k++) {
                View spacer = new View(this);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, 1, 1f);
                if (k != cols - 1) slp.rightMargin = Math.round(6f * d);
                spacer.setLayoutParams(slp);
                row.addView(spacer);
            }
        }
        if (btnClose != null) {
            attachAliveTouch(btnClose);
            btnClose.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        }
        overlay.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        showOverlayAnimated(overlay, card);
    }

    private void setCategory(int mode) {
        this.categoryMode = mode;
        mapView.playEntranceZoom();
        boolean regional = isRegionalWorld();
        boolean gal = isGaliciaWorld();
        updateDimensionHeader();
        this.selectedCcaaFilter = null;
        if (regional) {
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
        } else if (mode == 1) {
            this.selectedCcaaLabel = "Toda España (50)";
            btnProvinceZone.setVisibility(View.VISIBLE);
            btnProvinceZone.setText("Zona: " + selectedCcaaLabel + " ▾");
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.GONE);
        } else if (mode == 2) {
            this.selectedCcaaLabel = "Todas";
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.VISIBLE);
            btnRiverWatershed.setText("Vertiente: Todas ▾");
            btnDifficultyLevel.setVisibility(View.VISIBLE);
        } else if (mode == 3) {
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
        } else {
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.GONE);
        }

        String[] topicTitles = regional
                ? new String[]{getActiveSpec().getBaseLabel(), getActiveSpec().getBaseLabel(), "Ríos", "Cordilleras", getActiveSpec().getCoastLabel(), "Mi Comunidad", "Picos", "Islas", "Examen Final", "Parques"}
                : new String[]{"Comunidades", "Provincias", "Ríos", "Cordilleras", "Cabos y Golfos", "Mi Comunidad", "Picos", "Islas", "Examen Final", "Parques Nacionales"};
        int[] topicIcons = {
                R.drawable.ic_map_ccaa,
                R.drawable.ic_pin_provinces,
                R.drawable.ic_waves_rivers,
                R.drawable.ic_mountain_relief,
                R.drawable.ic_coast_anchor,
                R.drawable.ic_map_ccaa,
                R.drawable.ic_mountain_relief,
                R.drawable.ic_coast_anchor,
                R.drawable.ic_map_ccaa,
                R.drawable.ic_mountain_relief
        };
        if (btnAskMode != null) {
            boolean showAsk = (!regional && (mode == 0 || mode == 1))
                    || ((GeoDimension.WORLD_EUROPE.equals(activeWorldId)
                    || GeoDimension.WORLD_AMERICA.equals(activeWorldId)
                    || GeoDimension.WORLD_AFRICA.equals(activeWorldId)
                    || GeoDimension.WORLD_ASIA.equals(activeWorldId)
                    || GeoDimension.WORLD_OCEANIA.equals(activeWorldId)) && mode == 0);
            if (!showAsk) {
                askCapitalsMode = false;
            }
            btnAskMode.setVisibility(showAsk ? View.VISIBLE : View.GONE);
            updateAskModeButton();
        }
        if (btnExitCommunity != null) {
            btnExitCommunity.setVisibility(mode == 5 ? View.VISIBLE : View.GONE);
        }
        if (btnTopicPicker != null && mode >= 0 && mode < topicTitles.length) {
            String tLabel = (mode == 5) ? getCommunityDisplayName(homeCommunityId) : topicTitles[mode];
            btnTopicPicker.setText("Tema: " + tLabel + "  ▾");
            btnTopicPicker.setIconResource(topicIcons[mode]);
        }

        if (regional) {
            EcosystemSpec spec = getActiveSpec();
            String worldDir = "worlds/" + spec.id + "/";
            List<RegionItem> basePolys = SpainMapData.loadFromAsset(this, spec.baseMapAsset);
            if (mode == 2) {
                allRegions = SpainMapData.loadFromAsset(this, worldDir + "rivers.json");
                mapView.setRegions(basePolys);
                mapView.setRiverMode(true);
                applyDifficultyAndWatershedFilter();
            } else if (mode == 3) {
                allRegions = SpainMapData.loadFromAsset(this, worldDir + "mountains.json");
                mapView.setRegions(basePolys);
                mapView.setMountainMode(true);
                applyDifficultyAndWatershedFilter();
            } else if (mode == 4) {
                allRegions = SpainMapData.loadFromAsset(this, worldDir + "coasts.json");
                mapView.setRegions(basePolys);
                if (spec.hasTopic(3)) {
                    mapView.setMountains(SpainMapData.loadFromAsset(this, worldDir + "mountains.json"));
                } else {
                    mapView.setMountains(new ArrayList<>());
                }
                mapView.setCoastMode(true);
                applyDifficultyAndWatershedFilter();
            } else if (mode == 6) {
                allRegions = SpainMapData.loadFromAsset(this, worldDir + "peaks.json");
                mapView.setRegions(basePolys);
                if (spec.hasTopic(3)) {
                    mapView.setMountains(SpainMapData.loadFromAsset(this, worldDir + "mountains.json"));
                } else {
                    mapView.setMountains(new ArrayList<>());
                }
                mapView.setCoastMode(true);
                applyDifficultyAndWatershedFilter();
            } else if (mode == 7) {
                allRegions = SpainMapData.loadFromAsset(this, worldDir + "islands.json");
                mapView.setRegions(basePolys);
                mapView.setCoastMode(true);
                applyDifficultyAndWatershedFilter();
            } else if (mode == 8) {
                examBaseSpain = basePolys;
                allRegions = new ArrayList<>(basePolys);
                mapView.setRiverMode(false);
                mapView.setMountainMode(false);
                mapView.setCoastMode(false);
                mapView.setCommunityMode(false, null);
                mapView.setRegions(basePolys);
                applyDifficultyAndWatershedFilter();
            } else {
                allRegions = basePolys;
                mapView.setRiverMode(false);
                mapView.setMountainMode(false);
                mapView.setCoastMode(false);
                mapView.setCommunityMode(false, null);
                mapView.setRegions(allRegions);
                applyDifficultyAndWatershedFilter();
            }
        } else if (mode == 2) {
            List<RegionItem> baseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = SpainMapData.loadRivers(this);
            mapView.setRegions(baseSpain);
            mapView.setRiverMode(true);
            applyDifficultyAndWatershedFilter();
        } else if (mode == 3) {
            List<RegionItem> baseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = SpainMapData.loadMountains(this);
            mapView.setRegions(baseSpain);
            mapView.setMountainMode(true);
            applyDifficultyAndWatershedFilter();
        } else if (mode == 4) {
            List<RegionItem> baseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = SpainMapData.loadCoasts(this);
            mapView.setRegions(baseSpain);
            mapView.setMountains(SpainMapData.loadMountains(this));
            mapView.setCoastMode(true);
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
            applyDifficultyAndWatershedFilter();
        } else if (mode == 6) {
            List<RegionItem> baseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = SpainMapData.loadPeaks(this);
            mapView.setRegions(baseSpain);
            mapView.setMountains(SpainMapData.loadMountains(this));
            mapView.setCoastMode(true);
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
            applyDifficultyAndWatershedFilter();
        } else if (mode == 7) {
            List<RegionItem> baseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = SpainMapData.loadIslands(this);
            mapView.setRegions(baseSpain);
            mapView.setCoastMode(true);
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
            applyDifficultyAndWatershedFilter();
        } else if (mode == 8) {
            examBaseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = new ArrayList<>(examBaseSpain);
            mapView.setRiverMode(false);
            mapView.setMountainMode(false);
            mapView.setCoastMode(false);
            mapView.setCommunityMode(false, null);
            mapView.setRegions(examBaseSpain);
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
            applyDifficultyAndWatershedFilter();
        } else if (mode == 9) {
            List<RegionItem> baseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = SpainMapData.loadParks(this);
            mapView.setRegions(baseSpain);
            mapView.setMountains(SpainMapData.loadMountains(this));
            List<RegionItem> mainRivers = new ArrayList<>();
            for (RegionItem r : SpainMapData.loadRivers(this)) {
                if (isIncludedInDifficulty(2, r.id, 0)) mainRivers.add(r);
            }
            mapView.setRivers(mainRivers);
            mapView.setCoastMode(true);
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
            applyDifficultyAndWatershedFilter();
        } else if (mode == 5) {
            List<RegionItem> baseSpain = SpainMapData.loadAutonomousCommunities(this);
            allRegions = SpainMapData.loadCommunityLocal(this, homeCommunityId);
            activeRegions = new ArrayList<>(allRegions);
            mapView.setRegions(baseSpain);
            mapView.setCommunityMode(true, homeCommunityId);
            mapView.setCommunityItems(activeRegions);
            btnProvinceZone.setVisibility(View.GONE);
            btnRiverWatershed.setVisibility(View.GONE);
            btnDifficultyLevel.setVisibility(View.VISIBLE);
            difficultyLevel = 0;
            btnDifficultyLevel.setText("Ver: Todo (" + activeRegions.size() + ") ▾");
        } else {
            allRegions = (mode == 1)
                    ? SpainMapData.loadProvinces(this)
                    : SpainMapData.loadAutonomousCommunities(this);
            activeRegions = new ArrayList<>(allRegions);
            mapView.setRiverMode(false);
            mapView.setMountainMode(false);
            mapView.setCoastMode(false);
            mapView.setCommunityMode(false, null);
            mapView.setRegions(allRegions);
        }
        mapView.setActiveCcaaFilter(null);
        if (mode == 5) {
            mapView.focusOnCommunityById(homeCommunityId);
        } else {
            mapView.resetZoom();
        }
        setMode(playMode);
    }

    private String getCommunityDisplayName(String ccaaId) {
        if ("asturias".equals(ccaaId)) return "Asturias";
        return "Mi Comunidad";
    }

    private void showDifficultyPicker() {
        if (categoryMode == 5) {
            int nRiv = 0, nCoa = 0, nMtn = 0, nCit = 0;
            for (RegionItem r : allRegions) {
                if ("river".equals(r.ccaa)) nRiv++;
                else if ("coast".equals(r.ccaa)) nCoa++;
                else if ("mountain".equals(r.ccaa)) nMtn++;
                else if ("city".equals(r.ccaa)) nCit++;
            }
            final String[] subLabels = {
                    "Todo (" + allRegions.size() + ")",
                    "Ríos (" + nRiv + ")",
                    "Cabos y Costas (" + nCoa + ")",
                    "Montañas y Picos (" + nMtn + ")",
                    "Ciudades y Concejos (" + nCit + ")"
            };
            final String[] subKeys = {null, "river", "coast", "mountain", "city"};
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Filtrar " + getCommunityDisplayName(homeCommunityId))
                    .setItems(subLabels, (dialog, which) -> {
                        String key = subKeys[which];
                        if (key == null) {
                            activeRegions = new ArrayList<>(allRegions);
                        } else {
                            List<RegionItem> filtered = new ArrayList<>();
                            for (RegionItem r : allRegions) {
                                if (key.equals(r.ccaa)) filtered.add(r);
                            }
                            activeRegions = filtered;
                        }
                        mapView.setCommunityItems(activeRegions);
                        btnDifficultyLevel.setText("Ver: " + subLabels[which] + " ▾");
                        mapView.focusOnCommunityById(homeCommunityId);
                        setMode(playMode);
                    })
                    .show();
            return;
        }
        final String[] labels;
        final List<Integer> diffValues = new ArrayList<>();
        if (isRegionalWorld()) {
            int[] tc = getRegionalTierCounts();
            if (tc[0] == tc[2]) return;
            String u = (categoryMode == 0) ? getActiveSpec().getBaseLabel().toLowerCase()
                    : (categoryMode == 2 ? "ríos"
                    : (categoryMode == 3 ? "cordilleras"
                    : (categoryMode == 4 ? getActiveSpec().getCoastLabel().toLowerCase()
                    : (categoryMode == 6 ? "picos" : "preg."))));
            List<String> optList = new ArrayList<>();
            optList.add("Básico · 3.º–4.º Primaria (" + tc[0] + " " + u + ")");
            diffValues.add(0);
            if (tc[1] > tc[0]) {
                optList.add("Normal · 5.º–6.º Primaria (" + tc[1] + " " + u + ")");
                diffValues.add(1);
            }
            if (tc[2] > tc[1]) {
                optList.add("Experto · 1.º–3.º ESO (" + tc[2] + " " + u + ")");
                diffValues.add(2);
            }
            labels = optList.toArray(new String[0]);
        } else {
            diffValues.add(0);
            diffValues.add(1);
            diffValues.add(2);
            labels = (categoryMode == 2)
                    ? new String[]{"Básico · 3.º–4.º Primaria (9 ríos)", "Normal · 5.º–6.º Primaria (16 ríos)", "Experto · 1.º–3.º ESO (32 ríos)"}
                    : (categoryMode == 4
                    ? new String[]{"Básico · 3.º–4.º Primaria (8)", "Normal · 5.º–6.º Primaria (12)", "Experto · 1.º–3.º ESO (16)"}
                    : (categoryMode == 6
                    ? new String[]{"Básico · 3.º–4.º Primaria (6 picos)", "Normal · 5.º–6.º Primaria (10 picos)", "Experto · 1.º–3.º ESO (16 picos)"}
                    : (categoryMode == 7
                    ? new String[]{"Básico · 3.º–4.º Primaria (6 islas)", "Normal · 5.º–6.º Primaria (9 islas)", "Experto · 1.º–3.º ESO (11 islas)"}
                    : (categoryMode == 8
                    ? new String[]{"Básico · 3.º–4.º Primaria (10 preg.)", "Normal · 5.º–6.º Primaria (15 preg.)", "Experto · 1.º–3.º ESO (20 preg.)"}
                    : (categoryMode == 9
                    ? new String[]{"Básico · 3.º–4.º Primaria (6 parques)", "Normal · 5.º–6.º Primaria (10 parques)", "Experto · 1.º–3.º ESO (16 parques)"}
                    : new String[]{"Básico · 3.º–4.º Primaria (7 relieves)", "Normal · 5.º–6.º Primaria (11 relieves)", "Experto · 1.º–3.º ESO (16 relieves)"})))));
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Elige Nivel de Dificultad")
                .setItems(labels, (dialog, which) -> {
                    difficultyLevel = (which >= 0 && which < diffValues.size()) ? diffValues.get(which) : which;
                    applyDifficultyAndWatershedFilter();
                    refreshRankingCard();
                    mapView.resetZoom();
                    setMode(playMode);
                })
                .show();
    }

    private int[] getRegionalTierCounts() {
        if (categoryMode == 8) return new int[]{10, 15, 20};
        int t = allRegions.size();
        if (t <= 9) return new int[]{t, t, t};
        if (categoryMode == 0) {
            int bCnt = 0, nCnt = 0;
            for (RegionItem r : allRegions) {
                if ("basic".equals(r.ccaa)) { bCnt++; nCnt++; }
                else if ("normal".equals(r.ccaa)) { nCnt++; }
            }
            if (bCnt == 0) bCnt = t;
            if (nCnt < bCnt) nCnt = bCnt;
            return new int[]{bCnt, nCnt, t};
        }
        if (categoryMode == 2) return new int[]{Math.min(6, t), Math.min(10, t), t};
        if (categoryMode == 3 || categoryMode == 4) return new int[]{Math.min(5, t), Math.min(8, t), t};
        if (categoryMode == 6) return new int[]{Math.min(6, t), Math.min(9, t), t};
        return new int[]{t, t, t};
    }

    private void applyDifficultyAndWatershedFilter() {
        if (isRegionalWorld()) {
            int[] tc = getRegionalTierCounts();
            int maxTier = (tc[0] == tc[2]) ? 0 : (tc[1] == tc[2] ? 1 : 2);
            if (difficultyLevel > maxTier) difficultyLevel = maxTier;
            btnDifficultyLevel.setVisibility(maxTier == 0 ? View.GONE : View.VISIBLE);
        }
        String levelName = difficultyLevel == 0 ? "Básico" : (difficultyLevel == 1 ? "Normal" : "Experto");
        if (isRegionalWorld()) {
            int[] tc = getRegionalTierCounts();
            boolean singleTier = (tc[0] == tc[2]);
            if (categoryMode == 0) {
                if (singleTier) {
                    activeRegions = new ArrayList<>(allRegions);
                } else {
                    List<RegionItem> filtered = new ArrayList<>();
                    for (RegionItem r : allRegions) {
                        if (difficultyLevel >= 2
                                || (difficultyLevel == 1 && ("basic".equals(r.ccaa) || "normal".equals(r.ccaa)))
                                || (difficultyLevel == 0 && "basic".equals(r.ccaa))) {
                            filtered.add(r);
                        }
                    }
                    activeRegions = filtered;
                }
                btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
            } else if (categoryMode == 2) {
                int lim = singleTier ? allRegions.size() : ((difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 10 : allRegions.size()));
                activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(lim, allRegions.size())));
                btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
                mapView.setRivers(activeRegions);
                mapView.setActiveCcaaFilter(null);
            } else if (categoryMode == 3) {
                int lim = singleTier ? allRegions.size() : ((difficultyLevel == 0) ? 5 : (difficultyLevel == 1 ? 8 : allRegions.size()));
                activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(lim, allRegions.size())));
                btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
                mapView.setMountains(activeRegions);
            } else if (categoryMode == 4) {
                int lim = singleTier ? allRegions.size() : ((difficultyLevel == 0) ? 5 : (difficultyLevel == 1 ? 8 : allRegions.size()));
                activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(lim, allRegions.size())));
                btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
                mapView.setCoasts(activeRegions);
            } else if (categoryMode == 6) {
                int lim = singleTier ? allRegions.size() : ((difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 9 : allRegions.size()));
                activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(lim, allRegions.size())));
                btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
                mapView.setCoasts(activeRegions);
            } else if (categoryMode == 8) {
                int qCount = (difficultyLevel == 0) ? 10 : (difficultyLevel == 1 ? 15 : 20);
                btnDifficultyLevel.setText("Nivel: " + levelName + " (" + qCount + ") ▾");
                buildExamPool(qCount);
            }
            return;
        }
        List<RegionItem> levelList = new ArrayList<>();
        for (RegionItem r : allRegions) {
            if (isIncludedInDifficulty(categoryMode, r.id, difficultyLevel)) {
                levelList.add(r);
            }
        }
        btnDifficultyLevel.setText("Nivel: " + levelName + " (" + levelList.size() + ") ▾");

        if (categoryMode == 2) {
            mapView.setRivers(levelList);
            if (selectedCcaaFilter == null) {
                activeRegions = new ArrayList<>(levelList);
            } else {
                List<RegionItem> filtered = new ArrayList<>();
                for (RegionItem r : levelList) {
                    if (selectedCcaaFilter.equals(r.ccaa)) {
                        filtered.add(r);
                    }
                }
                activeRegions = filtered;
            }
            mapView.setActiveCcaaFilter(selectedCcaaFilter);
        } else if (categoryMode == 3) {
            mapView.setMountains(levelList);
            activeRegions = new ArrayList<>(levelList);
        } else if (categoryMode == 4) {
            int limit = (difficultyLevel == 0) ? 8 : (difficultyLevel == 1 ? 12 : allRegions.size());
            activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(limit, allRegions.size())));
            btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
            mapView.setCoasts(activeRegions);
        } else if (categoryMode == 6) {
            int limit = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 10 : allRegions.size());
            activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(limit, allRegions.size())));
            btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
            mapView.setCoasts(activeRegions);
        } else if (categoryMode == 7) {
            int limit = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 9 : allRegions.size());
            activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(limit, allRegions.size())));
            btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
            mapView.setCoasts(activeRegions);
        } else if (categoryMode == 8) {
            int qCount = (difficultyLevel == 0) ? 10 : (difficultyLevel == 1 ? 15 : 20);
            btnDifficultyLevel.setText("Nivel: " + levelName + " (" + qCount + ") ▾");
            buildExamPool(qCount);
        } else if (categoryMode == 9) {
            int limit = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 10 : allRegions.size());
            activeRegions = new ArrayList<>(allRegions.subList(0, Math.min(limit, allRegions.size())));
            btnDifficultyLevel.setText("Nivel: " + levelName + " (" + activeRegions.size() + ") ▾");
            mapView.setCoasts(activeRegions);
        }
    }

    private static boolean isIncludedInDifficulty(int mode, String id, int level) {
        if (level >= 2) return true;
        if (mode == 2) {
            if ("nalon".equals(id) || "mino".equals(id) || "duero".equals(id)
                    || "tajo".equals(id) || "guadiana".equals(id) || "guadalquivir".equals(id)
                    || "ebro".equals(id) || "jucar".equals(id) || "segura".equals(id)) {
                return true;
            }
            if (level == 1) {
                return "navia".equals(id) || "nervion".equals(id) || "bidasoa".equals(id)
                        || "ter".equals(id) || "llobregat".equals(id) || "turia".equals(id)
                        || "sella".equals(id);
            }
            return false;
        }
        if (mode == 3) {
            if ("pirineos".equals(id) || "cantabrica".equals(id) || "iberico".equals(id)
                    || "central".equals(id) || "sierra_morena".equals(id)
                    || "penibetica".equals(id) || "teide".equals(id)) {
                return true;
            }
            if (level == 1) {
                return "galaico".equals(id) || "leon".equals(id)
                        || "vascos".equals(id) || "toledo".equals(id);
            }
            return false;
        }
        return true;
    }

    private static String formatCcaaName(String code) {
        if (code == null) return "España";
        switch (code) {
            case "andalucia": return "Andalucía";
            case "aragon": return "Aragón";
            case "asturias": return "Asturias";
            case "baleares": return "Islas Baleares";
            case "canarias": return "Islas Canarias";
            case "cantabria": return "Cantabria";
            case "castilla_leon": return "Castilla y León";
            case "castilla_mancha": return "Castilla-La Mancha";
            case "cataluna": return "Cataluña";
            case "ceuta": return "Ceuta";
            case "extremadura": return "Extremadura";
            case "galicia": return "Galicia";
            case "madrid": return "Comunidad de Madrid";
            case "melilla": return "Melilla";
            case "murcia": return "Región de Murcia";
            case "navarra": return "Navarra";
            case "pais_vasco": return "País Vasco";
            case "rioja": return "La Rioja";
            case "valencia": return "Comunidad Valenciana";
            default: return code;
        }
    }

    private void showRiverVertientePicker() {
        final String[] labels = {
                "Todas",
                "Cantábrica",
                "Atlántica",
                "Mediterránea"
        };
        final String[] ids = { null, "cantabrica", "atlantica", "mediterranea" };
        new MaterialAlertDialogBuilder(this)
                .setTitle("Elige Vertiente")
                .setItems(labels, (dialog, which) -> {
                    selectedCcaaFilter = ids[which];
                    selectedCcaaLabel = labels[which];
                    btnRiverWatershed.setText("Vertiente: " + selectedCcaaLabel + " ▾");
                    applyDifficultyAndWatershedFilter();
                    mapView.resetZoom();
                    setMode(playMode);
                })
                .show();
    }

    private void showProvinceZonePicker() {
        final String[] labels = {
                "Toda España (50)",
                "Andalucía (8)",
                "Castilla y León (9)",
                "Castilla-La Mancha (5)",
                "Galicia (4)",
                "Cataluña (4)",
                "Aragón (3)",
                "C. Valenciana (3)",
                "País Vasco (3)",
                "Extremadura (2)",
                "Islas Canarias (2)"
        };
        final String[] ids = {
                null, "andalucia", "castilla_leon", "castilla_mancha",
                "galicia", "cataluna", "aragon", "valencia",
                "pais_vasco", "extremadura", "canarias"
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle("Elige zona de Provincias")
                .setItems(labels, (dialog, which) -> {
                    selectedCcaaFilter = ids[which];
                    selectedCcaaLabel = labels[which];
                    btnProvinceZone.setText("Zona: " + selectedCcaaLabel + " ▾");
                    if (selectedCcaaFilter == null) {
                        activeRegions = new ArrayList<>(allRegions);
                    } else {
                        List<RegionItem> filtered = new ArrayList<>();
                        for (RegionItem r : allRegions) {
                            if (selectedCcaaFilter.equals(r.ccaa)) {
                                filtered.add(r);
                            }
                        }
                        activeRegions = filtered;
                    }
                    mapView.setActiveCcaaFilter(selectedCcaaFilter);
                    mapView.focusOnCcaa(selectedCcaaFilter);
                    setMode(playMode);
                })
                .show();
    }

    private void setMode(boolean isPlay) {
        this.playMode = isPlay;
        updateAmbientAudio();
        if (resultOverlay != null) {
            resultOverlay.setVisibility(View.GONE);
        }
        lastExploredItem = null;
        if (btnKnowMore != null) {
            btnKnowMore.setVisibility(View.GONE);
        }
        mapView.clearSolved();
        mapView.setShowLabels(!isPlay);

        btnModePlay.setVisibility(isPlay ? View.GONE : View.VISIBLE);
        View cardRank = findViewById(R.id.card_ranking);
        if (cardRank != null) cardRank.setVisibility(isPlay ? View.GONE : View.VISIBLE);
        if (!isPlay) refreshRankingCard();
        containerExploreTopics.setVisibility(isPlay ? View.GONE : View.VISIBLE);
        containerPlayHud.setVisibility(isPlay ? View.VISIBLE : View.GONE);

        if (!isPlay) {
            cancelCountdown();
            pausePlayTimer();
            playAccumulatedMs = 0L;
            if (soundEffects != null) soundEffects.stopPlayMusic();
            currentTarget = null;
            mapView.clearEliminated();
            mapView.setActiveCcaaFilter(selectedCcaaFilter);
            tvPromptSub.setVisibility(View.GONE);
            if (isRegionalWorld() && categoryMode == 0 && difficultyLevel < 2) {
                java.util.Set<String> activeIds = new java.util.HashSet<>();
                for (RegionItem r : activeRegions) activeIds.add(r.id);
                java.util.Set<String> muted = new java.util.HashSet<>();
                for (RegionItem r : allRegions) {
                    if (!activeIds.contains(r.id)) muted.add(r.id);
                }
                mapView.setMutedPlayIds(muted);
            } else {
                mapView.setMutedPlayIds(null);
            }
            tvPromptLabel.setText("MODO EXPLORAR");
            if (categoryMode == 2) {
                tvPromptMain.setText("Toca cualquier Río");
                tvPromptSub.setText("Pulsa sobre un río azul para ver su nombre y vertiente.");
            } else if (categoryMode == 3) {
                tvPromptMain.setText("Toca cualquier Cordillera");
                tvPromptSub.setText("Pulsa sobre un sistema montañoso para ver su nombre y pico más alto.");
            } else if (categoryMode == 4) {
                tvPromptMain.setText(isRegionalWorld() ? "Toca cualquier punto de " + getActiveSpec().getCoastLabel() : "Toca cualquier Cabo o Golfo");
                tvPromptSub.setText("Pulsa en la costa para ver su nombre.");
            } else if (categoryMode == 6) {
                tvPromptMain.setText("Toca cualquier Pico");
                tvPromptSub.setText("Pulsa en una cumbre para ver su nombre y altitud.");
            } else if (categoryMode == 7) {
                tvPromptMain.setText("Toca cualquier Isla");
                tvPromptSub.setText("Pulsa en una isla de Baleares o Canarias para ver su nombre.");
            } else if (categoryMode == 8) {
                tvPromptMain.setText(isRegionalWorld() ? "Examen Final · Reto Mixto de " + getActiveSpec().name : "Examen Final · Reto Mixto Nacional");
                tvPromptSub.setText(isRegionalWorld()
                        ? "Pulsa JUGAR para responder preguntas mezcladas de " + getActiveSpec().name + "."
                        : "Pulsa JUGAR para responder preguntas mezcladas de todos los temas de España.");
            } else if (categoryMode == 9) {
                tvPromptMain.setText("Toca cualquier Parque Nacional");
                tvPromptSub.setText("Pulsa en un pino verde para ver el Parque Nacional y su ubicación.");
            } else if (categoryMode == 5) {
                String commLabel = (homeCommunityId != null && !homeCommunityId.isEmpty())
                        ? homeCommunityId.substring(0, 1).toUpperCase() + homeCommunityId.substring(1)
                        : "tu Comunidad";
                tvPromptMain.setText("Toca cualquier punto de " + commLabel);
                tvPromptSub.setText("Pulsa en el mapa para explorar ríos, cabos, montes y ciudades.");
            } else {
                if (GeoDimension.WORLD_CONTINENTS.equals(activeWorldId)) {
                    tvPromptMain.setText("Toca cualquier Continente");
                    tvPromptSub.setText("Pulsa en el mapamundi para explorar continentes y océanos.");
                } else if (GeoDimension.WORLD_EUROPE.equals(activeWorldId)
                        || GeoDimension.WORLD_AMERICA.equals(activeWorldId)
                        || GeoDimension.WORLD_AFRICA.equals(activeWorldId)
                        || GeoDimension.WORLD_ASIA.equals(activeWorldId)
                        || GeoDimension.WORLD_OCEANIA.equals(activeWorldId)) {
                    tvPromptMain.setText("Toca cualquier País");
                    tvPromptSub.setText("Pulsa en el mapa para ver el país y su capital.");
                } else if (isAsturiasWorld()) {
                    tvPromptMain.setText("Toca cualquier Concejo");
                    tvPromptSub.setText("Pulsa en el mapa para ver el nombre del concejo.");
                } else if (isRegionalWorld()) {
                    tvPromptMain.setText("Toca cualquier Comarca");
                    tvPromptSub.setText("Pulsa en el mapa para ver el nombre de la comarca y su provincia.");
                } else {
                    tvPromptMain.setText(categoryMode == 1 ? "Toca cualquier Provincia" : "Toca cualquier Comunidad");
                    tvPromptSub.setText("Pulsa en el mapa para ver su nombre y capital.");
                }
            }
        } else {
            if (isRegionalWorld() && categoryMode == 0 && difficultyLevel < 2) {
                java.util.Set<String> activeIds = new java.util.HashSet<>();
                for (RegionItem r : activeRegions) activeIds.add(r.id);
                java.util.Set<String> muted = new java.util.HashSet<>();
                for (RegionItem r : allRegions) {
                    if (!activeIds.contains(r.id)) muted.add(r.id);
                }
                mapView.setMutedPlayIds(muted);
            } else {
                mapView.setMutedPlayIds(null);
            }
            if (categoryMode == 8) {
            int qCount = (difficultyLevel == 0) ? 10 : (difficultyLevel == 1 ? 15 : 20);
            buildExamPool(qCount);
        }
        if (categoryMode == 1) {
                selectedCcaaFilter = null;
                selectedCcaaLabel = "Toda España (50)";
                if (btnProvinceZone != null) {
                    btnProvinceZone.setText("Zona: Toda España (50) ▾");
                }
                activeRegions = new ArrayList<>(allRegions);
                mapView.setActiveCcaaFilter(null);
                mapView.resetZoom();
                if (btnResetZoom != null) {
                    btnResetZoom.setVisibility(View.GONE);
                }
            }
            pausePlayTimer();
            playAccumulatedMs = 0L;
            updateTimerLabel();
            startCountdownThenBegin();
            score = 0;
            isReviewSession = false;
            weightedScore = 0.0;
            mistakes = 0;
            maxAllowedMistakes = activeRegions.size() / 2;
            streak = 0;
            jokerUsedThisQuestion = false;
            missedNames.clear();
            missedItems.clear();
            quizQueue.clear();
            quizQueue.addAll(activeRegions);
            Collections.shuffle(quizQueue);
            pbProgress.setMax(activeRegions.size());
            pbProgress.setProgress(0);
            nextQuestion();
        }
    }

    private void nextQuestion() {
        updateScoreLabel();
        if (quizQueue.isEmpty()) {
            currentTarget = null;
            int total = Math.max(1, activeRegions.size());
            double grade = Math.max(0.0, 10.0 * Math.max(0.0, weightedScore - mistakes) / total);
            tvPromptLabel.setText("¡PARTIDA TERMINADA!");
            tvPromptMain.setText(String.format(Locale.forLanguageTag("es-ES"), "Nota: %.1f / 10", grade));
            tvPromptSub.setText("Aciertos: " + score + " · Fallos: " + mistakes);
            showResultBanner(false, grade);
            return;
        }
        currentTarget = quizQueue.remove(0);
        jokerUsedThisQuestion = false;
        hintStageThisQuestion = 0;
        mapView.clearEliminated();
        mapView.setActiveCcaaFilter(selectedCcaaFilter);
        btnHint.setText("Comodín 50%");
        if (categoryMode == 8) {
            int subCat = examItemCats.containsKey(currentTarget) ? examItemCats.get(currentTarget) : 0;
            applyExamMapLayer(subCat);
            EcosystemSpec spec = getActiveSpec();
            String subLbl = isRegionalWorld()
                    ? (subCat == 0 ? spec.getBaseLabel().toUpperCase(Locale.forLanguageTag("es-ES"))
                    : (subCat == 2 ? "RÍO"
                    : (subCat == 3 ? "CORDILLERA"
                    : (subCat == 4 ? spec.getCoastLabel().toUpperCase(Locale.forLanguageTag("es-ES"))
                    : (subCat == 6 ? "PICO" : "ISLA")))))
                    : (subCat == 0 ? "COMUNIDAD AUTÓNOMA"
                    : (subCat == 1 ? "PROVINCIA"
                    : (subCat == 2 ? "RÍO DE ESPAÑA"
                    : (subCat == 3 ? "CORDILLERA"
                    : (subCat == 4 ? "CABO O GOLFO"
                    : (subCat == 6 ? "PICO DE ESPAÑA"
                    : (subCat == 9 ? "PARQUE NACIONAL" : "ISLA DE ESPAÑA")))))));
            tvPromptLabel.setText("🎓 EXAMEN · " + subLbl);
            tvPromptMain.setText(currentTarget.name);
            tvPromptSub.setVisibility(View.GONE);
            tvPromptSub.setTextColor(Color.parseColor("#CBD5E1"));
            tvPromptSub.setText(currentTarget.capital != null ? currentTarget.capital : "");
            return;
        }
        boolean askingCap = askCapitalsMode && (categoryMode == 0 || categoryMode == 1)
                && currentTarget.capital != null && !currentTarget.capital.isEmpty();
        tvPromptLabel.setText(askingCap ? "¿DÓNDE ESTÁ LA CAPITAL...?" : "¿DÓNDE ESTÁ...?");
        tvPromptMain.setText(askingCap ? currentTarget.capital : currentTarget.name);
        tvPromptSub.setVisibility(View.GONE);
        tvPromptSub.setTextColor(Color.parseColor("#CBD5E1"));
        tvPromptSub.setText((categoryMode == 2 || categoryMode == 3) ? currentTarget.capital : "Capital: " + currentTarget.capital);
    }

    private String getSpainZoneHint(float x, float y) {
        if (y > 540f && x < 260f) return "Islas Canarias";
        if (x > 660f && y > 280f && y < 440f) return "Islas Baleares";
        String ns = (y < 210f) ? "el norte" : (y > 410f ? "el sur" : "el centro");
        String eo = (x < 280f) ? "oeste" : (x > 540f ? "este" : "");
        return eo.isEmpty() ? (ns + " de España") : (ns + "-" + eo + " de España");
    }

    private void updateAskModeButton() {
        if (btnAskMode == null) return;
        btnAskMode.setText(askCapitalsMode ? "Preguntar: Capitales ⇄" : "Preguntar: Territorios ⇄");
        int col = Color.parseColor(askCapitalsMode ? "#FACC15" : "#38BDF8");
        btnAskMode.setTextColor(col);
        btnAskMode.setStrokeColor(ColorStateList.valueOf(col));
    }

    private void onRegionTapped(RegionItem tapped) {
        if (!playMode) {
            soundEffects.playTap();
            mapView.setSelectedId(tapped.id);
            lastExploredItem = tapped;
            if (btnKnowMore != null) {
                boolean showFactBtn = !isRegionalWorld() || (factsManager != null && factsManager.hasFact(tapped, categoryMode));
                btnKnowMore.setVisibility(showFactBtn ? View.VISIBLE : View.GONE);
            }
            if (categoryMode == 2) {
                tvPromptLabel.setText("RÍO DE ESPAÑA");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText(tapped.capital);
            } else if (categoryMode == 3) {
                tvPromptLabel.setText("CORDILLERA / RELIEVE");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText(tapped.capital);
            } else if (categoryMode == 4) {
                tvPromptLabel.setText("COSTA DE ESPAÑA");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText(tapped.capital);
            } else if (categoryMode == 6) {
                tvPromptLabel.setText("PICO DE ESPAÑA");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText(tapped.capital);
            } else if (categoryMode == 7) {
                tvPromptLabel.setText("ISLA DE ESPAÑA");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText(tapped.capital);
            } else if (categoryMode == 9) {
                tvPromptLabel.setText("PARQUE NACIONAL");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText(tapped.capital);
            } else {
                tvPromptLabel.setText(categoryMode == 1 ? "PROVINCIA" : "COMUNIDAD AUTÓNOMA");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText("Capital: " + tapped.capital);
            }
            return;
        }
        if (currentTarget == null) return;
        if (mapView.isSolved(tapped.id)) return;
        if (tapped.id.equals(currentTarget.id)) {
            score++;
            weightedScore += jokerUsedThisQuestion ? 0.5 : 1.0;
            streak++;
            soundEffects.playCorrect(streak);
            mapView.triggerCorrectGlow();
            mapView.spawnFloatingScore(streak >= 2 ? "🔥 x" + streak : "+1 ⭐", Color.parseColor("#FACC15"));
            if (tvScore != null) {
                tvScore.animate().cancel();
                tvScore.setScaleX(1.26f);
                tvScore.setScaleY(1.26f);
                tvScore.animate().scaleX(1f).scaleY(1f).setDuration(260L)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(2.2f)).start();
            }
            mapView.markSolved(tapped.id);
            if (streak == 3 || streak == 5 || streak == 8 || streak == 12) {
                mapView.triggerFireworks();
                int[] streakClips = {
                        R.raw.voice_streak_1, R.raw.voice_streak_2, R.raw.voice_streak_3,
                        R.raw.voice_streak_4, R.raw.voice_streak_5, R.raw.voice_streak_6,
                        R.raw.voice_streak_7
                };
                int pick = streakClips[new java.util.Random().nextInt(streakClips.length)];
                if (pick == lastStreakVoiceId) {
                    pick = streakClips[(streak + 1) % streakClips.length];
                }
                lastStreakVoiceId = pick;
                playVoiceClip(pick);
            }
            nextQuestion();
        } else {
            mistakes++;
            streak = 0;
            if (missedNames.add(currentTarget.name)) {
                missedItems.add(currentTarget);
            }
            soundEffects.playWrong();
            mapView.triggerWrongShake();
            mapView.spawnFloatingScore("✕", Color.parseColor("#F87171"));
            if (tvPromptMain != null) {
                android.animation.ObjectAnimator.ofFloat(tvPromptMain, "translationX", 0f, -14f, 14f, -10f, 10f, -4f, 0f)
                        .setDuration(240L).start();
            }
            mapView.flashWrong(tapped.id);
            updateScoreLabel();
            if (mistakes > maxAllowedMistakes) {
                currentTarget = null;
                int total = Math.max(1, activeRegions.size());
                double grade = Math.max(0.0, 10.0 * (total - mistakes) / total);
                tvPromptLabel.setText("FIN DE LA PARTIDA");
                tvPromptMain.setText("¡PERDISTE!");
                tvPromptSub.setText("Has superado el límite de fallos para aprobar.");
                showResultBanner(true, grade);
            } else {
                String dir = directionHint(tapped, currentTarget);
                tvPromptSub.setText(playerAvatar + " Esa es " + tapped.name + ". ¡Casi, " + displayName() + "! Busca " + dir + ".");
                if ((maxAllowedMistakes - mistakes) == 2) {
                    playVoiceClip(R.raw.voice_low_lives);
                } else {
                    playDirectionVoice(dir);
                }
            }
        }
    }

    private void showResultBanner(boolean lost, double grade) {
        int elapsedSec = stopPlayTimerAndGetSeconds();
        if (soundEffects != null) soundEffects.stopPlayMusic();
        String emoji;
        String title;
        int accent;
        String extra;
        if (lost || grade < 5.0) {
            soundEffects.playGameOver();
            emoji = playerAvatar + "  💪";
            title = "¡ÁNIMO, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
            accent = Color.parseColor("#EF4444");
            extra = "Casi llegas al 5. ¡Repasa los fallos y verás cómo lo clavas!";
            playVoiceClip(R.raw.voice_try_again);
        } else {
            soundEffects.playVictory();
            ExplorerProfile ap = getActiveProfile();
            String rk = currentRankingKey();
            float prevBest = (ap != null && ap.subGrades.containsKey(rk)) ? ap.subGrades.get(rk) : -1f;
            int prevTime = (ap != null && ap.subTimes.containsKey(rk)) ? ap.subTimes.get(rk) : -1;
            boolean betterGrade = grade > prevBest + 0.005;
            boolean sameGradeFaster = (Math.abs(grade - prevBest) <= 0.005) && (prevTime <= 0 || elapsedSec < prevTime);
            boolean isNewRecord = !isReviewSession && (betterGrade || sameGradeFaster);
            if (isNewRecord && ap != null) {
                ap.subGrades.put(rk, (float) grade);
                ap.subTimes.put(rk, elapsedSec);
                if (categoryMode >= 0 && categoryMode < ap.grades.length) {
                    if (grade > ap.grades[categoryMode] + 0.005) {
                        ap.grades[categoryMode] = (float) grade;
                        ap.bestTimes[categoryMode] = elapsedSec;
                    }
                }
                saveProfiles();
                refreshCategoryMedals();
                refreshRankingCard();
            }
            if (grade < 6.0) {
                emoji = playerAvatar + "  ⭐";
                title = "¡APROBADO, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#4ADE80");
                extra = "¡Bien luchado! Has superado el mapa.";
                playVoiceClip(R.raw.voice_win_ok);
            } else if (grade < 7.0) {
                emoji = playerAvatar + "  ⭐⭐";
                title = "¡BIEN, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#38BDF8");
                extra = "¡Buen trabajo! Cada vez te lo sabes mejor.";
                playVoiceClip(R.raw.voice_win_ok);
            } else if (grade < 9.0) {
                emoji = playerAvatar + "  ⭐⭐";
                title = "¡NOTABLE, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#A78BFA");
                extra = "¡Genial! Dominas casi todo el mapa de España.";
                playVoiceClip(R.raw.voice_win_high);
            } else {
                emoji = playerAvatar + "  ⭐⭐⭐";
                title = "¡SOBRESALIENTE, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#FACC15");
                extra = "¡Eres un auténtico crack de la geografía!";
                playVoiceClip(R.raw.voice_win_high);
            }
            if (isNewRecord) {
                extra = "⭐ ¡NUEVO RÉCORD GUARDADO!\n" + extra;
            }
        }

        if (!missedItems.isEmpty()) {
            btnResultReview.setVisibility(View.VISIBLE);
            btnResultReview.setText("🔁 Repasar solo mis fallos (" + missedItems.size() + ")");
        } else {
            btnResultReview.setVisibility(View.GONE);
        }

        if (!missedNames.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            int shown = 0;
            for (String m : missedNames) {
                if (shown >= 5) break;
                if (shown > 0) sb.append(", ");
                sb.append(m);
                shown++;
            }
            if (missedNames.size() > 5) {
                sb.append(" (+").append(missedNames.size() - 5).append(")");
            }
            extra = extra + "\n\n📚 A repasar: " + sb;
        }

        tvResultEmoji.setText(emoji);
        tvResultTitle.setText(title);
        tvResultTitle.setTextColor(accent);
        cardResultBanner.setStrokeColor(accent);
        tvResultGrade.setText(String.format(Locale.forLanguageTag("es-ES"), "Nota: %.1f / 10", grade));
        if (tvResultTime != null) {
            tvResultTime.setText("⏱ Tiempo: " + formatTime(elapsedSec));
        }
        tvResultDetail.setText("Aciertos: " + score + " / " + activeRegions.size() + " · Fallos: " + mistakes + "\n" + extra);

        resultOverlay.setAlpha(0f);
        cardResultBanner.setScaleX(0.82f);
        cardResultBanner.setScaleY(0.82f);
        resultOverlay.setVisibility(View.VISIBLE);
        resultOverlay.animate().alpha(1f).setDuration(220).start();
        cardResultBanner.animate().scaleX(1f).scaleY(1f).setDuration(280).start();
    }

    private void updateScoreLabel() {
        int livesLeft = Math.max(0, (maxAllowedMistakes + 1) - mistakes);
        tvScore.setText("★ " + score + "/" + activeRegions.size() + " · ❤️ " + livesLeft + " · 🔥 " + streak);
        if (livesLeft <= 2) {
            tvScore.setTextColor(Color.parseColor("#EF4444"));
        } else if (livesLeft <= 4) {
            tvScore.setTextColor(Color.parseColor("#F59E0B"));
        } else {
            tvScore.setTextColor(Color.parseColor("#4ADE80"));
        }
        pbProgress.setProgress(score);
    }

    private final android.os.Handler countdownHandler = new android.os.Handler(android.os.Looper.getMainLooper());

    private void cancelCountdown() {
        countdownHandler.removeCallbacksAndMessages(null);
        if (countdownOverlay != null) {
            countdownOverlay.animate().cancel();
            countdownOverlay.setVisibility(View.GONE);
            countdownOverlay.setAlpha(1f);
        }
    }

    private void startCountdownThenBegin() {
        cancelCountdown();
        if (soundEffects != null) {
            soundEffects.preparePlayMusic();
        }
        if (countdownOverlay == null || tvCountdownText == null) {
            startPlayTimer();
            if (soundEffects != null) soundEffects.startPlayMusic();
            return;
        }
        final String[] labels = {"3", "2", "1", "¡YA!"};
        final int[] colors = {
                Color.parseColor("#FACC15"),
                Color.parseColor("#FB923C"),
                Color.parseColor("#F87171"),
                Color.parseColor("#4ADE80")
        };
        countdownOverlay.setAlpha(1f);
        countdownOverlay.setVisibility(View.VISIBLE);

        for (int i = 0; i < labels.length; i++) {
            final int step = i;
            countdownHandler.postDelayed(() -> {
                if (!playMode) return;
                boolean isGo = (step == labels.length - 1);
                tvCountdownText.setText(labels[step]);
                tvCountdownText.setTextColor(colors[step]);
                tvCountdownText.setScaleX(0.45f);
                tvCountdownText.setScaleY(0.45f);
                tvCountdownText.setAlpha(0f);
                tvCountdownText.animate().scaleX(1.08f).scaleY(1.08f).alpha(1f).setDuration(180).start();
                if (soundEffects != null) {
                    soundEffects.playCountdownBeep(isGo);
                }
                if (isGo) {
                    startPlayTimer();
                    if (soundEffects != null) soundEffects.startPlayMusic();
                    countdownHandler.postDelayed(() -> {
                        if (countdownOverlay != null) {
                            countdownOverlay.animate().alpha(0f).setDuration(220)
                                    .withEndAction(() -> {
                                        countdownOverlay.setVisibility(View.GONE);
                                        countdownOverlay.setAlpha(1f);
                                    }).start();
                        }
                    }, 420L);
                }
            }, step * 620L);
        }
    }

    private void startPlayTimer() {
        playAccumulatedMs = 0L;
        playResumeRealtimeMs = android.os.SystemClock.elapsedRealtime();
        timerRunning = true;
        updateTimerLabel();
        timerHandler.removeCallbacks(timerTickRunnable);
        timerHandler.postDelayed(timerTickRunnable, 500L);
    }

    private void pausePlayTimer() {
        if (timerRunning) {
            playAccumulatedMs += Math.max(0L, android.os.SystemClock.elapsedRealtime() - playResumeRealtimeMs);
            timerRunning = false;
            timerHandler.removeCallbacks(timerTickRunnable);
        }
    }

    private void resumePlayTimer() {
        if (playMode && !timerRunning && (resultOverlay == null || resultOverlay.getVisibility() != View.VISIBLE)) {
            playResumeRealtimeMs = android.os.SystemClock.elapsedRealtime();
            timerRunning = true;
            updateTimerLabel();
            timerHandler.removeCallbacks(timerTickRunnable);
            timerHandler.postDelayed(timerTickRunnable, 500L);
        }
    }

    private int stopPlayTimerAndGetSeconds() {
        pausePlayTimer();
        return (int) Math.max(1L, Math.round(playAccumulatedMs / 1000.0));
    }

    private int getCurrentElapsedSeconds() {
        long totalMs = playAccumulatedMs;
        if (timerRunning) {
            totalMs += Math.max(0L, android.os.SystemClock.elapsedRealtime() - playResumeRealtimeMs);
        }
        return (int) (totalMs / 1000L);
    }

    private void updateTimerLabel() {
        if (tvTimer != null) {
            tvTimer.setText("⏱ " + formatTime(getCurrentElapsedSeconds()));
        }
    }

    private static String formatTime(int totalSeconds) {
        int safe = Math.max(0, totalSeconds);
        int mins = safe / 60;
        int secs = safe % 60;
        return String.format(Locale.US, "%d:%02d", mins, secs);
    }

    private void showRulesDialog(boolean startAfter) {
        View overlay = findViewById(R.id.rules_overlay);
        View card = findViewById(R.id.rules_overlay_card);
        if (overlay == null) {
            if (startAfter) setMode(true);
            return;
        }
        android.widget.CheckBox cbDontShow = findViewById(R.id.cb_rules_dont_show);
        MaterialButton btnAction = findViewById(R.id.btn_rules_action);
        if (cbDontShow != null) {
            cbDontShow.setVisibility(startAfter ? View.VISIBLE : View.GONE);
            cbDontShow.setChecked(prefs.getBoolean("hide_rules_prompt", false));
        }
        if (btnAction != null) {
            btnAction.setText(startAfter ? "¡Entendido, a jugar!" : "Cerrar");
            attachAliveTouch(btnAction);
            btnAction.setOnClickListener(v -> {
                if (startAfter && cbDontShow != null && cbDontShow.isChecked()) {
                    prefs.edit().putBoolean("hide_rules_prompt", true).apply();
                }
                overlay.setVisibility(View.GONE);
                if (startAfter) setMode(true);
            });
        }
        overlay.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        showOverlayAnimated(overlay, card);
    }

    private void showInfoDialog() {
        View overlay = findViewById(R.id.info_overlay);
        View card = findViewById(R.id.info_overlay_card);
        if (overlay == null) return;
        TextView tvHeader = findViewById(R.id.tv_info_header);
        if (tvHeader != null) {
            tvHeader.setText("✦ LodeGeoQuest v" + BuildConfig.VERSION_NAME + " · Privacidad");
        }
        MaterialButton btnClose = findViewById(R.id.btn_info_close);
        if (btnClose != null) {
            attachAliveTouch(btnClose);
            btnClose.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        }
        overlay.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        showOverlayAnimated(overlay, card);
    }

    private String displayName() {
        return (playerName == null || playerName.trim().isEmpty()) ? "Usuario" : playerName.trim();
    }

    private void updateProfileButton() {
        MaterialButton chip = findViewById(R.id.btn_profile_chip);
        if (chip != null) {
            chip.setText(playerAvatar + " ¡Hola, " + displayName() + "!  ✎");
            chip.setOnClickListener(v -> showProfileDialog(false));
        }
    }

    private void showSettingsDialog() {
        View overlay = findViewById(R.id.settings_overlay);
        MaterialButton btnProfile = findViewById(R.id.btn_set_profile);
        MaterialButton btnSound = findViewById(R.id.btn_set_sound);
        MaterialButton btnVoice = findViewById(R.id.btn_set_voice);
        MaterialButton btnMusic = findViewById(R.id.btn_set_music);
        MaterialButton btnResetRanking = findViewById(R.id.btn_set_reset_ranking);
        MaterialButton btnRules = findViewById(R.id.btn_set_rules);
        MaterialButton btnWelcomeVideo = findViewById(R.id.btn_set_welcome_video);
        MaterialButton btnInfo = findViewById(R.id.btn_set_info);
        MaterialButton btnClose = findViewById(R.id.btn_set_close);

        Runnable refreshLabels = () -> {
            btnProfile.setText(playerAvatar + "  Perfil: " + displayName() + "  (editar)");
            btnSound.setText(soundEffects.isMuted() ? "Sonidos: Silenciados" : "Sonidos: Activados");
            btnSound.setTextColor(Color.parseColor(soundEffects.isMuted() ? "#94A3B8" : "#4ADE80"));
            btnVoice.setText(voiceEnabled ? "Voz guía: Activada" : "Voz guía: Desactivada");
            btnVoice.setTextColor(Color.parseColor(voiceEnabled ? "#4ADE80" : "#94A3B8"));
            if (btnMusic != null) {
                boolean musicOn = soundEffects.isMusicEnabled();
                btnMusic.setText(musicOn ? "Música al jugar: Activada" : "Música al jugar: Desactivada");
                btnMusic.setTextColor(Color.parseColor(musicOn ? "#4ADE80" : "#94A3B8"));
            }
        };
        refreshLabels.run();

        btnProfile.setOnClickListener(v -> {
            overlay.setVisibility(View.GONE);
            showProfileDialog(false);
        });
        btnSound.setOnClickListener(v -> {
            boolean nextMuted = !soundEffects.isMuted();
            soundEffects.setMuted(nextMuted);
            prefs.edit().putBoolean("sound_muted", nextMuted).apply();
            updateAmbientAudio();
            if (nextMuted && tts != null) tts.stop();
            if (!nextMuted) soundEffects.playCorrect();
            refreshLabels.run();
        });
        btnVoice.setOnClickListener(v -> {
            voiceEnabled = !voiceEnabled;
            prefs.edit().putBoolean("voice_enabled_v3", voiceEnabled).apply();
            if (!voiceEnabled && tts != null) {
                tts.stop();
            } else {
                playVoiceClip(R.raw.voice_streak_1);
            }
            refreshLabels.run();
        });
        if (btnMusic != null) {
            attachAliveTouch(btnMusic);
            btnMusic.setOnClickListener(v -> {
                boolean nextMusic = !soundEffects.isMusicEnabled();
                soundEffects.setMusicEnabled(nextMusic);
                prefs.edit().putBoolean("music_enabled_v1", nextMusic).apply();
                refreshLabels.run();
            });
        }
        if (btnResetRanking != null) {
            attachAliveTouch(btnResetRanking);
            btnResetRanking.setOnClickListener(v -> {
                for (ExplorerProfile p : profiles) {
                    for (int c = 0; c < p.grades.length; c++) {
                        p.grades[c] = -1f;
                        p.bestTimes[c] = -1;
                    }
                    p.subGrades.clear();
                    p.subTimes.clear();
                }
                prefs.edit()
                        .remove("best_grade_0").remove("best_grade_1")
                        .remove("best_grade_2").remove("best_grade_3")
                        .apply();
                saveProfiles();
                refreshRankingCard();
                overlay.setVisibility(View.GONE);
            });
        }
        if (btnRules != null) {
            attachAliveTouch(btnRules);
            btnRules.setOnClickListener(v -> {
                overlay.setVisibility(View.GONE);
                showRulesDialog(false);
            });
        }
        if (btnWelcomeVideo != null) {
            attachAliveTouch(btnWelcomeVideo);
            btnWelcomeVideo.setOnClickListener(v -> {
                overlay.setVisibility(View.GONE);
                showWelcomeVideoDialog(false);
            });
        }
        btnInfo.setOnClickListener(v -> {
            overlay.setVisibility(View.GONE);
            showInfoDialog();
        });
        btnClose.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        overlay.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        overlay.setVisibility(View.VISIBLE);
    }

    private void showWelcomeVideoDialog(boolean openProfileAfter) {
        View overlay = findViewById(R.id.welcome_video_overlay);
        VideoView videoView = findViewById(R.id.welcome_video_view);
        MaterialButton btnSkip = findViewById(R.id.btn_skip_welcome_video);
        if (overlay == null || videoView == null || btnSkip == null) {
            if (openProfileAfter && playerName.isEmpty()) {
                showProfileDialog(true);
            }
            return;
        }
        if (factsManager != null) {
            factsManager.stopAudio();
        }
        if (soundEffects != null) {
            soundEffects.onPause();
        }
        final boolean[] closed = {false};
        Runnable closeVideo = () -> {
            if (closed[0]) return;
            closed[0] = true;
            try {
                videoView.stopPlayback();
            } catch (Exception ignored) {
            }
            overlay.setVisibility(View.GONE);
            prefs.edit().putBoolean("welcome_video_seen_v1", true).apply();
            mapView.playEntranceZoom();
            if (openProfileAfter && playerName.isEmpty()) {
                mapView.postDelayed(() -> showProfileDialog(true), 250L);
            }
        };

        btnSkip.setOnClickListener(v -> closeVideo.run());
        videoView.setOnCompletionListener(mp -> closeVideo.run());
        videoView.setOnErrorListener((mp, what, extra) -> {
            closeVideo.run();
            return true;
        });

        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.welcome_video);
        videoView.setVideoURI(videoUri);
        overlay.setVisibility(View.VISIBLE);
        videoView.start();
    }

    private void showFactDialog(RegionItem item) {
        View overlay = findViewById(R.id.fact_overlay);
        if (overlay == null || item == null || factsManager == null) return;
        String formattedCcaa = (item.ccaa != null && !item.ccaa.isEmpty()) ? formatCcaaName(item.ccaa) : "";
        FactsManager.FactContent fact = factsManager.resolveFact(item, categoryMode, formattedCcaa);

        TextView tvBadge = findViewById(R.id.tv_fact_badge);
        TextView tvTitle = findViewById(R.id.tv_fact_title);
        TextView tvSub = findViewById(R.id.tv_fact_sub);
        TextView tvSummary = findViewById(R.id.tv_fact_summary);
        TextView tvHistory = findViewById(R.id.tv_fact_history);
        TextView tvCuriosity = findViewById(R.id.tv_fact_curiosity);
        MaterialButton btnClose = findViewById(R.id.btn_fact_close);

        tvBadge.setText(fact.badge);
        tvTitle.setText(fact.title);
        tvSub.setText(fact.subtitle);
        tvSummary.setText(fact.summary);
        if (tvHistory != null) {
            tvHistory.setText("🏛️ Historia: " + fact.history);
        }
        tvCuriosity.setText("💡 ¿Sabías que...? " + fact.curiosity);
        MaterialButton btnSpeak = findViewById(R.id.btn_fact_speak);
        if (btnSpeak != null) {
            if (fact.hasAudio) {
                btnSpeak.setVisibility(View.VISIBLE);
                attachAliveTouch(btnSpeak);
                btnSpeak.setOnClickListener(v -> factsManager.playAudio(fact.audioAssetPath));
            } else {
                btnSpeak.setVisibility(View.GONE);
            }
        }
        Runnable closeFact = () -> {
            factsManager.stopAudio();
            if (tts != null) tts.stop();
            overlay.setVisibility(View.GONE);
        };
        if (btnClose != null) {
            attachAliveTouch(btnClose);
            btnClose.setOnClickListener(v -> closeFact.run());
        }
        overlay.setOnClickListener(v -> closeFact.run());
        overlay.setVisibility(View.VISIBLE);
    }

    private void playVoiceClip(int rawResId) {
        if (voiceEnabled && soundEffects != null && !soundEffects.isMuted()) {
            soundEffects.playVoice(rawResId);
        }
    }

    private void playDirectionVoice(String dir) {
        if (dir == null) return;
        String d = dir.toLowerCase(Locale.ROOT);
        if (d.contains("norte")) playVoiceClip(R.raw.voice_north);
        else if (d.contains("sur")) playVoiceClip(R.raw.voice_south);
        else if (d.contains("oeste")) playVoiceClip(R.raw.voice_west);
        else if (d.contains("este")) playVoiceClip(R.raw.voice_east);
    }

    private void speak(String text) {
        if (ttsReady && tts != null && voiceEnabled && !soundEffects.isMuted()) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "atlas_guide");
        }
    }

    private static String directionHint(RegionItem from, RegionItem to) {
        float dx = to.labelX - from.labelX;
        float dy = to.labelY - from.labelY;
        double angle = Math.toDegrees(Math.atan2(dy, dx));
        if (angle >= -22.5 && angle < 22.5) return "más al este";
        if (angle >= 22.5 && angle < 67.5) return "hacia el sureste";
        if (angle >= 67.5 && angle < 112.5) return "más al sur";
        if (angle >= 112.5 && angle < 157.5) return "hacia el suroeste";
        if (angle >= 157.5 || angle < -157.5) return "más al oeste";
        if (angle >= -157.5 && angle < -112.5) return "hacia el noroeste";
        if (angle >= -112.5 && angle < -67.5) return "más al norte";
        return "hacia el noreste";
    }

    private boolean isReviewSession = false;

    private void startMissedReviewGame() {
        if (missedItems.isEmpty()) {
            setMode(true);
            return;
        }
        isReviewSession = true;
        List<RegionItem> toReview = new ArrayList<>(missedItems);
        this.playMode = true;
        updateAmbientAudio();
        resultOverlay.setVisibility(View.GONE);
        mapView.clearSolved();
        mapView.setShowLabels(false);
        btnModePlay.setVisibility(View.GONE);
        View cardRank = findViewById(R.id.card_ranking);
        if (cardRank != null) cardRank.setVisibility(View.GONE);
        containerExploreTopics.setVisibility(View.GONE);
        containerPlayHud.setVisibility(View.VISIBLE);

        activeRegions = toReview;
        score = 0;
        weightedScore = 0.0;
        mistakes = 0;
        maxAllowedMistakes = Math.max(2, activeRegions.size());
        streak = 0;
        jokerUsedThisQuestion = false;
        missedNames.clear();
        missedItems.clear();
        quizQueue.clear();
        quizQueue.addAll(activeRegions);
        Collections.shuffle(quizQueue);
        pbProgress.setMax(activeRegions.size());
        pbProgress.setProgress(0);
        playVoiceClip(R.raw.voice_review);
        nextQuestion();
    }

    private void loadProfiles() {
        profiles.clear();
        activeProfileId = prefs.getString("active_profile_id", "p_1");
        profiles.addAll(ProfileStore.load(prefs));
        ExplorerProfile active = getActiveProfile();
        if (active == null) {
            active = profiles.get(0);
            activeProfileId = active.id;
        }
        playerName = active.name;
        playerAvatar = active.avatar;
        homeCommunityId = active.homeCommunityId != null ? active.homeCommunityId : "";
        if (prefs.getString("profiles_json", null) == null) {
            saveProfiles();
        }
    }

    private void saveProfiles() {
        ProfileStore.save(prefs, profiles, activeProfileId, playerName, playerAvatar);
    }

    private ExplorerProfile getActiveProfile() {
        for (ExplorerProfile p : profiles) {
            if (p.id.equals(activeProfileId)) return p;
        }
        return profiles.isEmpty() ? null : profiles.get(0);
    }

    private String currentRankingKey() {
        String prefix = getActiveSpec().rankingPrefix;
        if (categoryMode == 0 && isRegionalWorld()) {
            boolean hasCap = GeoDimension.WORLD_EUROPE.equals(activeWorldId)
                    || GeoDimension.WORLD_AMERICA.equals(activeWorldId)
                    || GeoDimension.WORLD_AFRICA.equals(activeWorldId)
                    || GeoDimension.WORLD_ASIA.equals(activeWorldId)
                    || GeoDimension.WORLD_OCEANIA.equals(activeWorldId);
            return prefix + "0_" + (hasCap ? (askCapitalsMode ? "cap_" : "ter_") : "") + difficultyLevel;
        }
        if (categoryMode == 0 || categoryMode == 1) {
            return prefix + categoryMode + "_" + (askCapitalsMode ? "cap" : "ter");
        }
        if (categoryMode == 2 || categoryMode == 3 || categoryMode == 4 || categoryMode == 6 || categoryMode == 7 || categoryMode == 8 || categoryMode == 9) {
            return prefix + categoryMode + "_" + difficultyLevel;
        }
        return prefix + "5_0";
    }

    private void buildExamPool(int targetCount) {
        examItemCats.clear();
        examLayerCache.clear();
        if (isRegionalWorld()) {
            EcosystemSpec spec = getActiveSpec();
            String worldDir = "worlds/" + spec.id + "/";
            List<RegionItem> allBase = SpainMapData.loadFromAsset(this, spec.baseMapAsset);
            examBaseSpain = allBase;
            List<RegionItem> baseItems = new ArrayList<>();
            for (RegionItem r : allBase) {
                if (difficultyLevel >= 2
                        || (difficultyLevel == 1 && ("basic".equals(r.ccaa) || "normal".equals(r.ccaa)))
                        || (difficultyLevel == 0 && "basic".equals(r.ccaa))) {
                    baseItems.add(r);
                }
            }
            if (baseItems.isEmpty()) {
                baseItems.addAll(allBase);
            }
            List<RegionItem> rivers = new ArrayList<>();
            if (spec.hasTopic(2)) {
                List<RegionItem> riversAll = SpainMapData.loadFromAsset(this, worldDir + "rivers.json");
                int rLim = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 10 : riversAll.size());
                rivers.addAll(riversAll.subList(0, Math.min(rLim, riversAll.size())));
            }
            List<RegionItem> mnts = new ArrayList<>();
            if (spec.hasTopic(3)) {
                List<RegionItem> mntsAll = SpainMapData.loadFromAsset(this, worldDir + "mountains.json");
                int mLim = (difficultyLevel == 0) ? 5 : (difficultyLevel == 1 ? 8 : mntsAll.size());
                mnts.addAll(mntsAll.subList(0, Math.min(mLim, mntsAll.size())));
            }
            List<RegionItem> coasts = new ArrayList<>();
            if (spec.hasTopic(4)) {
                List<RegionItem> coastsAll = SpainMapData.loadFromAsset(this, worldDir + "coasts.json");
                int cLim = (difficultyLevel == 0) ? 5 : (difficultyLevel == 1 ? 8 : coastsAll.size());
                coasts.addAll(coastsAll.subList(0, Math.min(cLim, coastsAll.size())));
            }
            List<RegionItem> peaks = new ArrayList<>();
            if (spec.hasTopic(6)) {
                List<RegionItem> peaksAll = SpainMapData.loadFromAsset(this, worldDir + "peaks.json");
                int pLim = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 9 : peaksAll.size());
                peaks.addAll(peaksAll.subList(0, Math.min(pLim, peaksAll.size())));
            }

            examLayerCache.put(0, allBase);
            examLayerCache.put(2, rivers);
            examLayerCache.put(3, mnts);
            examLayerCache.put(4, coasts);
            examLayerCache.put(6, peaks);
            if (spec.hasTopic(7)) {
                List<RegionItem> islAll = SpainMapData.loadFromAsset(this, worldDir + "islands.json");
                int iLim = (difficultyLevel == 0) ? 5 : (difficultyLevel == 1 ? 8 : islAll.size());
                examLayerCache.put(7, new ArrayList<>(islAll.subList(0, Math.min(iLim, islAll.size()))));
            }

            List<Integer> catList = new ArrayList<>();
            if (spec.hasTopic(0)) catList.add(0);
            if (spec.hasTopic(2)) catList.add(2);
            if (spec.hasTopic(3)) catList.add(3);
            if (spec.hasTopic(4)) catList.add(4);
            if (spec.hasTopic(6)) catList.add(6);
            if (spec.hasTopic(7)) catList.add(7);
            int[] cats = new int[catList.size()];
            for (int i = 0; i < catList.size(); i++) cats[i] = catList.get(i);
            List<RegionItem> pool = new ArrayList<>();
            for (int cat : cats) {
                List<RegionItem> src = new ArrayList<>(cat == 0 ? baseItems : examLayerCache.get(cat));
                Collections.shuffle(src);
                int take = Math.min(src.size(), (difficultyLevel == 0 ? 3 : 5));
                for (int k = 0; k < take; k++) {
                    RegionItem it = src.get(k);
                    examItemCats.put(it, cat);
                    pool.add(it);
                }
            }
            Collections.shuffle(pool);
            activeRegions = new ArrayList<>(pool.subList(0, Math.min(targetCount, pool.size())));
            return;
        }
        if (examBaseSpain == null) examBaseSpain = SpainMapData.loadAutonomousCommunities(this);
        List<RegionItem> ccaa = examBaseSpain;
        List<RegionItem> provs = SpainMapData.loadProvinces(this);
        List<RegionItem> riversAll = SpainMapData.loadRivers(this);
        List<RegionItem> rivers = new ArrayList<>();
        for (RegionItem r : riversAll) if (isIncludedInDifficulty(2, r.id, difficultyLevel)) rivers.add(r);
        List<RegionItem> mntsAll = SpainMapData.loadMountains(this);
        List<RegionItem> mnts = new ArrayList<>();
        for (RegionItem r : mntsAll) if (isIncludedInDifficulty(3, r.id, difficultyLevel)) mnts.add(r);
        List<RegionItem> coastsAll = SpainMapData.loadCoasts(this);
        int cLim = (difficultyLevel == 0) ? 8 : (difficultyLevel == 1 ? 12 : coastsAll.size());
        List<RegionItem> coasts = new ArrayList<>(coastsAll.subList(0, Math.min(cLim, coastsAll.size())));
        List<RegionItem> peaksAll = SpainMapData.loadPeaks(this);
        int pLim = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 10 : peaksAll.size());
        List<RegionItem> peaks = new ArrayList<>(peaksAll.subList(0, Math.min(pLim, peaksAll.size())));
        List<RegionItem> islAll = SpainMapData.loadIslands(this);
        int iLim = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 9 : islAll.size());
        List<RegionItem> islands = new ArrayList<>(islAll.subList(0, Math.min(iLim, islAll.size())));
        List<RegionItem> parksAll = SpainMapData.loadParks(this);
        int pkLim = (difficultyLevel == 0) ? 6 : (difficultyLevel == 1 ? 10 : parksAll.size());
        List<RegionItem> parks = new ArrayList<>(parksAll.subList(0, Math.min(pkLim, parksAll.size())));

        examLayerCache.put(0, ccaa);
        examLayerCache.put(1, provs);
        examLayerCache.put(2, rivers);
        examLayerCache.put(3, mnts);
        examLayerCache.put(4, coasts);
        examLayerCache.put(6, peaks);
        examLayerCache.put(7, islands);
        examLayerCache.put(9, parks);

        int[] cats = {0, 1, 2, 3, 4, 6, 7, 9};
        List<RegionItem> pool = new ArrayList<>();
        for (int cat : cats) {
            List<RegionItem> src = new ArrayList<>(examLayerCache.get(cat));
            Collections.shuffle(src);
            int take = Math.min(src.size(), (difficultyLevel == 0 ? 2 : 3));
            for (int k = 0; k < take; k++) {
                RegionItem it = src.get(k);
                examItemCats.put(it, cat);
                pool.add(it);
            }
        }
        Collections.shuffle(pool);
        activeRegions = new ArrayList<>(pool.subList(0, Math.min(targetCount, pool.size())));
    }

    private void applyExamMapLayer(int subCat) {
        mapView.clearSolved();
        mapView.setRiverMode(false);
        mapView.setMountainMode(false);
        mapView.setCoastMode(false);
        mapView.setCommunityMode(false, null);
        if (subCat == 0) {
            mapView.setRegions(examLayerCache.get(0));
        } else if (subCat == 1) {
            mapView.setRegions(examLayerCache.get(1));
        } else if (subCat == 2) {
            mapView.setRegions(examBaseSpain);
            mapView.setRiverMode(true);
            mapView.setRivers(examLayerCache.get(2));
        } else if (subCat == 3) {
            mapView.setRegions(examBaseSpain);
            mapView.setMountainMode(true);
            mapView.setMountains(examLayerCache.get(3));
        } else if (subCat == 4 || subCat == 6 || subCat == 7 || subCat == 9) {
            mapView.setRegions(examBaseSpain);
            mapView.setCoastMode(true);
            mapView.setCoasts(examLayerCache.get(subCat));
        }
        mapView.resetZoom();
    }

    private String currentRankingLabel() {
        String diffName = difficultyLevel == 0 ? "Básico" : (difficultyLevel == 1 ? "Normal" : "Experto");
        String askName = askCapitalsMode ? "Capitales" : "Territorios";
        switch (categoryMode) {
            case 0: return "Comunidades (" + askName + ")";
            case 1: return "Provincias (" + askName + ")";
            case 2: return "Ríos (" + diffName + ")";
            case 3: return "Cordilleras (" + diffName + ")";
            case 4: return "Cabos y Golfos (" + diffName + ")";
            case 6: return "Picos (" + diffName + ")";
            case 7: return "Islas (" + diffName + ")";
            case 8: return "Examen Final (" + diffName + ")";
            case 9: return "Parques Nac. (" + diffName + ")";
            default: return "Mi Comunidad";
        }
    }

    private void refreshRankingCard() {
        TextView tvTitle = findViewById(R.id.tv_ranking_title);
        TextView tvBody = findViewById(R.id.tv_ranking_body);
        if (tvTitle == null || tvBody == null) return;
        final String rk = currentRankingKey();
        tvTitle.setText("🏆 Ranking · " + currentRankingLabel());

        List<ExplorerProfile> ranked = new ArrayList<>();
        for (ExplorerProfile p : profiles) {
            Float g = p.subGrades.get(rk);
            if (g != null && g >= 0f) {
                ranked.add(p);
            }
        }
        Collections.sort(ranked, (a, b) -> {
            float ga = a.subGrades.containsKey(rk) ? a.subGrades.get(rk) : -1f;
            float gb = b.subGrades.containsKey(rk) ? b.subGrades.get(rk) : -1f;
            if (Math.abs(gb - ga) > 0.005f) {
                return Float.compare(gb, ga);
            }
            int ta = a.subTimes.containsKey(rk) ? a.subTimes.get(rk) : -1;
            int tb = b.subTimes.containsKey(rk) ? b.subTimes.get(rk) : -1;
            if (ta > 0 && tb > 0) return Integer.compare(ta, tb);
            if (ta > 0) return -1;
            if (tb > 0) return 1;
            return 0;
        });
        if (ranked.isEmpty()) {
            tvBody.setText("¡Juega una partida para estrenar el podio!");
            return;
        }
        String[] medals = {"🥇", "🥈", "🥉"};
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(3, ranked.size());
        for (int i = 0; i < limit; i++) {
            ExplorerProfile p = ranked.get(i);
            if (i > 0) sb.append("\n");
            String pName = (p.name == null || p.name.trim().isEmpty()) ? "Usuario" : p.name.trim();
            float gr = p.subGrades.containsKey(rk) ? p.subGrades.get(rk) : 0f;
            int tm = p.subTimes.containsKey(rk) ? p.subTimes.get(rk) : -1;
            sb.append(medals[i]).append(" ").append(p.avatar).append(" ").append(pName)
                    .append("  ·  ").append(String.format(Locale.forLanguageTag("es-ES"), "%.1f", gr));
            if (tm > 0) {
                sb.append(" · ⏱ ").append(formatTime(tm));
            }
            if (p.id.equals(activeProfileId)) sb.append(" ★");
        }
        tvBody.setText(sb.toString());
    }

    private void showProfileDialog(boolean firstTime) {
        final String[] avatars = {"👦", "👧", "🧒", "🦸‍♂️", "🦸‍♀️", "🧑‍🚀"};
        final boolean[] creatingNew = {false};
        final int[] chosenIdx = {0};

        View overlay = findViewById(R.id.profile_overlay);
        TextView tvTitle = findViewById(R.id.tv_profile_title);
        EditText input = findViewById(R.id.et_profile_name);
        LinearLayout rowProfiles = findViewById(R.id.row_existing_profiles);
        LinearLayout row = findViewById(R.id.row_profile_avatars);
        MaterialButton btnCommunity = findViewById(R.id.btn_profile_community);
        MaterialButton btnDelete = findViewById(R.id.btn_profile_delete);
        MaterialButton btnCancel = findViewById(R.id.btn_profile_cancel);
        MaterialButton btnSave = findViewById(R.id.btn_profile_save);
        final String[] chosenCommunity = {homeCommunityId != null ? homeCommunityId : ""};

        Runnable syncCommunityBtn = () -> {
            if (btnCommunity != null) {
                String lbl = (chosenCommunity[0] == null || chosenCommunity[0].isEmpty())
                        ? "Ninguna" : getCommunityDisplayName(chosenCommunity[0]);
                btnCommunity.setText("Mi Comunidad (opcional): " + lbl + " ▾");
            }
        };
        if (btnCommunity != null) {
            attachAliveTouch(btnCommunity);
            btnCommunity.setOnClickListener(v -> {
                final String[] opts = {"Ninguna (solo España)", "Asturias (Piloto · 16 hitos)"};
                final String[] vals = {"", "asturias"};
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Elige tu Comunidad Autónoma")
                        .setItems(opts, (d2, which) -> {
                            chosenCommunity[0] = vals[which];
                            syncCommunityBtn.run();
                        })
                        .show();
            });
        }

        float d = getResources().getDisplayMetrics().density;
        final MaterialButton[] avatarBtns = new MaterialButton[avatars.length];

        Runnable syncAvatarHighlight = () -> {
            for (int j = 0; j < avatarBtns.length; j++) {
                if (avatarBtns[j] != null) {
                    avatarBtns[j].setBackgroundTintList(ColorStateList.valueOf(
                            Color.parseColor(j == chosenIdx[0] ? "#0284C7" : "#1E293B")));
                }
            }
        };

        Runnable loadActiveIntoForm = () -> {
            creatingNew[0] = false;
            tvTitle.setText(firstTime ? "Tu perfil · Atlas Vivo" : "Exploradores · Atlas Vivo");
            input.setText(playerName);
            chosenIdx[0] = 0;
            for (int i = 0; i < avatars.length; i++) {
                if (avatars[i].equals(playerAvatar)) {
                    chosenIdx[0] = i;
                    break;
                }
            }
            syncAvatarHighlight.run();
            chosenCommunity[0] = homeCommunityId != null ? homeCommunityId : "";
            syncCommunityBtn.run();
        };

        Runnable rebuildProfileChips = new Runnable() {
            @Override
            public void run() {
                if (rowProfiles == null) return;
                rowProfiles.removeAllViews();
                for (ExplorerProfile p : profiles) {
                    MaterialButton chip = new MaterialButton(MainActivity.this);
                    String pName = (p.name == null || p.name.trim().isEmpty()) ? "Usuario" : p.name.trim();
                    chip.setText(p.avatar + " " + pName);
                    chip.setTextSize(11.5f);
                    chip.setAllCaps(false);
                    chip.setInsetTop(0);
                    chip.setInsetBottom(0);
                    chip.setPadding(Math.round(10 * d), 0, Math.round(10 * d), 0);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT, Math.round(32 * d));
                    lp.setMargins(0, 0, Math.round(6 * d), 0);
                    chip.setLayoutParams(lp);
                    boolean isSel = !creatingNew[0] && p.id.equals(activeProfileId);
                    chip.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(isSel ? "#0284C7" : "#1E293B")));
                    chip.setTextColor(Color.parseColor("#F8FAFC"));
                    chip.setOnClickListener(v -> {
                        activeProfileId = p.id;
                        playerName = p.name;
                        playerAvatar = p.avatar;
                        homeCommunityId = p.homeCommunityId != null ? p.homeCommunityId : "";
                        saveProfiles();
                        updateProfileButton();
                        refreshCategoryMedals();
                        refreshRankingCard();
                        loadActiveIntoForm.run();
                        this.run();
                    });
                    rowProfiles.addView(chip);
                }
                MaterialButton addBtn = new MaterialButton(MainActivity.this);
                addBtn.setText("+ Nuevo");
                addBtn.setTextSize(11.5f);
                addBtn.setAllCaps(false);
                addBtn.setInsetTop(0);
                addBtn.setInsetBottom(0);
                addBtn.setPadding(Math.round(10 * d), 0, Math.round(10 * d), 0);
                LinearLayout.LayoutParams lpAdd = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, Math.round(32 * d));
                addBtn.setLayoutParams(lpAdd);
                addBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(creatingNew[0] ? "#16A34A" : "#334155")));
                addBtn.setTextColor(Color.parseColor("#FFFFFF"));
                addBtn.setOnClickListener(v -> {
                    creatingNew[0] = true;
                    tvTitle.setText("Nuevo explorador");
                    input.setText("");
                    input.requestFocus();
                    chosenIdx[0] = profiles.size() % avatars.length;
                    syncAvatarHighlight.run();
                    this.run();
                });
                rowProfiles.addView(addBtn);
            }
        };

        btnCancel.setText(firstTime ? "Más tarde" : "Cerrar");
        row.removeAllViews();
        for (int i = 0; i < avatars.length; i++) {
            final int idx = i;
            MaterialButton b = new MaterialButton(this);
            b.setText(avatars[i]);
            b.setTextSize(17f);
            b.setInsetTop(0);
            b.setInsetBottom(0);
            b.setPadding(0, 0, 0, 0);
            b.setMinWidth(0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round(36 * d), 1f);
            lp.setMargins(3, 0, 3, 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                chosenIdx[0] = idx;
                syncAvatarHighlight.run();
            });
            avatarBtns[i] = b;
            row.addView(b);
        }

        loadActiveIntoForm.run();
        rebuildProfileChips.run();

        if (btnDelete != null) {
            attachAliveTouch(btnDelete);
            btnDelete.setOnClickListener(v -> {
                if (profiles.size() > 1) {
                    for (int i = 0; i < profiles.size(); i++) {
                        if (profiles.get(i).id.equals(activeProfileId)) {
                            profiles.remove(i);
                            break;
                        }
                    }
                    ExplorerProfile next = profiles.get(0);
                    activeProfileId = next.id;
                    playerName = next.name;
                    playerAvatar = next.avatar;
                } else if (!profiles.isEmpty()) {
                    ExplorerProfile only = profiles.get(0);
                    only.name = "";
                    only.avatar = "👦";
                    for (int c = 0; c < 4; c++) only.grades[c] = -1f;
                    playerName = "";
                    playerAvatar = "👦";
                }
                saveProfiles();
                updateProfileButton();
                refreshRankingCard();
                loadActiveIntoForm.run();
                rebuildProfileChips.run();
            });
        }
        btnCancel.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        btnSave.setOnClickListener(v -> {
            String entered = input.getText().toString().trim();
            String avatar = avatars[chosenIdx[0]];
            if (creatingNew[0]) {
                String newId = "p_" + System.currentTimeMillis();
                ExplorerProfile np = new ExplorerProfile(newId, entered, avatar);
                np.homeCommunityId = chosenCommunity[0];
                profiles.add(np);
                activeProfileId = newId;
            } else {
                ExplorerProfile ap = getActiveProfile();
                if (ap != null) {
                    ap.name = entered;
                    ap.avatar = avatar;
                    ap.homeCommunityId = chosenCommunity[0];
                }
            }
            playerName = entered;
            playerAvatar = avatar;
            homeCommunityId = chosenCommunity[0];
            if (categoryMode == 5 && (homeCommunityId == null || homeCommunityId.isEmpty())) {
                setCategory(0);
            }
            saveProfiles();
            updateProfileButton();
            refreshCategoryMedals();
            refreshRankingCard();
            overlay.setVisibility(View.GONE);
        });

        overlay.setVisibility(View.VISIBLE);
    }
}
