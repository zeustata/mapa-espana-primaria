# RECUERDOS.md — Juego Mapa de España (Primaria) (zeustata)

## 🔔 Flujo Obligatorio de Entrega (GitHub + Buzón de Telegram)
- Tras compilar y verificar una nueva versión en local (y recibir el visto bueno de Lendo):
  1. Hacer `git commit` + `git push origin main` (incluyendo siempre `RECUERDOS.md` actualizado).
  2. Enviar el APK compilado (`app/build/outputs/apk/debug/app-debug.apk`, renombrado como `MapaEspana_Primaria_vX.Y.Z.apk`) al buzón de Telegram de Lendo usando la configuración de `C:\Users\NUC\Downloads\IA\Buzon_Telegram\notificar_lendo.py` (`sendDocument`, sin imprimir nunca el token).

## 📌 Idea Inicial y Especificación de Lendo (2026-12-01) — Estado: En espera (sin iniciar desarrollo)
- **Objetivo:** Juego educativo sencillo y limpio para niños de Primaria para aprender de forma visual e interactiva:
  - **Comunidades Autónomas (CCAA)**
  - **Provincias**
  - **Ríos**
  - **Cordilleras / Sistemas montañosos**
- **Destino:** Publicación en **Google Play Store** (cuenta `zeustata`, cumpliendo Política de Familias).
- **Requisitos confirmados por Lendo:**
  - **Cero publicidad** (sin anuncios, sin registro y sin recogida de datos de menores; 100 % offline).
  - **Diseño limpio:** centrado simplemente en un **mapa de España** claro y manejable (con recuadro para Canarias).
  - **Orientación horizontal (`landscape`)** y adaptado tanto a **móviles** como a **tablets** (esencial para que los dedos de los peques no tapen provincias pequeñas).
- **Estado actual:** Arrancado en local (`v0.1.0`, build 1).

## Hito v0.1.0 (build 1 · 2026-12-03) — Arranque del Proyecto Android Nativo Horizontal (Móvil + Tablet)
- **Carpeta:** `C:\Users\NUC\Downloads\IA\Mapa_Espana_Primaria` (`com.zeustata.mapaespana`, `minSdk 24`, `targetSdk 36`, `0` permisos, `100 %` offline, sin anuncios, apta para Política de Familias de Google Play).
- **Mapa vectorial interactivo (`SpainMapData.java` + `SpainMapView.java`):**
  - 17 Comunidades Autónomas + Ceuta y Melilla con recuadro inferior izquierdo para Islas Canarias.
  - Escalado proporcional automático en horizontal (`sensorLandscape`) para móvil y tablet, zoom con pellizco + arrastre + botón «Centrar».
- **Interfaz horizontal (`activity_main.xml` + `MainActivity.java`):**
  - Mapa a la izquierda (~72 %) y panel lateral a la derecha (~28 %) con **Modo Explorar** (nombre y capital al tocar) y **Modo Jugar** (preguntas aleatorias con marcador de aciertos y fallos), más botones preparados para **Provincias**, **Ríos** y **Cordilleras**.
  - Compilado y verificado en local (`assembleDebug` OK).

## Hito v0.2.0 (build 2 · 2026-12-03) — Cartografía Real de España y Acabado Atlas Moderno
- **Siluetas reales (`assets/spain_ccaa.json`, 19 KB, 100 % offline):** generadas a partir de GeoJSON abierto oficial de las Comunidades Autónomas de España con proyección corregida (`cos(40°)`) y simplificación Douglas-Peucker para 60 FPS fluidos con costas, islas Baleares y Canarias reales.
- **Acabado Atlas interactivo (`SpainMapView.java`):** mar con degradado oceánico, cuadrícula sutil de meridianos/paralelos, sombra proyectada 3D bajo la costa y recuadro cristal para Canarias.

## Hito v0.3.0 (build 3 · 2026-12-03) — Salto Visual 2026: Volumen, Confeti de Estrellas, Burbuja Flotante y Panel Cristal
- **Mapa vivo (`SpainMapView.java`):** degradado volumétrico en cada comunidad, explosión animada de partículas/estrellas al acertar, ocultación inteligente de etiquetas en comunidades pequeñas hasta hacer zoom y burbuja flotante cristal con nombre + capital al tocar.
- **Panel lateral moderno (`activity_main.xml`, `bg_panel_root.xml`, `bg_panel_card.xml`, `MainActivity.java`):** degradado nocturno *Liquid Glass*, tarjeta redondeada `16dp`, barra de progreso visual y racha de aciertos (`🔥`).

## Hito v0.3.1 (build 4 · 2026-12-03) — Corrección de Capitales, Colores y Melilla (`spain_ccaa.json`)
- **Datos corregidos (`assets/spain_ccaa.json`):**
  - **Andalucía:** corregida tilde, asignada capital **`Sevilla`** y color propio verde (`#22C55E`, antes gris `#94A3B8`).
  - **Aragón:** corregida tilde, asignada capital **`Zaragoza`** y color propio ámbar (`#F59E0B`, antes gris `#94A3B8`).
  - **Melilla:** añadida la 19.ª entidad territorial (`id: melilla`, capital **`Melilla`**, color `#F472B6`) en su posición proyectada real al sureste de Ceuta.

## Hito v0.4.0 (build 5 · 2026-12-03) — Modo Provincias Completo (50 Provincias Reales + Capitales)
- **Cartografía real (`assets/spain_provinces.json`, 43 KB, 100 % offline):** generada a partir de GeoJSON abierto de las **50 provincias de España** con proyección `1000 × 760`, recuadro de Islas Canarias (Las Palmas y Santa Cruz de Tenerife), simplificación Douglas-Peucker y sus 50 capitales oficiales.
- **Selector de categoría activo (`SpainMapData.java`, `MainActivity.java`):** conmutador funcional entre **CCAA** (19) y **Provincias** (50) tanto en **Modo Explorar** como en **Modo Jugar** con racha, progreso y burbuja flotante.

## Hito v0.4.1 (build 6 · 2026-12-03) — Fix Botones de Categoría en Panel Lateral Móvil
- **Ajuste visual (`activity_main.xml`, `MainActivity.java`):** actualizados los botones de temas a **`Comunidades`** y **`Provincias`** (sin «próx.»), con `paddingHorizontal="8dp"`, `maxLines="1"` y contraste activo/inactivo unificado (`#0284C7` / `#FFFFFF` frente a `#1E293B` / `#CBD5E1`) para que quepan limpios en 1 línea en móviles en horizontal.

## Hito v0.4.2 (build 7 · 2026-12-03) — Separación de Canarias, Costa de África en Gris y Marcadores Ceuta/Melilla
- **Espaciado del Atlas (`spain_ccaa.json`, `spain_provinces.json`, `SpainMapView.java`):** desplazada la Península hacia arriba (`-24`) y el recuadro de Islas Canarias hacia abajo-izquierda para dejar un canal de mar limpio entre Andalucía y Canarias.
- **Norte de África + Ceuta y Melilla (`SpainMapView.java`):** añadida silueta gris suave del norte de África (Marruecos / Estrecho de Gibraltar) y marcadores circulares con borde blanco sobre Ceuta y Melilla para que destaquen a simple vista y sean fáciles de tocar.

## Hito v0.4.3 (build 8 · 2026-12-03) — Cero Solape Canarias–África y Zona Táctil Amplia para Ceuta/Melilla
- **Separación limpia (`SpainMapView.java`, `spain_ccaa.json`, `spain_provinces.json`):** recuadro de Canarias desplazado a `x = 8..248` y costa africana iniciada en `x = 272` (`24 px` de mar limpio sin superposición).
- **Toque fiable en Ceuta y Melilla (`SpainMapView.java` → `handleTap`):** comprobación prioritaria con radio táctil amplio (`26` unidades de mapa) y marcador visual de radio `11`.

## Hito v0.4.4 (build 9 · 2026-12-03) — Toque Infalible en Todo el Recuadro de Islas Canarias
- **Respaldo táctil inteligente (`SpainMapView.java` → `handleTap`):** cualquier toque en el agua dentro del recuadro de Canarias (`8..248, 624..750`) selecciona al instante **Islas Canarias** (en modo Comunidades) o la provincia canaria más cercana (**Santa Cruz de Tenerife** / **Las Palmas**, en modo Provincias).

## Hito v0.5.0 (build 10 · 2026-12-03) — Sistema de Vidas, Suspense y Banners Arcade de Nota Final
- **Vidas y corte automático (`MainActivity.java`):** contador de vidas (`❤️`) en el marcador con alerta de color al quedar pocas vidas (`<= 4` ámbar, `<= 2` rojo) y corte instantáneo de partida con banner **«¡PERDISTE!»** cuando los fallos impiden matemáticamente llegar al aprobado (`5,0`).
- **Banners de calificación escolar (`activity_main.xml`, `MainActivity.java`):** superposición arcade animada al completar el mapa con nota sobre 10 y medalla (**¡APROBADO!**, **¡BIEN!**, **¡NOTABLE!** o **¡SOBRESALIENTE!**) más botones **«Reintentar»** y **«Explorar»**.

## Hito v0.6.0 (build 11 · 2026-12-03) — Provincias por Comunidad Autónoma con Auto-Zoom
- **Filtro inteligente por CCAA (`spain_provinces.json`, `SpainMapData.java`, `SpainMapView.java`, `MainActivity.java`):**
  - Añadido selector **`Zona: Toda España (50) ▾`** en modo Provincias con acceso directo a **Toda España (50)** y a las **10 Comunidades pluriprovinciales** (*Andalucía 8, Castilla y León 9, Castilla-La Mancha 5, Galicia 4, Cataluña 4, Aragón 3, C. Valenciana 3, País Vasco 3, Extremadura 2 e Islas Canarias 2*).
  - Al elegir una Comunidad, el resto de España se atenúa en gris de contexto, las provincias de esa Comunidad se iluminan a todo color y el mapa hace **auto-zoom automático** encuadrándolas para explorar y jugar cómodamente.

## Hito v0.7.0 (build 12 · 2026-12-03) — Modo Ríos de España (15 Ríos de Primaria + Filtro por Vertiente)
- **Cartografía fluvial real (`assets/spain_rivers.json`, `SpainMapData.java`):** los 15 ríos principales de Primaria proyectados sobre la Península (`Navia`, `Nalón`, `Nervión`, `Bidasoa`, `Miño`, `Duero`, `Tajo`, `Guadiana`, `Guadalquivir`, `Ter`, `Llobregat`, `Ebro`, `Turia`, `Júcar` y `Segura`) con su vertiente oficial.
- **Mapa físico y toque cómodo (`SpainMapView.java`, `MainActivity.java`, `activity_main.xml`):** fondo físico suave en modo Ríos, cauces en azul brillante con halo blanco, detección táctil por distancia al cauce (`radio 22`) y filtro por **Vertiente** (*Todas 15*, *Cantábrica 4*, *Atlántica 5*, *Mediterránea 6*) en **Explorar** y **Jugar**.

## Hito v0.7.1 (build 13 · 2026-12-03) — Rediseño Atlas Profesional de los Ríos (Curvas Suaves y Doble Trazo de Agua)
- **Estética fluvial realista (`SpainMapView.java`):** sustituidas las polilíneas rectas por curvas cuadráticas orgánicas (`quadTo`), eliminado el halo blanco grueso por doble trazo de agua (orilla azul océano `#0369A1` + corriente interior `#38BDF8` + punto de nacimiento) y atenuadas las fronteras internas en modo mapa físico (`physicalBorderPaint`).

## Hito v0.7.2 (build 14 · 2026-12-03) — Submenú de Vertientes Debajo del Botón «Ríos»
- **Ergonomía de menú (`activity_main.xml`, `MainActivity.java`):** separado el selector de vertientes en su propio botón dedicado (`btn_river_watershed`) situado justo debajo de **Ríos**, dejando `btn_province_zone` exclusivamente debajo de **Provincias** para que cada submenú se despliegue siempre bajo su categoría.

## Hito v0.7.3 (build 15 · 2026-12-03) — Ampliación a 24 Ríos de España (3 Más por Vertiente)
- **Cartografía fluvial ampliada (`assets/spain_rivers.json`, `MainActivity.java`, `activity_main.xml`):** ampliado el catálogo de 15 a **24 ríos** proyectados con coordenadas reales:
  - **Cantábrica (7):** + **Eo**, **Sella** y **Deva**.
  - **Atlántica (8):** + **Tambre**, **Odiel** y **Guadalete**.
  - **Mediterránea (9):** + **Guadalhorce**, **Almanzora** y **Mijares**.

## Hito v0.8.0 (build 16 · 2026-12-03) — Modo Cordilleras / Relieve de España (12 Sistemas Montañosos)
- **Cartografía de relieve (`assets/spain_mountains.json`, `SpainMapData.java`):** 12 sistemas montañosos de Primaria con su pico más alto (*Pirineos, Cordillera Cantábrica, Macizo Galaico, Montes de León, Montes Vascos, Sistema Ibérico, Cordillera Costero-Catalana, Sistema Central, Montes de Toledo, Sierra Morena, Sistemas Béticos y Teide en Canarias*).
- **Estética Atlas Físico (`SpainMapView.java`, `MainActivity.java`, `activity_main.xml`):** trazado de cordilleras con banda de relieve y picos triangulares con cumbre nevada, detección táctil por cercanía (`radio 26`) y botón **Cordilleras** activo en **Explorar** y **Jugar**.

## Hito v0.8.1 (build 17 · 2026-12-03) — Rediseño Atlas 3D de Cordilleras (14 Unidades Oficiales Sin Línea Gruesa)
- **Estética profesional (`SpainMapView.java`):** eliminada la banda marrón gruesa y sustituida por cadenas de picos 3D con doble ladera (cara iluminada + sombra lateral + sombra suave en base), alturas variadas en arco y cumbre nevada solo en alta montaña (> 2.000 m).
- **Catálogo completo de Primaria (`assets/spain_mountains.json`):** ampliado a las **14 unidades oficiales de relieve** separando **Cordillera Subbética** y **Cordillera Penibética** y añadiendo la **Serra de Tramuntana** en Islas Baleares.

## Hito v0.9.0 (build 18 · 2026-12-03) — Sonidos Arcade Offline y Medallas/Récords Guardados por Tema
- **Audio sintetizado 100 % offline (`audio/SoundEffects.java`):** efectos suaves y alegres al acertar, fallar, aprobar/Sobresaliente y perder, con botón de silencio persistente (`🔊` / `🔇`) en la cabecera del panel lateral.
- **Progreso y medallas locales (`MainActivity.java`):** guardado en `SharedPreferences` (100 % local, sin datos personales) de la mejor nota por tema con medallas visibles en cada botón (`🥉` aprobado, `🥈` notable, `🥇` sobresaliente) y aviso de nuevo récord.

## Hito v0.9.1 (build 19 · 2026-12-03) — Rediseño Atlas Hipsométrico de Cordilleras (Relieve en 3 Capas + Cumbre Única)
- **Estética Atlas Físico real (`SpainMapView.java`):** eliminada la repetición de triangulitos; cada cordillera se dibuja con curva suave (`quadTo`) en **3 capas hipsométricas concéntricas** (ocre base `#D4A373`, terracota media `#B4652E`, cresta alpina `#78350F` + sombra sutil), un **único marcador de cumbre** por cordillera y etiquetas cortas limpias sin solapes.

