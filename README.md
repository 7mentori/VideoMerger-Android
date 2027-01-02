<div align="center">

**繁體中文**  ·  [简体中文](docs/README.zh-CN.md)  ·  [English](docs/README.en.md)  ·  [日本語](docs/README.ja.md)  ·  [한국어](docs/README.ko.md)  ·  [Français](docs/README.fr.md)  ·  [Español](docs/README.es.md)

<img src="docs/screenshots/video-merger.svg" width="92" alt="影片合併器 · Video Merger">

# 影片合併器 · Video Merger

把相機或 SD 卡裡的 MP4 按日期合成影片，也能跨日挑片、排序和裁切。手機或平板即可離線完成。

[![最新版](https://img.shields.io/github/v/release/7mentori/VideoMerger-Android?display_name=tag&style=flat-square&color=165dcc)](https://github.com/7mentori/VideoMerger-Android/releases/latest) [![累計下載](https://img.shields.io/github/downloads/7mentori/VideoMerger-Android/total?style=flat-square&color=087769)](https://github.com/7mentori/VideoMerger-Android/releases)

**[↓ 下載正式版 APK · v1.0.6](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.6/VideoMerger-v1.0.6.apk)**　 · 　[版本說明](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.6)　 · 　[所有版本](https://github.com/7mentori/VideoMerger-Android/releases)

Android 12+ · API 31+ · 50.6 MiB

</div>

<p align="center">
  <img src="docs/screenshots/android-zh-tw-overview.png" width="250" alt="掃描來源">
  <img src="docs/screenshots/android-zh-tw-daily.png" width="250" alt="選取影片">
  <img src="docs/screenshots/android-zh-tw-preview.png" width="250" alt="檢查方向">
</p>

<p align="center"><strong>掃描來源　→　選取影片　→　檢查方向</strong><br><em>畫面取自 Android 15 模擬器，使用合成的風景短片示範。</em></p>

[快速上手](#guide) · [預覽與裁切](#edit) · [檔名規則](#rules) · [合併進度](#progress) · [常見問題](#faq) · [架構與建置](#build) · [完整版本紀錄](#history)

## 安裝與語言

1. 使用 Android 12 以上裝置，下載 **VideoMerger-v1.0.6.apk**。GitHub 的 Source code 壓縮檔供開發使用。
2. 開啟 APK。若系統要求安裝權限，核對下載來源後只允許這次使用的瀏覽器或檔案管理員，安裝後可關閉權限。
3. 開啟「設定 → 語言」，可選繁體中文、簡體中文、英文、日文或跟隨系統。合併前若收到通知權限提示，請允許顯示進度。

> 已安裝 v1.0.5 正式版可直接更新，毋須先解除安裝。測試版是獨立的 App，設定與資料夾授權分開保存。

適用手機與平板，單一 APK，無需選擇處理器架構。 `arm64-v8a` · `armeabi-v7a` · `x86` · `x86_64`

<details>
<summary>SHA-256 · VideoMerger-v1.0.6.apk</summary>

`463a71f63a42763dfb5e310e2825f59f8a51240a59cded979b53bac613d20f79`

</details>

<a id="guide"></a>

## 快速上手

### 總覽與每日合併

連接相機或讀卡機，在「總覽」選取**直接放有 MP4 的資料夾**並允許讀取。確認存取狀態後按「開始分析」。展開日期，切換縮圖或清單，勾選至少兩部影片後按「開始合併」。日期預設最新在前，切換日期排序不會改變當天的影片順序。以下是可直接辨識的檔名範例。

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

選取範例中 12 月 17 日的前兩部影片，按「開始合併」。完成後到 `Movies/VideoMerger/` 查看 `VideoMerger_2026-12-17.mp4`。若要把 18 日的素材也放進同一個檔案，請改用自訂合併。

### 自訂合併

其他檔名、跨日精選或非 4K 素材都可以在「自訂合併」按「加入影片」。輸出檔名不必加副檔名。長按影片拖曳調整先後，確認清單摘要後按「開始自訂合併」。

| 總覽與每日合併 | 自訂合併 |
| :---: | :---: |
| ![總覽中的來源資料夾、存取狀態與分析結果](docs/images/zh-TW/overview.png) | ![自訂合併中依序排列的四部跨日影片](docs/images/zh-TW/custom.png) |

<a id="edit"></a>

## 預覽與裁切

點縮圖開啟預覽，播放影片或前後跳轉 5 秒。紅框與驚嘆號表示這部影片需要檢查方向。確認畫面後，可保留自動校正、選擇原始方向、左轉或右轉 90°，也可以旋轉 180°。按「套用」確認。

> 範例中，第 5 部影片的天空在右邊。點開影片，選「左轉 90°」，勾選「加入合併」，確認天空回到上方再套用。

### 影片方向檢查

每日合併用紅框標記帶旋轉資訊或顯示為直式的片段。預覽已套用檔案角度。若同日有相同像素尺寸、未旋轉的橫拍片，系統會自動抵銷把橫式標成直式的 90° 或 270° 標記。真正的直拍片可能被誤判，可選原始方向還原。180° 依檔案標記顯示，沒有角度資訊時請目視確認。

點縮圖 → ⓘ → 複製資訊，對照原始尺寸、兩個 Android 讀值與套用後的方向。分享前請確認檔名和日期可以公開。

若校正後的角度一致且影音格式相容，可直接合併。不同角度混合時會重新編碼。下圖為 Android 15 模擬器上的合成測試影片。

<p align="center">
  <img src="docs/images/zh-TW/angle.png" width="410" alt="影片方向檢查">
  <img src="docs/images/zh-TW/preview.png" width="410" alt="播放與旋轉預覽">
</p>

### 滑動預覽與縮圖時間軸

在「每日合併」或「自訂合併」點開影片，向左滑看下一部、向右滑回上一部。影片會跟著手指移動，滑動距離不足時會回彈。點選或拖動縮圖時間軸可跳轉播放位置，黃線表示目前位置。拖曳兩端白色把手調整保留範圍，暗色區域會裁掉。按右側還原圖示可恢復完整片長。

滑動換片會保留暫時調整。按「套用」儲存這次預覽的全部調整，按「取消」則全部捨棄。裁切會重新編碼該組影片，原始檔不變。

<p align="center">
  <img src="docs/images/zh-TW/trim.png" width="690" alt="滑動預覽與縮圖時間軸">
</p>

> [!WARNING]
> **刪除原始影片**　預覽右上角的紅色垃圾桶會顯示檔名、原始片長及大小。確認後會立即刪除記憶卡或裝置上的整個檔案，無法用「取消」復原。只想略過片段時，請取消勾選或從自訂清單移除。更新後若無法寫入，請重新選取資料夾或檔案。唯讀裝置不支援刪除。

<a id="rules"></a>

## 檔名規則

在「設定 → 檔名辨識 → 設定與測試」選擇智慧自動辨識或自訂規則。自動模式接受 `20261228_114234`、`2026-12-28` 等日期，缺少日期或時間才讀取影片資訊。修改日期備援預設關閉。無效日期或多個不同日期會列入待確認。

自訂模式按「新增範本」，用資料夾圖示選一部影片。指定各段用途後按「產生格式」，也能直接輸入下列範例。`*` 忽略任意文字，`?` 忽略一個字元，`{N}` 表示流水號。

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

儲存範本後，依優先順序排列並啟用。按「批次測試檔名」只讀來源資料夾的檔名。按「套用」後重新分析，原始檔名會保留。總進度會計入當天處理中的影片，多日以影片時長加權，缺少時長時改用檔案大小或工作數。

<p align="center">
  <img src="docs/images/zh-TW/rules.png" width="410" alt="檔名辨識與總進度">
  <img src="docs/images/zh-TW/settings.png" width="410" alt="設定與完成提示">
</p>

### 設定與完成提示

可切換深色主題，分別設定並測試 1 到 10 次提示音與震動。提示音使用媒體音量，震動需裝置支援。也可檢查儲存空間、清除縮圖快取，原始影片會保留。

<a id="progress"></a>

## 合併進度

每日合併的進度卡會固定在上方，下方整區可捲動。藍色標記指出正在處理的影片，已處理的縮圖會變暗。請以最後的合併結果確認輸出成功。

成品在 `Movies/VideoMerger/`。遇到同名檔案會加上序號。中斷時可能留有未完成檔案。

<p align="center">
  <img src="docs/images/zh-TW/progress.png" width="410" alt="合併進度與背景通知">
  <img src="docs/images/zh-TW/result.png" width="410" alt="每日合併完成後的檔名與輸出大小">
</p>

[查看 Android 15 模擬器的背景通知（繁體中文）](docs/images/zh-TW/notification.png)

<a id="faq"></a>

## 常見問題

### 為什麼找不到影片？

每日分析只掃描所選資料夾第一層。略過非 MP4、無音訊或無法讀取的素材，不符合日期格式的 MP4 可改用自訂合併。

### 為什麼不能合併？

每日和自訂合併都支援非 4K 影片。每個輸出至少要有兩部含音訊的影片，旋轉後解析度及 FPS 須一致。直接合併需要相容的影音格式。

### 只裁切一部，為什麼整組都在轉碼？

每個輸出共用一個方向設定。裁切或需要實際旋轉畫面時，程式會重新編碼整組已選影片。 合併前請確認音訊格式相容，並為暫存檔預留空間。

### 合併時可以切換 App 嗎？

合併開始後就可以切換 App。允許通知後，下拉通知欄可查看整體百分比、檔名和處理狀態，展開可看轉碼原因，點通知回到 App。請保持來源裝置連線，勿強制停止 App。

### 時間戳倒退時怎麼辦？

若出現「時間戳倒退」，請先保留原檔，將有問題的片段另行轉成時間戳依序遞增、格式一致的 MP4，再重試。

<a id="build"></a>

## 架構與建置

Kotlin 與 Jetpack Compose 負責操作介面。SAF 讀取授權資料夾，MediaStore 儲存輸出。格式相容的片段透過 MediaExtractor 和 MediaMuxer 直接封裝。需要裁切、手動改變角度或統一不同輸出方向時，Media3 Transformer 重新編碼影像。前景服務負責合併與通知。

安裝 JDK 17 以上、Android SDK 37 和 Gradle。本版使用 Gradle 9.7.0。於專案根目錄執行下列指令，APK 會放在 `app/build/outputs/apk/`。另見[技術說明](docs/DEVELOPMENT.zh-TW.md)。

儲存庫中的啟動腳本會呼叫已安裝的 Gradle，未附 Wrapper JAR。Debug 套件使用獨立的 `.debug` 應用程式 ID。

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

正式版簽章設定放在使用者的 `~/.gradle/gradle.properties`。請勿提交金鑰或密碼。

`RELEASE_STORE_FILE` · `RELEASE_STORE_PASSWORD` · `RELEASE_KEY_ALIAS` · `RELEASE_KEY_PASSWORD`

<a id="history"></a>

## v1.0.6 新功能

- 智慧辨識檔名與自訂日期規則
- 依 MP4 方向資訊自動校正，支援手動旋轉
- 滑動切換影片，拖曳縮圖時間軸裁切片頭片尾
- 背景通知顯示合併進度、檔名與轉碼原因

[完整版本紀錄](CHANGELOG.md) · [所有版本](https://github.com/7mentori/VideoMerger-Android/releases)

## 作者與授權

專案維護 · [7mentori](https://github.com/7mentori/VideoMerger-Android)

儲存庫未另列作者，也未提供授權條款。
