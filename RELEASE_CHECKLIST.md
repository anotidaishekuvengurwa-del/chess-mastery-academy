# Release preparation — Chess Mastery Academy 0.2.0

This checklist prepares the offline Android app for a release handoff. It does **not** declare the app release-ready: the owner performs the final signed build and physical-device acceptance.

## Package identity

- Application ID: `com.chessmastery.academy`
- Version name: `0.2.0`
- Version code: `2`
- Minimum Android SDK: `26` (Android 8.0)
- Target / compile SDK: `35`
- Java: `17`

## Build outputs

From the repository root:

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
gradle :app:assembleRelease
```

Expected outputs:

- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release-unsigned.apk` when no signing credentials are configured.

The GitHub Actions workflow currently verifies the unit tests and debug APK. A successful CI run is not a signed release and is not a substitute for device acceptance.

## Optional release signing

Create and safeguard a private Android upload/release keystore outside the repository. Never commit the keystore, passwords, or signing properties.

The Gradle release signing configuration reads these environment variables:

- `ANDROID_KEYSTORE_PATH`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Set all four in the local build environment before running `gradle :app:assembleRelease` to produce a signed release APK. If any value is missing, Gradle leaves the release output unsigned. Keep secure backups of the keystore and its credentials; losing them can prevent updates signed with the same app identity.

## Owner's final acceptance and release checklist

- [ ] Review the 36-page UI reference and confirm the intended screens and scope.
- [ ] Run `gradle :app:testDebugUnitTest` and inspect the test report.
- [ ] Build and install the release APK on the intended Android device.
- [ ] Verify offline Play, Learn, Tutor, Puzzles, Tournament, and Progress flows.
- [ ] Verify Stockfish response, legal moves, save/reopen, undo, and replay.
- [ ] Verify local profile, rating goal, statistics, achievements, and reset behaviour.
- [ ] Verify layout, navigation, text sizing, and board contrast on the device.
- [ ] Configure and protect the release keystore; build the signed APK.
- [ ] Keep the signed APK and keystore credentials in secure owner-controlled storage.
- [ ] Only publish/distribute after all acceptance checks pass.

## Scope

This is an offline-first milestone. Online accounts, cloud sync, online human multiplayer, and hosted AI services are not included in this release preparation.