## Hito v0.9.2 (build 20 · 2026-12-03) — Icono Profesional Adaptativo + Icono 512×512 para Google Play
- **Identidad visual (`mipmap-*`, `mipmap-anydpi-v26`, `drawable-nodpi/ic_launcher_foreground.png`, `play_store_icon_512.png`):** sustituido el icono por defecto de Android por un icono profesional de atlas infantil (España con Baleares y Canarias sobre azul océano `#054B87` y estrella dorada), generado en todas las densidades (`mdpi` a `xxxhdpi`), adaptativo sin recorte en zona segura y copia `512 × 512 px` lista para Google Play Console.

## Hito v0.9.3 (build 21 · 2026-12-03) — Interfaz Intuitiva Adaptativa (Cuadrícula 2×2 sin Scroll, HUD Limpio y Pista 💡)
- **Panel adaptativo de 2 estados (`activity_main.xml`, `MainActivity.java`):**
  - **Modo Explorar:** cabecera compacta, selector `🔍 Explorar` / `🎮 Jugar` y cuadrícula **2×2 con iconos y medallas** (`🗺️ Comunidades`, `📍 Provincias`, `🌊 Ríos`, `⛰️ Cordilleras`) que cabe completa en móviles horizontales (`360 dp`) sin scroll oculto.
  - **Modo Jugar:** los botones de temas se ocultan automáticamente para evitar toques accidentales y dejar un **HUD limpio de partida** con la pregunta, vidas/racha, barra de progreso, botón **`💡 Pista`** y botón **`← Temas`**.
- **Baliza de Pista y botón Centrar inteligente (`SpainMapView.java`):** `flashHint(id)` dibuja una onda dorada pulsante sobre el objetivo en el mapa y `OnZoomStateListener` muestra **`🎯 Centrar`** solo cuando el mapa está con zoom o desplazado.

## Hito v0.9.4 (build 22 · 2026-12-04) — Atlas Escolar Ilustrado y Mar Vivo Optimizado
- **Contexto geográfico completo (`SpainMapView.java`):** añadidas las siluetas de **Portugal** y sur de **Francia** (dibujadas bajo España para encaje sin huecos) junto al Norte de África, con etiquetas discretas (`PORTUGAL`, `FRANCIA`, `ÁFRICA`), topónimos en cursiva de **Mar Cantábrico**, **Océano Atlántico** y **Mar Mediterráneo**, y una **Rosa de los Vientos** fija (`N/S/E/O`) en la esquina superior izquierda.
- **Mar vivo y batimetría costera (`SpainMapView.java`):** olas lentas translúcidas en desplazamiento suave (~20 FPS, pausadas automáticamente en segundo plano) y doble halo de aguas someras con pulso sutil rodeando toda la costa.
- **Tierra más rica y cero GC en `onDraw`:** degradados de regiones y mar pre-cacheados (`regionShaders`, `seaShader`, `physicalLandShader` con transición verde costa → meseta cálida para Ríos/Cordilleras), perfilado costero azul profundo y marcadores discretos de capital en modo Explorar.

## Hito v0.9.5 (build 23 · 2026-12-04) — Siluetas Reales de Países Vecinos (Natural Earth 50m)
- **Cartografía real offline (`assets/spain_neighbors.json`, 22 KB):** generada a partir de Natural Earth 50m (dominio público) con la misma transformación afín exacta de `spain_ccaa.json`, incorporando las fronteras y costas reales de **Portugal**, **Francia**, **Andorra**, **Marruecos** y **Argelia** en lugar de siluetas aproximadas.
- **Integración (`SpainMapData.java`, `SpainMapView.java`, `MainActivity.java`):** carga de `spain_neighbors.json` al iniciar y reajuste fino de los topónimos de mares para no solapar con Portugal ni Francia.

## Hito v0.9.6 (build 24 · 2026-12-04) — Nombre Oficial «Atlas España · Primaria», Resumen «A repasar» y Botón Info
- **Identidad oficial (`AndroidManifest.xml`, `activity_main.xml`):** renombrada la aplicación a **«Atlas España · Primaria»** (cabecera compacta `Atlas España`).
- **Resumen pedagógico al final de partida (`MainActivity.java`):** registro sin duplicados de los elementos fallados (`missedNames`) y muestra de **`📚 A repasar: ...`** en el banner de nota final.
- **Transparencia y blindaje Play Store (`activity_main.xml`, `MainActivity.java`):** añadido botón discreto **`ℹ️`** en la cabecera con diálogo de privacidad (*100 % offline · Sin anuncios · Sin recogida de datos · 0 permisos*) y atribución de datos abiertos (Natural Earth).

## Hito v0.9.7 (build 25 · 2026-12-04) — Marca «Atlas Vivo» + Icono Real + Niveles (Básico/Normal/Experto) + Comodín CCAA (-50 %)
- **Marca escalable e icono real (`AndroidManifest.xml`, `activity_main.xml`):** enlazados `android:icon="@mipmap/ic_launcher"` y `android:roundIcon="@mipmap/ic_launcher_round"` con nombre corto **`Atlas Vivo`** (listo para crecer a Europa/Mundo sin cortarse bajo el icono).
- **Niveles de dificultad en Ríos y Cordilleras (`activity_main.xml`, `MainActivity.java`):** selector compacto **`Nivel: Básico / Normal / Experto ▾`** que filtra en vivo mapa y preguntas (**Ríos:** `9 / 16 / 24`; **Cordilleras:** `7 / 11 / 14`), compatible con el filtro de vertientes.
- **Comodín CCAA (-50 %) en Provincias a nivel nacional (`MainActivity.java`):** en modo Provincias (Toda España), el botón de ayuda pasa a **`🃏 Comodín (-50%)`**, revela a qué Comunidad Autónoma pertenece la provincia buscada y pondera el acierto a `0,5` puntos en la nota final.

## Hito v0.9.8 (build 26 · 2026-12-04) — Nuevo Motor de Sonido `SoundPool` + 6 Efectos Alegres Polifónicos
- **Fiabilidad total (`audio/SoundEffects.java`):** sustituido `AudioTrack` secuencial con `Thread.sleep` por **`SoundPool` nativo de Android** precargado en RAM (`maxStreams = 6`, latencia cero, sin cortes al tocar rápido).
- **Efectos musicales alegres (`res/raw/sfx_*.wav`, 44,1 kHz, 100 % offline):** 6 efectos de marimba/campanilla polifónicos con eco cálido (`sfx_tap`, `sfx_correct`, `sfx_streak` con tono ascendente en rachas `>= 3`, `sfx_wrong` suave de madera, `sfx_victory` y `sfx_gameover`).

## Hito v0.9.9 (build 27 · 2026-12-04) — Perfil de Explorador (Nombre + Avatar), Guía con Voz Offline (TTS), Pistas de Dirección y «Repasar Fallos»
- **Perfil local 100 % offline (`activity_main.xml`, `MainActivity.java`):** diálogo de bienvenida y pastilla clickable en el panel (`🦊 ¡Hola, Nombre! ✎`) con 5 avatares (`🦊`, `🦉`, `🦁`, `🚀`, `🧭`), guardado exclusivamente en `SharedPreferences`.
- **Guía inteligente + Voz `TextToSpeech` en español (`🗣️` / `🤫`):** ánimos personalizados por nombre en rachas y al final de partida, más cálculo geométrico real de dirección al fallar (*«Busca más al sur / noreste...»*), 100 % offline y con 0 permisos.
- **Botón «🔁 Repasar solo mis fallos» y cartel final renovado:** el banner final muestra avatar + estrellas (`⭐` / `⭐⭐` / `⭐⭐⭐`), márgenes más cómodos en horizontal y botón directo para practicar únicamente los elementos fallados en la partida.
- **Mejora de voz offline y Nivel Experto ampliado (`v0.9.9`):** selección automática de la mejor voz `es-ES` local de alta calidad (`Voice.QUALITY_HIGH`, `pitch 1.06`, `rate 0.98`), ampliación de **Ríos** a **32** (+ *Sil, Esla, Pisuerga, Jarama, Genil, Jalón, Segre, Aragón*) y **Relieve** a **18** (+ *Picos de Europa, Sierra Nevada, Depresión del Ebro, Depresión del Guadalquivir*), más overlay propio de perfil (`profile_overlay`) con 6 personajes infantiles (`👦 👧 🧒 🦸‍♂️ 🦸‍♀️ 🧑‍🚀`).
- **Compromiso de Princesa con Lendo:** avisar siempre con antelación si una conversación se alarga demasiado o conviene compactar (`/compact`) y dejar `RECUERDOS.md` al día antes de perder contexto.


## Hito v0.9.10 (build 28 · 2026-12-04) — Panel Lateral Simplificado e Intuitivo (Ajustes ⚙️ + Botón Protagonista ▶ JUGAR)
- **Rediseño limpio del panel (`activity_main.xml`, `MainActivity.java`):**
  - Agrupados Perfil, Sonidos, Voz guía e Info en un único botón **`⚙️`** en la cabecera (`showSettingsDialog()`), eliminando la sobrecarga de 4 botones pequeños arriba.
  - Eliminado el selector redundante `Explorar / Jugar` (tocar el mapa explora directamente), ampliados los 4 botones de temas a `48 dp` con texto `11.5sp` y añadido un botón protagonista verde **`▶ JUGAR`** (`46 dp`) debajo de la tarjeta para iniciar partida sin dudas.

## Hito v0.9.11 (build 29 · 2026-12-04) — Salto Profesional Fase 1: 9 Iconos Vectoriales Propios y Panel de Ajustes Integrado
- **Iconografía vectorial uniforme (`res/drawable/ic_*.xml`):** sustituidos todos los emojis de los botones de interfaz por 9 `VectorDrawable` propios (`ic_settings`, `ic_map_ccaa`, `ic_pin_provinces`, `ic_waves_rivers`, `ic_mountain_relief`, `ic_play`, `ic_hint`, `ic_back`, `ic_center`) con tinte dinámico activo/inactivo.
- **Panel propio de Ajustes (`settings_overlay` en `activity_main.xml` + `MainActivity.java`):** sustituido el `AlertDialog` nativo genérico por una tarjeta propia con el mismo estilo visual nocturno de Atlas Vivo (Perfil, Sonidos, Voz guía e Info).


## Hito v0.9.12 (build 30 · 2026-12-05) — Calibración Cartográfica, Melilla, Tramuntana y Rediseño Atlas Físico de Ríos y Cordilleras
- **Melilla en tierra firme (`assets/spain_ccaa.json`):** recolocada exactamente en el cabo de Tres Forcas (`431.5, 667.0`) sobre la costa de Marruecos para que deje de flotar en el mar de Alborán.
- **Relieve y Cordilleras de Atlas Físico (`assets/spain_mountains.json`, `SpainMapView.java`):**
  - Recolocada la **Serra de Tramuntana** sobre la costa noroeste real de Mallorca (antes desplazada al mar).
  - Diferenciadas visualmente las **Depresiones del Ebro y del Guadalquivir** (`ccaa: "valley"`) como cuencas verdes suaves sin pico de montaña.
  - Sustituidas las barras rígidas por un perfil hipsométrico afinado hacia los extremos (más ancho en el centro y fino en las puntas) con cresta fina y marcador de cumbre proporcionado.
  - Recalibradas las 18 etiquetas (`11sp`) para eliminar solapes entre *Cantábrica / Picos de Europa*, *Macizo Galaico / Montes de León*, *Ibérico / Depresión del Ebro* y *Depresión del Guadalquivir / Penibética*.
- **Ríos con grosor progresivo y cauces calibrados (`assets/spain_rivers.json`, `SpainMapView.java`):**
  - Trazado fluvial progresivo (nace fino y se ensancha hacia la desembocadura; afluentes más finos) para eliminar el aspecto de tubería uniforme.
  - Prolongados y suavizados los cauces de *Guadalquivir, Guadalete, Guadalhorce, Almanzora, Odiel, Turia, Mijares* y *Júcar* hasta su costa real.
  - Recalibradas las 32 etiquetas (`10.5sp`) y elevado el topónimo `MAR CANTÁBRICO` (`y = 28`) para cero colisiones en Nivel Experto.


## Hito v0.9.13 (build 31 · 2026-12-05) — Alineación Exacta de Provincias con Portugal/Francia y Pastilla de Perfil Visible
- **Encaje sellado en Provincias (`assets/spain_provinces.json`):** aplicada transformación afín exacta del marco peninsular de Provincias al de CCAA (`[66.6, 27.1, 797.1, 615.4]`), eliminando la rendija azul entre Portugal y las provincias fronterizas.
- **Perfil siempre a mano (`activity_main.xml`, `MainActivity.java`):** recuperada la pastilla compacta clickable (`btn_profile_chip`, `👦 ¡Hola, Nombre! ✎`) justo debajo de `Atlas Vivo` en el panel lateral, manteniendo también el acceso desde `⚙️ Ajustes`.


## Hito v0.9.14 (build 32 · 2026-12-05) — Multiusuario 100 % Offline, Rescate de Perfil y Ranking por Tema
- **Multiusuario local (`MainActivity.java`, `activity_main.xml`):**
  - Persistencia de múltiples exploradores en `SharedPreferences` (`profiles_json`, `active_profile_id`) con rescate automático del usuario y récords anteriores (`player_name`, `best_grade_0..3`).
  - Pastilla superior (`btn_profile_chip`) ya inicializada en `onCreate` y operativa desde el arranque; al pulsarla abre `profile_overlay` con selector horizontal de perfiles existentes + botón **`+ Nuevo`** para crear hermanos/alumnos con su propio nombre, avatar y medallas independientes.
- **Tarjeta de Ranking dinámico (`card_ranking` debajo de `▶ JUGAR`):** muestra en vivo el podio Top 3 del tema seleccionado (**Comunidades**, **Provincias**, **Ríos** o **Cordilleras**), destacando al explorador activo (`★`) y ocultándose automáticamente durante la partida.


## Hito v0.9.15 (build 33 · 2026-12-05) — Recorte Adaptativo del Mapa en Móviles Panorámicos (1,32:1)
- **Encuadre exacto en cualquier pantalla (`activity_main.xml`, `MainActivity.java`):** cálculo dinámico del ancho de `map_container` en `OnLayoutChangeListener` ajustado a la proporción real del mapa (`altura × 1,32`), con topes de seguridad (`<= 72 %` del ancho total y mínimo `220 dp` para `side_panel`). En móviles panorámicos (20:9) elimina las franjas de mar sobrante y el corte de Argelia, cediendo ese espacio al panel lateral derecho para que botones y Ranking respiren sin recortes ni encogimientos.


## Hito v0.9.16 (build 34 · 2026-12-05) — Etiquetas Más Grandes en Ríos y Cordilleras con Anti-Colisión
- **Legibilidad mejorada (`SpainMapView.java`):** aumentadas las etiquetas de **Ríos** a `13.5` (halo `3.8`) y **Cordilleras** a `14.5` (halo `4.2`), añadiendo `drawNonOverlappingLabel(...)` para desplazar automáticamente cualquier etiqueta que choque con otra y mantener cero solapes incluso en Nivel Experto.


## Hito v0.9.17 (build 35 · 2026-12-05) — Desplegable Compacto de Temas (Escalable) y Panel Limpio Sin Medallas
- **Selector único de temas (`activity_main.xml`, `MainActivity.java`):** sustituida la cuadrícula de 4 botones por un único botón desplegable **`Tema: Comunidades ▾`** (`btn_topic_picker`) con icono vectorial dinámico, liberando ~100 dp verticales en el panel lateral para que quepan Perfil, Tema, Explorar, **▶ JUGAR** y **Ranking** incluso en móviles horizontales y preparando la app para futuros temas.
- **Limpieza visual:** eliminadas las medallas (`🥇 🥈 🥉`) de los botones de temas, quedando centralizadas en la tarjeta de **Ranking**.


