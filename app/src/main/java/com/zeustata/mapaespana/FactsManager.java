package com.zeustata.mapaespana;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;

import com.zeustata.mapaespana.data.SpainMapData;

import org.json.JSONObject;

import java.io.InputStream;
import java.util.Scanner;

/**
 * Gestor offline de fichas educativas ("Saber más") y narraciones neuronales (Ximena).
 * Encapsula la carga de spain_facts.json, respaldos didácticos y el ciclo de vida de MediaPlayer.
 */
public final class FactsManager {

    public static final class FactContent {
        public final String badge;
        public final String title;
        public final String subtitle;
        public final String summary;
        public final String history;
        public final String curiosity;
        public final String audioAssetPath;
        public final boolean hasAudio;

        FactContent(String badge, String title, String subtitle, String summary,
                    String history, String curiosity, String audioAssetPath, boolean hasAudio) {
            this.badge = badge;
            this.title = title;
            this.subtitle = subtitle;
            this.summary = summary;
            this.history = history;
            this.curiosity = curiosity;
            this.audioAssetPath = audioAssetPath;
            this.hasAudio = hasAudio;
        }
    }

    private final Context appContext;
    private JSONObject factsJson;
    private MediaPlayer factPlayer;

    public FactsManager(Context context) {
        this.appContext = context.getApplicationContext();
    }

    private void ensureLoaded() {
        if (factsJson != null) return;
        try (InputStream is = appContext.getAssets().open("spain_facts.json");
             Scanner s = new Scanner(is, "UTF-8").useDelimiter("\\A")) {
            factsJson = new JSONObject(s.hasNext() ? s.next() : "{}");
        } catch (Exception e) {
            factsJson = new JSONObject();
        }
    }

    private String normalizeSlug(String raw) {
        if (raw == null) return "";
        String n = java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return n;
    }

    private String findFactKey(SpainMapData.RegionItem item, int categoryMode) {
        if (item == null) return null;
        ensureLoaded();
        String scopedKey = null;
        if (categoryMode == 2) scopedKey = "river_" + item.id;
        else if (categoryMode == 3) scopedKey = "mtn_" + item.id;
        if (scopedKey != null && factsJson.has(scopedKey)) return scopedKey;
        if (item.id != null && factsJson.has(item.id)) return item.id;

        // Respaldo inteligente por nombre normalizado (para heredar fichas + audio Ximena en Mi Comunidad)
        String slug = normalizeSlug(item.name);
        if (slug.isEmpty()) return null;
        String stripped = slug.replaceFirst("^(rio_|el_|la_|los_|las_|pico_|monte_|cabo_|punta_|sierra_de_|sierra_del_|sierra_)", "");
        String[] candidates = new String[]{
                (categoryMode == 2 ? "river_" + slug : null),
                (categoryMode == 2 ? "river_" + stripped : null),
                (categoryMode == 3 ? "mtn_" + slug : null),
                (categoryMode == 3 ? "mtn_" + stripped : null),
                slug,
                stripped
        };
        for (String c : candidates) {
            if (c != null && !c.isEmpty() && factsJson.has(c)) {
                return c;
            }
        }
        return null;
    }

    public boolean hasFact(SpainMapData.RegionItem item, int categoryMode) {
        return findFactKey(item, categoryMode) != null;
    }

