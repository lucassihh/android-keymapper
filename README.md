# Android Keymapper (UwU Mouse)

Play games on Android using a keyboard and mouse. 
This application needs wireless debugging ADB to work.

## Stacks

- Flutter - For App interface.
- Kotlin/C++ - For mapping engine.

## Features 

- Joystick WASD
- Macros
- Adjustable sensitivity (X/Y)
- Adjustable mouse polling rate (100-1000hz)
- Import/export profiles (JSON)
- Change screen resolution
- External Display support
- Samsung Dex Support (Need Test)

See all changelogs [Changelog](CHANGELOG.md)

## Get started

- In Home, open Wireless debugging and Display over other apps to configure the **Android permissions**.
- Wireless debugging can also be opened from **Settings → Connection**.
- If the engine is unavailable, open **Settings → Connection → Activate ADB**. Pair using Android's wireless debugging code and enter the code through the notification.
- Once authorized, **Activate without code** can reuse the pairing. See the [Activate ADB](docs/ACTIVATE_ADB.md).
- Add a game and tap it to open it. Use **Keymapper editor** to place controls and save a profile. The floating bubble provides profile selection, mapping and the control/cursor toggle.
  
The engine runs on the device under an authorized ADB shell identity. 
External input capture is managed automatically during a session; there is no separate native-capture switch. 
The application does not need root or an accessibility service.

## Build and install

GitHub Actions builds development APKs and SHA-256 checksums. 
This runs the architecture checks, Flutter analysis and tests, Android tests and lint, then builds and verifies the APK. To build separate APKs manually:

```sh
flutter pub get --enforce-lockfile
flutter build apk --release --split-per-abi --android-project-arg=force-version-code-ignoring-abi=true
```

