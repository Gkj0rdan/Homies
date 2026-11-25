# Open Questions & Contract Discrepancies

Every item below was discovered by cross-checking the native Android app against the React Native reference. Project-owner confirmation is required before finalizing backend behavior.

---

### OQ-1: `GET /auth/profile` Response Envelope Mismatch (`CONFIRMED-IN-CODE`)
- **Android (`HomiesApiService.kt:55`)**: Expects `ApiResponse<User>` (`data: { id, name, ... }`).
- **React Native (`src/redux/actions/authActions.ts:182`)**: Reads `response.data.user` (`data: { user: { ... } }`).
- **Impact**: If the backend wraps `user` inside `data.user`, Android's `User` fields will deserialize as empty/default values.
- **Recommendation**: Return `User` directly in `data` to support the Android client (or coordinate a client update if RN must also stay compatible).

### OQ-2: `GET /posts/{id}` Response Envelope Mismatch (`CONFIRMED-IN-CODE`)
- **Android (`HomiesApiService.kt:78`)**: Expects `ApiResponse<Post>` (`data: { id, content, ... }`).
- **React Native (`src/screens/Dashboard/PostDetailsScreen.tsx:73`)**: Reads `json.data?.post`.
- **Recommendation**: Return `Post` directly in `data` for Android.

### OQ-3: `GET /comments` Pagination Key Mismatch (`CONFIRMED-IN-CODE`)
- **Android (`PostModels.kt:80-84`)**: `CommentListResponse` has `totalPages: Int = 1` with **no** `@SerializedName(alternate = ["pages"])`.
- **React Native (`PostDetailsScreen.tsx:111`)**: Reads `json.data.pages || 1`.
- **Impact**: If backend returns `"pages"` instead of `"totalPages"`, Android comment pagination stops after page 1.
- **Recommendation**: Backend must return `"totalPages"` (and may optionally also include `"pages"`).

### OQ-4: `POST /chats/conversations` `expert_id` Field Type (`CONFIRMED-IN-CODE`)
- **Android (`ChatModels.kt:23-24`)**: `ConversationData.expert` (`@SerializedName("expert_id")`) is `ChatUserRef?` (JSON object).
- **React Native (`ChatWindowScreen.tsx:102`)**: Treated `response.data.expert_id` as a string ID.
- **Impact**: If backend returns `"expert_id": "expert_1"` (string) instead of `{ "id": "expert_1", "name": "..." }`, Android Gson throws a `JsonSyntaxException` and `createConversation` fails.
- **Recommendation**: Return `"expert_id"` as a populated `ChatUserRef` object.

### OQ-5: Google Sign-In Without Server-Side `idToken` Verification (`CONFIRMED-IN-CODE`)
- **Evidence**: `GoogleAuthHelper.kt:32-38` extracts `email` and `firstName` locally and sends `{ email, platform: "google" }` to `/auth/login` and `/auth/register` without sending `googleCred.idToken`.
- **Impact**: Anyone knowing an email could call `/auth/login` unless server-side token verification is added in a future client update.
- **Question**: Should `/auth/login` and `/auth/register` accept `{ email, platform }` for current Android compatibility, or will a client PR be made to send `idToken`?

### OQ-6: Registration `dob` Placeholder vs. `ageBracket` (`CONFIRMED-IN-CODE`)
- **Evidence**: `BasicDetailsScreen` (both Android `AuthScreens.kt:679, 694` and RN `BasicDetailsScreen.tsx:22, 94`) requires the user to select `ageBracket` (`"18-24"` .. `"65+"`), yet `RegisterRequest` sends a hardcoded `dob: "2008-03-11T06:35:00.000Z"` and omits `ageBracket`.
- **Question**: Should the backend ignore the placeholder `dob`, or should Android be updated to send `ageBracket`?

### OQ-7: Registration `workTiming` Start vs. End Time (`CONFIRMED-IN-CODE`)
- **Evidence**: `BasicDetailsScreen` collects both Start Time and End Time, but `RegisterRequest.workTiming` sends only one UTC ISO timestamp (Start Time).
- **Question**: Is a single `workTiming` timestamp sufficient on the backend, or is an end time needed?

### OQ-8: Completed Conversation Enforcement & Trigger (`UNRESOLVED`)
- **Evidence**: `ConversationData.status == "completed"` is handled in UI (`DashboardScreens.kt:460-467`), but no REST endpoint or Socket.IO event in either codebase transitions a conversation from `"active"` to `"completed"`.
- **Question**: What triggers a conversation to become `"completed"` (admin/expert dashboard, time-based expiry, or future endpoint), and should the server reject `send_message` on completed conversations?

### OQ-9: `UserProfileScreen` Public Profile Endpoint (`UNRESOLVED`)
- **Evidence**: `UserProfileScreen` (`DetailScreens.kt:868-880`) is a minimal stub displaying `userId`, and RN `HelpListScreen.tsx:83-85` had `handleProfilePress` commented out.
- **Question**: Is `GET /auth/profile?userId=<otherUserId>` intended to return public fields of another user, or is a separate public profile endpoint planned?

### OQ-10: Verification Selfie Retention & `TRUE_EVENTS` Authoring (`UNRESOLVED`)
- **Evidence**: `CreatePostScreen` only allows `HELP` or `SOCIAL` (`DetailScreens.kt:457`), while `TrueEventsScreen` fetches `type=TRUE_EVENTS`.
- **Questions**:
  1. Are `TRUE_EVENTS` posts created only by admins/moderators on the backend?
  2. Should verification selfies sent to `POST /verification/image` be discarded immediately after ML inference?
