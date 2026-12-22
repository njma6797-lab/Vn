# VN DIGITAL — Global Creative Professional Network (Android)

> **CREATE. CONNECT. INSPIRE.**  
> Official Brand Domain: https://vndigital.duckdns.org  
> Official Owner Verification Contact: `njma6797@gmail.com`

## 1. Overview
**VN DIGITAL** is a Kotlin + Jetpack Compose Android application built as a global creative professional ecosystem uniting:
- **Professional Network Feed** — spotlight case studies, creative projects, milestones, opportunities, likes, comments, sharing, bookmarking, and moderation reporting.
- **Talent Discovery Engine** — search across 5 official creative categories & 34 specializations, **VN Talent Match**, and live **VN Skill Map** distribution.
- **Creative Portfolio Showcase** — Behance-inspired case studies with shareable `/project/{slug}` previews.
- **Jobs & Collaborations Marketplace** — open global roles, remote/hybrid/on-site filters, posting, applying, and withdrawing applications.
- **Direct Messaging & Notifications** — private 1:1 threads and real-time read-tracked notifications.
- **VN Team Recruitment Pipeline** — 5-step **Join VN Team** wizard with status tracking and **Official Team Directory**.
- **Verification Center & Owner Control Center** — auditable verification badges (`Identity Verified`, `Professional Verified`, `VN Official Team`, `VN Official Owner`) with server-verified authorization (`njma6797@gmail.com`).
- **International Support** — instant English (LTR) & Arabic (RTL) switching with bundled **Space Grotesk**, **Plus Jakarta Sans**, and **Cairo** typography.

## 2. Visual System
| Token | Hex | Role |
| --- | --- | --- |
| Obsidian Black | `#0B0B0D` | Primary background |
| Dark Surface | `#151518` | Card & drawer surface |
| VN Crimson Red | `#FF321F` | Brand accent & CTAs |
| Pure White | `#FFFFFF` | Primary text |
| Cool Gray | `#A1A1AA` | Secondary text |

## 3. Firebase & Standalone GitHub Build Compatibility
This Android app works seamlessly in **both** environments:
1. **Connected Mode (with `app/google-services.json` & `firebase_applet_config.xml`)**:
   - Uses Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) exclusively.
   - Connects to the named Cloud Firestore database defined in `firestore_database_id`.
   - Enforces zero-trust rules in `firestore.rules` (validated by `firestore.test.js`).
2. **Standalone GitHub Mode (without `google-services.json`)**:
   - Never hard-references `R.string.default_web_client_id` or `R.string.firestore_database_id`; reads resources dynamically via `resources.getIdentifier(...)`.
   - Checks `FirebaseApp.getApps(context).isNotEmpty()` before touching Firebase Auth or Firestore.
   - Shows a clear banner and runs cleanly in Local Mode using `VnLocalRepository` without build failures or runtime crashes.

## 4. Direct APK Builds via GitHub Actions
Workflow file: `.github/workflows/build-apk.yml`
- Node 24 compatible actions: `actions/checkout@v6`, `actions/setup-java@v5` (JDK 21), `gradle/actions/setup-gradle@v6` (`9.3.1`), `actions/upload-artifact@v7`.
- Uses `gradle` directly (no `./gradlew`, no `setup-android@v3`).
- Accepts Android SDK licenses, installs matching `platforms` and `build-tools`, ensures `.env` and `debug.keystore` exist.
- Runs `gradle :app:assembleDebug` and uploads `app-debug.apk` to **Artifacts** and **GitHub Releases**.

## 5. Testing & Security Rules
- Robolectric JVM tests are configured to use `https://maven-central.storage-download.googleapis.com/maven2`.
- Firestore security rules are verified against the single-database emulator (`firebase.json`, port `8085`):
  ```bash
  FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
  ```
- Android unit tests:
  ```bash
  gradle :app:testDebugUnitTest
  ```
