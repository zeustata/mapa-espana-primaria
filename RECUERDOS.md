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
