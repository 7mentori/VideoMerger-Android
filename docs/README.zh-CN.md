<div align="center">

[繁體中文](../README.md)  ·  **简体中文**  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  [Français](README.fr.md)  ·  [Español](README.es.md)

<img src="screenshots/video-merger.svg" width="92" alt="视频合并器 · Video Merger">

# 视频合并器 · Video Merger

把相机或存储卡中的 MP4 按日期合成视频，也可以跨日期选片、排序和裁剪。手机或平板可离线完成。

[![最新版本](https://img.shields.io/github/v/release/7mentori/VideoMerger-Android?display_name=tag&style=flat-square&color=165dcc)](https://github.com/7mentori/VideoMerger-Android/releases/latest) [![累计下载](https://img.shields.io/github/downloads/7mentori/VideoMerger-Android/total?style=flat-square&color=087769)](https://github.com/7mentori/VideoMerger-Android/releases)

**[↓ 下载正式版 APK · v1.0.6](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.6/VideoMerger-v1.0.6.apk)**　 · 　[版本说明](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.6)　 · 　[所有版本](https://github.com/7mentori/VideoMerger-Android/releases)

Android 12+ · API 31+ · 50.6 MiB

</div>

<p align="center">
  <img src="screenshots/android-zh-cn-overview.png" width="250" alt="扫描文件夹">
  <img src="screenshots/android-zh-cn-daily.png" width="250" alt="选择视频">
  <img src="screenshots/android-zh-cn-preview.png" width="250" alt="检查方向">
</p>

<p align="center"><strong>扫描文件夹　→　选择视频　→　检查方向</strong><br><em>截图来自 Android 15 模拟器，使用合成的风景短片演示。</em></p>

[快速上手](#guide) · [预览与裁剪](#edit) · [文件名规则](#rules) · [合并进度](#progress) · [常见问题](#faq) · [架构与构建](#build) · [完整更新日志](#history)

## 安装和语言

1. 使用 Android 12 及以上设备，下载 **VideoMerger-v1.0.6.apk**。GitHub 的 Source code 压缩包供开发使用。
2. 打开 APK。如果系统要求安装权限，确认下载来源后只允许当前使用的浏览器或文件管理器安装，安装后可以关闭权限。
3. 在“设置 → 语言”中选择简体中文、繁体中文、英语、日语或跟随系统。合并前若收到通知权限提示，请允许显示进度。

> 已安装 v1.0.5 正式版可直接更新，无需先卸载。测试版是独立应用，设置和文件夹权限分开保存。

手机和平板共用一个 APK，无需选择处理器架构。 `arm64-v8a` · `armeabi-v7a` · `x86` · `x86_64`

<details>
<summary>SHA-256 · VideoMerger-v1.0.6.apk</summary>

`463a71f63a42763dfb5e310e2825f59f8a51240a59cded979b53bac613d20f79`

</details>

<a id="guide"></a>

## 快速上手

### 总览与每日合并

连接相机或读卡器，在“总览”选择**直接存放 MP4 的文件夹**并允许读取。确认访问状态后点击“开始扫描”。展开日期，切换缩略图或列表，勾选至少两个视频，点击“开始合并”。日期默认最新在前，切换日期排序不会改变当天的视频顺序。以下示例包含两种文件名格式。

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

选择示例中 12 月 17 日的前两个视频，点击“开始合并”。完成后在 `Movies/VideoMerger/` 查看 `VideoMerger_2026-12-17.mp4`。如需将 18 日的素材合入同一个文件，请使用自定义合并。

### 自定义合并

其他文件名、跨日精选或非 4K 素材都可以在“自定义合并”中点击“添加视频”。输入不含扩展名的输出文件名。长按拖动视频调整顺序，确认摘要后点击“开始自定义合并”。

| 总览与每日合并 | 自定义合并 |
| :---: | :---: |
| ![总览中的来源文件夹、访问状态和扫描结果](images/zh-CN/overview.png) | ![自定义合并中按顺序排列的四个跨日视频](images/zh-CN/custom.png) |

<a id="edit"></a>

## 预览与裁剪

点击缩略图播放视频或前后跳转 5 秒。红框和感叹号提示你检查方向。可以保留自动校正、恢复原始方向、向左或向右旋转 90°，也可以旋转 180°。点击“应用”确认。

> 示例中，第 5 个视频的天空在右侧。点开视频，选择左转 90°，勾选加入合并，确认天空回到上方后应用。

### 视频方向检查

每日合并用红框标记有旋转信息或显示为竖屏的视频。预览已应用文件角度。同一天有相同像素尺寸且未旋转的横屏视频时，系统会抵消把横屏标为竖屏的 90° 或 270° 标记。真正的竖拍视频可能被误判，可选择原始方向还原。180° 按文件标记显示。缺少角度时请手动确认。

点击缩略图 → ⓘ → 复制信息，对照原始尺寸、两个 Android 读数和应用后的方向。分享前请检查文件名和日期。

校正后角度一致且音视频格式兼容时可直接合并。角度不同时会重新编码。下图为 Android 15 模拟器中的合成测试视频。

<p align="center">
  <img src="images/zh-CN/angle.png" width="410" alt="视频方向检查">
  <img src="images/zh-CN/preview.png" width="410" alt="播放和旋转预览">
</p>

### 滑动预览与缩略图时间轴

在每日合并或自定义合并中点开视频，左滑看下一段，右滑看上一段。画面跟随手指移动，短距离滑动会回弹。点击或拖动缩略图时间轴来定位，黄线表示播放位置。拖动两端白色手柄保留选区，暗色部分会被裁掉。点右侧还原图标可恢复完整时长。

滑动切换会保留暂时的调整。点「应用」保存本次预览的所有调整，点「取消」全部放弃。裁剪会重新编码整组视频，不更改原文件。

<p align="center">
  <img src="images/zh-CN/trim.png" width="690" alt="滑动预览与缩略图时间轴">
</p>

> [!WARNING]
> **删除原始视频**　预览右上角的红色垃圾桶会显示文件名、原始时长和大小。确认后立即删除存储卡或设备上的整个文件，无法通过「取消」恢复。只想跳过视频时请取消勾选或从自定义列表移除。更新后如缺少写入权限，请重新选择文件夹或文件。只读设备不支持删除。

<a id="rules"></a>

## 文件名规则

打开“设置 → 文件名识别 → 设置和测试”。智能模式接受 `20261228_114234`、`2026-12-28` 等格式。日期或时间缺失时读取视频信息。修改日期默认关闭。无效或冲突的日期会标为待确认。

自定义模式下新增模板，用文件夹图标选择视频，指定各段用途后点击“生成格式”，也可输入下方示例。`*` 忽略任意文字，`?` 忽略一个字符，`{N}` 表示序号。

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

保存、启用模板并调整优先级。批量测试只读文件名。应用后重新扫描即可重新分组，原文件名会保留。总进度计入当天处理中的视频，按时长加权，缺少时长时使用文件大小或任务数。

<p align="center">
  <img src="images/zh-CN/rules.png" width="410" alt="文件名识别和总进度">
  <img src="images/zh-CN/settings.png" width="410" alt="设置与完成提示">
</p>

### 设置与完成提示

切换深色主题，分别设置并测试 1 到 10 次提示音和振动。提示音使用媒体音量，振动需要设备支持。还可查看存储空间、清除缩略图缓存，原始视频会保留。

<a id="progress"></a>

## 合并进度

每日合并的进度卡固定在顶部，下方整个区域可滚动。蓝色标记表示正在处理，已处理的缩略图会变暗。请查看最终合并结果，确认文件已保存。

成品保存在 `Movies/VideoMerger/`。文件重名时自动添加序号。中断时可能留下未完成文件。

<p align="center">
  <img src="images/zh-CN/progress.png" width="410" alt="合并进度与后台通知">
  <img src="images/zh-CN/result.png" width="410" alt="每日合并完成后的文件名和输出大小">
</p>

[查看 Android 15 模拟器中的后台通知（繁体中文）](images/zh-TW/notification.png)

<a id="faq"></a>

## 常见问题

### 为什么找不到视频？

每日扫描只检查所选目录第一层，跳过非 MP4、无音频或无法读取的素材。文件名不符合日期格式时可使用自定义合并。

### 为什么不能合并？

每日合并和自定义合并都支持非 4K 视频。每个输出至少需要两个带音频的视频，旋转后的分辨率和帧率须一致。直接合并需要兼容的音视频格式。

### 只裁剪一个视频，为什么整组都要转码？

同一个输出文件共用一种显示方向。裁剪或需要旋转实际画面时，程序会重新编码整组选中的视频。 请确认音频格式兼容，并为临时文件预留空间。

### 合并时可以切换应用吗？

开始合并后即可切换应用。允许通知后，下拉通知栏可查看整体百分比、文件名和处理状态。展开可看转码原因，点按通知可返回应用。请保持源设备连接，不要强行停止应用。

### 时间戳倒退时怎么办？

如果提示“时间戳回退”，请保留原始文件，将有问题的片段另外转换为时间戳递增、格式一致的 MP4，再重试。

<a id="build"></a>

## 架构与构建

应用采用 Kotlin 和 Jetpack Compose，通过 SAF 读取授权文件夹，用 MediaStore 保存输出。格式兼容时由 MediaExtractor 和 MediaMuxer 直接封装。裁剪、手动旋转或统一不同输出方向时，Media3 Transformer 会重新编码视频。前台服务负责合并和通知。

安装 JDK 17 及以上、Android SDK 37 和 Gradle。本版使用 Gradle 9.7.0。在项目根目录执行以下命令，APK 位于 `app/build/outputs/apk/`。

启动脚本调用已安装的 Gradle，仓库未附带 Wrapper JAR。Debug 版本使用独立的应用 ID，后缀为 `.debug`。

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

将正式版签名配置保存在用户的 `~/.gradle/gradle.properties` 中。请勿提交密钥或密码。

`RELEASE_STORE_FILE` · `RELEASE_STORE_PASSWORD` · `RELEASE_KEY_ALIAS` · `RELEASE_KEY_PASSWORD`

<a id="history"></a>

## v1.0.6 新功能

- 智能识别文件名或自定义日期规则
- 根据 MP4 方向信息自动校正，支持手动旋转
- 滑动切换视频，拖动缩略图时间轴裁剪片头片尾
- 在通知栏查看合并进度、文件名和转码原因

[完整更新日志](../CHANGELOG.md) · [所有版本](https://github.com/7mentori/VideoMerger-Android/releases)

## 作者与许可

项目维护 · [7mentori](https://github.com/7mentori/VideoMerger-Android)

仓库没有单独列出作者，也未提供许可条款。
