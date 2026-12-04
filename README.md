# KemKage: Ultimate Battle (Android)

Offline 2D anime side-scrolling ninja fighting RPG built with Kotlin and Jetpack Compose.

## Build APK Automatically on GitHub

This repository includes a ready-to-run GitHub Actions workflow at `.github/workflows/build-apk.yml`.

1. Push this project to your GitHub repository (`main` or `master`).
2. Open your repository on GitHub and click the **Actions** tab.
3. Select **Build KemKage APK** (it starts automatically on push, or click **Run workflow**).
4. After the job finishes, scroll down to **Artifacts** and download **KemKage-APK** (`KemKage-debug.apk`).

### Optional Signed Release APK
If you want the workflow to also build `KemKage-release.apk`, add these Repository Secrets in GitHub (**Settings -> Secrets and variables -> Actions**):
- `KEYSTORE_BASE64`: Base64-encoded `.jks` keystore (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: `upload` key alias password
