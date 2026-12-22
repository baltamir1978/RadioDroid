# RadioDroid — contexto del repositorio

Versión para Android de **RadioApp** (iOS), escrita **desde cero en Kotlin + Jetpack Compose**. Lo
común a las apps de Android (firma, `versionCode`, secretos, distribución, ShazamKit) está en el
`CLAUDE.md` de la carpeta de proyectos; aquí va lo propio de esta.

«RadioDroid» es el nombre de la carpeta y del repositorio. **En el móvil se llama FMDroid**
(Bruno, 21-oct-2026), porque ya hay una app de radio libre para Android llamada RadioDroid.

Tiene que funcionar en **GrapheneOS**, sin Google Play. Todo lo de esta app funciona así salvo
**Android Auto**, que en GrapheneOS necesita Google Play aislado y la app de Android Auto
instalados. Si no están, el resto de la app no debe notarlo.

## Estado (21-dic-2026)

**0.3.17 (22-dic-2026; probado en el emulador, no en el móvil): la puerta para Jarvis.** `JarvisDoor`
(`droid-common/JarvisLink`, proveedor `es.altamirano.fmdroid.jarvis`) deja que la app del asistente maneje la
radio: `emisoras`, `poner` (primero entre las guardadas con `matchStation`, si no en RadioBrowser), `buscar`,
`guardar`, `sonando`, `letra`, `control`, `apagado` e `historial`. Reproduce con un `PlayerController` propio
en el hilo principal. **Toda función nueva debe tener su orden ahí.** En el emulador «poner Radio 3» conecta y
saca la canción; el estado sale «en pausa» porque el emulador va sin audio (sin comprobar en un móvil).

**0.3.16 (21-dic-2026; sin probar en el móvil ni en el coche): lo que quedó pendiente de la revisión.**
- **Temporizador de apagado** (`playback/SleepTimer.kt`): botón bajo los controles de la pantalla de reproducción, con 15, 30, 45, 60 y 90 min; puesto, dice lo que queda y deja quitarlo. A su hora `RadioService` pone la radio en pausa. Vive en el proceso, no se guarda.
- **Títulos en emisoras HLS**: además de ICY, `onMetadata` lee las etiquetas ID3 (`TIT2` título, `TPE1` artista) y las pasa como «Artista - Título». Sin probar con una emisora HLS de verdad.
- **«Anti-Hero»**: un título partido por un guion sin espacios se prueba también entero (`Titles.unsplit`) cuando la tienda no conoce lo partido; si entero existe, vale entero con el artista de la tienda. «Artista-Canción» sigue partiéndose como antes.
- **`AudioTap` sólo trabaja cuando hace falta** (`enabled`): con la app a la vista, en una emisora sin títulos o identificando. Con la pantalla apagada y una emisora con títulos ya no remuestrea el audio todo el rato. Consecuencia: «Identificar canción» pedido en ese estado (coche, notificación) tarda unos 8 s más, lo que tarda en reunir audio.

**0.3.15 (20-dic-2026; sin probar en el móvil ni en el coche): arreglos de la revisión general del código.**
- **Vistas previas de los widgets: en el selector del launcher salían en blanco porque sólo tenían el hueco de «cargando». Cada widget da ahora un `providePreview` con datos de ejemplo y `publishWidgetPreviews` lo registra con `setWidgetPreviews` (Android 15 o posterior; una vez por versión, y lo que el sistema no admita por su límite se reintenta en otro arranque).** La de «Emisoras» usa las emisoras de quien lo mira si ya están cargadas.
- **Emisoras sin títulos**: si Shazam deja de reconocer (anuncios, locutor) dos veces seguidas, o una vez con la canción ya pasada de su duración, la canción que nombró se quita (`NowPlaying.missed` → `clearShazamSong`). Antes se quedaba puesta todos los anuncios. Un fallo de red no cuenta.
- **El ajuste − / + de la letra ya no vuelve a ±0 cada minuto** en esas emisoras: sólo la primera vez que Shazam sitúa la canción (`matched`, `keepOffset`).
- **Emisora que ya no existe** (HTTP 4xx, formato que no se entiende): tras 3 reintentos se pone en pausa y se dice con un aviso, en vez de «Reconectando…» para siempre (`RadioService.isPermanent`). Los cortes de red se siguen reintentando sin fin.
- **Las emisoras de partida tienen un id fijo** (sale de su URL): con el id al azar, en una instalación nueva no se recordaba la última emisora hasta que la lista se guardaba.
- `JsonFile.write` escribe siempre lo último pedido (dos escrituras seguidas podían cruzarse).
- **Mis emisoras**: «Subir» y «Bajar» en el menú de la pulsación larga (`StationStore.move` existía sin interfaz) y se pregunta antes de quitar una emisora.
- No hecho, queda como idea: temporizador de apagado, títulos ID3 en HLS, que `AudioTap` no remuestree cuando nadie va a preguntar a Shazam, y partir bien títulos como «Anti-Hero» cuando la emisora no pone espacios alrededor del guion.

