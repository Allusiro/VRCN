<div align="center">

# <img src="image/Logo.png" width="50" height="50" alt="VRCN logo"/> VRCN

**语言 / Languages / 言語:**<br>
[English](README.md) · [中文](README_ZH.md) · [日本語](README_JP.md)

[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat&labelColor=6e6e73)](https://opensource.org/licenses/MIT)
[![GitHub release](https://img.shields.io/github/release/Allusiro/VRCN.svg?style=flat&labelColor=6e6e73)](https://github.com/Allusiro/VRCN/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Allusiro/VRCN/total?style=flat&labelColor=6e6e73&color=6451f1)](https://github.com/Allusiro/VRCN/releases/latest)
[![Android](https://img.shields.io/badge/Android-APK-blue.svg?style=flat&labelColor=6e6e73)](https://github.com/Allusiro/VRCN/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-blue.svg?style=flat&labelColor=6e6e73&logo=kotlin)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.10.3-blue.svg?style=flat&labelColor=6e6e73)](https://www.jetbrains.com/lp/compose-multiplatform/)

## 把 VRChat 装进口袋

<div align="center">
  <img src="docs/介绍页/img/screens/readme-01-home-location.webp" width="300" alt="VRCN 安卓首页深色界面，选中「位置」视图，卡片列出好友所在的房间和实例"/>
  <img src="docs/介绍页/img/screens/readme-02-notifications.webp" width="300" alt="VRCN 安卓「通知与后台」设置页，含好友上线提醒、下线提醒、戳戳提醒、好友请求、群组通知、VRChat 服务状态提醒和后台监测开关"/>
</div>

VRCN 是一款给安卓手机用的 VRChat 伴侣应用。它把你在意的人和地方放在手边：查看谁在线、在哪里，邀请自己加入好友所在的实例，还能在手机上浏览图库照片、准备见面名片。

- **按位置找好友** —— 首页按好友所在的位置分组，方便你在同一份列表里浏览世界和实例。
- **留意好友动态** —— 可选的后台监测在应用退到后台时继续留意好友状态、Boop、好友请求和群组事件。系统通知的送达还受通知权限和设备电池设置影响。
- **在应用内操作** —— 查看好友所在的实例、邀请自己加入、发送 Boop，或回应好友请求与邀请，都在手机上完成。
- **随身带着你的内容** —— 把照片上传到受支持的 VRChat+ 画廊分类，把游戏内同步的照片存回手机，还能从预览页分享原图。
- **线下见面有面子** —— 全屏见面名片，可按需配置头像、状态、语言、资料二维码等内容。
- **应用内检查更新** —— 在应用内检查更新并下载 Android APK，再交给系统安装器完成安装。安卓可能提示授予 VRCN 安装权限，无需自行寻找 APK。

[下载最新版本](https://github.com/Allusiro/VRCN/releases/latest) · [全部版本](https://github.com/Allusiro/VRCN/releases) · [隐私政策](privacy-policy.md)

</div>

## 主要功能

### 社交关系与共同经历

- **按位置看好友**：好友按所在位置分组浏览，点开即可进入世界或实例。
- **好友活动记录**：从个人主页回看观察到的上下线、世界切换、状态和简介变化。
- **一起玩过多久**：查看上次见面时间、见面次数，以及观察到的活动重叠时长。
- **共同关系**：不离开主页就能发现共同好友和共同群组。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-03-network.webp" width="300" alt="VRCN 安卓深色好友关系网页面，选中「社区」视图，上方有彩色圆点图例，图中彩色色块上分布着密集的头像和占位节点，并以连线相接"/>
</div>

> 活动记录和共处时长只统计 VRCN 在运行期间观察到的数据。在安卓上开启可选的后台监测后，应用退到后台仍会继续观察。这不是完整的 VRChat 账号历史。

### 手机快捷操作与游戏内互动

- **剪贴板识别**：复制受支持的 VRChat 官方用户、世界、群组或模型链接，回到 VRCN 确认后打开。
- **在 VRCN 里打开受支持的官方 VRChat 链接**：安卓 12 及以上，在 VRCN 的应用信息 → **默认打开方式** → **添加链接** 里加入 `vrchat.com` 和 `www.vrchat.com`。完成设置后，这两个域名下受支持的链接可由 VRCN 处理，不必交给浏览器。
- **系统分享**：通过安卓系统分享面板发送受支持的 VRChat 官方用户、世界、群组或模型链接。
- **直接互动**：查看好友所在实例、邀请自己加入、发送 Boop，并回应好友请求与邀请。

### 手机照片与 VRChat 画廊：上传、保存与分享

- **从手机到 VRChat**：挑选手机里的图片，上传到受支持的 VRChat+ 画廊分类。Print 图片会先进入裁剪预览编辑器；上传需要 VRC+。
- **从 VRChat 到手机**：把游戏内拍摄并同步到画廊的照片存进系统相册。
- **原图分享**：打开 Gallery 或 Prints 图片后，通过安卓系统分享面板发送原图；这个操作不会额外写入系统相册。
- **在应用内管理图库**：浏览和缩放预览、把图片保存到手机，以及批量删除 Gallery 内容。非 VRC+ 用户也可以查看 Prints。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-04-gallery.webp" width="300" alt="VRCN 安卓深色图库页面，顶部有 Gallery、Print、Icon 和右侧部分露出的 Emoji 分类标签，当前选中 Print，下方以两列圆角缩略图展示图片"/>
</div>

### 安卓系统提醒与后台监测

系统提醒来自 VRCN 在监测启用时收到的事件，送达还受通知权限和设备电池设置影响。

- 为上下线提醒应用收藏分组规则：排除选中的成员，或只提醒选中的成员，并可为单个好友覆盖设置。
- 按需配置 Boop、好友请求、群组公告、活动和管理消息，以及 VRChat 服务异常与恢复提醒。
- 在安卓上启用可选的后台监测，需要时可直接前往通知权限或电池管理设置。
- 在独立的应用内通知中心查看通知并回应。
- 规则只作用于之后的观察，不会回放已缓存的历史记录。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-05-home-dark.webp" width="300" alt="VRCN 安卓深色主题首页，选中「位置」视图，纵向列出好友所在的房间和实例"/>
</div>

### 线下见面名片

- 在首页长按自己的头像，打开为线下见面设计的全屏名片。
- 可选 Info Bar、Spotlight、Side Tag 三种模板，竖屏与横屏各有独立排版。
- 背景可用资料主页背景、手机里的照片或 VRChat Gallery 内容；状态、语言、主选群组等资料可按需选择，还可加入 VRChat 头像框、资料特效或铭牌特效。
- 最多可加四个二维码（VRChat 资料主页和资料中的社交链接），完成后可把名片保存到手机的系统相册。

下方截图展示的是个人资料页，并非线下见面名片；上面介绍的名片功能与这张图各自独立。

<div align="center">
  <img src="docs/介绍页/img/screens/readme-06-profile.webp" width="300" alt="VRCN 安卓深色个人资料页，显示角色封面、账号名称和徽章、等级与签到进度，以及底部的个人简介卡"/>
</div>

## 更多能力

- **资料与内容**：编辑状态、简介、语言、代词和社交链接；浏览创建的世界、模型和收藏的世界。
- **世界与群组**：搜索世界和群组；查看实例、最近访问的世界、群组公告、成员、画廊和群组实例。
- **模型管理**：查看模型详情，切换或复制可用模型，编辑自己上传模型的名称、简介和封面。
- **账号与界面**：多账号、邮箱与 2FA 登录、四种界面语言、主题、共享转场和自适应布局。
- **等级系统**：用等级和徽章记录应用内进度，给回访玩家更多反馈。

## 平台支持

| 平台 | 状态 | 说明 |
| --- | --- | --- |
| 安卓 | 完整支持 | 安卓系统提醒、可选的后台监测，以及受支持的 VRChat 官方链接处理。需 Android 7.0（API 24）及以上 |

桌面端和 iOS 版本暂未发布。代码基于 Kotlin Multiplatform 编写，未来有扩展更多平台的空间。

## 技术栈

- Kotlin Multiplatform 2.2.20 和 Compose Multiplatform 1.10.3
- Ktor、kotlinx.serialization、Room、Coil
- Koin、Lifecycle ViewModel、Navigation 3、Material 3 Adaptive
- Android minSdk 24、targetSdk 36、compileSdk 36

## 隐私与免责声明

- 好友活动、本地缓存和见面名片配置均保留在你的设备上，详见[隐私政策](privacy-policy.md)。
- VRCN 与 VRChat Inc. 无隶属关系，不代表其立场或观点。
- VRCN 不修改游戏客户端。请合理使用，并遵守 [VRChat 服务条款](https://hello.vrchat.com/legal)和适用法律。
- 作者不对因使用本应用造成的损失负责。

## 许可证与致谢

VRCN 基于 [MIT 许可证](LICENSE)开源。

本项目是 MIT 授权的开源项目 [VRCM](https://github.com/vrcm-team/VRCM)（原作者 KAMOsama）的分支，已针对安卓单平台分发做出改造与品牌重塑。按 MIT 条款要求，原始版权声明保留在 `LICENSE` 中。本分支的改动记录在各版本发布说明里。

欢迎提交问题和功能建议 —— 请在本仓库创建 issue。

<div align="center">

[反馈问题](https://github.com/Allusiro/VRCN/issues) · [提出建议](https://github.com/Allusiro/VRCN/discussions)

</div>
