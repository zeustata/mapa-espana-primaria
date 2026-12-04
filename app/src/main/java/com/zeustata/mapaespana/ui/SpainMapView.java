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
    private List<RegionItem> riverItems = new ArrayList<>();
    private final List<Path> riverPaths = new ArrayList<>();
    private boolean riverMode = false;
    private List<RegionItem> mountainItems = new ArrayList<>();
    private final List<Path> mountainPaths = new ArrayList<>();
    private boolean mountainMode = false;
    private final Set<String> solvedIds = new HashSet<>();
    private final List<BurstParticle> particles = new ArrayList<>();
    private long lastAnimMs = 0L;
    private String selectedId = null;
    private String wrongId = null;
    private String hintId = null;
    private long hintEndMs = 0L;
    private String activeCcaaFilter = null;
    private boolean showLabels = true;
    private boolean lastReportedZoomed = false;
    private OnZoomStateListener zoomStateListener;
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private static final class BurstParticle {
        float x, y, vx, vy, life, size;
        int color;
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
    private final Paint physicalBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mountainBandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mountainPeakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mountainSnowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path africaPath = new Path();
    private final Path portugalPath = new Path();
    private final Path francePath = new Path();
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

    private final Matrix viewMatrix = new Matrix();
    private final Matrix inverseMatrix = new Matrix();
    private float baseScale = 1f;
    private float userScale = 1f;
    private float panX = 0f;
    private float panY = 0f;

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

        // Silueta de Portugal (dibujada bajo España para encaje perfecto sin huecos)
        portugalPath.moveTo(166f, 174f);
        portugalPath.lineTo(156f, 226f);
        portugalPath.lineTo(150f, 286f);
        portugalPath.lineTo(138f, 348f);
        portugalPath.lineTo(134f, 392f);
        portugalPath.lineTo(148f, 434f);
        portugalPath.lineTo(145f, 492f);
        portugalPath.lineTo(176f, 506f);
        portugalPath.lineTo(222f, 502f);
        portugalPath.lineTo(256f, 468f);
        portugalPath.lineTo(260f, 360f);
        portugalPath.lineTo(266f, 232f);
        portugalPath.lineTo(230f, 176f);
        portugalPath.close();

        // Silueta del sur de Francia (dibujada bajo los Pirineos)
        francePath.moveTo(564f, 0f);
        francePath.lineTo(1000f, 0f);
        francePath.lineTo(1000f, 118f);
        francePath.lineTo(930f, 146f);
        francePath.lineTo(882f, 178f);
        francePath.lineTo(848f, 206f);
        francePath.lineTo(750f, 188f);
        francePath.lineTo(638f, 152f);
        francePath.lineTo(568f, 128f);
        francePath.close();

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

        physicalBorderPaint.setStyle(Paint.Style.STROKE);
        physicalBorderPaint.setColor(Color.parseColor("#4D64748B"));
        physicalBorderPaint.setStrokeWidth(0.9f);
        africaPath.moveTo(272f, 760f);
        africaPath.lineTo(276f, 676f);
        africaPath.lineTo(282f, 642f);
        africaPath.lineTo(296f, 624f);
        africaPath.lineTo(318f, 644f);
        africaPath.lineTo(356f, 665f);
        africaPath.lineTo(402f, 658f);
        africaPath.lineTo(456f, 670f);
        africaPath.lineTo(548f, 658f);
        africaPath.lineTo(680f, 640f);
        africaPath.lineTo(840f, 628f);
        africaPath.lineTo(1000f, 622f);
        africaPath.lineTo(1000f, 760f);
        africaPath.close();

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

        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                userScale = Math.max(1.0f, Math.min(2.6f, userScale * detector.getScaleFactor()));
                if (userScale <= 1.02f) {
                    panX = 0f;
                    panY = 0f;
                }
                invalidate();
                return true;
            }
        });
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

    public void markSolved(String id) {
        solvedIds.add(id);
        spawnCelebration(id);
        invalidate();
    }

    private void spawnCelebration(String id) {
        RegionItem target = null;
        List<RegionItem> source = mountainMode ? mountainItems : (riverMode ? riverItems : regions);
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
        lastAnimMs = System.currentTimeMillis();
        postInvalidateOnAnimation();
    }

    public void clearSolved() {
        solvedIds.clear();
        selectedId = null;
        wrongId = null;
        hintId = null;
        hintEndMs = 0L;
        invalidate();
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
        for (RegionItem item : this.riverItems) {
            Path p = new Path();
            if (!item.polygons.isEmpty()) {
                float[] pts = item.polygons.get(0);
                int count = pts.length / 2;
                if (count >= 2) {
                    p.moveTo(pts[0], pts[1]);
                    if (count == 2) {
                        p.lineTo(pts[2], pts[3]);
                    } else {
                        for (int k = 1; k < count - 1; k++) {
                            float cx = pts[k * 2];
                            float cy = pts[k * 2 + 1];
                            float nx = pts[(k + 1) * 2];
                            float ny = pts[(k + 1) * 2 + 1];
                            p.quadTo(cx, cy, (cx + nx) * 0.5f, (cy + ny) * 0.5f);
                        }
                        p.lineTo(pts[(count - 1) * 2], pts[(count - 1) * 2 + 1]);
                    }
                }
            }
            this.riverPaths.add(p);
        }
        invalidate();
    }

    public void setRiverMode(boolean enabled) {
        this.riverMode = enabled;
        if (enabled) this.mountainMode = false;
        invalidate();
    }

    public void setMountains(List<RegionItem> mountains) {
        this.mountainItems = mountains != null ? mountains : new ArrayList<>();
        this.mountainPaths.clear();
        for (RegionItem item : this.mountainItems) {
            Path p = new Path();
            if (!item.polygons.isEmpty()) {
                float[] pts = item.polygons.get(0);
                int count = pts.length / 2;
                if (count >= 2) {
                    p.moveTo(pts[0], pts[1]);
                    if (count == 2) {
                        p.lineTo(pts[2], pts[3]);
                    } else {
                        for (int k = 1; k < count - 1; k++) {
                            float cx = pts[k * 2];
                            float cy = pts[k * 2 + 1];
                            float nx = pts[(k + 1) * 2];
                            float ny = pts[(k + 1) * 2 + 1];
                            p.quadTo(cx, cy, (cx + nx) * 0.5f, (cy + ny) * 0.5f);
                        }
                        p.lineTo(pts[(count - 1) * 2], pts[(count - 1) * 2 + 1]);
                    }
                }
            }
            this.mountainPaths.add(p);
        }
        invalidate();
    }

    public void setMountainMode(boolean enabled) {
        this.mountainMode = enabled;
        if (enabled) this.riverMode = false;
        invalidate();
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
            float pad = 14f;
            float bs = Math.min((w - pad * 2f) / SpainMapData.MAP_WIDTH, (h - pad * 2f) / SpainMapData.MAP_HEIGHT);
            float bw = Math.max(80f, maxX - minX);
            float bh = Math.max(60f, maxY - minY);
            float scaleX = SpainMapData.MAP_WIDTH / (bw * 1.45f);
            float scaleY = SpainMapData.MAP_HEIGHT / (bh * 1.45f);
            userScale = Math.max(1.35f, Math.min(3.2f, Math.min(scaleX, scaleY)));
            float cx = (minX + maxX) * 0.5f;
            float cy = (minY + maxY) * 0.5f;
            panX = (SpainMapData.MAP_WIDTH * 0.5f - cx) * bs * userScale;
            panY = (SpainMapData.MAP_HEIGHT * 0.5f - cy) * bs * userScale;
            invalidate();
        };
        if (getWidth() > 0 && getHeight() > 0) {
            task.run();
        } else {
            post(task);
        }
    }

    public void resetZoom() {
        userScale = 1f;
        panX = 0f;
        panY = 0f;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Fondo mar con degradado oceánico cacheado (cero GC por frame)
        if (seaShader != null) {
            seaPaint.setShader(seaShader);
        } else {
            seaPaint.setColor(Color.parseColor("#93D5F8"));
        }
        canvas.drawRect(0f, 0f, w, h, seaPaint);

        // Cuadrícula sutil de atlas (meridianos y paralelos)
        float step = Math.max(48f, Math.min(w, h) / 7f);
        for (float gx = step; gx < w; gx += step) {
            canvas.drawLine(gx, 0f, gx, h, gridPaint);
        }
        for (float gy = step; gy < h; gy += step) {
            canvas.drawLine(0f, gy, w, gy, gridPaint);
        }

        // Olas lentas y sutiles en el mar (Atlas vivo)
        drawAnimatedSeaWaves(canvas, w, h);

        float pad = 14f;
        float sx = (w - pad * 2) / SpainMapData.MAP_WIDTH;
        float sy = (h - pad * 2) / SpainMapData.MAP_HEIGHT;
        baseScale = Math.min(sx, sy);

        float totalScale = baseScale * userScale;
        float mapW = SpainMapData.MAP_WIDTH * totalScale;
        float mapH = SpainMapData.MAP_HEIGHT * totalScale;
        float tx = (w - mapW) / 2f + panX;
        float ty = (h - mapH) / 2f + panY;

        viewMatrix.reset();
        viewMatrix.postScale(totalScale, totalScale);
        viewMatrix.postTranslate(tx, ty);
        viewMatrix.invert(inverseMatrix);

        canvas.save();
        canvas.concat(viewMatrix);

        // Países vecinos de contexto (Portugal, Francia y Norte de África)
        canvas.drawPath(portugalPath, africaFillPaint);
        canvas.drawPath(portugalPath, africaStrokePaint);
        canvas.drawPath(francePath, africaFillPaint);
        canvas.drawPath(francePath, africaStrokePaint);
        canvas.drawPath(africaPath, africaFillPaint);
        canvas.drawPath(africaPath, africaStrokePaint);

        // Etiquetas discretas de países vecinos
        canvas.drawText("PORTUGAL", 184f, 388f, neighborLabelPaint);
        canvas.drawText("FRANCIA", 772f, 84f, neighborLabelPaint);
        canvas.drawText("ÁFRICA", 560f, 718f, neighborLabelPaint);

        // Topónimos de mares y océanos en cursiva clásica de atlas
        canvas.drawText("MAR CANTÁBRICO", 390f, 54f, seaLabelPaint);
        canvas.drawText("OCÉANO", 76f, 326f, seaLabelPaint);
        canvas.drawText("ATLÁNTICO", 76f, 344f, seaLabelPaint);
        canvas.drawText("MAR", 884f, 502f, seaLabelPaint);
        canvas.drawText("MEDITERRÁNEO", 884f, 520f, seaLabelPaint);

        // Recuadro oficial de Islas Canarias separado de la Península y de África
        RectF canariasBox = new RectF(8f, 624f, 248f, 750f);
        canvas.drawRoundRect(canariasBox, 14f, 14f, boxPaint);
        canvas.drawRoundRect(canariasBox, 14f, 14f, boxStrokePaint);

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
            if (riverMode || mountainMode) {
                fillPaint.setShader(physicalLandShader);
            } else {
                boolean muted = activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa);
                if (muted) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#CBD5E1"));
                } else if (item.id.equals(wrongId)) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#EF4444"));
                } else if (solvedIds.contains(item.id)) {
                    fillPaint.setShader(null);
                    fillPaint.setColor(Color.parseColor("#22C55E"));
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
                canvas.drawPath(p, (riverMode || mountainMode) ? physicalBorderPaint : strokePaint);
            }
            if (!riverMode && !mountainMode && ("ceuta".equals(item.id) || "melilla".equals(item.id))) {
                fillPaint.setShader(null);
                int dotColor = item.id.equals(wrongId) ? Color.parseColor("#EF4444")
                        : (solvedIds.contains(item.id) ? Color.parseColor("#22C55E")
                        : (item.id.equals(selectedId) ? Color.parseColor("#F59E0B") : item.colorHex));
                fillPaint.setColor(dotColor);
                canvas.drawCircle(item.labelX, item.labelY, 11f, fillPaint);
                canvas.drawCircle(item.labelX, item.labelY, 11f, strokePaint);
            }
        }
        fillPaint.setShader(null);

        if (riverMode) {
            RegionItem selectedRiver = null;
            for (int i = 0; i < riverItems.size(); i++) {
                RegionItem item = riverItems.get(i);
                Path rp = riverPaths.get(i);
                boolean muted = activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa);
                int outerColor = muted ? Color.parseColor("#94A3B8") : Color.parseColor("#0369A1");
                int innerColor = muted ? Color.parseColor("#CBD5E1") : Color.parseColor("#38BDF8");
                if (!muted) {
                    if (item.id.equals(wrongId)) {
                        outerColor = Color.parseColor("#B91C1C");
                        innerColor = Color.parseColor("#FCA5A5");
                    } else if (solvedIds.contains(item.id)) {
                        outerColor = Color.parseColor("#15803D");
                        innerColor = Color.parseColor("#4ADE80");
                    } else if (item.id.equals(selectedId)) {
                        outerColor = Color.parseColor("#B45309");
                        innerColor = Color.parseColor("#FDE047");
                        selectedRiver = item;
                    }
                }
                riverHaloPaint.setStrokeWidth(muted ? 3.6f : 6.8f);
                riverHaloPaint.setColor(outerColor);
                riverLinePaint.setStrokeWidth(muted ? 1.6f : 3.0f);
                riverLinePaint.setColor(innerColor);
                canvas.drawPath(rp, riverHaloPaint);
                canvas.drawPath(rp, riverLinePaint);
                if (!muted && !item.polygons.isEmpty() && item.polygons.get(0).length >= 2) {
                    float[] pts = item.polygons.get(0);
                    fillPaint.setShader(null);
                    fillPaint.setColor(outerColor);
                    canvas.drawCircle(pts[0], pts[1], 3.8f, fillPaint);
                    fillPaint.setColor(innerColor);
                    canvas.drawCircle(pts[0], pts[1], 2.0f, fillPaint);
                }
            }
            for (RegionItem item : riverItems) {
                if (activeCcaaFilter != null && !activeCcaaFilter.equals(item.ccaa)) continue;
                if (item.id.equals(selectedId)) continue;
                if (showLabels || solvedIds.contains(item.id)) {
                    String shortName = item.name.replace("Río ", "");
                    canvas.drawText(shortName, item.labelX, item.labelY, labelHaloPaint);
                    canvas.drawText(shortName, item.labelX, item.labelY, labelPaint);
                }
            }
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
                boolean isHigh = "high".equals(item.ccaa);

                int baseCol = Color.parseColor("#D4A373");
                int midCol = Color.parseColor("#B4652E");
                int ridgeCol = Color.parseColor("#78350F");
                if (item.id.equals(wrongId)) {
                    baseCol = Color.parseColor("#FCA5A5");
                    midCol = Color.parseColor("#EF4444");
                    ridgeCol = Color.parseColor("#991B1B");
                } else if (solvedIds.contains(item.id)) {
                    baseCol = Color.parseColor("#86EFAC");
                    midCol = Color.parseColor("#22C55E");
                    ridgeCol = Color.parseColor("#166534");
                } else if (item.id.equals(selectedId)) {
                    baseCol = Color.parseColor("#FDE68A");
                    midCol = Color.parseColor("#F59E0B");
                    ridgeCol = Color.parseColor("#B45309");
                    selectedMountain = item;
                }

                // Sombra sutil de relieve hacia el sureste
                canvas.save();
                canvas.translate(2.0f, 3.0f);
                mountainBandPaint.setStrokeWidth(isHigh ? 21f : 16f);
                mountainBandPaint.setColor(Color.parseColor("#24451A03"));
                canvas.drawPath(mp, mountainBandPaint);
                canvas.restore();

                // 3 capas hipsométricas concéntricas (Atlas Físico)
                mountainBandPaint.setStrokeWidth(isHigh ? 19f : 14.5f);
                mountainBandPaint.setColor(baseCol);
                canvas.drawPath(mp, mountainBandPaint);

                mountainBandPaint.setStrokeWidth(isHigh ? 11.5f : 8.5f);
                mountainBandPaint.setColor(midCol);
                canvas.drawPath(mp, mountainBandPaint);

                mountainBandPaint.setStrokeWidth(isHigh ? 4.8f : 3.5f);
                mountainBandPaint.setColor(ridgeCol);
                canvas.drawPath(mp, mountainBandPaint);

                // Un único marcador limpio de cumbre en el punto culminante
                if (!item.polygons.isEmpty()) {
                    float[] pts = item.polygons.get(0);
                    int count = pts.length / 2;
                    int midIdx = count / 2;
                    if (midIdx * 2 + 1 < pts.length) {
                        drawSummitMarker(canvas, pts[midIdx * 2], pts[midIdx * 2 + 1], isHigh ? 7.0f : 5.8f, ridgeCol, isHigh);
                    }
                }
            }
            for (RegionItem item : mountainItems) {
                if (item.id.equals(selectedId)) continue;
                if (showLabels || solvedIds.contains(item.id)) {
                    String shortLabel = shortMountainLabel(item.name);
                    canvas.drawText(shortLabel, item.labelX, item.labelY, labelHaloPaint);
                    canvas.drawText(shortLabel, item.labelX, item.labelY, labelPaint);
                }
            }
            if (selectedMountain != null) {
                drawFloatingBubble(canvas, selectedMountain);
            }
        } else {
            // Etiquetas limpias sin amontonar + burbuja flotante en la seleccionada
            RegionItem selectedRegion = null;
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
                        || "ceuta".equals(item.id) || "melilla".equals(item.id);
                if ((showLabels && (!isSmall || userScale >= 1.35f)) || solvedIds.contains(item.id)) {
                    if (showLabels && !"ceuta".equals(item.id) && !"melilla".equals(item.id)) {
                        capitalDotPaint.setColor(Color.parseColor("#FFFFFF"));
                        canvas.drawCircle(item.labelX, item.labelY - 14f, 3.2f, capitalDotPaint);
                        capitalDotPaint.setColor(Color.parseColor("#0F172A"));
                        canvas.drawCircle(item.labelX, item.labelY - 14f, 1.7f, capitalDotPaint);
                    }
                    canvas.drawText(item.name, item.labelX, item.labelY, labelHaloPaint);
                    canvas.drawText(item.name, item.labelX, item.labelY, labelPaint);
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

        // Baliza pulsante de Pista (💡) sobre el objetivo
        if (hintId != null) {
            long now = System.currentTimeMillis();
            if (now < hintEndMs) {
                RegionItem hintTarget = null;
                List<RegionItem> source = mountainMode ? mountainItems : (riverMode ? riverItems : regions);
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

        // Rosa de los Vientos fija en la esquina superior izquierda
        drawCompassRose(canvas, 44f, 46f, 20f);
    }

    private void drawAnimatedSeaWaves(Canvas canvas, int w, int h) {
        float spacingX = 110f;
        float spacingY = 64f;
        float driftX = (seaPhase * 9f) % spacingX;
        int row = 0;
        for (float y = 26f; y < h + spacingY; y += spacingY) {
            float rowOffset = (row % 2 == 0) ? 0f : spacingX * 0.5f;
            float bobY = (float) Math.sin(seaPhase + row * 0.9f) * 2.4f;
            seaWavePaint.setColor((row % 2 == 0) ? Color.parseColor("#42FFFFFF") : Color.parseColor("#240369A1"));
            for (float x = -spacingX + driftX + rowOffset; x < w + spacingX; x += spacingX) {
                wavePath.reset();
                wavePath.moveTo(x - 16f, y + bobY);
                wavePath.quadTo(x - 8f, y - 4.2f + bobY, x, y + bobY);
                wavePath.quadTo(x + 8f, y + 4.2f + bobY, x + 16f, y + bobY);
                canvas.drawPath(wavePath, seaWavePaint);
            }
            row++;
        }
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

        // Aguja Norte (rojo/azul) y Sur/Este/Oeste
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
        float cx = Math.max(bw / 2f + 12f, Math.min(SpainMapData.MAP_WIDTH - bw / 2f - 12f, item.labelX));
        float cy = Math.max(bh + 12f, item.labelY - 26f);
        RectF rect = new RectF(cx - bw / 2f, cy - bh, cx + bw / 2f, cy);
        canvas.drawRoundRect(rect, 12f, 12f, bubbleBgPaint);
        canvas.drawRoundRect(rect, 12f, 12f, bubbleStrokePaint);
        if (sub.isEmpty()) {
            canvas.drawText(title, cx, cy - 11f, bubbleTitlePaint);
        } else {
            canvas.drawText(title, cx, cy - 26f, bubbleTitlePaint);
            canvas.drawText(sub, cx, cy - 10f, bubbleSubPaint);
        }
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
        scaleDetector.onTouchEvent(event);
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                downX = lastX = event.getX();
                downY = lastY = event.getY();
                isDragging = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!scaleDetector.isInProgress() && userScale > 1.02f) {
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
                if (!isDragging && !scaleDetector.isInProgress()) {
                    handleTap(event.getX(), event.getY());
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void handleTap(float screenX, float screenY) {
        float[] pt = new float[]{screenX, screenY};
        inverseMatrix.mapPoints(pt);
        float mx = pt[0];
        float my = pt[1];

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
        if (mx >= 8f && mx <= 248f && my >= 624f && my <= 750f) {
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
