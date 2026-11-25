# Authentication, Authorization & Face Verification

## 1. Authentication Overview

Homies uses **Google Sign-In (Client-Side Identity)** followed by **Backend Session Issuance (JWT Bearer Token)** (`CONFIRMED-IN-CODE`).

- **No password-based auth** exists in Android or React Native.
- **No refresh-token flow** exists in Android or React Native.
- All authenticated REST calls include `Authorization: Bearer <token>` via `AuthInterceptor.kt:19-23`.
- Socket.IO authenticates via `auth: { token }` in `SocketManager.kt:29` (and `src/services/socketService.ts:15-17`).

---

## 2. Google Sign-In & Credential Flow

1. **Android Client (`GoogleAuthHelper.kt:15-39`)**:
   - Uses `androidx.credentials.CredentialManager` with `GetGoogleIdOption`.
   - Configured with `<GOOGLE_WEB_CLIENT_ID>` (`setServerClientId(...)`).
   - Extracts `GoogleProfileCache(email = googleCred.id, firstName = googleCred.givenName ?: ...)`.
   - **Important (`CONFIRMED-IN-CODE`)**: Android does **not** send the Google ID token (`googleCred.idToken`) to the backend! It sends only `{ "email": "...", "platform": "google" }` to `/auth/login` or `/auth/register`.
   - **Security Implication (`PROPOSED` / `OPEN_QUESTIONS`)**: Trusting a raw `email` without verifying a Google `idToken` allows account impersonation if an attacker knows a user's email. Consider adding optional `idToken` verification in a future client update, or document the risk for the project owner.

---

## 3. Login vs. Registration Flows

| Step | Login (`LoginScreen`) | Registration (`RegisterScreen` → `BasicDetailsScreen`) |
|---|---|---|
| Google Sign-In | Calls `GoogleAuthHelper.signIn` | Calls `GoogleAuthHelper.signIn`, stores `GoogleProfileCache` locally |
| Intermediate UI | None | 6-step `BasicDetailsScreen` (Age bracket, Country/State/City, 10-digit Mobile, Profession, Work Timing, Work Description >= 10 chars) |
| API Call | `POST /api/auth/login` | `POST /api/auth/register` |
| Request Payload | `{ "email": "...", "platform": "google" }` | `{ email, platform: "google", firstName, dob, city, state, country, mobileNumber, profession, workTiming, typeOfWork }` |
| Expected Response | `ApiResponse<UserData>` (`{ success, message, data: { user, token } }`) | `ApiResponse<UserData>` (`{ success, message, data: { user, token } }`) |
| Local Persistence | `tokenManager.saveSession(token, user, isLoggedIn = false)` | `tokenManager.saveSession(token, user, isLoggedIn = false)` |
| Post-Auth Action | `socketManager.connect(token)` → `evaluateAuthRoute(user)` | `socketManager.connect(token)` → `evaluateAuthRoute(user)` |

### Known Registration Payload Quirks (`CONFIRMED-IN-CODE`)
1. `dob`: Both Android (`AuthScreens.kt:203`) and RN (`BasicDetailsScreen.tsx:94`) send a hardcoded placeholder `"2008-03-11T06:35:00.000Z"` even though Step 1 requires selecting `ageBracket` (`"18-24"`, `"25-34"`, `"35-44"`, `"45-54"`, `"55-64"`, `"65+"`). `ageBracket` is on `User` model (`UserModels.kt:22`) but is **not** in `RegisterRequest`.
2. `workTiming`: Step 5 collects both Start Time and End Time, but `RegisterRequest.workTiming` sends only a single UTC ISO-8601 timestamp formatted from Start Time (`AuthScreens.kt:906-926`).

---

## 4. Onboarding State Machine (`evaluateAuthRoute`)

Defined identically in Android (`Screen.kt:57-64`) and RN (`authActions.ts:20-51, 82-113`):

```text
User authenticated (token + user present)
  │
  ├── !user.isImageVerified ──────────► FaceVerification
  │
  ├── user.helps.isEmpty() ───────────► HelpSelection (?from=Auth)
  │
  ├── user.interests.isEmpty() ───────► InterestSelection (?from=Auth)
  │
  └── all satisfied ──────────────────► MainTab (or UserIdGenerated during initial onboarding)
```

