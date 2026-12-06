# BouncyBubbles: Play Console answers (copy/paste, in Play Console order)

- **Package name:** `com.tbse.bouncybubbles`
- **Bundle:** `com.tbse.bouncybubbles-1.0.2.aab` (versionCode 3, versionName 1.0.2, targetSdk 36, minSdk 26)
- **Developer / contact email:** elliptic1@gmail.com
- **Privacy policy URL:** https://elliptic1.github.io/BouncyBubbles/privacy.html

> **Check before creating the app:** GitHub Actions on this repo uploaded a build of the OLD package `app.toddbsmith.bouncybubbles` (versionCode 2) to the Play **internal testing** track on 2026-06-04. Run 26925756091 has "Publish to internal: success". So a draft app with that package probably already exists in this Play Console account. This kit uses the new package `com.tbse.bouncybubbles`, as Todd asked. Grok Bot should look under All apps first. If the old BouncyBubbles draft is there, Todd decides whether to keep it or delete it (never-published drafts can be deleted) before creating the new app, so there aren't two "BouncyBubbles" entries.

---

## 1. Create app

| Field | Answer |
|---|---|
| App name | `BouncyBubbles: Fidget Toy` |
| Default language | English (United States) – en-US |
| App or game | **Game** |
| Free or paid | **Free** |
| Declarations | Tick both: Developer Program Policies, and US export laws |

## 2. Store listing (Grow > Store presence > Main store listing)

| Field | Answer |
|---|---|
| App name (30 max) | `BouncyBubbles: Fidget Toy` |
| Short description (80 max) | `Glossy bubbles float over your apps. Tilt to roll, flick to bounce, drag to pop.` |
| Full description | Paste `full-description.txt` |
| App icon | `icon-512.png` (512×512) |
| Feature graphic | `feature-graphic-1024x500.png` |
| Phone screenshots (in this order) | `phone-1-bubbles-1080x1920.png`, `phone-2-floating-menu-1080x1920.png`, `phone-3-permission-explained-1080x1920.png`, `phone-4-air-hockey-1080x1920.png`, `phone-5-permission-card-1080x1920.png` (all exactly 1080×1920) |
| Category | Game > **Casual** |
| Tags | Casual, Simulation (optional) |
| Contact email | elliptic1@gmail.com |
| Website | https://elliptic1.github.io/BouncyBubbles/ |
| Phone | leave blank |

**Were any listing images made with AI?** No. The icon and feature graphic were drawn by a Python/Pillow script (`generate_assets.py` in the repo) that paints gradient circles in the same palette the app uses. The screenshots are not AI-generated either. They were rendered at exactly 1080×1920 from the app's real UI code (launcher screen, permission dialog, air hockey table, bubble and floating-button views) on Robolectric's Android 14 native-graphics runtime. See `StoreScreenshotsTest.kt`. In shots 1 and 2, the bubble positions were placed by hand, because physics can't run in a still render, and shot 2 uses a plain gradient wallpaper. They show no third-party apps, icons or system UI.

## 3. App content (Policy > App content)

### Privacy policy
`https://elliptic1.github.io/BouncyBubbles/privacy.html`

### App access
**All functionality is available without any access restrictions.** No login. (The bubble overlay needs the user to grant Android's "Display over other apps" permission, but that isn't account access.)

### Ads
**No, my app does not contain ads.**

### Content rating (IARC questionnaire)
- Email: elliptic1@gmail.com
- Category: **Game** (casual: physics bubbles plus an air hockey mini-game)
- Violence: **No** to every question
- Fear / horror: **No**
- Sexuality / nudity: **No**
- Language (profanity, crude humor): **No**
- Controlled substances (drugs, alcohol, tobacco): **No**
- Gambling, simulated gambling, loot boxes: **No**
- Does the app let users interact or exchange content with each other? **No** (two-player air hockey is on the same phone; no network)
- Does it share the user's location with others? **No**
- Does it allow purchases of digital goods? **No**
- Is it a web browser or search engine? **No**
- Expected result: **Everyone / PEGI 3 / USK 0**

### Target audience and content
- Target age groups: **13–15, 16–17, 18 and over** (do not select any under-13 group, which keeps the app out of the Families program)
- Could the store listing unintentionally appeal to children? Answer **No**. Wording is neutral, there are no cartoon characters, and it's described as a fidget toy for phone users. Possible risk: bright bubbles could look kid-friendly to a reviewer.
- Ads shown to children: N/A (no ads)

### News app
**No**

### COVID-19 contact tracing / status app
**No, my app is not a publicly available COVID-19 contact tracing or status app.**

### Data safety
For version 1.1.0 (versionCode 4), BouncyBubbles uses Google Analytics for Firebase.

