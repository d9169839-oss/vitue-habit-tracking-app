# Closed testing on Google Play

Everything to paste or tick in Play Console for `com.kryphralabs.virtue.habittracker` 1.0.0 (version code 1).
Rules checked on 26 December 2026; the links go to Google's own pages.

## 1. Before the upload

1. **Upload key.** Create it once, keep it and its password somewhere safe outside this folder. Steps: [RELEASE_BUILD.md](RELEASE_BUILD.md).
2. **Build the signed file:** `./gradlew bundleRelease`, which writes `app/build/outputs/bundle/release/app-release.aab`.
3. **Merge and push this branch to `main`.** The privacy and deletion pages are published from `docs/` on `main`, and their text changed with this version:
   - https://d9169839-oss.github.io/vitue-habit-tracking-app/privacy-policy.html
   - https://d9169839-oss.github.io/vitue-habit-tracking-app/account-deletion.html
4. **Check the support address** in those pages. It is the address people will write to about deletion.

## 2. After the first upload: make Google sign-in work

Play signs the app again with its own key. Until Firebase knows that key, "Continue with Google" fails for testers.

1. Play Console > Protected with Play (App signing): copy the SHA-1 and SHA-256 of the **app signing key** and of the **upload key**.
2. Firebase console > Project settings > Your apps > Android app: add all four fingerprints.
3. Install from the testing link and sign in with Google once.

## 3. Store listing

**App name:** Virtue Habit Tracker

**Short description (up to 80 characters):**

> Small daily habits, gentle plans and room for rest days.

**Full description:**

> Good days start small.
>
> Virtue helps you keep a couple of habits that fit your life. Tell it what would help most right now, choose when you have a quiet moment, and your first day is ready in about a minute.
>
> HABITS IN ONE TAP
> • Tap the circle when it is done
> • Take a rest day without losing your streak
> • Group habits by morning, midday and evening
>
> 12 GUIDED PLANS
> • Fitness, calm, sleep, focus and self-care
> • Each day is a few short steps to tick off
> • Choose the minutes and days that suit you
>
> SEE YOUR RHYTHM
> • Your week, the last 12 weeks and every single day
> • How this period compares with the one before
>
> CALM BY DESIGN
> • One gentle reminder a day, only if you want it
> • Works offline and syncs when you are connected
> • Light and dark themes, and a Home Screen widget
> • No ads
>
> Virtue is for general wellness. It is not a medical device and does not diagnose, treat, cure or prevent any medical condition. Talk to a doctor before starting a new exercise plan or if you have a health concern.

Google asks for the "not a medical device" sentence in the description of health and wellness apps that are not regulated devices ([policy](https://support.google.com/googleplay/android-developer/answer/16679511)).

**Still needed as pictures:** 512 x 512 icon, 1024 x 500 feature graphic, at least 2 phone screenshots.

**Release notes:**

> First test version. Please try building your first day, marking habits, starting a plan and looking at History. Tell us about anything slow, unclear or broken.

## 4. App content answers

| Form | Answer |
|---|---|
| Privacy policy | the privacy page above |
| Ads | No |
| App access | Some parts need sign-in. Give a test email and password made for the reviewers |
| Content rating | Utility or productivity; no violence, no user-to-user content |
| Target audience | 13 and over, matching the privacy policy |
| Health apps | Must be filled in for closed testing too ([Google](https://support.google.com/googleplay/android-developer/answer/14738291)). Choose activity and fitness, sleep, and stress and relaxation. Not a medical device. No Health Connect |
| Financial features, news, government | None |
| Advertising ID | Not used |

**Data safety**

| Question | Answer |
|---|---|
| Collects data | Yes |
| Encrypted in transit | Yes |
| Can people ask for deletion | Yes, in the app (Profile > Delete account) and on the deletion page |
| Personal info | Name, email address, user IDs. Required, for account management and app functionality |
| Health and fitness | Fitness info: habits and plan progress. For app functionality |
| App activity | Other user-generated content: habit names and notes. For app functionality |
| Shared with others | No. Firebase stores it on our behalf |

## 5. The test itself

- A personal developer account made after 13 November 2023 needs at least **12 testers who stay opted in for 14 days in a row** before it can ask for production access ([Google](https://support.google.com/googleplay/android-developer/answer/14151465)). Invite a few more than 12, because someone who leaves starts again from zero.
- Ask testers to really use the app. Google can extend the test when there is too little activity.
- Every new upload needs a higher `versionCode` in `app/build.gradle.kts`.

## 6. Already in place

- Targets Android 16 (API 36), which Google has required since 31 August 2026 ([Google](https://support.google.com/googleplay/android-developer/answer/11926878)).
- Only four permissions: internet, network state, notifications (asked on the reminder step) and restart after reboot.
- Account deletion inside the app and by web page.
- No advertising or analytics libraries.