## Hito v0.9.18 (build 36 · 2026-12-05) — Encuadre Ceñido a España (+15 % de Tamaño y Centrado Exacto)
- **Cámara ajustada al territorio real (`SpainMapView.java`, `MainActivity.java`):** encuadre base reducido de `1000 × 760` a `866 × 740` (`x: 4..870`, `y: 12..752`), eliminando el sobrante de Francia, Argelia y mar derecho para agrandar y centrar España automáticamente en móvil y tablet.


## Hito v0.9.19 (build 37 · 2026-12-05) — Canarias Elevadas y Recorte Inferior de África (+9 % Extra)
- **Máximo aprovechamiento vertical (`spain_ccaa.json`, `spain_provinces.json`, `spain_mountains.json`, `SpainMapView.java`, `MainActivity.java`):** elevadas las Islas Canarias, el Teide y su recuadro táctil `48 px` (`y: 576..694`) y recortado el encuadre vertical de la cámara a `682 px` (`y: 14..696`), comiendo la franja inferior de África y ampliando la Península otro ~9 % manteniendo Ceuta y Melilla intactas.


## Hito v0.9.20 (build 38 · 2026-12-05) — Salto Estético «Atlas Vivo»: Respiración, Háptica, Botones Cristal y Selector Nocturno de Temas
- **Interfaz viva (`bg_btn_play_alive.xml`, `bg_btn_topic_alive.xml`, `bg_chip_glass.xml`, `MainActivity.java`):**
  - Botones con degradado luminoso y borde cristal, respiración continua (*breathing* `1.00 ↔ 1.028`) en **`▶ JUGAR`**, efecto muelle elástico al presionar (`0.95 → 1.00`) y vibración háptica táctil (`KEYBOARD_TAP`, 0 permisos).
- **Selector propio de Temas (`topic_overlay` en `activity_main.xml` + `MainActivity.java`):** sustituido el `AlertDialog` blanco por una tarjeta nocturna cristal con cuadrícula 2×2 animada (*fade + pop*), iconos vectoriales y subtítulos.
- **Gestión completa de usuarios y ranking:** nombre por defecto cambiado a **`Usuario`**, añadido botón **`Borrar`** en `profile_overlay` y botón **`Resetear ranking`** en `settings_overlay`.


## Hito v0.9.21 (build 39 · 2026-12-05) — Acabado Liquid Glass, Respiración Sedosa y Mar con Reflejos Solares
- **Liquid Glass real (`bg_panel_card.xml`, `bg_btn_play_alive.xml`, `bg_btn_topic_alive.xml`, `bg_chip_glass.xml`):** capas `<layer-list>` con reflejo especular cristalino superior y bordes luminosos.
- **Respiración sin tirones y perfil fino (`activity_main.xml`, `MainActivity.java`):** `AnimatorSet` con `AccelerateDecelerateInterpolator` (`1.00 ↔ 1.022`) con pausa limpia al pulsar, `clipChildren="false"` en el panel lateral y pastilla de perfil adelgazada a `28 dp` (`11sp`).
- **Mar vivo (`SpainMapView.java`):** oleaje más visible y fluido con destellos solares (*sun glints*) que respiran suavemente sobre el agua.


## Hito v0.9.22 (build 40 · 2026-12-05) — Fix Opacidad 100 % en Polígonos tras Reflejos del Mar
- **Corrección quirúrgica (`SpainMapView.java`):** restaurado `fillPaint.setAlpha(255)` al finalizar `drawAnimatedSeaWaves` para que las Comunidades y Provincias se dibujen siempre 100 % opacas sobre el mar animado.


## Hito v0.9.23 (build 41 · 2026-12-05) — Brillos Estelares en el Mar, Logo «✦ Atlas Vivo» y Tarjeta Explorar Compacta
- **Mar con brillos solares (`SpainMapView.java`):** añadidos destellos en estrella de 4 puntas (*sparkles*) y banda diagonal de reflejo solar deslizándose suavemente sobre el océano (con restauración estricta de shader y opacidad).
- **Cabecera con identidad (`activity_main.xml`, `MainActivity.java`):** título **`✦ Atlas Vivo`** con degradado luminoso blanco-cian y sombra suave, más tarjeta `MODO EXPLORAR` compactada verticalmente.


## Hito v0.9.24 (build 42 · 2026-12-05) — Nueva Marca «GeoQuest» + Mapa a Pantalla Completa 100 % y Panel Flotante Liquid Glass
- **Identidad oficial (`AndroidManifest.xml`, `activity_main.xml`):** renombrada la app a **`GeoQuest`** (`✦ GeoQuest` con degradado luminoso en cabecera).
- **Inmersión total en un solo mundo (`activity_main.xml`, `bg_panel_floating_glass.xml`, `SpainMapView.java`, `MainActivity.java`):**
  - El mapa ocupa el **100 % de la pantalla** de borde a borde (océano vivo con olas y brillos por detrás de toda la interfaz).
  - El panel derecho pasa a ser una **tarjeta flotante *Liquid Glass* translúcida** (`wrap_content`, esquinas `22 dp`, borde cian cristalino) superpuesta sobre el Mediterráneo, eliminando el corte vertical seco y el espacio vacío inferior en tablets.
  - Añadido `setRightInsetPx(...)` en `SpainMapView` para centrar España automáticamente en la zona libre a la izquierda del panel flotante.


## Hito v0.9.25 (build 43 · 2026-12-05) — Encuadre Final Ceñido y Panel Flotante Compacto en Móvil
- **Recorte vertical final (`spain_ccaa.json`, `spain_provinces.json`, `spain_mountains.json`, `SpainMapView.java`, `MainActivity.java`):** Canarias y Teide elevados otros `12 px` (`y: 564..678`) y encuadre vertical ceñido a `y: 18..680` (`cropH = 662`), eliminando el último sobrante de África por abajo.
- **Móvil sin recorte en `▶ JUGAR` (`activity_main.xml`):** compactados los márgenes internos del panel flotante (`5 dp`) y la altura de Tema (`36 dp`) y Jugar (`40 dp`) para que **`▶ JUGAR`** se vea completo a la primera vista en móviles horizontales (`360 dp`).


## Hito v0.9.26 (build 44 · 2026-12-05) — Calibración de Etiquetas en Provincias (Canarias y País Vasco)
- **Cero solapes (`spain_provinces.json`, `SpainMapView.java`):** separadas en altura `Santa Cruz de Tenerife` (abajo-izquierda) y `Las Palmas` (arriba-derecha), y espaciadas `Vizcaya`, `Guipúzcoa` y `Álava` con tamaño compacto (`10.5`).


## Hito v0.9.27 (build 45 · 2026-12-05) — Ajuste Fino de Vizcaya y Topónimo «OCÉANO ATLÁNTICO»
- **Precisión cartográfica (`spain_provinces.json`, `SpainMapView.java`):** bajada `Vizcaya` a `ly = 72.0` (punto de capital en tierra firme) y desplazado `OCÉANO ATLÁNTICO` a `x = 42, y = 486/502` (`12sp`) para flotar 100 % en el mar sin rozar Portugal ni Canarias.


## Hito v0.9.28 (build 46 · 2026-12-05) — Ríos Orgánicos Catmull-Rom y Cordilleras como Macizos 3D Hillshade
- **Motor físico profesional (`SpainMapView.java`):**
  - Precalculada interpolación spline **Catmull-Rom** (`buildSmoothCurve`, 6 sub-segmentos por tramo, cero GC en `onDraw`) para eliminar cualquier esquina recta en los 32 ríos, con grosor progresivo continuo de nacimiento a desembocadura.
  - Sustituidas las líneas de cordilleras por **polígonos orgánicos de macizo 3D (*hillshade*)** con ladera noroeste iluminada (`#D8B088`), ladera sureste en sombra (`#8C5228`), extremos afinados en punta orgánica, cresta fina de sierra y cuencas orgánicas verdes para las depresiones.


## Hito v0.9.29 (build 47 · 2026-12-05) — Fusión Pedagógica de Cordilleras y Centrado de «PORTUGAL»
- **Relieve sin duplicados (`spain_mountains.json`):** eliminados los macizos superpuestos `picos_europa` y `sierra_nevada` e integrados en sus cordilleras oficiales: **`Cordillera Cantábrica (Picos de Europa)`** y **`Cordillera Penibética (Sierra Nevada)`** (16 unidades limpias).
- **Etiqueta de Portugal (`spain_neighbors.json`):** desplazada `14 px` hacia la izquierda para que se lea **`PORTUGAL`** completa sin que Extremadura tape la `L`.


## Hito v0.9.30 (build 48 · 2026-12-05) — Península Viva: Ríos Fluyendo, Nieve en Cumbres y Pulso Luminoso
- **Animaciones orgánicas en equilibrio (`SpainMapView.java`):**
  - **Ríos fluyendo:** destellos animados de corriente (`DashPathEffect` con fase negativa) viajando suavemente desde el nacimiento hasta la desembocadura en dirección real al mar.
  - **Cordilleras nevando:** 4 micro-copos delicados cayendo y desvaneciéndose alrededor de cada cumbre de alta montaña (`> 2.000 m`), sin tapar etiquetas.
  - **CCAA y Provincias:** pulso luminoso sutil en el contorno de la región seleccionada o acertada, manteniendo intactas las fronteras.


## Hito v0.9.31 (build 49 · 2026-12-05) — Latido Vivo en Capitales y Brisa de Luz Solar en CCAA/Provincias
- **Vida constante desde el arranque (`SpainMapView.java`):** añadido halo pulsante desfasado en cada punto de capital (`capitalDotPaint`) y una banda diagonal suave de luz solar recorriendo las Comunidades y Provincias sin mover fronteras.


## Hito v0.9.32 (build 50 · 2026-12-05) — Marca «✦ LodeGeoQuest» Animada en Tiempo Real y Tarjeta Explorar Fina
- **Identidad viva (`AndroidManifest.xml`, `activity_main.xml`, `MainActivity.java`):**
  - Renombrada la app a **`LodeGeoQuest`** con degradado multicolor luminoso animado en tiempo real (`ValueAnimator` sobre `Matrix` del `LinearGradient`).
  - Estrella **`✦`** independiente (`tv_app_star`) respirando (`0.90 ↔ 1.18`) con transición sincronizada de amarillo suave (`#FEF9C3`) a dorado intenso (`#F59E0B`).
- **Tarjeta Explorar estilizada (`activity_main.xml`):** reducidos padding (`4 dp`) y tipografías (`9sp / 13sp / 10sp` en 1 línea) para dejar aire extra al botón **`▶ JUGAR`** y al **Ranking**.


## Hito v0.9.33 (build 51 · 2026-12-05) — Reordenación Ergonómica del Panel Flotante
- **Flujo natural (`activity_main.xml`):** subida la tarjeta `MODO EXPLORAR` / Pregunta justo debajo del Perfil (`Usuario`), dejando el selector de **Tema** (+ filtros) inmediatamente encima de **`▶ JUGAR`** y el **Ranking** al pie.


## Hito v0.9.34 (build 52 · 2026-12-05) — Cabecera Sincronizada Elegante y Tarjeta Explorar Limpia
- **Armonía visual (`activity_main.xml`, `MainActivity.java`):** ocultado `tv_prompt_sub` para dejar la tarjeta `MODO EXPLORAR` ultra-limpia y sincronizados la estrella `✦` y **`LodeGeoQuest`** en el mismo latido suave amarillo pastel (`#FEF9C3`) ↔ dorado (`#F59E0B`).


## Hito v0.9.35 (build 53 · 2026-12-05) — Fix Anti-Temblor en Título «LodeGeoQuest»
- **Renderizado sedoso (`MainActivity.java`):** retirada la escala de `tv_app_title` (evitando *hinting* subpíxel en cada fotograma) para dejar el latido de escala exclusivamente en la estrella `✦` mientras `LodeGeoQuest` respira en color sincronizado sin vibración.


## Hito v0.9.36 (build 54 · 2026-12-05) — Experiencia Sonora Limpia (Voz TTS Opcional y Natural)
- **Audio sin ruido robótico (`MainActivity.java`):** desactivada la voz TTS por defecto (`voice_enabled_v2 = false`) para priorizar los efectos musicales alegres de marimba (`SoundPool`), ajustado `pitch = 1.00f` y `rate = 1.02f` para quien la active voluntariamente en `⚙️ Ajustes`, y eliminadas las locuciones intrusivas al guardar perfil o resetear ranking.


## Hito v0.9.37 (build 55 · 2026-12-05) — Voz Femenina Cálida y Natural 100 % Offline (10 Clips Neuronales)
- **Audio de estudio sin TTS robótico (`res/raw/voice_*.mp3`, `SoundEffects.java`, `MainActivity.java`):** generados 10 clips neuronales en español de España (`es-ES-ElviraNeural`, ~240 KB en total, 100 % offline y 0 permisos) para rachas, pistas direccionales (*norte, sur, este, oeste*) y finales de partida, reproducidos con `MediaPlayer` limpio y activados por defecto (`voice_enabled_v3 = true`).


## Hito v0.9.38 (build 56 · 2026-12-05) — Repertorio Emotivo Completo de Voz Femenina (16 Clips con Prosodia)
- **Expresividad y variedad (`res/raw/voice_*.mp3`, `MainActivity.java`):** ampliados a 16 clips neuronales (`es-ES-ElviraNeural`) con prosodia ajustada por emoción (7 frases alegres de racha con selector aleatorio sin repeticiones, 4 pistas direccionales con empatía cariñosa, aviso de suspense al quedar 2 vidas, repaso conjunto y 3 finales emotivos).


## Hito v0.9.39 (build 57 · 2026-12-05) — Modo Capitales Simbiótico en Comunidades y Provincias
- **Conmutador de 1 toque (`activity_main.xml`, `MainActivity.java`):** añadida la pastilla `btn_ask_mode` (`Preguntar: Territorios ⇄` / `Preguntar: Capitales ⇄`) visible únicamente en **Comunidades** y **Provincias**, permitiendo practicar tanto territorios como capitales oficiales sobre los mismos mapas calibrados sin añadir ruido al selector de Temas.


## Hito v0.9.40 (build 58 · 2026-12-05) — Fix Visibilidad del Comodín (-50 %) y Pista en Modo Jugar
- **Corrección (`MainActivity.java`):** restaurada la visibilidad de `tvPromptSub` en color dorado (`#FACC15`) al pulsar **Comodín (-50 %)** o **Pista**, ocultándolo automáticamente al pasar a la siguiente pregunta o al regresar a Explorar.


## Hito v0.9.41 (build 59 · 2026-12-05) — Comodín Visual en Mapa y Pista Pedagógica en 2 Fases
- **Comodín visual real (`MainActivity.java`):** en Provincias (Toda España), pulsar **Comodín (-50 %)** ilumina únicamente la Comunidad Autónoma correspondiente (atenuando el resto en gris durante esa pregunta) y muestra su nombre en dorado.
- **Pista pedagógica inteligente (2 toques):** el 1.er toque ofrece una pista real sin revelar el lugar exacto (capital, zona de España, vertiente o pico más alto); el 2.º toque (`Ver mapa (-50 %)`) lanza el brillo dorado en el mapa ponderando el acierto a `0,5` puntos.