- Data collected: **Yes**. App activity → App interactions, Device or other IDs → Device or other IDs (Firebase app-instance ID), and Location → Approximate location (derived by Google Analytics from masked IP addresses). These are collected, not shared, processed non-ephemerally, and required for Analytics.
- Encrypted in transit: **Yes**. See [Google Analytics SDK data disclosure](https://support.google.com/analytics/answer/11582702).
- Deletion requests: **No**. The app does not allow account creation.
- Advertising ID: **No**. The release removes the AD_ID permission.

### Government app
**No**

### Financial features
**My app doesn't provide any financial features**

### Health
**My app does not have any health features**

### Foreground service permissions (Android 14+ declaration)

Play Console path: **Policy > App content > Foreground service permissions > Start / Manage**.

The app declares **one FGS type: `specialUse`**, via `FOREGROUND_SERVICE_SPECIAL_USE`. Two services use it: `BubbleOverlayService` and `AirHockeyOverlayService`. No other FGS types are declared.

**Which foreground service permission(s) does your app use?**
`FOREGROUND_SERVICE_SPECIAL_USE`

**Which task(s) use this permission?** Choose **Other** and paste:

> Keeps a user-started system overlay (floating toy bubbles, or a floating air hockey table) drawn over other apps.

**Describe the use case (paste):**

> BouncyBubbles is a fidget toy that draws small physics bubbles over other apps using the "Display over other apps" permission (SYSTEM_ALERT_WINDOW). The user grants that permission after an in-app explanation, then taps "Launch Bubbles". We start a specialUse foreground service that owns the overlay windows, runs the physics frame loop and reads the accelerometer so the bubbles roll when the phone tilts. The service has to stay in the foreground because the bubbles are meant to be seen and touched while the user is in other apps, so our activity is in the background the whole time. If the system killed the process, the overlay would freeze or vanish mid-interaction.
>
> The user controls the service at all times and it is always visible. It starts only from an explicit tap. It shows an ongoing notification with a "Stop" action. It stops right away from that notification, from "Stop" in the floating button's menu, or from "Stop Bubbles" in the app. It never restarts itself (START_NOT_STICKY), never starts at boot, and does no background work (no network, sync, location or media). An optional floating air hockey mode uses a second specialUse service the same way and is closed with an on-screen X or the notification's Stop.
>
> None of the specific FGS types (mediaPlayback, dataSync, location, connectedDevice and so on) fits a user-visible interactive overlay, so we use specialUse. The PROPERTY_SPECIAL_USE_FGS_SUBTYPE in the manifest describes the same purpose.

**What is the impact if the task is deferred or interrupted? (paste)**

> The task can't be deferred: it is the live, interactive overlay the user is looking at right now. If it is interrupted, the bubbles or air hockey table disappear from the screen mid-use. No data is lost, because the app stores nothing.

**Video link (required).** Record a 30–60 second screen recording, upload it to YouTube as **Unlisted**, and paste the link. Todd has to record this. Suggested shot list:

1. 0:00. Fresh install. Open BouncyBubbles. Show the red "Overlay permission required" card and the greyed-out Launch Bubbles button.
2. 0:05. Tap **Grant overlay permission**. The explanation dialog appears ("Allow display over other apps?"). Tap **Open settings**, switch on "Allow display over other apps", and press Back.
3. 0:15. The card now says "Overlay permission granted". Tap **Launch Bubbles** and allow notifications if asked.
4. 0:20. Press Home. The bubbles float over the home screen. Open another app (for example Settings or Chrome) and show it still responds to taps between the bubbles. Flick a bubble, drag one to the X to pop it, and tilt the phone so they roll.
5. 0:35. Pull down the notification shade to show the ongoing "BouncyBubbles" notification with **Stop**. Tap **Stop** and the bubbles disappear.
6. 0:45. Relaunch, then stop it again from the floating button: tap it and choose **Stop**.
7. 0:50 (optional). Open Air Hockey, tick "Float over my screen", start a game, then tap the red X to exit.

The physics only respond to tilt on a real phone, and the emulator can't show the tilt behavior, so record this on Todd's phone.

### Overlay (SYSTEM_ALERT_WINDOW) justification

Play has no separate declaration form for SYSTEM_ALERT_WINDOW, but reviewers check it. Use this text if a reviewer or the "Sensitive permissions" section asks, or as reviewer notes in App access > "Any other instructions":

> SYSTEM_ALERT_WINDOW is the app's core feature. BouncyBubbles is a fidget toy whose bubbles float over other apps. Each bubble is its own small TYPE_APPLICATION_OVERLAY window, so touches outside the bubbles go to the app underneath. The overlay never reads, captures or covers other apps' content in a misleading way, never mimics system UI, and isn't used for ads. The permission is requested only after an in-app explanation dialog. If it's denied, the app keeps working: the Launch button stays disabled with an explanation, and full-screen Air Hockey still works without the permission. Users can stop the overlay at any time from the ongoing notification's Stop action, the floating button's Stop menu item, or the in-app Stop button.

## 4. Release (Test and release > Production, or a testing track first)

- Upload `com.tbse.bouncybubbles-1.0.2.aab`
- Play App Signing: accept the default (Google holds the app signing key; ours is the upload key)
- Release name: `1.0.2 (3)`
- Release notes (en-US):
  ```
  First release: glossy bubbles that float over your apps. Tilt to roll, flick to bounce, drag to pop. Includes 2-player and vs-computer air hockey.
  ```
- Countries: all available, or start with the United States
- Pricing: Free. In-app purchases: none. Ads: none.

> New personal developer accounts may have to run a closed test (12+ testers for 14 days) before Production unlocks. If Play Console asks for it, start with Closed testing.

## 5. Upload key (back this up)

`~/keys/bouncybubbles-upload.jks` with the passwords in `~/keys/bouncybubbles-upload.properties` (alias `upload`). Back both up somewhere safe that isn't the repo. If they're lost, Google can reset the upload key through Play Console support, but that takes days.
