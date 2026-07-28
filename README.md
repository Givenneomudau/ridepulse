# RidePulse — Real-Time Bus Tracking & Booking App

A full working prototype for Part 2 of the assignment: a Kotlin/Jetpack
Compose Android app backed by a real, self-hosted REST API + WebSocket
server, matching the RidePulse concept doc.

```
RidePulse/
├── backend/     Node.js/Express REST API + SQLite + WebSocket (real-time GPS)
└── android/     Kotlin + Jetpack Compose Android Studio project
```

## What's implemented

**Backend** (fully built and tested — see `backend/README.md`):
- Register/login with **bcrypt-hashed passwords** (never stored in plaintext) and JWT sessions
- Input validation that rejects bad data instead of crashing (short passwords, invalid emails, duplicate accounts)
- Routes/stops/buses with search & filters (accessible, eco-friendly, price)
- Bookings with unique QR ticket codes, cancellation, seat tracking
- User settings (notifications, dark mode, accessibility, language)
- A **WebSocket server that streams real GPS-style bus movement** every 2 seconds — this is the "real-time" engine the app's Live Track screen consumes
- 7 passing Jest/Supertest unit tests (`npx jest`)

**Android app** (Kotlin, Jetpack Compose, MVVM):
- **Register & log in**, with client-side validation mirroring the server, and a JWT stored in `EncryptedSharedPreferences` (AES-256, Android Keystore-backed) — the raw password itself is never persisted on-device or anywhere except in-flight to the server, which hashes it
- **Settings screen** (Profile tab): notification toggles, accessibility options (large text, high contrast, voice guidance), dark mode, language — synced to the REST API and cached locally with DataStore so toggles feel instant
- **Home dashboard**: greeting, nearby routes with live occupancy dots
- **Routes & Search**: text search + accessibility/eco filters, calls `GET /api/routes`
- **Route detail**: stop-by-stop timeline, ticket type selector, interactive seat-map booking
- **Bookings**: upcoming/past/cancelled tabs, tap a ticket to reveal a **scannable QR code generated on-device with the ZXing library**
- **Live Track**: full-screen Google Map with an **animated marker driven by the backend's WebSocket feed**, ETA, occupancy, driver info, and a share-live-link button
- **Offline mode**: routes are cached in a local Room database; if the network call fails, the app transparently falls back to the last cached snapshot (the "tourist loses signal" scenario from the brief)
- Unit tests for validators and for the Login/Register ViewModels (MockK + `kotlinx-coroutines-test`)

## Which course requirements this satisfies

| Requirement | Where |
|---|---|
| Use a RESTful API in an Android app | `data/network/ApiService.kt` (Retrofit) against the Express backend |
| Use an external library to solve a programming problem | ZXing (QR ticket generation), Retrofit/OkHttp, Room, Coil, Google Maps Compose |
| Connect the app to an appropriate SDK | Google Maps SDK (`maps-compose`) for Live Track |
| Detailed unit testing | Backend: Jest/Supertest (7 tests). Android: JUnit + MockK (7 tests) |
| Register/login, encrypted password | bcrypt (server) + EncryptedSharedPreferences (client) |
| Change settings | Profile tab, backed by `PUT /api/profile/settings` |
| Hosted REST API + DB | `backend/` — see its README for one-click Render/Railway deploy steps |
| Handles invalid input without crashing | Client-side `Validators`, server-side validation + centralized Express error handler, `UiState.Error` rendering on every screen instead of uncaught exceptions |

## Running it

### 1. Backend
```bash
cd backend
npm install
cp .env.example .env
npm run seed
npm start
```
This starts the API on `http://localhost:3000` and the WebSocket on
`ws://localhost:3000/ws/live`. Full endpoint reference and hosting
instructions (Render/Railway, for your demo video) are in
`backend/README.md`.

### 2. Android app
Open the `android/` folder in Android Studio (Koala or newer, targeting
Android Gradle Plugin 8.5.2 / Kotlin 1.9.24). Let Gradle sync — it will
download the Gradle 8.7 distribution and all dependencies the first time,
which requires an internet connection (Google/Maven Central access; this
was built and validated in a network-restricted sandbox that couldn't
reach those hosts, so **do a full Android Studio sync/build before your
demo** to catch anything environment-specific).

By default the app points at `http://10.0.2.2:3000/api/` — the special
alias the **Android emulator** uses to reach your machine's `localhost`,
so running the backend locally and the app in the emulator works out of
the box. For a **physical device**, either:
- Point `API_BASE_URL` / `WS_BASE_URL` in `app/build.gradle.kts` at your
  hosted backend (recommended for your demo video), or
- Use your computer's LAN IP instead of `10.0.2.2` and add it to
  `network_security_config.xml`.

You'll also need your own **Google Maps SDK API key** for the Live Track
map to render — add it in `AndroidManifest.xml` where marked, or via
`local.properties` + manifest placeholders if you prefer not to commit it.

### 3. Run tests
```bash
# Backend
cd backend && npx jest

# Android (from Android Studio, or:)
cd android && ./gradlew testDebugUnitTest
```

## Honesty note on what was verified

This was built in a sandboxed environment with **no Android SDK and no
access to Google's Maven repository or the Gradle distribution servers**,
so the Android project could not be compiled or run end-to-end here.
What *was* verified directly:
- The backend runs, and every endpoint (register, duplicate/invalid
  rejection, login, routes, bookings, settings, and the live WebSocket
  GPS feed) was exercised with real HTTP/WebSocket calls and returned
  correct responses.
- All 7 backend Jest tests pass.
- The Gradle wrapper (`gradlew`, `gradle-wrapper.jar`, matching
  `gradle-wrapper.properties`) is the genuine Gradle 8.7 wrapper, not a
  placeholder — running it correctly attempted to download Gradle before
  being blocked by the sandbox's network allowlist, confirming the wrapper
  itself is valid.
- Every Kotlin file was written and cross-checked by hand for consistent
  imports, constructor signatures, and API usage, but **please do a full
  build in Android Studio before recording your demo** — with a project
  this size it's realistic that a small fix (an import, a version bump)
  may be needed, and Android Studio's error messages will point straight
  at it.
