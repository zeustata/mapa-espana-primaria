package com.zeustata.mapaespana;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.zeustata.mapaespana.data.SpainMapData;
import com.zeustata.mapaespana.data.SpainMapData.RegionItem;
import com.zeustata.mapaespana.ui.SpainMapView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pantalla principal horizontal (móvil y tablet) del Juego Mapa de España para Primaria.
 * 100 % offline, cero publicidad, cero recogida de datos.
 */
public class MainActivity extends AppCompatActivity {

    private SpainMapView mapView;
    private MaterialButton btnModeExplore;
    private MaterialButton btnModePlay;
    private MaterialButton btnCatCcaa;
    private MaterialButton btnCatProvinces;
    private TextView tvPromptLabel;
    private TextView tvPromptMain;
    private TextView tvPromptSub;
    private TextView tvScore;
    private ProgressBar pbProgress;

    private List<RegionItem> allRegions;
    private final List<RegionItem> quizQueue = new ArrayList<>();
    private RegionItem currentTarget = null;
    private boolean playMode = false;
    private boolean isProvincesCategory = false;
    private int score = 0;
    private int mistakes = 0;
    private int streak = 0;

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
        btnModeExplore = findViewById(R.id.btn_mode_explore);
        btnModePlay = findViewById(R.id.btn_mode_play);
        btnCatCcaa = findViewById(R.id.btn_cat_ccaa);
        btnCatProvinces = findViewById(R.id.btn_cat_provinces);
        tvPromptLabel = findViewById(R.id.tv_prompt_label);
        tvPromptMain = findViewById(R.id.tv_prompt_main);
        tvPromptSub = findViewById(R.id.tv_prompt_sub);
        tvScore = findViewById(R.id.tv_score);
        pbProgress = findViewById(R.id.pb_game_progress);

        TextView tvVersion = findViewById(R.id.tv_version);
        tvVersion.setText("Primaria · v" + BuildConfig.VERSION_NAME);

        mapView.setOnRegionTapListener(this::onRegionTapped);

        findViewById(R.id.btn_reset_zoom).setOnClickListener(v -> mapView.resetZoom());
        btnModeExplore.setOnClickListener(v -> setMode(false));
        btnModePlay.setOnClickListener(v -> setMode(true));

        btnCatCcaa.setOnClickListener(v -> setCategory(false));
        btnCatProvinces.setOnClickListener(v -> setCategory(true));

        View.OnClickListener soonClick = v ->
                Toast.makeText(this, "Próximamente en siguientes versiones", Toast.LENGTH_SHORT).show();
        findViewById(R.id.btn_cat_rivers).setOnClickListener(soonClick);
        findViewById(R.id.btn_cat_mountains).setOnClickListener(soonClick);

        setCategory(false);
    }

    private void setCategory(boolean provinces) {
        this.isProvincesCategory = provinces;
        btnCatCcaa.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor(provinces ? "#1E293B" : "#0284C7")));
        btnCatCcaa.setTextColor(Color.parseColor(provinces ? "#CBD5E1" : "#FFFFFF"));
        btnCatProvinces.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor(provinces ? "#0284C7" : "#1E293B")));
        btnCatProvinces.setTextColor(Color.parseColor(provinces ? "#FFFFFF" : "#CBD5E1"));

        allRegions = provinces
                ? SpainMapData.loadProvinces(this)
                : SpainMapData.loadAutonomousCommunities(this);
        mapView.setRegions(allRegions);
        mapView.resetZoom();
        setMode(playMode);
    }

    private void setMode(boolean isPlay) {
        this.playMode = isPlay;
        mapView.clearSolved();
        mapView.setShowLabels(!isPlay);

        btnModeExplore.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor(isPlay ? "#1E293B" : "#0284C7")));
        btnModePlay.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor(isPlay ? "#16A34A" : "#1E293B")));

        if (!isPlay) {
            currentTarget = null;
            tvScore.setVisibility(View.GONE);
            pbProgress.setVisibility(View.GONE);
            tvPromptLabel.setText("MODO EXPLORAR");
            tvPromptMain.setText(isProvincesCategory ? "Toca cualquier Provincia" : "Toca cualquier Comunidad");
            tvPromptSub.setText("Pulsa en el mapa para ver su nombre y capital. Pellizca para hacer zoom.");
        } else {
            score = 0;
            mistakes = 0;
            streak = 0;
            quizQueue.clear();
            quizQueue.addAll(allRegions);
            Collections.shuffle(quizQueue);
            tvScore.setVisibility(View.VISIBLE);
            pbProgress.setVisibility(View.VISIBLE);
            pbProgress.setMax(allRegions.size());
            pbProgress.setProgress(0);
            nextQuestion();
        }
    }

    private void nextQuestion() {
        updateScoreLabel();
        if (quizQueue.isEmpty()) {
            currentTarget = null;
            tvPromptLabel.setText("¡COMPLETADO!");
            tvPromptMain.setText("¡Genial! Has terminado");
            tvPromptSub.setText("Aciertos: " + score + " · Fallos: " + mistakes + ". Pulsa «Jugar» para repetir.");
            return;
        }
        currentTarget = quizQueue.remove(0);
        tvPromptLabel.setText("¿DÓNDE ESTÁ...?");
        tvPromptMain.setText(currentTarget.name);
        tvPromptSub.setText("Capital: " + currentTarget.capital);
    }

    private void onRegionTapped(RegionItem tapped) {
        if (!playMode) {
            mapView.setSelectedId(tapped.id);
            tvPromptLabel.setText(isProvincesCategory ? "PROVINCIA" : "COMUNIDAD AUTÓNOMA");
            tvPromptMain.setText(tapped.name);
            tvPromptSub.setText("Capital: " + tapped.capital);
            return;
        }
        if (currentTarget == null) return;
        if (tapped.id.equals(currentTarget.id)) {
            score++;
            streak++;
            mapView.markSolved(tapped.id);
            nextQuestion();
        } else {
            mistakes++;
            streak = 0;
            mapView.flashWrong(tapped.id);
            tvPromptSub.setText("Esa es " + tapped.name + ". ¡Inténtalo otra vez!");
            updateScoreLabel();
        }
    }

    private void updateScoreLabel() {
        tvScore.setText("★ " + score + " / " + allRegions.size() + "  ·  🔥 " + streak + "  ·  ✕ " + mistakes);
        pbProgress.setProgress(score);
    }
}
