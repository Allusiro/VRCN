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
  <img src="docs/介绍页/img/screens/android-home-light.webp" width="300" alt="VRCN home screen on an Android phone, listing the worlds and instances your friends are in"/>
  <img src="docs/介绍页/img/screens/android-notifications.webp" width="300" alt="VRCN notification settings with toggles for Boop alerts, friend requests, group notifications and background monitoring"/>
</div>

VRCN is an Android companion for VRChat. It keeps the people and places you care about one tap away: see which friends are online and where they are, get pulled into the right instance before the moment passes, and carry your gallery and your meetup cards in your pocket.

- **Know where everyone is** — the home screen groups your friends by location, so a world worth joining is never more than a scroll away.
- **Never miss a knock** — background monitoring keeps friend status, Boops, requests and group events in reach, with system notifications that work while the app is closed.
- **Act without switching apps** — jump to an instance, invite yourself, send a Boop, or accept a request straight from your phone.
- **Carry your content** — upload photos to the VRChat gallery, save in-game shots back to your phone, and share the original image with any app.
- **Show up in person** — full-screen name cards for meetups, with your avatar, status, languages and profile QR codes.
- **Update in place** — new versions download and install from inside the app; no manual APK hunting.

[Download the latest release](https://github.com/Allusiro/VRCN/releases/latest) · [All releases](https://github.com/Allusiro/VRCN/releases) · [Privacy policy](privacy-policy.md)

</div>

## What you can do

### Social graph and shared history

- **Friends by location**: browse your circle grouped by where they are, then open a world or instance from the list.
- **Friend activity history**: revisit online and offline events, world changes, status updates and bio changes from a profile.
- **Time together**: see when you last met, how often you met, and how long you played together.
- **Mutual context**: discover mutual friends and mutual groups without leaving the profile flow.

<div align="center">
  <img src="docs/介绍页/img/screens/android-network.webp" width="300" alt="Friend network visualisation in VRCN, showing connections between your friends"/>
</div>

> Activity and time-together data cover only what VRCN observed while running. Background monitoring keeps that observation going while the app is in the background. This is not a complete VRChat account history.

### Mobile shortcuts and in-game interaction

- **Clipboard recognition**: copy a VRChat user, world, group or avatar URL, return to VRCN, confirm, and jump straight to it.
- **Open vrchat.com links in VRCN**: on Android 12 and later, add `vrchat.com` and `www.vrchat.com` under VRCN's app info → **Open by default** → **Add link**, and those links open here instead of the browser.
- **Native sharing**: send public profile links through the Android share sheet.
- **Act immediately**: inspect a friend's instance, invite yourself, send a Boop, and handle friend requests or invitations.

### Two-way phone gallery and VRChat+ Gallery workflow

- **From phone to VRChat**: pick an image from your phone, crop and preview it, then upload it to the VRChat+ Gallery.
- **From VRChat to phone**: save photos taken in-game and synced to the Gallery into your system photo library.
- **Direct image sharing**: open a Gallery or Print image and share the original file through the Android share sheet, without leaving a second copy in your library.
- **Mobile photo management**: browse, zoom, download and batch-delete Gallery content. Non-VRC+ users can still view Prints.

<div align="center">
  <img src="docs/介绍页/img/screens/android-gallery.webp" width="300" alt="VRChat+ Gallery on an Android phone, with photo categories and the upload action"/>
</div>

### Android real-time alerts

- Filter online and offline alerts by favourite group, with allow and deny modes plus per-friend overrides.
- Receive Boop, friend-request, group-event and VRChat service-status alerts.
- Keep optional background monitoring active, and jump straight to notification or battery-management settings when you need to.
- Review and act on everything from the dedicated in-app inbox.

<div align="center">
  <img src="docs/介绍页/img/screens/android-home-dark.webp" width="300" alt="VRCN home screen in dark theme"/>
</div>

### Meetup name card

- Long-press your avatar on Home to open a full-screen card designed to be held up at an in-person meetup.
- Choose Info Bar, Spotlight or Side Tag templates, each with independent portrait and landscape layouts.
- Use your profile background, a local photo, or VRChat Gallery content, and include status, languages, group identity and profile effects.
- Add up to four QR codes for your VRChat profile and social links, then save the card to your gallery.

<div align="center">
  <img src="docs/介绍页/img/screens/nameplate-infobar.webp" width="300" alt="Full-screen meetup name card with the Info Bar template, showing a photo, name, language flags and a profile QR code"/>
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
| Android | Full | Native alerts, background friend monitoring and vrchat.com link handling. Android 7.0 (API 24) or newer |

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
