<p align="center"><img src="docs/icono.png" width="96" alt="Icono de FMDroid"></p>

<h1 align="center">FMDroid</h1>

<p align="center"><b>Radio por internet con letra sincronizada, reconocimiento de canciones, widgets y Android Auto</b></p>

<p align="center"><img alt="versión: 0.3.16" src="https://img.shields.io/badge/versi%C3%B3n-0.3.16-2E7D32"> <img alt="Android: 12+" src="https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white"> <img alt="GrapheneOS: sin Google" src="https://img.shields.io/badge/GrapheneOS-sin%20Google-1A73E8"> <img alt="Kotlin: Compose" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white"></p>

<p align="center">
  <img src="docs/capturas/fmdroid-emisoras.webp" width="220" alt="Mis emisoras">
  <img src="docs/capturas/fmdroid-directo.webp" width="220" alt="Reproductor en directo">
</p>

Es la versión para Android de [RadioApp](https://github.com/baltamir1978/RadioApp), la app de iOS. No es un port: se escribe desde cero, con la app original como especificación. Se reparte por Google Play (prueba interna) y como APK firmado.

## Descargar

El APK firmado de la última versión está en **[Releases](../../releases/latest)**: se descarga y se abre en el móvil.

## Qué hace

- Radio en segundo plano, con controles y carátula en la pantalla de bloqueo, y **Android Auto**.
  En el coche y en la pantalla de bloqueo, el tiempo es el de la canción (cuando se sabe por
  dónde va) y ⏮ ⏭ cambian a la emisora de al lado.
- Tus emisoras (añadir —también con un enlace `.pls` o `.m3u`, que se lee al guardar—, editar, importar y exportar el JSON de MacRadio y LinRadio) y búsqueda en
  **Radio Browser**.
- La canción que suena, con su carátula (iTunes) y su **letra sincronizada** (LRCLIB). Tocar una
  línea sincroniza la letra; − / + / ↺ la ajustan, y el ajuste se recuerda por emisora. Una barra
  ondulada dice por dónde va la canción.
- **Reconoce lo que suena con Shazam**, sin cuenta ni ShazamKit: sitúa la letra al segundo,
  aprende cuánto tarda cada emisora en cambiar el título y nombra las canciones de las emisoras
  que no lo dicen (en éstas, cada minuto y también con la app cerrada, para que el coche tenga
  título y carátula). Botón «Identificar canción» también en Android Auto y en la notificación. Usa la misma petición que la app de Shazam, que no es pública: si cambia,
  deja de reconocer y lo demás sigue igual.
- **Aguanta los cortes de red** (pensada para 5G en movimiento): reconecta sola.
- Si se van el coche o los auriculares, **calla**; tras una llamada, **sigue sola**.
- **Historial** con favoritas (también con el corazón del reproductor, de la notificación y de Android Auto), «borrar para siempre» para los eslóganes, y búsqueda en YouTube.
- **Widgets**: Emisora, Letra (pequeño y mediano) y accesos a Emisoras.
- Plegable abierto o tableta: reproductor y letra lado a lado.
- **Modo escritorio** (pantallas grandes y ventanas): riel de navegación y contenido centrado, sin recrearse al cambiar el tamaño de la ventana.
- Accesos directos y enlaces `radiodroid://play?u=<url>&n=<nombre>`. Una emisora que no está en
  «Mis Emisoras» pregunta antes de sonar, y otras apps sólo pueden poner las de tu lista.
- **De viva voz** («pon Radio 3» al asistente o en Android Auto): suena la emisora que mejor casa.
- Español, inglés, alemán, francés y portugués. Sin cuentas ni analítica.

## Compatible con Jarvis

La app tiene una puerta para [Jarvis](https://github.com/baltamir1978/droid-common) (un asistente personal): desde él se puede poner una emisora, buscarla, guardarla, saber qué suena y su letra, pausar o programar el apagado. Es un proveedor de contenido (`JarvisDoor`, sobre `JarvisLink` de droid-common) que sólo contesta a la app del asistente, comprobando su firma; sin ella instalada no hace nada.

## Pila

Kotlin + Jetpack Compose, Media3 (ExoPlayer), Jetpack Glance. Para **Android 12 o posterior**,
también en **GrapheneOS** (sin los servicios de Google).

## Compilar (Linux)

```sh
Tools/instalar-entorno.sh          # JDK 17, Android SDK y Gradle en ~/Android, sin sudo
./gradlew testDebugUnitTest lintDebug   # pruebas del núcleo y lint
./gradlew assembleRelease               # app/build/outputs/apk/release/app-release.apk
```

Hace falta clonar también [droid-common](https://github.com/baltamir1978/droid-common) **en la
carpeta de al lado** (`../droid-common`): el código que comparten las apps de Android, que Gradle
incluye desde ahí. En cada push, GitHub Actions pasa las pruebas y el lint
(`.github/workflows/android.yml`).

La release se firma con una clave que vive fuera del repositorio (`~/.android/claves/`); sin
ella sale sin firmar. Para instalar: copiar el APK al móvil y abrirlo, o
`adb install -r app/build/outputs/apk/release/app-release.apk`.
