package com.zeustata.mapaespana;

import java.util.Arrays;
import java.util.List;

/**
 * Definición del Motor de Dimensiones de LodeGeoQuest:
 * - ESPAÑA (dimensión nacional completa)
 * - MI COMUNIDAD (19 CCAA con bandera propia; Asturias activa como piloto, resto Próximamente)
 * - MI MUNDO (Europa y continentes/países del currículo; preparados con Próximamente para Fase 2)
 */
public final class GeoDimension {

    public static final String WORLD_SPAIN = "spain";
    public static final String WORLD_ASTURIAS = "asturias";
    public static final String WORLD_GALICIA = "galicia";
    public static final String WORLD_CANTABRIA = "cantabria";
    public static final String WORLD_PAIS_VASCO = "pais_vasco";
    public static final String WORLD_CATALUNA = "cataluna";
    public static final String WORLD_VALENCIA = "valencia";
    public static final String WORLD_ANDALUCIA = "andalucia";
    public static final String WORLD_MURCIA = "murcia";
    public static final String WORLD_ARAGON = "aragon";
    public static final String WORLD_NAVARRA = "navarra";
    public static final String WORLD_RIOJA = "rioja";
    public static final String WORLD_MADRID = "madrid";
    public static final String WORLD_EXTREMADURA = "extremadura";
    public static final String WORLD_CASTILLA_MANCHA = "castilla_mancha";
    public static final String WORLD_CASTILLA_LEON = "castilla_leon";
    public static final String WORLD_BALEARES = "baleares";
    public static final String WORLD_CANARIAS = "canarias";
    public static final String WORLD_EUROPE = "europe";
    public static final String WORLD_AMERICA = "america";
    public static final String WORLD_AFRICA = "africa";
    public static final String WORLD_ASIA = "asia";
    public static final String WORLD_OCEANIA = "oceania";
    public static final String WORLD_CONTINENTS = "world_continents";

    public static final class DimensionItem {
        public final String id;
        public final String name;
        public final String subtitle;
        public final String flagEmoji;
        public final int flagDrawableRes;
        public final boolean ready;

        public DimensionItem(String id, String name, String subtitle, String flagEmoji, int flagDrawableRes, boolean ready) {
            this.id = id;
            this.name = name;
            this.subtitle = subtitle;
            this.flagEmoji = flagEmoji;
            this.flagDrawableRes = flagDrawableRes;
            this.ready = ready;
        }
    }

    private GeoDimension() {
    }

    public static List<DimensionItem> getCommunities() {
        return Arrays.asList(
                new DimensionItem("asturias", "Principado de Asturias", "78 concejos, cordilleras, ríos y cabos", "🟦", R.drawable.ic_flag_asturias, true),
                new DimensionItem("andalucia", "Andalucía", "62 comarcas, ríos, sierras y costa", "🟩", R.drawable.ic_flag_andalucia, true),
                new DimensionItem("aragon", "Aragón", "33 comarcas, Pirineos, Ebro y picos", "🟨", R.drawable.ic_flag_aragon, true),
                new DimensionItem("baleares", "Islas Baleares", "5 islas, Tramuntana, picos y cabos", "🟪", R.drawable.ic_flag_baleares, true),
                new DimensionItem("canarias", "Islas Canarias", "7 islas, Teide, volcanes y puntas", "🟦", R.drawable.ic_flag_canarias, true),
                new DimensionItem("cantabria", "Cantabria", "12 comarcas, ríos, Picos y costa", "⬜", R.drawable.ic_flag_cantabria, true),
                new DimensionItem("castilla_leon", "Castilla y León", "103 comarcas, Duero, sierras y picos", "🟥", R.drawable.ic_flag_castilla_leon, true),
                new DimensionItem("castilla_mancha", "Castilla-La Mancha", "43 comarcas, Tajo, Guadiana y sierras", "🟥", R.drawable.ic_flag_castilla_mancha, true),
                new DimensionItem("cataluna", "Cataluña", "42 comarcas, Pirineos, ríos y costa", "🟨", R.drawable.ic_flag_cataluna, true),
                new DimensionItem("extremadura", "Extremadura", "15 comarcas, Tajo, Guadiana y sierras", "🟩", R.drawable.ic_flag_extremadura, true),
                new DimensionItem("galicia", "Galicia", "53 comarcas, rías, ríos y sierras", "🟦", R.drawable.ic_flag_galicia, true),
                new DimensionItem("madrid", "Comunidad de Madrid", "11 comarcas, Guadarrama y ríos", "🟥", R.drawable.ic_flag_madrid, true),
                new DimensionItem("murcia", "Región de Murcia", "9 comarcas, Segura, sierras y costa", "🟥", R.drawable.ic_flag_murcia, true),
                new DimensionItem("navarra", "Comunidad Foral de Navarra", "5 merindades, Pirineos y Ebro", "🟥", R.drawable.ic_flag_navarra, true),
                new DimensionItem("pais_vasco", "País Vasco", "3 territorios, montes, ríos y costa", "🟩", R.drawable.ic_flag_pais_vasco, true),
                new DimensionItem("rioja", "La Rioja", "10 comarcas, Demanda y valle del Ebro", "🟥", R.drawable.ic_flag_rioja, true),
                new DimensionItem("valencia", "Comunitat Valenciana", "30 comarcas, ríos, sierras y costa", "🟨", R.drawable.ic_flag_valencia, true)
        );
    }

    public static List<DimensionItem> getWorldRegions() {
        return Arrays.asList(
                new DimensionItem("europe", "Europa", "43 países, capitales, ríos y cordilleras", "🇪🇺", R.drawable.ic_flag_europe, true),
                new DimensionItem("world_continents", "Continentes y Océanos", "6 continentes, 5 océanos, ríos y techos del mundo", "🌍", R.drawable.ic_flag_world, true),
                new DimensionItem("america", "América", "30 países, capitales, ríos y cordilleras", "🌎", R.drawable.ic_flag_america, true),
                new DimensionItem("africa", "África", "50 países, capitales, Nilo y Kilimanjaro", "🌍", R.drawable.ic_flag_africa, true),
                new DimensionItem("asia", "Asia", "49 países, capitales, Himalaya y Everest", "🌏", R.drawable.ic_flag_asia, true),
                new DimensionItem("oceania", "Oceanía", "12 países, Australia, Nueva Zelanda y Pacífico", "🌏", R.drawable.ic_flag_oceania, true)
        );
    }
}
