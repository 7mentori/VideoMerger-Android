# 影片合併器 · Video Merger · 视频合并器 · 動画結合

[繁體中文](#zh-hant) · [简体中文](#zh-hans) · [English](#english) · [日本語](#japanese)

**Android 12+ · v1.0.5 · versionCode 6**<br>
[下載 APK · 下载 APK · Download APK · APK をダウンロード](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.5/VideoMerger-v1.0.5.apk) · [GitHub Release](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)

<a id="zh-hant"></a>

## 繁體中文

在 Android 手機或平板上將相機的 MP4 依拍攝日期合併，或自行挑選片段、調整順序。影片在裝置上處理，原始檔案保持不變。

**設定 → 語言** 可選繁體中文、簡體中文、英文或日文。預設跟隨系統，未支援的語言使用英文。Android 13 以上也可從系統的應用程式語言設定切換。更新正式版會保留偏好設定和既有的來源資料夾授權。

1. **每日合併**　在「總覽」選擇來源資料夾，確認存取狀態後按「開始分析」。只掃描該層的 MP4，支援 `VID_20261107_123456_001.mp4` 和 `VID_20261107_123456_00_001.mp4`。最新日期預設在前，按日期清單右側按鈕即可反轉順序。
2. **自訂合併**　用「加入影片」選取 MP4，輸入輸出檔名，無須加副檔名。可使用其他檔名和非 4K 的影片。
3. **預覽與排序**　切換清單或縮圖，點影片可播放、拖動進度條或跳轉 5 秒。紅框與驚嘆號提示直式影片，請確認方向，選擇左轉 90°、右轉 90° 或旋轉 180° 後按「套用」。長按拖曳可改變合併順序。
4. **輸出**　每組至少須有兩部含音訊的影片，旋轉後的解析度和 FPS 必須相同。未旋轉時直接封裝相容的影音軌。旋轉會重新編碼整組影像，請預留暫存空間，音訊格式仍須相容。成品存放在 `Movies/VideoMerger/`，重名時自動加序號。

請保持記憶卡連線並讓 App 留在前景。設定頁可清除縮圖快取，也可分別設定完成提示音與震動各 1 到 10 次。詳見[建置與技術說明](#development)。

<a id="zh-hans"></a>

## 简体中文

在 Android 手机或平板上按拍摄日期合并相机 MP4，也可以自己选择视频并排序。所有处理均在本机完成，原文件保持不变。

在**设置 → 语言**中选择简体中文、繁体中文、英语或日语。默认跟随系统，其他语言默认使用英语。Android 13 及以上也可从系统的应用语言设置中切换。更新正式版会保留偏好设置和源文件夹授权。

1. **每日合并**　在“总览”中选择源文件夹，确认访问状态后点击“开始扫描”。只扫描该目录第一层的 MP4，支持 `VID_20261107_123456_001.mp4` 和 `VID_20261107_123456_00_001.mp4`。日期列表默认最新在前，点击右侧按钮可反向排序。未变化的视频会复用扫描信息，合并前会重新检查。
2. **自定义合并**　点击“添加视频”选择 MP4，输入不含扩展名的输出文件名。支持其他文件名和非 4K 视频。
3. **预览和排序**　可切换列表和缩略图。点击视频可播放、拖动进度条或前后跳转 5 秒。红框和感叹号提示竖屏视频。确认方向后选择左转 90°、右转 90° 或旋转 180°，点击“应用”。长按拖动可调整顺序。
4. **输出**　每组至少需要两个含音频的视频，旋转后的分辨率和帧率必须相同。未旋转时直接封装兼容的音视频轨。旋转会重新编码整组视频，需要额外临时空间，音频格式仍须兼容。成品保存在 `Movies/VideoMerger/`，同名时自动添加序号。

合并期间请保持存储卡连接并让应用在前台运行。设置中可以清除缩略图缓存，提示音和振动可分别设置 1 到 10 次。中断的文件不会作为成品发布。

**构建**　安装 JDK 17 以上版本、Android SDK 37 和 Gradle。本版使用 Gradle 9.7.0。运行[构建命令](#commands)执行测试并生成 APK。正式版的签名信息请保存在用户级 Gradle 配置中，不要提交密钥或密码。

<a id="english"></a>

## English

Merge camera MP4 clips by recording date on an Android phone or tablet, or choose individual clips and arrange them yourself. Processing stays on the device and leaves the originals untouched.

Open **Settings → Language** to select English, Traditional Chinese, Simplified Chinese or Japanese. The app follows the system by default and falls back to English. Android 13 and later also support switching from system app language settings. Updating the release build keeps your preferences and existing folder permission.

1. **Daily** — In Overview, choose a source folder, check access and tap Scan. Only top-level MP4 files are scanned. Both `VID_20261107_123456_001.mp4` and `VID_20261107_123456_00_001.mp4` are supported. Dates appear newest first. Tap the sort button to reverse them. Metadata for unchanged videos is reused and checked again before merging.
2. **Custom** — Tap Add videos and enter an output name without the extension. Other filenames and resolutions below 4K are supported.
3. **Preview and reorder** — Switch between List and Grid. Tap a clip to play, seek or skip five seconds. A red border and an exclamation mark flag portrait footage. Choose left 90°, right 90° or 180° and tap Apply. Hold and drag a clip to change its position.
4. **Export** — Each output needs at least two clips with audio, matching frame rates and matching resolutions after rotation. Compatible tracks are copied directly when no rotation is selected. Rotation re-encodes every selected video in the group and requires temporary space. Audio formats must still match. Find finished files in `Movies/VideoMerger/`. A numeric suffix prevents overwriting earlier exports.

Keep storage connected and the app in the foreground until the merge finishes. In Settings you can clear thumbnails and set sound and vibration counts separately from 1 to 10. Interrupted exports are not published as completed videos.

**Build** — Install JDK 17+, Android SDK 37 and Gradle. This release was built with Gradle 9.7.0. Run the [build commands](#commands) to test and package the APK. Keep signing properties in your user-level Gradle configuration. Never commit keys or passwords.

<a id="japanese"></a>

## 日本語

Android スマートフォンやタブレットで、カメラの MP4 を撮影日ごとに結合できます。好きな動画を選んで並べ替えることもできます。処理は端末内で行い、元の動画は変更しません。

**設定 → 言語** で日本語、繁体字中国語、簡体字中国語、英語を選べます。初期設定はシステムの言語です。未対応の言語では英語で表示します。Android 13 以降では端末のアプリ言語設定からも変更できます。正式版の更新時には設定とフォルダのアクセス権を保持します。

1. **日別結合**　「概要」で元のフォルダを選び、アクセス状況を確認して「スキャン開始」をタップします。フォルダ直下の MP4 が対象です。`VID_20261107_123456_001.mp4` と `VID_20261107_123456_00_001.mp4` に対応しています。初期表示は新しい順です。日付一覧の右側のボタンで順序を切り替えられます。変更のない動画の情報は再利用し、結合前に再確認します。
2. **カスタム**　「動画を追加」で MP4 を選び、拡張子を除いた出力名を入力します。別のファイル名や 4K 以外の解像度にも対応しています。
3. **プレビューと並べ替え**　リストとサムネイルを切り替えられます。動画をタップして再生し、シークバーや 5 秒送り・戻しで内容を確認できます。赤枠と感嘆符は縦動画の目印です。左右 90° または 180° の回転を選び「適用」をタップします。長押ししてドラッグすると結合順を変更できます。
4. **出力**　音声付き動画が 2 本以上必要です。回転後の解像度とフレームレートをそろえてください。回転しない場合は互換性のあるトラックをそのままコピーします。回転すると同じグループの映像をすべて再エンコードするため、一時領域が必要です。音声形式もそろえてください。保存先は `Movies/VideoMerger/` です。同名のファイルがある場合は連番を付けます。

結合が終わるまでカードを取り外さず、アプリを開いたままにしてください。設定ではサムネイルの削除や、完了音と振動の回数をそれぞれ 1～10 回に設定できます。中断した出力は完成した動画として公開しません。

**ビルド**　JDK 17 以上、Android SDK 37、Gradle を用意してください。この版では Gradle 9.7.0 を使用しました。[ビルドコマンド](#commands)でテストと APK の作成を実行できます。署名情報はユーザーの Gradle 設定に保存し、鍵やパスワードはコミットしないでください。

<a id="commands"></a>

## 建置命令 · 构建命令 · Build commands · ビルドコマンド

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

| APK | Path |
| --- | --- |
| Debug | `app/build/outputs/apk/debug/app-debug.apk` |
| Release | `app/build/outputs/apk/release/app-release.apk` |

`~/.gradle/gradle.properties` · `%USERPROFILE%\.gradle\gradle.properties`

```properties
RELEASE_STORE_FILE=/path/to/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=<store-password>
RELEASE_KEY_ALIAS=<key-alias>
RELEASE_KEY_PASSWORD=<key-password>
```

<a id="development"></a>

## 技術說明（繁體中文）

**Package：** `com.videomerger.tablet`  
**顯示名稱：** 影片合併器  
**版本：** [1.0.5（versionCode 6）](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)<br>
**最低 Android：** 12 / API 31  
**compileSdk / targetSdk：** 37  
**語言／介面：** Kotlin、Jetpack Compose Material 3、繁體中文、簡體中文、英文、日文<br>
**執行時網路：** 不需要；Manifest 未宣告 `INTERNET`。

## 專案內容

- `app/src/main`：Android Manifest、Compose UI、SAF、MediaStore、MediaExtractor／MediaMuxer 引擎、Foreground Service、設定及資料模型。
- `app/src/test` 包含檔名解析、格式相容性、日期與影片排序、縮圖快取、版面配置與震動等單元測試。
- `gradle/wrapper/gradle-wrapper.properties`：指定 Gradle 9.6.0。
- `gradlew`、`gradlew.bat`：本交付環境的啟動檢查腳本。**這兩個是要求本機已安裝 Gradle 的 bootstrap 腳本，不是官方 Gradle Wrapper 啟動器**；因環境無法下載 Wrapper JAR，本 ZIP 未包含 `gradle-wrapper.jar`。
- `BUILD_REPORT.md`：早期開發環境的歷史建置紀錄。

## 主要技術設計

- 來源以 `ACTION_OPEN_DOCUMENT_TREE` / SAF 持續讀取授權；每日分析只掃描第一層。
- 每日分析批次取得檔案清單，僅計算 MP4 進度。來源、檔名、大小和修改時間相符時會重用上次的影片資訊，合併前仍會重新檢查。
- 完成提示音與震動可獨立設定 1 到 10 次，提示音使用媒體音量。
- 在總覽選擇來源資料夾、確認存取狀態，按「開始分析」即可前往每日合併。
- 每日合併預設最新日期在前，可切換為最舊在前。展開日期預設顯示縮圖，日期排序不影響當天影片的合併順序。
- 自訂合併可多選 MP4，初始順序依系統回傳結果。每日與自訂合併都能切換清單與縮圖，長按拖曳調整影片順序。
- 點開預覽可播放影片、拖曳進度條、切換前後片段，並設定左轉 90°、右轉 90° 或旋轉 180°。
- 縮圖會快取以減少重複讀取，設定頁可查看及清除縮圖快取。
- 合併引擎使用 `MediaExtractor` + `MediaMuxer`，以串流樣本方式寫入；輸出直接建立於 MediaStore `Movies/VideoMerger/`，先設 `IS_PENDING=1`，完成後才發布。
- 每個輸出名稱均先查詢既有名稱並增加序號，避免覆寫。
- 中斷或寫入錯誤時不發布半成品；MediaStore pending 項目及本機小型索引供下次開啟後辨識為疑似未完成。
- Android 15 以上採 `mediaProcessing` FGS；Android 14 採 `specialUse` subtype fallback；舊版使用當時可用的前景服務方式。服務通知提供停止動作。

**重要限制：** MediaMuxer 不提供回滾已寫入樣本的機制。引擎因此將來源在首次寫入前的錯誤列為可略過；一旦可能已有樣本寫入，則整個輸出會失敗並保留為疑似未完成，不會宣稱成功。不同片段的實際 codec 設定、B-frame 時間戳順序、音訊延遲及裝置 MediaMuxer 行為仍需以實際相機檔案測試；目前沒有使用者提供的 Luna Ultra MP4 素材，不能宣稱已完成相機素材驗證。

## 影片合併規則

未選擇旋轉時採用直接串流複製（Stream Copy）。選擇旋轉時，會以 Media3 重新編碼該日期或自訂清單的全部選取影片，需要額外時間和暫存空間，原始檔案保持不變。

### 支援格式

- 每日與自訂合併都不限 4K。同一輸出中的影片在旋轉後須有相同解析度。
- 支援 30 FPS、60 FPS 等影格率，同一輸出中的影片須有一致的影格率。
- 直接合併時須有相容的影音編碼設定。選擇旋轉時會重新編碼影像，音訊格式仍須一致。
- 若來源影片缺少必要的格式資訊，導致無法確認相容性，也可能拒絕合併。

### 每日合併

- 只分析來源資料夾第一層的 MP4 檔案，副檔名不區分大小寫。
- `.LRV` 及其他非 MP4 檔案會直接忽略，不列入異常檔案。
- 檔名不符合指定格式、無法讀取或缺少必要影片資訊的 MP4，會列出檔名及異常原因。
- 缺少音訊軌道的影片依既有規則標示為「已跳過－無音訊」。
- 每個日期獨立判斷影片 FPS；同一天的影片 FPS 必須一致，若不一致，該日期無法合併。
- 不同日期可以使用不同 FPS，不會因為日期之間 FPS 不同而互相影響。
- 每個日期預設選取符合條件的影片，使用者可以展開日期，自行勾選或取消個別影片。
- 日期收合或重新展開時，會保留目前的影片選取狀態。
- 每個日期至少需要選取兩部影片才能進行合併。
- 日期的選取數量及預估檔案大小會依照目前勾選的影片動態更新。

### 格式檢查

每次合併前，程式會檢查該次合併工作中來源影片的格式資訊。

若同一批影片的格式不相容，程式會顯示原因並停止該次合併。

旋轉功能不會自動調整不同影片的 FPS 或縮放至相同解析度。

### 音訊處理

- 沒有音訊軌道的影片依既有規則略過。
- 有音訊軌道的影片才會納入合併。
- 納入合併的影片必須符合相同的影音格式相容性要求。

## 建置環境

建議先安裝：

1. Android Studio 具備 Android 17 / API 37 SDK 支援的版本。
2. JDK 17 或更新版本（本次執行環境的 Java 為 21）。
3. Android SDK Platform API 37，以及 Android SDK Build-Tools（由 Android Studio SDK Manager 安裝）。
4. Gradle 9.6.0（首次產生官方 Wrapper 時需要本機 Gradle）。
5. 可連線下載 Gradle Plugin、Kotlin Plugin 與 Maven dependencies 的網路。**App 執行時不需要網路，但首次建置需要取得建置工具與依賴套件。**

目前設定版本：

| 元件 | 版本 |
|---|---:|
| Android Gradle Plugin | 9.3.1 |
| Gradle | 9.6.0 |
| Kotlin / Compose Compiler Plugin | 2.4.21 |
| Compose BOM | 2026.09.00 |
| Compose Material 3 | 1.5.0 |
| compileSdk / targetSdk | 37 |
| minSdk | 31 |

AGP 9 預設內建 Kotlin；本專案為使用獨立 Kotlin 2.4.21 plugin，設定 `android.builtInKotlin=false`。這是 AGP 9 的相容切換設定，未來升級至 AGP 10 前需再遷移。

API 37 在本文件日期的 Android SDK 文件中仍列為 Preview 平台。若需以 API 37 編譯，請使用支援該 SDK 的 Android Studio，並透過 SDK Manager 安裝相應平台；不要把 API 37 Preview 誤認為已正式穩定發布的 Android 平台。

## Windows 建置步驟

### 1. 產生真正的 Gradle Wrapper

在已安裝 Gradle 9.6.0 並可連線下載 Gradle Plugin 的 PowerShell 中，進入專案根目錄：

```powershell
gradle wrapper --gradle-version 9.6.0 --distribution-type bin
```

此命令應產生 `gradlew`、`gradlew.bat` 和 `gradle/wrapper/gradle-wrapper.jar`。請確認 `gradle-wrapper.jar` 已出現；本 ZIP 附的 bootstrap 腳本不等同官方 Wrapper。

### 2. 設定 Release 簽章

Release 使用本機 keystore：`VideoMerger-release.jks`。請把它保存到安全且長期不會移動的位置，不要上傳 GitHub，也不要放進專案 ZIP。

建議將以下屬性放在使用者層級的 `%USERPROFILE%\.gradle\gradle.properties`（不是公開專案檔）。將路徑改成 keystore 真正存放位置：

```properties
RELEASE_STORE_FILE=C:/Users/你的帳號/secure/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=請填入Keystore密碼
RELEASE_KEY_ALIAS=videomerger-release
RELEASE_KEY_PASSWORD=請填入Key密碼
```

若沒有設定這四個屬性，`release` variant 將不會套用本機簽章設定。請妥善備份 `.jks` 及密碼；未來更新同一 Package Name 的 App 必須使用同一把簽章金鑰，遺失後不能用新金鑰直接覆蓋更新既有安裝。

### 3. 編譯與測試

```powershell
.\gradlew.bat clean
.\gradlew.bat test
.\gradlew.bat lint
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```

成功後 APK 預期路徑：

- Debug：`app\build\outputs\apk\debug\app-debug.apk`
- Release：`app\build\outputs\apk\release\app-release.apk`

完成後可將 Release APK 改名為 `VideoMerger-release.apk`。

### 4. Android Studio 開啟

在產生真正 Wrapper 後，以 Android Studio 選擇 `File > Open`，開啟專案根目錄 `VideoMerger-Android`，待 Gradle Sync 完成後再執行測試與 Build。首次 Sync 需要下載依賴套件。

## 真機驗證提醒

- 請先用至少兩段短小、同解析度、同來源設備的 4K MP4 測試，確認每軌時間戳、音訊同步及輸出可播放。
- 再測試大檔案、長時間影片、記憶卡拔除、空間不足、停止工作、程序被終止及重新啟動後 pending 輸出辨識。
- Android 15+ `mediaProcessing` 前景服務受系統時間額度約束，需遵守 `Service.onTimeout()` 終止流程；前景服務不保證程序永不被終止。
- 使用不同 codec、profile、frame rate、音訊格式或時間戳特性的來源片段時，無法保證原生封裝器可無條件串接。本專案不會自動轉碼以掩蓋不相容。

## 安全與簽章

- `VideoMerger-release.jks` 與密碼為私有簽章材料，不可提交至公開版控。
- 請保留至少兩份離線備份，勿提交至公開版控。
- App 執行時不要求網路權限；下載 Gradle、Android Plugin 和 dependencies 是建置階段的網路行為，兩者不同。