**0.3.14 (16-dic-2026, en Play —prueba interna— el mismo día; sin probar en el móvil ni en el coche): Shazam en el coche para las emisoras sin títulos.** Bruno: en Kiss FM, que
no manda artista ni título, en el coche no reconocía solo ni había botón para reconocer; que saliera el botón o que reconociera cada 30 s o
1 min para poner la carátula.
- **Se identifica también en segundo plano** cuando lo que suena sólo lo puede decir Shazam (`NowPlaying.shazamOnly`: sin canción, o la
  canción la puso Shazam). Con títulos de la emisora sigue siendo sólo con la app a la vista. Una consulta son unos KB al lado del stream.
- Con una canción de Shazam, **se vuelve a preguntar cada minuto** (`SHAZAM_ONLY_REFRESH`) para ver si cambió; sin respuesta (anuncios,
  locutor), los reintentos no pasan de un minuto (antes, hasta 5).
- **Botón «Identificar canción» en Android Auto y en la notificación** (`ACTION_IDENTIFY`, icono `ic_identify`, la onda de la app), junto al corazón.
- Comprobado en el emulador con la release y Kiss FM de verdad: la sesión publica la acción «Identify song», y con la app en segundo plano
  pasó sola de «Release Me» (Agnes) a «One Night In Bangkok» (Murray Head) al cambiar la canción.
- **Bruno, el mismo día: a veces, al abrir FMDroid en Android Auto, la pantalla hace como que se abre y no llega a abrirse hasta que toca
  el móvil.** Sin causa encontrada en el código (raíz, hijos y reanudación responden al momento, sin esperas). Lo más probable es la
  batería del sistema (app en «Restringida» o en suspensión, que no deja arrancar el servicio en segundo plano hasta que se toca el móvil).

**0.3.13 (4-dic-2026, en Play —prueba interna—; sin probar en el móvil): títulos sin las marcas del programa de emisión.** Bruno, con una foto del coche: en
Cassette FM salía «Sabor De Amor~0,32-3,34» y no había carátula. La emisora pega al título «~entrada-cierre» (segundos, con coma
decimal) de su programa de emisión; con eso iTunes no encontraba nada y tampoco se podía ver que manda «Título - Artista».
`Titles.stripCueMarks` quita «~» seguido de cifras (y «-cifras») antes de partir el título; un «~» que no va con cifras se queda.
Con prueba (`cueMarksAreNotPartOfTheTitle`). LinRadio (`titles.py`, sólo en GitHub) sigue sin ello.

**Probada en el móvil (1-dic-2026):** Bruno da por buena también la 0.3.12 (emisoras con `.pls`/`.m3u`); no queda nada «sin probar».

**0.3.12 (28-nov-2026): emisoras propias con enlaces `.pls` y `.m3u`.** Lo pidió Bruno. Muchas webs dan una lista (texto con la dirección dentro) y ExoPlayer no la abre. Al guardar una emisora propia cuya dirección acaba en `.pls` o `.m3u` (no `.m3u8`, que es HLS y ya sonaba), el diálogo lee la lista («Leyendo la lista…») y guarda la primera dirección http(s) de dentro; si no hay, lo dice en el campo y no guarda. Se resuelve al guardar y no al sonar para que la medida de la cuña, la memoria por emisora y Android Auto vean siempre la dirección del sonido. Lector puro en `core/Playlists.kt` (PLS por orden de `FileN`, M3U sin comentarios, con `PlaylistsTest`), descarga en `net/Services.kt` (`PlaylistResolver`: hasta 64 KB, sigue hasta tres listas encadenadas). Probado en el emulador con la release: `somafm.com/groovesalad.pls` se guarda como `ice6.somafm.com/groovesalad-128-mp3` y suena con títulos. Sin probar en el móvil. En Play (prueba interna) y APK en `~/Documentos/Software/FMDroid-0.3.12.apk`.

