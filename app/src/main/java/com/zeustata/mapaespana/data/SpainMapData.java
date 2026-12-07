package com.zeustata.mapaespana.data;

import android.content.Context;
import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Cargador offline de cartografía vectorial real de España (assets/spain_ccaa.json).
 * Datos abiertos de fronteras reales de las Comunidades Autónomas proyectados a 1000 x 760.
 */
public final class SpainMapData {

    public static final float MAP_WIDTH = 1000f;
    public static final float MAP_HEIGHT = 760f;

    public static final class RegionItem {
        public final String id;
        public final String name;
        public final String capital;
        public final String ccaa;
        public final int colorHex;
        public final float labelX;
        public final float labelY;
        public final List<float[]> polygons;

        public RegionItem(String id, String name, String capital, String ccaa, int colorHex,
                          float labelX, float labelY, List<float[]> polygons) {
            this.id = id;
            this.name = name;
            this.capital = capital;
            this.ccaa = ccaa;
            this.colorHex = colorHex;
            this.labelX = labelX;
            this.labelY = labelY;
            this.polygons = polygons;
        }
    }

    private SpainMapData() {}

    public static List<RegionItem> loadAutonomousCommunities(Context context) {
        return loadFromAsset(context, "spain_ccaa.json");
    }

    public static List<RegionItem> loadProvinces(Context context) {
        return loadFromAsset(context, "spain_provinces.json");
    }

    public static List<RegionItem> loadRivers(Context context) {
        return loadFromAsset(context, "spain_rivers.json");
    }

    public static List<RegionItem> loadMountains(Context context) {
        return loadFromAsset(context, "spain_mountains.json");
    }

    public static List<RegionItem> loadCoasts(Context context) {
        return loadFromAsset(context, "spain_coasts.json");
    }

    public static List<RegionItem> loadPeaks(Context context) {
        return loadFromAsset(context, "spain_peaks.json");
    }

    public static List<RegionItem> loadIslands(Context context) {
        return loadFromAsset(context, "spain_islands.json");
    }

    public static List<RegionItem> loadParks(Context context) {
        return loadFromAsset(context, "spain_parks.json");
    }

    public static List<RegionItem> loadNeighbors(Context context) {
        return loadFromAsset(context, "spain_neighbors.json");
    }

    public static List<RegionItem> loadCommunityLocal(Context context, String ccaaId) {
        List<RegionItem> list = new ArrayList<>();
        if (ccaaId == null || ccaaId.isEmpty()) return list;
        try (InputStream is = context.getAssets().open("spain_communities_local.json");
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            JSONObject root = new JSONObject(sb.toString());
            if (!root.has(ccaaId)) return list;
            JSONObject comm = root.getJSONObject(ccaaId);
            JSONArray arr = comm.optJSONArray("items");
            if (arr == null) return list;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String id = obj.getString("id");
                String name = obj.getString("name");
                String capital = obj.optString("capital", "");
                String ccaa = obj.optString("ccaa", "");
                int color = Color.parseColor(obj.optString("color", "#60A5FA"));
                float lx = (float) obj.getDouble("lx");
                float ly = (float) obj.getDouble("ly");
                JSONArray polysArr = obj.getJSONArray("polys");
                List<float[]> polys = new ArrayList<>(polysArr.length());
                for (int p = 0; p < polysArr.length(); p++) {
                    JSONArray coords = polysArr.getJSONArray(p);
                    float[] pts = new float[coords.length()];
                    for (int k = 0; k < coords.length(); k++) {
                        pts[k] = (float) coords.getDouble(k);
                    }
                    polys.add(pts);
                }
                list.add(new RegionItem(id, name, capital, ccaa, color, lx, ly, polys));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private static List<RegionItem> loadFromAsset(Context context, String assetName) {
        List<RegionItem> list = new ArrayList<>();
        try (InputStream is = context.getAssets().open(assetName);
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            JSONArray arr = new JSONArray(sb.toString());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String id = obj.getString("id");
                String name = obj.getString("name");
                String capital = obj.optString("capital", "");
                String ccaa = obj.optString("ccaa", "");
                int color = Color.parseColor(obj.optString("color", "#60A5FA"));
                float lx = (float) obj.getDouble("lx");
                float ly = (float) obj.getDouble("ly");
                JSONArray polysArr = obj.getJSONArray("polys");
                List<float[]> polys = new ArrayList<>(polysArr.length());
                for (int p = 0; p < polysArr.length(); p++) {
                    JSONArray coords = polysArr.getJSONArray(p);
                    float[] pts = new float[coords.length()];
                    for (int k = 0; k < coords.length(); k++) {
                        pts[k] = (float) coords.getDouble(k);
                    }
                    polys.add(pts);
                }
                list.add(new RegionItem(id, name, capital, ccaa, color, lx, ly, polys));
            }
        } catch (Exception ignored) {
        }
        return list;
    }
}
