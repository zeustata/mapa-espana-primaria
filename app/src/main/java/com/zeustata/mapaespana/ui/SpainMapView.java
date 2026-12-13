package com.zeustata.mapaespana.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import androidx.annotation.Nullable;

import com.zeustata.mapaespana.data.SpainMapData;
import com.zeustata.mapaespana.data.SpainMapData.RegionItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mapa vectorial interactivo de España adaptado a móvil y tablet en horizontal.
 * Soporta zoom con pellizco, desplazamiento suave y detección precisa por polígono.
 */
public class SpainMapView extends View {

    public interface OnRegionTapListener {
        void onRegionTapped(RegionItem region);
    }

    public interface OnZoomStateListener {
        void onZoomStateChanged(boolean isZoomed);
    }

    private final List<RegionItem> regions = new ArrayList<>();
    private final List<List<Path>> regionPaths = new ArrayList<>();
    private final List<RegionItem> neighbors = new ArrayList<>();
    private final List<List<Path>> neighborPaths = new ArrayList<>();
    private List<RegionItem> riverItems = new ArrayList<>();
    private final List<Path> riverPaths = new ArrayList<>();
    private final List<float[]> riverSmoothPts = new ArrayList<>();
    private boolean riverMode = false;
    private List<RegionItem> mountainItems = new ArrayList<>();
    private final List<Path> mountainPaths = new ArrayList<>();
    private final List<Path> mountainLitPolys = new ArrayList<>();
    private final List<Path> mountainShadePolys = new ArrayList<>();
    private boolean mountainMode = false;
    private List<RegionItem> coastItems = new ArrayList<>();
    private boolean coastMode = false;
    private List<RegionItem> communityItems = new ArrayList<>();
    private final List<float[]> communityRiverSmoothPts = new ArrayList<>();
    private final List<Path> communityRiverPaths = new ArrayList<>();
    private boolean communityMode = false;
    private String communityCcaaId = null;
    private float communityBaseScale = 1.0f;
    private float communityBasePanX = 0f;
    private float communityBasePanY = 0f;
    private final Set<String> solvedIds = new HashSet<>();
    private final List<Path> ccaaOutlinePaths = new ArrayList<>();
    private final Paint ccaaGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ccaaLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Set<String> eliminatedIds = new HashSet<>();
    private final List<BurstParticle> particles = new ArrayList<>();
    private final List<SolvedLabelAnim> solvedLabelAnims = new ArrayList<>();
    private long lastAnimMs = 0L;
    private String selectedId = null;
    private String wrongId = null;
    private String hintId = null;
    private long hintEndMs = 0L;
    private String activeCcaaFilter = null;
    private final Set<String> mutedPlayIds = new HashSet<>();

    public void setMutedPlayIds(Set<String> ids) {
        mutedPlayIds.clear();
        if (ids != null) mutedPlayIds.addAll(ids);
        invalidate();
    }
    private boolean showLabels = true;
    private boolean lastReportedZoomed = false;
    private OnZoomStateListener zoomStateListener;
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tapRipplePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ambientPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ambientSailPath = new Path();
    private final Path ambientCloudPath = new Path();
    public static final int SEA_ALL = 0;
    public static final int SEA_NORTH_ONLY = 1;
    public static final int SEA_NONE = 2;
    private int seaMode = SEA_ALL;
    private final Path ambientPlanePath = new Path();
    private long wrongShakeStartMs = 0L;
    private long correctGlowStartMs = 0L;
    // Mascota interactiva ("Globi")
    private int mascotMood = 0; // 0=idle, 1=happy, 2=oops, 3=celebrate
    private long mascotMoodUntilMs = 0L;
    // Fuegos artificiales / confeti en rachas y final de partida
    private final float[][] fireworks = new float[36][7]; // x, y, vx, vy, color, size, life
    private boolean fireworksActive = false;
    private final Paint floatTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint floatTextShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float tapRippleX = -1f;
    private float tapRippleY = -1f;
    private long tapRippleStartMs = 0L;
    private String floatText = null;
    private int floatTextColor = Color.YELLOW;
    private float floatTextX = -1f;
    private float floatTextY = -1f;
    private long floatTextStartMs = 0L;

    private static final class BurstParticle {
        float x, y, vx, vy, life, size;
        int color;
    }

    private static final class SolvedLabelAnim {
        String text;
        float x, y;
        long startMs;
    }

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint seaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boxStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint africaFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint africaStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint neighborLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint seaWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint coastHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint coastBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint seaLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint compassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint compassTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint capitalDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint riverHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint riverLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint riverFlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint physicalBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mountainBandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mountainPeakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mountainSnowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wavePath = new Path();
    private final List<Shader> regionShaders = new ArrayList<>();
    private Shader seaShader = null;
    private Shader physicalLandShader = null;
    private float seaPhase = 0f;
    private boolean seaAnimRunning = false;
    private final Runnable seaTicker = new Runnable() {
        @Override
        public void run() {
            if (!seaAnimRunning) return;
            seaPhase += 0.045f;
            if (seaPhase > 628.3185f) seaPhase -= 628.3185f;
            invalidate();
            postDelayed(this, 50L);
        }
    };
    private final Paint bubbleBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubbleStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubbleTitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubbleSubPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint oceanFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint oceanDashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path oceanTempPath = new Path();

    private final Matrix viewMatrix = new Matrix();
    private final Matrix inverseMatrix = new Matrix();
    private float baseScale = 1f;
    private float userScale = 1f;
    private float panX = 0f;
    private float panY = 0f;
    private int rightInsetPx = 0;

    public void setRightInsetPx(int px) {
        if (this.rightInsetPx != px) {
            this.rightInsetPx = Math.max(0, px);
            invalidate();
        }
    }

    private ScaleGestureDetector scaleDetector;
    private float downX, downY, lastX, lastY;
    private boolean isDragging = false;
    private OnRegionTapListener tapListener;

    public SpainMapView(Context context) {
        super(context);
        init(context);
    }

    public SpainMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        fillPaint.setStyle(Paint.Style.FILL);

        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setColor(Color.parseColor("#380F172A"));

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setColor(Color.parseColor("#260284C7"));
        gridPaint.setStrokeWidth(1.0f);

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(Color.parseColor("#FFFFFF"));
        strokePaint.setStrokeWidth(1.6f);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        labelPaint.setColor(Color.parseColor("#0F172A"));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(13f);
        labelPaint.setFakeBoldText(true);

        labelHaloPaint.setStyle(Paint.Style.STROKE);
        labelHaloPaint.setColor(Color.parseColor("#F0FFFFFF"));
        labelHaloPaint.setStrokeWidth(4.0f);
        labelHaloPaint.setTextAlign(Paint.Align.CENTER);
        labelHaloPaint.setTextSize(13f);
        labelHaloPaint.setFakeBoldText(true);

        boxPaint.setStyle(Paint.Style.FILL);
        boxPaint.setColor(Color.parseColor("#99E0F2FE"));

        boxStrokePaint.setStyle(Paint.Style.STROKE);
        boxStrokePaint.setColor(Color.parseColor("#800284C7"));
        boxStrokePaint.setStrokeWidth(1.8f);

        africaFillPaint.setStyle(Paint.Style.FILL);
        africaFillPaint.setColor(Color.parseColor("#E2E8F0"));
        africaStrokePaint.setStyle(Paint.Style.STROKE);
        africaStrokePaint.setColor(Color.parseColor("#94A3B8"));
        africaStrokePaint.setStrokeWidth(1.4f);

        neighborLabelPaint.setColor(Color.parseColor("#64748B"));
        neighborLabelPaint.setTextAlign(Paint.Align.CENTER);
        neighborLabelPaint.setTextSize(13f);
        neighborLabelPaint.setLetterSpacing(0.14f);
        neighborLabelPaint.setFakeBoldText(true);

        seaWavePaint.setStyle(Paint.Style.STROKE);
        seaWavePaint.setStrokeCap(Paint.Cap.ROUND);
        seaWavePaint.setStrokeWidth(1.8f);

        coastHaloPaint.setStyle(Paint.Style.STROKE);
        coastHaloPaint.setStrokeJoin(Paint.Join.ROUND);
        coastHaloPaint.setStrokeCap(Paint.Cap.ROUND);

        coastBorderPaint.setStyle(Paint.Style.STROKE);
        coastBorderPaint.setColor(Color.parseColor("#800369A1"));
        coastBorderPaint.setStrokeWidth(3.2f);
        coastBorderPaint.setStrokeJoin(Paint.Join.ROUND);

