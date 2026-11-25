# Backend Requirements Specification

This document organizes all backend responsibilities discovered in the native Android app (`/Users/gokulkrishnan/AndroidStudioProjects/Homies`) and the React Native reference (`/Users/gokulkrishnan/Documents/homies_app-main`).

---

## 1. Requirement Categories

- **Category A — Required by Existing Android Behavior**: Must be implemented for the compiled Android app to function against a live backend.
- **Category B — Inferred from React Native Reference**: Evidenced by the original RN app; requires confirmation where Android differs or simplifies.
- **Category C — Necessary Backend Design Decisions**: Infrastructure, security, and schema decisions not dictated by client code.
- **Category D — Optional / Future Functionality**: Capabilities not required for current Android parity.

---

## 2. Functional Modules & Use Cases

### 2.1 Authentication, Onboarding & Session Restoration (Category A)

1. **Splash / Session Restoration** (`SplashScreen.kt:41-51`)
   - **User Action**: Launches app.
   - **Android Local**: Waits `1800ms`, reads `token` and `user` from `TokenManager` (DataStore `homies_prefs`). If present, calls `socketManager.connect(token)` and routes via `evaluateAuthRoute(user)`.
   - **Backend Expectation**: Validate JWT on subsequent API calls and Socket.IO handshake (`auth.token`). Note: Android does **not** call `/auth/profile` on splash; it trusts cached `User` until profile/onboarding screens refresh it (`UNRESOLVED`: whether `/auth/profile` should be called on cold start or 401 should force logout).
   - **Failure**: Currently, if a stored token is expired/invalid, API calls return 401/error and Android shows an error toast without an automatic global logout interceptor (`UNRESOLVED`).

2. **Google Sign-In & Login** (`AuthScreens.kt:151-171`, `GoogleAuthHelper.kt:15-39`)
   - **User Action**: Taps "Continue with Google" on `LoginScreen`.
   - **Android Local**: Obtains `GoogleProfileCache(email, firstName)` via Android Credential Manager (`GetGoogleIdOption`).
   - **Sends to Backend**: `POST /api/auth/login` with `{ "email": "...", "platform": "google" }`.
   - **Backend Operation**: Look up existing user by `email` (and `platform`); issue JWT `token`; return `{ success: true, data: { user, token } }`.
   - **Persistence**: Read `users` record; optionally update `lastLoginAt` (`PROPOSED`).
   - **Android Handling**: Saves `token` + `user` (`isLoggedIn = false` initially), connects Socket.IO, routes via `evaluateAuthRoute(user)`.
   - **Failure**: Non-2xx or `success == false` displays `message` toast (`"Failed to authenticate with backend."`).

3. **Registration (Email/Google Pre-check + 6-Step Basic Details)** (`AuthScreens.kt:173-230, 673-946`)
   - **User Action**: Taps "Register" → signs in with Google on `RegisterScreen` → completes 6 steps on `BasicDetailsScreen` (Age bracket, Country/State/City, 10-digit Mobile, Profession, Work Timing, Work Description >= 10 chars).
   - **Android Local**: Caches `GoogleProfileCache(email, firstName)` locally; formats `workTiming` as UTC ISO-8601 string (`yyyy-MM-dd'T'HH:mm:ss.SSS'Z'`).
   - **Sends to Backend**: `POST /api/auth/register` with `{ email, platform: "google", firstName, dob: "2008-03-11T06:35:00.000Z", city, state, country, mobileNumber, profession, workTiming, typeOfWork }`.
   - **Backend Operation**: Reject duplicate `email` (or handle idempotently — `UNRESOLVED`), generate unique internal `id`/`_id` and public `homieId` (e.g., `HOM-XXXXXX`), persist user with `isImageVerified = false`, `helps = []`, `interests = []`, issue JWT `token`.
   - **Android Handling**: Saves session, connects Socket.IO, routes via `evaluateAuthRoute(user)` (to `FaceVerification`).
   - **Failure**: Shows error toast and navigates back to `LoginScreen` (`onFailureLogin`).

4. **Face Verification & Status Update** (`AuthScreens.kt:232-292, 949-1062`)
   - **User Action**: Grants camera permission, aligns face in oval overlay, taps "Verify Face".
   - **Android Local**: Captures bitmap via CameraX, JPEG-compresses at quality `85`, Base64-encodes (`NO_WRAP`).
   - **Sends to Backend**:
     1. `POST /api/verification/image` with `{ "image": "<base64>" }`.
     2. If client-side checks pass, `PATCH /api/auth/verification` with `{ "id": "<userId>", "isImageVerified": true, "isVoiceVerified": false }`.
   - **Backend Operation**:
     1. Run face detection/gender/confidence analysis on Base64 image; return `{ faces_detected, confidence, gender, verified, message }`.
     2. On `PATCH /auth/verification`, persist `isImageVerified = true` (and `isVoiceVerified`) on the user record.
   - **Client-Side Rules (`CONFIRMED-IN-CODE`)**: `facesDetected == 1`, `confidence > 0.75`, `gender.equals("male", ignoreCase = true)`.
   - **Failure**: Shows specific toast (`Expected 1 face...`, `Low confidence score...`, `Only male users are permitted.`), clears captured image for retry.

