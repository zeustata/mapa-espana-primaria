package com.zeustata.mapaespana;

import java.util.Arrays;
import java.util.List;

/**
 * Contrato técnico de un Ecosistema completo de LodeGeoQuest (España, una CCAA o Europa/Mundo).
 * Permite cargar mapa propio a pantalla completa, bandera oficial, temas adaptados al territorio
 * y prefijo de ranking independiente sin duplicar lógica en MainActivity.
 */
public final class EcosystemSpec {

    public static final class TopicDef {
        public final int topicIndex;
        public final String label;
        public final String assetFile;
        public final String layerType; // "poly", "river", "mountain", "coast", "peak", "island", "park"

        public TopicDef(int topicIndex, String label, String assetFile, String layerType) {
            this.topicIndex = topicIndex;
            this.label = label;
            this.assetFile = assetFile;
            this.layerType = layerType;
        }
    }

    public final String id;
    public final String name;
    public final String rankingPrefix;
    public final int flagDrawableRes;
    public final boolean hasCoast;
    public final boolean ready;
    public final String baseMapAsset;
    public final String neighborsAsset;
    public final List<TopicDef> topics;

    public EcosystemSpec(String id, String name, String rankingPrefix, int flagDrawableRes,
                         boolean hasCoast, boolean ready, String baseMapAsset,
                         String neighborsAsset, List<TopicDef> topics) {
        this.id = id;
        this.name = name;
        this.rankingPrefix = rankingPrefix;
        this.flagDrawableRes = flagDrawableRes;
        this.hasCoast = hasCoast;
        this.ready = ready;
        this.baseMapAsset = baseMapAsset;
        this.neighborsAsset = neighborsAsset;
        this.topics = topics;
    }

