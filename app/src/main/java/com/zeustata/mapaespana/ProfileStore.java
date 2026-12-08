package com.zeustata.mapaespana;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Almacén local de perfiles familiares y récords/medallas por modalidad (100 % offline).
 */
public final class ProfileStore {

    public static final class ExplorerProfile {
        public String id;
        public String name;
        public String avatar;
        public String homeCommunityId = "";
        public float[] grades = new float[]{-1f, -1f, -1f, -1f, -1f, -1f};
        public int[] bestTimes = new int[]{-1, -1, -1, -1, -1, -1};
        public final Map<String, Float> subGrades = new HashMap<>();
        public final Map<String, Integer> subTimes = new HashMap<>();

        public ExplorerProfile(String id, String name, String avatar) {
            this.id = id;
            this.name = name;
            this.avatar = avatar;
        }
    }

    private ProfileStore() {
    }

    public static List<ExplorerProfile> load(SharedPreferences prefs) {
        List<ExplorerProfile> profiles = new ArrayList<>();
        String raw = prefs.getString("profiles_json", null);
        if (raw != null && !raw.isEmpty()) {
            try {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    ExplorerProfile p = new ExplorerProfile(
                            o.optString("id", "p_" + (i + 1)),
                            o.optString("name", ""),
                            o.optString("avatar", "👦")
                    );
                    p.homeCommunityId = o.optString("home_ccaa", "");
                    for (int c = 0; c < p.grades.length; c++) {
                        p.grades[c] = (float) o.optDouble("g" + c, -1.0);
                        p.bestTimes[c] = o.optInt("t" + c, -1);
                    }
                    JSONObject sg = o.optJSONObject("sub_grades");
                    JSONObject st = o.optJSONObject("sub_times");
                    if (sg != null) {
                        Iterator<String> it = sg.keys();
                        while (it.hasNext()) {
                            String k = it.next();
                            p.subGrades.put(k, (float) sg.optDouble(k, -1.0));
                        }
                    }
                    if (st != null) {
                        Iterator<String> it = st.keys();
                        while (it.hasNext()) {
                            String k = it.next();
                            p.subTimes.put(k, st.optInt(k, -1));
                        }
                    }
                    String[] baseKeys = {"0_ter", "1_ter", "2_0", "3_0", "4_0", "5_0"};
                    for (int c = 0; c < baseKeys.length && c < p.grades.length; c++) {
                        if (p.grades[c] >= 0f && !p.subGrades.containsKey(baseKeys[c])) {
                            p.subGrades.put(baseKeys[c], p.grades[c]);
                            if (p.bestTimes[c] > 0) {
                                p.subTimes.put(baseKeys[c], p.bestTimes[c]);
                            }
                        }
                    }
                    profiles.add(p);
                }
            } catch (Exception ignored) {
            }
        }
        if (profiles.isEmpty()) {
            String oldName = prefs.getString("player_name", "");
            String oldAvatar = prefs.getString("player_avatar", "👦");
            ExplorerProfile first = new ExplorerProfile("p_1", oldName, oldAvatar);
            for (int c = 0; c < 4; c++) {
                first.grades[c] = prefs.getFloat("best_grade_" + c, -1f);
            }
            profiles.add(first);
        }
        return profiles;
    }

    public static void save(SharedPreferences prefs, List<ExplorerProfile> profiles,
                            String activeProfileId, String playerName, String playerAvatar) {
        try {
            JSONArray arr = new JSONArray();
            for (ExplorerProfile p : profiles) {
                JSONObject o = new JSONObject();
                o.put("id", p.id);
                o.put("name", p.name);
                o.put("avatar", p.avatar);
                o.put("home_ccaa", p.homeCommunityId != null ? p.homeCommunityId : "");
                for (int c = 0; c < p.grades.length; c++) {
                    o.put("g" + c, p.grades[c]);
                    o.put("t" + c, p.bestTimes[c]);
                }
                JSONObject sg = new JSONObject();
                for (Map.Entry<String, Float> e : p.subGrades.entrySet()) {
                    sg.put(e.getKey(), e.getValue());
                }
                JSONObject st = new JSONObject();
                for (Map.Entry<String, Integer> e : p.subTimes.entrySet()) {
                    st.put(e.getKey(), e.getValue());
                }
                o.put("sub_grades", sg);
                o.put("sub_times", st);
                arr.put(o);
            }
            prefs.edit()
                    .putString("profiles_json", arr.toString())
                    .putString("active_profile_id", activeProfileId)
                    .putString("player_name", playerName)
                    .putString("player_avatar", playerAvatar)
                    .apply();
        } catch (Exception ignored) {
        }
    }
}
