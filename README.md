<div align="center">

<img src="app/src/main/res/drawable/icon.png" width="120" alt="云析 YunX" />

# 云析 · YunX (改版)

**基于 [CYQawa/YunX](https://github.com/CYQawa/YunX) 的 Android 安卓改版 —— 新增极简主题自适应网盘视频在线预览与横屏全屏连播播放器，支持每日自动同步上游并发布改版更新**

识别夸克 / UC / 迅雷 / 百度 / 139 / 123 / 115 / 光鸭 / 蓝奏云 / 蓝奏云优享版 的分享链接并自动匹配提取码；也能解析抖音 / 小红书 / 快手 / 微博 / AcFun / 哔哩哔哩 / Pixiv 的视频与图集。Range 分片并发 + 断点续传，网盘视频点击即播。

[![Release](https://img.shields.io/github/v/release/FY-KK/YunX?style=flat-square\&label=release\&color=4C8BF5)](https://github.com/FY-KK/YunX/releases/latest)
[![Upstream](https://img.shields.io/badge/upstream-CYQawa%2FYunX-4C8BF5?style=flat-square\&logo=github)](https://github.com/CYQawa/YunX)
[![License](https://img.shields.io/badge/license-AGPL--3.0-blue?style=flat-square)](./LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android-3DDC84?style=flat-square\&logo=android\&logoColor=white)](#构建与产物)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square\&logo=kotlin\&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-MD3Expressive-4285F4?style=flat-square\&logo=jetpackcompose\&logoColor=white)](https://developer.android.com/jetpack/compose)

[下载改版最新版](https://github.com/FY-KK/YunX/releases/latest) · [功能](#功能) · [自动同步与更新](#自动同步上游与改版自动更新) · [使用](#使用) · [构建](#构建与产物) · [PC 改版](https://github.com/FY-KK/YunX-Desktop)

</div>

***

> **云析永远免费开源。** 如果你是在任何地方"花钱买到"的，说明你被骗了，请立即退款。
> 任何收费版本均为二次打包的诈骗版本，与本项目无关。

> **本项目基于 AGPL-3.0 协议开源**，派生自官方安卓版 [CYQawa/YunX](https://github.com/CYQawa/YunX)（官方 PC 端见 [tidain/YunX-Desktop](https://github.com/tidain/YunX-Desktop)，PC 同款改版见 [FY-KK/YunX-Desktop](https://github.com/FY-KK/YunX-Desktop)）。

## 改版说明

本仓库是云析 Android 端（[CYQawa/YunX](https://github.com/CYQawa/YunX)）的**个人维护改版**，在完整保留原版全部功能的基础上新增：

- **点击即播的极简主题自适应播放器**：网盘分享列表点击视频直接开播（行尾保留 `⋮` 菜单，个人网盘视频预览同步接入），界面 100% 跟随云析浅色/深色、动态取色与自定义种子色；支持横屏沉浸真全屏（3.2 秒自动隐藏悬浮栏）、自然剧集排序、默认收起的方格/列表选集、自动连播（3 秒倒计时）/单集循环/列表循环、`0.5x~3.0x` 无缝倍速、画面比例、断点续播与完整移动端手势。
- **自动追更上游与软件内直接升级改版**：内置更新源已指向本仓库 [FY-KK/YunX](https://github.com/FY-KK/YunX)，GitHub Actions 每日自动合并上游最新代码并构建 R8 精简签名版 APK，在软件内检查更新即可直接覆盖升级新版改版。

## 截图

|           <br />          |            <br />           |            <br />            |
| :-----------------------: | :-------------------------: | :--------------------------: |
|  ![解析输入](images/Link.jpg) | ![文件列表](images/Parsing.jpg) | ![下载管理](images/Download.jpg) |
|            解析直链           |             分享解析            |             下载管理             |
| ![网盘登录](images/Login.jpg) |  ![设置](images/Setting.jpg)  |    ![关于](images/about.jpg)   |
|            网盘登录           |              设置             |              关于              |

## 功能

- **网盘分享链接解析** —— 识别夸克 / UC / 迅雷 / 百度 / 139 / 123 / 115 / 光鸭 / 蓝奏云 / 蓝奏云优享版 的分享链接，自动匹配提取码

- **视频链接解析** —— 粘贴抖音 / 快手 / 微博 / AcFun 的分享链接免登录直出直链；小红书需登录后解析；哔哩哔哩登录后画质更高，Pixiv 未登录只能拿到部分公开作品、在「账号」页粘贴浏览器 Cookie 后可解析全部作品（含 R18 与受限作品），哔哩哔哩的音视频分轨由应用内部合轨（不依赖 ffmpeg）

- **高速下载** —— Range 分片并发 + 断点续传，任务保存请求头与固定分片规划，并发上限 32

- **在线预览与极简网盘视频连播播放器** —— 网盘分享列表**点击视频文件即可直接打开播放**（行尾保留 `⋮` 操作菜单），目录顶栏提供一键「连播 / 继续连播」，下载直链弹窗也支持「在线播放」复用直链；个人网盘页的视频预览同步接入同一播放器。播放器采用**极简网盘风格并完整跟随软件 Material 3 浅色/深色、动态取色与自定义种子色**，选集面板默认收起不侵占画面，内置：
  - **真横屏沉浸全屏**：自动切换横屏、隐藏状态栏/导航栏并适配挖孔屏边缘，3.2 秒无操作自动隐去悬浮控制栏；
  - **连播与选集**：自动按自然数字与中文集数排序，支持自动连播（3 秒倒计时，可立即播放/取消）、单集循环、列表循环与播完暂停；竖屏底部弹窗 / 横屏右侧滑出选集（4 列方格 / 详细列表、正倒序、剧集搜索、观看进度条）；
  - **无损倍速与画面比例**：基于 Media3 ExoPlayer 原生支持 `0.5x ~ 3.0x` 无缝倍速、画面比例（适应 / 裁剪铺满 / 拉伸铺满）、断点续播记忆、播放器内一键后台下载；
  - **移动端完整手势**：左右双击快退/快进 10 秒、双击中间播放/暂停、长按 `2.0x` 快进（松手复原）、横滑精准拖进度、左侧上下滑调亮度、右侧上下滑调音量；
  - **兼容与清理**：百度 P2P 模式下自动提取明文 CDN 地址用于在线流播，切集或关闭播放器自动清理夸克 / 115 / 光鸭等平台的云端临时转存目录；图片 / 音频 / 常见文本与 Markdown 文件继续走逐请求带 `Referer`/`Cookie` 的全局预览页。

- **图集两列网格** —— 图文笔记直接把图铺成两列，点开可翻页 / 双指放大 / 单张下载，长按进入多选批量下载

- **下载自动归组** —— 整个文件夹、或一次批量下载的图片，在下载页收纳成一个可折叠分组

- **临时转存清理** —— 百度 / 迅雷 / 光鸭取链后清理；夸克保留到下载完成或删除任务后清理

- **多平台登录** —— 夸克 / UC / 百度 / 139 / 115 使用 WebView Cookie；迅雷 / 光鸭 使用账号密码 / 短信验证码；123 使用账号密码换取 JWT；蓝奏云 / 蓝奏云优享版 使用账号密码

- **认证备份** —— 使用用户口令派生密钥，以 AES-GCM 加密 Cookie / JWT 备份文件

- **凭证存储** —— 账号 Cookie / JWT、GitHub Token 和下载请求头保存在应用私有数据中；导出的认证备份文件使用用户口令派生的密钥进行 AES-GCM 加密

- **剪贴板识别** —— 复制分享链接后回到应用，提示一键粘贴解析

## 支持平台

**网盘**

- 夸克网盘

- UC 网盘

- 迅雷网盘

- 百度网盘

- 123 云盘

- 139 网盘（和彩云）

- 115 网盘

- 光鸭云盘

- 蓝奏云

- 蓝奏云优享版

**视频 / 图集**

- 抖音

- 小红书

- 快手

- 微博

- AcFun

- 哔哩哔哩（需登录才能解析高清）

- Pixiv（未登录只能拿到部分公开作品；不支持网页登录，可在「账号」页粘贴浏览器 Cookie 以解析全部作品）

> \[!WARNING]
> **不建议使用百度网盘，可能导致账号被风控！**

> \[!NOTE]
> 其他网盘与视频平台暂未支持，如有需要请开一个 [issue](https://github.com/CYQawa/YunX/issues)。

## 使用

1. 在「账号」页登录需要使用的网盘账号（需要登录的视频平台也在这里登录）
2. 在「解析」页粘贴链接（可带提取码）：分享链接解析网盘，视频链接会自动识别平台
3. 网盘分享链接进入文件列表后，**点击任意视频文件即可直接打开极简播放器在线观看**（点行尾 `⋮` 仍可下载或转存；目录顶栏提供一键「连播 / 继续连播」）；点击其他文件弹出操作菜单（下载 / 预览 / 转存），视频直链弹窗内同样支持「在线播放」；视频作品链接在结果页直接预览或下载，图片笔记长按可多选
4. 播放器手势：左右双击快退/快进 10 秒、双击中间播放/暂停、长按 2.0x 临时倍速、横滑调进度、左滑调亮度、右滑调音量，点击右下角全屏键切换横屏沉浸全屏
5. 在「下载」页查看进度，支持暂停 / 继续 / 删除 / 打开

## 技术栈

| 分类    | 选型                                           |
| ----- | -------------------------------------------- |
| 语言    | Kotlin                                       |
| UI    | Jetpack Compose + Material 3                 |
| 持久化   | Room（KSP 注解处理）+ SharedPreferences            |
| 网络    | OkHttp 4.12.0（请求 + 分片下载）                     |
| 预览播放  | Media3 ExoPlayer / Coil 3                    |
| 音视频合轨 | MediaExtractor + MediaMuxer（系统原生，逐样本重封装不重编码） |
| 构建    | Gradle + KSP                                 |

## 核心目录与模块结构

```text
Project14_YunX-Android/
├── app/src/main/
│   ├── AndroidManifest.xml                                 # 应用权限、深链接与 MainActivity 横竖屏无缝切换配置
│   └── kotlin/com/yunx/app/
│       ├── MainActivity.kt / YunXApp.kt                    # 单 Activity 入口与全局初始化
│       ├── data/
│       │   ├── network/                                    # 10 大网盘 + GitHub + 视频平台 API 与协议实现
│       │   ├── repository/                                 # 网盘账号与分享解析仓库（含免转存与临时目录清理）
│       │   ├── download/                                   # Range 分片多线程下载器、DASH/HLS 合轨、百度 P2P
│       │   ├── preview/                                    # 网盘视频在线预览与连播核心数据层
│       │   │   ├── NetdiskVideoCatalog.kt                  # 视频后缀识别、标题清洗与自然剧集排序（含中文集数）
│       │   │   ├── NetdiskVideoSession.kt                  # 连播模式、画面比例、播放会话与已解析流模型
│       │   │   └── VideoPlaybackHistory.kt                 # 单集断点续播记忆与播放器偏好持久化
│       │   ├── db/ / prefs/ / security/ / backup/ / update/ # Room 数据库、设置项、认证备份与更新检测
│       └── ui/
│           ├── MainScreen.kt                               # 主导航框架与全屏视频播放器顶层挂载
│           ├── preview/
│           │   ├── NetdiskVideoPlayerScreen.kt             # 极简主题自适应 Media3 ExoPlayer 播放器、横屏沉浸全屏、选集与手势
│           │   ├── MediaPreviewScreen.kt / PreviewLauncher.kt / CloudPreview.kt # 图片/音频/文本预览与个人网盘视频直连入口
│           ├── resolve/
│           │   ├── ShareDetailScreen.kt                    # 网盘分享列表（视频点击即播、行尾快捷菜单、顶部连播入口）
│           │   ├── DownloadLinkDialog.kt / ResolveFileActionSheet.kt # 直链弹窗（含「在线播放」）与操作底部弹窗
│           ├── screens/ / viewmodel/ / login/ / theme/     # 各页面、ViewModel、登录流程与 Material 3 主题
├── app/src/test/kotlin/com/yunx/app/data/preview/          # 网盘视频目录、连播状态与续播历史 JUnit 单元测试
├── .github/workflows/sync-and-release.yml                  # GitHub Actions 自动同步上游 CYQawa/YunX 并发布改版 APK Release
└── release/                                                # 已签名可直接安装的 Android APK 构建产物
```

## 自动同步上游与改版自动更新

- **应用内更新源**：[UpdateChecker.kt](app/src/main/kotlin/com/yunx/app/data/update/UpdateChecker.kt) 与 [UpdateSheet.kt](app/src/main/kotlin/com/yunx/app/ui/screens/UpdateSheet.kt) 已指向 `FY-KK/YunX`（Gopeed 下载内核源保持 `CYQawa/yunx_gopeed_build` 不变），在软件内「设置 → 检查更新」或启动自动弹窗中升级时始终下载并覆盖安装改版 APK，改版功能持续保留。
- **云端自动同步与发版**：[.github/workflows/sync-and-release.yml](.github/workflows/sync-and-release.yml) 每天北京时间 10:00 自动合并上游 `CYQawa/YunX` 的 `master` 更新（也可随时手动 `Run workflow`），运行全量单元测试后构建 R8 精简签名版 `YunX-Android-<ver>.apk` 并发布到 `FY-KK/YunX` Releases；合并发生冲突时会自动创建提醒 Issue。

## 构建与产物

要求：JDK 17、Android SDK（`compileSdk 36` / `minSdk 24` / `targetSdk 34`）。

```powershell
# 运行全量单元测试
.\gradlew.bat :app:testDebugUnitTest --console=plain

# 编译 Debug APK（使用 debug.keystore 自动签名）
.\gradlew.bat :app:assembleDebug --console=plain

# 编译 R8 精简签名版 Release APK（通过环境变量传入证书信息）
$env:YUNX_KEYSTORE_FILE = "debug.keystore"
$env:YUNX_KEYSTORE_PASSWORD = "android"
$env:YUNX_KEY_ALIAS = "androiddebugkey"
$env:YUNX_KEY_PASSWORD = "android"
.\gradlew.bat :app:assembleRelease --console=plain
```

当前已构建并经 `apksigner` 校验通过的安装包位于 `release\` 目录：
- **R8 精简正式签名包（推荐直接安装）**：`release\YunX-Android-1.3.1.apk`
- **调试版安装包**：`release\YunX-Android-1.3.1-debug.apk`

## 友情推荐

> [文析助手](https://github.com/z7786/wenxi)(提供了部分接口)

## 常见问题

<details>
<summary><b>百度网盘下载/转存不了？</b></summary>

你的账号被风控了，见[issue #9](https://github.com/CYQawa/YunX/issues/9)

</details>

<details>
<summary><b>有PC端吗？</b></summary>

有。官方 PC 端由协作者 雑魚（[tidain](https://github.com/tidain)）开发维护：[YunX-Desktop](https://github.com/tidain/YunX-Desktop)

由于作者没有电脑、无法开发 PC 端，**PC 端的开发与维护由 雑魚 独立负责，作者不参与**；PC 端相关的功能与问题请到对应仓库反馈。

</details>

## 反倒卖

> 云析完全免费开源。如果你下载到要钱的版本，那么你就是被骗了，请立马去退款。

- 倒卖狗 🐶：`qq1360735243`

## 免责声明

本项目仅供个人学习与技术交流，请勿用于商业用途。下载内容版权归原作者所有，请在下载后 24 小时内删除。使用本项目产生的任何后果由使用者自行承担。

## 开源协议

本项目基于 [GNU AGPL-3.0](https://www.gnu.org/licenses/agpl-3.0.html) 协议开源，详见根目录 [LICENSE](./LICENSE)。

## 贡献者

<sub><sup>Contributors</sup></sub>

<a href="https://github.com/CYQawa/YunX/graphs/contributors">
  <img alt="contributors" src="https://contrib.rocks/image?repo=CYQawa/YunX" />
</a>

## Star History

[![Star History Chart](https://api.star-history.com/chart?repos=CYQawa/YunX\&type=date\&legend=top-left\&sealed_token=hccCg_4ek01_Sz38X79eMbjM11mNpOZti6_hLoztWW4Zdtx-8FScydd7YTdiCBUWvgpsuGDO70RrUKP-bOfbI3Gw8BnME1zIl5EHA9JWsv--_DDwWPjvKbZiAGNDslG3ZTDZ-Ssiapu7j08W4fPT6emGWaIIuawHoIw3Nic_xQu7hUSVO6_YeJRGRoEy)](https://www.star-history.com/?repos=YunX%2FYunX%2CCYQawa%2FYunX\&type=date\&legend=top-left)