## Hito v0.9.42 (build 60 · 2026-12-05) — Comodín 50 % Universal en Todos los Juegos
- **Mecánica unificada (`SpainMapView.java`, `MainActivity.java`):** añadido `eliminatedIds` en `SpainMapView` para apagar en gris el 50 % de las opciones incorrectas al pulsar **`Comodín 50%`** en **Comunidades**, **Provincias**, **Ríos** y **Cordilleras** (en Provincias a nivel nacional ilumina únicamente su Comunidad Autónoma), ponderando el acierto a `0,5` puntos sin revelar jamás la respuesta exacta.


## Hito v0.9.43 (build 61 · 2026-12-05) — Panel Propio Liquid Glass de Reglas, Puntuaciones y Privacidad
- **Cero diálogos genéricos (`activity_main.xml`, `MainActivity.java`):** sustituido el `AlertDialog` de «Acerca de» por `info_overlay` (tarjeta cristal nocturna animada con scroll) detallando las **Reglas y Puntuaciones** (`+1,0`, Comodín 50 % `+0,5`, vidas, calificaciones y Ranking familiar) junto con la **Privacidad y atribución Natural Earth**.


## Hito v0.9.44 (build 62 · 2026-12-05) — Reglas Separadas en Ajustes y Auto-Prompt Opcional al Pulsar «JUGAR»
- **Separación limpia (`activity_main.xml`, `MainActivity.java`):** divididos en `⚙️ Ajustes` los botones **`🎮 Reglas y Puntuaciones`** (`rules_overlay`) y **`Acerca de y Privacidad`** (`info_overlay`).
- **Auto-prompt inteligente al jugar:** al pulsar **`▶ JUGAR`** aparece `rules_overlay` con la casilla **`No volver a mostrar al pulsar Jugar`** (`hide_rules_prompt` en `SharedPreferences`) y el botón verde **`¡Entendido, a jugar!`**.


## Hito v0.9.45 (build 63 · 2026-12-05) — 5.º Tema: Costas, Cabos y Golfos de España (16 Accidentes de Primaria)
- **Cartografía costera (`assets/spain_coasts.json`, `ic_coast_anchor.xml`, `SpainMapData.java`):** incorporados los 16 accidentes costeros oficiales de 5.º–6.º de Primaria (10 Cabos en dorado `#F59E0B` + 6 Golfos/Estrechos/Deltas en aguamarina `#06B6D4`).
- **Integración completa (`SpainMapView.java`, `activity_main.xml`, `MainActivity.java`):** marcadores costeros con pulso luminoso y radio táctil amplio (`28`), botón **`Costas, Cabos y Golfos`** en `topic_overlay`, niveles Básico (`8`) / Normal (`12`) / Experto (`16`), **Comodín 50 %** y 5.ª categoría propia en el **Ranking familiar**.



## Hito v0.9.56 (build 74 · 2026-12-06) — Renombrado «Cabos y Golfos» y «Mi Comunidad · Próximamente»
- **Menú y Ranking (`activity_main.xml`, `MainActivity.java`):** unificado el 5.º tema bajo el nombre preciso **`Cabos y Golfos`** en menú (`Cabos y Golfos · 16 accidentes`), selector principal, niveles (`Básico (8)`, `Normal (12)`, `Experto (16)`) y Ranking.
- **Pausa limpia de «Mi Comunidad» (`activity_main.xml`, `MainActivity.java`):** mostrado en el menú de temas como **`⭐ Mi Comunidad · Próximamente`** atenuado (`alpha 0.60`) con aviso informativo al tocar, y ocultado temporalmente el selector de comunidad en el panel de Perfil (`btn_profile_community`).


## Hito v0.9.57 (build 75 · 2026-12-06) — Formas Cartográficas Orientadas en Cabos y Golfos
- **Renderizado cartográfico (`ui/SpainMapView.java` → `drawCoastFeatureShape`):** sustituidos los círculos simples por 4 formas geométricas fieles orientadas hacia su costa real (cero GC en `onDraw` con `coastShapePath`):
  - **Cabos (10):** punta/saliente afilado apuntando hacia su mar real (Cantábrico, Atlántico, Mediterráneo o Estrecho).
  - **Golfos y Bahía (4):** arco cóncavo / media luna abrazando el entrante de mar.
  - **Estrecho de Gibraltar (1):** paso/canal estrecho `)(` con línea central de corriente.
  - **Delta del Ebro (1):** abanico triangular `Δ` con 3 ramales de agua hacia el Mediterráneo.


## Hito v0.9.58 (build 76 · 2026-12-07) — Banda Sonora Propia en Modo Jugar (Flow Music + Ducking + Ajustes)
- **Audio optimizado 100 % offline (`res/raw/bgm_play.ogg`, `627 KB`, `56 s`):** banda sonora instrumental generada con **Flow Music** (plan de pago activo de Lendo, licencia comercial) optimizada en local con `ffmpeg` a bucle OGG Vorbis sin cortes (*crossfade* 2 s, normalizada `-18 LUFS`, `96 kbps`).
- **Reproducción exclusiva en Modo Jugar y *ducking* (`audio/SoundEffects.java`, `MainActivity.java`):** la música suena únicamente durante **Modo Jugar** (`20 %`), baja automáticamente al `6 %` mientras habla la voz guía femenina (*ducking*), se detiene al volver a **Explorar** o al terminar la partida y se pausa/reanuda con el ciclo de vida (`onPause` / `onResume`).
- **Control independiente (`activity_main.xml`, `MainActivity.java`):** añadido el conmutador **`Música al jugar: Activada / Desactivada`** (`music_enabled_v1`) en `⚙️ Ajustes`, separado de **Sonidos** y **Voz guía**.


## Hito v0.9.59 (build 77 · 2026-12-07) — Cronómetro Discreto en Modo Jugar y Desempate por Tiempo en el Ranking
- **Cronómetro sin presión (`activity_main.xml`, `MainActivity.java`):** añadido `⏱ 0:00` en gris suave junto al marcador de Modo Jugar (sin altura extra en móviles horizontales), basado en `SystemClock.elapsedRealtime()` con pausa automática en segundo plano (`onPause` / `onResume`).
- **Desempate en Ranking familiar (`ExplorerProfile`, `loadProfiles`, `saveProfiles`, `refreshRankingCard`):** cada perfil guarda `bestTimes` ligado a su mejor nota por categoría (`t0..t5`, compatible con perfiles previos). El podio ordena por mayor nota primero y menor tiempo en caso de empate (`10,0 · ⏱ 0:48`), actualizando récord también al igualar la mejor nota en menos tiempo y mostrando el tiempo en el banner final.


## Hito v0.9.60 (build 78 · 2026-12-07) — Cuenta Atrás «3, 2, 1, ¡YA!» con Pitidos, Reloj en Rojo y Tiempo Resaltado
- **Cuenta atrás arcade sincronizada (`countdown_overlay`, `SoundEffects.java`, `MainActivity.java`):** al pulsar **JUGAR** (o **Reintentar**), animación centrada `3 · 2 · 1 · ¡YA!` con pitidos (`SoundPool`) y precarga anticipada de `bgm_play.ogg` (`preparePlayMusic()`), haciendo que la música y el cronómetro arranquen clavados en **`¡YA!`** sin retardo inicial.
- **Reloj rojo y tiempo resaltado (`activity_main.xml`, `MainActivity.java`):** cronómetro `⏱ 0:00` en rojo vivo (`#EF4444`, `12.5sp`) en el HUD de partida y pastilla dorada destacada (`tv_result_time` · `⏱ Tiempo: 0:48`) bajo la nota en el banner final.
- **Reglas actualizadas (`rules_overlay`):** incorporado el criterio oficial de desempate por velocidad en el Ranking (*en caso de igualdad de notas, el más rápido queda por encima*).


## Hito v0.9.61 (build 79 · 2026-12-07) — Blindaje Móvil del Banner Final (Nota + Tiempo en Fila + ScrollView)
- **Cero recortes en móviles horizontales (`activity_main.xml` → `card_result_banner`):** colocadas **`Nota`** y la pastilla dorada **`⏱ Tiempo`** lado a lado en la misma fila horizontal, compactados paddings y alturas verticales y envuelto el contenido en un `ScrollView` de respaldo para garantizar que los botones **Reintentar** y **Explorar** se muestren siempre completos aunque aparezcan «¡NUEVO RÉCORD!» y «Repasar solo mis fallos».


## Hito v0.9.62 (build 80 · 2026-12-07) — Rankings Separados por Modalidad/Dificultad y Provincias Toda España en Juego
- **Rankings independientes por factor (`MainActivity.java`):** sustituidas las 6 tablas planas por 13 claves de ranking en `ExplorerProfile` (`subGrades` / `subTimes`):
  - **Comunidades** y **Provincias:** separados **`Territorios`** y **`Capitales`** (`0_ter`, `0_cap`, `1_ter`, `1_cap`).
  - **Ríos**, **Cordilleras** y **Cabos y Golfos:** separados **`Básico`**, **`Normal`** y **`Experto`** (`2_0..2_2`, `3_0..3_2`, `4_0..4_2`), con migración automática de récords previos a su modalidad base y refresco inmediato del título de `card_ranking` al cambiar de modo o nivel.
- **Provincias en Modo Jugar siempre Toda España (`MainActivity.java` → `setMode`):** mantenido el filtro por Comunidad Autónoma exclusivamente para **Modo Explorar** (estudio con auto-zoom); al pulsar **▶ JUGAR** en Provincias, se restablece automáticamente **`Toda España (50)`** para evitar partidas triviales de 2 provincias y fomentar el uso del **Comodín 50 %**.


## Hito v0.9.63 (build 81 · 2026-12-07) — Blindaje Provincias Toda España y Comodín 50 % por Comunidades
- **Reset incondicional al jugar Provincias (`MainActivity.java` → `setMode`):** al iniciar partida en `categoryMode == 1`, se restablece siempre `selectedCcaaFilter = null`, `activeRegions = allRegions` (50 provincias), `mapView.setActiveCcaaFilter(null)`, `mapView.resetZoom()` y se oculta `btnResetZoom`.
- **Comodín 50 % por CCAA en Provincias (`MainActivity.java` → `btnHint`):** sustituido el descarte antiguo (que dejaba solo 1 Comunidad y regalaba las uniprovinciales) por el descarte de la **mitad de las Comunidades Autónomas** completas distintas a la de la provincia objetivo (`mapView.setEliminatedIds`).


## Hito v0.9.64 (build 82 · 2026-12-07) — Lindes Luminosos de CCAA y Acertados Bloqueados en Blanco y Negro
- **Lindes de CCAA con respiración luminosa (`SpainMapView.java` → `setCcaaOutlines`, `onDraw`):** cargadas las siluetas de `SpainMapData.loadAutonomousCommunities(this)` para dibujar las fronteras exteriores de cada Comunidad Autónoma con halo celeste suave y línea fina clara en **Provincias**, **Ríos**, **Cordilleras** y **Cabos y Golfos**.
- **Acertados bloqueados y en blanco y negro (`MainActivity.java` → `onRegionTapped`, `SpainMapView.java` → `isSolved` / `onDraw`):** en Modo Jugar se ignoran los toques sobre elementos ya acertados (evitando fallos accidentales) y todos los acertados pasan a escala de grises limpia (`#94A3B8` / `#CBD5E1`) para dejar a todo color únicamente lo pendiente.


## Hito v0.9.65 (build 83 · 2026-12-07) — Respiración Luminosa Reforzada en Lindes de CCAA
- **Mayor contraste y visibilidad en móvil (`SpainMapView.java` → `onDraw`):** subido el halo exterior de los lindes autonómicos a grosor `6.0 → 9.5` (`alfa 35 → 155`, celeste `#7DD3FC`) y la línea central a grosor `2.4` (`alfa 140 → 255`, blanco puro) con pulso más vivo (`seaPhase * 2.2f`) en Provincias, Ríos, Cordilleras y Cabos y Golfos.


## Hito v0.9.66 (build 84 · 2026-12-07) — Lindes CCAA con Ciclo Blanco→Amarillo→Naranja→Rojo y Fix Canarias
- **Cero doble contorno en Canarias (`SpainMapView.java` → `setCcaaOutlines`):** excluida `canarias` de `ccaaOutlinePaths` para evitar el desfase visual sobre Fuerteventura y Lanzarote en modo Provincias.
- **Transición limpia de color sin respiración (`SpainMapView.java` → `onDraw` + `lerpColor`):** línea nítida de grosor fijo `2.2` que reposa en **blanco puro** (`55 %` del ciclo) y luego transiciona suavemente **`blanco → amarillo (#FACC15) → naranja (#F97316) → rojo (#EF4444) → naranja → amarillo → blanco`**.


## Hito v0.9.67 (build 85 · 2026-12-07) — Respiración Continua y Sedosa de Color en Todos los Mapas Nacionales
- **Onda sinusoidal lenta y paleta cálida (`SpainMapView.java` → `onDraw`):** sustituido el ciclo lineal por una onda continua `0.5 - 0.5 * cos(seaPhase * 0.55)` que transiciona lentamente entre **`blanco (#FFFFFF) → amarillo suave (#FDE047) → naranja cálido (#FB923C) → coral/naranja intenso (#EA580C)`** sin llegar a rojo chillón, activa ahora en **Comunidades Autónomas**, **Provincias**, **Ríos**, **Cordilleras** y **Cabos y Golfos**.


## Hito v0.9.68 (build 86 · 2026-12-07) — 6.º Tema: Picos de España (12 Cumbres) y Nuevo Menú en 3 Filas Simétricas
- **Cartografía de cumbres (`assets/spain_peaks.json`, `SpainMapData.java` → `loadPeaks`):** incorporados los **12 picos oficiales de Primaria** (*Teide, Mulhacén, Aneto, Torre Cerredo, Almanzor, Moncayo, Peñalara, Teleno, Puig Major, Veleta, Monte Perdido y Naranjo de Bulnes*) con altitud y cordillera.
- **Iconografía de montaña nevada (`SpainMapView.java` → `drawCoastFeatureShape`):** marcadores triangulares con casquete blanco de nieve, pulso luminoso y paso a blanco y negro al acertar.
- **Niveles, Ranking y Menú (`activity_main.xml`, `MainActivity.java`):** 3 niveles (**Básico 6**, **Normal 9**, **Experto 12**) con ranking independiente (`6_0..6_2`) y desplegable `topic_overlay` reorganizado en 3 filas limpias de 2 columnas (`Comunidades | Provincias`, `Cordilleras | Picos`, `Ríos | Cabos y Golfos`).


## Hito v0.9.69 (build 87 · 2026-12-07) — Fix Coordenada Exacta del Teide sobre Tenerife
- **Precisión cartográfica (`assets/spain_peaks.json`):** reubicado el **Teide** en el centroide matemático real de la isla de Tenerife (`98.4, 625.3`, etiqueta `98.4, 611.0`), sacándolo del mar.