**26-nov-2026: también por Google Play** (prueba interna, sólo Bruno), con la misma clave de
release y sin la protección automática de Play; ver el `CLAUDE.md` de `~/Proyectos`. Mismo código
y versión que antes: no cambió nada de la app.

**Probada en el móvil (24-nov-2026):** Bruno la da por buena («fmdroid ok»); deja de constar como «sin probar» lo de las versiones 0.3 a 0.3.11. **25-nov-2026:** confirma también el corazón y el uso en el coche (Android Auto).

**0.3.11 (22-nov-2026): aspecto Material 3 Expressive, como GpsDroid.** Lo pidió Bruno («dale una vuelta al aspecto del resto de apps con este lenguaje de diseño; lo seleccionado debería estar en un verde clarito, no en el mismo gris»). El tema sale de `droid-common` (`ui/Expressive.kt`: `AppTheme` = `MaterialExpressiveTheme` + `MotionScheme.expressive()` + esquinas grandes, y `withBrandSelection`, que pone `secondaryContainer` —chips, indicador de la barra, botones segmentados— en un tono clarito del color de la app). material3 1.5.0-rc01 en todas. Lo seleccionado en verde agua clarito. APK en `~/Documentos/FMDroid-0.3.11.apk`.

**0.3.10 (13-nov-2026): corazón en el coche, carátulas de «A & B» y la vuelta de una llamada.**
- **Corazón en Android Auto y en la notificación** (`RadioService.favoriteButtons`, orden `fm.favorite`): marca como favorita la canción que suena, la misma marca del historial; sin canción apuntada no sale. Donde estaba, Android Auto ponía su botón de **cola**: Media3 publicaba una «cola» de un elemento, y ya no (`onConnect` le quita `COMMAND_GET_TIMELINE` al controlador del sistema, que es de donde sale lo que ve el coche).
- **Al volver de una llamada el coche se iba a la lista de emisoras**: la conexión nueva al directo (`goLive`, tras más de 10 s callada) pasa por «parado», y Android Auto, al ver parado o error, quita la pantalla de lo que suena. Ahora `SessionPlayer` enseña «cargando» mientras se quiera oír (`reconnecting`), también en los cortes de red, que antes salían como error. Es la explicación más probable, no una certeza: no hay coche ni DHU aquí.
- **Carátulas de artistas con «&»** (`Titles.artworkSearches`, `Titles.matchesArtwork`, con pruebas): iTunes se pedía con `limit=1` y se daba por bueno lo que saliera; con «Estopa & Rozalén - Vino tinto» o «Morat & Duki - 506» salía otra canción o nada. Ahora se comprueba que el título case y, si no, se busca por el artista principal y luego por el título solo exigiendo el artista. Los títulos con entidades HTML («&amp;amp;») se decodifican.
- Comprobado en el emulador con la release (`dumpsys media_session`): cola vacía, el corazón publicado, pausa larga PAUSED → BUFFERING → PLAYING sin pasar por parado, y un minuto sin red en BUFFERING y sin error, sonando sola al volver. La búsqueda de carátulas, contra iTunes de verdad. Corazón y coche probados por Bruno (25-nov-2026).
- **Carátula en la pantalla de bloqueo**: no se ha tocado nada. En el emulador la carátula ya llega a la sesión del sistema (bitmap en los metadatos, y en la notificación). **Bruno, 28-nov-2026: en el móvil no sale, y prefiere dejarlo así** (no investigar).
APK en `~/Documentos/FMDroid-0.3.10.apk`.

**0.3.9 (13-nov-2026): la 0.3.8 no abría.** Moría antes de pintar nada: WorkManager (lo trae Glance, aquí en una versión antigua) crea su base de datos de Room por reflexión, la regla de Room no nombra el constructor y, desde AGP 9, R8 ya no lo guarda por su cuenta (`Failed to create an instance of androidx.work.impl.WorkDatabase`). Regla propia en `app/proguard-rules.pro`. Reproducido y comprobado en un emulador (AOSP 15, ver `~/CLAUDE.md`): la 0.3.9 de release, instalada encima de la 0.3.8, abre, lista las emisoras y suena (servicio en primer plano, sesión en `PLAYING`). Sin probar en el móvil. APK en `~/Documentos/FMDroid-0.3.9.apk`.

