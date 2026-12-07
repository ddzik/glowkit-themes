# Glowkit Themes (working name)

An Android app with original wallpapers, an icon pack and home screen clock widgets.
It earns money two ways:

- **Ads (AdMob):** a banner at the bottom, a full-screen ad after every 3rd wallpaper set,
  and an optional "watch a video to unlock" for single premium wallpapers.
- **Premium subscription (Google Play Billing):** unlocks all premium wallpapers and widget
  styles and removes all ads.

## What's placeholder right now

| Thing | Where | What to change it to |
|---|---|---|
| App name "Glowkit Themes" | `app/src/main/res/values/strings.xml` | Your final name |
| App id `com.glowkit.themes` | `app/build.gradle.kts` | Your own unique id (can't change after first Play upload) |
| AdMob app id + ad unit ids (Google's **test** ids) | `strings.xml`, `ads/AdsManager.kt` | Your ids from AdMob |
| Subscription ids `premium_monthly`, `premium_yearly` | `billing/BillingManager.kt` | Create these in Play Console |
| Wallpapers are drawn by code | `data/Wallpapers.kt` | Add your own artwork later |
| Icon-to-app mapping (14 icons) | `res/xml/appfilter.xml` | Grow the pack over time |

Debug builds have a "Test mode: pretend I'm Premium" switch on the Premium tab.

## Build

GitHub builds it automatically on every push (Actions tab > latest run > Artifacts):
`glowkit-apks` has the installable APKs, `screenshots` has emulator screenshots.

Locally: open the folder in Android Studio, or run `./gradlew assembleDebug`.
