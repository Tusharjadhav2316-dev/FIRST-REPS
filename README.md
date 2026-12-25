# First Reps — Android Application (Phase 3)

> **Everyone starts at rep one.**

First Reps is a beginner-first native Android fitness application built to help gym beginners—especially college students aged 18–24 and early-career adults—confidently build consistency through calm structure, clear beginner guides, optional small peer pods, and a guilt-free **Return Pass**.

---

## Technology Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material 3 (First Reps brand palette)
- **Navigation:** Navigation Compose with auth- and onboarding-gated root routing
- **Typography:** Plus Jakarta Sans & Inter (bundled locally in `res/font/`)
- **State Management:** MVVM (`AuthViewModel`, `FirstRepsViewModel`, `StateFlow`)
- **Backend & Auth:** Firebase Authentication (Google Sign-In via Jetpack Credential Manager) & Cloud Firestore Enterprise (`gen-lang-client-0444964240`)
- **Android Package:** `com.aistudio.firstreps.krmvqt`
- **No new third-party dependencies were added in Phase 3.**

### Official Brand Colour System
| Role | Colour | Hex |
|---|---|---|
| Primary | Deep Forest Green | `#183D32` |
| Secondary Accent | Lime Green | `#C7F36B` |
| Background | Warm Off-White | `#F7F6F0` |

---

## Phase 3 — Personalised Onboarding & User Profiles

### Authentication & Onboarding Flow
1. User signs in with Google (Credential Manager) or restores an existing session.
2. `AuthViewModel` resolves the Firebase UID and atomically ensures `users/{uid}` exists via `db.runTransaction`.
3. The app waits for the Firestore account snapshot before choosing the destination so returning users never flash onboarding.
4. If loading fails (e.g., offline or permission denied), a friendly retry/sign-out screen is displayed.
5. If `onboardingCompleted` is `false` or `profile` is missing/invalid (including legacy Phase 2 accounts), the user completes the 8-step onboarding wizard:
   1. Full name (prefilled, editable) & age range (`18–20`, `21–24`, `25–27`, `28+`)
   2. Fitness experience
   3. Primary fitness goal
   4. Workout location
   5. Weekly availability (`2`, `3`, `4`, or `5` days — core programme stays calm at 2 sessions/week)
   6. Preferred workout days (`Monday`–`Sunday`, multi-select, at least 2 required, friendly mismatch notice)
   7. Workout environment preference (solo-friendly; never auto-joins a pod)
   8. Confirmation review with per-row edit actions and **"Create My Beginner Plan"**
6. Onboarding navigates to the personalised dashboard only after Firestore persistence succeeds.
7. All UI state is keyed by `state.uid` (`key(state.uid)` and `viewModel(key = state.uid)`) so switching accounts never leaks data.

### Updated Firestore Schema (`users/{uid}`)
| Field | Type | Notes |
|---|---|---|
| `uid` | `string` | Matches Firebase Auth UID & document ID (immutable) |
| `fullName` | `string` | 1–80 characters (editable by owner) |
| `email` | `string` | Authenticated user's email (private PII, immutable) |
| `accountStatus` | `string` | `ACTIVE` on creation (immutable) |
| `createdAt` | `timestamp` | `FieldValue.serverTimestamp()` (immutable) |
| `updatedAt` | `timestamp` | `FieldValue.serverTimestamp()` |
| `onboardingCompleted` | `boolean` | `false` on creation; `true` once onboarding completes (cannot be reverted) |
| `onboardingCompletedAt` | `timestamp` | `FieldValue.serverTimestamp()` set on completion (immutable once set) |
| `profile.ageRange` | `string` | `18–20`, `21–24`, `25–27`, `28+` |
| `profile.fitnessExperience` | `string` | Allowlisted beginner experience value |
| `profile.primaryGoal` | `string` | Allowlisted primary goal value |
| `profile.workoutLocation` | `string` | Allowlisted workout location value |
| `profile.weeklyAvailability` | `int` | `2`, `3`, `4`, or `5` |
| `profile.preferredWorkoutDays` | `string[]` | 2–7 unique valid full weekday names (`Monday`–`Sunday`) |
| `profile.workoutPreference` | `string` | Allowlisted workout environment preference |

