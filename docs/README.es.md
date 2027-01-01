<div align="center">

# Unir vídeos · Video Merger

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  [Français](README.fr.md)  ·  **Español**

Convierte los MP4 de la tarjeta de memoria en un vídeo por día o elige tus mejores tomas, ordénalas y corrige su orientación. Todo se procesa en tu teléfono o tableta Android sin modificar los originales.

**[↓ Descargar APK · v1.0.5](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.5/VideoMerger-v1.0.5.apk)**　 · 　[Notas de la versión y SHA-256](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)　 · 　Android 12+

</div>

![Vista Daily con grupos por fecha, miniaturas y aviso de vídeo vertical](images/en/daily.png)

_Capturas reales de la versión 1.0.5 en un emulador de Android 15. La guía en español muestra la interfaz en inglés con paisajes sintéticos creados para la demostración._

## Instalación e idioma

1. En Android 12 o posterior, descarga **VideoMerger-v1.0.5.apk**. Los archivos Source code están destinados al desarrollo.
2. Abre el APK. Si Android pide permiso para instalarlo, comprueba el origen y autoriza solo el navegador o gestor de archivos utilizado. Puedes retirar el permiso después.
3. En **Settings → Language** elige inglés, chino tradicional, chino simplificado, japonés o el idioma del sistema. En dispositivos en español se usa el inglés por defecto. Permite las notificaciones cuando se soliciten para seguir el progreso.

## De la tarjeta al vídeo final

### Inicio y unión por día

Conecta la cámara o el lector de tarjetas. En **Overview**, elige la **carpeta que contiene directamente los MP4** y permite la lectura. Comprueba el acceso y pulsa **Scan**. Despliega una fecha, cambia entre Grid y List, marca al menos dos vídeos y pulsa **Start merge**. Las fechas más recientes aparecen primero. Invertir el orden de las fechas no cambia la secuencia de cada día. Se admiten los dos formatos de nombre del ejemplo.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

### Selección personalizada

Para otros nombres, vídeos de varios días o resoluciones distintas de 4K, abre **Custom → Add videos**. Escribe un nombre de salida sin extensión. Mantén pulsado un vídeo y arrástralo para cambiar el orden. Revisa el resumen y pulsa **Start custom merge**.

| Inicio y unión por día | Selección personalizada |
| :---: | :---: |
| ![Carpeta de origen, permiso de lectura y resultados del análisis](images/en/overview.png) | ![Lista personalizada con cuatro vídeos de dos días distintos](images/en/custom.png) |

### Reproducción y giro

Pulsa una miniatura para reproducir, mover la barra, saltar cinco segundos o cambiar de vídeo. Un borde rojo y un signo de exclamación indican un vídeo vertical. Elige 90° a la izquierda o derecha, o 180°, y pulsa **Apply**. Comprueba visualmente si hay vídeos horizontales boca abajo.

> En el vídeo 5, el cielo aparece a la derecha. Abre la miniatura, elige **Left 90°** y marca **Include in merge**. Comprueba que el cielo quede arriba antes de aplicar el cambio.

### Ajustes y avisos de finalización

En **Settings** puedes activar el tema oscuro y configurar y probar por separado entre 1 y 10 tonos o vibraciones. El sonido usa el volumen multimedia. La vibración requiere hardware compatible. También puedes consultar el espacio libre y borrar la caché de miniaturas sin eliminar los originales.

| Reproducción y giro | Ajustes y avisos de finalización |
| :---: | :---: |
| ![Vista previa del vídeo 5 girado 90° a la izquierda con la barra de reproducción](images/en/preview.png) | ![Ajustes de idioma, tema oscuro, sonido y vibración](images/en/settings.png) |

### Versión de desarrollo · Nombres y progreso

Estas funciones requieren compilar el código actual. No se incluyen en la v1.0.5.

Abre **Settings → Filename recognition → Configure and test**. El modo automático reconoce fechas como `20261228_114234` y `2026-12-28`. Completa fechas u horas ausentes con metadatos. La fecha de modificación es opcional. Las fechas no válidas o contradictorias quedan pendientes de revisión.

Añade una plantilla y selecciona un vídeo con el icono de carpeta. Asigna campos y pulsa **Generate pattern** o escribe el ejemplo siguiente. `*` omite texto, `?` un carácter y `{N}` representa un número de secuencia.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

Guarda y activa las plantillas por prioridad. La prueba solo lee los nombres. Aplica y vuelve a analizar para reagrupar sin renombrar. El progreso total incluye el día en curso y se pondera por duración o, si falta, por tamaño o número de tareas.

![Versión de desarrollo · Nombres y progreso](images/en/rules.png)

### Versión de desarrollo · Orientación

