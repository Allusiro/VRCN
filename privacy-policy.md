# Privacy Policy for VRCN

**Last Updated:** September 25, 2026

## 1. Overview

VRCN is an open-source, third-party companion application for VRChat. VRCN is an unofficial app: it is not affiliated with, endorsed by, or sponsored by VRChat Inc. VRChat is a trademark of VRChat Inc.

VRCN's developers do not operate an analytics, advertising, telemetry, or user-data collection backend for the app.

VRCN must communicate with third-party services to provide its features. This policy explains what remains on your device and what is sent to those services.

## 2. Data stored on your device

Depending on the features you use, VRCN may store the following locally:

- account identifiers, settings, favorite groups, and authenticated VRChat session credentials;
- cached friend, user, world, group, avatar, notification, and gallery information;
- friend activity observed by VRCN, including presence changes, visited worlds, meetings, and time-together summaries;
- friend-network cache data;
- meetup-card configuration, selected local images, and downloaded profile decorations.

Authentication credentials use the platform's secure storage where available. Other application data is stored in VRCN's local app storage. Exported screenshots, gallery images, and meetup cards are written to a location you select or to the system photo gallery.

On iOS, VRCN only asks for permission to add photos to your library when you save an image; it cannot read your existing photos. Images you choose to upload are picked through the system photo picker, which shares only the images you select.

VRCN does not upload locally generated friend-activity statistics or friend-network data to a server operated by the VRCN developers.

## 3. Third-party network communication

VRCN sends requests directly to services needed for the action you request:

- **VRChat services:** authentication, profiles, friends, presence, worlds, instances, groups, notifications, avatars, inventory, and gallery operations, plus any report you choose to submit (the reported content, the category and reason you pick, and optional details) for review by VRChat's moderation team. Requests identify the app by its name, version, and project page, as VRChat requires. Information sent to VRChat is handled under VRChat's own privacy policy and terms.
- **GitHub:** builds distributed through GitHub Releases check the VRCN repository's latest public release. GitHub may receive standard network information such as your IP address and user-agent information.
- **Apple App Store:** builds installed from the App Store look up VRCN's current App Store version, sending the app's bundle identifier and your device's region, so VRCN can tell you when an update is available. Apple may receive standard network information such as your IP address and user-agent information. These builds do not contact GitHub; updates are installed through the App Store.
- **Google Play:** builds installed from Google Play ask the Google Play app on your device whether a newer version is available and open VRCN's Google Play page when you choose to update. These builds do not contact GitHub; updates are installed through Google Play.
- **Media hosts referenced by VRChat:** downloading profile images, world images, avatar images, and profile decorations for display or local caching.

When you explicitly upload a gallery image or avatar cover, the selected image is processed on your device and then sent to VRChat. VRCN does not proxy these requests through a VRCN-operated server.

## 4. Clipboard and external links

When VRCN returns to the foreground, it may inspect clipboard text locally for an exact supported VRChat URL or content ID. Unrelated clipboard text is ignored. VRCN asks for confirmation before resolving a clipboard target through the VRChat API.

On supported platforms, a `vrchat.com` link opened from another app can also be handed directly to VRCN. VRCN validates supported official URL formats before requesting the target content.

## 5. Notifications and background monitoring

On Android, optional background friend monitoring communicates with VRChat while the foreground service is active. VRCN can create local system notifications for selected friend activity, requests, group events, Boop events, and VRChat service status. Notification preferences and observed activity remain in local app storage.

Background monitoring is opt-in and can be disabled from VRCN's notification settings. Android notification permission and battery-management behavior are controlled by the operating system.

## 6. Analytics, advertising, and sharing

VRCN contains no developer-operated analytics or advertising service and does not sell personal information. The VRCN developers do not receive the local social statistics described above.

Third-party services contacted by the app process requests under their own policies. Information may also leave VRCN when you deliberately use the system share sheet, save an export to shared storage, or open a link in another application.

## 7. Your controls

You can disable Android background monitoring and individual notification categories, clear VRCN's cache, remove exported images from system storage, or uninstall the app to remove its private local data. Signing out removes the active authenticated session; platform backups may remain subject to your operating-system backup settings.

## 8. Children's privacy

VRCN does not knowingly collect information through a developer-operated service, including information from children. Use of VRChat remains subject to VRChat's age requirements and policies.

## 9. Changes to this policy

If VRCN's data practices change, this policy will be updated with a new revision date.

## 10. Contact

For privacy questions, contact **592926391@qq.com**.
