<div align="center">

# <img src="image/Logo.png" width="50" height="50" alt="VRCN logo"/> VRCN

**Languages / 语言 / 言語:**<br>
[English](README.md) · [中文](README_ZH.md) · [日本語](README_JP.md)

[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat&labelColor=6e6e73)](https://opensource.org/licenses/MIT)
[![GitHub release](https://img.shields.io/github/release/Allusiro/VRCN.svg?style=flat&labelColor=6e6e73)](https://github.com/Allusiro/VRCN/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Allusiro/VRCN/total?style=flat&labelColor=6e6e73&color=6451f1)](https://github.com/Allusiro/VRCN/releases/latest)
[![Android](https://img.shields.io/badge/Android-APK-blue.svg?style=flat&labelColor=6e6e73)](https://github.com/Allusiro/VRCN/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-blue.svg?style=flat&labelColor=6e6e73&logo=kotlin)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.10.3-blue.svg?style=flat&labelColor=6e6e73)](https://www.jetbrains.com/lp/compose-multiplatform/)

## Your VRChat life, in your pocket

<div align="center">
  <img src="docs/介绍页/img/screens/readme-01-home-location.webp" width="300" alt="VRCN home screen in dark mode on Android, with the Location view selected and cards listing the rooms and instances friends are in"/>
  <img src="docs/介绍页/img/screens/readme-02-notifications.webp" width="300" alt="VRCN Notifications and background settings on Android, with switches for friend online and offline alerts, Boop alerts, friend requests, group notifications, VRChat service status and background monitoring"/>
</div>

VRCN is an Android companion for VRChat. It keeps the people and places you care about close at hand: see which friends are online and where they are, invite yourself to join a friend's instance, and carry your gallery photos and meetup name cards on your phone.

- **Find friends by location** — the home screen groups your friends by where they are, so you can browse worlds and instances from one list.
- **Keep up with activity** — optional background monitoring keeps watch on friend status, Boops, requests and group events while the app is in the background. System notifications depend on permissions and device battery settings.
- **Act in the app** — inspect a friend's instance, invite yourself to join, send a Boop, or respond to friend requests and invitations from your phone.
- **Carry your content** — upload photos to supported VRChat+ Gallery categories, save synced in-game shots back to your phone, and share an original image from its preview.
- **Show up in person** — full-screen meetup name cards you can configure with an avatar, status, languages, profile QR codes and more.
- **Update from the app** — check for updates and download the Android APK in the app, then continue in the system installer. Android may ask you to allow installs from VRCN; no manual APK hunting.

[Download the latest release](https://github.com/Allusiro/VRCN/releases/latest) · [All releases](https://github.com/Allusiro/VRCN/releases) · [Privacy policy](privacy-policy.md)

</div>

## What you can do

### Social graph and shared history

- **Friends by location**: browse your circle grouped by where they are, then open a world or instance from the list.
- **Friend activity history**: revisit online and offline events, world changes, status updates and bio changes from a profile.
- **Time together**: see when you last met, how often you met, and how much observed activity overlapped.
- **Mutual context**: discover mutual friends and mutual groups without leaving the profile flow.

<div align="center">
  <img src="docs/介绍页/img/screens/readme-03-network.webp" width="300" alt="VRCN friend network on Android in dark mode, with the Community view selected, a coloured-dot legend, and densely connected avatar and placeholder nodes over coloured regions of the graph"/>
</div>

> Activity and time-together data cover only what VRCN observed while running. On Android, optional background monitoring keeps that observation going while the app is in the background. This is not a complete VRChat account history.

### Mobile shortcuts and in-game interaction

- **Clipboard recognition**: copy a supported official VRChat user, world, group or avatar URL, return to VRCN and confirm to open it.
- **Open supported official VRChat links in VRCN**: on Android 12 and later, add `vrchat.com` and `www.vrchat.com` under VRCN's app info → **Open by default** → **Add link**. VRCN can then handle supported links for these domains instead of sending them to the browser.
- **System sharing**: send supported official user, world, group or avatar links through the Android share sheet.
- **Take action**: inspect a friend's instance, invite yourself to join, send a Boop, and respond to friend requests or invitations.

### Phone photos and VRChat Gallery: upload, save and share

- **From phone to VRChat**: choose an image from your phone and upload it to a supported VRChat+ Gallery category. Print images go through a crop-and-preview editor before upload; uploading requires VRC+.
- **From VRChat to phone**: save photos taken in-game and synced to the Gallery into your system photo library.
- **Direct image sharing**: open a Gallery or Print image and share the original file through the Android share sheet, without leaving a second copy in your library.
- **Gallery management in the app**: browse and zoom previews, save images to your phone, and batch-delete Gallery items. Non-VRC+ users can still view Prints.

<div align="center">
  <img src="docs/介绍页/img/screens/readme-04-gallery.webp" width="300" alt="VRCN Gallery on Android in dark mode, with Gallery, Print, Icon and a partially cropped Emoji category tab; Print is selected above a two-column grid of rounded thumbnails"/>
</div>

### Android alerts and background monitoring

Alerts come from events VRCN receives while monitoring is enabled. System notification delivery also depends on notification permissions and device battery settings.

- Apply favourite-group rules to online and offline alerts, using exclude-selected or only-selected modes, with per-friend overrides.
- Configure alerts for Boops, friend requests, group announcements, events and moderation messages, and VRChat service outages and recovery.
- Enable optional background monitoring on Android, and use the shortcuts to notification permissions or battery-management settings when needed.
- Open the dedicated notification center to review notifications and respond in the app.
- Rules apply to future observations only and do not replay previously cached history.

<div align="center">
  <img src="docs/介绍页/img/screens/readme-05-home-dark.webp" width="300" alt="VRCN home screen in dark mode on Android, with the Location view selected and a vertical list of the rooms and instances friends are in"/>
</div>

### Meetup name card

- Long-press your avatar on Home to open a full-screen card designed to be held up at an in-person meetup.
- Choose Info Bar, Spotlight or Side Tag templates, each with independent portrait and landscape layouts.
- Use your profile background, a photo from your phone, or VRChat Gallery content, and choose optional details such as status, languages and primary group, along with VRChat avatar frames and profile or nameplate effects.
- Add up to four QR codes for your VRChat profile and the social links on it, then save the finished card to your phone's photo library.

The screenshot below shows the profile page, not a meetup name card. The name-card feature described above is separate from this image.

<div align="center">
  <img src="docs/介绍页/img/screens/readme-06-profile.webp" width="300" alt="VRCN profile page on Android in dark mode, with a character cover image, account name and badges, level and check-in progress, and a personal bio card at the bottom"/>
</div>

## More capabilities

- **Profile and content**: edit status, bio, languages, pronouns and social links; browse created worlds, avatars and favourite worlds.
- **Worlds and groups**: search worlds and groups; inspect instances, recently visited worlds, group posts, members, galleries and group instances.
- **Avatar management**: view avatar details, switch or copy available avatars, and edit the name, description and cover of avatars you uploaded.
- **Accounts and UI**: multiple accounts, email and 2FA authentication, four UI languages, themes, shared transitions and adaptive layouts.
- **Level system**: track your in-app progress with badges and levels that reward returning players.

## Platform support

| Platform | Status | Notes |
| --- | --- | --- |
| Android | Full | Android system alerts, optional background monitoring and handling of supported official VRChat links. Android 7.0 (API 24) or newer |

Desktop and iOS builds are not published for this project yet. The codebase is written with Kotlin Multiplatform, so additional targets are possible in the future.

## Technology

- Kotlin Multiplatform 2.2.20 and Compose Multiplatform 1.10.3
- Ktor, kotlinx.serialization, Room and Coil
- Koin, Lifecycle ViewModel, Navigation 3 and Material 3 Adaptive
- Android minSdk 24, targetSdk 36, compileSdk 36

## Privacy and disclaimer

- Friend activity, caches and meetup-card configuration stay on your device. See the [privacy policy](privacy-policy.md).
- VRCN is not affiliated with VRChat Inc. and does not represent its views or opinions.
- VRCN does not modify the game client. Use it responsibly, and follow the [VRChat Terms of Service](https://hello.vrchat.com/legal) and applicable laws.
- The authors are not responsible for damage caused by using this application.

## License and credits

VRCN is open source under the [MIT License](LICENSE).

This project is a fork of the MIT-licensed [VRCM](https://github.com/vrcm-team/VRCM) project by KAMOsama, adapted and rebranded for Android-only distribution. The original copyright notice is retained in `LICENSE` as required by the MIT terms. Our contributions to this fork are described in the release notes.

Bug reports and feature requests are welcome — please open an issue on this repository.

<div align="center">

[Report an issue](https://github.com/Allusiro/VRCN/issues) · [Suggest a feature](https://github.com/Allusiro/VRCN/discussions)

</div>
