package com.zeustata.mapaespana;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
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

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.zeustata.mapaespana.audio.SoundEffects;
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
    private MaterialButton btnCatCcaa;
    private MaterialButton btnCatProvinces;
    private MaterialButton btnCatRivers;
    private MaterialButton btnCatMountains;
    private MaterialButton btnProvinceZone;
    private MaterialButton btnRiverWatershed;
    private MaterialButton btnDifficultyLevel;
    private MaterialButton btnSettings;
    private MaterialButton btnResultReview;
    private MaterialButton btnResetZoom;
    private MaterialButton btnHint;
    private MaterialButton btnBackTopics;
    private View containerExploreTopics;
    private View containerPlayHud;
    private SoundEffects soundEffects;
    private SharedPreferences prefs;
    private TextView tvPromptLabel;
    private TextView tvPromptMain;
    private TextView tvPromptSub;
    private TextView tvScore;
    private ProgressBar pbProgress;
    private View resultOverlay;
    private MaterialCardView cardResultBanner;
    private TextView tvResultEmoji;
    private TextView tvResultTitle;
    private TextView tvResultGrade;
    private TextView tvResultDetail;

    private List<RegionItem> allRegions;
    private List<RegionItem> activeRegions = new ArrayList<>();
    private final List<RegionItem> quizQueue = new ArrayList<>();
    private final java.util.LinkedHashSet<String> missedNames = new java.util.LinkedHashSet<>();
    private final List<RegionItem> missedItems = new ArrayList<>();
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean voiceEnabled = true;
    private String playerName = "";
    private String playerAvatar = "👦";
    private RegionItem currentTarget = null;
    private boolean playMode = false;
    private int categoryMode = 0; // 0 = CCAA, 1 = Provincias, 2 = Ríos
    private String selectedCcaaFilter = null;
    private String selectedCcaaLabel = "Toda España (50)";
    private int score = 0;
    private double weightedScore = 0.0;
    private int mistakes = 0;
    private int maxAllowedMistakes = 9;
    private int streak = 0;
    private int difficultyLevel = 0; // 0 = Básico, 1 = Normal, 2 = Experto
    private boolean jokerUsedThisQuestion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.root_landscape);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        mapView = findViewById(R.id.spain_map_view);
        mapView.setNeighbors(SpainMapData.loadNeighbors(this));
        btnModePlay = findViewById(R.id.btn_mode_play);
        btnCatCcaa = findViewById(R.id.btn_cat_ccaa);
        btnCatProvinces = findViewById(R.id.btn_cat_provinces);
        btnCatRivers = findViewById(R.id.btn_cat_rivers);
        btnCatMountains = findViewById(R.id.btn_cat_mountains);
        btnProvinceZone = findViewById(R.id.btn_province_zone);
        btnRiverWatershed = findViewById(R.id.btn_river_watershed);
        btnDifficultyLevel = findViewById(R.id.btn_difficulty_level);
        btnSettings = findViewById(R.id.btn_settings);
        btnResultReview = findViewById(R.id.btn_result_review);
        btnResetZoom = findViewById(R.id.btn_reset_zoom);
        btnHint = findViewById(R.id.btn_hint);
        btnBackTopics = findViewById(R.id.btn_back_topics);
        containerExploreTopics = findViewById(R.id.container_explore_topics);
        containerPlayHud = findViewById(R.id.container_play_hud);
        prefs = getSharedPreferences("mapa_espana_prefs", MODE_PRIVATE);
        soundEffects = new SoundEffects(this);
        boolean isMuted = prefs.getBoolean("sound_muted", false);
        soundEffects.setMuted(isMuted);
        voiceEnabled = prefs.getBoolean("voice_enabled", true);
        playerName = prefs.getString("player_name", "");
        playerAvatar = prefs.getString("player_avatar", "👦");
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
                tts.setPitch(1.06f);
                tts.setSpeechRate(0.98f);
            }
        });
        tvPromptLabel = findViewById(R.id.tv_prompt_label);
        tvPromptMain = findViewById(R.id.tv_prompt_main);
        tvPromptSub = findViewById(R.id.tv_prompt_sub);
        tvScore = findViewById(R.id.tv_score);
        pbProgress = findViewById(R.id.pb_game_progress);
        resultOverlay = findViewById(R.id.result_overlay);
        cardResultBanner = findViewById(R.id.card_result_banner);
        tvResultEmoji = findViewById(R.id.tv_result_emoji);
        tvResultTitle = findViewById(R.id.tv_result_title);
        tvResultGrade = findViewById(R.id.tv_result_grade);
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
        tvVersion.setText("Primaria · v" + BuildConfig.VERSION_NAME);

        mapView.setOnRegionTapListener(this::onRegionTapped);
        mapView.setOnZoomStateListener(isZoomed ->
                btnResetZoom.setVisibility(isZoomed ? View.VISIBLE : View.GONE));

        btnResetZoom.setOnClickListener(v -> mapView.resetZoom());
        btnModePlay.setOnClickListener(v -> setMode(true));
        btnBackTopics.setOnClickListener(v -> setMode(false));
        btnHint.setOnClickListener(v -> {
            if (playMode && currentTarget != null) {
                if (categoryMode == 1 && selectedCcaaFilter == null) {
                    jokerUsedThisQuestion = true;
                    tvPromptSub.setText("🃏 Comodín (-50%): pertenece a " + formatCcaaName(currentTarget.ccaa));
                } else {
                    mapView.flashHint(currentTarget.id);
                    tvPromptSub.setText("💡 Mira el brillo dorado en el mapa.");
                }
            }
        });

        btnCatCcaa.setOnClickListener(v -> setCategory(0));
        btnCatProvinces.setOnClickListener(v -> setCategory(1));
        btnCatRivers.setOnClickListener(v -> setCategory(2));
        btnCatMountains.setOnClickListener(v -> setCategory(3));
        btnProvinceZone.setOnClickListener(v -> showProvinceZonePicker());
        btnRiverWatershed.setOnClickListener(v -> showRiverVertientePicker());
        btnDifficultyLevel.setOnClickListener(v -> showDifficultyPicker());

        refreshCategoryMedals();
        setCategory(0);
        if (playerName.isEmpty()) {
            mapView.postDelayed(() -> showProfileDialog(true), 450L);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundEffects != null) {
            soundEffects.release();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }

    private void refreshCategoryMedals() {
        btnCatCcaa.setText("Comunidades" + medalSuffix(0));
        btnCatProvinces.setText("Provincias" + medalSuffix(1));
        btnCatRivers.setText("Ríos" + medalSuffix(2));
        btnCatMountains.setText("Cordilleras" + medalSuffix(3));
    }

    private String medalSuffix(int cat) {
        float best = prefs.getFloat("best_grade_" + cat, -1f);
        if (best >= 9.0f) return " 🥇";
        if (best >= 7.0f) return " 🥈";
        if (best >= 5.0f) return " 🥉";
        return "";
    }

    private void setCategory(int mode) {
        this.categoryMode = mode;
        this.selectedCcaaFilter = null;
        if (mode == 1) {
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

        btnCatCcaa.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(mode == 0 ? "#0284C7" : "#1E293B")));
        btnCatCcaa.setTextColor(Color.parseColor(mode == 0 ? "#FFFFFF" : "#CBD5E1"));
        btnCatCcaa.setIconTint(ColorStateList.valueOf(Color.parseColor(mode == 0 ? "#FFFFFF" : "#CBD5E1")));
        btnCatProvinces.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(mode == 1 ? "#0284C7" : "#1E293B")));
        btnCatProvinces.setTextColor(Color.parseColor(mode == 1 ? "#FFFFFF" : "#CBD5E1"));
        btnCatProvinces.setIconTint(ColorStateList.valueOf(Color.parseColor(mode == 1 ? "#FFFFFF" : "#CBD5E1")));
        btnCatRivers.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(mode == 2 ? "#0284C7" : "#1E293B")));
        btnCatRivers.setTextColor(Color.parseColor(mode == 2 ? "#FFFFFF" : "#CBD5E1"));
        btnCatRivers.setIconTint(ColorStateList.valueOf(Color.parseColor(mode == 2 ? "#FFFFFF" : "#CBD5E1")));
        btnCatMountains.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(mode == 3 ? "#0284C7" : "#1E293B")));
        btnCatMountains.setTextColor(Color.parseColor(mode == 3 ? "#FFFFFF" : "#CBD5E1"));
        btnCatMountains.setIconTint(ColorStateList.valueOf(Color.parseColor(mode == 3 ? "#FFFFFF" : "#CBD5E1")));

        if (mode == 2) {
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
        } else {
            allRegions = (mode == 1)
                    ? SpainMapData.loadProvinces(this)
                    : SpainMapData.loadAutonomousCommunities(this);
            activeRegions = new ArrayList<>(allRegions);
            mapView.setRiverMode(false);
            mapView.setMountainMode(false);
            mapView.setRegions(allRegions);
        }
        mapView.setActiveCcaaFilter(null);
        mapView.resetZoom();
        setMode(playMode);
    }

    private void showDifficultyPicker() {
        final String[] labels = (categoryMode == 2)
                ? new String[]{"Básico (9 ríos)", "Normal (16 ríos)", "Experto (32 ríos)"}
                : new String[]{"Básico (7 relieves)", "Normal (11 relieves)", "Experto (18 relieves)"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Elige Nivel de Dificultad")
                .setItems(labels, (dialog, which) -> {
                    difficultyLevel = which;
                    applyDifficultyAndWatershedFilter();
                    mapView.resetZoom();
                    setMode(playMode);
                })
                .show();
    }

    private void applyDifficultyAndWatershedFilter() {
        String levelName = difficultyLevel == 0 ? "Básico" : (difficultyLevel == 1 ? "Normal" : "Experto");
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
        if (resultOverlay != null) {
            resultOverlay.setVisibility(View.GONE);
        }
        mapView.clearSolved();
        mapView.setShowLabels(!isPlay);

        btnModePlay.setVisibility(isPlay ? View.GONE : View.VISIBLE);
        containerExploreTopics.setVisibility(isPlay ? View.GONE : View.VISIBLE);
        containerPlayHud.setVisibility(isPlay ? View.VISIBLE : View.GONE);

        if (!isPlay) {
            currentTarget = null;
            tvPromptLabel.setText("MODO EXPLORAR");
            if (categoryMode == 2) {
                tvPromptMain.setText("Toca cualquier Río");
                tvPromptSub.setText("Pulsa sobre un río azul para ver su nombre y vertiente.");
            } else if (categoryMode == 3) {
                tvPromptMain.setText("Toca cualquier Cordillera");
                tvPromptSub.setText("Pulsa sobre un sistema montañoso para ver su nombre y pico más alto.");
            } else {
                tvPromptMain.setText(categoryMode == 1 ? "Toca cualquier Provincia" : "Toca cualquier Comunidad");
                tvPromptSub.setText("Pulsa en el mapa para ver su nombre y capital.");
            }
        } else {
            score = 0;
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
        btnHint.setText((categoryMode == 1 && selectedCcaaFilter == null) ? "Comodín (-50%)" : "Pista");
        tvPromptLabel.setText("¿DÓNDE ESTÁ...?");
        tvPromptMain.setText(currentTarget.name);
        tvPromptSub.setText((categoryMode == 2 || categoryMode == 3) ? currentTarget.capital : "Capital: " + currentTarget.capital);
    }

    private void onRegionTapped(RegionItem tapped) {
        if (!playMode) {
            soundEffects.playTap();
            mapView.setSelectedId(tapped.id);
            if (categoryMode == 2) {
                tvPromptLabel.setText("RÍO DE ESPAÑA");
                tvPromptMain.setText(tapped.name);
                tvPromptSub.setText(tapped.capital);
            } else if (categoryMode == 3) {
                tvPromptLabel.setText("CORDILLERA / RELIEVE");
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
        if (tapped.id.equals(currentTarget.id)) {
            score++;
            weightedScore += jokerUsedThisQuestion ? 0.5 : 1.0;
            streak++;
            soundEffects.playCorrect(streak);
            mapView.markSolved(tapped.id);
            if (streak == 3 || streak == 5 || streak == 8 || streak == 12) {
                speak("¡Genial, " + displayName() + "! Llevas " + streak + " seguidas.");
            }
            nextQuestion();
        } else {
            mistakes++;
            streak = 0;
            if (missedNames.add(currentTarget.name)) {
                missedItems.add(currentTarget);
            }
            soundEffects.playWrong();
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
                speak("Casi, " + displayName() + ". Busca " + dir + ".");
            }
        }
    }

    private void showResultBanner(boolean lost, double grade) {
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
            speak("Ánimo, " + displayName() + ". Repasa los fallos y lo conseguirás.");
        } else {
            soundEffects.playVictory();
            float prevBest = prefs.getFloat("best_grade_" + categoryMode, -1f);
            boolean isNewRecord = grade > prevBest;
            if (isNewRecord) {
                prefs.edit().putFloat("best_grade_" + categoryMode, (float) grade).apply();
                refreshCategoryMedals();
            }
            if (grade < 6.0) {
                emoji = playerAvatar + "  ⭐";
                title = "¡APROBADO, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#4ADE80");
                extra = "¡Bien luchado! Has superado el mapa.";
                speak("¡Muy bien, " + displayName() + "! Has aprobado.");
            } else if (grade < 7.0) {
                emoji = playerAvatar + "  ⭐⭐";
                title = "¡BIEN, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#38BDF8");
                extra = "¡Buen trabajo! Cada vez te lo sabes mejor.";
                speak("¡Buen trabajo, " + displayName() + "!");
            } else if (grade < 9.0) {
                emoji = playerAvatar + "  ⭐⭐";
                title = "¡NOTABLE, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#A78BFA");
                extra = "¡Genial! Dominas casi todo el mapa de España.";
                speak("¡Notable, " + displayName() + "! Qué crack.");
            } else {
                emoji = playerAvatar + "  ⭐⭐⭐";
                title = "¡SOBRESALIENTE, " + displayName().toUpperCase(Locale.forLanguageTag("es-ES")) + "!";
                accent = Color.parseColor("#FACC15");
                extra = "¡Eres un auténtico crack de la geografía!";
                speak("¡Sobresaliente, " + displayName() + "! ¡Eres un auténtico crack!");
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

    private void showInfoDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Atlas Vivo · Primaria v" + BuildConfig.VERSION_NAME)
                .setMessage("Aplicación educativa 100 % offline para Primaria.\n\n"
                        + "• Sin anuncios ni compras integradas.\n"
                        + "• Sin registro ni recogida de datos personales (el nombre solo se guarda en tu dispositivo).\n"
                        + "• 0 permisos del dispositivo.\n\n"
                        + "Fuentes cartográficas: datos abiertos de dominio público (Natural Earth / cartografía abierta).\n\n"
                        + "Desarrollo independiente (zeustata).")
                .setPositiveButton("Entendido", null)
                .show();
    }

    private String displayName() {
        return (playerName == null || playerName.trim().isEmpty()) ? "Explorador" : playerName.trim();
    }

    private void updateProfileButton() {
        // Perfil accesible desde el menú ⚙️ Ajustes
    }

    private void showSettingsDialog() {
        View overlay = findViewById(R.id.settings_overlay);
        MaterialButton btnProfile = findViewById(R.id.btn_set_profile);
        MaterialButton btnSound = findViewById(R.id.btn_set_sound);
        MaterialButton btnVoice = findViewById(R.id.btn_set_voice);
        MaterialButton btnInfo = findViewById(R.id.btn_set_info);
        MaterialButton btnClose = findViewById(R.id.btn_set_close);

        Runnable refreshLabels = () -> {
            btnProfile.setText(playerAvatar + "  Perfil: " + displayName() + "  (editar)");
            btnSound.setText(soundEffects.isMuted() ? "Sonidos: Silenciados" : "Sonidos: Activados");
            btnSound.setTextColor(Color.parseColor(soundEffects.isMuted() ? "#94A3B8" : "#4ADE80"));
            btnVoice.setText(voiceEnabled ? "Voz guía: Activada" : "Voz guía: Desactivada");
            btnVoice.setTextColor(Color.parseColor(voiceEnabled ? "#4ADE80" : "#94A3B8"));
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
            if (nextMuted && tts != null) tts.stop();
            if (!nextMuted) soundEffects.playCorrect();
            refreshLabels.run();
        });
        btnVoice.setOnClickListener(v -> {
            voiceEnabled = !voiceEnabled;
            prefs.edit().putBoolean("voice_enabled", voiceEnabled).apply();
            if (!voiceEnabled && tts != null) {
                tts.stop();
            } else {
                speak("¡Hola " + displayName() + "! Voz activada.");
            }
            refreshLabels.run();
        });
        btnInfo.setOnClickListener(v -> {
            overlay.setVisibility(View.GONE);
            showInfoDialog();
        });
        btnClose.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        overlay.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        overlay.setVisibility(View.VISIBLE);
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

    private void startMissedReviewGame() {
        if (missedItems.isEmpty()) {
            setMode(true);
            return;
        }
        List<RegionItem> toReview = new ArrayList<>(missedItems);
        this.playMode = true;
        resultOverlay.setVisibility(View.GONE);
        mapView.clearSolved();
        mapView.setShowLabels(false);
        btnModePlay.setVisibility(View.GONE);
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
        speak("¡Vamos a repasar tus fallos, " + displayName() + "!");
        nextQuestion();
    }

    private void showProfileDialog(boolean firstTime) {
        final String[] avatars = {"👦", "👧", "🧒", "🦸‍♂️", "🦸‍♀️", "🧑‍🚀"};
        final int[] chosenIdx = {0};
        for (int i = 0; i < avatars.length; i++) {
            if (avatars[i].equals(playerAvatar)) {
                chosenIdx[0] = i;
                break;
            }
        }

        View overlay = findViewById(R.id.profile_overlay);
        TextView tvTitle = findViewById(R.id.tv_profile_title);
        EditText input = findViewById(R.id.et_profile_name);
        LinearLayout row = findViewById(R.id.row_profile_avatars);
        MaterialButton btnCancel = findViewById(R.id.btn_profile_cancel);
        MaterialButton btnSave = findViewById(R.id.btn_profile_save);

        tvTitle.setText(firstTime ? "Tu perfil · Atlas Vivo" : "Tu perfil");
        btnCancel.setText(firstTime ? "Más tarde" : "Cancelar");
        input.setText(playerName);

        row.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        final MaterialButton[] avatarBtns = new MaterialButton[avatars.length];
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
            b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(i == chosenIdx[0] ? "#0284C7" : "#1E293B")));
            b.setOnClickListener(v -> {
                chosenIdx[0] = idx;
                for (int j = 0; j < avatarBtns.length; j++) {
                    avatarBtns[j].setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(j == idx ? "#0284C7" : "#1E293B")));
                }
            });
            avatarBtns[i] = b;
            row.addView(b);
        }

        btnCancel.setOnClickListener(v -> overlay.setVisibility(View.GONE));
        btnSave.setOnClickListener(v -> {
            playerName = input.getText().toString().trim();
            playerAvatar = avatars[chosenIdx[0]];
            prefs.edit()
                    .putString("player_name", playerName)
                    .putString("player_avatar", playerAvatar)
                    .apply();
            updateProfileButton();
            overlay.setVisibility(View.GONE);
            speak("¡Hola " + displayName() + "! Vamos a descubrir España.");
        });

        overlay.setVisibility(View.VISIBLE);
    }
}
