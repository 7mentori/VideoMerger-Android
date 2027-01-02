<div align="center">

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  [Français](README.fr.md)  ·  **Español**

<img src="screenshots/video-merger.svg" width="92" alt="Unir vídeos · Video Merger">

# Unir vídeos · Video Merger

Une los MP4 de la cámara por día de grabación o elige escenas de varias fechas, ordénalas y recorta los extremos. Todo funciona sin conexión en tu teléfono o tableta.

[![Última versión](https://img.shields.io/github/v/release/7mentori/VideoMerger-Android?display_name=tag&style=flat-square&color=165dcc)](https://github.com/7mentori/VideoMerger-Android/releases/latest) [![Descargas totales](https://img.shields.io/github/downloads/7mentori/VideoMerger-Android/total?style=flat-square&color=087769)](https://github.com/7mentori/VideoMerger-Android/releases)

**[↓ Descargar APK estable · v1.0.6](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.6/VideoMerger-v1.0.6.apk)**　 · 　[Notas de la versión](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.6)　 · 　[Todas las versiones](https://github.com/7mentori/VideoMerger-Android/releases)

Android 12+ · API 31+ · 50.6 MiB

</div>

<p align="center">
  <img src="screenshots/android-en-overview.png" width="250" alt="Analizar carpeta">
  <img src="screenshots/android-en-daily.png" width="250" alt="Elegir vídeos">
  <img src="screenshots/android-en-preview.png" width="250" alt="Comprobar orientación">
</p>

<p align="center"><strong>Analizar carpeta　→　Elegir vídeos　→　Comprobar orientación</strong><br><em>Capturas de la interfaz en inglés en un emulador de Android 15 con paisajes sintéticos.</em></p>

[Inicio rápido](#guide) · [Vista previa y recorte](#edit) · [Reglas de nombres](#rules) · [Progreso](#progress) · [Preguntas frecuentes](#faq) · [Arquitectura y compilación](#build) · [Historial completo](#history)

## Instalación e idioma

1. En Android 12 o posterior, descarga **VideoMerger-v1.0.6.apk**. Los archivos Source code están destinados al desarrollo.
2. Abre el APK. Si Android pide permiso para instalarlo, comprueba el origen y autoriza solo el navegador o gestor de archivos utilizado. Puedes retirar el permiso después.
3. En **Settings → Language** elige inglés, chino tradicional, chino simplificado, japonés o el idioma del sistema. En dispositivos en español se usa el inglés por defecto. Permite las notificaciones cuando se soliciten para seguir el progreso.

> Puedes actualizar la versión oficial 1.0.5 sin desinstalarla. La aplicación de prueba tiene sus propios ajustes y permisos de acceso a carpetas.

Un único APK para teléfonos y tabletas, sin necesidad de elegir la arquitectura del procesador. `arm64-v8a` · `armeabi-v7a` · `x86` · `x86_64`

<details>
<summary>SHA-256 · VideoMerger-v1.0.6.apk</summary>

`463a71f63a42763dfb5e310e2825f59f8a51240a59cded979b53bac613d20f79`

</details>

<a id="guide"></a>

## Inicio rápido

### Inicio y unión por día

Conecta la cámara o el lector de tarjetas. En **Overview**, elige la **carpeta que contiene directamente los MP4** y permite la lectura. Comprueba el acceso y pulsa **Scan**. Despliega una fecha, cambia entre Grid y List, marca al menos dos vídeos y pulsa **Start merge**. Las fechas más recientes aparecen primero. Invertir el orden de las fechas no cambia la secuencia de cada día. Se admiten los dos formatos de nombre del ejemplo.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

Elige los dos primeros vídeos del 17 de diciembre y pulsa **Start merge**. Busca `VideoMerger_2026-12-17.mp4` en `Movies/VideoMerger/`. Para incluir el vídeo del día 18 en el mismo archivo, usa Custom.

### Selección personalizada

Para otros nombres, vídeos de varios días o resoluciones distintas de 4K, abre **Custom → Add videos**. Escribe un nombre de salida sin extensión. Mantén pulsado un vídeo y arrástralo para cambiar el orden. Revisa el resumen y pulsa **Start custom merge**.

| Inicio y unión por día | Selección personalizada |
| :---: | :---: |
| ![Carpeta de origen, permiso de lectura y resultados del análisis](images/en/overview.png) | ![Lista personalizada con cuatro vídeos de dos días distintos](images/en/custom.png) |

<a id="edit"></a>

## Vista previa y recorte

Toca una miniatura para reproducir el vídeo o saltar cinco segundos hacia delante o atrás. Comprueba la orientación de los vídeos con borde rojo y signo de exclamación. Conserva la corrección, restaura la orientación original o gira 90° a izquierda o derecha o 180°. Pulsa **Apply** para confirmar.

> En el vídeo 5, el cielo aparece a la derecha. Abre la miniatura, elige **Left 90°** y marca **Include in merge**. Comprueba que el cielo quede arriba antes de aplicar el cambio.

### Orientación

Daily marca en rojo los clips verticales o con giro. La vista previa aplica el giro del archivo. Si ese día hay otro vídeo horizontal de las mismas dimensiones sin giro, Daily anula las etiquetas de 90° o 270° que vuelven vertical la imagen horizontal. Para tomas verticales reales, elige Original. El giro de 180° se aplica una sola vez. Sin datos de giro, comprueba la imagen.

Pulsa la miniatura → ⓘ → Copy details para comparar dimensiones, las dos lecturas de Android y el resultado. Revisa el nombre y la fecha antes de compartir.

Si los formatos son compatibles y los ángulos corregidos coinciden, se puede unir directamente. Los ángulos distintos requieren recodificación. La captura muestra vídeos sintéticos en un emulador de Android 15.

<p align="center">
  <img src="images/en/angle.png" width="410" alt="Orientación">
  <img src="images/en/preview.png" width="410" alt="Reproducción y giro">
</p>

### Deslizamiento y edición en la tira de miniaturas

En Daily o Custom, desliza hacia la izquierda para avanzar o hacia la derecha para volver. La imagen sigue el dedo y vuelve a su sitio si el gesto es corto. Toca o arrastra sobre las miniaturas para mover la línea amarilla de reproducción. Ajusta los tiradores blancos para recortar las zonas oscuras. El icono de restauración restablece el vídeo.

Al cambiar de vídeo se conservan los ajustes pendientes. Apply guarda todos los cambios de esta vista previa y Cancel los descarta. El recorte recodifica el grupo sin modificar los originales.

<p align="center">
  <img src="images/en/trim.png" width="690" alt="Deslizamiento y edición en la tira de miniaturas">
</p>

> [!WARNING]
> **Eliminar el vídeo original** · La papelera roja de la vista previa muestra el nombre, la duración original y el tamaño. Al confirmar se elimina todo el archivo de la tarjeta o del dispositivo de inmediato. Cancelar no deshace esta acción. Para omitirlo, desmárcalo o quítalo de la lista personalizada. Si falta permiso de escritura, vuelve a seleccionar la carpeta o el archivo. No se puede eliminar en modo de solo lectura.

<a id="rules"></a>

## Reglas de nombres

Abre **Settings → Filename recognition → Configure and test**. El modo automático reconoce fechas como `20261228_114234` y `2026-12-28`. Completa fechas u horas ausentes con metadatos. La fecha de modificación es opcional. Las fechas no válidas o contradictorias quedan pendientes de revisión.

Añade una plantilla y selecciona un vídeo con el icono de carpeta. Asigna campos y pulsa **Generate pattern** o escribe el ejemplo siguiente. `*` omite texto, `?` un carácter y `{N}` representa un número de secuencia.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

Guarda y activa las plantillas por prioridad. La prueba solo lee los nombres. Aplica y vuelve a analizar para reagrupar sin renombrar. El progreso total incluye el día en curso y se pondera por duración o, si falta, por tamaño o número de tareas.

<p align="center">
  <img src="images/en/rules.png" width="410" alt="Nombres y progreso">
  <img src="images/en/settings.png" width="410" alt="Ajustes y avisos de finalización">
</p>

### Ajustes y avisos de finalización

En **Settings** puedes activar el tema oscuro y configurar y probar por separado entre 1 y 10 tonos o vibraciones. El sonido usa el volumen multimedia. La vibración requiere hardware compatible. También puedes consultar el espacio libre y borrar la caché de miniaturas sin eliminar los originales.

<a id="progress"></a>

## Progreso

En Daily puedes desplazar toda la zona bajo el panel fijo de progreso. Una marca azul indica el vídeo actual y las miniaturas procesadas se oscurecen. Comprueba el resultado final para confirmar que se guardó el archivo.

Los vídeos se guardan en `Movies/VideoMerger/`. Se añade un número para evitar sobrescrituras. Una interrupción puede dejar un archivo parcial.

<p align="center">
  <img src="images/en/progress.png" width="410" alt="Progreso y notificaciones en segundo plano">
  <img src="images/en/result.png" width="410" alt="Nombre y tamaño del archivo tras la unión por día">
</p>

[Ver la notificación en Android 15 (chino tradicional)](images/zh-TW/notification.png)

<a id="faq"></a>

## Preguntas frecuentes

### ¿Por qué falta un vídeo?

Daily solo analiza el primer nivel de la carpeta. Omite archivos que no sean MP4, sin audio o ilegibles. Usa Custom para MP4 con otros nombres.

### ¿Por qué no puedo unir los vídeos?

Ambos modos admiten resoluciones distintas de 4K. Cada salida requiere dos vídeos como mínimo con audio, los mismos FPS e idéntica resolución después del giro. La unión directa requiere formatos de vídeo y audio compatibles.

### ¿Por qué se recodifica todo el grupo si solo recorto un vídeo?

El archivo de salida tiene una sola orientación. Al recortar o girar los fotogramas se recodifica todo el grupo seleccionado. Comprueba la compatibilidad del audio y reserva espacio para archivos temporales.

### ¿Puedo cambiar de aplicación durante la unión?

Una vez iniciada la unión, puedes cambiar de aplicación. Permite las notificaciones para ver el porcentaje total, el nombre del archivo y la etapa actual. Amplía la notificación para ver el motivo de la recodificación o tócala para volver. Mantén la fuente conectada y evita forzar el cierre de la aplicación.

### ¿Qué hago si las marcas de tiempo retroceden?

Si las marcas de tiempo retroceden, conserva los originales. Convierte los clips afectados en copias MP4 compatibles con marcas de tiempo crecientes y vuelve a intentarlo.

<a id="build"></a>

## Arquitectura y compilación

La aplicación en Kotlin usa Jetpack Compose para la interfaz, SAF para leer las carpetas autorizadas y MediaStore para las exportaciones. MediaExtractor y MediaMuxer copian las pistas compatibles directamente. Media3 Transformer recodifica el vídeo al recortar, girar manualmente o unificar orientaciones distintas. Un servicio en primer plano gestiona la unión y las notificaciones.

Instala JDK 17 o posterior, Android SDK 37 y Gradle. Esta versión se compiló con Gradle 9.7.0. Ejecuta los comandos desde la raíz del proyecto. Los APK se guardan en `app/build/outputs/apk/`.

Los scripts llaman al Gradle instalado. El repositorio no incluye el JAR del Wrapper. El ID de la aplicación Debug termina en `.debug`.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

Para firmar la versión, guarda las propiedades en `~/.gradle/gradle.properties` de tu usuario. No subas claves ni contraseñas al repositorio.

`RELEASE_STORE_FILE` · `RELEASE_STORE_PASSWORD` · `RELEASE_KEY_ALIAS` · `RELEASE_KEY_PASSWORD`

<a id="history"></a>

## Novedades de la versión 1.0.6

- Detección de fechas y reglas de nombres personalizadas
- Corrección automática según los metadatos MP4 y giro manual
- Deslizamiento entre vídeos y recorte en la tira de miniaturas
- Progreso, archivo y motivo de recodificación en la notificación

[Historial completo](../CHANGELOG.md) · [Todas las versiones](https://github.com/7mentori/VideoMerger-Android/releases)

## Autor y licencia

Responsable del repositorio · [7mentori](https://github.com/7mentori/VideoMerger-Android)

No se indican un autor independiente ni condiciones de licencia.
