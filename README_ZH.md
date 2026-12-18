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
  <img src="docs/介绍页/img/screens/android-home-light.webp" width="300" alt="VRCN 安卓首页，按位置列出好友所在的房间和实例"/>
  <img src="docs/介绍页/img/screens/android-notifications.webp" width="300" alt="VRCN 通知设置，包含 Boop 提醒、好友请求、群组通知和后台监控开关"/>
</div>

VRCN 是一款给安卓手机用的 VRChat 伴侣应用。它让你关心的人和地方一触即达：谁在线、在哪个世界、哪个实例还来得及冲进去，画廊和见面名片也随时带在口袋里。

- **随时知道大家在哪** —— 首页按位置分组好友，值得去的世界永远只有一次滑动之遥。
- **不错过每一次敲门** —— 后台监控持续记录好友状态、Boop、好友请求和群组事件，应用关着也能收到系统通知。
- **不用切应用就能操作** —— 直接进实例、自己邀请、发送 Boop、接受请求，手机上一步到位。
- **随身带着你的内容** —— 上传照片到 VRChat 画廊、把游戏内截图存回手机、把原图分享给任意应用。
- **线下见面有面子** —— 全屏见面名片，带头像、状态、语言和资料二维码。
- **应用内直接更新** —— 新版本在应用内下载安装，不用自己到处找 APK。

[下载最新版本](https://github.com/Allusiro/VRCN/releases/latest) · [全部版本](https://github.com/Allusiro/VRCN/releases) · [隐私政策](privacy-policy.md)

</div>

## 主要功能

### 社交关系与共同经历

- **按位置看好友**：好友按所在位置分组浏览，点开即可进入世界或实例。
- **好友活动记录**：从个人主页回看上下线、世界切换、状态和简介的每一次变化。
- **一起玩过多久**：查看上次见面时间、见面次数和累计游玩时长。
- **共同关系**：不离开主页就能发现共同好友和共同群组。

<div align="center">
  <img src="docs/介绍页/img/screens/android-network.webp" width="300" alt="VRCN 好友关系图，展示好友之间的连接"/>
</div>

> 活动记录和见面时长只统计 VRCN 在运行期间观察到的数据。开启后台监控后，应用退到后台仍会继续记录。这不是完整的 VRChat 账号历史。

### 手机快捷操作与游戏内互动

- **剪贴板识别**：复制 VRChat 用户、世界、群组或模型的链接，回到 VRCN 确认后直达。
- **在 VRCN 里打开 vrchat.com 链接**：安卓 12 及以上，在 VRCN 的应用信息 → **默认打开方式** → **添加链接** 里加入 `vrchat.com` 和 `www.vrchat.com`，之后这些链接会直接由 VRCN 打开。
- **原生分享**：通过安卓系统分享面板分享公开主页链接。
- **立刻行动**：查看好友所在实例、自己邀请、发送 Boop、处理好友请求与邀请。

### 手机与 VRChat+ 画廊双向互通

- **从手机到 VRChat**：挑选手机里的图片，裁剪预览后上传到 VRChat+ 画廊。
- **从 VRChat 到手机**：把游戏内拍摄并同步到画廊的照片存进系统相册。
- **原图分享**：打开画廊或 Prints 图片后通过安卓分享面板发送原图，不会再在相册里存一份副本。
- **手机端相册管理**：浏览、放大、下载、批量删除画廊内容；非 VRChat+ 用户也能查看 Prints。

<div align="center">
  <img src="docs/介绍页/img/screens/android-gallery.webp" width="300" alt="安卓上的 VRChat+ 画廊，含照片分类和上传入口"/>
</div>

### 安卓实时提醒

- 按常用群组过滤上下线提醒，支持允许/禁止两种模式和逐好友覆盖。
- 接收 Boop、好友请求、群组事件和 VRChat 服务状态提醒。
- 保持可选的后台监控，需要时一键跳转到通知或电池管理设置。
- 在应用内的通知中心统一查看并处理所有事件。

<div align="center">
  <img src="docs/介绍页/img/screens/android-home-dark.webp" width="300" alt="VRCN 深色主题首页"/>
</div>

### 线下见面名片

- 在首页长按自己的头像，打开为线下见面设计的全屏名片。
- 可选 Info Bar、Spotlight、Side Tag 三种模板，竖屏与横屏各有独立排版。
- 背景可用资料主页背景、本地照片或 VRChat 画廊内容，并展示状态、语言、群组身份和资料特效。
- 最多可加四个二维码（VRChat 资料主页和资料社交链接），并把名片保存到系统相册。

<div align="center">
  <img src="docs/介绍页/img/screens/nameplate-infobar.webp" width="300" alt="Info Bar 模板的全屏见面名片，含照片、名字、语言标识和资料二维码"/>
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
| 安卓 | 完整支持 | 原生提醒、后台好友监控、vrchat.com 链接接管。需 Android 7.0（API 24）及以上 |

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
