# Virtue Habit Tracker

A calm Android habit tracker with short guided plans and room for rest days. Kotlin, Jetpack Compose, Hilt, Room, Firebase Authentication and Cloud Firestore.

## What it does

- **First day before sign-up:** a few questions about need, time and minutes suggest habits, a plan and a reminder. They are added to the account after signing up.
- **Home:** habits by time of day, done in one tap, with undo, rest days, streaks and archiving.
- **Programs:** 12 free plans for fitness, calm, sleep, focus and self-care. Each day is two to four short steps, with an optional timer.
- **History:** progress over 7, 30 and 90 days or 6 months, compared with the period before, a 12-week view and every single day.
- **Profile:** light, dark or system theme, daily reminder, privacy notice, sign out and account deletion.
- Home Screen widget, offline use and sync between phones.

There are no ads, no analytics libraries and no purchases.

## Run it

You need Android Studio, SDK Platform 36 and your own Firebase project. Follow [docs/SETUP.md](docs/SETUP.md); `app/google-services.json` is never committed.

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest   # with one emulator or phone connected
```

Do not judge speed with a debug build. See "Testing on your own phone" in [docs/RELEASE_BUILD.md](docs/RELEASE_BUILD.md).

## Documents

| Document | About |
|---|---|
| [AGENTS.md](AGENTS.md) | Design rules for every screen |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Layers, sync and start-up |
| [docs/DATA_MODEL.md](docs/DATA_MODEL.md) | Room and Firestore data |
| [docs/RELEASE_BUILD.md](docs/RELEASE_BUILD.md) | Signing and release builds |
| [docs/PLAY_CLOSED_TESTING.md](docs/PLAY_CLOSED_TESTING.md) | Store text, form answers and testing steps |
| [docs/PRIVACY_POLICY.md](docs/PRIVACY_POLICY.md) | Privacy policy |

The public [privacy policy](https://d9169839-oss.github.io/vitue-habit-tracking-app/privacy-policy.html) and [account deletion](https://d9169839-oss.github.io/vitue-habit-tracking-app/account-deletion.html) pages come from `docs/` and are published by a GitHub workflow.
