# Android build and GitHub Actions

The main [Android APKs workflow](../.github/workflows/android-apks.yml) runs on pushes and pull requests to `main`, and on manual dispatch. It builds development APKs for `armeabi-v7a`, `arm64-v8a` and `x86_64`.

The workflow validates the pinned toolchain, runs architecture checks and Flutter static analysis, resolves locked dependencies, builds the APKs, checks 16 KB native-library alignment and Android JSON ABI compatibility, runs Android lint/compilation tasks, and verifies application ID, version, signature, packaged ABI and required native libraries. It uploads the APKs and SHA-256 checksums as artifacts.

Automated unit and instrumentation tests are currently disabled. The former Android 14–17 emulator workflow is preserved as `android-compatibility.yml.disabled`; GitHub Actions does not execute it. See [test status and reactivation](TESTS_DISABLED.md).

## Signing

CI uses the runner's automatically generated debug keystore. No repository signing secret or pinned certificate fingerprint is required. APKs remain signed, but the ephemeral key may differ between workflow runs, so an APK from a later run may not install as an in-place update over an APK from an earlier run.

## Local Windows build

```powershell
# Debug APK
.\scripts\Build.ps1

# Development release APK
.\scripts\Build.ps1 -Release
```

See the [Portuguese build guide](CI_ANDROID.md) for prerequisites and details.