5. **Help & Interest Selection (Onboarding & Profile Edit)** (`AuthScreens.kt:294-370, 1065-1163`)
   - **User Action**: Selects >= 1 Help category, then >= 1 Interest/Specialization.
   - **Sends to Backend**:
     - `GET /api/helps` & `GET /api/interests`
     - `GET /api/auth/profile?userId=<userId>` (to pre-select existing values)
     - `PUT /api/auth/update-profile` with `{ id, helps }` or `{ id, interests }`
   - **Backend Operation**: Return catalog lists; update `helps` or `interests` array on user (partial update: omitted field must NOT overwrite existing array!).
   - **Android Handling**: Updates `TokenManager` cached `User`; advances to `InterestSelection` → `UserIdGenerated` (or pops back when `from == "Profile"`).

6. **User ID Generated & Onboarding Completion** (`AuthScreens.kt:372-395, 1166-1298`)
   - **User Action**: Views generated `homieId` badge, taps "Get Started".
   - **Sends to Backend**: `GET /api/auth/profile?userId=<userId>` to ensure `homieId` and latest flags are populated.
   - **Android Local**: Sets `isLoggedIn = true` in DataStore and navigates to `MainTabScreen`.

7. **Logout** (`DashboardScreens.kt:275-281`)
   - **User Action**: Taps "Logout" on `ProfileScreen`.
   - **Android Local**: Calls `socketManager.disconnect()` and `tokenManager.clearSession()`. No REST logout endpoint is called (`CONFIRMED-IN-CODE`).

---

### 2.2 Feeds, Posts, Media & Comments (Category A)

1. **HelpList, Social & TrueEvents Feeds** (`DashboardScreens.kt:125-180`)
   - **User Action**: Views `Social`, `TrueEvents`, or `HelpList` tab; pulls to refresh; scrolls to bottom for pagination; taps Pat (like).
   - **Sends to Backend**:
     - `GET /api/posts?page=<page>&limit=10&type=<HELP|SOCIAL|TRUE_EVENTS>`
     - `POST /api/posts/{id}/toggle-like`
   - **Backend Operation**: Return paginated posts filtered by `type`, sorted newest-first (`INFERRED-FROM-REFERENCE`), with per-user `isPatted` boolean and `pats` / `totalComments` counts. Toggle like record for authenticated user.
   - **Pagination**: 1-indexed pages, default `limit = 10`. Android stops when `currentPage >= totalPages`.

2. **Post Creation & Media Upload** (`DetailScreens.kt:373-479`)
   - **User Action**: Opens `CreatePostScreen` from `HelpList` or `Social`, selects up to 5 images/videos via Photo Picker, selects hashtags, enters text, taps Post.
   - **Sends to Backend**:
     - `GET /api/hashtags`
     - `POST /api/upload/multiple` (multipart field name: `files`, up to 5 parts)
     - `POST /api/posts` with `{ type: "HELP" | "SOCIAL", content, media: [{ type: "image"|"video", uri }], hashtags: [...] }`
   - **Backend Operation**: Store uploaded files in durable object/file storage, return public/accessible URLs + mimetypes; create `Post` attributed to authenticated user (`req.user.id`).
   - **Note**: In `DemoModeConfig.isOfflineDemoEnabled == true`, `PostDetailViewModel.uploadMediaUris` caches picked URIs locally in `context.cacheDir` (`DEMO-ONLY`), bypassing `/upload/multiple`. In production (`BuildConfig.DEBUG == false`), `/upload/multiple` is called.

3. **Post Details, Comments & Nested Replies** (`DetailScreens.kt:481-561`)
   - **User Action**: Opens a post; scrolls comments; taps "Reply (N)" to open nested reply thread (`parentCommentId`); pats post or comment; submits comment/reply.
   - **Sends to Backend**:
     - `GET /api/posts/{id}`
     - `GET /api/comments?page=<page>&limit=5&postId=<postId>` (top-level) OR `GET /api/comments?page=<page>&limit=5&commentId=<parentCommentId>` (replies)
     - `POST /api/comments` with `{ postId, content, parentCommentId? }`
     - `POST /api/comments/{id}/toggle-like`
   - **Backend Operation**: Return post details; return paginated top-level comments (`parentCommentId == null`) or replies (`parentCommentId == commentId`); increment `Post.totalComments` and parent `Comment.repliesCount` on comment creation; toggle comment like.

