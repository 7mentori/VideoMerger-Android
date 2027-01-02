<div align="center">

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  **English**  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  [Français](README.fr.md)  ·  [Español](README.es.md)

<img src="screenshots/video-merger.svg" width="92" alt="Video Merger">

# Video Merger

Turn a camera card full of MP4s into one video per day. Pick highlights across dates, reorder and trim them offline on your phone or tablet.

[![Latest release](https://img.shields.io/github/v/release/7mentori/VideoMerger-Android?display_name=tag&style=flat-square&color=165dcc)](https://github.com/7mentori/VideoMerger-Android/releases/latest) [![Total downloads](https://img.shields.io/github/downloads/7mentori/VideoMerger-Android/total?style=flat-square&color=087769)](https://github.com/7mentori/VideoMerger-Android/releases)

**[↓ Download stable APK · v1.0.6](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.6/VideoMerger-v1.0.6.apk)**　 · 　[Release notes](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.6)　 · 　[All releases](https://github.com/7mentori/VideoMerger-Android/releases)

Android 12+ · API 31+ · 50.6 MiB

</div>

<p align="center">
  <img src="screenshots/android-en-overview.png" width="250" alt="Scan a folder">
  <img src="screenshots/android-en-daily.png" width="250" alt="Select clips">
  <img src="screenshots/android-en-preview.png" width="250" alt="Check orientation">
</p>

<p align="center"><strong>Scan a folder　→　Select clips　→　Check orientation</strong><br><em>Screenshots from an Android 15 emulator using synthetic landscape clips.</em></p>

[Quick start](#guide) · [Preview and trim](#edit) · [Filename rules](#rules) · [Merge progress](#progress) · [FAQ](#faq) · [Architecture and build](#build) · [Full changelog](#history)

## Installation and language

1. On Android 12 or later, download **VideoMerger-v1.0.6.apk**. The Source code archives are for developers.
2. Open the APK. If Android asks for installation access, verify the source and allow only the browser or file manager you used. You can revoke access after installation.
3. Under **Settings → Language**, choose English, Traditional Chinese, Simplified Chinese, Japanese or the system default. Allow notifications when prompted so you can follow the merge.

> Install over the official v1.0.5 release without uninstalling it. The preview app has separate settings and folder permissions.

One APK for phones and tablets. No CPU architecture selection is needed. `arm64-v8a` · `armeabi-v7a` · `x86` · `x86_64`

<details>
<summary>SHA-256 · VideoMerger-v1.0.6.apk</summary>

`463a71f63a42763dfb5e310e2825f59f8a51240a59cded979b53bac613d20f79`

</details>

<a id="guide"></a>

## Quick start

### Overview and daily merging

Connect the camera or card reader. In **Overview**, choose the **folder that directly contains the MP4 files** and grant read access. Check access status and tap **Scan**. Expand a date, switch between Grid and List, select at least two clips and tap **Start merge**. Dates appear newest first. Reversing the date order leaves each day’s clip order intact. Both filename patterns below work.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

Select the first two clips from December 17 and tap **Start merge**. Look for `VideoMerger_2026-12-17.mp4` in `Movies/VideoMerger/`. To include December 18 in the same file, use Custom.

### Custom merge

For other filenames, highlights across several days or non-4K clips, choose **Custom → Add videos**. Enter a name without the extension. Hold and drag clips into position, check the summary and tap **Start custom merge**.

| Overview and daily merging | Custom merge |
| :---: | :---: |
| ![Overview with the source folder, read access and scan totals](images/en/overview.png) | ![Four clips from two dates in the custom merge queue](images/en/custom.png) |

<a id="edit"></a>

## Preview and trim

Tap a thumbnail to play the clip or skip five seconds in either direction. Check clips marked with a red border and an exclamation mark. Keep the correction, restore the original orientation, turn 90° left or right, or rotate 180°. Tap **Apply** to confirm.

> In clip 5 above, the sky is on the right. Tap the thumbnail, choose **Left 90°** and check **Include in merge**. The sky should be at the top before you apply the change.

### Orientation

Daily marks rotated or portrait clips in red. Previews honor the file rotation. When an unrotated landscape clip with the same pixel dimensions exists on the same day, Daily cancels 90° or 270° tags that turn landscape pixels upright into portrait. This can misidentify intentional portrait shots. Choose Original to restore the tag. A 180° tag is applied once. Verify clips without rotation data visually.

Tap a thumbnail → ⓘ → Copy details to compare pixel dimensions, two Android rotation readings and the preview. Check the filename and date before sharing.

Compatible tracks with the same resulting rotation can merge directly. Mixed angles require re-encoding. The Android 15 emulator below shows synthetic clips.

<p align="center">
  <img src="images/en/angle.png" width="410" alt="Orientation">
  <img src="images/en/preview.png" width="410" alt="Playback and rotation">
</p>

### Swipe and edit on the filmstrip

Open a clip in Daily or Custom. Swipe left for the next video or right for the previous one. The preview follows your finger and snaps back on a short drag. Tap or drag on the filmstrip to seek. The yellow line shows the playhead. Move the white handles to trim away the shaded parts. The restore icon resets this clip.

Swiping keeps pending edits. Apply saves all edits from this preview and Cancel discards them. Trimming re-encodes the group and leaves the originals untouched.

<p align="center">
  <img src="images/en/trim.png" width="690" alt="Swipe and edit on the filmstrip">
</p>

> [!WARNING]
> **Delete original video** · The red bin in the preview shows the filename, original duration and size. Confirming immediately deletes the entire file on the card or device. Cancel cannot undo it. To skip a clip, uncheck it or remove it from the custom list. Reselect the folder or file if write access is missing after updating. Read-only devices cannot delete files.

<a id="rules"></a>

## Filename rules

Open **Settings → Filename recognition → Configure and test**. Automatic mode accepts names with dates like `20261228_114234` or `2026-12-28`. MP4 metadata fills missing dates or times. Modification dates are opt-in. Invalid or conflicting dates are flagged for review.

For custom rules, add a template and use the folder icon to pick a sample. Assign fields and choose **Generate pattern**, or type the example below. `*` skips text, `?` skips one character and `{N}` captures a sequence number.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

Save, enable and order templates. The first valid match wins. **Test folder filenames** reads names only. Apply and rescan to regroup without renaming originals. Overall progress includes work within each day, weighted by duration, then file size or job count when necessary.

<p align="center">
  <img src="images/en/rules.png" width="410" alt="Filename recognition and progress">
  <img src="images/en/settings.png" width="410" alt="Settings and completion alerts">
</p>

### Settings and completion alerts

Switch to dark mode or set and test 1–10 tones and vibrations independently. Tones use media volume. Vibration requires compatible hardware. You can also check storage and clear thumbnails without removing original videos.

<a id="progress"></a>

## Merge progress

In Daily, scroll the whole page below the fixed progress card. A blue badge marks the current clip and processed thumbnails dim. Check the final result to confirm the file was saved.

Find exports in `Movies/VideoMerger/`. A numeric suffix prevents overwrites. Interrupted jobs may leave partial files.

<p align="center">
  <img src="images/en/progress.png" width="410" alt="Merge progress and background notifications">
  <img src="images/en/result.png" width="410" alt="Completed daily merge showing the filename and output size">
</p>

[View the background notification on Android 15 (Traditional Chinese)](images/zh-TW/notification.png)

<a id="faq"></a>

## FAQ

### Why is a clip missing?

Daily scans only the top level of the chosen folder. Non-MP4, silent and unreadable files are skipped. Use Custom for MP4 files with other names.

### Why is merging unavailable?

Both modes accept resolutions other than 4K. Each output needs at least two clips with audio. Frame rates and resolutions after rotation must match. Direct merging requires compatible audio and video formats.

### Why does trimming one clip re-encode the whole group?

Each output shares one display orientation. Trimming or rotating the actual frames sends all selected clips through the same encoder. Check audio compatibility and allow extra space for temporary files.

### Can I switch apps while merging?

Once merging starts, you can switch apps. Allow notifications to see the overall percentage, filename and processing stage. Expand the notification for the encoding reason or tap it to return. Keep the source connected and avoid force-stopping the app.

### How do I fix timestamps going backwards?

If the app reports timestamps going backwards, keep the originals and convert the affected clips to compatible MP4 copies with increasing timestamps before retrying.

<a id="build"></a>

## Architecture and build

The Kotlin app uses Jetpack Compose for the UI, SAF to read authorized folders and MediaStore for exports. MediaExtractor and MediaMuxer copy compatible tracks directly. Media3 Transformer re-encodes video for trims, manual rotations or mixed output orientations. A foreground service runs the merge and updates notifications.

Install JDK 17+, Android SDK 37 and Gradle. This release used Gradle 9.7.0. Run these commands from the project root. The APKs appear under `app/build/outputs/apk/`.

The launcher scripts call an installed Gradle executable. The repository does not bundle the wrapper JAR. Debug builds have a separate application ID ending in `.debug`.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

For a signed release, put the following in your user-level `~/.gradle/gradle.properties`. Keep keys and passwords out of version control.

`RELEASE_STORE_FILE` · `RELEASE_STORE_PASSWORD` · `RELEASE_KEY_ALIAS` · `RELEASE_KEY_PASSWORD`

<a id="history"></a>

## New in v1.0.6

- Detect recording dates or define filename rules
- Correct orientation using MP4 metadata and adjust it manually
- Swipe between clips and trim on the filmstrip
- Follow progress, filenames and encoding reasons in notifications

[Full changelog](../CHANGELOG.md) · [All releases](https://github.com/7mentori/VideoMerger-Android/releases)

## Credits and license

Repository maintainer · [7mentori](https://github.com/7mentori/VideoMerger-Android)

The repository lists no separate author or license terms.