**0.3.8 (13-nov-2026): de viva voz y menos puertas abiertas.** «Pon Radio 3» (asistente, Android Auto) pone la emisora que mejor casa (`core/StationSearch.kt`, `matchStation`, con pruebas; filtro `MEDIA_PLAY_FROM_SEARCH` y `searchQuery` en `RadioService.resolve`). **Otras apps sólo pueden poner emisoras de «Mis Emisoras»**: una dirección arbitraria sólo la acepta el servicio de la propia app o de un controlador de confianza (`controller.isTrusted`: sistema, Android Auto), y un enlace `radiodroid://play` con una emisora que no es tuya **pregunta antes de sonar**. El reloj del audio sólo se muestrea sonando (antes, cada 500 ms también en pausa). Errores de lint arreglados: `SessionError.ERROR_BAD_VALUE` en `onGetItem` y los `@OptIn(UnstableApi)` que faltaban. Media3 1.5.1 → 1.11.1: `SessionListenerTest` sigue pasando (no hay métodos nuevos sin reenviar); las pruebas del JVM llevan `isReturnDefaultValues`. Sin probar en el móvil ni en el coche. APK en `~/Documentos/FMDroid-0.3.8.apk`.

**Común a las cinco apps (13-nov-2026):** dependencias al día (Gradle 9.9.1, AGP 9.5.1 con Kotlin integrado —ya no se aplica `kotlin.android`—, Kotlin 2.4.21, Compose BOM 2026.09, `compileSdk` 37, `targetSdk` 36); **código compartido en `../droid-common`** (aquí: `ShazamSignature` (con su prueba byte a byte y los `synthetic.*`) y las piezas de modo escritorio; `core/ShazamSignature.kt` y `ui/Adaptive.kt` ya no existen aquí), que hay que tener clonado al lado (`includeBuild` en `settings.gradle.kts`); **CI** en GitHub Actions (`.github/workflows/android.yml`: pruebas, lint y APK de depuración en cada push); `lintDebug` pasa sin errores y forma parte de la comprobación (`./gradlew testDebugUnitTest lintDebug`). `NonObservableLocale` va como aviso: al cambiar el idioma Android recrea la actividad. **Nada de esto está probado en el móvil.**

**0.3.6 (9-nov-2026): título legible en modo oscuro y sin cuña de entrada.** El reproductor pinta su degradado sin `Surface`, y lo que no llevaba color salía negro sobre el verde oscuro. `FmTheme` da ahora `LocalContentColor = onBackground` a toda la app. La pausa de la 0.3.5 ya está confirmada en el móvil (Bruno). APK en `~/Documentos/FMDroid-0.3.6.apk`.

La **cuña de entrada** se mide y se quita como en LinRadio (`core/StreamIntro.kt`, `playback/Intros.kt`): dos conexiones a 4 s coinciden lo que dura la cuña, y `IntroSkipDataSource`, por debajo del `IcyDataSource` de ExoPlayer, la recorta conservando los títulos. Se mide al empezar a sonar (unos 2 MB). **0.3.7**: la primera medida se hace también en segundo plano (antes, una emisora puesta desde un widget o el coche no se medía nunca); las periódicas (con cuña, cada hora; sin ella, cada 3 días) sólo con la app a la vista. Una conexión que empieza distinta ya no borra la cuña: se marca para volver a medir. `adb logcat -s FMIntro` dice qué se mide y si cada conexión la salta. La primera vez todavía suena. Comprobado contra La Indie de verdad desde el JVM (320.991 bytes, primer audio a los 6,5 s, títulos intactos); sin probar en el móvil. De las 8 emisoras de partida sólo La Indie tiene cuña (9-nov-2026). Las cuñas que cambian en cada conexión (publicidad dinámica) no se detectan así.

**0.3.5 (9-nov-2026): la pausa ya no necesita dos toques.** `SessionPlayer` reenviaba los avisos con `Player.Listener by inner`, pero Kotlin no delega los métodos `default` de Java: desde la 0.3.1 la sesión no se enteraba de nada y le decía a la app `playWhenReady = false` en cuanto cambiaba la canción. Ahora `SessionListener` los reenvía uno a uno, y `SessionListenerTest` falla si falta alguno. Por lo mismo, la pantalla de bloqueo, la notificación y Android Auto tenían el estado parado. Sin probar en el móvil. APK en `~/Documentos/FMDroid-0.3.5.apk`.