## Hito v0.9.70 (build 88 · 2026-12-07) — 7.º Tema: Islas de España (11 Islas) y Equivalencias Escolares (Primaria y ESO)
- **Cartografía insular exacta (`assets/spain_islands.json`, `SpainMapData.java` → `loadIslands`, `SpainMapView.java`):** incorporadas las **11 islas oficiales de España** (*Mallorca, Menorca, Ibiza, Formentera* en Baleares y *Tenerife, Gran Canaria, Lanzarote, Fuerteventura, La Palma, La Gomera, El Hierro* en Canarias) ubicadas en sus centroides matemáticos reales con marcador circular luminoso.
- **Equivalencias escolares LOMLOE (`MainActivity.java`, `activity_main.xml`):** añadida la correspondencia oficial en el selector de niveles de todos los temas (**Básico · 3.º–4.º Primaria**, **Normal · 5.º–6.º Primaria**, **Experto · 1.º–3.º ESO**), ranking propio para Islas (`7_0..7_2`), botón **`Islas (11)`** en el menú de temas y etiqueta base actualizada a **`Primaria y ESO`**.


## Hito v0.9.71 (build 89 · 2026-12-07) — Picos Ampliados a 16 Cumbres, Fix Texto Cordilleras y Nombre Oficial LodeGeoQuest
- **Picos completos para Primaria, ESO y adultos (`assets/spain_peaks.json`, `MainActivity.java`, `activity_main.xml`):** añadidos 4 picos clave por región (**Cabeza de Manzaneda** en Galicia, **Aitxuri** en Montes Vascos, **Peñagolosa** en Sistema Ibérico/Castellón y **Roque de los Muchachos** en La Palma), subiendo a **16 cumbres** (**Básico 6**, **Normal 10**, **Experto 16**).
- **Consistencia de textos y nombre de entrega:** corregido el botón de **Cordilleras** de `18` a **`16 relieves`** y estandarizado el nombre de entrega del APK a **`LodeGeoQuest_vX.Y.Z.apk`**.


## Hito v0.9.72 (build 90 · 2026-12-07) — Modo Examen Final (Reto Mixto de Todos los Temas)
- **Reto Mixto completo (`activity_main.xml` → `btn_pick_exam`, `MainActivity.java` → `buildExamPool`, `applyExamMapLayer`):** añadido el botón **`🎓 Examen Final · Reto Mixto`** (`categoryMode = 8`) con 3 niveles escolares (**Básico · 3.º–4.º Primaria (10 preg.)**, **Normal · 5.º–6.º Primaria (15 preg.)**, **Experto · 1.º–3.º ESO (20 preg.)**).
- **Cambio dinámico de mapa y Comodín 50 %:** mezcla preguntas aleatorias de los 7 temas (*Comunidades, Provincias, Ríos, Cordilleras, Cabos y Golfos, Picos e Islas*), alterna automáticamente la capa del mapa en cada pregunta, adapta el **Comodín 50 %** al tema activo y guarda su propio podio (`8_0..8_2`) en el Ranking familiar.


## Hito v0.9.73 (build 91 · 2026-12-07) — Blindaje Móvil Horizontal del Menú de Temas (ScrollView + Compactación)
- **Cero recortes en horizontal (`activity_main.xml` → `topic_overlay_card`):** compactadas las 4 filas de temas a `44dp` y envuelto el panel en un `ScrollView` de respaldo para garantizar que **`🎓 Examen Final · Reto Mixto`** y **`Cerrar`** se muestren completos en cualquier smartphone horizontal.


## Hito v0.9.74 (build 92 · 2026-12-07) — Espectáculo Visual en Picos y Cabos/Golfos
- **Picos de España con relieve real (`SpainMapView.java`, `MainActivity.java`):** incorporadas las cordilleras 3D atenuadas de fondo detrás de los picos, sombra proyectada en la base, doble ladera (iluminada + sombra 3D), casquete de nieve brillante y **destello dorado animado** en la cima para los «tresmiles» (*Teide, Mulhacén, Aneto, Veleta y Monte Perdido*).
- **Cabos y Golfos con vida marina (`SpainMapView.java` → `drawCoastFeatureShape`):** añadido **haz de luz de faro** oscilante hacia el mar en todos los cabos y **ondas concéntricas de agua animadas** entrando en los golfos y bahías.


## Hito v0.9.75 (build 93 · 2026-12-07) — 8.º Tema: Parques Nacionales de España (16 Parques Oficiales)
- **Cartografía natural (`assets/spain_parks.json`, `SpainMapData.java` → `loadParks`, `SpainMapView.java`):** incorporados los **16 Parques Nacionales oficiales de España** (*Picos de Europa, Doñana, Teide, Ordesa y Monte Perdido, Sierra Nevada, Timanfaya, Garajonay, Caldera de Taburiente, Sierra de Guadarrama, Tablas de Daimiel, Monfragüe, Cabañeros, Aigüestortes, Islas Atlánticas, Archipiélago de Cabrera y Sierra de las Nieves*) con icono de pino verde 3D y halo esmeralda.
- **Menú simétrico, niveles y Examen Final (`activity_main.xml`, `MainActivity.java`):** 4 filas simétricas 100 % activas (`Parques Nac. 16` junto a `Islas 11`), 3 niveles escolares (**Básico 6**, **Normal 10**, **Experto 16**), ranking propio (`9_0..9_2`) e integración directa en el **Examen Final (Reto Mixto)** de los 8 temas.


## Hito v0.9.76 (build 94 · 2026-12-07) — Reto Mixto Nacional + Hoja de Ruta «Mi Comunidad» y «Mi Mundo» (Próximamente)
- **Menú estructurado por escalas (`activity_main.xml`, `MainActivity.java`):** renombrado el botón morado a **`🎓 Examen Final · Reto Mixto Nacional`** y colocados justo debajo en fila de 2 columnas atenuadas (`alpha 0.62`) **`⭐ Mi Comunidad · Próximamente`** y **`🌍 Mi Mundo · Próximamente`** con avisos informativos.
- **📌 Hoja de Ruta Estratégica Guardada (Visión de Lendo para futuras grandes expansiones de LodeGeoQuest):**
  1. **`⭐ Mi Comunidad` (Mundo Local):** al entrar, el usuario elige su Comunidad Autónoma y **toda la app cambia a esa Comunidad** con sus propios menús completos dedicados (ríos locales, relieve/montes, cabos/costas, comarcas/concejos/ciudades, espacios naturales y su propio reto mixto autonómico).
  2. **`🌍 Mi Mundo` (Mundo Internacional del currículo español):** al entrar, el usuario elige Europa o los países/continentes que se estudian en la enseñanza obligatoria en España (Primaria y ESO), con sus propios menús completos de países, capitales, ríos, cordilleras, mares y retos mixtos.


## Hito v0.9.77 (build 95 · 2026-12-07) — Pack Visual «Atlas Vivo» en Parques, Islas, Cabos y Menú
- **Parques Nacionales (`SpainMapView.java`, `MainActivity.java`):** incorporados relieve 3D atenuado + grandes ríos de fondo y halo de bosque verde suave alrededor de cada pino.
- **Islas de España (`SpainMapView.java`):** añadidos dobles anillos de oleaje animado alrededor de cada isla y rótulos marinos **`ISLAS BALEARES`** e **`ISLAS CANARIAS`**.
- **Cabos y Golfos + Menú (`SpainMapView.java`, `activity_main.xml`):** añadido relieve suave de fondo en la Península, haz de faro más largo y luminoso en cabos, y bordes de color temático (`1.2dp`) en los 8 botones de temas del desplegable.


## Hito v0.9.78 (build 96 · 2026-12-07) — Fichas Educativas «📖 Saber más» (100 % Offline) en Modo Explorar
- **Botón y tarjeta Liquid Glass (`activity_main.xml`, `MainActivity.java` → `showFactDialog`):** añadido el botón compacto **`📖 Saber más`** (`btn_know_more`) visible únicamente en **Modo Explorar** al tocar cualquier elemento, que despliega `fact_overlay` con resumen clave de examen + pastilla dorada **`💡 ¿Sabías que...?`**.
- **Base de conocimiento offline (`assets/spain_facts.json`):** fichas dedicadas para las grandes CCAA, picos, ríos principales, parques nacionales, islas y accidentes costeros, más respaldo inteligente automático para los ~160 elementos del mapa.


## Hito v0.9.79 (build 97 · 2026-12-07) — Bloque «🏛️ Historia» en las Fichas «📖 Saber más»
- **Geografía + Historia juntas (`assets/spain_facts.json`, `activity_main.xml` → `tv_fact_history`, `MainActivity.java`):** incorporada una pastilla azul **`🏛️ Historia`** en cada ficha emergente con hitos históricos clave (Reino de Asturias 718, Al-Ándalus, Corona de Aragón, capitalidad de Madrid 1561, Iberus/Ebro, Columnas de Hércules, Ley de Parques Nacionales de 1916, división provincial de 1833…) más respaldo automático para el resto de elementos.


## Hito v0.9.80 (build 98 · 2026-12-07) — Botón «🔊 Escuchar» en Fichas y 54 Fichas Históricas/Geográficas Únicas
- **Lectura en voz alta (`activity_main.xml` → `btn_fact_speak`, `MainActivity.java`):** añadido botón **`🔊 Escuchar`** junto a **`¡Entendido!`** en `fact_overlay` para narrar con `TextToSpeech` en español la Geografía, la Historia y la curiosidad (deteniéndose automáticamente al cerrar).
- **Ampliación de conocimiento (`assets/spain_facts.json`):** ampliado a **54 fichas personalizadas** cubriendo las **19 Comunidades y Ciudades Autónomas**, picos emblemáticos, islas principales, grandes ríos y parques nacionales.


## Hito v0.9.81 (build 99 · 2026-12-07) — 54 Audios Neuronales Offline (Ximena) en «📖 Saber más»
- **Voz natural de estudio (`assets/facts_audio/*.ogg`, `MainActivity.java` → `playFactAudio`, `stopFactAudio`):** sustituidos los avisos robóticos de `TextToSpeech` en **`🔊 Escuchar`** por 54 narraciones neuronales OGG Vorbis (`es-ES-XimenaNeural`, 100 % offline) reproducidas con `MediaPlayer` y parada automática al cerrar, ocultando el botón donde no haya audio grabado.


## Hito v0.9.82 (build 100 · 2026-12-07) — Unificación Total de Voz Neuronal Ximena en Modo Jugar
- **16 clips de juego regenerados (`res/raw/voice_*.mp3`):** sustituidos todos los avisos de dirección, rachas, vidas bajas, repaso y victoria por la voz neuronal oficial de **Ximena** (`es-ES-XimenaNeural`), unificando al 100 % la identidad sonora de **LodeGeoQuest** entre Modo Jugar y las fichas **`📖 Saber más`**.


## Hito v0.9.83 (build 101 · 2026-12-07) — Fix Crítico Examen Final (Comodín 50 % + Anti-Colisión de IDs)
- **Corrección de capa en Examen Final (`MainActivity.java` → `btnHint.setOnClickListener`):** eliminada la llamada errónea a `buildExamPool(qCount)` al pulsar el botón **Comodín 50 %**, que vaciaba `examItemCats` a mitad de partida y hacía que las preguntas siguientes (p. ej. una provincia como *Málaga*) cayeran al tema por defecto `0` (**Comunidad Autónoma**) con la capa de mapa equivocada.
- **Blindaje anti-colisión (`MainActivity.java` → `examItemCats`):** migrado `examItemCats` de `HashMap<String, Integer>` a `IdentityHashMap<RegionItem, Integer>` para evitar cualquier cruce de categorías si dos temas distintos comparten el mismo `id` en un mismo examen.



## Hito v0.9.84 (build 102 · 2026-12-08) — Refactorización Limpia, Fix Fuga de Audio y 100 % Fichas + Audios Ximena en España
- **Desacoplamiento de `MainActivity.java`:** extraídos `FactsManager.java` (gestor de fichas «📖 Saber más» y ciclo de vida de `MediaPlayer`) y `ProfileStore.java` (perfiles familiares y récords offline), reduciendo `MainActivity.java` en ~200 líneas.
- **Fix fuga de audio en segundo plano (`MainActivity.java` → `onPause` / `onDestroy`):** añadido `factsManager.stopAudio()` para detener y liberar la narración automáticamente al bloquear el móvil o cambiar de app.
- **Cobertura 100 % en España (`assets/spain_facts.json` + `assets/facts_audio/*.ogg`):** añadidas las **111 fichas nuevas** de Geografía, Historia y Curiosidades y generadas sus **111 narraciones neuronales con Ximena (`es-ES-XimenaNeural`)** en OGG Vorbis mono ligero, alcanzando **165 claves únicas / 176 de 176 elementos (100 %)** cubiertos en los 8 temas nacionales.


## Hito v0.9.85 (build 103 · 2026-12-08) — Fix Cruces de ID en «📖 Saber más» (Río Aragón, Montes de León y Montes de Toledo)
- **Resolución por tema (`FactsManager.java`):** comprobación prioritaria de clave con prefijo (`river_<id>` en Ríos, `mtn_<id>` en Cordilleras) antes del respaldo por `item.id`.
- **3 fichas y 3 audios neuronales de Ximena añadidos (`spain_facts.json` + `facts_audio/`):** `river_aragon`, `mtn_leon` y `mtn_toledo` (`168` claves únicas, cero cruces entre temas).


## Hito v0.9.86 (build 104 · 2026-12-08) — Motor de Dimensiones (Fase 1): Bandera Dinámica, Selector de 19 CCAA (Asturias Activa) y Selector Mi Mundo (Próximamente)
- **Modelo de dimensiones y banderas vectoriales (`GeoDimension.java`, `ic_flag_spain.xml`, `ic_flag_asturias.xml`, `ic_flag_europe.xml`):** estructura centralizada para **España**, **Mi Comunidad (19 CCAA)** y **Mi Mundo (Europa + Continentes)**.
- **Bandera dinámica y retorno en 1 toque (`activity_main.xml` → `iv_dimension_flag` + `btn_back_spain`, `MainActivity.java` → `updateDimensionHeader`):** cambia automáticamente a la bandera oficial de Asturias al entrar en su dimensión y muestra el botón flotante **`🇪🇸 Volver a España`** en la esquina inferior izquierda.
- **Selectores preparados (`MainActivity.java` → `showDimensionPicker`):**
  - **`⭐ Mi Comunidad (19)`:** muestra las 19 Comunidades Autónomas con **Principado de Asturias ✅ ACTIVA** (100 % jugable con su mapa y elementos locales) y las otras 18 preparadas con **`⏳ Próximamente`**.
  - **`🌍 Mi Mundo · Próx.`:** abre el selector preparado con Europa y los continentes del currículo marcados como **`⏳ Próximamente`** listos para la Fase 2.


## Hito v0.9.87 (build 105 · 2026-12-08) — Panel Oscuro Liquid Glass para Dimensiones y Todo «Próximamente» (Incluida Asturias)
- **Armonía visual integral (`activity_main.xml` → `dimension_overlay`, `MainActivity.java` → `showDimensionPicker`):** sustituido el diálogo blanco estándar de Android por un panel oscuro *Liquid Glass* en rejilla compacta (3 columnas para las 19 CCAA y 2 columnas para Mi Mundo) con scroll suave y botón `Cerrar` en cabecera.
- **Todo en `Próximamente` (`GeoDimension.java`):** Asturias pasa también a `ready = false` hasta diseñar en detalle sus capas propias junto a Lendo.


## Hito v0.9.88 (build 106 · 2026-12-08) — Botones «Mi Comunidad» y «Mi Mundo» Bloqueados en «Próximamente» (Motor Preparado en Reposo)
- **Bloqueo limpio (`MainActivity.java` → `showTopicPicker`):** `⭐ Mi Comunidad · Próx.` y `🌍 Mi Mundo · Próx.` quedan atenuados (`alpha 0.62`) sin entrar ni abrir desplegables todavía, mostrando únicamente el aviso de *Próximamente*, mientras toda la infraestructura (`GeoDimension`, `dimension_overlay` *Liquid Glass* y banderas vectoriales) queda lista para activarse cuando se diseñe cada dimensión.


