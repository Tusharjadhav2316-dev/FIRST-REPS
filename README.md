# First Reps — Android Application (Phase 2)

> **Everyone starts at rep one.**

First Reps is a beginner-first native Android fitness application designed to help gym beginners—especially Indian college students and early-career professionals—confidently complete their first six weeks of gym training through calm structure, clear beginner guides, optional small peer pods, and a guilt-free **Return Pass**.

---

## Technology Stack (Confirmed Android Architecture)

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material 3 (customised to First Reps brand palette)
- **Navigation:** Navigation Compose (auth-gated root + 4 bottom tabs + secondary screens)
- **Typography:** Plus Jakarta Sans & Inter, bundled locally in `res/font/`
- **Images:** Coil Compose (`AsyncImage`) with generated editorial illustrations
- **State Management:** MVVM (`AuthViewModel`, `FirstRepsViewModel`, `StateFlow`)
- **Backend & Auth (Phase 2):** Firebase Authentication (Google Sign-In via Jetpack Credential Manager) & Cloud Firestore Enterprise (`users/{uid}`)
- **Security Rules:** Zero-trust `firestore.rules` verified locally against the Firestore emulator (`firestore.test.js`)

### Official Brand Colour System
| Role | Colour | Hex |
|---|---|---|
| Primary | Deep Forest Green | `#183D32` |
| Secondary Accent | Lime Green | `#C7F36B` |
| Background | Warm Off-White | `#F7F6F0` |

---

## Phase 2 — Firebase Integration & Database Foundation

### Firestore Structure (`users/{uid}`)
| Field | Type | Notes |
|---|---|---|
| `uid` | `string` | Matches Firebase Auth UID & document ID (immutable) |
| `fullName` | `string` | 1–80 characters (editable by owner) |
| `email` | `string` | Private PII, owner-only read (immutable from client) |
| `accountStatus` | `string` | `ACTIVE` on creation (protected from client mutation) |
| `createdAt` | `timestamp` | `FieldValue.serverTimestamp()` (immutable) |
| `updatedAt` | `timestamp` | `FieldValue.serverTimestamp()` |

No passwords, auth tokens, or fitness onboarding data are stored in `users/{uid}` in Phase 2.

### Configuration Files
- `app/google-services.json` — Android Firebase config for `com.aistudio.firstreps.krmvqt`
- `app/src/main/res/values/firebase_applet_config.xml` — Named Firestore database ID (`firestore_database_id`)
- `firebase-blueprint.json` — Intermediate representation of the Phase 2 Firestore schema
- `firestore.rules` — Hardened zero-trust rules enforcing owner-only read/write, strict field allowlists, immutable fields, and default-deny on unspecified paths
- `firebase.json` — Single-database emulator config bound to port `8085`
- `firestore.test.js` — Local rules unit tests run with `@firebase/rules-unit-testing`

### Testing & Deploying Security Rules
```bash
# Run local rules unit tests against the Firestore emulator (port 8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js

# Deploy rules via AI Studio DeployRules RPC or locally with Firebase CLI:
firebase deploy --only firestore:rules
```

### Manual Firebase Console Note (Email/Password Auth)
Automated provisioning in AI Studio enables **Google Sign-In (Credential Manager)** and **Firestore Enterprise**. To also support Email/Password sign-in later, enable **Email/Password** manually under **Firebase Console → Authentication → Sign-in method**.

---

## Implemented Screens (All 11)

1. **Welcome / Landing Screen** — Branding, tagline, illustration, Get Started & Log In CTAs.
2. **Sign-Up Screen** — Optional display name hint + Google Sign-In via Credential Manager (loading & error states).
3. **Login Screen** — Google Sign-In via Credential Manager with session persistence, loading spinner, and friendly error banner.
4. **Beginner Onboarding** — 5-step friendly flow (local preview until Phase 3).
5. **Main Dashboard (Home)** — Greeting synced with authenticated account name, Week 1–6 hero card, weekly progress, next workout CTA, shortcuts, pod preview, and encouragement.
6. **Six-Week Programme Overview** — Expandable Weeks 1–6 (sample data until Phase 4).
7. **Workout Session Detail** — Demo exercise prescriptions, check-off mode, and completion feedback.
8. **Exercise Library** — Search, category filters, empty state, and beginner tips bottom sheet.
9. **Beginner Pods** — Optional 3–5 member starter pods and supportive notes (sample data until Phase 6).
10. **Return Pass** — Calm illustration and 5 guilt-free restart options.
11. **Profile & Settings** — Real Firebase email/status, Firestore-backed full name editing, preferences (local until Phase 3), notification toggles, About dialog, and real Firebase Sign-Out.

---

## Current Limitations (Phase 2)

- **Auth Provider:** Google Sign-In is live; Email/Password Auth requires manual Firebase Console activation.
- **Data Scope:** Only `users/{uid}` persists in Firestore in Phase 2. Onboarding preferences, programme state, workouts, pods, and Return Pass remain in-memory sample data until Phases 3–7.
- **Exercise Content:** Exercise lists and prescriptions remain placeholder demo content awaiting professional review.
- **Device/Emulator Testing:** Interactive Google Sign-In UI flow cannot be executed directly in this build container (no ADB/emulator available here).

---

## Planned Roadmap

- **Phase 3:** Persistent beginner onboarding and user profile data
- **Phase 4:** Six-week programme and exercise library backend
- **Phase 5:** Workout sessions, completion, and progress tracking
- **Phase 6:** Beginner pods and shared weekly goals
- **Phase 7:** Return Pass and restart experience
- **Phase 8:** Admin and programme management
- **Phase 9:** Testing, security review, performance, and release readiness
