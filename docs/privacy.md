---
title: BouncyBubbles Privacy Policy
---

# BouncyBubbles privacy policy

**Last updated: 2026-12-06**

This policy covers the BouncyBubbles Android app (package `com.tbse.bouncybubbles`), published on Google Play by TBS Enterprises. BouncyBubbles is a fidget toy: glossy bubbles that float over your other apps, plus a small air hockey game.

## What data the app collects

BouncyBubbles 1.1.0 and later uses Google Analytics for Firebase to collect anonymous usage data to improve the app. This includes app interactions such as screen views, bubble counts, air hockey scores and whether overlay access was granted, basic app and device information, and a randomly generated app-instance ID. Google Analytics derives approximate location from masked IP addresses. Analytics data is encrypted in transit and processed by Google for analytics. See [Google’s Privacy Policy](https://policies.google.com/privacy).

BouncyBubbles has no ads or accounts. It does not collect Advertising IDs, names, contact details, screen contents or sensor readings. Analytics collection is part of using the app. BouncyBubbles does not provide a way to request deletion of analytics data.

The settings you choose on the launcher screen (bubble count, size, gravity, bounciness) are held in memory only while the app is open.

## Permissions and why the app needs them

- **Display over other apps (`SYSTEM_ALERT_WINDOW`).** This lets the bubbles, and the optional floating air hockey table, appear on top of whatever app you are using. That is the whole point of the app. The bubbles are small separate windows. They cannot see, read, record or change what other apps show, and taps that miss a bubble go to the app underneath. You choose whether to grant this in Android settings and can turn it off at any time. Without it, you can still play full-screen air hockey inside the app.
- **Foreground service (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`).** This keeps the bubbles running while you use other apps, and only after you tap Launch. While it runs, an ongoing notification shows a **Stop** action. You can also stop the bubbles from the floating button's menu or from the app's main screen.
- **Notifications (`POST_NOTIFICATIONS`, Android 13 and later).** Used only for that "running" notification with its Stop action. If you decline, the bubbles still work and you can stop them from the floating button or the app.

- **Internet and network state (`INTERNET`, `ACCESS_NETWORK_STATE`).** Used to send analytics events securely.

The app also reads the phone's motion sensor (accelerometer) so the bubbles roll when you tilt the phone. Sensor readings are used immediately on the device and are never stored or sent anywhere. Android does not require a permission for this.

## Children

BouncyBubbles is not directed at children under 13.

## Changes to this policy

If this policy changes, the "Last updated" date above will change and the new version will be published at this address.

## Contact

TBS Enterprises: <elliptic1@gmail.com>
