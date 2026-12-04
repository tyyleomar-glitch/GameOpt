# GameOpt Android (proyecto inicial)

Este proyecto envuelve GameOpt V4.1 en una aplicación Android mediante WebView y añade una sección nativa que consulta:

- Frecuencia de actualización reportada por la pantalla (Hz; no equivale a FPS del juego).
- RAM disponible y RAM total del dispositivo.
- Estado térmico general reportado por Android (en Android 10 o posterior).
- Modelo del dispositivo y versión de Android.

## Limitación importante sobre FPS

La medición FPS que ya trae el HTML corresponde a la fluidez de la interfaz GameOpt/WebView. Una app Android corriente no tiene acceso universal a los FPS internos de Free Fire, Roblox, PUBG Mobile u otras aplicaciones. Obtenerlos puede requerir APIs privilegiadas, herramientas de depuración del fabricante o integración dentro del propio juego. Esta versión no etiqueta Hz ni FPS de GameOpt como FPS de juegos externos.

## Cómo generar el APK

1. Abre esta carpeta en Android Studio (versión reciente).
2. Espera a que Gradle sincronice y descargue Android Gradle Plugin/Kotlin.
3. Selecciona **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. El APK de depuración se encontrará normalmente en `app/build/outputs/apk/debug/app-debug.apk`.

Requisitos: Android Studio con JDK 17 o superior y Android SDK Platform 35 instalado. Este entorno de entrega no incluye Android SDK/Gradle, por lo que aquí se entrega el proyecto fuente y no un APK compilado.
