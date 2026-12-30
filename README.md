# RexQ

RexQ 是一个基于上游 [REX Player](https://github.com/mpvRex/REX-Player)（作者 mpvRex）的第三方 fork，基于 REX Player 6.1.0（Apache-2.0）源码构建，由 SeptimusX 维护，与原项目官方无关。

- 上游项目：https://github.com/mpvRex/REX-Player
- 本 fork 仓库：https://github.com/SeptimusX/RexQ
- 最新 Release：https://github.com/SeptimusX/RexQ/releases/latest

## 本 fork 的修改

### 1. 应用身份与构建目标

- 应用名改为 **RexQ**
- 包名（applicationId）改为 `com.septimusx.rexq`，可与原版 REX Player 共存，数据互不影响
- 仅打包 `arm64-v8a`（v8a）原生库，移除 32 位 ARM、x86、x86_64 及 universal 构建
- 正式版 Release 使用独立密钥签名

### 2. 字幕显示区域

新增独立的 **Subtitle area: On screen / On video**（在屏幕上 / 在视频上）设置，与 **Scale by window**（按窗口缩放）完全解耦：

- `On screen`：允许字幕进入视频画面外的上下/左右黑边
- `On video`：字幕限制在实际视频画面内，同时仍可按窗口缩放字号
- 同时支持主字幕、副字幕和 ASS 字幕，并修正 `On video` 模式下拖动/捏合字幕的触摸命中区域
- 新安装默认 `On video`；旧版按原来的 `sub_scale_by_window` 自动迁移，且只迁移一次

### 3. 移除更新功能

- 删除应用内检查更新、自动检查更新开关、更新提示弹窗和“关于”页面的更新入口
- 删除 `UpdateFeature.kt` 及对应单元测试

### 4. 移除 yt-dlp 插件集成

- 删除 yt-dlp 设置页和设置搜索入口
- 删除 AIDL 服务/回调接口，`AndroidManifest.xml` 不再声明 yt-dlp 权限、包查询或服务绑定
- 移除播放列表的 YouTube 导入卡片/对话框、播放链接中的 YouTube 列表提示
- 移除播放器的网页流解析、画质切换、备用音轨、网页字幕与网页章节注入流程；画质按钮不再出现在默认布局中
- `YtDlClient` 仅保留惰性兼容壳，不再查询、绑定或信任任何配套插件
- 移除后，YouTube 等依赖外部提取器的网页链接不再解析；本地文件、SMB/WebDAV/FTP、直链媒体和普通 M3U 播放不受影响

## 主要改动位置

- 应用身份与 ABI：`app/build.gradle.kts`
- 字幕区域偏好：`app/src/main/kotlin/xyz/mpv/rex/preferences/SubtitlesPreferences.kt`
- 字幕 mpv 属性统一映射：`app/src/main/kotlin/xyz/mpv/rex/ui/player/SubtitleLayout.kt`
- 字幕设置界面：`PlayerActivity.kt`、`MPVView.kt`、字幕设置面板与全局字幕设置页
- 更新移除：`MainActivity.kt`、`AboutScreen.kt`
- yt-dlp 移除：`AndroidManifest.xml`、`YtDlClient.kt`、`PlaylistRepository.kt`、`PlayerActivity.kt`、`PlayerViewModel.kt` 及相关播放器控件

## 下载与安装

- 最新版本：https://github.com/SeptimusX/RexQ/releases/latest
- Release 资产：`RexQ-v6.1.0-arm64-v8a.apk`
- 仅支持 `arm64-v8a` 设备，Android 8.0 及以上

## 上游与许可

- 上游项目：https://github.com/mpvRex/REX-Player
- 本仓库保留上游的 Apache License 2.0，见 [LICENSE](LICENSE)
- 本 fork 的非官方修改不隶属于 REX Player 上游项目