[Descargar el APK de prueba de orientación](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-rotation-1/VideoMerger-rotation-preview-1.apk)

Daily marca en rojo los clips verticales o con giro. La vista previa aplica el giro del archivo. Si ese día hay otro vídeo horizontal de las mismas dimensiones sin giro, Daily anula las etiquetas de 90° o 270° que vuelven vertical la imagen horizontal. Para tomas verticales reales, elige Original. El giro de 180° se aplica una sola vez. Sin datos de giro, comprueba la imagen.

Pulsa la miniatura → ⓘ → Copy details para comparar dimensiones, las dos lecturas de Android y el resultado. Revisa el nombre y la fecha antes de compartir.

Si los formatos son compatibles y los ángulos corregidos coinciden, se puede unir directamente. Los ángulos distintos requieren recodificación. La captura muestra vídeos sintéticos en un emulador de Android 15.

![Versión de desarrollo · Orientación](images/en/angle.png)

### Deslizamiento y edición en la tira de miniaturas

[Descargar el APK de prueba de la línea de tiempo](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-timeline-1/VideoMerger-timeline-preview-1.apk)

En Daily o Custom, desliza hacia la izquierda para avanzar o hacia la derecha para volver. La imagen sigue el dedo y vuelve a su sitio si el gesto es corto. Toca o arrastra sobre las miniaturas para mover la línea amarilla de reproducción. Ajusta los tiradores blancos para recortar las zonas oscuras. El icono de restauración restablece el vídeo.

Al cambiar de vídeo se conservan los ajustes pendientes. Apply guarda todos los cambios de esta vista previa y Cancel los descarta. El recorte recodifica el grupo sin modificar los originales.

**Eliminar el vídeo original** · La papelera roja de la vista previa muestra el nombre, la duración original y el tamaño. Al confirmar se elimina todo el archivo de la tarjeta o del dispositivo de inmediato. Cancelar no deshace esta acción. Para omitirlo, desmárcalo o quítalo de la lista personalizada. Si falta permiso de escritura, vuelve a seleccionar la carpeta o el archivo. No se puede eliminar en modo de solo lectura.

![Deslizamiento y edición en la tira de miniaturas](images/en/trim.png)

### Progreso y notificaciones en segundo plano

[Descargar el APK de prueba del progreso de la unión](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-progress-1/VideoMerger-progress-preview-1.apk)

Una vez iniciada la unión, puedes cambiar de aplicación. Permite las notificaciones para ver el porcentaje total, el nombre del archivo y la etapa actual. Amplía la notificación para ver el motivo de la recodificación o tócala para volver. Mantén la fuente conectada y evita forzar el cierre de la aplicación.

En Daily puedes desplazar toda la zona bajo el panel fijo de progreso. Una marca azul indica el vídeo actual y las miniaturas procesadas se oscurecen. Comprueba el resultado final para confirmar que se guardó el archivo.

![Progreso y miniaturas procesadas con vídeos de ejemplo en un emulador en inglés](images/en/progress.png)

## Resultados y límites

- Los vídeos se guardan en `Movies/VideoMerger/`. Se añade un número para evitar sobrescrituras. Una interrupción puede dejar un archivo parcial.
- Daily solo analiza el primer nivel de la carpeta. Omite archivos que no sean MP4, sin audio o ilegibles. Usa Custom para MP4 con otros nombres.
- Ambos modos admiten resoluciones distintas de 4K. Cada salida requiere dos vídeos como mínimo con audio, los mismos FPS e idéntica resolución después del giro. La unión directa requiere formatos de vídeo y audio compatibles.
- Un recorte o un giro que requiera recodificación hace que se recodifique todo el grupo seleccionado. Comprueba la compatibilidad del audio y reserva espacio libre.
- Si las marcas de tiempo retroceden, conserva los originales. Convierte los clips afectados en copias MP4 compatibles con marcas de tiempo crecientes y vuelve a intentarlo.

<details>
<summary>Nombre y tamaño del archivo tras la unión por día</summary>

![Nombre y tamaño del archivo tras la unión por día](images/en/result.png)

</details>

<details>
<summary><strong>Compilar desde el código fuente</strong></summary>

Instala JDK 17 o posterior, Android SDK 37 y Gradle. Esta versión se compiló con Gradle 9.7.0. Ejecuta los comandos desde la raíz del proyecto. Los APK se guardan en `app/build/outputs/apk/`.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

Para firmar la versión, guarda las propiedades en `~/.gradle/gradle.properties` de tu usuario. No subas claves ni contraseñas al repositorio.

```properties
RELEASE_STORE_FILE=/path/to/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=<store-password>
RELEASE_KEY_ALIAS=<key-alias>
RELEASE_KEY_PASSWORD=<key-password>
```

</details>