**0.3.4 (6-nov-2026): el botón ya no se queda fijo tras una llamada.** Con el foco de sonido perdido «de momento» (llamada), ExoPlayer sigue con `playWhenReady` pero suprimido, y la app lo daba por «conectando» (ruedecita fija). Ahora sale en pausa; al volver el foco tras más de 10 s, conexión nueva al directo (`goLive`); tocar play estando suprimido pausa y vuelve a pedir el foco. Y si el servicio se cae, `PlayerController` rehace el `MediaController` en la siguiente orden (antes las órdenes iban a uno muerto: «no hace caso»). Sin probar en el móvil. APK en `~/Documentos/FMDroid-0.3.4.apk`.

**0.3.3 (6-nov-2026): modo escritorio** — en ventana ancha (modo escritorio, tableta) el contenido se centra a 720 dp con el margen como `contentPadding` (la rueda del ratón desplaza también sobre él), y la actividad no se recrea al redimensionar (`configChanges`). Piezas en `ui/Adaptive.kt`; probado en modo escritorio por Bruno (25-nov-2026: funciona en todas). Las listas miden su sitio (`Readable`), porque en la tableta comparten la ventana con el reproductor; la carátula del reproductor encoge en ventanas bajas, y el clic derecho en una emisora abre su menú. APK en `~/Documentos/FMDroid-0.3.3.apk`.

**Funciona en el móvil de Bruno** (radios y aspecto desde la 0.2; el resto, confirmado el 24-nov-2026).
Letrasdroid sigue sin código, así que lo de LRCLIB, títulos, historial y memoria por emisora se
ha traducido de **LinRadio** (`titles.py`, `lyrics.py`, `catalog.py`, `history.py`, `memory.py`).

Hecho:
- `playback/RadioService.kt`: Media3 `MediaLibraryService` + ExoPlayer (también HLS). Pantalla
  de bloqueo, notificación, auriculares y árbol de emisoras para **Android Auto**.
  `setHandleAudioBecomingNoisy(true)`, foco de audio con reanudación sola. Reconexión sin fin
  mientras se quiera oír (1, 2, 4… hasta 30 s, y al momento si vuelve la red). Tras una pausa de
  más de 10 s, al seguir vuelve al directo. Reanudación del sistema con la última emisora.
- Títulos ICY con `IcyInfo` en `onMetadata` → `playback/NowPlaying.kt` (el motor): carátula de
  iTunes, título al revés corregido con su artista, letra de LRCLIB con todas las búsquedas de
  repuesto, historial. La canción va a la pantalla de bloqueo con `replaceMediaItem` (mismo URI,
  no corta).
- **Reloj de la letra en «tiempo de stream»**: posición de ExoPlayer + un ancla que se rehace en
  cada conexión. Una pausa, un corte o una llamada que se reanudan desde el búfer no desfasan la
  letra, y una reconexión salta al directo.
- Interfaz Compose: Emisoras (añadir, editar, borrar, importar/exportar el JSON de MacRadio y
  LinRadio), Buscar (Radio Browser, populares del país), Historial (favoritas, borrar, borrar para
  siempre, títulos ignorados, buscar en YouTube). Reproductor con letra sincronizada: tocar una
  línea sincroniza; − / + / ↺ por emisora; arrastrar deja de seguir 4 s. `WindowSizeClass`: raíl y
  reproductor con la letra al lado en plegable/tableta.
- **Aspecto de RadioApp** (0.2): colores de `Theme.swift` (menta, marca #1F6F64 / #5FD3C2 en
  oscuro) en `ui/Theme.kt` y en los widgets; una sola pantalla «Mis Emisoras» con historial,
  búsqueda y + arriba; logos con fondo blanco o iniciales de color; barras animadas en la que
  suena; reproductor con «EN DIRECTO», carátula de 200 dp y botón redondo de 76 dp; «Ver letra»
  en el móvil; textos de la letra copiados de iOS. Como en iOS, **la letra no resalta ninguna
  línea hasta saber por dónde va** (`clock.exact`): tocar la que suena la sitúa. Icono: la radio
  menta de `AppIconView.swift` en vector.
