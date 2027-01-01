<div align="center">

# 影片合併器 · Video Merger

**繁體中文**  ·  [简体中文](docs/README.zh-CN.md)  ·  [English](docs/README.en.md)  ·  [日本語](docs/README.ja.md)  ·  [한국어](docs/README.ko.md)  ·  [Français](docs/README.fr.md)  ·  [Español](docs/README.es.md)

把相機記憶卡裡零散的 MP4 依拍攝日期合併，或自己挑片、排序、校正方向。影片全程在 Android 手機或平板上處理，原始檔案不會被改寫。

**[↓ 下載正式版 APK · v1.0.5](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.5/VideoMerger-v1.0.5.apk)**　 · 　[版本說明與 SHA-256](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)　 · 　Android 12+

</div>

![每日合併的日期清單、影片縮圖與直式影片警示](docs/images/zh-TW/daily.png)

_以下為 v1.0.5 在 Android 15 模擬器上的實際畫面。影片是為教學製作的合成風景短片。_

## 安裝與語言

1. 使用 Android 12 以上裝置，下載 **VideoMerger-v1.0.5.apk**。GitHub 的 Source code 壓縮檔供開發使用。
2. 開啟 APK。若系統要求安裝權限，核對下載來源後只允許這次使用的瀏覽器或檔案管理員，安裝後可關閉權限。
3. 開啟「設定 → 語言」，可選繁體中文、簡體中文、英文、日文或跟隨系統。合併前若收到通知權限提示，請允許顯示進度。

## 從記憶卡到成品

### 總覽與每日合併

連接相機或讀卡機，在「總覽」選取**直接放有 MP4 的資料夾**並允許讀取。確認存取狀態後按「開始分析」。展開日期，切換縮圖或清單，勾選至少兩部影片後按「開始合併」。日期預設最新在前，切換日期排序不會改變當天的影片順序。支援以下兩種檔名格式。

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

### 自訂合併

其他檔名、跨日精選或非 4K 素材都可以在「自訂合併」按「加入影片」。輸出檔名不必加副檔名。長按影片拖曳調整先後，確認清單摘要後按「開始自訂合併」。

| 總覽與每日合併 | 自訂合併 |
| :---: | :---: |
| ![總覽中的來源資料夾、存取狀態與分析結果](docs/images/zh-TW/overview.png) | ![自訂合併中依序排列的四部跨日影片](docs/images/zh-TW/custom.png) |

### 播放與旋轉預覽

點縮圖放大，可播放、拖曳進度條、前後跳轉 5 秒或切換上一部與下一部。紅框與驚嘆號提示直式影片。選擇左轉 90°、右轉 90° 或旋轉 180°，確認方向後按「套用」。上下顛倒的橫式影片需自行檢查。

> 範例中，第 5 部影片的天空在右邊。點開影片，選「左轉 90°」，勾選「加入合併」，確認天空回到上方再套用。

### 設定與完成提示

可切換深色主題，分別設定並測試 1 到 10 次提示音與震動。提示音使用媒體音量，震動需裝置支援。也可檢查儲存空間、清除縮圖快取，原始影片會保留。

| 播放與旋轉預覽 | 設定與完成提示 |
| :---: | :---: |
| ![第 5 部影片左轉 90° 後的播放預覽與進度條](docs/images/zh-TW/preview.png) | ![設定中的語言、深色主題、提示音與震動](docs/images/zh-TW/settings.png) |

### 開發版功能 · 檔名辨識與總進度

以下功能需使用目前原始碼建置的版本，v1.0.5 尚未包含。

在「設定 → 檔名辨識 → 設定與測試」選擇智慧自動辨識或自訂規則。自動模式接受 `20261228_114234`、`2026-12-28` 等日期，缺少日期或時間才讀取影片資訊。修改日期備援預設關閉。無效日期或多個不同日期會列入待確認。

自訂模式按「新增範本」，用資料夾圖示選一部影片。指定各段用途後按「產生格式」，也能直接輸入下列範例。`*` 忽略任意文字，`?` 忽略一個字元，`{N}` 表示流水號。

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

儲存範本後，依優先順序排列並啟用。按「批次測試檔名」只讀來源資料夾的檔名。按「套用」後重新分析，原始檔名會保留。總進度會計入當天處理中的影片，多日以影片時長加權，缺少時長時改用檔案大小或工作數。

![開發版功能 · 檔名辨識與總進度](docs/images/zh-TW/rules.png)

