# VN DIGITAL — Global Creative Professional Network

Official Domain: `https://vndigital.duckdns.org`  
Owner Verification Email: `njma6797@gmail.com`  
Slogan: **CREATE. CONNECT. INSPIRE.**

Both the **Android app** (native Kotlin + Jetpack Compose) and the **Web app** (`web/`, React + TypeScript + Vite + React Router + Framer Motion + Lucide Icons + PWA) connect to the **exact same Firebase project and Cloud Firestore database**:

- **Firebase Project ID:** `gen-lang-client-0743326320`
- **Firestore Database ID:** `ai-studio-android-vndigita-92ddb5a2-ce5f-4538-a570-79721f00881d`
- **Android Application ID:** `com.aistudio.vndigital.kxmpzq`
- **Debug Keystore SHA-1 (matches `app/google-services.json`):** `4D:37:15:9D:6E:0C:69:9E:65:B3:F7:46:91:CC:07:35:A8:C7:B0:FB`

## Strict Real-Backend Policy

- **No mock data, no demo accounts, no starter profiles/posts/projects/jobs.** Empty Firestore collections render explicit empty states.
- **No local/offline fallback.** If Firebase is missing or fails to initialize, both apps stop at a clear **Firebase Is Not Connected** screen.

## What Is Built & Verified

### Android (`app/`)
- Native Kotlin + Jetpack Compose with exact supplied VN logo and obsidian/crimson theme (`#0B0B0D`, `#151518`, `#FF3B1F`, `#FFFFFF`, `#A1A1AA`).
- Safe build without `google-services.json` (uses `resources.getIdentifier` + `FirebaseApp.getApps(context).isNotEmpty()` guard).
- Real Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption`).
- Live Firestore sync for Feed, Comments, Talent Discovery (34 roles real-time search), Portfolio (Advertising, UI/UX, Motion, Branding, Photography filters), Jobs & Applications, Messaging, Notifications (Android 13+ runtime permission + local alerts), Recruitment, Verification, Profile, Settings (EN/AR RTL, About VN Digital), and Owner Control Center (`njma6797@gmail.com`).
- GitHub Actions APK workflow: `.github/workflows/build-apk.yml` (Node 24 actions, JDK 21, Gradle 9.3.1, `platforms;android-37.0`, Artifacts + GitHub Releases).

### Website (`web/` → compiled into `docs/`)
- Modular React 19 + strict TypeScript + Vite + React Router (`HashRouter`) + Framer Motion + Lucide Icons + Firebase v11 SDK + PWA (`manifest.json`, network-first `sw.js`).
- Same features and Firestore collections as Android, EN (LTR) / AR (RTL), real-time 34-role Directory search bar, Portfolio category filters, Web Notification API permission prompt.
- GitHub Pages workflow: `.github/workflows/deploy-pages.yml`.

## Services NOT Provisioned Automatically (Manual Setup Required)

The following services are **not** provisioned by this environment's Firebase integration and are intentionally not faked:

1. **Firebase Auth — Authorized Domain (Web):** Add `vndigital.duckdns.org` under *Firebase Console → Authentication → Settings → Authorized domains*.
2. **Firebase Web App Registration:** `web/src/config/firebaseConfig.ts` currently shares the project API key and Android `appId`. For optimal analytics/web separation, register a Web App in Firebase Console and set `VITE_FIREBASE_APP_ID` (and optional `VITE_FIREBASE_*` overrides) in GitHub Secrets/Variables.
3. **Email/Password Authentication:** Not provisioned here (Google Sign-In only). Enable manually in Firebase Console before adding Email/Password UI.
4. **Firebase Storage:** Not provisioned (portfolio/post visuals use bundled presets rather than binary uploads).
5. **Cloud Functions:** Not provisioned (no server-side triggers or dynamic SSR Open Graph meta generation).
6. **Firebase App Check:** Not provisioned automatically for Firestore-only apps.
7. **Firebase Cloud Messaging (FCM):** Not provisioned (Android and Web currently send local/browser notifications when permitted, not remote server-pushed FCM payloads).
8. **GitHub Pages Source:** Set *Repository Settings → Pages → Source* to **GitHub Actions** to stop the competing `pages-build-deployment` branch workflow.

## Local Verification Commands

```bash
# Android
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug

# Web
npm --prefix web run typecheck
npm --prefix web run lint
npm --prefix web run build
```