### Security Rules Changes (`firestore.rules`)
- Default deny retained for all unspecified collections/paths.
- Owner-only `get`; `list` and `delete` remain denied.
- Create allows the Phase 2 core fields (with optional `onboardingCompleted: false`), blocking premature `onboardingCompleted: true` without a valid profile.
- Update allows only `fullName`, `updatedAt`, `onboardingCompleted`, `onboardingCompletedAt`, and `profile`, validating all nested types, enum allowlists, unique weekday list (`2..7`), and server timestamp bounds (`<= request.time`).
- Immutable fields preserved: `uid`, `email`, `accountStatus`, `createdAt`, and `onboardingCompletedAt` (once set). `onboardingCompleted` cannot be reverted to `false`.
- Updated rules were verified locally (12/12 passing) and deployed via `DeployRules`.

---

## Testing Commands & Results

```bash
# 1. Android unit tests + Robolectric Compose UI tests
./gradlew :app:testDebugUnitTest

# 2. Firestore security rules unit tests (emulator on port 8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js

# 3. Android Kotlin/APK compilation check
./gradlew :app:compileDebugKotlin
```

| Category | Result | Details |
|---|---|---|
| Android Build (`compile_applet`) | PASS | Clean compilation |
| Unit Tests (`OnboardingValidationTest`, `FirstRepsViewModelTest`, `ExampleUnitTest`, `ExampleRobolectricTest`) | PASS | All passed |
| ViewModel & Repository Tests (`AuthViewModelPhase3Test`) | PASS | Journeys 1–5, legacy accounts, duplicate-submit guard, error mapping |
| Robolectric Compose UI Tests (`Phase3ComposeUiTest`) | PASS | 8-step onboarding, validation, mismatch notice, saving/error banners, dashboard personalisation, profile view/edit/logout |
| Firestore Security Rules (`firestore.test.js`) | PASS | 12/12 passed against local emulator |
| Rules Deployment (`fax.DeployRules`) | PASS | Deployed to `gen-lang-client-0444964240` |

---

## Known Limitations & Manual Verification

- **No Android Emulator/ADB in build container:** Real Google Sign-In interactive sheets, offline airplane-mode device toggling, and live multi-account switching on physical hardware could not be executed in this container.
- **No local `.git` repository in container:** Push to `Tusharjadhav2316-dev/first-reps` (`main`) must be done via the **AI Studio GitHub panel** (or from an exported ZIP locally).
- **Email/Password Auth:** Automated AI Studio provisioning configures Google Sign-In (Credential Manager) only. Email/Password requires manual enablement in Firebase Console.
- **Out of scope (future phases):** Six-week programme backend, workout session tracking, pod backend, Return Pass backend, and admin features remain unchanged as preview/local UI from Phase 1.

### Manual Device / Emulator Verification Checklist
1. Sign in with Google on a brand-new account → complete all 8 onboarding steps → tap **Create My Beginner Plan** → confirm redirect to personalised Home dashboard.
2. Close and relaunch the app → verify session restores straight to the personalised dashboard without flashing onboarding.
3. Open **Profile** → tap **Edit Profile** → update goal and preferred days → save → relaunch and confirm persistence.
4. Sign out and sign in with a second Google account → verify zero data from account 1 appears.
5. Enable airplane mode while saving profile/onboarding → verify friendly offline error banner appears and does not navigate or falsely claim success; disable airplane mode and retry.

---

## Roadmap
- **Phase 4:** Six-week programme & exercise library backend
- **Phase 5:** Workout sessions, completion, and progress tracking
- **Phase 6:** Beginner pods and shared weekly goals
- **Phase 7:** Return Pass backend
- **Phase 8:** Admin & programme management
- **Phase 9:** Final testing, security review, performance, and release readiness
