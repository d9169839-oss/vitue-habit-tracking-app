# Local setup

## Requirements
- Android Studio with JDK 17 (Android Studio's embedded JBR is fine).
- Android SDK Platform 36 and a recent emulator or Android device.
- A Firebase project.

## Firebase setup
1. Create a project in the Firebase console.
2. Register an Android app with package name `com.kryphralabs.virtue.habittracker`.
3. Download `google-services.json` into the `app/` directory. This file is ignored by Git and must not be committed.
4. In Firebase Authentication, enable **Email/Password**.
5. Enable **Google** in Firebase Authentication.
6. Create a Cloud Firestore database in the Firebase console.
7. Copy the repository's `firestore.rules` contents into Firestore → Rules and publish them. The rules file is not deployed automatically.
8. Configure your Android app's SHA-1 and SHA-256 fingerprints in Firebase project settings.
9. In `app/build.gradle.kts`, replace the `GOOGLE_WEB_CLIENT_ID` placeholder with your Web OAuth client ID, keeping the Kotlin/Gradle string quoting, e.g. `buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"123-your-client-id.apps.googleusercontent.com\"")`.
10. Confirm the OAuth consent screen, Android package name, signing fingerprints, and Web client ID are configured consistently.

## Programs

- Every guided program is included in the first release at no cost. There are no subscriptions, in-app purchases, or premium-only program restrictions.
- Program schedules and progress are generated and stored locally in Room first. When Firebase sign-in and Firestore are configured, the existing account-scoped sync keeps program progress available across devices.
- Review all fitness and weight-management content with a qualified professional before release. The starter catalog is general-wellness guidance and does not provide medical care or promise body/weight outcomes.
- The app does not ask for height, weight, age or sex. Do not add them without a separate, explicit product and privacy decision.

## Notifications and habit reminders
- `POST_NOTIFICATIONS` is requested on the reminder step of onboarding, or when reminders are switched on in Profile. Never at launch.
- One message a day at the chosen time, built from the habits in Room, so it works offline. Android battery settings can delay it.
- If the permission is refused, the time is kept and reminders stay off.

## Release build and signing

See [`RELEASE_BUILD.md`](RELEASE_BUILD.md) for upload-key setup, secure Gradle properties, and the signed Play Store AAB build process. Never commit the upload keystore or passwords.

## Open and run
1. Download or clone this repository.
2. Open the repository root in Android Studio.
3. Allow Gradle sync to finish and install SDK Platform 36 if prompted.
4. Add `app/google-services.json`, set the OAuth client ID, and publish the Firestore security rules before testing cloud sync.
5. Run the `app` configuration on an emulator/device with internet access.

## Important
- Never commit Firebase service-account credentials, signing keys, local SDK paths, or private configuration.
- Google sign-in cannot succeed while the placeholder Web client ID remains.
- Google sign-in needs the SHA-1 and SHA-256 of every signing key in Firebase, for this exact package name: your debug key, your upload key and the Google Play app signing key. A missing one shows up as "no Google account found".