## Hito v0.9.89 (build 107 · 2026-12-11) — Selector Activo «⭐ Mi Comunidad» con las 19 CCAA Desglosadas con Candado (`🔒`)
- **Acceso directo en menú de temas (`MainActivity.java` → `showTopicPicker`):** activado el botón **`⭐ Mi Comunidad`** (`alpha 1.0f`) para cerrar el menú de temas y abrir directamente el panel oscuro *Liquid Glass* (`dimension_overlay`) con las **19 Comunidades y Ciudades Autónomas**.
- **Estado visual con candados (`MainActivity.java` → `showDimensionPicker`):** título actualizado a **`⭐ Mi Comunidad · Elige tu territorio`** y prefijo **`🔒`** delante de cada CCAA pendiente (`ready = false`, atenuada `0.72f`) para ir desbloqueándolas una a una con distinción clara frente a las activas.


## Hito v0.9.90 (build 108 · 2026-12-11) — Ecosistema Completo «Principado de Asturias» Desbloqueado en «⭐ Mi Comunidad»
- **Cartografía completa de Asturias (`assets/worlds/asturias/`, 100 % offline):**
  - `concejos.json` (**78 concejos** de Asturias con siluetas reales).
  - `rivers.json` (**14 ríos** asturianos).
  - `peaks.json` (**12 picos** emblemáticos).
  - `mountains.json` (**10 sierras / unidades de relieve**).
  - `coasts.json` (**10 cabos, rías y accidentes costeros**).
  - `neighbors.json` (**3 territorios vecinos** de contexto).
- **Motor de Dimensiones y Vista (`EcosystemSpec.java`, `GeoDimension.java`, `SpainMapData.java`, `SpainMapView.java`, `MainActivity.java`):**
  - Desbloqueada la primera Comunidad Autónoma (**Principado de Asturias ✅**) dentro de `⭐ Mi Comunidad`, con su mapa propio a pantalla completa, bandera oficial de Asturias en cabecera, botón de retorno **`🇪🇸 Volver a España`** y todas sus capas jugables en **Explorar** y **Jugar**.
- **Verificación:** compilación `assembleDebug` OK (`versionCode 108`, `versionName 0.9.90`) y prueba física validada por Lendo en móvil.


## Hito v0.9.91 (build 109 · 2026-12-11) — Ecosistema Completo «Galicia» Desbloqueado en «⭐ Mi Comunidad»
- **Bandera oficial vectorial:** añadido `res/drawable/ic_flag_galicia.xml` (blanca con franja diagonal azul celeste) para cabecera y selector.
- **Cartografía completa de Galicia (`assets/worlds/galicia/`, 100 % offline, proyección `1000 × 760`):**
  - `provinces.json` (**4 provincias**: *A Coruña, Lugo, Ourense, Pontevedra* con siluetas reales).
  - `rivers.json` (**14 ríos** gallegos: *Miño, Sil, Ulla, Tambre, Eume, Eo, Navia, Lérez, Umia, Limia, Landro, Sor, Anllóns, Verdugo*).
  - `mountains.json` (**10 sierras**: *Os Ancares, O Courel, Serra do Eixe, Macizo Central/Queixa, O Xistral, O Suído, O Faro, O Xurés, A Capelada, A Barbanza*).
  - `peaks.json` (**12 picos emblemáticos**: *Pena Trevinca, Mustallar, Cabeza de Manzaneda, Formigueiros, Pena Rubia, Monte Faro, O Cadramón, Monte Pindo, Pico Sacro, A Curota, Faro de Domaio, Santa Trega*).
  - `coasts.json` (**12 cabos y rías**: *Estaca de Bares, Cabo Ortegal, Fisterra, Touriñán, Vilán, Silleiro + Rías de Arousa, Vigo, Pontevedra, Muros e Noia, Ferrol y Ribadeo*).
  - `neighbors.json` (**4 territorios de contexto**: *Asturias, León, Zamora y Portugal*).
- **Generalización del Motor de Dimensiones (`EcosystemSpec.java`, `GeoDimension.java`, `MainActivity.java`):**
  - Añadidos `EcosystemSpec.galiciaTemplate()` y `EcosystemSpec.forWorld()`, desbloqueada **Galicia ✅** en `⭐ Mi Comunidad` con bandera dinámica, botón `🇪🇸 Volver a España`, Examen Final de Galicia y ranking propio (`ccaa_galicia_*`).


## Hito v0.9.92 (build 110 · 2026-12-11) — Galicia con las 53 Comarcas Oficiales (Xunta de Galicia Open Data)
- **Sustitución de Provincias por Comarcas (`assets/worlds/galicia/comarcas.json`, 45 KB, 100 % offline):** generadas a partir del GeoJSON oficial de datos abiertos de la **Xunta de Galicia** (`abertos.sergas.gal`, WGS84), proyectadas sobre el lienzo `1000 × 760` y simplificadas con Douglas-Peucker para 60 FPS.
- **3 Niveles de dificultad idénticos a Asturias (`MainActivity.java`, `EcosystemSpec.java`, `GeoDimension.java`):**
  - **Básico (3.º–4.º Primaria):** 16 comarcas clave.
  - **Normal (5.º–6.º Primaria):** 29 comarcas.
  - **Experto (1.º–3.º ESO):** las **53 comarcas oficiales** completas, con atenuación visual de las no activas al jugar en Básico/Normal e integración directa en el Examen Final de Galicia.


## Hito v0.9.93 (build 111 · 2026-12-11) — Fix Niveles y Etiquetas con Zoom en Concejos (Asturias) y Comarcas (Galicia)
- **Atenuación coherente en Explorar y Jugar (`MainActivity.java` → `setMode`):** aplicado `mapView.setMutedPlayIds(muted)` también en **Modo Explorar** para Concejos de Asturias y Comarcas de Galicia cuando `difficultyLevel < 2` (Básico y Normal).
- **Respeto estricto de nivel al hacer zoom (`SpainMapView.java`):** sustituido el filtro fijo `!"basic".equals(item.ccaa) && userScale < 1.35f` por `if (mutedPlayIds.contains(item.id)) continue;`, evitando que aparezcan etiquetas fuera de nivel al hacer zoom en Básico y mostrando directamente las etiquetas activas de Normal y Experto.


## Hito v0.9.94 (build 112 · 2026-12-11) — 6 Nuevas CCAA Desbloqueadas (Cantabria, País Vasco, Cataluña, C. Valenciana, Andalucía y Murcia) + Motor 100 % Dinámico
- **Cartografía oficial 100 % offline (`assets/worlds/<id>/`, fuentes abiertas IGN/INE `comarcas_ign.gpkg` y `esp_com_99.gpkg`):**
  - **Cantabria:** 6 comarcas, 8 ríos, 6 sierras, 8 picos, 8 cabos/bahías + `ic_flag_cantabria.xml`.
  - **País Vasco:** 7 comarcas, 8 ríos, 6 sierras, 8 picos, 8 cabos/rías + `ic_flag_pais_vasco.xml`.
  - **Cataluña:** 42 comarcas (3 niveles), 10 ríos, 8 sierras, 10 picos, 8 cabos/golfos + `ic_flag_cataluna.xml`.
  - **Comunitat Valenciana:** 25 comarcas (3 niveles), 8 ríos, 6 sierras, 8 picos, 8 cabos/golfos + `ic_flag_valencia.xml`.
  - **Andalucía:** 62 comarcas (3 niveles), 10 ríos, 8 sierras, 10 picos, 8 cabos/golfos + `ic_flag_andalucia.xml`.
  - **Región de Murcia:** 6 comarcas, 6 ríos, 6 sierras, 8 picos, 8 cabos/bahías + `ic_flag_murcia.xml`.
- **Motor 100 % dinámico (`EcosystemSpec.java`, `GeoDimension.java`, `MainActivity.java`):** eliminadas las ramas específicas por comunidad; `MainActivity` lee dinámicamente etiquetas, contadores de dificultad, bandera, ranking `ccaa_<id>_*` y Examen Final para las **8 CCAA activas** (*Asturias, Galicia, Cantabria, País Vasco, Cataluña, Comunitat Valenciana, Andalucía y Región de Murcia*).


## Hito v0.9.95 (build 113 · 2026-12-11) — Fix País Vasco Completo (Bizkaia + Gipuzkoa + Álava) y Vecinos Reales en las 6 CCAA (Adiós «mar» de Treviño)
- **País Vasco completo (`assets/worlds/pais_vasco/comarcas.json`):** migrado de `comarcas_ign.gpkg` (que solo contenía las 7 cuadrillas de Álava) a `esp_com_99.gpkg` (**8 comarcas** cubriendo **Bizkaia, Gipuzkoa y Álava** enteras).
- **Contexto terrestre real (`neighbors.json` en las 6 CCAA):** generados los territorios limítrofes reales desde `esp_com_99.gpkg` (incluido el enclave del **Condado de Treviño / Burgos** en medio de Álava, Navarra, Cantabria, La Rioja, etc.), eliminando cualquier hueco con mar interior.


## Hito v0.9.96 (build 114 · 2026-12-11) — Auditoría Pedagógica: Comarcas Reales en Murcia (9), Cantabria (12), C. Valenciana (35) y País Vasco (3 Territorios)
- **Eliminación de etiquetas agrarias de 1999 (`comarcas_ganaderas.gpkg` + normalización toponímica):**
  - **Región de Murcia (9 comarcas reales):** *Altiplano, Noroeste, Río Mula, Huerta de Murcia, Bajo Guadalentín, Alto Guadalentín, Fuente Álamo - Mazarrón, Campo de Cartagena y Mar Menor* (eliminados *«Río Segura»*, *«Centro»* y *«Nordeste»*).
  - **Cantabria (12 comarcas/valles reales):** *Liébana, Campoo, Santander, Besaya, Costa Occidental, Saja-Nansa, Valle de Buelna, Valle de Toranzo, Valles Pasiegos, Trasmiera, Asón-Agüera y Costa Oriental*.
  - **Comunitat Valenciana (35 comarcas reales en 3 niveles):** toponimia oficial limpia (corregidos acentos y codificación).
  - **País Vasco (3 Territorios Históricos oficiales):** *Álava (Araba), Bizkaia (Vizcaya) y Gipuzkoa (Guipúzcoa)*.


## Hito v0.9.97 (build 115 · 2026-12-11) — Ajuste Comunitat Valenciana (Reforma 2023: Sin L'Horta Oest ni Comarcas Partidas)
- **Unificación de 5 parejas divididas (`assets/worlds/valencia/comarcas.json`):** fusionadas *L'Horta Oest + L'Horta Sud* en **`L'Horta Sud`** (conforme a la supresión oficial de 2023), *Alzira + Carlet* en **`La Ribera Alta`**, *Este + Ontinyent* en **`La Vall d'Albaida`**, *Requena + Utiel* en **`La Plana de Utiel-Requena`** y *Baix Maestrat + Vinaròs* en **`El Baix Maestrat`** (30 comarcas limpias sin subdivisiones artificiales).


## Hito v0.9.98 (build 116 · 2026-12-11) — 7 CCAA del Interior Desbloqueadas (Aragón, Navarra, La Rioja, Madrid, Extremadura, Castilla-La Mancha y Castilla y León)
- **Soporte `hasCoast = false` (`EcosystemSpec.java`, `MainActivity.java`):** las Comunidades del interior ocultan automáticamente la capa de costa (`⚓ Cabos`) tanto en el selector de temas como en el Examen Final.
- **7 nuevas CCAA completas (15 de 19 activas) con bandera oficial vectorial + vecinos reales (`neighbors.json`) y toponimia limpia:**
  - **Aragón** (33 comarcas oficiales IGN, 3 niveles), **Navarra** (5 merindades oficiales IGN), **La Rioja** (10 comarcas), **Comunidad de Madrid** (11 comarcas), **Extremadura** (15 comarcas), **Castilla-La Mancha** (43 comarcas, 3 niveles) y **Castilla y León** (103 comarcas, 3 niveles).
- **Auditoría general 15/15 superada:** `0` polígonos vacíos, `0` coordenadas fuera de pantalla y vecinos reales en todas las CCAA.


## Hito v0.9.99 (build 117 · 2026-12-11) — Regla Universal de Niveles de Dificultad (Cero Niveles Repetidos)
- **Niveles adaptativos en toda la app (`MainActivity.java` → `getRegionalTierCounts`, `showDifficultyDialog`, `applyDifficultyAndWatershedFilter`):**
  - Todo tema con **`<= 9` elementos** (o sin saltos distintos) oculta automáticamente `btnDifficultyLevel` y juega en un único nivel limpio con todos los elementos activos.
  - Cuando solo hay 2 saltos distintos (`básico < normal == experto`), el selector muestra únicamente **Básico y Normal** (nunca un Experto con el mismo número).
  - Cuando hay 3 saltos estrictamente crecientes (`básico < normal < experto`), muestra los 3 niveles.


## 🏆 Hito v1.0.0 (build 119 · 2026-12-11) — ¡17 de 17 Comunidades Autónomas de España Desbloqueadas al 100 %!
- **Archipiélagos (`EcosystemSpec.regionalArchipelago`, sin capa de ríos por rigor pedagógico):**
  - **Islas Baleares:** 5 islas (*Mallorca, Menorca, Ibiza, Formentera, Cabrera*), 4 sierras, 6 picos, 8 cabos/bahías + `ic_flag_baleares.xml`.
  - **Islas Canarias:** 7 islas unificadas (*Tenerife —fusionadas sus 2 mitades en 1 isla—, Gran Canaria, Lanzarote, Fuerteventura, La Palma, La Gomera y El Hierro*), 5 macizos volcánicos, 8 picos/volcanes, 8 puntas/cabos + `ic_flag_canarias.xml`.
- **Limpieza `⭐ Mi Comunidad`:** retiradas Ceuta y Melilla del selector autonómico (se mantienen en el mapa general de España), dejando las **17 Comunidades Autónomas** al 100 % con bandera oficial vectorial y niveles adaptativos sin repeticiones.
- **Botón `📖 Saber más` inteligente (build 120):** en `⭐ Mi Comunidad` el botón `📖 Saber más` solo se muestra cuando existe una ficha real (incluyendo enlace automático por nombre normalizado a las 168 fichas + audios de Ximena de `spain_facts.json`), ocultándose limpiamente donde no haya ficha propia; además sustituido el contorno de **Tenerife** por 1 polígono único sin raya interior.


## 🌍 Hito v1.1.0 (build 121 · 2026-12-11) — Arranque de «🌍 Mi Mundo»: Europa Completa (43 Países y Capitales, Ríos, Cordilleras, Picos y Mares)
- **Activación del botón `🌍 Mi Mundo` (`MainActivity.java`, `GeoDimension.java`, `EcosystemSpec.java`):** abre el panel *Liquid Glass* con **🇪🇺 Europa ✅** desbloqueada y el resto de continentes preparados con candado (`🔒`).
- **Cartografía real de Europa (`assets/worlds/europe/`, Natural Earth 50m dominio público, 100 % offline):**
  - `countries.json` (**43 países europeos con sus capitales oficiales**) en 3 niveles curriculares LOMLOE (**Básico 16 · Normal 30 · Experto 43**) + **conmutador Territorio / Capitales** activo.
  - `rivers.json` (**14 ríos** en 3 niveles: Básico 6 · Normal 10 · Experto 14), `mountains.json` (**10 cordilleras** en 3 niveles), `peaks.json` (**10 picos** en 3 niveles), `coasts.json` (**12 mares, penínsulas, estrechos e islas** en 3 niveles) y `neighbors.json` (**11 territorios vecinos** de África/Asia en gris de contexto).
  - Bandera oficial europea (`ic_flag_europe.xml`), **Examen Final de Europa** y ranking propio (`eu_*`).


