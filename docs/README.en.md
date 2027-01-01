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

### Development build · Filename recognition and progress

These features are available in builds from current source, after v1.0.5.

Open **Settings → Filename recognition → Configure and test**. Automatic mode accepts names with dates like `20261228_114234` or `2026-12-28`. MP4 metadata fills missing dates or times. Modification dates are opt-in. Invalid or conflicting dates are flagged for review.

For custom rules, add a template and use the folder icon to pick a sample. Assign fields and choose **Generate pattern**, or type the example below. `*` skips text, `?` skips one character and `{N}` captures a sequence number.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

Save, enable and order templates. The first valid match wins. **Test folder filenames** reads names only. Apply and rescan to regroup without renaming originals. Overall progress includes work within each day, weighted by duration, then file size or job count when necessary.

![Development build · Filename recognition and progress](images/en/rules.png)

### Development build · Orientation

[Download the orientation preview APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-rotation-1/VideoMerger-rotation-preview-1.apk)

Daily marks rotated or portrait clips in red. Previews honor the file rotation. When an unrotated landscape clip with the same pixel dimensions exists on the same day, Daily cancels 90° or 270° tags that turn landscape pixels upright into portrait. This can misidentify intentional portrait shots. Choose Original to restore the tag. A 180° tag is applied once. Verify clips without rotation data visually.

Tap a thumbnail → ⓘ → Copy details to compare pixel dimensions, two Android rotation readings and the preview. Check the filename and date before sharing.

Compatible tracks with the same resulting rotation can merge directly. Mixed angles require re-encoding. The Android 15 emulator below shows synthetic clips.

![Development build · Orientation](images/en/angle.png)

### Swipe and edit on the filmstrip

[Download the timeline preview APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-timeline-1/VideoMerger-timeline-preview-1.apk)

Open a clip in Daily or Custom. Swipe left for the next video or right for the previous one. The preview follows your finger and snaps back on a short drag. Tap or drag on the filmstrip to seek. The yellow line shows the playhead. Move the white handles to trim away the shaded parts. The restore icon resets this clip.

Swiping keeps pending edits. Apply saves all edits from this preview and Cancel discards them. Trimming re-encodes the group and leaves the originals untouched.

**Delete original video** · The red bin in the preview shows the filename, original duration and size. Confirming immediately deletes the entire file on the card or device. Cancel cannot undo it. To skip a clip, uncheck it or remove it from the custom list. Reselect the folder or file if write access is missing after updating. Read-only devices cannot delete files.

![Swipe and edit on the filmstrip](images/en/trim.png)

### Merge progress and background notifications

[Download the merge progress preview APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-progress-1/VideoMerger-progress-preview-1.apk)

Once merging starts, you can switch apps. Allow notifications to see the overall percentage, filename and processing stage. Expand the notification for the encoding reason or tap it to return. Keep the source connected and avoid force-stopping the app.

In Daily, scroll the whole page below the fixed progress card. A blue badge marks the current clip and processed thumbnails dim. Check the final result to confirm the file was saved.

![Merge progress and processed thumbnails with demo clips on an emulator](images/en/progress.png)

## Output and limits

- Find exports in `Movies/VideoMerger/`. A numeric suffix prevents overwrites. Interrupted jobs may leave partial files.
- Daily scans only the top level of the chosen folder. Non-MP4, silent and unreadable files are skipped. Use Custom for MP4 files with other names.
- Both modes accept resolutions other than 4K. Each output needs at least two clips with audio. Frame rates and resolutions after rotation must match. Direct merging requires compatible audio and video formats.
- Trimming or rotating a clip that requires encoding re-encodes the selected group. Audio formats must match. Allow extra space.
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
