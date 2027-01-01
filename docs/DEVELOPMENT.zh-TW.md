# 影片合併器開發筆記

[回到使用指南](../README.md)

**Package：** `com.videomerger.tablet`<br>
**顯示名稱：** 影片合併器<br>
**版本：** [1.0.5（versionCode 6）](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)<br>
**最低 Android：** 12 / API 31<br>
**compileSdk / targetSdk：** 37<br>
**語言／介面：** Kotlin、Jetpack Compose Material 3、繁體中文、簡體中文、英文、日文<br>
**執行時網路：** 不需要；Manifest 未宣告 `INTERNET`。

## 專案內容

- `app/src/main`：Android Manifest、Compose UI、SAF、MediaStore、MediaExtractor／MediaMuxer 引擎、Foreground Service、設定及資料模型。
- `app/src/test` 包含檔名解析、格式相容性、日期與影片排序、縮圖快取、版面配置與震動等單元測試。
- `gradle/wrapper/gradle-wrapper.properties`：指定 Gradle 9.6.0。
- `gradlew`、`gradlew.bat` 會呼叫本機的 `gradle`。專案未包含 `gradle-wrapper.jar`。
- `BUILD_REPORT.md`：早期開發環境的歷史建置紀錄。

## 主要技術設計

- 來源以 `ACTION_OPEN_DOCUMENT_TREE` / SAF 持續讀取授權；每日分析只掃描第一層。
- 每日分析批次取得檔案清單，僅計算 MP4 進度。來源、檔名、大小和修改時間相符時會重用上次的影片資訊，合併前仍會重新檢查。
- 開發版的 `FilenameRecognizer` 優先比對 Luna Ultra 兩種檔名，再辨識常見日期與時間。日期衝突、日月難以判定或日期無效的檔名交由使用者確認。日期已知、時間缺漏時，選用的影片資訊只會補上時間，未取得時間的檔案排在同日有時間的影片之後，依檔名自然排序。
- 自訂模式依範本順序比對完整檔名，使用者輸入的文字按字面比對。批次測試不讀取影片或備援日期。自動與自訂模式分開儲存兩個備援開關，只有自動模式預設啟用影片內部日期。MP4 內部日期依裝置時區換算。
- 開發版的總進度優先按影片時長加權，缺資料時依來源大小或工作數計算。各工作預留 3% 複檢、96% 寫入或轉碼、1% 完成輸出。旋轉轉碼使用已封裝的時間戳估算進度，最後 5% 的寫入階段依暫存檔複製量計算。總百分比是工作量估計，無法直接代表剩餘時間。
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

**重要限制：** MediaMuxer 不提供回滾已寫入樣本的機制。引擎因此將來源在首次寫入前的錯誤列為可略過；一旦可能已有樣本寫入，則整個輸出會失敗並保留為疑似未完成，不會宣稱成功。不同片段的實際 codec 設定、B-frame 時間戳順序、音訊延遲及裝置 MediaMuxer 行為仍需以實際相機檔案測試；首頁示範使用 Android 15 模擬器與合成影片，實際相機素材的相容性需另行確認。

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
- 掃描完成後預設不勾選。可勾選整個日期，或展開後選擇個別影片。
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
4. 本機 Gradle。v1.0.5 使用 Gradle 9.7.0 建置，儲存庫中的 Wrapper 設定仍指定 9.6.0。
5. 可連線下載 Gradle Plugin、Kotlin Plugin 與 Maven dependencies 的網路。**App 執行時不需要網路，但首次建置需要取得建置工具與依賴套件。**

目前設定版本：

| 元件 | 版本 |
|---|---:|
| Android Gradle Plugin | 9.3.1 |
| Gradle（v1.0.5 建置） | 9.7.0 |
| Compose Compiler Plugin | 2.4.21 |
| Compose BOM | 2026.09.00 |
| Compose Material 3 | 1.5.0 |
| compileSdk / targetSdk | 37 |
| minSdk | 31 |

## Windows 建置步驟

### 1. 確認建置工具

在專案根目錄開啟 PowerShell，確認 Java 與 Gradle 版本，並在 Android Studio 的 SDK Manager 安裝 API 37。

```powershell
java -version
gradle --version
```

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

若要使用官方 Wrapper，可先在本機執行 `gradle wrapper --gradle-version 9.7.0 --distribution-type bin` 產生啟動器與 JAR。以 Android Studio 選擇 `File > Open`，開啟專案根目錄 `VideoMerger-Android`，待 Gradle Sync 完成後再執行測試與 Build。首次 Sync 需要下載依賴套件。

## 真機驗證提醒

- 請先用至少兩段短小、同解析度、同來源設備的 4K MP4 測試，確認每軌時間戳、音訊同步及輸出可播放。
- 再測試大檔案、長時間影片、記憶卡拔除、空間不足、停止工作、程序被終止及重新啟動後 pending 輸出辨識。
- Android 15+ `mediaProcessing` 前景服務受系統時間額度約束，需遵守 `Service.onTimeout()` 終止流程；前景服務不保證程序永不被終止。
- 使用不同 codec、profile、frame rate、音訊格式或時間戳特性的來源片段時，無法保證原生封裝器可無條件串接。本專案不會自動轉碼以掩蓋不相容。

## 安全與簽章

- `VideoMerger-release.jks` 與密碼為私有簽章材料，不可提交至公開版控。
- 請保留至少兩份離線備份，勿提交至公開版控。
- App 執行時不要求網路權限；下載 Gradle、Android Plugin 和 dependencies 是建置階段的網路行為，兩者不同。