## 🏝️ Hito v1.1.1 (build 124 · 2026-12-12) — Europa: Separación Limpia de «Mares y Costas» e «Islas» (Capa Propia)
- **Limpieza de `assets/worlds/europe/coasts.json`:** retiradas las 3 islas (*Islandia, Sicilia, Córcega*) que estaban mezcladas en *Mares y Costas* y sustituidas por 3 accidentes marítimos/costeros clásicos de currículo (**Golfo de Vizcaya**, **Mar Adriático** y **Cabo Norte**), dejando 12 mares, estrechos, golfos, cabos y penínsulas puros.
- **Nueva capa independiente `assets/worlds/europe/islands.json`:** 10 islas europeas clave en 3 niveles (*Gran Bretaña, Irlanda, Islandia, Sicilia, Cerdeña, Córcega, Creta, Chipre, Islas Baleares y Malta*), con su propio botón **`🏝️ Islas`** en el selector de temas (`EcosystemSpec.java`, `MainActivity.java`) e integración en el **Examen Final de Europa**.


## 🌊 Hito v1.1.2 (build 125 · 2026-12-12) — Europa: «Mares y Costas» 100 % Puro (Sin Penínsulas) y Fix Rótulo «MAR CANTÁBRICO»
- **Limpieza de `assets/worlds/europe/coasts.json`:** retiradas las 3 penínsulas (*Escandinava, Itálica, Balcánica*) de *Mares y Costas* y sustituidas por 3 mares clásicos europeos (**Mar de Noruega**, **Mar Tirreno** y **Mar Egeo**), dejando los 12 elementos 100 % de mares, golfos, estrechos y cabos.
- **Fix rótulo de mar en mundos (`SpainMapView.java`, `MainActivity.java`):** sustituido el rótulo fijo `"MAR CANTÁBRICO"` en el bloque `else` de `spainDecorations` por `customTopSeaLabel` dinámico (solo activo en Asturias, Cantabria y País Vasco), eliminando el texto erróneo `MAR CANTÁBRICO` del mapa de Europa y del resto de CCAA no cantábricas.


## 🇪🇺 Hito v1.1.3 (build 126 · 2026-12-12) — Europa: Retirada de la Capa «Islas»
- **Simplificación de Europa (`EcosystemSpec.java`):** retirado el tema `🏝️ Islas` de Europa (desaparece del selector de temas y del Examen Final europeo), manteniendo Europa limpia con Países/Capitales, Ríos, Cordilleras, Mares y Costas, Picos y Examen Final (las Islas de España permanecen intactas).


## 🌎 Hito v1.2.0 (build 127 · 2026-12-12) — «🌍 Mi Mundo»: América Completa (30 Países y Capitales, Ríos, Cordilleras, Mares y Costas, Picos)
- **Desbloqueo de `🌎 América ✅` (`GeoDimension.java`, `EcosystemSpec.java`, `MainActivity.java`, `ic_flag_america.xml`):** activado el segundo continente en `🌍 Mi Mundo` con exactamente las mismas 5 capas que Europa (**Países y Capitales**, **Ríos**, **Cordilleras**, **Mares y Costas** y **Picos**), conmutador Territorio/Capitales, **Examen Final de América** y ranking propio (`am_*`).
- **Cartografía real 100 % offline (`assets/worlds/america/`, Natural Earth 50m dominio público):**
  - `countries.json`: **30 países americanos y sus capitales** en 3 niveles curriculares (**Básico 12 · Normal 22 · Experto 30**).
  - `rivers.json` (**14 ríos**), `mountains.json` (**10 cordilleras**), `coasts.json` (**12 mares, golfos, estrechos y cabos puros**), `peaks.json` (**10 picos**) y `neighbors.json` (Groenlandia en gris de contexto).
  - Auditoría de integridad 100 % superada (`0` polígonos vacíos, `0` coordenadas fuera de pantalla) y APK debug compilada en local (`assembleDebug` OK).


## ✨ Hito v1.2.1 (build 128 · 2026-12-12) — Motor Universal Anti-Colisión de Etiquetas (Explorar) + Zoom-Pop al Acertar (Jugar)
- **Cero superposición de nombres en Modo Explorar (`SpainMapView.java`):** actualizado `drawNonOverlappingLabel()` con tamaño de fuente adaptativo al nivel de zoom (`userScale`) y descarte estricto de etiquetas que choquen con otra caja ya dibujada (en países, provincias, CCAA, comarcas, ríos, cordilleras y costas), manteniendo siempre el puntito visible y haciendo brotar los nombres al acercar con pellizco.
- **Animación *zoom-pop* no bloqueante en Modo Jugar (`SpainMapView.java`):** al acertar un territorio, su nombre hace un *zoom-pop* ascendente de `1,05 s` con desvanecimiento suave y el territorio queda resuelto en gris/blanco y negro limpio sin etiqueta fija encima.


## 🎯 Hito v1.2.2 (build 129 · 2026-12-12) — Fix Posición Exacta del Punto de Ubicación (Cero Desplazamiento `-13f`)
- **Punto clavado en el territorio (`SpainMapView.java`):** eliminado el desplazamiento fijo `item.labelY - 13f` que sacaba el punto pulsante fuera de países pequeños (Centroamérica, Caribe, Balcanes). Ahora el punto se dibuja exactamente en `(item.labelX, item.labelY)` con radio adaptativo al zoom, y es el texto el que se coloca justo debajo con margen proporcional.


## 🧹 Hito v1.2.3 (build 130 · 2026-12-12) — Cero Puntos Huérfanos (Pareja Punto + Nombre) + Fix 4 Coordenadas Exteriores
- **Pareja inseparable punto + nombre (`SpainMapView.java`):** `drawNonOverlappingLabel()` devuelve `boolean` y el punto pulsante de ubicación solo se dibuja cuando su etiqueta también se pinta, eliminando al 100 % los puntos huérfanos sin nombre (como *El Franco* en Asturias o países densos sin zoom).
- **Barrido global de los 19 mundos:** recolocadas dentro de su polígono real las 4 únicas etiquetas que caían fuera (**Panamá**, **Haití**, **Noreña** y **Malta**).


## 🔍 Hito v1.2.4 (build 131 · 2026-12-12) — Zoom Ampliado 5,5× para Concejos Pequeños + Fix Etiqueta Islas Canarias
- **Zoom ampliado (`SpainMapView.java`):** subido el zoom máximo manual de `2,6×` a **`5,5×`** y afinado `effSize` (`min 2,6f`, exponente `0,85`) para que al acercar Asturias broten los 78 concejos completos (incluidos *El Franco*, *Yernes y Tameza* y *Santo Adriano*).
- **Islas Canarias centrada (`spain_ccaa.json`):** subida la coordenada `ly` de `680,0` a **`626,0`** dentro del recuadro `564..678` para que punto y nombre se vean enteros siempre.


## 🤏 Hito v1.2.5 (build 132 · 2026-12-12) — Zoom Anclado al Punto Focal de los Dedos (Estilo Google Maps, Cero Saltos)
- **Pellizco preciso (`SpainMapView.java` → `onScale`):** compensado `panX`/`panY` respecto a `(detector.getFocusX(), detector.getFocusY())` para que el punto exacto donde se pellizca permanezca inmóvil bajo los dedos al acercar hasta `5,5×`.
- **Transición limpia al soltar un dedo (`onTouchEvent`):** añadido manejo de `ACTION_POINTER_DOWN` y `ACTION_POINTER_UP` re-anclando `lastX`/`lastY` al dedo restante para eliminar saltos bruscos al arrastrar tras hacer zoom.


## 👆 Hito v1.2.6 (build 133 · 2026-12-12) — Respaldo Táctil Inteligente para Islas y Países Pequeños (Caribe, Malta, Andorra…)
- **Selección infalible con el dedo (`SpainMapView.java` → `handleTap`):** añadido respaldo por cercanía (`30 dp` adaptados al zoom) tras el chequeo exacto `pointInPolygon`, midiendo distancia tanto al centro como a los vértices de la silueta para que islas pequeñas del Caribe (*Trinidad y Tobago, Puerto Rico, Jamaica, Bahamas*) y microestados europeos (*Malta, Andorra, Chipre*) se seleccionen a la primera incluso rozando el agua.


## 🌍 Hito v1.3.0 (build 134 · 2026-12-12) — «🌍 Mi Mundo»: África Completa (47 Países y Capitales, Ríos, Cordilleras, Mares y Costas, Picos)
- **Desbloqueo de `🌍 África ✅` (`GeoDimension.java`, `EcosystemSpec.java`, `MainActivity.java`, `ic_flag_africa.xml`):** activado el tercer continente en `🌍 Mi Mundo` con exactamente las mismas 5 capas que Europa y América (**Países y Capitales**, **Ríos**, **Cordilleras**, **Mares y Costas** y **Picos**), conmutador Territorio/Capitales, **Examen Final de África** y ranking propio (`af_*`).
- **Cartografía real 100 % offline (`assets/worlds/africa/`, Natural Earth 50m dominio público):**
  - `countries.json`: **47 países africanos y sus capitales** en 3 niveles curriculares (`Básico`, `Normal`, `Experto`), con auditoría `0` etiquetas fuera de su polígono.
  - `rivers.json` (**12 ríos**), `mountains.json` (**8 cordilleras/macizos**), `coasts.json` (**12 mares, golfos, estrechos y cabos puros**), `peaks.json` (**10 picos**) y `neighbors.json` (**13 territorios vecinos** de Europa y Arabia en gris suave).


## 🌍 Hito v1.3.1 (build 135 · 2026-12-12) — África 100 % Completa Sin Huecos (Sudán del Sur, Sáhara Occidental, Guinea-Bisáu y Somalia Completa)
- **Cierre total del continente (`assets/worlds/africa/countries.json`):** añadidos **Sudán del Sur** (`SDS`, *Yuba*), **Sáhara Occidental** (`SAH`, *El Aaiún*) y **Guinea-Bisáu** (`GNB`, *Bisáu*), y fusionado el polígono norte (`SOL`) dentro de **Somalia** (`SOM`), dejando **50 territorios reales** de Natural Earth 50m sin ningún hueco interior (`0` etiquetas fuera de silueta).


## 🌏 Hito v1.4.0 (build 136 · 2026-12-12) — «🌍 Mi Mundo»: Asia Completa (49 Países y Capitales, 0 Falsos Mares, Himalaya y Everest)
- **Desbloqueo de `🌏 Asia ✅` (`GeoDimension.java`, `EcosystemSpec.java`, `MainActivity.java`, `ic_flag_asia.xml`):** activado el cuarto continente en `🌍 Mi Mundo` con exactamente las mismas 5 capas que Europa, América y África (**Países y Capitales**, **Ríos**, **Cordilleras**, **Mares y Costas** y **Picos**), conmutador Territorio/Capitales, **Examen Final de Asia** y ranking propio (`as_*`).
- **Cartografía real 100 % offline sin huecos (`assets/worlds/asia/`, Natural Earth 50m dominio público):**
  - `countries.json`: **49 países y territorios asiáticos** en 3 niveles curriculares (`Básico 16 · Normal 17 · Experto 16`), con auditoría previa de los 54 polígonos de Asia (fusionados `CYN→Chipre`, `KAS→India`, `HKG/MAC→China` para garantizar `0` falsos mares y `0` etiquetas fuera de silueta).
  - `rivers.json` (**14 ríos**), `mountains.json` (**10 cordilleras**), `coasts.json` (**12 mares, golfos y estrechos puros**), `peaks.json` (**10 picos**) y `neighbors.json` (**13 territorios vecinos** en gris suave).


## 🌏 Hito v1.4.1 (build 137 · 2026-12-12) — Asia: Vecinos Grises Extendidos en Europa y África (Cero Corte Izquierdo en Tablet)
- **Contexto geográfico completo (`assets/worlds/asia/neighbors.json`):** sustituidos los 13 vecinos recortados en `x = 8` por todos los países visibles de Europa, África y Oceanía proyectados sin recorte artificial en el borde izquierdo, eliminando la franja azul falsa en pantallas panorámicas de tablet.


## 🌏 Hito v1.5.0 (build 138 · 2026-12-12) — «🌍 Mi Mundo»: Oceanía Completa (12 Países y Capitales, Ríos, Cordilleras, Mares y Costas, Picos)
- **Desbloqueo de `🌏 Oceanía ✅` (`GeoDimension.java`, `EcosystemSpec.java`, `MainActivity.java`, `ic_flag_oceania.xml`):** activado el quinto continente en `🌍 Mi Mundo` con exactamente las mismas 5 capas que Europa, América, África y Asia (**Países y Capitales**, **Ríos**, **Cordilleras**, **Mares y Costas** y **Picos**), conmutador Territorio/Capitales, **Examen Final de Oceanía** y ranking propio (`oc_*`).
- **Cartografía real 100 % offline (`assets/worlds/oceania/`, Natural Earth 50m dominio público):**
  - `countries.json`: **12 países y territorios de Oceanía** (*Australia, Nueva Zelanda, Papúa Nueva Guinea, Fiyi, Islas Salomón, Vanuatu, Nueva Caledonia, Samoa, Tonga, Palaos, Micronesia, Islas Marshall*) en 3 niveles (`4 / 8 / 12`), `0` etiquetas fuera de silueta.
  - `rivers.json` (**8 ríos**), `mountains.json` (**6 cordilleras**), `coasts.json` (**10 mares, estrechos y cabos puros**), `peaks.json` (**8 picos**) y `neighbors.json` (**13 vecinos** del Sudeste Asiático en gris continuo).


## 🏆 Hito v1.6.0 (build 139 · 2026-12-12) — ¡«🌍 Mi Mundo» Desbloqueado al 100 %! Continentes y Océanos (Mapamundi Físico y Político)
- **Desbloqueo de `🌍 Continentes y Océanos ✅` (`GeoDimension.java`, `EcosystemSpec.java`, `MainActivity.java`, `ic_flag_world.xml`):** completada al 100 % la dimensión `🌍 Mi Mundo` (Europa, América, África, Asia, Oceanía y Mapamundi), con **Examen Final del Mapamundi** y ranking propio (`wc_*`).
- **Cartografía mundial 100 % offline (`assets/worlds/world_continents/`, Natural Earth 50m dominio público):**
  - `continents.json`: los **6 continentes** (*Europa, América, África, Asia, Oceanía y Antártida*) con sus polígonos reales agrupados.
  - `oceans.json` (**5 océanos + 5 grandes mares/estrechos**), `rivers.json` (**10 grandes ríos del planeta**), `mountains.json` (**8 grandes cordilleras**) y `peaks.json` (**8 techos continentales / mundiales**).


## 🌍 Hito v1.6.1 (build 140 · 2026-12-12) — Mapamundi Purificado para Primaria (Rusia Partida en los Urales + Solo 6 Continentes y 5 Océanos)
- **Rusia dividida por los Montes Urales (`60° E`, `continents.json`):** recorte geométrico real de Rusia en `60° E` para que la Rusia europea quede en **Europa** y Siberia en **Asia**.
- **Enfoque limpio de Primaria (`EcosystemSpec.java`, `oceans.json`):** retirados ríos, cordilleras, picos y mares del Mapamundi, dejando únicamente **6 Continentes** + **5 Océanos** sin selector de dificultad (nivel único) y un **Examen Final único** que combina continentes y océanos.


