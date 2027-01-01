<div align="center">

# 视频合并器 · Video Merger

[繁體中文](../README.md)  ·  **简体中文**  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  [Français](README.fr.md)  ·  [Español](README.es.md)

按拍摄日期合并相机存储卡中的 MP4，也可以自己选片、排序和调整方向。视频在 Android 手机或平板上本地处理，原文件保持不变。

**[↓ 下载正式版 APK · v1.0.5](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.5/VideoMerger-v1.0.5.apk)**　 · 　[版本说明及 SHA-256](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)　 · 　Android 12+

</div>

![每日合并的日期列表、视频缩略图和竖屏视频提示](images/zh-CN/daily.png)

_以下为 v1.0.5 在 Android 15 模拟器上的实际截图。视频是为教程制作的合成风景短片。_

## 安装和语言

1. 使用 Android 12 及以上设备，下载 **VideoMerger-v1.0.5.apk**。GitHub 的 Source code 压缩包供开发使用。
2. 打开 APK。如果系统要求安装权限，确认下载来源后只允许当前使用的浏览器或文件管理器安装，安装后可以关闭权限。
3. 在“设置 → 语言”中选择简体中文、繁体中文、英语、日语或跟随系统。合并前若收到通知权限提示，请允许显示进度。

## 从存储卡到成片

### 总览与每日合并

连接相机或读卡器，在“总览”选择**直接存放 MP4 的文件夹**并允许读取。确认访问状态后点击“开始扫描”。展开日期，切换缩略图或列表，勾选至少两个视频，点击“开始合并”。日期默认最新在前，切换日期排序不会改变当天的视频顺序。以下示例包含两种文件名格式。

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

### 自定义合并

其他文件名、跨日精选或非 4K 素材都可以在“自定义合并”中点击“添加视频”。输入不含扩展名的输出文件名。长按拖动视频调整顺序，确认摘要后点击“开始自定义合并”。

| 总览与每日合并 | 自定义合并 |
| :---: | :---: |
| ![总览中的来源文件夹、访问状态和扫描结果](images/zh-CN/overview.png) | ![自定义合并中按顺序排列的四个跨日视频](images/zh-CN/custom.png) |

### 播放和旋转预览

点击缩略图可播放、拖动进度条、前后跳转 5 秒或切换视频。红框和感叹号提示竖屏视频。选择左转 90°、右转 90° 或旋转 180°，确认方向后点击“应用”。倒置的横屏视频需要手动检查。

> 示例中，第 5 个视频的天空在右侧。点开视频，选择左转 90°，勾选加入合并，确认天空回到上方后应用。

### 设置与完成提示

切换深色主题，分别设置并测试 1 到 10 次提示音和振动。提示音使用媒体音量，振动需要设备支持。还可查看存储空间、清除缩略图缓存，原始视频会保留。

| 播放和旋转预览 | 设置与完成提示 |
| :---: | :---: |
| ![第 5 个视频左转 90° 后的播放预览与进度条](images/zh-CN/preview.png) | ![设置中的语言、深色主题、提示音和振动](images/zh-CN/settings.png) |

### 开发版功能 · 文件名识别和总进度

以下功能需用当前源码构建，v1.0.5 尚未包含。

打开“设置 → 文件名识别 → 设置和测试”。智能模式接受 `20261228_114234`、`2026-12-28` 等格式。日期或时间缺失时读取视频信息。修改日期默认关闭。无效或冲突的日期会标为待确认。

自定义模式下新增模板，用文件夹图标选择视频，指定各段用途后点击“生成格式”，也可输入下方示例。`*` 忽略任意文字，`?` 忽略一个字符，`{N}` 表示序号。

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

保存、启用模板并调整优先级。批量测试只读文件名。应用后重新扫描即可重新分组，原文件名会保留。总进度计入当天处理中的视频，按时长加权，缺少时长时使用文件大小或任务数。

![开发版功能 · 文件名识别和总进度](images/zh-CN/rules.png)

### 开发版 · 视频方向检查

