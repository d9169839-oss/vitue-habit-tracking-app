# Architecture

This follows the dependency direction and encapsulation conventions covered in the companion [enterprise architecture learning repository](https://github.com/d9169839-oss/android-enterprise_architecture).

```
Compose UI -> ViewModel -> Domain use cases -> Repository interfaces
                                                  ^                         ^
                                                  |                         |
                                  RoomHabitRepository             RoomProgramRepository
                                          |                         |
                           Room + durable sync outbox + Firestore
```

- **Presentation:** Compose screens, immutable UI state, ViewModel, navigation.
- **Domain:** User model, repository contract, validation and use cases; no Android/Firebase types.
- **Data:** Room is the immediate source of truth for habit screens. Each local mutation and a durable sync-outbox operation are committed in one Room transaction. Firestore mirrors per-user profiles, habits, and dated check-ins; Firebase Authentication owns credentials.
- **Background sync:** WorkManager requires network connectivity, uploads only queued entities in batches, retains failed operations for retry, and pulls changed cloud documents incrementally. Pulls are throttled to once every 15 minutes; a six-hour periodic job is a safety net.
- **Offline behavior:** Habit actions do not call Firestore and never wait for network access. A stable outbox key coalesces repeated edits to the same habit/day. Check-in deletions are represented as cloud tombstones so another device can observe them.
- **Account isolation:** The local cache is cleared when a different Firebase UID becomes the cache owner. Never upload one user's local cache under another UID.
- **Programs:** the bundled versioned catalog and pure Kotlin personalization engine create an enrollment snapshot. Program state remains in Room and flows through use cases/repository interfaces; Compose never accesses Room or Firestore directly.
- **Purchases:** there are none. All plans are free, and the premium screens stay hidden behind `PREMIUM_UI_ENABLED`.
- **Start-up:** `HabitTrackerApplication.prepareHome` reads habits and plans while the window opens, Home is built once with its data, and sync and reminders wait until it is on screen. `LaunchLogo.kt` covers starts from a notification.
- **Tabs:** `KeepAliveTabs` builds the hidden tabs in small slices between frames and pauses them while hidden.
- **Live updates:** Firestore listeners run only while the app is open; data that is already in Room is not written again.
- **DI:** Hilt binds the habit, program and authentication repository interfaces.
- MutableStateFlow remains private; UI collects read-only StateFlow.
- SharedFlow represents one-time effects such as successful authentication.
- ViewModels orchestrate use cases; they do not call Firebase directly.
- Passwords are never logged or persisted by this app.

Authentication includes name/email/password registration, Google ID-token sign-in via Credential Manager, password reset, and sign-out. Habit creation, daily check-ins, selected-date history, derived day counts, archiving, and streak calculation are implemented. See `DATA_MODEL.md` for the current local-first sync policy and remaining multi-device conflict limitations.