### 開發版 · 影片方向檢查

[下載旋轉測試版 APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-rotation-1/VideoMerger-rotation-preview-1.apk)

每日合併用紅框標記帶旋轉資訊或顯示為直式的片段。預覽已套用檔案角度。若同日有相同像素尺寸、未旋轉的橫拍片，系統會自動抵銷把橫式標成直式的 90° 或 270° 標記。真正的直拍片可能被誤判，可選原始方向還原。180° 依檔案標記顯示，沒有角度資訊時請目視確認。

點縮圖 → ⓘ → 複製資訊，對照原始尺寸、兩個 Android 讀值與套用後的方向。分享前請確認檔名和日期可以公開。

若校正後的角度一致且影音格式相容，可直接合併。不同角度混合時會重新編碼。下圖為 Android 15 模擬器上的合成測試影片。

![開發版 · 影片方向檢查](docs/images/zh-TW/angle.png)

### 滑動預覽與縮圖時間軸

[下載時間軸測試版 APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-timeline-1/VideoMerger-timeline-preview-1.apk)

在「每日合併」或「自訂合併」點開影片，向左滑看下一部、向右滑回上一部。影片會跟著手指移動，滑動距離不足時會回彈。點選或拖動縮圖時間軸可跳轉播放位置，黃線表示目前位置。拖曳兩端白色把手調整保留範圍，暗色區域會裁掉。按右側還原圖示可恢復完整片長。

滑動換片會保留暫時調整。按「套用」儲存這次預覽的全部調整，按「取消」則全部捨棄。裁切會重新編碼該組影片，原始檔不變。

**刪除原始影片**　預覽右上角的紅色垃圾桶會顯示檔名、原始片長及大小。確認後會立即刪除記憶卡或裝置上的整個檔案，無法用「取消」復原。只想略過片段時，請取消勾選或從自訂清單移除。更新後若無法寫入，請重新選取資料夾或檔案。唯讀裝置不支援刪除。

![滑動預覽與縮圖時間軸](docs/images/zh-TW/trim.png)

### 合併進度與背景通知

[下載合併進度測試版 APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-progress-1/VideoMerger-progress-preview-1.apk)

合併開始後就可以切換 App。允許通知後，下拉通知欄可查看整體百分比、檔名和處理狀態，展開可看轉碼原因，點通知回到 App。請保持來源裝置連線，勿強制停止 App。

每日合併的進度卡會固定在上方，下方整區可捲動。藍色標記指出正在處理的影片，已處理的縮圖會變暗。請以最後的合併結果確認輸出成功。

![模擬器示範影片的合併進度和已處理縮圖](docs/images/zh-TW/progress.png)

[查看 Android 15 模擬器的背景進度通知](docs/images/zh-TW/notification.png)

## 輸出位置與限制

- 成品在 `Movies/VideoMerger/`。遇到同名檔案會加上序號。中斷時可能留有未完成檔案。
- 每日分析只掃描所選資料夾第一層。略過非 MP4、無音訊或無法讀取的素材，不符合日期格式的 MP4 可改用自訂合併。
- 每日和自訂合併都支援非 4K 影片。每個輸出至少要有兩部含音訊的影片，旋轉後解析度及 FPS 須一致。直接合併需要相容的影音格式。
- 只要有一部需要裁切或轉碼調整方向，整組所選影片就會重新編碼。音訊格式仍須相容，請預留額外空間。
- 若出現「時間戳倒退」，請先保留原檔，將有問題的片段另行轉成時間戳依序遞增、格式一致的 MP4，再重試。

<details>
<summary>每日合併完成後的檔名與輸出大小</summary>

![每日合併完成後的檔名與輸出大小](docs/images/zh-TW/result.png)

</details>

<details>
<summary><strong>從原始碼建置</strong></summary>

安裝 JDK 17 以上、Android SDK 37 和 Gradle。本版使用 Gradle 9.7.0。於專案根目錄執行下列指令，APK 會放在 `app/build/outputs/apk/`。另見[技術說明](docs/DEVELOPMENT.zh-TW.md)。

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

正式版簽章設定放在使用者的 `~/.gradle/gradle.properties`。請勿提交金鑰或密碼。

```properties
RELEASE_STORE_FILE=/path/to/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=<store-password>
RELEASE_KEY_ALIAS=<key-alias>
RELEASE_KEY_PASSWORD=<key-password>
```

</details>