[下载旋转测试版 APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-rotation-1/VideoMerger-rotation-preview-1.apk)

每日合并用红框标记有旋转信息或显示为竖屏的视频。预览已应用文件角度。同一天有相同像素尺寸且未旋转的横屏视频时，系统会抵消把横屏标为竖屏的 90° 或 270° 标记。真正的竖拍视频可能被误判，可选择原始方向还原。180° 按文件标记显示。缺少角度时请手动确认。

点击缩略图 → ⓘ → 复制信息，对照原始尺寸、两个 Android 读数和应用后的方向。分享前请检查文件名和日期。

校正后角度一致且音视频格式兼容时可直接合并。角度不同时会重新编码。下图为 Android 15 模拟器中的合成测试视频。

![开发版 · 视频方向检查](images/zh-CN/angle.png)

### 滑动预览与缩略图时间轴

[下载时间轴测试版 APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-timeline-1/VideoMerger-timeline-preview-1.apk)

在每日合并或自定义合并中点开视频，左滑看下一段，右滑看上一段。画面跟随手指移动，短距离滑动会回弹。点击或拖动缩略图时间轴来定位，黄线表示播放位置。拖动两端白色手柄保留选区，暗色部分会被裁掉。点右侧还原图标可恢复完整时长。

滑动切换会保留暂时的调整。点「应用」保存本次预览的所有调整，点「取消」全部放弃。裁剪会重新编码整组视频，不更改原文件。

**删除原始视频**　预览右上角的红色垃圾桶会显示文件名、原始时长和大小。确认后立即删除存储卡或设备上的整个文件，无法通过「取消」恢复。只想跳过视频时请取消勾选或从自定义列表移除。更新后如缺少写入权限，请重新选择文件夹或文件。只读设备不支持删除。

![滑动预览与缩略图时间轴](images/zh-CN/trim.png)

### 合并进度与后台通知

[下载合并进度测试版 APK](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-progress-1/VideoMerger-progress-preview-1.apk)

开始合并后即可切换应用。允许通知后，下拉通知栏可查看整体百分比、文件名和处理状态。展开可看转码原因，点按通知可返回应用。请保持源设备连接，不要强行停止应用。

每日合并的进度卡固定在顶部，下方整个区域可滚动。蓝色标记表示正在处理，已处理的缩略图会变暗。请查看最终合并结果，确认文件已保存。

![模拟器中示例视频的合并进度和已处理缩略图](images/zh-CN/progress.png)

## 输出位置和限制

- 成品保存在 `Movies/VideoMerger/`。文件重名时自动添加序号。中断时可能留下未完成文件。
- 每日扫描只检查所选目录第一层，跳过非 MP4、无音频或无法读取的素材。文件名不符合日期格式时可使用自定义合并。
- 每日合并和自定义合并都支持非 4K 视频。每个输出至少需要两个带音频的视频，旋转后的分辨率和帧率须一致。直接合并需要兼容的音视频格式。
- 裁剪或需要转码的旋转操作会对整组选中视频重新编码。音频格式仍须兼容，请预留额外空间。
- 如果提示“时间戳回退”，请保留原始文件，将有问题的片段另外转换为时间戳递增、格式一致的 MP4，再重试。

<details>
<summary>每日合并完成后的文件名和输出大小</summary>

![每日合并完成后的文件名和输出大小](images/zh-CN/result.png)

</details>

<details>
<summary><strong>从源代码构建</strong></summary>

安装 JDK 17 及以上、Android SDK 37 和 Gradle。本版使用 Gradle 9.7.0。在项目根目录执行以下命令，APK 位于 `app/build/outputs/apk/`。

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

将正式版签名配置保存在用户的 `~/.gradle/gradle.properties` 中。请勿提交密钥或密码。

```properties
RELEASE_STORE_FILE=/path/to/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=<store-password>
RELEASE_KEY_ALIAS=<key-alias>
RELEASE_KEY_PASSWORD=<key-password>
```

</details>