        seaLabelPaint.setColor(Color.parseColor("#8A0369A1"));
        seaLabelPaint.setTextAlign(Paint.Align.CENTER);
        seaLabelPaint.setTextSize(14f);
        seaLabelPaint.setLetterSpacing(0.16f);
        seaLabelPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.ITALIC));

        compassPaint.setStyle(Paint.Style.FILL);
        compassTextPaint.setColor(Color.parseColor("#0C4A6E"));
        compassTextPaint.setTextAlign(Paint.Align.CENTER);
        compassTextPaint.setTextSize(11f);
        compassTextPaint.setFakeBoldText(true);

        capitalDotPaint.setStyle(Paint.Style.FILL);

        physicalLandShader = new LinearGradient(
                140f, 60f, 820f, 580f,
                new int[]{
                        Color.parseColor("#CFEAD0"),
                        Color.parseColor("#EFE5C6"),
                        Color.parseColor("#D8EED2")
                },
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP
        );

        riverHaloPaint.setStyle(Paint.Style.STROKE);
        riverHaloPaint.setColor(Color.parseColor("#0369A1"));
        riverHaloPaint.setStrokeWidth(6.8f);
        riverHaloPaint.setStrokeCap(Paint.Cap.ROUND);
        riverHaloPaint.setStrokeJoin(Paint.Join.ROUND);

        riverLinePaint.setStyle(Paint.Style.STROKE);
        riverLinePaint.setColor(Color.parseColor("#38BDF8"));
        riverLinePaint.setStrokeWidth(3.0f);
        riverLinePaint.setStrokeCap(Paint.Cap.ROUND);
        riverLinePaint.setStrokeJoin(Paint.Join.ROUND);

        riverFlowPaint.setStyle(Paint.Style.STROKE);
        riverFlowPaint.setColor(Color.parseColor("#CCFFFFFF"));
        riverFlowPaint.setStrokeWidth(1.6f);
        riverFlowPaint.setStrokeCap(Paint.Cap.ROUND);
        riverFlowPaint.setStrokeJoin(Paint.Join.ROUND);

        physicalBorderPaint.setStyle(Paint.Style.STROKE);
        physicalBorderPaint.setColor(Color.parseColor("#4D64748B"));
        physicalBorderPaint.setStrokeWidth(0.9f);

        bubbleBgPaint.setStyle(Paint.Style.FILL);
        bubbleBgPaint.setColor(Color.parseColor("#EB0F172A"));

        bubbleStrokePaint.setStyle(Paint.Style.STROKE);
        bubbleStrokePaint.setColor(Color.parseColor("#38BDF8"));
        bubbleStrokePaint.setStrokeWidth(2.2f);

        bubbleTitlePaint.setColor(Color.parseColor("#F8FAFC"));
        bubbleTitlePaint.setTextAlign(Paint.Align.CENTER);
        bubbleTitlePaint.setTextSize(16f);
        bubbleTitlePaint.setFakeBoldText(true);

        bubbleSubPaint.setColor(Color.parseColor("#7DD3FC"));
        bubbleSubPaint.setTextAlign(Paint.Align.CENTER);
        bubbleSubPaint.setTextSize(12f);

        oceanFillPaint.setStyle(Paint.Style.FILL);
        oceanDashPaint.setStyle(Paint.Style.STROKE);
        oceanDashPaint.setStrokeWidth(2.0f);
        oceanDashPaint.setColor(Color.argb(175, 255, 255, 255));
        oceanDashPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{10f, 7f}, 0f));

        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                float oldScale = userScale;
                float newScale;
                if (communityMode) {
                    float minS = Math.max(1.0f, communityBaseScale);
                    float maxS = Math.max(6.5f, minS * 1.8f);
                    newScale = Math.max(minS, Math.min(maxS, oldScale * detector.getScaleFactor()));
                } else {
                    newScale = Math.max(1.0f, Math.min(5.5f, oldScale * detector.getScaleFactor()));
                }
                float ratio = (oldScale > 0f) ? (newScale / oldScale) : 1f;
                userScale = newScale;
                if (communityMode && userScale <= Math.max(1.0f, communityBaseScale) + 0.02f) {
                    panX = communityBasePanX;
                    panY = communityBasePanY;
                } else if (!communityMode && userScale <= 1.02f) {
                    panX = 0f;
                    panY = 0f;
                } else if (Math.abs(ratio - 1f) > 0.0001f) {
                    float usableW = Math.max(200f, getWidth() - rightInsetPx);
                    float cx = usableW * 0.5f;
                    float cy = getHeight() * 0.5f;
                    float fx = detector.getFocusX();
                    float fy = detector.getFocusY();
                    panX = (fx - cx) - ((fx - cx) - panX) * ratio;
                    panY = (fy - cy) - ((fy - cy) - panY) * ratio;
                }
                invalidate();
                return true;
            }
        });
    }

    private boolean spainDecorations = true;
    private String customTopSeaLabel = null;

    public void setSpainDecorations(boolean enabled) {
        this.spainDecorations = enabled;
        invalidate();
    }

    public void setCustomTopSeaLabel(String label) {
        this.customTopSeaLabel = label;
        invalidate();
    }

    public void setNeighbors(List<RegionItem> items) {
        neighbors.clear();
        neighborPaths.clear();
        if (items != null) {
            neighbors.addAll(items);
            for (RegionItem item : items) {
                List<Path> paths = new ArrayList<>();
                for (float[] poly : item.polygons) {
                    Path p = new Path();
                    if (poly.length >= 4) {
                        p.moveTo(poly[0], poly[1]);
                        for (int i = 2; i + 1 < poly.length; i += 2) {
                            p.lineTo(poly[i], poly[i + 1]);
                        }
                        p.close();
                    }
                    paths.add(p);
                }
                neighborPaths.add(paths);
            }
        }
        invalidate();
    }

    public void setRegions(List<RegionItem> items) {
        regions.clear();
        regionPaths.clear();
        regionShaders.clear();
        if (items != null) {
            regions.addAll(items);
            for (RegionItem item : items) {
                List<Path> paths = new ArrayList<>();
                for (float[] poly : item.polygons) {
                    Path p = new Path();
                    if (poly.length >= 4) {
                        p.moveTo(poly[0], poly[1]);
                        for (int i = 2; i + 1 < poly.length; i += 2) {
                            p.lineTo(poly[i], poly[i + 1]);
                        }
                        p.close();
                    }
                    paths.add(p);
                }
                regionPaths.add(paths);
                int light = blendWithWhite(item.colorHex, 0.24f);
                int dark = blendWithBlack(item.colorHex, 0.14f);
                regionShaders.add(new LinearGradient(
                        item.labelX - 80f, item.labelY - 80f,
                        item.labelX + 80f, item.labelY + 80f,
                        light, dark, Shader.TileMode.CLAMP
                ));
            }
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            seaShader = new LinearGradient(
                    0f, 0f, w, h,
                    new int[]{
                            Color.parseColor("#CBEBFC"),
                            Color.parseColor("#93D5F8"),
                            Color.parseColor("#5BBCEB")
                    },
                    null,
                    Shader.TileMode.CLAMP
            );
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startSeaAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopSeaAnimation();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            startSeaAnimation();
        } else {
            stopSeaAnimation();
        }
    }

    private void startSeaAnimation() {
        if (!seaAnimRunning) {
            seaAnimRunning = true;
            removeCallbacks(seaTicker);
            postDelayed(seaTicker, 50L);
        }
    }

    private void stopSeaAnimation() {
        seaAnimRunning = false;
        removeCallbacks(seaTicker);
    }

    public void setOnRegionTapListener(OnRegionTapListener listener) {
        this.tapListener = listener;
    }

    public void setShowLabels(boolean show) {
        this.showLabels = show;
        invalidate();
    }

    public void setSelectedId(String id) {
        this.selectedId = id;
        invalidate();
    }

    public void setCcaaOutlines(List<RegionItem> ccaaItems) {
        ccaaOutlinePaths.clear();
        if (ccaaItems != null) {
            for (RegionItem item : ccaaItems) {
                if ("canarias".equals(item.id)) continue;
                for (float[] pts : item.polygons) {
                    if (pts.length < 6) continue;
                    Path p = new Path();
                    p.moveTo(pts[0], pts[1]);
                    for (int i = 2; i < pts.length; i += 2) {
                        p.lineTo(pts[i], pts[i + 1]);
                    }
                    p.close();
                    ccaaOutlinePaths.add(p);
                }
            }
        }
        ccaaGlowPaint.setStyle(Paint.Style.STROKE);
        ccaaGlowPaint.setStrokeJoin(Paint.Join.ROUND);
        ccaaGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        ccaaLinePaint.setStyle(Paint.Style.STROKE);
        ccaaLinePaint.setStrokeJoin(Paint.Join.ROUND);
        ccaaLinePaint.setStrokeCap(Paint.Cap.ROUND);
        invalidate();
    }

    private static int lerpColor(int a, int b, float t) {
        float c = Math.max(0f, Math.min(1f, t));
        int ar = Color.red(a), ag = Color.green(a), ab = Color.blue(a);
        int br = Color.red(b), bg = Color.green(b), bb = Color.blue(b);
        return Color.rgb(
                Math.round(ar + (br - ar) * c),
                Math.round(ag + (bg - ag) * c),
                Math.round(ab + (bb - ab) * c)
        );
    }

    public boolean isSolved(String id) {
        return id != null && solvedIds.contains(id);
    }

    public void markSolved(String id) {
        solvedIds.add(id);
        spawnCelebration(id);
        invalidate();
    }

    private void spawnCelebration(String id) {
        RegionItem target = null;
        List<RegionItem> source = communityMode ? communityItems : (coastMode ? coastItems : (mountainMode ? mountainItems : (riverMode ? riverItems : regions)));
        for (RegionItem r : source) {
            if (r.id.equals(id)) { target = r; break; }
        }
        if (target == null) return;
        int[] cols = {0xFFFACC15, 0xFF4ADE80, 0xFF38BDF8, 0xFFF472B6, 0xFFFFFFFF};
        for (int i = 0; i < 18; i++) {
            double ang = (Math.PI * 2.0 * i) / 18.0 + (i % 3) * 0.12;
            float spd = 55f + (i % 4) * 28f;
            BurstParticle p = new BurstParticle();
            p.x = target.labelX;
            p.y = target.labelY;
            p.vx = (float) Math.cos(ang) * spd;
            p.vy = (float) Math.sin(ang) * spd - 20f;
            p.life = 1.0f;
            p.size = 4.5f + (i % 3) * 2.2f;
            p.color = cols[i % cols.length];
            particles.add(p);
        }
        SolvedLabelAnim anim = new SolvedLabelAnim();
        anim.text = target.name;
        anim.x = target.labelX;
        anim.y = target.labelY;
        anim.startMs = System.currentTimeMillis();
        solvedLabelAnims.add(anim);
        lastAnimMs = System.currentTimeMillis();
        postInvalidateOnAnimation();
    }

    public void clearSolved() {
        solvedIds.clear();
        solvedLabelAnims.clear();
        eliminatedIds.clear();
        selectedId = null;
        wrongId = null;
        hintId = null;
        hintEndMs = 0L;
        invalidate();
    }

    public void setEliminatedIds(Set<String> ids) {
        eliminatedIds.clear();
        if (ids != null) eliminatedIds.addAll(ids);
        invalidate();
    }

    public void clearEliminated() {
        if (!eliminatedIds.isEmpty()) {
            eliminatedIds.clear();
            invalidate();
        }
    }

    public void setOnZoomStateListener(OnZoomStateListener listener) {
        this.zoomStateListener = listener;
    }

    public void flashHint(String id) {
        this.hintId = id;
        this.hintEndMs = System.currentTimeMillis() + 1800L;
        postInvalidateOnAnimation();
    }

    public void flashWrong(String id) {
        this.wrongId = id;
        invalidate();
        postDelayed(() -> {
            if (id.equals(wrongId)) {
                wrongId = null;
                invalidate();
            }
        }, 550);
    }

    public void setRivers(List<RegionItem> rivers) {
        this.riverItems = rivers != null ? rivers : new ArrayList<>();
        this.riverPaths.clear();
        this.riverSmoothPts.clear();
        for (RegionItem item : this.riverItems) {
            Path p = new Path();
            float[] smooth = new float[0];
            if (!item.polygons.isEmpty()) {
                smooth = buildSmoothCurve(item.polygons.get(0), 6);
                int count = smooth.length / 2;
                if (count >= 2) {
                    p.moveTo(smooth[0], smooth[1]);
                    for (int k = 1; k < count; k++) {
                        p.lineTo(smooth[k * 2], smooth[k * 2 + 1]);
                    }
                }
            }
            this.riverPaths.add(p);
            this.riverSmoothPts.add(smooth);
        }
        invalidate();
    }

    public void setRiverMode(boolean enabled) {
        this.riverMode = enabled;
        if (enabled) { this.mountainMode = false; this.coastMode = false; this.communityMode = false; }
        invalidate();
    }

    public void setMountains(List<RegionItem> mountains) {
        this.mountainItems = mountains != null ? mountains : new ArrayList<>();
        this.mountainPaths.clear();
        this.mountainLitPolys.clear();
        this.mountainShadePolys.clear();
        for (RegionItem item : this.mountainItems) {
            Path ridge = new Path();
            Path litPoly = new Path();
            Path shadePoly = new Path();
            if (!item.polygons.isEmpty()) {
                float[] smooth = buildSmoothCurve(item.polygons.get(0), 6);
                int count = smooth.length / 2;
                if (count >= 2) {
                    boolean isHigh = "high".equals(item.ccaa);
                    boolean isValley = "valley".equals(item.ccaa);
                    float maxHalfW = isValley ? 12.5f : (isHigh ? 11.5f : 8.5f);

                    ridge.moveTo(smooth[0], smooth[1]);
                    for (int k = 1; k < count; k++) {
                        ridge.lineTo(smooth[k * 2], smooth[k * 2 + 1]);
                    }

                    // Generar laderas orgánicas iluminada (noroeste) y sombreada (sureste) afinadas a punta en los extremos
                    float[] leftX = new float[count];
                    float[] leftY = new float[count];
                    float[] rightX = new float[count];
                    float[] rightY = new float[count];
                    for (int k = 0; k < count; k++) {
                        float t = (count > 1) ? k / (float) (count - 1) : 0.5f;
                        // Perfil orgánico en huso con ligera ondulación de sierra
                        float envelope = (float) Math.pow(Math.sin(Math.PI * t), 0.75);
                        float ripple = isValley ? 1f : (0.86f + 0.14f * (float) Math.sin(t * Math.PI * 5.0));
                        float halfW = maxHalfW * envelope * ripple;

                        int prev = Math.max(0, k - 1);
                        int next = Math.min(count - 1, k + 1);
                        float tx = smooth[next * 2] - smooth[prev * 2];
                        float ty = smooth[next * 2 + 1] - smooth[prev * 2 + 1];
                        float len = (float) Math.hypot(tx, ty);
                        if (len < 0.001f) len = 1f;
                        float nx = -ty / len;
                        float ny = tx / len;
                        // Asegurar que "left" apunte hacia el noroeste (iluminado) y "right" hacia el sureste (sombra)
                        if (nx + ny > 0f) {
                            nx = -nx;
                            ny = -ny;
                        }
                        leftX[k] = smooth[k * 2] + nx * halfW;
                        leftY[k] = smooth[k * 2 + 1] + ny * halfW;
                        rightX[k] = smooth[k * 2] - nx * halfW;
                        rightY[k] = smooth[k * 2 + 1] - ny * halfW;
                    }

                    litPoly.moveTo(smooth[0], smooth[1]);
                    for (int k = 1; k < count; k++) litPoly.lineTo(leftX[k], leftY[k]);
                    for (int k = count - 1; k >= 0; k--) litPoly.lineTo(smooth[k * 2], smooth[k * 2 + 1]);
                    litPoly.close();

                    shadePoly.moveTo(smooth[0], smooth[1]);
                    for (int k = 1; k < count; k++) shadePoly.lineTo(rightX[k], rightY[k]);
                    for (int k = count - 1; k >= 0; k--) shadePoly.lineTo(smooth[k * 2], smooth[k * 2 + 1]);
                    shadePoly.close();
                }
            }
            this.mountainPaths.add(ridge);
            this.mountainLitPolys.add(litPoly);
            this.mountainShadePolys.add(shadePoly);
        }
        invalidate();
    }

    private static float[] buildSmoothCurve(float[] pts, int stepsPerSeg) {
        int n = pts.length / 2;
        if (n < 3) return pts;
        int totalPts = (n - 1) * stepsPerSeg + 1;
        float[] out = new float[totalPts * 2];
        int idx = 0;
        for (int i = 0; i < n - 1; i++) {
            int i0 = Math.max(0, i - 1);
            int i1 = i;
            int i2 = i + 1;
            int i3 = Math.min(n - 1, i + 2);
            float x0 = pts[i0 * 2], y0 = pts[i0 * 2 + 1];
            float x1 = pts[i1 * 2], y1 = pts[i1 * 2 + 1];
            float x2 = pts[i2 * 2], y2 = pts[i2 * 2 + 1];
            float x3 = pts[i3 * 2], y3 = pts[i3 * 2 + 1];
            for (int s = 0; s < stepsPerSeg; s++) {
                float t = s / (float) stepsPerSeg;
                float t2 = t * t;
                float t3 = t2 * t;
                float x = 0.5f * ((2f * x1) + (-x0 + x2) * t + (2f * x0 - 5f * x1 + 4f * x2 - x3) * t2 + (-x0 + 3f * x1 - 3f * x2 + x3) * t3);
                float y = 0.5f * ((2f * y1) + (-y0 + y2) * t + (2f * y0 - 5f * y1 + 4f * y2 - y3) * t2 + (-y0 + 3f * y1 - 3f * y2 + y3) * t3);
                out[idx++] = x;
                out[idx++] = y;
            }
        }
        out[idx++] = pts[(n - 1) * 2];
        out[idx] = pts[(n - 1) * 2 + 1];
        return out;
    }

    public void setMountainMode(boolean enabled) {
        this.mountainMode = enabled;
        if (enabled) { this.riverMode = false; this.coastMode = false; this.communityMode = false; }
        invalidate();
    }

    public void setCoasts(List<RegionItem> coasts) {
        this.coastItems = coasts != null ? coasts : new ArrayList<>();
        invalidate();
    }

    public void setCoastMode(boolean enabled) {
        this.coastMode = enabled;
        if (enabled) { this.riverMode = false; this.mountainMode = false; this.communityMode = false; }
        invalidate();
    }

    public void setCommunityItems(List<RegionItem> items) {
        this.communityItems = items != null ? items : new ArrayList<>();
        communityRiverSmoothPts.clear();
        communityRiverPaths.clear();
        for (RegionItem item : this.communityItems) {
            if ("river".equals(item.ccaa) && !item.polygons.isEmpty() && item.polygons.get(0).length >= 4) {
                float[] smooth = buildSmoothCurve(item.polygons.get(0), 6);
                communityRiverSmoothPts.add(smooth);
                Path rp = new Path();
                rp.moveTo(smooth[0], smooth[1]);
                for (int k = 2; k < smooth.length; k += 2) {
                    rp.lineTo(smooth[k], smooth[k + 1]);
                }
                communityRiverPaths.add(rp);
            } else {
                communityRiverSmoothPts.add(new float[0]);
                communityRiverPaths.add(new Path());
            }
        }
        invalidate();
    }

    public void setCommunityMode(boolean enabled, String ccaaId) {
        this.communityMode = enabled;
        this.communityCcaaId = ccaaId;
        if (enabled) {
            this.riverMode = false;
            this.mountainMode = false;
            this.coastMode = false;
        }
        invalidate();
    }

    public void focusOnCommunityById(String ccaaId) {
        if (ccaaId == null || ccaaId.isEmpty()) {
            resetZoom();
            return;
        }
        Runnable task = () -> {
            float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
            float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            for (RegionItem item : regions) {
                if (!ccaaId.equals(item.id)) continue;
                for (float[] poly : item.polygons) {
                    for (int i = 0; i < poly.length; i += 2) {
                        if (poly[i] < minX) minX = poly[i];
                        if (poly[i] > maxX) maxX = poly[i];
                        if (poly[i + 1] < minY) minY = poly[i + 1];
                        if (poly[i + 1] > maxY) maxY = poly[i + 1];
                    }
                }
            }
            if (minX >= maxX || minY >= maxY) {
                resetZoom();
                return;
            }
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float pad = 8f;
            float cropLeft = 4f;
            float cropTop = 18f;
            float cropW = 866f;
            float cropH = 662f;
            float availW = Math.max(120f, w - rightInsetPx - pad * 2f);
            float bs = Math.min(availW / cropW, (h - pad * 2f) / cropH);
            float bw = Math.max(60f, maxX - minX);
            float bh = Math.max(40f, maxY - minY);
            float scaleX = cropW / (bw * 1.16f);
            float scaleY = cropH / (bh * 1.24f);
            userScale = Math.max(2.0f, Math.min(6.0f, Math.min(scaleX, scaleY)));
            float cx = (minX + maxX) * 0.5f;
            float cy = (minY + maxY) * 0.5f;
            panX = ((cropLeft + cropW * 0.5f) - cx) * bs * userScale;
            panY = ((cropTop + cropH * 0.5f) - cy) * bs * userScale;
            communityBaseScale = userScale;
            communityBasePanX = panX;
            communityBasePanY = panY;
            invalidate();
        };
        if (getWidth() > 0 && getHeight() > 0) {
            task.run();
        } else {
            post(task);
        }
    }

    public void setActiveCcaaFilter(String ccaaId) {
        this.activeCcaaFilter = ccaaId;
        invalidate();
    }

    public void focusOnCcaa(String ccaaId) {
        if (ccaaId == null || ccaaId.isEmpty()) {
            resetZoom();
            return;
        }
        Runnable task = () -> {
            float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
            float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            for (RegionItem item : regions) {
                if (!ccaaId.equals(item.ccaa)) continue;
                for (float[] poly : item.polygons) {
                    for (int i = 0; i < poly.length; i += 2) {
                        if (poly[i] < minX) minX = poly[i];
                        if (poly[i] > maxX) maxX = poly[i];
                        if (poly[i + 1] < minY) minY = poly[i + 1];
                        if (poly[i + 1] > maxY) maxY = poly[i + 1];
                    }
                }
            }
            if (minX >= maxX || minY >= maxY) {
                resetZoom();
                return;
            }
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float pad = 8f;
            float cropLeft = 4f;
            float cropTop = 18f;
            float cropW = 866f;
            float cropH = 662f;
            float bs = Math.min((w - pad * 2f) / cropW, (h - pad * 2f) / cropH);
            float bw = Math.max(80f, maxX - minX);
            float bh = Math.max(60f, maxY - minY);
            float scaleX = cropW / (bw * 1.45f);
            float scaleY = cropH / (bh * 1.45f);
            userScale = Math.max(1.35f, Math.min(3.2f, Math.min(scaleX, scaleY)));
            float cx = (minX + maxX) * 0.5f;
            float cy = (minY + maxY) * 0.5f;
            panX = ((cropLeft + cropW * 0.5f) - cx) * bs * userScale;
            panY = ((cropTop + cropH * 0.5f) - cy) * bs * userScale;
            communityBaseScale = userScale;
            communityBasePanX = panX;
            communityBasePanY = panY;
            invalidate();
        };
        if (getWidth() > 0 && getHeight() > 0) {
            task.run();
        } else {
            post(task);
        }
    }

    public void resetZoom() {
        if (communityMode && communityBaseScale > 1.05f) {
            userScale = communityBaseScale;
            panX = communityBasePanX;
            panY = communityBasePanY;
        } else {
            userScale = 1f;
            panX = 0f;
            panY = 0f;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Micro-sacudida táctil (220 ms) al fallar una respuesta
        boolean shaking = false;
        if (wrongShakeStartMs > 0L) {
            long shElapsed = System.currentTimeMillis() - wrongShakeStartMs;
            if (shElapsed < 220L) {
                float p = shElapsed / 220f;
                float dp = getResources().getDisplayMetrics().density;
                float dx = (float) Math.sin(p * Math.PI * 5.0) * (1f - p) * 6.5f * dp;
                canvas.save();
                canvas.translate(dx, 0f);
                shaking = true;
                postInvalidateOnAnimation();
            } else {
                wrongShakeStartMs = 0L;
            }
        }

        // Fondo oceánico o tierra interior (cero mar en CCAA sin costa)
        if (seaMode == SEA_NONE) {
            seaPaint.setShader(null);
            seaPaint.setColor(Color.parseColor("#DCE4EE"));
            canvas.drawRect(0f, 0f, w, h, seaPaint);
        } else {
            if (seaShader != null) {
                seaPaint.setShader(seaShader);
            } else {
                seaPaint.setColor(Color.parseColor("#93D5F8"));
            }
            canvas.drawRect(0f, 0f, w, h, seaPaint);
        }

        // Cuadrícula sutil de atlas (meridianos y paralelos)
        float step = Math.max(48f, Math.min(w, h) / 7f);
        for (float gx = step; gx < w; gx += step) {
            canvas.drawLine(gx, 0f, gx, h, gridPaint);
        }
        for (float gy = step; gy < h; gy += step) {
            canvas.drawLine(0f, gy, w, gy, gridPaint);
        }

        if (seaMode != SEA_NONE) {
            // Olas lentas y sutiles en el mar (Atlas vivo)
            drawAnimatedSeaWaves(canvas, w, h);

            // Capa oceánica ambiental: destellos de sol y veleros (siempre bajo la tierra)
            drawAmbientSea(canvas, w, h);
        }

        float pad = 8f;
        float usableW = Math.max(200f, w - rightInsetPx);
        float cropLeft = spainDecorations ? 4f : 0f;
        float cropTop = spainDecorations ? 18f : 0f;
        float cropW = spainDecorations ? 866f : 1000f;
        float cropH = spainDecorations ? 662f : 760f;
        float sx = (usableW - pad * 2) / cropW;
        float sy = (h - pad * 2) / cropH;
        baseScale = Math.min(sx, sy);

        float totalScale = baseScale * userScale;
        float mapW = cropW * totalScale;
        float mapH = cropH * totalScale;
        float tx = (usableW - mapW) / 2f - cropLeft * totalScale + panX;
        float ty = (h - mapH) / 2f - cropTop * totalScale + panY;

        viewMatrix.reset();
        viewMatrix.postScale(totalScale, totalScale);
        viewMatrix.postTranslate(tx, ty);
        viewMatrix.invert(inverseMatrix);

        canvas.save();
        canvas.concat(viewMatrix);

        // En CCAA cantábricas (Asturias, Cantabria, País Vasco), al sur solo hay tierra (nunca mar)
        if (seaMode == SEA_NORTH_ONLY) {
            canvas.drawRect(-600f, 450f, 2000f, 1800f, africaFillPaint);
        }

        // Países vecinos con cartografía real (Portugal, Francia, Andorra, Marruecos y Argelia)
        for (int i = 0; i < neighborPaths.size(); i++) {
            for (Path p : neighborPaths.get(i)) {
                canvas.drawPath(p, africaFillPaint);
                canvas.drawPath(p, africaStrokePaint);
            }
        }
        for (RegionItem n : neighbors) {
            if (n.name != null && !n.name.isEmpty()) {
                float ly = "francia".equals(n.id) ? 38f : n.labelY;
                canvas.drawText(n.name, n.labelX, ly, neighborLabelPaint);
            }
        }

        // Topónimos de mares y océanos en cursiva clásica de atlas (sin pisar vecinos ni ríos)
        if (spainDecorations) {
            canvas.drawText("MAR CANTÁBRICO", 340f, 28f, seaLabelPaint);
            seaLabelPaint.setTextSize(12.0f);
            canvas.drawText("OCÉANO", 42f, 486f, seaLabelPaint);
            canvas.drawText("ATLÁNTICO", 42f, 502f, seaLabelPaint);
            seaLabelPaint.setTextSize(14f);
            canvas.drawText("MAR", 884f, 502f, seaLabelPaint);
            canvas.drawText("MEDITERRÁNEO", 884f, 520f, seaLabelPaint);

            // Recuadro oficial de Islas Canarias elevado para recortar África y agrandar la Península
            RectF canariasBox = new RectF(8f, 564f, 248f, 678f);
            canvas.drawRoundRect(canariasBox, 14f, 14f, boxPaint);
            canvas.drawRoundRect(canariasBox, 14f, 14f, boxStrokePaint);
        } else if (customTopSeaLabel != null && !customTopSeaLabel.isEmpty()) {
            seaLabelPaint.setTextSize(16f);
            canvas.drawText(customTopSeaLabel, 500f, 56f, seaLabelPaint);
            seaLabelPaint.setTextSize(14f);
        }

        // Batimetría costera con suave pulso de oleaje alrededor de las costas
        float pulse = (float) Math.sin(seaPhase * 1.4f);
        coastHaloPaint.setStrokeWidth(13f + pulse * 2.0f);
        coastHaloPaint.setColor(Color.parseColor("#44E0F2FE"));
        for (int i = 0; i < regions.size(); i++) {
            for (Path p : regionPaths.get(i)) {
                canvas.drawPath(p, coastHaloPaint);
            }
        }
        coastHaloPaint.setStrokeWidth(6.5f + pulse * 1.0f);
        coastHaloPaint.setColor(Color.parseColor("#66FFFFFF"));
        for (int i = 0; i < regions.size(); i++) {
            for (Path p : regionPaths.get(i)) {
                canvas.drawPath(p, coastHaloPaint);
            }
        }

        // Sombra proyectada 3D bajo la costa
        canvas.save();
        canvas.translate(4.5f, 5.5f);
        for (int i = 0; i < regions.size(); i++) {
            for (Path p : regionPaths.get(i)) {
                canvas.drawPath(p, shadowPaint);
            }
        }
        canvas.restore();

        // Perfilado costero exterior suave
        for (int i = 0; i < regions.size(); i++) {
            for (Path p : regionPaths.get(i)) {
                canvas.drawPath(p, coastBorderPaint);
            }
        }

        // Dibujar polígonos reales con volumen suave (shaders cacheados)
        for (int i = 0; i < regions.size(); i++) {
            RegionItem item = regions.get(i);
            int baseColor = item.colorHex;
            if (communityMode) {
                if (communityCcaaId != null && communityCcaaId.equals(item.id)) {
                    fillPaint.setShader(physicalLandShader);
                } else {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#CBD5E1"));
                }
            } else if (riverMode || mountainMode || coastMode) {
                fillPaint.setShader(physicalLandShader);
            } else {
                boolean muted = (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa))
                        || eliminatedIds.contains(item.id)
                        || mutedPlayIds.contains(item.id);
                if (muted) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#CBD5E1"));
                } else if (item.id.equals(wrongId)) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#EF4444"));
                } else if (solvedIds.contains(item.id)) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#94A3B8"));
                } else if (item.id.equals(selectedId)) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#F59E0B"));
                } else if (i < regionShaders.size()) {
                    fillPaint.setShader(regionShaders.get(i));
                } else {
                    fillPaint.setShader(null);
                    fillPaint.setColor(baseColor);
                }
            }
            for (Path p : regionPaths.get(i)) {
                canvas.drawPath(p, fillPaint);
                canvas.drawPath(p, (riverMode || mountainMode || coastMode || communityMode) ? physicalBorderPaint : strokePaint);
                // Respiración luminosa sutil en la región seleccionada
                if (!riverMode && !mountainMode && !coastMode && !communityMode && item.id.equals(selectedId)) {
                    float breath = 0.5f + 0.5f * (float) Math.sin(seaPhase * 2.0f);
                    coastHaloPaint.setStrokeWidth(3.0f + breath * 2.5f);
                    coastHaloPaint.setColor(Color.argb(Math.round(65 + breath * 95), 255, 255, 255));
                    canvas.drawPath(p, coastHaloPaint);
                }
            }
            if (!riverMode && !mountainMode && !coastMode && !communityMode && ("ceuta".equals(item.id) || "melilla".equals(item.id))) {
                fillPaint.setShader(null);
                int dotColor = item.id.equals(wrongId) ? Color.parseColor("#EF4444")
                        : (solvedIds.contains(item.id) ? Color.parseColor("#94A3B8")
                        : (item.id.equals(selectedId) ? Color.parseColor("#F59E0B") : item.colorHex));
                fillPaint.setColor(dotColor);
                canvas.drawCircle(item.labelX, item.labelY, 11f, fillPaint);
                canvas.drawCircle(item.labelX, item.labelY, 11f, strokePaint);
            }
        }
        fillPaint.setShader(null);

        // Lindes de Comunidades Autónomas con respiración continua y muy suave de color (solo en mapa de España)
        if (spainDecorations && !communityMode && !ccaaOutlinePaths.isEmpty()) {
            float wave = 0.5f - 0.5f * (float) Math.cos(seaPhase * 0.55f); // 0 -> 1 -> 0 continuo y sedoso
            int lineColor;
            if (wave < 0.40f) {
                lineColor = lerpColor(Color.WHITE, Color.parseColor("#FDE047"), wave / 0.40f);
            } else if (wave < 0.72f) {
                lineColor = lerpColor(Color.parseColor("#FDE047"), Color.parseColor("#FB923C"), (wave - 0.40f) / 0.32f);
            } else {
                lineColor = lerpColor(Color.parseColor("#FB923C"), Color.parseColor("#EA580C"), (wave - 0.72f) / 0.28f);
            }
            ccaaLinePaint.setStrokeWidth(2.2f);
            ccaaLinePaint.setColor(lineColor);
            for (int c = 0; c < ccaaOutlinePaths.size(); c++) {
                canvas.drawPath(ccaaOutlinePaths.get(c), ccaaLinePaint);
            }
        }

        // Brisa de luz solar suave sobre las Comunidades y Provincias (respiración viva sin mover fronteras)
        if (!riverMode && !mountainMode && !coastMode && !communityMode) {
            float landSweep = ((seaPhase * 24f) % 1100f) - 120f;
            fillPaint.setShader(new LinearGradient(
                    landSweep, 20f, landSweep + 140f, 180f,
                    new int[]{0x00FFFFFF, 0x28FFFFFF, 0x00FFFFFF},
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP));
            for (int r = 0; r < regions.size(); r++) {
                for (Path p : regionPaths.get(r)) {
                    canvas.drawPath(p, fillPaint);
                }
            }
            fillPaint.setShader(null);
            fillPaint.setAlpha(255);
        }

        if (riverMode) {
            RegionItem selectedRiver = null;
            for (int i = 0; i < riverItems.size(); i++) {
                RegionItem item = riverItems.get(i);
                boolean muted = (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa))
                        || eliminatedIds.contains(item.id)
                        || mutedPlayIds.contains(item.id);
                boolean isTributary = item.capital != null && item.capital.startsWith("Afluente");
                int outerColor = muted ? Color.parseColor("#94A3B8") : Color.parseColor("#0369A1");
                int innerColor = muted ? Color.parseColor("#CBD5E1")
                        : (isTributary ? Color.parseColor("#7DD3FC") : Color.parseColor("#38BDF8"));
                if (!muted) {
                    if (item.id.equals(wrongId)) {
                        outerColor = Color.parseColor("#B91C1C");
                        innerColor = Color.parseColor("#FCA5A5");
                    } else if (solvedIds.contains(item.id)) {
                        outerColor = Color.parseColor("#64748B");
                        innerColor = Color.parseColor("#CBD5E1");
                    } else if (item.id.equals(selectedId)) {
                        outerColor = Color.parseColor("#B45309");
                        innerColor = Color.parseColor("#FDE047");
                        selectedRiver = item;
                    }
                }
                // Trazado fluvial orgánico Catmull-Rom con grosor progresivo continuo (cero esquinas rectas)
                if (i < riverSmoothPts.size() && riverSmoothPts.get(i).length >= 4) {
                    float[] pts = riverSmoothPts.get(i);
                    int count = pts.length / 2;
                    float scaleFactor = muted ? 0.65f : (isTributary ? 0.72f : 1.0f);
                    riverHaloPaint.setColor(outerColor);
                    riverLinePaint.setColor(innerColor);
                    for (int k = 0; k < count - 1; k++) {
                        float t = (count > 2) ? (k + 0.5f) / (count - 1f) : 0.6f;
                        float outerW = (1.8f + 3.0f * t) * scaleFactor;
                        float innerW = (0.8f + 1.5f * t) * scaleFactor;
                        float x1 = pts[k * 2];
                        float y1 = pts[k * 2 + 1];
                        float x2 = pts[(k + 1) * 2];
                        float y2 = pts[(k + 1) * 2 + 1];
                        riverHaloPaint.setStrokeWidth(outerW);
                        canvas.drawLine(x1, y1, x2, y2, riverHaloPaint);
                        riverLinePaint.setStrokeWidth(innerW);
                        canvas.drawLine(x1, y1, x2, y2, riverLinePaint);
                    }
                    // Destellos animados de corriente viajando desde el nacimiento hasta la desembocadura
                    if (!muted && i < riverPaths.size()) {
                        riverFlowPaint.setStrokeWidth(isTributary ? 1.1f : 1.5f);
                        riverFlowPaint.setPathEffect(new android.graphics.DashPathEffect(
                                new float[]{5f, 20f}, -seaPhase * 18f));
                        canvas.drawPath(riverPaths.get(i), riverFlowPaint);
                    }
                }
            }
            labelPaint.setTextSize(13.5f);
            labelHaloPaint.setTextSize(13.5f);
            labelHaloPaint.setStrokeWidth(3.8f);
            List<RectF> placedRiverLabels = new ArrayList<>();
            for (RegionItem item : riverItems) {
                if (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa)) continue;
                if (item.id.equals(selectedId)) continue;
                if (showLabels) {
                    String shortName = item.name.replace("Río ", "");
                    drawNonOverlappingLabel(canvas, shortName, item.labelX, item.labelY, placedRiverLabels, 13.5f);
                }
            }
            labelPaint.setTextSize(13f);
            labelHaloPaint.setTextSize(13f);
            labelHaloPaint.setStrokeWidth(4.0f);
            if (selectedRiver != null) {
                drawFloatingBubble(canvas, selectedRiver);
            }
        } else if (mountainMode) {
            mountainBandPaint.setStyle(Paint.Style.STROKE);
            mountainBandPaint.setStrokeCap(Paint.Cap.ROUND);
            mountainBandPaint.setStrokeJoin(Paint.Join.ROUND);
            mountainPeakPaint.setStyle(Paint.Style.FILL);
            mountainSnowPaint.setStyle(Paint.Style.FILL);
            mountainSnowPaint.setColor(Color.parseColor("#FFFFFF"));

            RegionItem selectedMountain = null;
            for (int i = 0; i < mountainItems.size(); i++) {
                RegionItem item = mountainItems.get(i);
                Path mp = mountainPaths.get(i);
                boolean isValley = "valley".equals(item.ccaa);
                boolean isHigh = "high".equals(item.ccaa);

                boolean isEliminated = eliminatedIds.contains(item.id);
                int litCol = isEliminated ? Color.parseColor("#CBD5E1") : (isValley ? Color.parseColor("#6686EFAC") : Color.parseColor("#D8B088"));
                int shadeCol = isEliminated ? Color.parseColor("#94A3B8") : (isValley ? Color.parseColor("#784ADE80") : Color.parseColor("#8C5228"));
                int ridgeCol = isEliminated ? Color.parseColor("#64748B") : (isValley ? Color.parseColor("#15803D") : Color.parseColor("#5C2D0C"));
                if (item.id.equals(wrongId)) {
                    litCol = Color.parseColor("#FCA5A5");
                    shadeCol = Color.parseColor("#DC2626");
                    ridgeCol = Color.parseColor("#7F1D1D");
                } else if (solvedIds.contains(item.id)) {
                    litCol = Color.parseColor("#E2E8F0");
                    shadeCol = Color.parseColor("#94A3B8");
                    ridgeCol = Color.parseColor("#475569");
                } else if (item.id.equals(selectedId)) {
                    litCol = Color.parseColor("#FDE68A");
                    shadeCol = Color.parseColor("#D97706");
                    ridgeCol = Color.parseColor("#92400E");
                    selectedMountain = item;
                }

                // Macizo orgánico 3D (hillshade: ladera noroeste iluminada + ladera sureste en sombra)
                if (i < mountainLitPolys.size() && i < mountainShadePolys.size()) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(litCol);
                    canvas.drawPath(mountainLitPolys.get(i), fillPaint);
                    fillPaint.setColor(shadeCol);
                    canvas.drawPath(mountainShadePolys.get(i), fillPaint);
                    fillPaint.setAlpha(255);
                }

                if (!isValley) {
                    // Cresta fina de sierra recorriendo la divisoria
                    mountainBandPaint.setStrokeWidth(isHigh ? 2.0f : 1.5f);
                    mountainBandPaint.setColor(ridgeCol);
                    canvas.drawPath(mp, mountainBandPaint);

                    // Marcador refinado de cumbre en el punto culminante
                    if (!item.polygons.isEmpty()) {
                        float[] pts = item.polygons.get(0);
                        int count = pts.length / 2;
                        int midIdx = count / 2;
                        if (midIdx * 2 + 1 < pts.length) {
                            float peakX = pts[midIdx * 2];
                            float peakY = pts[midIdx * 2 + 1];
                            drawSummitMarker(canvas, peakX, peakY, isHigh ? 5.6f : 4.5f, ridgeCol, isHigh);
                            // Micro-copos de nieve cayendo suavemente en las cumbres de alta montaña (> 2.000 m)
                            if (isHigh) {
                                fillPaint.setShader(null);
                                for (int f = 0; f < 4; f++) {
                                    float prog = ((seaPhase * 0.22f + f * 0.25f + i * 0.13f) % 1f);
                                    float fx = peakX + (f - 1.5f) * 6.5f + (float) Math.sin(seaPhase * 1.4f + f * 2.1f) * 2.5f;
                                    float fy = peakY - 14f + prog * 22f;
                                    int snowAlpha = Math.round((float) Math.sin(Math.PI * prog) * 210f);
                                    fillPaint.setColor(Color.argb(snowAlpha, 255, 255, 255));
                                    canvas.drawCircle(fx, fy, 1.6f + (f % 2) * 0.5f, fillPaint);
                                }
                                fillPaint.setAlpha(255);
                            }
                        }
                    }
                }
            }
            labelPaint.setTextSize(14.5f);
            labelHaloPaint.setTextSize(14.5f);
            labelHaloPaint.setStrokeWidth(4.2f);
            List<RectF> placedMtnLabels = new ArrayList<>();
            for (RegionItem item : mountainItems) {
                if (item.id.equals(selectedId)) continue;
                if (showLabels) {
                    String shortLabel = shortMountainLabel(item.name);
                    drawNonOverlappingLabel(canvas, shortLabel, item.labelX, item.labelY, placedMtnLabels, 14.5f);
                }
            }
            labelPaint.setTextSize(13f);
            labelHaloPaint.setTextSize(13f);
            labelHaloPaint.setStrokeWidth(4.0f);
            if (selectedMountain != null) {
                drawFloatingBubble(canvas, selectedMountain);
            }
        } else if (coastMode) {
            // Fondo geográfico vivo: cordilleras 3D atenuadas en Picos, Parques y Cabos/Golfos + ríos suaves en Parques
            boolean isPeaksView = !coastItems.isEmpty() && "peak".equals(coastItems.get(0).ccaa);
            boolean isParksView = !coastItems.isEmpty() && "park".equals(coastItems.get(0).ccaa);
            boolean isIslandsView = !coastItems.isEmpty() && "island".equals(coastItems.get(0).ccaa);
            boolean isOceansView = !coastItems.isEmpty() && "ocean".equals(coastItems.get(0).ccaa);
            if (!isIslandsView && !mountainLitPolys.isEmpty()) {
                int aLit = isPeaksView ? 62 : (isParksView ? 52 : 36);
                int aShade = isPeaksView ? 72 : (isParksView ? 60 : 44);
                fillPaint.setShader(null);
                for (int m = 0; m < mountainLitPolys.size() && m < mountainShadePolys.size(); m++) {
                    fillPaint.setColor(Color.argb(aLit, 180, 130, 86));
                    canvas.drawPath(mountainLitPolys.get(m), fillPaint);
                    fillPaint.setColor(Color.argb(aShade, 120, 72, 38));
                    canvas.drawPath(mountainShadePolys.get(m), fillPaint);
                }
                fillPaint.setAlpha(255);
            }
            if (isParksView && !riverPaths.isEmpty()) {
                ccaaLinePaint.setStrokeWidth(2.0f);
                ccaaLinePaint.setColor(Color.argb(115, 56, 189, 248));
                for (int r = 0; r < riverPaths.size(); r++) {
                    canvas.drawPath(riverPaths.get(r), ccaaLinePaint);
                }
            }
            if (isIslandsView) {
                // Rótulos marinos elegantes para los dos archipiélagos
                labelPaint.setTextSize(15f);
                labelHaloPaint.setTextSize(15f);
                labelPaint.setColor(Color.parseColor("#0284C7"));
                canvas.drawText("ISLAS BALEARES", 765f, 282f, labelHaloPaint);
                canvas.drawText("ISLAS BALEARES", 765f, 282f, labelPaint);
                canvas.drawText("ISLAS CANARIAS", 128f, 560f, labelHaloPaint);
                canvas.drawText("ISLAS CANARIAS", 128f, 560f, labelPaint);
                labelPaint.setColor(Color.parseColor("#0F172A"));
                labelPaint.setTextSize(13f);
                labelHaloPaint.setTextSize(13f);
            }
            RegionItem selectedCoast = null;
            if (isOceansView) {
                for (RegionItem item : coastItems) {
                    if (item.id.equals(selectedId)) selectedCoast = item;
                    int col = item.id.equals(wrongId) ? Color.parseColor("#EF4444")
                            : (solvedIds.contains(item.id) ? Color.parseColor("#94A3B8")
                            : (item.id.equals(selectedId) ? Color.parseColor("#F59E0B") : item.colorHex));
                    int alpha = item.id.equals(selectedId) ? 115 : (solvedIds.contains(item.id) ? 55 : 68);
                    oceanFillPaint.setColor(col);
                    oceanFillPaint.setAlpha(alpha);
                    for (float[] poly : item.polygons) {
                        if (poly.length < 6) continue;
                        oceanTempPath.reset();
                        oceanTempPath.moveTo(poly[0], poly[1]);
                        for (int k = 2; k + 1 < poly.length; k += 2) oceanTempPath.lineTo(poly[k], poly[k + 1]);
                        oceanTempPath.close();
                        canvas.drawPath(oceanTempPath, oceanFillPaint);
                        canvas.drawPath(oceanTempPath, oceanDashPaint);
                    }
                }
                // Re-dibujar continentes encima de las zonas oceánicas para que el agua quede detrás de la tierra
                for (int i = 0; i < regions.size(); i++) {
                    for (Path p : regionPaths.get(i)) {
                        fillPaint.setShader(physicalLandShader);
                        canvas.drawPath(p, fillPaint);
                        canvas.drawPath(p, physicalBorderPaint);
                    }
                }
                fillPaint.setShader(null);
            }
            for (int i = 0; i < coastItems.size(); i++) {
                if (isOceansView) break;
                RegionItem item = coastItems.get(i);
                if (item.polygons.isEmpty() || item.polygons.get(0).length < 2) continue;
                float px = item.polygons.get(0)[0];
                float py = item.polygons.get(0)[1];
                boolean isElim = eliminatedIds.contains(item.id);
                boolean isCabo = "cabo".equals(item.ccaa);
                int col = isElim ? Color.parseColor("#94A3B8")
                        : (item.id.equals(wrongId) ? Color.parseColor("#EF4444")
                        : (solvedIds.contains(item.id) ? Color.parseColor("#CBD5E1")
                        : (item.id.equals(selectedId) ? Color.parseColor("#FDE047")
                        : (isCabo ? Color.parseColor("#F59E0B") : Color.parseColor("#06B6D4")))));
                if (item.id.equals(selectedId)) selectedCoast = item;

                float cPulse = (isElim || solvedIds.contains(item.id)) ? 0f : (0.5f + 0.5f * (float) Math.sin(seaPhase * 2.0f + i * 0.8f));
                drawCoastFeatureShape(canvas, item, px, py, col, isElim, cPulse);
            }
            labelPaint.setTextSize(12.5f);
            labelHaloPaint.setTextSize(12.5f);
            labelHaloPaint.setStrokeWidth(3.6f);
            List<RectF> placedCoastLabels = new ArrayList<>();
            for (RegionItem item : coastItems) {
                if (item.id.equals(selectedId)) continue;
                if (showLabels) {
                    String shortName = item.name
                            .replace("Cabo de la ", "")
                            .replace("Cabo de ", "")
                            .replace("Punta de ", "")
                            .replace("Golfo de ", "G. ")
                            .replace("Estrecho de ", "Est. ")
                            .replace("Bahía de ", "B. ");
                    drawNonOverlappingLabel(canvas, shortName, item.labelX, item.labelY, placedCoastLabels, 12.5f);
                }
            }
            labelPaint.setTextSize(13f);
            labelHaloPaint.setTextSize(13f);
            labelHaloPaint.setStrokeWidth(4.0f);
            if (selectedCoast != null) {
                drawFloatingBubble(canvas, selectedCoast);
            }
        } else if (communityMode) {
            RegionItem selectedLocal = null;
            // 1) Ríos locales con motor nacional completo (Catmull-Rom + grosor progresivo + corriente fluyendo)
            for (int i = 0; i < communityItems.size(); i++) {
                RegionItem item = communityItems.get(i);
                if (!"river".equals(item.ccaa)) continue;
                boolean isElim = eliminatedIds.contains(item.id);
                int outerColor = isElim ? Color.parseColor("#94A3B8") : Color.parseColor("#0369A1");
                int innerColor = isElim ? Color.parseColor("#CBD5E1") : Color.parseColor("#38BDF8");
                if (!isElim) {
                    if (item.id.equals(wrongId)) {
                        outerColor = Color.parseColor("#B91C1C");
                        innerColor = Color.parseColor("#FCA5A5");
                    } else if (solvedIds.contains(item.id)) {
                        outerColor = Color.parseColor("#64748B");
                        innerColor = Color.parseColor("#CBD5E1");
                    } else if (item.id.equals(selectedId)) {
                        outerColor = Color.parseColor("#B45309");
                        innerColor = Color.parseColor("#FDE047");
                        selectedLocal = item;
                    }
                }
                if (i < communityRiverSmoothPts.size() && communityRiverSmoothPts.get(i).length >= 4) {
                    float[] pts = communityRiverSmoothPts.get(i);
                    int count = pts.length / 2;
                    float scaleFactor = isElim ? 0.65f : 1.0f;
                    riverHaloPaint.setColor(outerColor);
                    riverLinePaint.setColor(innerColor);
                    for (int k = 0; k < count - 1; k++) {
                        float t = (count > 2) ? (k + 0.5f) / (count - 1f) : 0.6f;
                        float outerW = (0.75f + 1.45f * t) * scaleFactor;
                        float innerW = (0.35f + 0.72f * t) * scaleFactor;
                        riverHaloPaint.setStrokeWidth(outerW);
                        canvas.drawLine(pts[k * 2], pts[k * 2 + 1], pts[(k + 1) * 2], pts[(k + 1) * 2 + 1], riverHaloPaint);
                        riverLinePaint.setStrokeWidth(innerW);
                        canvas.drawLine(pts[k * 2], pts[k * 2 + 1], pts[(k + 1) * 2], pts[(k + 1) * 2 + 1], riverLinePaint);
                    }
                    if (!isElim && i < communityRiverPaths.size()) {
                        riverFlowPaint.setStrokeWidth(0.65f);
                        riverFlowPaint.setPathEffect(new android.graphics.DashPathEffect(
                                new float[]{2.4f, 8.5f}, -seaPhase * 8.5f));
                        canvas.drawPath(communityRiverPaths.get(i), riverFlowPaint);
                    }
                }
            }
            // 2) Cabos/Costas, Montañas 3D con nieve y Ciudades/Concejos
            for (int i = 0; i < communityItems.size(); i++) {
                RegionItem item = communityItems.get(i);
                if ("river".equals(item.ccaa) || item.polygons.isEmpty() || item.polygons.get(0).length < 2) continue;
                float px = item.polygons.get(0)[0];
                float py = item.polygons.get(0)[1];
                boolean isElim = eliminatedIds.contains(item.id);
                int col = isElim ? Color.parseColor("#94A3B8")
                        : (item.id.equals(wrongId) ? Color.parseColor("#EF4444")
                        : (solvedIds.contains(item.id) ? Color.parseColor("#22C55E")
                        : (item.id.equals(selectedId) ? Color.parseColor("#FDE047") : item.colorHex)));
                if (item.id.equals(selectedId)) selectedLocal = item;

                if (!isElim) {
                    float cPulse = 0.5f + 0.5f * (float) Math.sin(seaPhase * 2.0f + i * 0.7f);
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.argb(Math.round((1f - cPulse) * 130f), Color.red(col), Color.green(col), Color.blue(col)));
                    canvas.drawCircle(px, py, 2.5f + cPulse * 2.2f, fillPaint);
                    fillPaint.setAlpha(255);
                }
                fillPaint.setShader(null);
                if ("mountain".equals(item.ccaa)) {
                    float r = isElim ? 2.4f : 3.4f;
                    // Cara iluminada izquierda
                    Path leftSlope = new Path();
                    leftSlope.moveTo(px, py - r);
                    leftSlope.lineTo(px - r * 1.15f, py + r * 0.75f);
                    leftSlope.lineTo(px, py + r * 0.75f);
                    leftSlope.close();
                    fillPaint.setColor(col);
                    canvas.drawPath(leftSlope, fillPaint);
                    // Cara en sombra derecha
                    Path rightSlope = new Path();
                    rightSlope.moveTo(px, py - r);
                    rightSlope.lineTo(px, py + r * 0.75f);
                    rightSlope.lineTo(px + r * 1.15f, py + r * 0.75f);
                    rightSlope.close();
                    fillPaint.setColor(isElim ? Color.parseColor("#64748B") : Color.parseColor("#78350F"));
                    canvas.drawPath(rightSlope, fillPaint);
                    // Casquete nevado en cumbre
                    if (!isElim) {
                        Path snow = new Path();
                        snow.moveTo(px, py - r);
                        snow.lineTo(px - r * 0.42f, py - r * 0.25f);
                        snow.lineTo(px + r * 0.42f, py - r * 0.25f);
                        snow.close();
                        fillPaint.setColor(Color.parseColor("#F8FAFC"));
                        canvas.drawPath(snow, fillPaint);
                    }
                } else {
                    float r = isElim ? 1.8f : 2.5f;
                    fillPaint.setColor(col);
                    canvas.drawCircle(px, py, r, fillPaint);
                    canvas.drawCircle(px, py, r, physicalBorderPaint);
                }
            }
            // 3) Etiquetas nítidas para primer plano fijo
            labelPaint.setTextSize(3.6f);
            labelHaloPaint.setTextSize(3.6f);
            labelHaloPaint.setStrokeWidth(1.1f);
            List<RectF> placedLocalLabels = new ArrayList<>();
            for (RegionItem item : communityItems) {
                if (item.id.equals(selectedId)) continue;
                if (showLabels) {
                    String shortName = item.name
                            .replace("Río ", "")
                            .replace("Cabo de ", "")
                            .replace("Cabo ", "")
                            .replace("Ría de ", "Ría ")
                            .replace("Sierra del ", "S. ")
                            .replace("Puerto de ", "Pto. ")
                            .replace("Lagos de ", "Lagos ");
                    drawNonOverlappingLabel(canvas, shortName, item.labelX, item.labelY, placedLocalLabels, 3.6f);
                }
            }
            labelPaint.setTextSize(13f);
            labelHaloPaint.setTextSize(13f);
            labelHaloPaint.setStrokeWidth(4.0f);
            if (selectedLocal != null) {
                drawFloatingBubble(canvas, selectedLocal);
            }
        } else {
            // Etiquetas limpias sin amontonar + burbuja flotante en la seleccionada
            RegionItem selectedRegion = null;
            List<RectF> placedPolyLabels = new ArrayList<>();
            for (RegionItem item : regions) {
                if (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa)) {
                    continue;
                }
                if (item.id.equals(selectedId)) {
                    selectedRegion = item;
                    continue;
                }
                boolean isSmall = "rioja".equals(item.id) || "cantabria".equals(item.id)
                        || "pais_vasco".equals(item.id) || "navarra".equals(item.id)
                        || "ceuta".equals(item.id) || "melilla".equals(item.id)
                        || "vizcaya".equals(item.id) || "guipuzcoa".equals(item.id)
                        || "alava".equals(item.id) || "las_palmas".equals(item.id)
                        || "sc_tenerife".equals(item.id);
                if (showLabels) {
                    if (mutedPlayIds.contains(item.id)) {
                        continue;
                    }
                    float baseTextSize = isSmall ? 10.5f : 13f;
                    float labelOffsetY = Math.max(3.2f, (baseTextSize / (float) Math.pow(Math.max(1f, userScale), 0.85)) * 1.05f);
                    boolean labelDrawn = drawNonOverlappingLabel(canvas, item.name, item.labelX, item.labelY + labelOffsetY, placedPolyLabels, baseTextSize);
                    if (labelDrawn && !"ceuta".equals(item.id) && !"melilla".equals(item.id)) {
                        float capPulse = 0.5f + 0.5f * (float) Math.sin(seaPhase * 2.0f + item.labelX * 0.03f);
                        float dotScale = 1f / (float) Math.pow(Math.max(1f, userScale), 0.50);
                        capitalDotPaint.setColor(Color.argb(Math.round((1f - capPulse) * 170f), 255, 255, 255));
                        canvas.drawCircle(item.labelX, item.labelY, (2.6f + capPulse * 3.8f) * dotScale, capitalDotPaint);
                        capitalDotPaint.setColor(Color.parseColor("#FFFFFF"));
                        canvas.drawCircle(item.labelX, item.labelY, 2.6f * dotScale, capitalDotPaint);
                        capitalDotPaint.setColor(Color.parseColor("#0F172A"));
                        canvas.drawCircle(item.labelX, item.labelY, 1.4f * dotScale, capitalDotPaint);
                    }
                }
            }

            if (selectedRegion != null) {
                drawFloatingBubble(canvas, selectedRegion);
            }
        }

        // Partículas de celebración al acertar
        if (!particles.isEmpty()) {
            long now = System.currentTimeMillis();
            float dt = Math.min(0.05f, Math.max(0.01f, (now - lastAnimMs) / 1000f));
            lastAnimMs = now;
            for (int i = particles.size() - 1; i >= 0; i--) {
                BurstParticle p = particles.get(i);
                p.x += p.vx * dt;
                p.y += p.vy * dt;
                p.vy += 90f * dt;
                p.life -= dt * 1.45f;
                if (p.life <= 0f) {
                    particles.remove(i);
                } else {
                    particlePaint.setColor(p.color);
                    particlePaint.setAlpha(Math.round(255 * p.life));
                    canvas.drawCircle(p.x, p.y, p.size * p.life, particlePaint);
                }
            }
            if (!particles.isEmpty()) {
                postInvalidateOnAnimation();
            }
        }

        // Animación zoom-pop del nombre al acertar en Modo Jugar (no bloqueante)
        if (!solvedLabelAnims.isEmpty()) {
            long now = System.currentTimeMillis();
            final float durationMs = 1050f;
            float prevSize = labelPaint.getTextSize();
            float prevHaloSize = labelHaloPaint.getTextSize();
            float prevHaloW = labelHaloPaint.getStrokeWidth();
            int prevColor = labelPaint.getColor();
            int prevAlpha = labelPaint.getAlpha();
            int prevHaloAlpha = labelHaloPaint.getAlpha();

            for (int i = solvedLabelAnims.size() - 1; i >= 0; i--) {
                SolvedLabelAnim anim = solvedLabelAnims.get(i);
                float t = (now - anim.startMs) / durationMs;
                if (t >= 1.0f) {
                    solvedLabelAnims.remove(i);
                    continue;
                }
                float scalePop = (0.9f + t * 1.25f) / (float) Math.pow(Math.max(1f, userScale), 0.55);
                float alphaF = t < 0.45f ? 1.0f : (1.0f - (t - 0.45f) / 0.55f);
                int alpha = Math.max(0, Math.min(255, Math.round(alphaF * 255f)));
                float popSize = 15.5f * scalePop;
                labelPaint.setTextSize(popSize);
                labelHaloPaint.setTextSize(popSize);
                labelHaloPaint.setStrokeWidth(Math.max(2.5f, popSize * 0.26f));
                labelPaint.setColor(Color.parseColor("#047857"));
                labelPaint.setAlpha(alpha);
                labelHaloPaint.setAlpha(alpha);
                float riseY = anim.y - t * 18f / Math.max(1f, userScale * 0.6f);
                canvas.drawText(anim.text, anim.x, riseY, labelHaloPaint);
                canvas.drawText(anim.text, anim.x, riseY, labelPaint);
            }

            labelPaint.setTextSize(prevSize);
            labelHaloPaint.setTextSize(prevHaloSize);
            labelHaloPaint.setStrokeWidth(prevHaloW);
            labelPaint.setColor(prevColor);
            labelPaint.setAlpha(prevAlpha);
            labelHaloPaint.setAlpha(prevHaloAlpha);

            if (!solvedLabelAnims.isEmpty()) {
                postInvalidateOnAnimation();
            }
        }

        // Baliza pulsante de Pista (💡) sobre el objetivo
        if (hintId != null) {
            long now = System.currentTimeMillis();
            if (now < hintEndMs) {
                RegionItem hintTarget = null;
                List<RegionItem> source = communityMode ? communityItems : (coastMode ? coastItems : (mountainMode ? mountainItems : (riverMode ? riverItems : regions)));
                for (RegionItem r : source) {
                    if (hintId.equals(r.id)) {
                        hintTarget = r;
                        break;
                    }
                }
                if (hintTarget != null) {
                    float t = ((hintEndMs - now) % 600L) / 600f;
                    float radius = 14f + (1f - t) * 34f;
                    int alpha = Math.max(40, Math.min(255, Math.round(t * 240f)));
                    hintPaint.setStyle(Paint.Style.STROKE);
                    hintPaint.setStrokeWidth(5f);
                    hintPaint.setColor(Color.argb(alpha, 250, 204, 21));
                    canvas.drawCircle(hintTarget.labelX, hintTarget.labelY, radius, hintPaint);
                    hintPaint.setStyle(Paint.Style.FILL);
                    hintPaint.setColor(Color.argb(Math.min(180, alpha), 250, 204, 21));
                    canvas.drawCircle(hintTarget.labelX, hintTarget.labelY, 9f, hintPaint);
                    postInvalidateOnAnimation();
                }
            } else {
                hintId = null;
            }
        }

        boolean zoomedNow = userScale > 1.05f || Math.abs(panX) > 8f || Math.abs(panY) > 8f;
        if (zoomedNow != lastReportedZoomed) {
            lastReportedZoomed = zoomedNow;
            if (zoomStateListener != null) {
                final boolean z = zoomedNow;
                post(() -> {
                    if (zoomStateListener != null) {
                        zoomStateListener.onZoomStateChanged(z);
                    }
                });
            }
        }

        canvas.restore();

        // Capa atmosférica ambiental: nubes suaves cruzando por encima del mapa
        drawAmbientClouds(canvas, getWidth(), getHeight());
        // Brillo mágico diagonal suave sobre el mapa (efecto "carta viva" cada 9 s)
        drawMapShimmer(canvas, getWidth(), getHeight());
        // Rosa de los Vientos fija en la esquina superior izquierda
        drawCompassRose(canvas, 44f, 46f, 20f);
        // Onda expansiva táctil (ripple) al tocar el mapa
        drawTapRipple(canvas);
        // Halo dorado expansivo al acertar
        drawCorrectGlow(canvas);
        // Fuegos artificiales / confeti en rachas y final de partida
        drawFireworks(canvas);
        // Mascota interactiva ("Globi") en la esquina superior derecha del mapa
        drawMascot(canvas, getWidth(), getHeight());
        // Texto flotante arcade (+1 ⭐ / 🔥 x3 / ✕)
        drawFloatingScore(canvas);
        if (shaking) {
            canvas.restore();
        }
    }

    public void setSeaMode(int mode) {
        this.seaMode = mode;
        invalidate();
    }

    public void triggerWrongShake() {
        this.wrongShakeStartMs = System.currentTimeMillis();
        this.mascotMood = 2;
        this.mascotMoodUntilMs = System.currentTimeMillis() + 900L;
        postInvalidateOnAnimation();
    }

    public void triggerCorrectGlow() {
        this.correctGlowStartMs = System.currentTimeMillis();
        this.mascotMood = 1;
        this.mascotMoodUntilMs = System.currentTimeMillis() + 1100L;
        postInvalidateOnAnimation();
    }

    public void triggerFireworks() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float dp = getResources().getDisplayMetrics().density;
        int[] palette = {
                Color.parseColor("#FACC15"), Color.parseColor("#38BDF8"),
                Color.parseColor("#4ADE80"), Color.parseColor("#F472B6"),
                Color.parseColor("#FB923C"), Color.parseColor("#FFFFFF")
        };
        for (int i = 0; i < fireworks.length; i++) {
            boolean leftCorner = (i % 2 == 0);
            fireworks[i][0] = leftCorner ? 20f * dp : w - 20f * dp;
            fireworks[i][1] = h - 18f * dp;
            double angle = leftCorner
                    ? Math.toRadians(-25 - Math.random() * 55)
                    : Math.toRadians(-100 - Math.random() * 55);
            float speed = (float) ((9.5 + Math.random() * 9.0) * dp);
            fireworks[i][2] = (float) (Math.cos(angle) * speed);
            fireworks[i][3] = (float) (Math.sin(angle) * speed);
            fireworks[i][4] = palette[i % palette.length];
            fireworks[i][5] = (float) ((3.0 + Math.random() * 3.5) * dp);
            fireworks[i][6] = 1.0f;
        }
        fireworksActive = true;
        mascotMood = 3;
        mascotMoodUntilMs = System.currentTimeMillis() + 1600L;
        postInvalidateOnAnimation();
    }

    private void drawFireworks(Canvas canvas) {
        if (!fireworksActive) return;
        float dp = getResources().getDisplayMetrics().density;
        boolean anyAlive = false;
        ambientPaint.setStyle(Paint.Style.FILL);
        for (float[] fw : fireworks) {
            if (fw[6] <= 0f) continue;
            anyAlive = true;
            fw[0] += fw[2];
            fw[1] += fw[3];
            fw[3] += 0.38f * dp; // gravedad
            fw[2] *= 0.985f;
            fw[6] -= 0.018f;
            int a = Math.max(0, Math.min(255, (int) (fw[6] * 255)));
            int c = (int) fw[4];
            ambientPaint.setColor(Color.argb(a, Color.red(c), Color.green(c), Color.blue(c)));
            canvas.drawCircle(fw[0], fw[1], fw[5] * (0.4f + 0.6f * fw[6]), ambientPaint);
        }
        if (anyAlive) {
            postInvalidateOnAnimation();
        } else {
            fireworksActive = false;
        }
    }

    private void drawMascot(Canvas canvas, int w, int h) {
        if (w <= 0 || h <= 0) return;
        float dp = getResources().getDisplayMetrics().density;
        long now = System.currentTimeMillis();
        if (mascotMood != 0 && now > mascotMoodUntilMs) {
            mascotMood = 0;
        }
        float t = (now % 60000L) / 1000f;
        float usableW = Math.max(200f, w - rightInsetPx);
        float cx = usableW - 34f * dp;
        float baseY = 34f * dp;
        float bob = (float) Math.sin(t * 2.8) * 2.5f * dp;
        float jump = 0f;
        float shake = 0f;
        float scale = 1f + (float) Math.sin(t * 2.8) * 0.03f;

        if (mascotMood == 1 || mascotMood == 3) {
            float jp = Math.abs((float) Math.sin(t * (mascotMood == 3 ? 12.0 : 9.0)));
            jump = -jp * (mascotMood == 3 ? 11f : 7.5f) * dp;
            scale = 1.06f + jp * 0.08f;
        } else if (mascotMood == 2) {
            shake = (float) Math.sin(t * 36.0) * 3.5f * dp;
        }

        float cy = baseY + bob + jump;
        float r = 17.5f * dp;

        canvas.save();
        canvas.translate(cx + shake, cy);
        canvas.scale(scale, scale);

        // Sombra suave debajo
        ambientPaint.setStyle(Paint.Style.FILL);
        ambientPaint.setColor(Color.argb(55, 15, 23, 42));
        canvas.drawOval(-r * 0.75f, r * 0.85f, r * 0.75f, r * 1.15f, ambientPaint);

        // Cuerpo globo terráqueo azul brillante
        ambientPaint.setColor(Color.parseColor("#0EA5E9"));
        canvas.drawCircle(0f, 0f, r, ambientPaint);

        // Continentes verdes estilizados
        ambientPaint.setColor(Color.parseColor("#4ADE80"));
        canvas.drawOval(-r * 0.72f, -r * 0.55f, -r * 0.10f, r * 0.05f, ambientPaint);
        canvas.drawOval(r * 0.15f, -r * 0.35f, r * 0.76f, r * 0.35f, ambientPaint);
        canvas.drawOval(-r * 0.35f, r * 0.25f, r * 0.15f, r * 0.72f, ambientPaint);

        // Borde blanco cristal
        ambientPaint.setStyle(Paint.Style.STROKE);
        ambientPaint.setStrokeWidth(1.8f * dp);
        ambientPaint.setColor(Color.argb(230, 255, 255, 255));
        canvas.drawCircle(0f, 0f, r, ambientPaint);

        // Ojos (parpadeo natural cada ~3.5 s en idle)
        boolean blinking = (mascotMood == 0) && ((now % 3600L) > 3440L);
        float eyeY = -2.2f * dp;
        float eyeX = 5.2f * dp;
        if (mascotMood == 1 || mascotMood == 3) {
            // Ojos felices en arco (^ ^)
            ambientPaint.setStyle(Paint.Style.STROKE);
            ambientPaint.setStrokeWidth(2.0f * dp);
            ambientPaint.setColor(Color.parseColor("#0F172A"));
            canvas.drawArc(-eyeX - 3f * dp, eyeY - 2f * dp, -eyeX + 3f * dp, eyeY + 4f * dp, 180f, 180f, false, ambientPaint);
            canvas.drawArc(eyeX - 3f * dp, eyeY - 2f * dp, eyeX + 3f * dp, eyeY + 4f * dp, 180f, 180f, false, ambientPaint);
        } else if (blinking) {
            ambientPaint.setStyle(Paint.Style.STROKE);
            ambientPaint.setStrokeWidth(1.8f * dp);
            ambientPaint.setColor(Color.parseColor("#0F172A"));
            canvas.drawLine(-eyeX - 2.5f * dp, eyeY, -eyeX + 2.5f * dp, eyeY, ambientPaint);
            canvas.drawLine(eyeX - 2.5f * dp, eyeY, eyeX + 2.5f * dp, eyeY, ambientPaint);
        } else {
            float er = (mascotMood == 2 ? 3.2f : 2.5f) * dp;
            ambientPaint.setStyle(Paint.Style.FILL);
            ambientPaint.setColor(Color.WHITE);
            canvas.drawCircle(-eyeX, eyeY, er + 1.0f * dp, ambientPaint);
            canvas.drawCircle(eyeX, eyeY, er + 1.0f * dp, ambientPaint);
            ambientPaint.setColor(Color.parseColor("#0F172A"));
            canvas.drawCircle(-eyeX, eyeY, er * 0.72f, ambientPaint);
            canvas.drawCircle(eyeX, eyeY, er * 0.72f, ambientPaint);
            ambientPaint.setColor(Color.WHITE);
            canvas.drawCircle(-eyeX - 0.8f * dp, eyeY - 0.8f * dp, 0.9f * dp, ambientPaint);
            canvas.drawCircle(eyeX - 0.8f * dp, eyeY - 0.8f * dp, 0.9f * dp, ambientPaint);
        }

        // Boca expresiva
        ambientPaint.setStyle(Paint.Style.STROKE);
        ambientPaint.setStrokeWidth(1.8f * dp);
        ambientPaint.setColor(Color.parseColor("#0F172A"));
        if (mascotMood == 2) {
            canvas.drawCircle(0f, 5.5f * dp, 2.5f * dp, ambientPaint);
        } else {
            canvas.drawArc(-4.5f * dp, 1.5f * dp, 4.5f * dp, 8.5f * dp, 15f, 150f, false, ambientPaint);
        }

        // Estrellita dorada arriba si celebra
        if (mascotMood == 1 || mascotMood == 3) {
            ambientPaint.setStyle(Paint.Style.FILL);
            ambientPaint.setColor(Color.parseColor("#FACC15"));
            canvas.drawCircle(r * 0.85f, -r * 0.85f, 3.2f * dp, ambientPaint);
            canvas.drawCircle(-r * 0.85f, -r * 0.75f, 2.4f * dp, ambientPaint);
        }

        canvas.restore();
    }

    private void drawCorrectGlow(Canvas canvas) {
        if (correctGlowStartMs <= 0L || tapRippleX < 0f || tapRippleY < 0f) return;
        long elapsed = System.currentTimeMillis() - correctGlowStartMs;
        final long duration = 520L;
        if (elapsed >= duration) {
            correctGlowStartMs = 0L;
            return;
        }
        float p = elapsed / (float) duration;
        float ease = 1f - (1f - p) * (1f - p);
        float dp = getResources().getDisplayMetrics().density;
        float r1 = (12f + ease * 46f) * dp;
        float r2 = (6f + ease * 30f) * dp;
        int alpha = (int) ((1f - p) * 210);

        ambientPaint.setStyle(Paint.Style.STROKE);
        ambientPaint.setStrokeWidth((3.2f - p * 2.0f) * dp);
        ambientPaint.setColor(Color.argb(alpha, 250, 204, 21));
        canvas.drawCircle(tapRippleX, tapRippleY, r1, ambientPaint);

        ambientPaint.setStrokeWidth((2.0f - p * 1.2f) * dp);
        ambientPaint.setColor(Color.argb((int) (alpha * 0.75f), 255, 255, 255));
        canvas.drawCircle(tapRippleX, tapRippleY, r2, ambientPaint);
        postInvalidateOnAnimation();
    }

    public void spawnFloatingScore(String text, int color) {
        if (tapRippleX < 0f || tapRippleY < 0f) return;
        this.floatText = text;
        this.floatTextColor = color;
        this.floatTextX = tapRippleX;
        this.floatTextY = tapRippleY - 12f;
        this.floatTextStartMs = System.currentTimeMillis();
        postInvalidateOnAnimation();
    }

    private void drawAmbientSea(Canvas canvas, int w, int h) {
        if (w <= 0 || h <= 0) return;
        float dp = getResources().getDisplayMetrics().density;
        long now = System.currentTimeMillis();
        float tSec = (now % 120000L) / 1000f;

        // 1. Destellos de sol suaves sobre el océano
        ambientPaint.setStyle(Paint.Style.STROKE);
        ambientPaint.setStrokeCap(Paint.Cap.ROUND);
        ambientPaint.setStrokeWidth(1.5f * dp);
        float[][] sparkles = {
                {0.08f, 0.20f, 0.0f}, {0.16f, 0.42f, 1.4f}, {0.12f, 0.72f, 2.7f},
                {0.25f, 0.88f, 0.8f}, {0.58f, 0.86f, 2.1f}, {0.72f, 0.76f, 3.5f},
                {0.66f, 0.56f, 1.1f}, {0.34f, 0.12f, 2.9f}, {0.52f, 0.14f, 0.5f}
        };
        for (float[] sp : sparkles) {
            if (seaMode == SEA_NORTH_ONLY && sp[1] > 0.24f) continue;
            float pulse = (float) Math.pow(Math.max(0.0, Math.sin(tSec * 2.1 + sp[2])), 4.0);
            if (pulse < 0.05f) continue;
            float sx = sp[0] * w;
            float sy = sp[1] * h;
            float r = (3.0f + pulse * 3.5f) * dp;
            ambientPaint.setColor(Color.argb((int) (pulse * 175), 255, 255, 255));
            canvas.drawLine(sx - r, sy, sx + r, sy, ambientPaint);
            canvas.drawLine(sx, sy - r, sx, sy + r, ambientPaint);
        }

        // 2. Veleros navegando estrictamente en el mar con estela blanca
        float[][] boats = (seaMode == SEA_NORTH_ONLY)
                ? new float[][]{{0.18f, 0.13f, 0.008f, 1f}, {0.62f, 0.16f, -0.007f, -1f}}
                : new float[][]{
                {0.06f, 0.28f, 0.008f, 1f},   // Atlántico Norte
                {0.68f, 0.64f, -0.007f, -1f}, // Mediterráneo
                {0.22f, 0.82f, 0.006f, 1f}    // Sur / Atlántico
        };
        for (float[] b : boats) {
            float bx = ((b[0] + tSec * b[2]) % 1.0f + 1.0f) % 1.0f * w;
            float by = b[1] * h + (float) Math.sin(tSec * 2.4 + b[0] * 10f) * 2.2f * dp;
            float dir = b[3];

            // Estela en V sobre el agua
            ambientPaint.setStyle(Paint.Style.STROKE);
            ambientPaint.setStrokeWidth(1.4f * dp);
            ambientPaint.setColor(Color.argb(120, 224, 242, 254));
            canvas.drawLine(bx - dir * 8f * dp, by + 3.5f * dp, bx - dir * 26f * dp, by - 2.5f * dp, ambientPaint);
            canvas.drawLine(bx - dir * 8f * dp, by + 3.5f * dp, bx - dir * 26f * dp, by + 8.5f * dp, ambientPaint);

            // Sombra suave bajo el casco
            ambientPaint.setStyle(Paint.Style.FILL);
            ambientPaint.setColor(Color.argb(55, 15, 23, 42));
            canvas.drawOval(bx - 9f * dp, by + 4.5f * dp, bx + 9f * dp, by + 8f * dp, ambientPaint);

            // Casco de madera
            ambientPaint.setColor(Color.argb(235, 120, 53, 15));
            canvas.drawRoundRect(bx - 8.5f * dp, by + 1f * dp, bx + 8.5f * dp, by + 6.5f * dp, 3f * dp, 3f * dp, ambientPaint);

            // Mástil
            ambientPaint.setStyle(Paint.Style.STROKE);
            ambientPaint.setStrokeWidth(1.3f * dp);
            ambientPaint.setColor(Color.argb(220, 71, 85, 105));
            canvas.drawLine(bx, by + 1f * dp, bx, by - 16f * dp, ambientPaint);

            // Vela mayor blanca
            ambientPaint.setStyle(Paint.Style.FILL);
            ambientPaint.setColor(Color.argb(242, 255, 255, 255));
            ambientSailPath.reset();
            ambientSailPath.moveTo(bx, by - 16f * dp);
            ambientSailPath.lineTo(bx + dir * 10f * dp, by + 0.5f * dp);
            ambientSailPath.lineTo(bx - dir * 1f * dp, by + 0.5f * dp);
            ambientSailPath.close();
            canvas.drawPath(ambientSailPath, ambientPaint);

            // Foque (vela secundaria crema suave)
            ambientPaint.setColor(Color.argb(225, 241, 245, 249));
            ambientSailPath.reset();
            ambientSailPath.moveTo(bx - dir * 1f * dp, by - 13f * dp);
            ambientSailPath.lineTo(bx - dir * 7.5f * dp, by + 0.5f * dp);
            ambientSailPath.lineTo(bx - dir * 1f * dp, by + 0.5f * dp);
            ambientSailPath.close();
            canvas.drawPath(ambientSailPath, ambientPaint);
        }

        // 3. Delfín saltando en arco con espuma blanca (cada 6.5 s, siempre bajo la tierra)
        final long dolphinCycle = 6500L;
        final long dolphinJump = 1800L;
        long dPhase = now % dolphinCycle;
        if (dPhase < dolphinJump) {
            float p = dPhase / (float) dolphinJump;
            boolean atlantic = ((now / dolphinCycle) % 2L) == 0L;
            float baseX = (seaMode == SEA_NORTH_ONLY)
                    ? (atlantic ? 0.28f : 0.66f) * w
                    : (atlantic ? 0.14f : 0.70f) * w;
            float baseY = (seaMode == SEA_NORTH_ONLY)
                    ? 0.15f * h
                    : (atlantic ? 0.56f : 0.74f) * h;
            float dir = atlantic ? 1f : -1f;
            float dx = baseX + dir * (p - 0.5f) * 44f * dp;
            float dy = baseY - (float) Math.sin(p * Math.PI) * 20f * dp;
            float rot = dir * (p - 0.5f) * 90f;

            canvas.save();
            canvas.translate(dx, dy);
            canvas.rotate(rot);
            ambientPaint.setStyle(Paint.Style.FILL);
            ambientPaint.setColor(Color.argb(220, 30, 64, 175));
            canvas.drawOval(-10f * dp, -3.5f * dp, 10f * dp, 3.5f * dp, ambientPaint);
            // Aleta dorsal
            ambientSailPath.reset();
            ambientSailPath.moveTo(-1f * dp, -3f * dp);
            ambientSailPath.lineTo(-4f * dp, -8f * dp);
            ambientSailPath.lineTo(3f * dp, -3f * dp);
            ambientSailPath.close();
            canvas.drawPath(ambientSailPath, ambientPaint);
            canvas.restore();

            // Espuma al entrar o salir del agua
            if (p < 0.25f || p > 0.75f) {
                float sp = p < 0.25f ? (p / 0.25f) : ((1f - p) / 0.25f);
                ambientPaint.setColor(Color.argb((int) (sp * 190), 255, 255, 255));
                canvas.drawCircle(dx - 5f * dp, baseY, 2.2f * dp, ambientPaint);
                canvas.drawCircle(dx + 5f * dp, baseY - 2f * dp, 2.5f * dp, ambientPaint);
            }
        }
    }

    private void drawAmbientClouds(Canvas canvas, int w, int h) {
        if (w <= 0 || h <= 0) return;
        float dp = getResources().getDisplayMetrics().density;
        long now = System.currentTimeMillis();
        float tSec = (now % 120000L) / 1000f;

        // Nubes irregulares en un único Path continuo (sin cortes de círculos superpuestos)
        ambientPaint.setStyle(Paint.Style.FILL);
        float[][] clouds = {
                {0.10f, 0.16f, 0.010f, 1.00f, 0f},
                {0.55f, 0.34f, 0.007f, 1.18f, 1f},
                {0.30f, 0.72f, 0.009f, 0.92f, 2f},
                {0.78f, 0.84f, 0.008f, 1.08f, 0f}
        };
        for (float[] cl : clouds) {
            float cx = (((cl[0] + tSec * cl[2]) % 1.28f) - 0.14f) * w;
            float cy = cl[1] * h;
            float sc = cl[3] * dp;
            int variant = (int) cl[4];

            buildCloudPath(ambientCloudPath, cx, cy, sc, variant);

            // Sombra sutil desplazada para dar volumen de atlas
            canvas.save();
            canvas.translate(2.2f * sc, 3.8f * sc);
            ambientPaint.setColor(Color.argb(26, 15, 23, 42));
            canvas.drawPath(ambientCloudPath, ambientPaint);
            canvas.restore();

            // Silueta única algodonosa con transparencia 100 % uniforme
            ambientPaint.setColor(Color.argb(92, 255, 255, 255));
            canvas.drawPath(ambientCloudPath, ambientPaint);
        }

        // Globo aerostático colorido flotando suavemente por el lateral izquierdo
        drawHotAirBalloon(canvas, w, h, dp, tSec);

        // Bandada de 3 gaviotas batiendo alas
        drawSeagulls(canvas, w, h, dp, tSec);

        // Avioneta de explorador (cruza ~6.5 s cada 13 s)
        drawExplorerPlane(canvas, w, h, dp, now);
    }

    private void drawHotAirBalloon(Canvas canvas, int w, int h, float dp, float tSec) {
        float bx = (((0.08f + tSec * 0.0045f) % 1.16f) - 0.08f) * w;
        float by = h * 0.42f + (float) Math.sin(tSec * 1.1) * 14f * dp;
        float r = 11.5f * dp;

        // Cuerdas y cesta (semitransparentes para no competir con las etiquetas)
        ambientPaint.setStyle(Paint.Style.STROKE);
        ambientPaint.setStrokeWidth(1.0f * dp);
        ambientPaint.setColor(Color.argb(110, 100, 116, 139));
        canvas.drawLine(bx - 3.5f * dp, by + r * 0.85f, bx - 2.5f * dp, by + r + 5f * dp, ambientPaint);
        canvas.drawLine(bx + 3.5f * dp, by + r * 0.85f, bx + 2.5f * dp, by + r + 5f * dp, ambientPaint);

        ambientPaint.setStyle(Paint.Style.FILL);
        ambientPaint.setColor(Color.argb(135, 146, 64, 14));
        canvas.drawRoundRect(bx - 4f * dp, by + r + 4.5f * dp, bx + 4f * dp, by + r + 9.5f * dp, 1.5f * dp, 1.5f * dp, ambientPaint);

        // Globo principal rojo coral + franjas suaves translúcidas
        ambientPaint.setColor(Color.argb(128, 239, 68, 68));
        canvas.drawCircle(bx, by, r, ambientPaint);
        ambientPaint.setColor(Color.argb(132, 250, 204, 21));
        canvas.drawOval(bx - r * 0.45f, by - r * 0.98f, bx + r * 0.45f, by + r * 0.98f, ambientPaint);
        ambientPaint.setColor(Color.argb(115, 56, 189, 248));
        canvas.drawOval(bx - r * 0.16f, by - r * 0.98f, bx + r * 0.16f, by + r * 0.98f, ambientPaint);
    }

    private void drawMapShimmer(Canvas canvas, int w, int h) {
        if (w <= 0 || h <= 0) return;
        long now = System.currentTimeMillis();
        final long cycleMs = 9000L;
        final long sweepMs = 1500L;
        long phase = now % cycleMs;
        if (phase > sweepMs) return;

        float p = phase / (float) sweepMs;
        float usableW = Math.max(200f, w - rightInsetPx);
        float bandW = usableW * 0.16f;
        float x = -bandW + (usableW + bandW * 2.5f) * p;
        int alpha = (int) (Math.sin(p * Math.PI) * 30f);

        ambientPaint.setStyle(Paint.Style.FILL);
        ambientPaint.setColor(Color.argb(alpha, 255, 255, 255));
        ambientSailPath.reset();
        ambientSailPath.moveTo(x, 0f);
        ambientSailPath.lineTo(x + bandW, 0f);
        ambientSailPath.lineTo(x + bandW - h * 0.35f, h);
        ambientSailPath.lineTo(x - h * 0.35f, h);
        ambientSailPath.close();
        canvas.drawPath(ambientSailPath, ambientPaint);
    }

    private void drawSeagulls(Canvas canvas, int w, int h, float dp, float tSec) {
        float baseX = (((0.65f - tSec * 0.018f) % 1.24f + 1.24f) % 1.24f - 0.12f) * w;
        float baseY = h * 0.22f + (float) Math.sin(tSec * 1.4) * 8f * dp;
        float[][] offsets = {{0f, 0f, 0f}, {16f, -9f, 1.1f}, {20f, 10f, 2.2f}};

        ambientPaint.setStyle(Paint.Style.STROKE);
        ambientPaint.setStrokeWidth(1.6f * dp);
        ambientPaint.setStrokeCap(Paint.Cap.ROUND);
        ambientPaint.setColor(Color.argb(210, 255, 255, 255));
        for (float[] o : offsets) {
            float gx = baseX + o[0] * dp;
            float gy = baseY + o[1] * dp;
            float flap = (float) Math.sin(tSec * 7.5 + o[2]) * 4.5f * dp;
            ambientSailPath.reset();
            ambientSailPath.moveTo(gx - 7f * dp, gy + flap);
            ambientSailPath.quadTo(gx - 3.5f * dp, gy - 4f * dp, gx, gy);
            ambientSailPath.quadTo(gx + 3.5f * dp, gy - 4f * dp, gx + 7f * dp, gy + flap);
            canvas.drawPath(ambientSailPath, ambientPaint);
        }
    }

    private void drawExplorerPlane(Canvas canvas, int w, int h, float dp, long now) {
        final long cycleMs = 28000L;
        final long flightMs = 6800L;
        long phase = now % cycleMs;
        if (phase > flightMs) return;

        float p = phase / (float) flightMs;
        boolean leftToRight = ((now / cycleMs) % 2L) == 0L;
        float startX = leftToRight ? -36f * dp : w + 36f * dp;
        float endX = leftToRight ? w + 36f * dp : -36f * dp;
        float startY = leftToRight ? h * 0.78f : h * 0.24f;
        float endY = leftToRight ? h * 0.18f : h * 0.72f;

        float px = startX + (endX - startX) * p;
        float py = startY + (endY - startY) * p + (float) Math.sin(p * Math.PI * 3.0) * 6f * dp;
        float angleDeg = (float) Math.toDegrees(Math.atan2(endY - startY, endX - startX));

        // Estela punteada blanca suave detrás de la avioneta
        ambientPaint.setStyle(Paint.Style.FILL);
        for (int i = 1; i <= 7; i++) {
            float tp = p - i * 0.016f;
            if (tp < 0f) break;
            float tx = startX + (endX - startX) * tp;
            float ty = startY + (endY - startY) * tp + (float) Math.sin(tp * Math.PI * 3.0) * 6f * dp;
            int a = (int) ((1f - i / 8f) * 145);
            ambientPaint.setColor(Color.argb(a, 255, 255, 255));
            canvas.drawCircle(tx, ty, (2.2f - i * 0.18f) * dp, ambientPaint);
        }

        // Avioneta orientada en la dirección de vuelo
        canvas.save();
        canvas.translate(px, py);
        canvas.rotate(angleDeg);

        // Sombra ligera
        ambientPaint.setColor(Color.argb(45, 15, 23, 42));
        canvas.drawOval(-7f * dp, 2f * dp, 7f * dp, 5.5f * dp, ambientPaint);

        // Alas principales (rojo coral explorador)
        ambientPaint.setColor(Color.argb(235, 239, 68, 68));
        canvas.drawRoundRect(-2.5f * dp, -11.5f * dp, 3.5f * dp, 11.5f * dp, 2f * dp, 2f * dp, ambientPaint);

        // Fuselaje blanco
        ambientPaint.setColor(Color.argb(245, 255, 255, 255));
        ambientPlanePath.reset();
        ambientPlanePath.moveTo(10f * dp, 0f);
        ambientPlanePath.lineTo(-8f * dp, -2.6f * dp);
        ambientPlanePath.lineTo(-10f * dp, 0f);
        ambientPlanePath.lineTo(-8f * dp, 2.6f * dp);
        ambientPlanePath.close();
        canvas.drawPath(ambientPlanePath, ambientPaint);

        // Cola trasera roja
        ambientPaint.setColor(Color.argb(235, 239, 68, 68));
        canvas.drawRoundRect(-10f * dp, -4.5f * dp, -7f * dp, 4.5f * dp, 1.2f * dp, 1.2f * dp, ambientPaint);

        canvas.restore();
    }

    private void buildCloudPath(Path p, float x, float y, float s, int variant) {
        p.reset();
        if (variant == 1) {
            // Nube alargada asimétrica (cumulus estirado)
            p.moveTo(x - 42f * s, y + 10f * s);
            p.cubicTo(x - 50f * s, y + 8f * s, x - 48f * s, y - 8f * s, x - 34f * s, y - 9f * s);
            p.cubicTo(x - 32f * s, y - 24f * s, x - 12f * s, y - 28f * s, x - 2f * s, y - 18f * s);
            p.cubicTo(x + 8f * s, y - 30f * s, x + 30f * s, y - 26f * s, x + 34f * s, y - 10f * s);
            p.cubicTo(x + 48f * s, y - 10f * s, x + 54f * s, y + 6f * s, x + 42f * s, y + 11f * s);
            p.cubicTo(x + 20f * s, y + 14f * s, x - 18f * s, y + 13f * s, x - 42f * s, y + 10f * s);
        } else if (variant == 2) {
            // Nube compacta con pico desplazado a la izquierda
            p.moveTo(x - 34f * s, y + 10f * s);
            p.cubicTo(x - 44f * s, y + 7f * s, x - 40f * s, y - 11f * s, x - 26f * s, y - 12f * s);
            p.cubicTo(x - 22f * s, y - 28f * s, x + 2f * s, y - 31f * s, x + 10f * s, y - 16f * s);
            p.cubicTo(x + 22f * s, y - 22f * s, x + 36f * s, y - 12f * s, x + 32f * s, y - 1f * s);
            p.cubicTo(x + 41f * s, y + 2f * s, x + 39f * s, y + 11f * s, x + 28f * s, y + 11f * s);
            p.cubicTo(x + 8f * s, y + 13f * s, x - 14f * s, y + 13f * s, x - 34f * s, y + 10f * s);
        } else {
            // Nube clásica orgánica irregular de 4 lóbulos
            p.moveTo(x - 38f * s, y + 11f * s);
            p.cubicTo(x - 48f * s, y + 9f * s, x - 46f * s, y - 7f * s, x - 32f * s, y - 8f * s);
            p.cubicTo(x - 28f * s, y - 22f * s, x - 10f * s, y - 24f * s, x - 4f * s, y - 15f * s);
            p.cubicTo(x + 3f * s, y - 31f * s, x + 25f * s, y - 29f * s, x + 28f * s, y - 12f * s);
            p.cubicTo(x + 42f * s, y - 13f * s, x + 48f * s, y + 4f * s, x + 36f * s, y + 10f * s);
            p.cubicTo(x + 14f * s, y + 14f * s, x - 16f * s, y + 14f * s, x - 38f * s, y + 11f * s);
        }
        p.close();
    }

    private void drawFloatingScore(Canvas canvas) {
        if (floatText == null || floatTextStartMs <= 0L) return;
        long elapsed = System.currentTimeMillis() - floatTextStartMs;
        final long duration = 900L;
        if (elapsed >= duration) {
            floatText = null;
            floatTextStartMs = 0L;
            return;
        }
        float p = elapsed / (float) duration;
        float ease = 1f - (1f - p) * (1f - p);
        float y = floatTextY - ease * 64f;
        int alpha = (int) ((1f - p * p) * 255);
        float textSize = 36f + (1f - ease) * 10f;

        floatTextShadowPaint.setTextAlign(Paint.Align.CENTER);
        floatTextShadowPaint.setTextSize(textSize);
        floatTextShadowPaint.setFakeBoldText(true);
        floatTextShadowPaint.setColor(Color.argb((int) (alpha * 0.7f), 2, 10, 26));
        canvas.drawText(floatText, floatTextX + 2f, y + 3f, floatTextShadowPaint);

        floatTextPaint.setTextAlign(Paint.Align.CENTER);
        floatTextPaint.setTextSize(textSize);
        floatTextPaint.setFakeBoldText(true);
        floatTextPaint.setColor(Color.argb(alpha, Color.red(floatTextColor), Color.green(floatTextColor), Color.blue(floatTextColor)));
        canvas.drawText(floatText, floatTextX, y, floatTextPaint);
        postInvalidateOnAnimation();
    }

    public void playEntranceZoom() {
        animate().cancel();
        setScaleX(0.84f);
        setScaleY(0.84f);
        setAlpha(0.55f);
        animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(680L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(2.2f))
                .start();
    }

    private void drawTapRipple(Canvas canvas) {
        if (tapRippleStartMs <= 0L) return;
        long elapsed = System.currentTimeMillis() - tapRippleStartMs;
        final long duration = 480L;
        if (elapsed >= duration) {
            tapRippleStartMs = 0L;
            return;
        }
        float p = elapsed / (float) duration;
        float ease = 1f - (1f - p) * (1f - p);
        int alphaOuter = (int) ((1f - p) * 210);
        int alphaInner = (int) ((1f - p) * 160);
        tapRipplePaint.setStyle(Paint.Style.STROKE);
        tapRipplePaint.setStrokeWidth(3.5f * (1f - p * 0.5f));
        tapRipplePaint.setColor(Color.argb(alphaOuter, 56, 189, 248));
        canvas.drawCircle(tapRippleX, tapRippleY, 12f + ease * 58f, tapRipplePaint);

        tapRipplePaint.setStrokeWidth(2.2f);
        tapRipplePaint.setColor(Color.argb(alphaInner, 250, 204, 21));
        canvas.drawCircle(tapRippleX, tapRippleY, 6f + ease * 34f, tapRipplePaint);

        // Chispitas mágicas radiales al tocar cualquier territorio
        float dp = getResources().getDisplayMetrics().density;
        tapRipplePaint.setStyle(Paint.Style.FILL);
        int[] sparkColors = {0xFFFACC15, 0xFF38BDF8, 0xFF4ADE80, 0xFFF472B6};
        for (int i = 0; i < 8; i++) {
            double ang = i * (Math.PI / 4.0) + 0.35;
            float dist = (10f + ease * 30f) * dp;
            float sx = tapRippleX + (float) (Math.cos(ang) * dist);
            float sy = tapRippleY + (float) (Math.sin(ang) * dist);
            int c = sparkColors[i % sparkColors.length];
            tapRipplePaint.setColor(Color.argb(alphaOuter, Color.red(c), Color.green(c), Color.blue(c)));
            canvas.drawCircle(sx, sy, (2.6f * (1f - p * 0.6f)) * dp, tapRipplePaint);
        }
        postInvalidateOnAnimation();
    }

    private void drawAnimatedSeaWaves(Canvas canvas, int w, int h) {
        float spacingX = 96f;
        float spacingY = 56f;
        float driftX = (seaPhase * 13f) % spacingX;
        int row = 0;
        for (float y = 22f; y < h + spacingY; y += spacingY) {
            float rowOffset = (row % 2 == 0) ? 0f : spacingX * 0.5f;
            float bobY = (float) Math.sin(seaPhase * 1.15f + row * 0.9f) * 3.0f;
            seaWavePaint.setStrokeWidth((row % 2 == 0) ? 2.1f : 1.5f);
            seaWavePaint.setColor((row % 2 == 0) ? Color.parseColor("#75FFFFFF") : Color.parseColor("#300369A1"));
            for (float x = -spacingX + driftX + rowOffset; x < w + spacingX; x += spacingX) {
                wavePath.reset();
                wavePath.moveTo(x - 18f, y + bobY);
                wavePath.quadTo(x - 9f, y - 4.8f + bobY, x, y + bobY);
                wavePath.quadTo(x + 9f, y + 4.8f + bobY, x + 18f, y + bobY);
                canvas.drawPath(wavePath, seaWavePaint);
            }
            // Reflejos solares y destellos en estrella (sparkles) sobre el agua
            if (row % 2 == 0) {
                for (int g = 0; g < 5; g++) {
                    float gx = ((g * 0.21f + (row * 0.13f)) % 1f) * w + (float) Math.sin(seaPhase * 0.6f + g) * 8f;
                    float gy = y + bobY;
                    float shimmer = 0.5f + 0.5f * (float) Math.sin(seaPhase * 1.7f + row * 1.9f + g * 2.5f);
                    if (shimmer > 0.40f) {
                        float intensity = (shimmer - 0.40f) / 0.60f;
                        int alpha = Math.round(intensity * 210f);
                        fillPaint.setShader(null);
                        fillPaint.setColor(Color.argb(alpha, 255, 255, 255));
                        // Reflejo horizontal suave
                        float rw = 8f + intensity * 12f;
                        canvas.drawOval(gx - rw, gy - 1.6f, gx + rw, gy + 1.6f, fillPaint);
                        // Chispa vertical en cruz cuando alcanza el pico de brillo
                        if (intensity > 0.55f) {
                            float rh = 4f + intensity * 5.5f;
                            canvas.drawOval(gx - 1.2f, gy - rh, gx + 1.2f, gy + rh, fillPaint);
                        }
                    }
                }
            }
            row++;
        }
        // Banda diagonal sutil de brillo solar deslizándose lentamente sobre el mar
        float sweepX = ((seaPhase * 16f) % (w + h)) - h * 0.4f;
        fillPaint.setShader(new LinearGradient(
                sweepX, 0f, sweepX + 180f, 180f,
                new int[]{0x00FFFFFF, 0x26FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(0f, 0f, w, h, fillPaint);
        fillPaint.setShader(null);
        fillPaint.setAlpha(255);
    }

    private void drawCompassRose(Canvas canvas, float cx, float cy, float r) {
        // Círculo cristal de fondo
        compassPaint.setStyle(Paint.Style.FILL);
        compassPaint.setColor(Color.parseColor("#66FFFFFF"));
        canvas.drawCircle(cx, cy, r + 6f, compassPaint);
        compassPaint.setStyle(Paint.Style.STROKE);
        compassPaint.setStrokeWidth(1.4f);
        compassPaint.setColor(Color.parseColor("#660369A1"));
        canvas.drawCircle(cx, cy, r + 6f, compassPaint);

        // Aguja Norte (rojo/azul) y Sur/Este/Oeste con oscilación magnética viva
        canvas.save();
        float compassSwing = (float) (Math.sin(System.currentTimeMillis() / 1050.0) * 7.5);
        canvas.rotate(compassSwing, cx, cy);
        compassPaint.setStyle(Paint.Style.FILL);
        Path north = new Path();
        north.moveTo(cx, cy - r * 0.72f);
        north.lineTo(cx - 4.5f, cy);
        north.lineTo(cx + 4.5f, cy);
        north.close();
        compassPaint.setColor(Color.parseColor("#DC2626"));
        canvas.drawPath(north, compassPaint);

        Path south = new Path();
        south.moveTo(cx, cy + r * 0.72f);
        south.lineTo(cx - 4.5f, cy);
        south.lineTo(cx + 4.5f, cy);
        south.close();
        compassPaint.setColor(Color.parseColor("#0284C7"));
        canvas.drawPath(south, compassPaint);

        Path eastWest = new Path();
        eastWest.moveTo(cx - r * 0.62f, cy);
        eastWest.lineTo(cx, cy - 3.5f);
        eastWest.lineTo(cx + r * 0.62f, cy);
        eastWest.lineTo(cx, cy + 3.5f);
        eastWest.close();
        compassPaint.setColor(Color.parseColor("#0369A1"));
        canvas.drawPath(eastWest, compassPaint);

        compassPaint.setColor(Color.parseColor("#FFFFFF"));
        canvas.drawCircle(cx, cy, 2.4f, compassPaint);
        canvas.restore();

        // Cardinales
        canvas.drawText("N", cx, cy - r * 0.80f - 1f, compassTextPaint);
        canvas.drawText("S", cx, cy + r * 0.80f + 9f, compassTextPaint);
        canvas.drawText("O", cx - r * 0.92f - 4f, cy + 4f, compassTextPaint);
        canvas.drawText("E", cx + r * 0.92f + 4f, cy + 4f, compassTextPaint);
    }

    private void drawSummitMarker(Canvas canvas, float cx, float cy, float size, int color, boolean hasSnow) {
        Path tri = new Path();
        tri.moveTo(cx, cy - size);
        tri.lineTo(cx - size * 0.85f, cy + size * 0.65f);
        tri.lineTo(cx + size * 0.85f, cy + size * 0.65f);
        tri.close();
        mountainPeakPaint.setColor(color);
        canvas.drawPath(tri, mountainPeakPaint);
        if (hasSnow) {
            Path snow = new Path();
            snow.moveTo(cx, cy - size);
            snow.lineTo(cx - size * 0.35f, cy - size * 0.25f);
            snow.lineTo(cx + size * 0.35f, cy - size * 0.25f);
            snow.close();
            canvas.drawPath(snow, mountainSnowPaint);
        }
    }

    private static String shortMountainLabel(String name) {
        return name.replace("Cordillera ", "")
                .replace("Sistema ", "")
                .replace("Serra de ", "")
                .replace(" (Canarias)", "");
    }

    private void drawFloatingBubble(Canvas canvas, RegionItem item) {
        String title = item.name;
        String sub = item.capital != null && !item.capital.isEmpty() ? item.capital : "";
        float tw = Math.max(bubbleTitlePaint.measureText(title), bubbleSubPaint.measureText(sub));
        float bw = tw + 34f;
        float bh = sub.isEmpty() ? 32f : 48f;
        float inv = 1f / Math.max(1f, userScale);
        canvas.save();
        canvas.scale(inv, inv, item.labelX, item.labelY);
        float cx = (userScale > 1.2f)
                ? item.labelX
                : Math.max(bw / 2f + 12f, Math.min(SpainMapData.MAP_WIDTH - bw / 2f - 12f, item.labelX));
        float cy = (userScale > 1.2f)
                ? (item.labelY - 18f)
                : Math.max(bh + 12f, item.labelY - 26f);
        RectF rect = new RectF(cx - bw / 2f, cy - bh, cx + bw / 2f, cy);
        canvas.drawRoundRect(rect, 12f, 12f, bubbleBgPaint);
        canvas.drawRoundRect(rect, 12f, 12f, bubbleStrokePaint);
        if (sub.isEmpty()) {
            canvas.drawText(title, cx, cy - 11f, bubbleTitlePaint);
        } else {
            canvas.drawText(title, cx, cy - 26f, bubbleTitlePaint);
            canvas.drawText(sub, cx, cy - 10f, bubbleSubPaint);
        }
        canvas.restore();
    }

    private static int blendWithWhite(int color, float ratio) {
        int r = Math.min(255, Math.round(Color.red(color) + (255 - Color.red(color)) * ratio));
        int g = Math.min(255, Math.round(Color.green(color) + (255 - Color.green(color)) * ratio));
        int b = Math.min(255, Math.round(Color.blue(color) + (255 - Color.blue(color)) * ratio));
        return Color.rgb(r, g, b);
    }

    private static int blendWithBlack(int color, float ratio) {
        int r = Math.max(0, Math.round(Color.red(color) * (1f - ratio)));
        int g = Math.max(0, Math.round(Color.green(color) * (1f - ratio)));
        int b = Math.max(0, Math.round(Color.blue(color) * (1f - ratio)));
        return Color.rgb(r, g, b);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!communityMode) {
            scaleDetector.onTouchEvent(event);
        }
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                downX = lastX = event.getX();
                downY = lastY = event.getY();
                isDragging = false;
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                isDragging = true;
                return true;
            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerCount() >= 2) {
                    int remainIdx = (event.getActionIndex() == 0) ? 1 : 0;
                    lastX = downX = event.getX(remainIdx);
                    lastY = downY = event.getY(remainIdx);
                }
                isDragging = true;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!communityMode && !scaleDetector.isInProgress() && userScale > 1.02f) {
                    float dx = event.getX() - lastX;
                    float dy = event.getY() - lastY;
                    if (Math.hypot(event.getX() - downX, event.getY() - downY) > 10f) {
                        isDragging = true;
                        panX += dx;
                        panY += dy;
                        invalidate();
                    }
                }
                lastX = event.getX();
                lastY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
                if (!isDragging && (communityMode || !scaleDetector.isInProgress())) {
                    handleTap(event.getX(), event.getY());
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void handleTap(float screenX, float screenY) {
        tapRippleX = screenX;
        tapRippleY = screenY;
        tapRippleStartMs = System.currentTimeMillis();
        postInvalidateOnAnimation();
        float[] pt = new float[]{screenX, screenY};
        inverseMatrix.mapPoints(pt);
        float mx = pt[0];
        float my = pt[1];

        if (communityMode) {
            RegionItem closest = null;
            double bestDist = 11.0;
            for (RegionItem item : communityItems) {
                if (item.polygons.isEmpty()) continue;
                float[] pts = item.polygons.get(0);
                if ("river".equals(item.ccaa) && pts.length >= 4) {
                    for (int k = 0; k < pts.length - 2; k += 2) {
                        double d = distToSegment(mx, my, pts[k], pts[k + 1], pts[k + 2], pts[k + 3]);
                        if (d < bestDist) {
                            bestDist = d;
                            closest = item;
                        }
                    }
                } else if (pts.length >= 2) {
                    double d = Math.hypot(mx - pts[0], my - pts[1]);
                    if (d < bestDist) {
                        bestDist = d;
                        closest = item;
                    }
                }
            }
            if (closest != null) {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (tapListener != null) {
                    tapListener.onRegionTapped(closest);
                }
            }
            return;
        }
        if (coastMode) {
            boolean isOceansTap = !coastItems.isEmpty() && "ocean".equals(coastItems.get(0).ccaa);
            if (isOceansTap) {
                // Si el toque cae en tierra firme (continente), ignorar para no disparar un océano
                for (RegionItem land : regions) {
                    for (float[] lp : land.polygons) {
                        if (lp.length >= 6 && pointInPolygon(mx, my, lp)) {
                            return;
                        }
                    }
                }
                for (RegionItem item : coastItems) {
                    for (float[] poly : item.polygons) {
                        if (poly.length >= 6 && pointInPolygon(mx, my, poly)) {
                            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            if (tapListener != null) {
                                tapListener.onRegionTapped(item);
                            }
                            return;
                        }
                    }
                }
                return;
            }
            RegionItem closest = null;
            double bestDist = 28.0;
            for (RegionItem item : coastItems) {
                if (item.polygons.isEmpty() || item.polygons.get(0).length < 2) continue;
                float px = item.polygons.get(0)[0];
                float py = item.polygons.get(0)[1];
                double d = Math.hypot(mx - px, my - py);
                if (d < bestDist) {
                    bestDist = d;
                    closest = item;
                }
            }
            if (closest != null) {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (tapListener != null) {
                    tapListener.onRegionTapped(closest);
                }
            }
            return;
        }
        if (mountainMode) {
            RegionItem closest = null;
            double bestDist = 26.0;
            for (RegionItem item : mountainItems) {
                if (item.polygons.isEmpty()) continue;
                float[] pts = item.polygons.get(0);
                for (int k = 0; k < pts.length - 2; k += 2) {
                    double d = distToSegment(mx, my, pts[k], pts[k + 1], pts[k + 2], pts[k + 3]);
                    if (d < bestDist) {
                        bestDist = d;
                        closest = item;
                    }
                }
            }
            if (closest != null) {
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (tapListener != null) {
                    tapListener.onRegionTapped(closest);
                }
            }
            return;
        }

        if (riverMode) {
            RegionItem closest = null;
            double bestDist = 22.0;
            for (RegionItem item : riverItems) {
                if (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa)) continue;
                if (item.polygons.isEmpty()) continue;
                float[] pts = item.polygons.get(0);
                for (int k = 0; k < pts.length - 2; k += 2) {
                    double d = distToSegment(mx, my, pts[k], pts[k + 1], pts[k + 2], pts[k + 3]);
                    if (d < bestDist) {
                        bestDist = d;
                        closest = item;
                    }
                }
            }
            if (closest != null) {
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (tapListener != null) {
                    tapListener.onRegionTapped(closest);
                }
            }
            return;
        }

        // Prioridad táctil amplia para Ceuta y Melilla (dedos pequeños sin fallar)
        for (int i = regions.size() - 1; i >= 0; i--) {
            RegionItem item = regions.get(i);
            if ("ceuta".equals(item.id) || "melilla".equals(item.id)) {
                if (Math.hypot(mx - item.labelX, my - item.labelY) <= 26f) {
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (tapListener != null) {
                        tapListener.onRegionTapped(item);
                    }
                    return;
                }
            }
        }

        for (int i = regions.size() - 1; i >= 0; i--) {
            RegionItem item = regions.get(i);
            if (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa)) {
                continue;
            }
            for (float[] poly : item.polygons) {
                if (pointInPolygon(mx, my, poly)) {
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (tapListener != null) {
                        tapListener.onRegionTapped(item);
                    }
                    return;
                }
            }
        }

        // Respaldo inteligente para todo el recuadro de Islas Canarias (agua entre islas)
        if (mx >= 8f && mx <= 248f && my >= 564f && my <= 678f) {
            RegionItem bestCanarias = null;
            double bestDist = Double.MAX_VALUE;
            for (RegionItem item : regions) {
                if ("canarias".equals(item.id)) {
                    bestCanarias = item;
                    break;
                }
                if ("sc_tenerife".equals(item.id) || "las_palmas".equals(item.id)) {
                    double d = Math.hypot(mx - item.labelX, my - item.labelY);
                    if (d < bestDist) {
                        bestDist = d;
                        bestCanarias = item;
                    }
                }
            }
            if (bestCanarias != null) {
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (tapListener != null) {
                    tapListener.onRegionTapped(bestCanarias);
                }
                return;
            }
        }

        // Respaldo táctil inteligente por cercanía para islas y países pequeños (Caribe, Malta, Andorra...)
        float totalScale = Math.max(0.1f, baseScale * userScale);
        double maxMapDist = Math.min(24.0, (30.0 * getResources().getDisplayMetrics().density) / totalScale);
        RegionItem closestRegion = null;
        double bestDist = maxMapDist;
        for (RegionItem item : regions) {
            if (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa)) {
                continue;
            }
            if (mutedPlayIds.contains(item.id)) {
                continue;
            }
            double d = Math.hypot(mx - item.labelX, my - item.labelY);
            if (d < bestDist) {
                bestDist = d;
                closestRegion = item;
            }
            for (float[] poly : item.polygons) {
                for (int k = 0; k + 1 < poly.length; k += 2) {
                    double dp = Math.hypot(mx - poly[k], my - poly[k + 1]);
                    if (dp < bestDist) {
                        bestDist = dp;
                        closestRegion = item;
                    }
                }
            }
        }
        if (closestRegion != null) {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (tapListener != null) {
                tapListener.onRegionTapped(closestRegion);
            }
        }
    }

    private static double distToSegment(float px, float py, float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        if (dx == 0f && dy == 0f) return Math.hypot(px - x1, py - y1);
        float t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
        t = Math.max(0f, Math.min(1f, t));
        return Math.hypot(px - (x1 + t * dx), py - (y1 + t * dy));
    }

    private boolean drawNonOverlappingLabel(Canvas canvas, String text, float x, float y, List<RectF> placed, float textSize) {
        float prevSize = labelPaint.getTextSize();
        float prevHaloSize = labelHaloPaint.getTextSize();
        float prevHaloW = labelHaloPaint.getStrokeWidth();
        float effSize = Math.max(2.6f, textSize / (float) Math.pow(Math.max(1f, userScale), 0.85));
        labelPaint.setTextSize(effSize);
        labelHaloPaint.setTextSize(effSize);
        labelHaloPaint.setStrokeWidth(Math.max(1.1f, effSize * 0.28f));

        float padX = Math.max(2.2f, effSize * 0.45f);
        float padY = Math.max(1.4f, effSize * 0.30f);
        float w = labelPaint.measureText(text) + padX;
        float h = effSize + padY;
        float[] dyOptions = {0f, -h * 0.95f, h * 0.95f};
        float chosenY = y;
        RectF chosenBox = null;
        for (float dy : dyOptions) {
            float cy = y + dy;
            RectF box = new RectF(x - w * 0.5f, cy - h * 0.85f, x + w * 0.5f, cy + h * 0.25f);
            boolean overlaps = false;
            for (RectF other : placed) {
                if (RectF.intersects(box, other)) {
                    overlaps = true;
                    break;
                }
            }
            if (!overlaps) {
                chosenY = cy;
                chosenBox = box;
                break;
            }
        }
        boolean drawn = false;
        if (chosenBox != null) {
            placed.add(chosenBox);
            canvas.drawText(text, x, chosenY, labelHaloPaint);
            canvas.drawText(text, x, chosenY, labelPaint);
            drawn = true;
        }
        labelPaint.setTextSize(prevSize);
        labelHaloPaint.setTextSize(prevHaloSize);
        labelHaloPaint.setStrokeWidth(prevHaloW);
        return drawn;
    }

    private final Path coastShapePath = new Path();

    private static float getCoastOrientationDeg(String id) {
        if (id == null) return 0f;
        switch (id) {
            case "penas":
            case "estaca_bares":
            case "matxitxako":
                return -90f;   // Hacia el norte (Cantábrico)
            case "finisterre":
                return 195f;   // Hacia el oeste-suroeste (Atlántico)
            case "creus":
                return -15f;   // Hacia el este-noreste (Mediterráneo)
            case "nao":
            case "palos":
                return 15f;    // Hacia el este (Mediterráneo)
            case "gata":
                return 135f;   // Hacia el sureste (Mediterráneo)
            case "tarifa":
                return 105f;   // Hacia el sur (Estrecho)
            case "trafalgar":
                return 145f;   // Hacia el suroeste (Atlántico)
            case "delta_ebro":
                return 10f;    // Abanico hacia el este (Mediterráneo)
            case "estrecho_gibraltar":
                return -8f;    // Paso horizontal Atlántico-Mediterráneo
            case "golfo_vizcaya":
                return 135f;   // Arco abrazando el rincón del Cantábrico
            case "golfo_cadiz":
                return 45f;    // Arco abrazando la costa de Huelva/Cádiz
            case "golfo_valencia":
                return 180f;   // Arco abrazando la costa levantina
            case "bahia_palma":
                return -120f;  // Arco abrazando el sur de Mallorca
            default:
                return 0f;
        }
    }

    private void drawCoastFeatureShape(Canvas canvas, RegionItem item, float px, float py, int col, boolean isElim, float pulse) {
        float scale = isElim ? 0.72f : 1.0f;
        if ("park".equals(item.ccaa)) {
            canvas.save();
            canvas.translate(px, py);
            canvas.scale(scale, scale);
            if (!isElim && pulse > 0.01f) {
                fillPaint.setShader(null);
                // Halo de bosque verde suave alrededor del Parque Nacional
                fillPaint.setColor(Color.argb(45, 34, 197, 94));
                canvas.drawCircle(0f, 1f, 16.5f, fillPaint);
                fillPaint.setColor(Color.argb(Math.round((1f - pulse) * 140f), Color.red(col), Color.green(col), Color.blue(col)));
                canvas.drawCircle(0f, 0f, 11.5f + pulse * 7.5f, fillPaint);
                fillPaint.setAlpha(255);
            }
            // Sombra en la base
            fillPaint.setShader(null);
            fillPaint.setColor(Color.argb(70, 15, 23, 42));
            canvas.drawOval(-8.5f, 7.5f, 8.5f, 11.2f, fillPaint);
            // Tronco
            fillPaint.setColor(isElim ? Color.parseColor("#64748B") : Color.parseColor("#78350F"));
            canvas.drawRect(-2.0f, 4.0f, 2.0f, 9.2f, fillPaint);
            // Copa inferior del pino
            coastShapePath.reset();
            coastShapePath.moveTo(0f, -5.0f);
            coastShapePath.lineTo(-9.5f, 5.2f);
            coastShapePath.lineTo(9.5f, 5.2f);
            coastShapePath.close();
            fillPaint.setColor(col);
            canvas.drawPath(coastShapePath, fillPaint);
            strokePaint.setStrokeWidth(1.4f);
            canvas.drawPath(coastShapePath, strokePaint);
            // Copa superior más luminosa
            coastShapePath.reset();
            coastShapePath.moveTo(0f, -12.0f);
            coastShapePath.lineTo(-6.8f, -1.8f);
            coastShapePath.lineTo(6.8f, -1.8f);
            coastShapePath.close();
            fillPaint.setColor(isElim ? Color.parseColor("#CBD5E1") : Color.parseColor("#4ADE80"));
            canvas.drawPath(coastShapePath, fillPaint);
            canvas.drawPath(coastShapePath, strokePaint);
            canvas.restore();
            return;
        }
        if ("island".equals(item.ccaa)) {
            canvas.save();
            canvas.translate(px, py);
            canvas.scale(scale, scale);
            if (!isElim && pulse > 0.01f) {
                // Dos anillos de oleaje animado alrededor de la isla
                float r1 = 9.5f + pulse * 8.0f;
                float r2 = 12.5f + ((pulse + 0.5f) % 1.0f) * 8.0f;
                ccaaLinePaint.setStrokeWidth(1.5f);
                ccaaLinePaint.setColor(Color.argb(Math.round((1f - pulse) * 165f), 56, 189, 248));
                canvas.drawCircle(0f, 0f, r1, ccaaLinePaint);
                ccaaLinePaint.setColor(Color.argb(Math.round((1f - ((pulse + 0.5f) % 1.0f)) * 130f), 186, 230, 253));
                canvas.drawCircle(0f, 0f, r2, ccaaLinePaint);
                fillPaint.setShader(null);
                fillPaint.setColor(Color.argb(Math.round((1f - pulse) * 115f), Color.red(col), Color.green(col), Color.blue(col)));
                canvas.drawCircle(0f, 0f, 9.5f + pulse * 5.5f, fillPaint);
                fillPaint.setAlpha(255);
            }
            fillPaint.setShader(null);
            fillPaint.setColor(col);
            canvas.drawCircle(0f, 0f, 8.2f, fillPaint);
            strokePaint.setStrokeWidth(1.8f);
            canvas.drawCircle(0f, 0f, 8.2f, strokePaint);
            // Estrella/brillo interior
            fillPaint.setColor(Color.WHITE);
            canvas.drawCircle(-2.2f, -2.2f, 2.2f, fillPaint);
            canvas.restore();
            return;
        }
        if ("peak".equals(item.ccaa)) {
            canvas.save();
            canvas.translate(px, py);
            canvas.scale(scale, scale);
            if (!isElim && pulse > 0.01f) {
                fillPaint.setShader(null);
                fillPaint.setColor(Color.argb(Math.round((1f - pulse) * 135f), Color.red(col), Color.green(col), Color.blue(col)));
                canvas.drawCircle(0f, 0f, 11f + pulse * 7.5f, fillPaint);
                fillPaint.setAlpha(255);
            }
            // Sombra suave en la base
            fillPaint.setShader(null);
            fillPaint.setColor(Color.argb(75, 15, 23, 42));
            canvas.drawOval(-11.5f, 6.2f, 11.5f, 11.0f, fillPaint);
            // Ladera izquierda iluminada
            coastShapePath.reset();
            coastShapePath.moveTo(0f, -13.0f);
            coastShapePath.lineTo(-11.5f, 8.8f);
            coastShapePath.lineTo(0f, 8.8f);
            coastShapePath.close();
            fillPaint.setColor(col);
            canvas.drawPath(coastShapePath, fillPaint);
            // Ladera derecha en sombra 3D
            coastShapePath.reset();
            coastShapePath.moveTo(0f, -13.0f);
            coastShapePath.lineTo(0f, 8.8f);
            coastShapePath.lineTo(11.5f, 8.8f);
            coastShapePath.close();
            fillPaint.setColor(Color.rgb(
                    Math.max(0, Math.round(Color.red(col) * 0.68f)),
                    Math.max(0, Math.round(Color.green(col) * 0.68f)),
                    Math.max(0, Math.round(Color.blue(col) * 0.68f))
            ));
            canvas.drawPath(coastShapePath, fillPaint);
            // Casquete de nieve brillante en la cumbre
            coastShapePath.reset();
            coastShapePath.moveTo(0f, -13.0f);
            coastShapePath.lineTo(-4.8f, -3.2f);
            coastShapePath.lineTo(-1.5f, -4.8f);
            coastShapePath.lineTo(1.0f, -2.8f);
            coastShapePath.lineTo(4.8f, -3.2f);
            coastShapePath.close();
            fillPaint.setColor(isElim ? Color.parseColor("#E2E8F0") : Color.WHITE);
            canvas.drawPath(coastShapePath, fillPaint);
            // Contorno nítido
            coastShapePath.reset();
            coastShapePath.moveTo(0f, -13.0f);
            coastShapePath.lineTo(-11.5f, 8.8f);
            coastShapePath.lineTo(11.5f, 8.8f);
            coastShapePath.close();
            strokePaint.setStrokeWidth(1.6f);
            canvas.drawPath(coastShapePath, strokePaint);
            // Destello dorado en la cima para los "tresmiles" (> 3.000 m)
            boolean isTresmil = "teide".equals(item.id) || "mulhacen".equals(item.id)
                    || "aneto".equals(item.id) || "veleta".equals(item.id) || "monte_perdido".equals(item.id);
            if (isTresmil && !isElim && pulse > 0.01f) {
                float sp = 2.6f + pulse * 2.4f;
                fillPaint.setColor(Color.argb(Math.round(145 + pulse * 110), 254, 240, 138));
                coastShapePath.reset();
                coastShapePath.moveTo(0f, -14.0f - sp);
                coastShapePath.lineTo(sp * 0.35f, -14.0f - sp * 0.35f);
                coastShapePath.lineTo(sp, -14.0f);
                coastShapePath.lineTo(sp * 0.35f, -14.0f + sp * 0.35f);
                coastShapePath.lineTo(0f, -14.0f + sp);
                coastShapePath.lineTo(-sp * 0.35f, -14.0f + sp * 0.35f);
                coastShapePath.lineTo(-sp, -14.0f);
                coastShapePath.lineTo(-sp * 0.35f, -14.0f - sp * 0.35f);
                coastShapePath.close();
                canvas.drawPath(coastShapePath, fillPaint);
                fillPaint.setAlpha(255);
            }
            canvas.restore();
            return;
        }
        float angle = getCoastOrientationDeg(item.id);
        boolean isCabo = "cabo".equals(item.ccaa);
        boolean isDelta = "delta_ebro".equals(item.id);
        boolean isStrait = "estrecho_gibraltar".equals(item.id);

        canvas.save();
        canvas.translate(px, py);
        canvas.rotate(angle);
        canvas.scale(scale, scale);

        // Halo pulsante sutil + efectos marinos vivos (haz de faro en cabos / ondas de agua en golfos)
        if (!isElim && pulse > 0.01f) {
            fillPaint.setShader(null);
            if (isCabo) {
                // Haz de luz de faro girando suavemente hacia el mar
                float beamSweep = (float) Math.sin(seaPhase * 1.8f + px * 0.05f) * 18f;
                canvas.save();
                canvas.rotate(beamSweep);
                coastShapePath.reset();
                coastShapePath.moveTo(5f, 0f);
                coastShapePath.lineTo(32f, -10.5f);
                coastShapePath.lineTo(32f, 10.5f);
                coastShapePath.close();
                fillPaint.setColor(Color.argb(Math.round(55 + pulse * 95), 254, 240, 138));
                canvas.drawPath(coastShapePath, fillPaint);
                canvas.restore();
            } else if (!isDelta && !isStrait) {
                // Ondas concéntricas de agua animadas entrando en el golfo/bahía
                float w1 = 8f + pulse * 9f;
                float w2 = 13f + ((pulse + 0.5f) % 1.0f) * 9f;
                ccaaLinePaint.setStrokeWidth(1.6f);
                ccaaLinePaint.setColor(Color.argb(Math.round((1f - pulse) * 160f), 125, 211, 252));
                canvas.drawArc(-w1, -w1, w1, w1, -65f, 130f, false, ccaaLinePaint);
                ccaaLinePaint.setColor(Color.argb(Math.round((1f - ((pulse + 0.5f) % 1.0f)) * 130f), 186, 230, 253));
                canvas.drawArc(-w2, -w2, w2, w2, -55f, 110f, false, ccaaLinePaint);
            }
            fillPaint.setColor(Color.argb(Math.round((1f - pulse) * 125f), Color.red(col), Color.green(col), Color.blue(col)));
            canvas.drawCircle(0f, 0f, 10f + pulse * 6.5f, fillPaint);
            fillPaint.setAlpha(255);
        }

        fillPaint.setShader(null);
        fillPaint.setColor(col);

        if (isCabo) {
            // Forma de punta / saliente cartográfico apuntando hacia el mar (+X)
            coastShapePath.reset();
            coastShapePath.moveTo(12.5f, 0f);
            coastShapePath.lineTo(-7.5f, -7.2f);
            coastShapePath.lineTo(-4.0f, 0f);
            coastShapePath.lineTo(-7.5f, 7.2f);
            coastShapePath.close();
            canvas.drawPath(coastShapePath, fillPaint);
            canvas.drawPath(coastShapePath, strokePaint);
        } else if (isDelta) {
            // Forma de abanico triangular (Delta Δ) abriéndose hacia el mar (+X)
            coastShapePath.reset();
            coastShapePath.moveTo(-9.5f, 0f);
            coastShapePath.lineTo(10.0f, -9.2f);
            coastShapePath.quadTo(12.2f, 0f, 10.0f, 9.2f);
            coastShapePath.close();
            canvas.drawPath(coastShapePath, fillPaint);
            canvas.drawPath(coastShapePath, strokePaint);
            // Ramales internos de agua del delta
            float prevStroke = strokePaint.getStrokeWidth();
            strokePaint.setStrokeWidth(1.4f);
            canvas.drawLine(-6.5f, 0f, 8.2f, -4.0f, strokePaint);
            canvas.drawLine(-6.5f, 0f, 9.0f, 0f, strokePaint);
            canvas.drawLine(-6.5f, 0f, 8.2f, 4.0f, strokePaint);
            strokePaint.setStrokeWidth(prevStroke);
        } else if (isStrait) {
            // Forma de paso / canal estrecho entre dos costas )(
            coastShapePath.reset();
            coastShapePath.moveTo(-11.5f, -7.5f);
            coastShapePath.quadTo(0f, -2.5f, 11.5f, -7.5f);
            coastShapePath.lineTo(11.5f, 7.5f);
            coastShapePath.quadTo(0f, 2.5f, -11.5f, 7.5f);
            coastShapePath.close();
            canvas.drawPath(coastShapePath, fillPaint);
            canvas.drawPath(coastShapePath, strokePaint);
            // Línea central de corriente
            float prevStroke = strokePaint.getStrokeWidth();
            strokePaint.setStrokeWidth(1.6f);
            canvas.drawLine(-7.5f, 0f, 7.5f, 0f, strokePaint);
            strokePaint.setStrokeWidth(prevStroke);
        } else {
            // Golfo / Bahía: arco cóncavo / media luna abrazando el entrante de mar
            coastShapePath.reset();
            coastShapePath.moveTo(-7.0f, -10.5f);
            coastShapePath.quadTo(8.5f, 0f, -7.0f, 10.5f);
            coastShapePath.quadTo(1.5f, 0f, -7.0f, -10.5f);
            coastShapePath.close();
            canvas.drawPath(coastShapePath, fillPaint);
            canvas.drawPath(coastShapePath, strokePaint);
        }

        canvas.restore();
    }

    private static boolean pointInPolygon(float x, float y, float[] poly) {
        boolean inside = false;
        int n = poly.length / 2;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            float xi = poly[i * 2], yi = poly[i * 2 + 1];
            float xj = poly[j * 2], yj = poly[j * 2 + 1];
            boolean intersect = ((yi > y) != (yj > y))
                    && (x < (xj - xi) * (y - yi) / (yj - yi + 0.00001f) + xi);
            if (intersect) inside = !inside;
        }
        return inside;
    }
}