- `radiodroid://play?u=…&n=…` y accesos directos a las cuatro primeras emisoras. 5 idiomas.
- **Widgets** (Jetpack Glance, `widget/`): «Emisora» (carátula, canción, la línea que suena,
  play/pausa; tres tamaños), «Letra» (pequeño: la línea; mediano: anterior, actual y siguiente) y
  «Emisoras» (rejilla de hasta 12; tocar una la pone). `WidgetFeed` los alimenta: la letra sólo
  se mueve cuando cambia la línea, sonando, con la pantalla encendida y si hay un widget de letra
  puesto. **Medir la batería**: `adb logcat -s FMWidgets` cuenta las actualizaciones por minuto.

- **Shazam sin ShazamKit** (0.3, 5-nov-2026; Bruno da de baja su cuenta de Apple, así que
  ShazamKit no es opción). La huella se calcula en el móvil (`core/ShazamSignature.kt`, traducida
  de shazamio 0.4, MIT, con la banda de 3,5–5,5 kHz corregida como en SongRec) y se manda a
  `amp.shazam.com` como hace su app (`net/Shazam.kt`). **No es una API pública**: si Shazam la
  cambia, la app sigue funcionando sin reconocimiento. El audio sale del render de ExoPlayer
  (`playback/AudioTap.kt`, un `TeeAudioProcessor`), sin segunda conexión, a 16 kHz mono.
  - Comprobado: la huella sale **idéntica byte a byte** a la de referencia en Python (audio
    sintético en las pruebas; una grabación de Cadena 100 fuera del repo). Toda la cadena con
    audio real a 44,1 kHz estéreo reconoce la canción, y el `offset` cuadra a 0,03 s.
  - El `offset` de Shazam es el segundo de la canción en que **empieza** el trozo (medido).
  - Cuándo pregunta (`NowPlaying.wantsAutoIdentify`), **sólo con la app a la vista**: al cambiar
    el título, con 12 s de la canción nueva, para situarla y aprender `title_lag`; al sintonizar
    a mitad; si el título se queda (duración + 20 s); si la emisora no manda títulos. Sin
    respuesta, espera 30 s, 1, 2, 4… hasta 5 min. El botón de la onda pregunta siempre.
  - Con Shazam situando la canción, el ajuste manual es de esa canción y vuelve a ±0 en la
    siguiente; sin Shazam, es de la emisora y se guarda.
  - La ráfaga de audio atrasado al conectar no desplaza nada: la toma marca el audio con el
    tiempo de stream, que sale de la posición de ExoPlayer.
  - Pendiente de medir en el móvil: el audio llega a la toma un poco antes de oírse (el búfer del
    AudioTrack, unos 0,1–0,3 s); no se corrige.

- **Coche y pantalla de bloqueo** (0.3.1, `playback/SessionPlayer.kt`, un `ForwardingPlayer` que
  es lo que ve la sesión; el servicio sigue hablando con ExoPlayer): el tiempo es **el de la
  canción** (`NowState.progress`: con `clock.exact` y duración de LRCLIB o iTunes; si no, posición
  −1 y sin duración, en vez del tiempo desde que se puso la emisora), sin poder arrastrar, y
  **⏮ ⏭ cambian a la emisora de al lado** de «Mis Emisoras», dando la vuelta. En la app, la misma
  posición con una barra ondulada (`ui/SongProgress.kt`, idea de Musicolet: onda hasta donde va,
  recta lo que falta). Probado en el coche por Bruno (25-nov-2026).

- **Corazón en el reproductor** (0.3.2, Bruno lo echaba de menos): bajo el título de la canción,
  la marca como favorita en el historial (la misma marca que allí, `FavoriteButton`). Sin entrada
  en el historial (un título ignorado) no sale.


## Cómo se compila (Linux)

`Tools/instalar-entorno.sh` instala sin sudo, en `~/Android`, el JDK 17, el SDK y Gradle.
Después: `./gradlew testDebugUnitTest assembleDebug` y
`adb install -r app/build/outputs/apk/debug/app-debug.apk`.

