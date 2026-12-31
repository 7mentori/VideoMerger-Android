<div align="center">

# Video Merger

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  **English**  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  [Français](README.fr.md)  ·  [Español](README.es.md)

Turn a card full of MP4 clips into one video per day, or pick your own highlights, reorder them and correct their orientation. Everything runs locally on your Android phone or tablet. Your originals stay untouched.

**[↓ Download APK · v1.0.5](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.5/VideoMerger-v1.0.5.apk)**　 · 　[Release notes and SHA-256](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)　 · 　Android 12+

</div>

![Daily view with dated groups, clip thumbnails and a portrait warning](images/en/daily.png)

_Real screenshots of v1.0.5 running on an Android 15 emulator. The landscape clips are synthetic examples made for this guide._

## Installation and language

1. On Android 12 or later, download **VideoMerger-v1.0.5.apk**. The Source code archives are for developers.
2. Open the APK. If Android asks for installation access, verify the source and allow only the browser or file manager you used. You can revoke access after installation.
3. Under **Settings → Language**, choose English, Traditional Chinese, Simplified Chinese, Japanese or the system default. Allow notifications when prompted so you can follow the merge.

## From memory card to finished video

### Overview and daily merging

Connect the camera or card reader. In **Overview**, choose the **folder that directly contains the MP4 files** and grant read access. Check access status and tap **Scan**. Expand a date, switch between Grid and List, select at least two clips and tap **Start merge**. Dates appear newest first. Reversing the date order leaves each day’s clip order intact. Both filename patterns below work.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

### Custom merge

For other filenames, highlights across several days or non-4K clips, choose **Custom → Add videos**. Enter a name without the extension. Hold and drag clips into position, check the summary and tap **Start custom merge**.

| Overview and daily merging | Custom merge |
| :---: | :---: |
| ![Overview with the source folder, read access and scan totals](images/en/overview.png) | ![Four clips from two dates in the custom merge queue](images/en/custom.png) |

### Playback and rotation

Tap a thumbnail to play, scrub, jump five seconds or switch clips. A red outline and exclamation mark identify portrait clips. Choose left 90°, right 90° or 180° and tap **Apply**. Check for upside-down landscape clips yourself.

> In clip 5 above, the sky is on the right. Tap the thumbnail, choose **Left 90°** and check **Include in merge**. The sky should be at the top before you apply the change.

### Settings and completion alerts

Switch to dark mode or set and test 1–10 tones and vibrations independently. Tones use media volume. Vibration requires compatible hardware. You can also check storage and clear thumbnails without removing original videos.

| Playback and rotation | Settings and completion alerts |
| :---: | :---: |
| ![Clip 5 rotated left by 90° with the playback timeline](images/en/preview.png) | ![Language, dark theme, tones and vibration settings](images/en/settings.png) |

## Output and limits

- Find exports in `Movies/VideoMerger/`. A numeric suffix prevents overwrites. Interrupted jobs may leave partial files.
- Daily scans only the top level of the chosen folder. Non-MP4, silent and unreadable files are skipped. Use Custom for MP4 files with other names.
- Both modes accept resolutions other than 4K. Each output needs at least two clips with audio. Frame rates and resolutions after rotation must match. Direct merging requires compatible audio and video formats.
- Rotating any clip re-encodes the selected videos in that group. Audio formats must still match. Allow extra space, keep the app in the foreground and leave the card connected until the merge finishes.
- If the app reports timestamps going backwards, keep the originals and convert the affected clips to compatible MP4 copies with increasing timestamps before retrying.

<details>
<summary>Completed daily merge showing the filename and output size</summary>

![Completed daily merge showing the filename and output size](images/en/result.png)

</details>

<details>
<summary><strong>Build from source</strong></summary>

Install JDK 17+, Android SDK 37 and Gradle. This release used Gradle 9.7.0. Run these commands from the project root. The APKs appear under `app/build/outputs/apk/`.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

For a signed release, put the following in your user-level `~/.gradle/gradle.properties`. Keep keys and passwords out of version control.

```properties
RELEASE_STORE_FILE=/path/to/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=<store-password>
RELEASE_KEY_ALIAS=<key-alias>
RELEASE_KEY_PASSWORD=<key-password>
```

</details>
