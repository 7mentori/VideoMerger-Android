# 影片合併器版本紀錄

[使用指南](README.md) · [GitHub Releases](https://github.com/7mentori/VideoMerger-Android/releases)

依 GitHub 發布時間由新到舊排列，日期採 UTC。正式版與測試版分開安裝。早期 `preview-gallery-*` 標籤均指向 v1.0.3 的提交，該系列差異依各次測試 APK 的發布說明整理。

## [v1.0.6](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.6) · 正式版 · 2027-01-01

- 每日合併能從多種檔名辨識日期，也可以設定範本、測試優先順序。修正只合併一天時總進度跳到 100% 的問題。
- 參考同日影片與 MP4 方向資訊自動校正，保留紅框、手動旋轉及影片資訊檢查。預覽可滑動換片，並在同一條縮圖時間軸播放與裁切。更新啟動圖示。
- 背景通知顯示總進度、檔名與處理階段。展開通知可查看轉碼原因。已處理的縮圖變暗，進度卡下方可整區捲動。
- 可直接更新 v1.0.5 正式版。裁切會重新編碼整組影片，請預留空間。**預覽中的刪除操作經確認後會永久刪除原始檔。**

## [preview-progress-1](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-progress-1) · 預發行版 · 2027-01-01

加入逐片處理進度、轉碼原因、背景通知與可捲動的每日合併內容。

## [preview-timeline-1](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-timeline-1) · 預發行版 · 2027-01-01

加入跟手換片動畫，整合播放與裁切時間軸，更新啟動圖示。

## [preview-trim-1](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-trim-1) · 預發行版 · 2027-01-01

支援滑動換片、裁切及確認後刪除來源影片。

## [preview-rotation-1](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-rotation-1) · 預發行版 · 2027-01-01

加入每日自動方向校正、紅框提示及影片資訊診斷。

## [preview-filename-1](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-filename-1) · 預發行版 · 2027-01-01

加入檔名自動辨識與自訂規則，修正單日及多日進度。

## [v1.0.5](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5) · 正式版 · 2026-12-31

- 新增繁體中文、簡體中文、英文及日文介面、進度通知與錯誤訊息，可手動切換或跟隨系統。可直接更新 v1.0.4 並保留設定與資料夾授權。

## [v1.0.4](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.4) · 正式版 · 2026-12-31

- 總覽可直接分析來源資料夾。日期預設最新在前，展開後可切換縮圖與清單、拖曳排序、播放及旋轉影片。
- 每日與自訂合併取消固定 4K 限制。每個輸出的解析度與影格率仍須一致。

## [preview-gallery-7](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-gallery-7) · 預發行版 · 2026-12-31

新增日期排序切換，預設最新在前。

## [preview-gallery-6](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-gallery-6) · 預發行版 · 2026-12-31

存取狀態移到總覽，簡化設定頁。

## [preview-gallery-5](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-gallery-5) · 預發行版 · 2026-12-31

可從總覽開始分析，預設以縮圖展開日期。

## [preview-gallery-4](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-gallery-4) · 預發行版 · 2026-12-31

以紅框和驚嘆號提示需檢查方向的片段。

## [preview-gallery-3](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-gallery-3) · 預發行版 · 2026-12-31

加入播放預覽、長按排序及縮圖快取。

## [preview-gallery-2](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-gallery-2) · 預發行版 · 2026-12-31

恢復直式影片清單預覽，加強旋轉標記及自訂合併捲動。

## [preview-gallery-1](https://github.com/7mentori/VideoMerger-Android/releases/tag/preview-gallery-1) · 預發行版 · 2026-12-31

加入淺藍色介面、每日縮圖模式及 180° 旋轉。

## [v1.0.3](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.3) · 正式版 · 2026-12-30

- 每日與自訂清單提供直式影片預覽及左右旋轉。加快 MP4 掃描，重用未變動的影片資訊。
- 完成提示音與震動可分別設定 1 到 10 次並測試。

## [v1.0.2](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.2) · 正式版 · 2026-11-25

- 修正已輸出日期無法再次勾選的問題。完成分析後所有日期預設不勾選。

## [v1.0.1](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.1) · 正式版 · 2026-11-25

- 加入即時掃描進度、逐片勾選、容量與片長統計，改善異常 MP4 診斷及橫向版面。

## [v1.0.0](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.0) · 預發行版 · 2026-11-24

- 首次公開 Android APK，提供每日與自訂合併、免轉碼封裝、背景通知和自動避開重名輸出。