    public FactContent resolveFact(SpainMapData.RegionItem item, int categoryMode, String formattedCcaa) {
        ensureLoaded();
        String catBadge = categoryMode == 0 ? "📖 COMUNIDAD AUTÓNOMA"
                : (categoryMode == 1 ? "📖 PROVINCIA DE ESPAÑA"
                : (categoryMode == 2 ? "📖 RÍO DE ESPAÑA"
                : (categoryMode == 3 ? "📖 CORDILLERA / RELIEVE"
                : (categoryMode == 4 ? "📖 COSTA DE ESPAÑA"
                : (categoryMode == 6 ? "📖 PICO DE ESPAÑA"
                : (categoryMode == 7 ? "📖 ISLA DE ESPAÑA"
                : (categoryMode == 9 ? "📖 PARQUE NACIONAL" : "📖 FICHA DEL ATLAS")))))));

        String subText = (item.capital != null && !item.capital.isEmpty())
                ? ((categoryMode == 0 || categoryMode == 1) ? "Capital: " + item.capital : item.capital)
                : "Geografía de España";

        String resolvedKey = findFactKey(item, categoryMode);
        String factKey = (resolvedKey != null) ? resolvedKey : item.id;

        JSONObject entry = factsJson.optJSONObject(factKey);
        String summary;
        String history;
        String curiosity;
        if (entry != null) {
            summary = entry.optString("summary", "");
            history = entry.optString("history", "");
            curiosity = entry.optString("curiosity", "");
        } else if (categoryMode == 1) {
            summary = item.name + " es una de las 50 provincias oficiales de España. Su capital es " + item.capital
                    + (formattedCcaa != null && !formattedCcaa.isEmpty() ? " y pertenece a " + formattedCcaa + "." : ".");
            history = "La actual división territorial de España en 50 provincias nació en 1833 con la reforma administrativa impulsada por Javier de Burgos.";
            curiosity = "Truco de estudio: ubícala primero dentro de su Comunidad Autónoma para recordarla siempre en el examen.";
        } else if (categoryMode == 2) {
            summary = "El río " + item.name + " forma parte de la red hidrográfica de España (" + subText + ").";
            history = "Desde la Prehistoria y la época romana, los valles fluviales españoles han guiado las rutas comerciales y el emplazamiento de las grandes ciudades.";
            curiosity = "Fíjate en la dirección de su corriente animada en el mapa para saber en qué mar u océano desemboca.";
        } else if (categoryMode == 6) {
            summary = item.name + " es una de las 16 cumbres clave de España (" + subText + ").";
            history = "Las grandes cordilleras y picos de la Península actuaron durante siglos como fronteras naturales entre reinos, culturas y climas.";
            curiosity = "Apóyate en las cordilleras 3D del fondo para asociar cada pico con su sistema montañoso.";
        } else if (categoryMode == 9) {
            summary = item.name + " es uno de los 16 Parques Nacionales protegidos de España (" + subText + ").";
            history = "España fue uno de los primeros países de Europa en proteger sus espacios naturales mediante la Ley de Parques Nacionales de 1916.";
            curiosity = "Los Parques Nacionales protegen los ecosistemas más valiosos y representativos de nuestra naturaleza.";
        } else {
            summary = item.name + " (" + subText + ") es un punto clave del currículo de Geografía de España en Primaria y ESO.";
            history = "La geografía española explica gran parte de nuestra historia: sus costas, islas y montañas conectaron Europa, África y el Atlántico.";
            curiosity = "Puedes practicar este elemento en Modo Jugar o en el Examen Final para fijarlo en tu memoria.";
        }

        String assetAudioPath = "facts_audio/" + factKey + ".ogg";
        boolean hasRecordedAudio = false;
        try (AssetFileDescriptor afd = appContext.getAssets().openFd(assetAudioPath)) {
            hasRecordedAudio = (afd.getLength() > 0);
        } catch (Exception ignored) {
        }

        return new FactContent(catBadge, item.name, subText, summary, history, curiosity, assetAudioPath, hasRecordedAudio);
    }

    public void playAudio(String assetPath) {
        stopAudio();
        try (AssetFileDescriptor afd = appContext.getAssets().openFd(assetPath)) {
            factPlayer = new MediaPlayer();
            factPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            factPlayer.setOnCompletionListener(mp -> stopAudio());
            factPlayer.prepare();
            factPlayer.start();
        } catch (Exception ignored) {
            stopAudio();
        }
    }

    public void stopAudio() {
        if (factPlayer != null) {
            try {
                if (factPlayer.isPlaying()) factPlayer.stop();
                factPlayer.release();
            } catch (Exception ignored) {
            }
            factPlayer = null;
        }
    }
}