**Firma de release** (5-nov-2026): `~/.android/claves/fmdroid-release.jks`, con sus datos en
`~/.android/claves/fmdroid-release.properties`, que lee `app/build.gradle.kts`. Fuera del repo, con
copia en `~/Documentos/Software/ClavesAndroid` (el mismo disco: falta una copia fuera de esta máquina): **si se pierde, no se puede actualizar la app instalada** (hay que
desinstalarla y se pierden las emisoras y el historial). Huella SHA-256 del certificado:
`0D:70:0A:BC:8A:82:1F:CB:A7:43:0E:CA:90:23:10:8B:5A:BF:4F:B9:16:F6:AE:1D:D1:9F:05:02:D2:6F:F7:97`.
`./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (unos 5 MB).

`applicationId`: `es.altamirano.fmdroid` (provisional: comprobarlo con el `CLAUDE.md` común).

## La especificación es el original

`../RadioApp` (`github.com/baltamir1978/RadioApp`, público desde octubre de 2026): leer su `README.md` y su
`REVISION.md`. Las mejoras de MacRadio también cuentan (ver `../MacRadio/REVISION.md`). Qué hace:

- Reproducción en segundo plano con controles en la pantalla de bloqueo y carátula.
- Búsqueda en Radio Browser y emisoras propias (URL y logo).
- **Shazam sobre el propio stream**, carátulas (Shazam o iTunes Search, con caché por canción).
- **Letra sincronizada** de LRCLIB que sigue la canción; tocar una línea sincroniza; − / + / ↺ por
  emisora.
- **Pantallas anchas** (plegable abierto, tableta): reproductor y letra lado a lado.
- **Resistencia a cortes de red** (pensada para 5G en movimiento) y proxy para emisoras que
  describen mal su stream.
- **Si desaparece el coche o los auriculares, calla** en vez de seguir por el altavoz; **una pausa
  que el usuario no pidió** (llamada, asistente) se recupera sola.
- Historial con favoritas y títulos ignorados; widgets (emisora con carátula y letra, «Letra»
  pequeño y mediano, accesos a emisoras); CarPlay; atajos; 5 idiomas (es, en, de, fr, pt).

## Cómo se hace en Android

| En iOS | Aquí |
|---|---|
| `AVPlayer` + Now Playing | **Media3**: ExoPlayer dentro de un `MediaLibraryService`. Da la pantalla de bloqueo, los auriculares y **Android Auto** sin escribir interfaz para el coche |
| CarPlay (`CarPlaySceneDelegate`) | Android Auto con el mismo `MediaLibraryService`: árbol de emisoras navegable. Se prueba con la Desktop Head Unit |
| Títulos de la emisora | ExoPlayer entrega el ICY como `IcyInfo` en los metadatos |
| `AudioStreamTap` / `StreamDecoder` para Shazam | `TeeAudioProcessor` en el render de audio: copia el PCM que suena hacia ShazamKit, **sin segunda conexión** (comprobarlo) |
| `LocalStreamProxy` | Probablemente sobra: ExoPlayer tolera mejor los streams mal descritos. Comprobarlo con las emisoras que lo necesitaban |
| Ruta de audio que desaparece | `ACTION_AUDIO_BECOMING_NOISY` → pausa (ExoPlayer: `setHandleAudioBecomingNoisy(true)`) |
| Interrupciones (llamada, Siri) | Foco de audio gestionado por ExoPlayer (`handleAudioFocus = true`), que reanuda solo |
| WidgetKit | Jetpack Glance. Mover la letra línea a línea en un widget cuesta batería: medirlo |
| Dos columnas en pantallas anchas | `WindowSizeClass` |
| Atajos de Siri, `radioapp://play?u=…` | Accesos directos de la app y enlaces `radiodroid://play?u=…` |

## Trampas que vienen del original y de MacRadio

- **Identificar automáticamente sólo con la app en primer plano**, por los datos móviles.
- **El retraso de la letra es de la emisora**: se aprende por emisora con Shazam (`title_lag`). No
  guardar un «retraso de conexión» entre sesiones.
- **Títulos que se quedan**: pasada la duración más 20 s con el mismo título, preguntar a Shazam.
- **Algunas emisoras mandan «Título - Artista» al revés**: se corrige con el artista de iTunes.
- **Ráfaga de audio atrasado al conectar** (Cadena 100): no pasársela a Shazam.
- **LRCLIB y las colaboraciones**: buscar también por el artista principal.
- Con Shazam situando la canción, el ajuste manual vuelve a ±0 en cada canción nueva.