### Session Persistence (`TokenManager.kt:27-77`)
Android DataStore (`homies_prefs`) stores:
- `auth_token` (`String`)
- `user_json` (`User` serialized via Gson)
- `is_logged_in` (`Boolean` — set `true` when tapping "Get Started" on `UserIdGeneratedScreen`)
- `google_profile_cache` (`GoogleProfileCache`)

On Logout (`DashboardScreens.kt:275-281`), Android calls `socketManager.disconnect()` and `tokenManager.clearSession()`.

---

## 5. Face Verification Pipeline

1. **Capture (`AuthScreens.kt:949-1062`, `CameraPreview.kt`)**:
   - Requests `Manifest.permission.CAMERA`.
   - Renders live CameraX preview with an oval guide and animated laser line.
   - On "Verify Face", captures a `Bitmap`, compresses as JPEG (`quality = 85`), encodes to Base64 (`Base64.NO_WRAP`).

2. **Server Analysis (`POST /api/verification/image`)**:
   - Request: `{ "image": "<base64_jpeg_string>" }`
   - Timeout: `120s` (`NetworkModule.kt:39`, `src/services/authService.ts:39`).
   - Expected Response (`UserModels.kt:68-75`):
     ```json
     {
       "success": true,
       "data": {
         "faces_detected": 1,
         "confidence": 0.96,
         "gender": "male",
         "verified": true,
         "message": null
       }
     }
     ```
   - **Note**: JSON key is snake_case `faces_detected` (`@SerializedName("faces_detected")`), matching RN `FaceVerificationScreen.tsx:145`.

3. **Client-Side Acceptance Rules (`CONFIRMED-IN-CODE`, `AuthScreens.kt:243-263`, `FaceVerificationScreen.tsx:148-176`)**:
   - `facesDetected == 1` (else `"Verification failed: Expected 1 face, but detected <N>."`)
   - `confidence > 0.75` (else `"Verification failed: Low confidence score (<X>%). Please try again."`)
   - `gender.equals("male", ignoreCase = true)` (else `"Verification failed: Only male users are permitted."`)

4. **Verification Record Update (`PATCH /api/auth/verification`)**:
   - Request (`UserModels.kt:77-81`):
     ```json
     {
       "id": "<userId>",
       "isImageVerified": true,
       "isVoiceVerified": false
     }
     ```
   - Backend must persist `isImageVerified = true` (and `isVoiceVerified`) on the user record so future logins/profile fetches pass `evaluateAuthRoute`.

5. **Backend Security & Privacy Requirements (`PROPOSED` — requires confirmation)**:
   - Server should enforce the same `faces_detected == 1`, `confidence > 0.75`, `gender == "male"` rules before allowing `isImageVerified = true` (do not rely solely on client checks).
   - Verification selfies are sensitive biometric/personal data: **do not persist raw Base64 selfies permanently** unless explicitly required by policy; process in memory and discard immediately after classification.

---

## 6. Authorization & Access Control (`PROPOSED` / `CONFIRMED-IN-CODE`)

- **Public Endpoints** (no Bearer token available yet):
  - `POST /api/auth/login`
  - `POST /api/auth/register`
  - `GET /api/helps`, `GET /api/interests` (called after auth in current flow, but catalog-only)
- **Authenticated Endpoints** (require valid `Authorization: Bearer <token>`):
  - `POST /api/verification/image`, `PATCH /api/auth/verification`
  - `PUT /api/auth/update-profile`, `GET /api/auth/profile`
  - All `/posts*`, `/comments*`, `/hashtags`, `/upload/multiple`, `/users/experts`, `/chats/conversations*`
- **Ownership Rules (`PROPOSED`)**:
  - `PUT /auth/update-profile` and `PATCH /auth/verification` should verify `req.user.id == body.id` (or derive user ID from JWT).
  - `POST /posts` and `POST /comments` do **not** send `userId` in the request body (`CreatePostRequest`, `CreateCommentRequest`); the backend **must** derive the author from the JWT `Authorization` header.
  - `GET /chats/conversations/{id}/messages` and Socket.IO `join_chat` / `send_message` must verify the authenticated user is a participant (`user_id` or `expert_id`) of that conversation.