    /**
     * Ecosistema nacional de España (100 % operativo).
     */
    public static EcosystemSpec spain() {
        return new EcosystemSpec(
                "spain",
                "España",
                "",
                R.drawable.ic_flag_spain,
                true,
                true,
                "spain_ccaa.json",
                "spain_neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Comunidades", "spain_ccaa.json", "poly"),
                        new TopicDef(1, "Provincias", "spain_provinces.json", "poly"),
                        new TopicDef(2, "Ríos", "spain_rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", "spain_mountains.json", "mountain"),
                        new TopicDef(4, "Cabos y Golfos", "spain_coasts.json", "coast"),
                        new TopicDef(6, "Picos", "spain_peaks.json", "peak"),
                        new TopicDef(7, "Islas", "spain_islands.json", "island"),
                        new TopicDef(9, "Parques Nac.", "spain_parks.json", "park")
                )
        );
    }

    /**
     * Plantilla del primer ecosistema autonómico piloto: Principado de Asturias
     * (preparado en reposo hasta completar sus capas propias a pantalla completa).
     */
    public static EcosystemSpec asturiasTemplate() {
        return new EcosystemSpec(
                "asturias",
                "Principado de Asturias",
                "ccaa_asturias_",
                R.drawable.ic_flag_asturias,
                true,
                true,
                "worlds/asturias/concejos.json",
                "worlds/asturias/neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Concejos", "worlds/asturias/concejos.json", "poly"),
                        new TopicDef(2, "Ríos", "worlds/asturias/rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", "worlds/asturias/mountains.json", "mountain"),
                        new TopicDef(4, "Cabos", "worlds/asturias/coasts.json", "coast"),
                        new TopicDef(6, "Picos", "worlds/asturias/peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec regionalComarcas(String id, String name, int flagRes, String coastLabel) {
        String dir = "worlds/" + id + "/";
        return new EcosystemSpec(
                id,
                name,
                "ccaa_" + id + "_",
                flagRes,
                true,
                true,
                dir + "comarcas.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Comarcas", dir + "comarcas.json", "poly"),
                        new TopicDef(2, "Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(4, coastLabel, dir + "coasts.json", "coast"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec regionalInterior(String id, String name, int flagRes, String baseLabel) {
        String dir = "worlds/" + id + "/";
        return new EcosystemSpec(
                id,
                name,
                "ccaa_" + id + "_",
                flagRes,
                false,
                true,
                dir + "comarcas.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, baseLabel, dir + "comarcas.json", "poly"),
                        new TopicDef(2, "Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec regionalArchipelago(String id, String name, int flagRes, String coastLabel) {
        String dir = "worlds/" + id + "/";
        return new EcosystemSpec(
                id,
                name,
                "ccaa_" + id + "_",
                flagRes,
                true,
                true,
                dir + "comarcas.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Islas", dir + "comarcas.json", "poly"),
                        new TopicDef(3, "Sierras", dir + "mountains.json", "mountain"),
                        new TopicDef(4, coastLabel, dir + "coasts.json", "coast"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec regionalCity(String id, String name, int flagRes) {
        String dir = "worlds/" + id + "/";
        return new EcosystemSpec(
                id,
                name,
                "ccaa_" + id + "_",
                flagRes,
                true,
                true,
                dir + "comarcas.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(4, "Lugares Emblemáticos", dir + "coasts.json", "coast")
                )
        );
    }

    public static EcosystemSpec europeTemplate() {
        String dir = "worlds/europe/";
        return new EcosystemSpec(
                "europe",
                "Europa",
                "eu_",
                R.drawable.ic_flag_europe,
                true,
                true,
                dir + "countries.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Países", dir + "countries.json", "poly"),
                        new TopicDef(2, "Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(4, "Mares y Costas", dir + "coasts.json", "coast"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec americaTemplate() {
        String dir = "worlds/america/";
        return new EcosystemSpec(
                "america",
                "América",
                "am_",
                R.drawable.ic_flag_america,
                true,
                true,
                dir + "countries.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Países", dir + "countries.json", "poly"),
                        new TopicDef(2, "Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(4, "Mares y Costas", dir + "coasts.json", "coast"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec africaTemplate() {
        String dir = "worlds/africa/";
        return new EcosystemSpec(
                "africa",
                "África",
                "af_",
                R.drawable.ic_flag_africa,
                true,
                true,
                dir + "countries.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Países", dir + "countries.json", "poly"),
                        new TopicDef(2, "Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(4, "Mares y Costas", dir + "coasts.json", "coast"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec asiaTemplate() {
        String dir = "worlds/asia/";
        return new EcosystemSpec(
                "asia",
                "Asia",
                "as_",
                R.drawable.ic_flag_asia,
                true,
                true,
                dir + "countries.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Países", dir + "countries.json", "poly"),
                        new TopicDef(2, "Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(4, "Mares y Costas", dir + "coasts.json", "coast"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec oceaniaTemplate() {
        String dir = "worlds/oceania/";
        return new EcosystemSpec(
                "oceania",
                "Oceanía",
                "oc_",
                R.drawable.ic_flag_oceania,
                true,
                true,
                dir + "countries.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Países", dir + "countries.json", "poly"),
                        new TopicDef(2, "Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(4, "Mares y Costas", dir + "coasts.json", "coast"),
                        new TopicDef(6, "Picos", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec worldContinentsTemplate() {
        String dir = "worlds/world_continents/";
        return new EcosystemSpec(
                "world_continents",
                "Mapamundi",
                "wc_",
                R.drawable.ic_flag_world,
                true,
                true,
                dir + "continents.json",
                dir + "neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Continentes", dir + "continents.json", "poly"),
                        new TopicDef(4, "Océanos y Mares", dir + "oceans.json", "coast"),
                        new TopicDef(2, "Grandes Ríos", dir + "rivers.json", "river"),
                        new TopicDef(3, "Cordilleras", dir + "mountains.json", "mountain"),
                        new TopicDef(6, "Techos del Mundo", dir + "peaks.json", "peak")
                )
        );
    }

    public static EcosystemSpec forWorld(String worldId) {
        if (GeoDimension.WORLD_EUROPE.equals(worldId)) return europeTemplate();
        if (GeoDimension.WORLD_AMERICA.equals(worldId)) return americaTemplate();
        if (GeoDimension.WORLD_AFRICA.equals(worldId)) return africaTemplate();
        if (GeoDimension.WORLD_ASIA.equals(worldId)) return asiaTemplate();
        if (GeoDimension.WORLD_OCEANIA.equals(worldId)) return oceaniaTemplate();
        if (GeoDimension.WORLD_CONTINENTS.equals(worldId)) return worldContinentsTemplate();
        if (GeoDimension.WORLD_ASTURIAS.equals(worldId)) return asturiasTemplate();
        if (GeoDimension.WORLD_GALICIA.equals(worldId)) return regionalComarcas("galicia", "Galicia", R.drawable.ic_flag_galicia, "Cabos y Rías");
        if (GeoDimension.WORLD_CANTABRIA.equals(worldId)) return regionalComarcas("cantabria", "Cantabria", R.drawable.ic_flag_cantabria, "Cabos y Bahías");
        if (GeoDimension.WORLD_PAIS_VASCO.equals(worldId)) return regionalComarcas("pais_vasco", "País Vasco", R.drawable.ic_flag_pais_vasco, "Cabos y Rías");
        if (GeoDimension.WORLD_CATALUNA.equals(worldId)) return regionalComarcas("cataluna", "Cataluña", R.drawable.ic_flag_cataluna, "Cabos y Golfos");
        if (GeoDimension.WORLD_VALENCIA.equals(worldId)) return regionalComarcas("valencia", "Comunitat Valenciana", R.drawable.ic_flag_valencia, "Cabos y Golfos");
        if (GeoDimension.WORLD_ANDALUCIA.equals(worldId)) return regionalComarcas("andalucia", "Andalucía", R.drawable.ic_flag_andalucia, "Cabos y Golfos");
        if (GeoDimension.WORLD_MURCIA.equals(worldId)) return regionalComarcas("murcia", "Región de Murcia", R.drawable.ic_flag_murcia, "Cabos y Bahías");
        if (GeoDimension.WORLD_ARAGON.equals(worldId)) return regionalInterior("aragon", "Aragón", R.drawable.ic_flag_aragon, "Comarcas");
        if (GeoDimension.WORLD_NAVARRA.equals(worldId)) return regionalInterior("navarra", "Navarra", R.drawable.ic_flag_navarra, "Merindades");
        if (GeoDimension.WORLD_RIOJA.equals(worldId)) return regionalInterior("rioja", "La Rioja", R.drawable.ic_flag_rioja, "Comarcas");
        if (GeoDimension.WORLD_MADRID.equals(worldId)) return regionalInterior("madrid", "Comunidad de Madrid", R.drawable.ic_flag_madrid, "Comarcas");
        if (GeoDimension.WORLD_EXTREMADURA.equals(worldId)) return regionalInterior("extremadura", "Extremadura", R.drawable.ic_flag_extremadura, "Comarcas");
        if (GeoDimension.WORLD_CASTILLA_MANCHA.equals(worldId)) return regionalInterior("castilla_mancha", "Castilla-La Mancha", R.drawable.ic_flag_castilla_mancha, "Comarcas");
        if (GeoDimension.WORLD_CASTILLA_LEON.equals(worldId)) return regionalInterior("castilla_leon", "Castilla y León", R.drawable.ic_flag_castilla_leon, "Comarcas");
        if (GeoDimension.WORLD_BALEARES.equals(worldId)) return regionalArchipelago("baleares", "Islas Baleares", R.drawable.ic_flag_baleares, "Cabos y Bahías");
        if (GeoDimension.WORLD_CANARIAS.equals(worldId)) return regionalArchipelago("canarias", "Islas Canarias", R.drawable.ic_flag_canarias, "Puntas y Cabos");
        return spain();
    }

    public boolean hasTopic(int topicIndex) {
        if (topics != null) {
            for (TopicDef t : topics) {
                if (t.topicIndex == topicIndex) return true;
            }
        }
        return false;
    }

    public int getDefaultTopicIndex() {
        return (topics != null && !topics.isEmpty()) ? topics.get(0).topicIndex : 0;
    }

    public String getBaseLabel() {
        return topics != null && !topics.isEmpty() ? topics.get(0).label : "Comarcas";
    }

    public String getCoastLabel() {
        if (topics != null) {
            for (TopicDef t : topics) {
                if (t.topicIndex == 4) return t.label;
            }
        }
        return "Cabos";
    }
}