---

### 2.3 Chat & Expert Interactions (Category A)

1. **Experts & Conversations Listing** (`DashboardScreens.kt:182-267`)
   - **User Action**: Opens `Chat` tab (`Experts` / `Conversations` sub-tabs), scrolls for pagination.
   - **Sends to Backend**:
     - `GET /api/users/experts?page=<page>&limit=10`
     - `GET /api/chats/conversations?page=<page>&limit=10`
   - **Real-time**: Listens for `chat:update` and `status_change` on Socket.IO.
   - **Android Sorting**: Sorts both lists with online users/experts first (`isOnline` descending).

2. **Starting / Opening a Conversation & Messaging** (`DetailScreens.kt:129-199`, `SocketManager.kt`)
   - **User Action**: Taps an Expert (`fromTab = "Experts"`, `conversationId = "new"`) or an existing Conversation (`fromTab = "Conversations"`), sends messages, closes chat.
   - **Sends to Backend**:
     - If `fromTab == "Experts"` and `conversationId == "new"`: `POST /api/chats/conversations` with `{ "expertId": "<expertId>" }` (must find-or-create active conversation).
     - `GET /api/chats/conversations/{id}/messages`
     - Socket.IO: `join_chat`, `send_message`, `leave_room`; listens for `receive_message` and `message:new`.
   - **Completed Conversations (`CONFIRMED-IN-CODE`)**: When `ConversationData.status == "completed"`, `ChatListScreen` displays `"Conversation has ended, Please create new conversation."` in red (`DashboardScreens.kt:460-467`). `ChatWindowScreen` disables/hides input (`DetailScreens.kt` — `UNRESOLVED` whether server also rejects `send_message` on completed conversations; **Category C** strongly recommends server-side enforcement).

---

### 2.4 Local-Only / Non-Backend Screens (Category A / Info)

- **Crisis Helplines (`CrisisHelpScreen`, `DetailScreens.kt:885-937`)**: Static list of 6 Indian helplines launching `ACTION_DIAL`. No backend dependency.
- **UserProfile (`UserProfileScreen`, `DetailScreens.kt:868-880`)**: Currently a minimal stub displaying `userId` (`UNRESOLVED`: React Native also had `handleProfilePress` commented out in `HelpListScreen.tsx:83-85`).

---

## 3. Category B — Inferred from React Native Reference

1. **Category-filtered Expert Search**: `src/services/userService.ts:6` has a commented-out query `?page=${page}&expert=${expert}&limit=10` and `ChatScreen.tsx:101` passes `currentCategory` (`helps`). Android currently sends only `page` and `limit`. Backend should accept optional `expert`/`category` query param without requiring it.
2. **Response Envelope Variants**: RN expected `data.user` on `/auth/profile`, `data.post` on `/posts/{id}`, and `pages` on `/comments`. See `API_CONTRACTS.md` and `OPEN_QUESTIONS.md` for exact reconciliation.
3. **Completed Conversation Timer / Profanity Filter**: Android gates profanity filter behind `ENABLE_CHAT_SESSION_TIMER_AND_FILTER` (`DetailScreens.kt:172`); RN did not have an active server-enforced session timer in the baseline.

---

## 4. Category C — Necessary Backend Design Decisions

1. **Database & Schema**: Choice of database (e.g., PostgreSQL or MongoDB; `_id` alternates in Android models suggest original backend used MongoDB/Mongoose).
2. **JWT Signing & Expiry**: Secret management, token TTL, and 401 handling (no refresh-token endpoint exists in either client).
3. **Object Storage for Media**: S3 / GCS / Cloudflare R2 for `/upload/multiple` so URLs are durable and cross-device accessible.
4. **Face Verification Provider**: Server-side ML / cloud vision service (AWS Rekognition, Azure Face, or Python service) returning `faces_detected`, `confidence`, `gender`.
5. **Authorization & Privacy**: Ensuring users can only edit their own profile, post/comment as themselves (derived from JWT, not client body), access only conversations they participate in, and securely handle/purge verification selfies.

---

## 5. Category D — Optional / Future Functionality

- Refresh token endpoint (`POST /auth/refresh`).
- Push notifications (FCM) for offline chat messages.
- Full public user profile endpoint (`GET /users/{id}/profile`) for `UserProfileScreen`.
- Voice verification (`isVoiceVerified` is sent as `false` in `UpdateVerificationRequest`, never activated).
- Account deletion / post deletion / reporting endpoints (not present in either codebase).
