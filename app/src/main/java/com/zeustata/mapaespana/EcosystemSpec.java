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
                false,
                "worlds/asturias/comarcas.json",
                "worlds/asturias/neighbors.json",
                Arrays.asList(
                        new TopicDef(0, "Comarcas", "worlds/asturias/comarcas.json", "poly"),
                        new TopicDef(1, "Concejos clave", "worlds/asturias/concejos.json", "poly"),
                        new TopicDef(2, "Ríos", "worlds/asturias/rivers.json", "river"),
                        new TopicDef(3, "Picos y Sierras", "worlds/asturias/peaks.json", "peak"),
                        new TopicDef(4, "Cabos y Rías", "worlds/asturias/coasts.json", "coast"),
                        new TopicDef(5, "Espacios Nat.", "worlds/asturias/parks.json", "park")
                )
        );
    }
}
