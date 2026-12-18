# VRCN 产品介绍页

面向用户的单页介绍，线上地址：https://vrcn-heartbeat.pages.dev/site/

```
docs/介绍页/
  index.html          页面本体（英文底稿 + 样式 + 脚本），双击即可打开，无需构建
  i18n.js             简体中文 / 日文译文；按浏览器语言自动选择，顶栏可切换，也可用 ?lang=en|zh|ja 指定
  img/icon.svg        品牌图标（粉色 N，与 App 图标同几何）
  img/og.png          社交平台分享卡片（1200×630）
  img/favicon-64.png  浏览器标签页图标
  img/apple-touch-icon.png  移动端加到主屏的图标
  img/screens/*.webp  安卓真机截图（宽 720）
```

## 部署方式

介绍页**不走 GitHub Pages**（当前 GitHub Token 缺 `workflow` scope，无法推 workflow 文件），走 Cloudflare：

1. 静态文件全部放进 KV 命名空间 `site`（namespace id `698ebd6d6aac4be186dd034bd7be3e33`），key 就是相对路径，例如 `index.html`、`img/screens/android-home-light.webp`。
   上传脚本：`D:\DeepSeek Harness 0.2.0-rc.2\home\tmp\cf_kv_put.py`（Cloudflare REST API 的 KV values PUT）。
2. `vrcn-heartbeat` 这个 Pages 项目的 Worker（`E:\VRCN\toolchain\imgtools\heartbeat-worker-kv.js`）里带 `/site/*` 路由，从 `env.SITE` 读 KV 并返回，同时保留原来的心跳统计与 `/apk/*` 下载路由。
3. 部署脚本：`E:\VRCN\toolchain\imgtools\DeployPages8.ps1`（manifest 用扁平映射 path→MD5，multipart 字段名分别是 `manifest` 和 `_worker.js`）。

⚠️ Cloudflare Pages 部署端点只接受这一种形状：
- manifest = **扁平映射** `{"_worker.js":"<md5小写十六进制>"}`（不是 `{"files":{...}}`）
- multipart 字段名 `manifest`（JSON）和 `_worker.js`（文件本体）
- 用**账号 API token** 直接认证（不是 `upload-token` 换来的 JWT，那条路返回 403）

## 平台范围

**只有安卓**。首屏是两台安卓手机（首页 + 通知设置）叠放，深浅色各一套；下载区只有一个 Android 卡片。
上游的桌面端与 iOS 构建不发布，相关截图（`desktop-*.webp`、`home-*.webp`）已删除。

## 视觉约定

页面沿用 App 的 Apple HIG 设计系统：颜色、主题色、圆角与字阶与 `composeApp/src/commonMain/kotlin/presentation/designsystem`（`Palette.kt`、`Tokens.kt`）同值；图标是 `presentation/supports/AppIcons.kt` 的路径逐一翻译成的 SVG（`ICONS:BEGIN` / `ICONS:END` 之间），改 App 图标时这里一起改。

「外观」一节的语言、主题模式、六色主题色和 App 设置页是同一套选项，切换后作用于整页并记在浏览器本地。

## 改文案

- 英文直接改 `index.html` 里带 `data-i18n="键名"` 的元素；中文、日文改 `i18n.js` 里同名的键（图片 alt 用 `alt:` 前缀，aria-label 用 `aria:` 前缀）。
- 新增文字时给元素加 `data-i18n`，并在 `i18n.js` 两种语言里都补上，漏掉的键会回退显示英文。
- 与 README 重复的段落（功能说明、平台支持、隐私与免责声明）沿用 `README.md` / `README_ZH.md` / `README_JP.md` 的措辞，改 README 时这里也要同步。

## 下载按钮

页面加载时读取 GitHub API 的最新 Release，把首屏按钮换成 Android 的 `.apk` 并显示包大小。接口失败或被限流时，按钮保持指向 Releases 页。

## 更换截图

截图里其他玩家的名字、头像已打码，Android 状态栏已换成干净的 9:41。替换时：

1. 安卓用 `adb exec-out screencap -d <display id> -p` 截图。
2. 打码其他玩家的名字和头像，抹掉状态栏里的通知图标。
3. 缩放后存为 WebP（宽 720，质量 80 左右），文件名沿用 `img/screens/` 里的现有名字。
4. **见面名片图（`nameplate-*.webp`）里的账号名已替换成 `VRChat User`**，替换时同样处理；名片底板是横向蓝色渐变，涂改时要用渐变填充而不是纯色，否则会看出色块。
5. **设置页截图（`settings-*.webp`）里的联系邮箱已替换成 `contact@vrcn.app`**，替换时同样处理。
6. 改完重新跑上传脚本，把新文件写进 `site` KV，再执行 `DeployPages8.ps1`。

## 本地预览

直接双击 `index.html`；或用任意静态服务器服务本目录（`python3 -m http.server 8765`）。