## 🌊 Hito v1.6.2 (build 141 · 2026-12-12) — Mapamundi: Nombre de Antártida Visible + 5 Océanos Separados Visualmente y Tocables
- **Encuadre exacto (`continents.json`):** proyectado todo el Mapamundi dentro del marco visible `[18..858] × [26..668]` para que **Antártida** y su etiqueta se vean enteros sin salirse por abajo.
- **5 Océanos delimitados (`oceans.json`, `SpainMapView.java`):** cada océano (*Pacífico, Atlántico, Índico, Glacial Ártico y Glacial Antártico*) se dibuja como una zona marítima separada con bordes discontinuos blancos suaves, tonos azules diferenciados detrás de los continentes y nombre visible en Modo Explorar.


## 🌊 Hito v1.6.3 (build 142 · 2026-12-12) — Fix Carga de los 5 Océanos (`oceans.json` → `coasts.json`)
- **Activación real de la capa Océanos (`assets/worlds/world_continents/coasts.json`, `EcosystemSpec.java`):** renombrado `oceans.json` a `coasts.json` dentro de la carpeta aislada `world_continents/` para que `MainActivity` (`mode == 4`) cargue los 5 océanos separados y tocables sin afectar a ningún otro mundo.


## 🎙️ Hito v1.6.4 (build 143 · 2026-12-12) — Voces de Racha y Victoria Universales de Ximena («de Geografía» en vez de «de España»)
- **9 clips regenerados con Ximena (`res/raw/voice_streak_1..7.mp3`, `voice_win_high.mp3`, `voice_win_ok.mp3`):** sustituidas todas las menciones a *«España»* por frases universales de geografía (*«¡Menudo nivelazo tienes de geografía!»*, *«¡Has dominado el mapa como un auténtico experto!»*) para que encajen en España, las 17 CCAA, los 5 continentes y el Mapamundi.


## 🛡️ Hito v1.7.0 (build 144 · 2026-12-12) — Blindaje Integral tras Auditoría Multi-Agente
- **Crashes críticos corregidos (`MainActivity.java`, `SpainMapView.java`):**
  - Protegido el Comodín 50 % frente a listas vacías (`IndexOutOfBoundsException`).
  - Añadido guard `tapListener != null` en `coastMode` (`NullPointerException`).
  - Corregido el mapeo real de índices (`diffValues`) en `showDifficultyPicker()` para mundos de 2 niveles.
  - Blindado `buildExamPool()` y `setCategory()` con fallback `singleTier` y comprobación `spec.hasTopic(...)` para no cargar capas inexistentes.
- **Estado, Ranking y Audio (`MainActivity.java`, `SoundEffects.java`):**
  - Reseteado `askCapitalsMode = false` al entrar a mundos sin modo Capitales y separadas las claves de ranking Territorios vs Capitales en los 5 continentes.
  - Detenido `voicePlayer` en `onPause()` y añadido `setOnErrorListener` + liberación segura de `MediaPlayer`.
- **Rendimiento y Océanos (`SpainMapView.java`):** preasignados `oceanFillPaint`, `oceanDashPaint` y `oceanTempPath` fuera de `onDraw()`, e ignorado el toque sobre tierra firme en el tema Océanos.


## 📖 Hito v1.8.0 (build 145 · 2026-12-12) — «📖 Saber más» con Voz Neuronal Ximena en Continentes, Océanos y Europa (Bloque 1: +44 Fichas + 44 Audios OGG)
- **Nuevas fichas educativas (`assets/spain_facts.json`, total 212 fichas):** añadidas **44 fichas** con resumen, historia y curiosidad real: los **6 Continentes** (`wc_*`), los **5 Océanos** (`wc_k_*`), **26 países europeos clave** (`eu_c_*`) y **7 grandes iconos físicos europeos** (*Volga, Danubio, Rin, Alpes, Elbrús, Mont Blanc y Etna*).
- **44 narraciones neuronales offline (`assets/facts_audio/*.ogg`):** generadas con la voz de **Ximena** y comprimidas en OGG mono ligero (`24 kHz`) para mantener el APK ágil y 100 % offline.


## 📖 Hito v1.9.0 (build 146 · 2026-12-12) — «📖 Saber más» con Voz Neuronal Ximena en América y África (Bloque 2: +46 Fichas + 46 Audios OGG)
- **Nuevas fichas educativas (`assets/spain_facts.json`, total 258 fichas):** añadidas **46 fichas** (23 de **América**: 16 países clave + Amazonas, Misisipi, Paraná, Andes, Rocosas, Aconcagua y Denali; y 23 de **África**: 16 países clave + Nilo, Congo, Níger, Zambeze, Atlas, Kilimanjaro y Toubkal).
- **46 narraciones neuronales offline (`assets/facts_audio/*.ogg`):** generadas con la voz de **Ximena** en OGG mono ligero (`24 kHz`).


## 🏆 Hito v2.0.0 (build 147 · 2026-12-12) — ¡Edición Atlas Mundial Completo! «📖 Saber más» con Voz Ximena en Asia y Oceanía (Bloque 3: 300 Fichas + 300 Audios OGG Offline)
- **Cierre de «📖 Saber más» en todo el planeta (`assets/spain_facts.json`, total 300 fichas):** añadidas **42 fichas** (28 de **Asia**: 20 países clave + Yangtsé, Amarillo, Ganges, Indo, Mekong, Himalaya, Everest y Fuji; y 14 de **Oceanía**: 8 países clave + Murray, Gran Cordillera Divisoria, Alpes del Sur, Kosciuszko, Monte Cook y Uluru).
- **42 narraciones neuronales offline (`assets/facts_audio/*.ogg`):** generadas con la voz de **Ximena** en OGG mono ligero (`24 kHz`), completando **300 fichas + 300 audios** 100 % offline en España, 17 CCAA, Europa, América, África, Asia, Oceanía y Mapamundi.


## ✨ Hito v2.0.1 (build 148 · 2026-12-12) — Título «LodeGeoQuest» con Degradado Luminoso (Azul Cielo → Blanco Cristal → Dorado)
- **Cabecera premium (`activity_main.xml`, `MainActivity.java`):** aplicada tipografía `sans-serif-black` (`18sp`), sombra profunda y `LinearGradient` luminoso `#38BDF8 → #FFFFFF → #FACC15` sobre el título `LodeGeoQuest`.


## ✅ Hito v2.0.2 (build 149 · 2026-12-12) — Textos Universales de Examen + Blindaje de Récords en «Repasar Fallos»
- **Etiquetas dinámicas en Examen Final (`MainActivity.java`):** las preguntas del Examen en Europa, América, África, Asia, Oceanía y Mapamundi muestran las etiquetas reales del ecosistema activo (`PAÍSES`, `CONTINENTES`, `OCÉANOS`, `RÍO`, `PICO`...) en lugar de textos fijos de España.
- **Protección de récords (`MainActivity.java`):** añadido flag `isReviewSession` para que las partidas de «Repasar fallos» nunca sobrescriban récords oficiales ni tiempos del podio.


## 📌 Plan Maestro Oficial hacia v1.0 (3.º Primaria – 3.º ESO · PEGI 3 · 100 % Offline)
- **Regla pedagógica universal:** cada ecosistema (19 CCAA + España + Europa + Mapamundi) tiene un tamaño equilibrado y estudiable (~45 a 75 elementos clave por CCAA) repartido en los 3 niveles escolares (*Básico 3.º–4.º Primaria · Normal 5.º–6.º Primaria · Experto 1.º–3.º ESO*).
- **Ecosistema flexible por CCAA (`⭐ Mi Comunidad`):**
  - Mapa propio a pantalla completa (`1000 × 760`) + bandera oficial en cabecera + botón rápido `🇪🇸 Volver a España`.
  - Capas adaptadas a cada territorio: Comarcas/Provincias/Islas + Concejos/Ciudades clave + Ríos + Relieve/Picos + Costa/Cabos/Rías *(solo si tiene mar)* + Espacios Naturales + **🎓 Examen Final Autonómico (3 niveles)** + **Ranking propio de la Comunidad** (`ccaa_<id>_*`).
- **Ecosistema internacional (`🌍 Mi Mundo`):**
  - **Europa:** Países y Capitales (3 niveles), Ríos, Cordilleras y Picos, Mares/Penínsulas/Cabos/Islas + **🎓 Examen Final de Europa** + **Ranking Europeo** (`eu_*`).
  - **Mapamundi:** Continentes y Océanos, Grandes Países y Capitales (América, África, Asia, Oceanía), Grandes Ríos y Cordilleras del Mundo + **🎓 Examen Final Mundial** + **Ranking Mundial** (`world_*`).
- **Control de peso Google Play:** cartografía JSON simplificada (~2–3 MB total) y audios neuronales de Ximena en OGG mono ligero (~35–40 KB/audio) para mantener el AAB holgado y 100 % offline.


## Hito v2.3.0 (build 153 · 2026-12-13) — Vídeo de Bienvenida, Mapa Vivo (Veleros bajo Tierra en dp + Nubes Visibles) y Feedback Arcade
- **Vídeo de bienvenida (`res/raw/welcome_video.mp4`, `activity_main.xml`, `MainActivity.java`):**
  - Overlay a pantalla completa con `VideoView` y botón **«Saltar ✕»**, reproducido automáticamente la primera vez (`welcome_video_seen_v1`), accesible en cualquier momento desde **Ajustes → «🎬 Ver vídeo de bienvenida»** y detenido limpiamente en `onPause()`.
- **Botón «Pista» (`activity_main.xml`):** ajuste de `paddingHorizontal="4dp"` y `autoSizeTextType="uniform"` (`8.5sp`–`11.5sp`) para evitar cortes en pantallas estrechas.
- **Mapa vivo en 2 capas (`SpainMapView.java`):**
  - `drawAmbientSea()` pintado **antes** del mapa (tras `drawAnimatedSeaWaves`): destellos de sol y veleros con casco, sombra, mástil, vela mayor, foque y estela en V, escalados por `density` (`dp`) para que se vean claros en móvil y queden siempre estrictamente en el mar (nunca flotando encima de países).
  - `drawAmbientClouds()` pintado **después** del mapa: nubes translúcidas escaladas por `density` (`alpha 82` + sombra suave `alpha 28`) apreciables sobre mar y tierra sin tapar etiquetas.
- **Feedback arcade y dinamismo (`SpainMapView.java`, `MainActivity.java`):** onda expansiva táctil (`drawTapRipple`), texto flotante (`+1 ⭐` / `🔥 xN`), zoom suave de entrada al cambiar de categoría (`playEntranceZoom`), aguja de brújula con oscilación magnética y pulso suave en el botón **Jugar**.
- **Entrega:** `MapaEspana_Primaria_v2.3.0.apk` compilado y enviado a Telegram.
- **Ajuste fino v2.3.0 (2026-12-13):**
  - **Nubes orgánicas (`SpainMapView.java`):** sustituidos los círculos superpuestos por 3 siluetas irregulares en un único `Path` con curvas Bézier (`buildCloudPath`) para transparencia uniforme sin cortes internos.
  - **Modal «Reglas y Puntuaciones» (`activity_main.xml`):** ensanchado de `450dp` a `520dp` y compactado verticalmente (`paddingVertical="10dp"`, `minHeight="0dp"` en `CheckBox`, botón `36dp`) para que el botón **«¡Entendido, a jugar!»** quepa entero en móviles en horizontal sin cortes.


## Hito v2.4.0 (build 154 · 2026-12-13) — Mascota Interactiva Globi, Mapa Mágico Vivo y Corrección Geográfica de Mares en CCAA
- **Mascota interactiva *Globi* (`SpainMapView.java`):** globo terráqueo animado en la esquina superior derecha del mapa que respira y parpadea en reposo, salta con ojos felices y estrellitas al acertar, se sorprende al fallar y celebra en rachas.
- **Feedback táctil y atmósfera viva (`SpainMapView.java`, `MainActivity.java`):**
  - Halo dorado expansivo + rebote elástico en `tvScore` al acertar, micro-sacudida (*shake*) de 220 ms en el mapa al fallar y fuegos artificiales/confeti desde las esquinas en rachas (`x3`, `x5`, `x8`, `x12`).
  - Brillo mágico diagonal suave cada 9 s (`drawMapShimmer`) y 8 chispitas radiales al tocar cualquier territorio.
  - Delfín saltando con espuma, bandada de gaviotas, globo aerostático translúcido y avioneta exploradora cada 28 s.
- **Corrección geográfica de mares en CCAA (`SpainMapView.java`, `MainActivity.java`):**
  - **`SEA_NORTH_ONLY` (Asturias, Cantabria y País Vasco):** eliminado el mar falso al sur mediante fondo continental bajo los vecinos (`y >= 450`) y restringidos veleros, delfín y destellos estrictamente al Mar Cantábrico (norte).
  - **`SEA_NONE` (7 CCAA interiores sin costa: Aragón, Castilla y León, Castilla-La Mancha, Extremadura, Madrid, Navarra y La Rioja):** fondo terrestre limpio sin olas, barcos ni delfines.
- **Entrega:** `MapaEspana_Primaria_v2.4.0.apk` compilado, enviado a Telegram y subido a GitHub.


## Hito v2.4.1 (build 155 · 2026-12-13) — Audio Ambiente 45 s Sin Cortes (Crossfade) y Encuadre Completo 1000×760 a 0 Zoom
- **Sonido ambiente sin cortes en Modo Exploración (`MainActivity.java`, `res/raw/ambient_coast.ogg`, `res/raw/ambient_inland.ogg`):**
  - Bucles de 45 s (costa: oleaje en 2 capas + brisa + gaviotas variadas + campana de boya lejana; interior: brisa + arroyo + pajaritos para las 7 CCAA sin costa).
  - Doble `MediaPlayer` con **crossfade suave de 1,5 s** antes de terminar para eliminar cualquier corte al reiniciar.
  - Suena únicamente en Modo Exploración (se pausa automáticamente al pulsar **Jugar**, en el vídeo de bienvenida, con silencio activado o en `onPause()`).
- **Encuadre completo a 0 zoom (`SpainMapView.java`):**
  - Mantenido el recorte `866 × 662` exclusivamente para el mapa de **España** (`spainDecorations == true`).
  - Activado el encuadre completo **`1000 × 760`** para **Europa, Mundo, Continentes y CCAA**, asegurando que todos los países e islas (como **Chipre** en Europa, `y = 703,4`) se vean enteros sin necesidad de hacer zoom.
- **Entrega:** `MapaEspana_Primaria_v2.4.1.apk` compilado, enviado a Telegram y subido a GitHub.

- **Preparación Google Play Store (2026-12-13):**
  - Creada Política de Privacidad PEGI 3 / Familias (`privacy.html`).
  - Generado keystore de release fuera del repositorio (`C:\Users\NUC\Downloads\IA\Keystores\lodegeoquest-release.jks`) y configurada firma release en `app/build.gradle` mediante `keystore.properties` (ignorado en `.gitignore`).
  - Compilado App Bundle firmado `play_store_assets/LodeGeoQuest_v2.4.1_release.aab` (`37,12 MB`) junto con 4 capturas limpias de tablet y gráfico de funciones `1024 × 500`.
