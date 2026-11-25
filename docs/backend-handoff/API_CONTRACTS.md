# REST API Contract Specification

**Base URL** (`CONFIRMED-IN-CODE`, `NetworkModule.kt:23`, `src/services/api.ts:5`):
`https://api.homies.support/api/`

**Standard Envelope** (`CONFIRMED-IN-CODE`, `UserModels.kt:5-9`):
```json
{
  "success": true,
  "message": "Optional status or error message",
  "data": {}
}
```
All endpoints below are relative to `/api/`. Unless marked **Public**, every request includes `Authorization: Bearer <token>` and `Content-Type: application/json` (except `POST /upload/multiple`, which uses `multipart/form-data`) via `AuthInterceptor.kt:15-30`.

---

## Summary Inventory (19 Endpoints)

| # | Method | Path | Function (`HomiesApiService.kt`) | Auth | Status |
|---|---|---|---|---|---|
| 1 | `POST` | `auth/register` | `register` | Public | `CONFIRMED-IN-CODE` |
| 2 | `POST` | `auth/login` | `login` | Public | `CONFIRMED-IN-CODE` |
| 3 | `GET` | `helps` | `getHelps` | Bearer (optional) | `CONFIRMED-IN-CODE` |
| 4 | `GET` | `interests` | `getInterests` | Bearer (optional) | `CONFIRMED-IN-CODE` |
| 5 | `PUT` | `auth/update-profile` | `updateProfile` | Bearer | `CONFIRMED-IN-CODE` |
| 6 | `GET` | `auth/profile` | `getProfile` | Bearer | `CONFIRMED-IN-CODE` (envelope mismatch with RN) |
| 7 | `POST` | `verification/image` | `verifyFace` | Bearer | `CONFIRMED-IN-CODE` |
| 8 | `PATCH` | `auth/verification` | `updateVerification` | Bearer | `CONFIRMED-IN-CODE` |
| 9 | `GET` | `hashtags` | `getHashtags` | Bearer | `CONFIRMED-IN-CODE` |
| 10 | `POST` | `upload/multiple` | `uploadMediaFiles` | Bearer | `CONFIRMED-IN-CODE` |
| 11 | `GET` | `posts` | `getPosts` | Bearer | `CONFIRMED-IN-CODE` |
| 12 | `GET` | `posts/{id}` | `getPostDetails` | Bearer | `CONFIRMED-IN-CODE` (envelope mismatch with RN) |
| 13 | `POST` | `posts` | `createPost` | Bearer | `CONFIRMED-IN-CODE` |
| 14 | `POST` | `posts/{id}/toggle-like` | `togglePostLike` | Bearer | `CONFIRMED-IN-CODE` |
| 15 | `GET` | `comments` | `getComments` | Bearer | `CONFIRMED-IN-CODE` (pagination key mismatch with RN) |
| 16 | `POST` | `comments` | `createComment` | Bearer | `CONFIRMED-IN-CODE` |
| 17 | `POST` | `comments/{id}/toggle-like` | `toggleCommentLike` | Bearer | `CONFIRMED-IN-CODE` |
| 18 | `GET` | `users/experts` | `getExperts` | Bearer | `CONFIRMED-IN-CODE` |
| 19 | `POST` | `chats/conversations` | `createConversation` | Bearer | `CONFIRMED-IN-CODE` (`expert_id` type mismatch risk) |
| 20 | `GET` | `chats/conversations` | `getConversations` | Bearer | `CONFIRMED-IN-CODE` |
| 21 | `GET` | `chats/conversations/{id}/messages` | `getMessages` | Bearer | `CONFIRMED-IN-CODE` |

*(Note: 21 Retrofit methods in `HomiesApiService.kt:39-117` across 19 distinct URI patterns.)*

---

## 1. Authentication & Onboarding

### 1.1 `POST /api/auth/register`
- **Called from**: `AuthViewModel.registerWithCachedProfile` (`AuthScreens.kt:212`), RN `registerApi` (`authService.ts:4`).
- **Auth**: Public.
- **Request Body** (`RegisterRequest`, `UserModels.kt:48-60`):
```json
{
  "email": "arjun@example.com",
  "platform": "google",
  "firstName": "Arjun",
  "dob": "2008-03-11T06:35:00.000Z",
  "city": "Bengaluru",
  "state": "Karnataka",
  "country": "India",
  "mobileNumber": "9876543210",
  "profession": "Software Engineer",
  "workTiming": "2026-11-13T03:30:00.000Z",
  "typeOfWork": "Backend API and distributed systems work"
}
```
- **Success Response (200/201)** (`ApiResponse<UserData>`, `UserModels.kt:11-36`):
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": "usr_101",
      "name": "arjun",
      "email": "arjun@example.com",
      "dob": "2008-03-11T06:35:00.000Z",
      "ageBracket": null,
      "country": "India",
      "state": "Karnataka",
      "city": "Bengaluru",
      "mobileNumber": "9876543210",
      "profession": "Software Engineer",
      "workTiming": "2026-11-13T03:30:00.000Z",
      "typeOfWork": "Backend API and distributed systems work",
      "helps": [],
      "interests": [],
      "isImageVerified": false,
      "isVoiceVerified": false,
      "isProfileVerified": false,
      "homieId": "HOM-10142"
    }
  }
}
```
- **Error Handling**: On non-2xx or `success == false`, Android shows `message` toast and navigates back to `LoginScreen`.
- **Backend Operation & Persistence**: Create user record, generate unique `id`/`_id` and `homieId`, issue JWT `token`. Reject duplicate `email` (e.g., `409 Conflict`).

### 1.2 `POST /api/auth/login`
- **Called from**: `AuthViewModel.loginWithGoogleEmail` (`AuthScreens.kt:155`), RN `loginApi` (`authService.ts:9`).
- **Auth**: Public.
- **Request Body** (`LoginRequest`, `UserModels.kt:43-46`):
```json
{
  "email": "arjun@example.com",
  "platform": "google"
}
```
- **Success Response (200)**: Same `ApiResponse<UserData>` shape as `/auth/register`.
- **Error Handling**: 404/401/400 with `{ "success": false, "message": "User not found" }` shows toast `"Failed to authenticate with backend."` (or server `message`).

### 1.3 `GET /api/helps`
- **Called from**: `AuthViewModel.loadHelps` (`AuthScreens.kt:298`), RN `getHelpsApi`.
- **Success Response (200)** (`ApiResponse<HelpsResponse>`, `UserModels.kt:83-90`):
```json
{
  "success": true,
  "data": {
    "helps": [
      { "id": "h1", "help": "Career Stress" },
      { "id": "h2", "help": "Work-Life Balance" }
    ]
  }
}
```

### 1.4 `GET /api/interests`
- **Called from**: `AuthViewModel.loadInterests` (`AuthScreens.kt:317`), RN `getInterestsApi`.
- **Success Response (200)** (`ApiResponse<InterestsResponse>`, `UserModels.kt:92-99`):
```json
{
  "success": true,
  "data": {
    "interests": [
      { "id": "i1", "interest": "Fitness" },
      { "id": "i2", "interest": "Tech" }
    ]
  }
}
```

### 1.5 `PUT /api/auth/update-profile`
- **Called from**: `AuthViewModel.saveHelps` & `saveInterests` (`AuthScreens.kt:337, 357`), RN `updateProfileApi`.
- **Auth**: Bearer token.
- **Request Body** (`UpdateProfileRequest`, `UserModels.kt:62-66`):
```json
{
  "id": "usr_101",
  "helps": ["Career Stress", "Anxiety"]
}
```
  *(Note: `helps` and `interests` are sent independently in separate calls. Backend MUST only update fields present/non-null in the payload.)*
- **Success Response (200)** (`ApiResponse<User>`):
```json
{
  "success": true,
  "data": { "id": "usr_101", "helps": ["Career Stress", "Anxiety"], "interests": ["Fitness"] }
}
```

### 1.6 `GET /api/auth/profile`
- **Called from**: `AuthViewModel.loadHelps`, `loadInterests`, `loadProfileForBadge` (`AuthScreens.kt:302, 321, 380`), RN `getProfileApi`.
- **Auth**: Bearer token.
- **Query Params**: `userId` (String, required).
- **Success Response (200)**:
  - **Android expects (`ApiResponse<User>`, `HomiesApiService.kt:55`)**: `data` is the `User` object directly:
    ```json
    {
      "success": true,
      "data": {
        "id": "usr_101",
        "name": "arjun",
        "email": "arjun@example.com",
        "helps": ["Career Stress"],
        "interests": ["Fitness"],
        "isImageVerified": true,
        "homieId": "HOM-10142"
      }
    }
    ```
  - **RN Discrepancy (`CONFIRMED-IN-CODE`)**: RN `authActions.ts:182` read `response.data.user`. For Android parity, `data` MUST be the `User` object directly (see `OPEN_QUESTIONS.md`).

### 1.7 `POST /api/verification/image`
- **Called from**: `AuthViewModel.verifyFaceBitmap` (`AuthScreens.kt:240`), RN `verifyFaceImage`.
- **Auth**: Bearer token.
- **Request Body**: `{ "image": "<base64_jpeg_no_wrap>" }`
- **Success Response (200)** (`ApiResponse<VerificationResult>`, `UserModels.kt:68-75`):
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
- **Client Rules**: Android checks `faces_detected == 1`, `confidence > 0.75`, `gender.equals("male", ignoreCase = true)`.

### 1.8 `PATCH /api/auth/verification`
- **Called from**: `AuthViewModel.verifyFaceBitmap` (`AuthScreens.kt:267`), RN `updateVerificationStatus`.
- **Auth**: Bearer token.
- **Request Body** (`UpdateVerificationRequest`, `UserModels.kt:77-81`):
```json
{
  "id": "usr_101",
  "isImageVerified": true,
  "isVoiceVerified": false
}
```
- **Success Response (200)** (`ApiResponse<Unit>`): `{ "success": true, "message": "Verification updated" }`

---

## 2. Feeds, Posts, Media & Comments

### 2.1 `GET /api/hashtags`
- **Called from**: `PostDetailViewModel.loadHashtags` (`DetailScreens.kt:376`), RN `hashtagService.getHashtags`.
- **Success Response (200)** (`ApiResponse<HashtagsResponse>`, `PostModels.kt:43-45`):
```json
{
  "success": true,
  "data": {
    "hashtags": ["CareerStress", "MentalHealth", "Fitness", "Routine", "Growth"]
  }
}
```

### 2.2 `POST /api/upload/multiple`
- **Called from**: `PostDetailViewModel.uploadMediaUris` (`DetailScreens.kt:421`, production mode), RN `postService.uploadMediaFiles`.
- **Content-Type**: `multipart/form-data`
- **Form Part**: `files` (list of 1 to 5 image/video binary parts; filenames `upload_<ts>.jpg` or `.mp4`).
- **Success Response (200)** (`ApiResponse<UploadMultipleResponse>`, `PostModels.kt:54-64`):
```json
{
  "success": true,
  "data": {
    "files": [
      {
        "url": "https://cdn.homies.support/uploads/img_123.jpg",
        "mimetype": "image/jpeg",
        "filename": "img_123.jpg"
      }
    ]
  }
}
```
  *(Android falls back to `file.path` if `url` is null, and `file.mime` if `mimetype` is null.)*

### 2.3 `GET /api/posts`
- **Called from**: `DashboardViewModel.loadFeed`, `loadNextPage` (`DashboardScreens.kt:130, 149`).
- **Query Params**: `page` (Int, 1-based), `limit` (Int, default `10`), `type` (`HELP` | `SOCIAL` | `TRUE_EVENTS`).
- **Success Response (200)** (`ApiResponse<PostListResponse>`, `PostModels.kt:11-41`):
```json
{
  "success": true,
  "data": {
    "posts": [
      {
        "id": "post_1",
        "userId": "usr_101",
        "authorName": "arjun_m",
        "type": "SOCIAL",
        "content": "Morning 5K done before work.",
        "media": [{ "type": "image", "uri": "https://cdn.homies.support/uploads/img_123.jpg" }],
        "hashtags": ["Fitness", "Routine"],
        "pats": 28,
        "isPatted": true,
        "totalComments": 1,
        "createdAt": "2026-11-12T07:15:00.000Z"
      }
    ],
    "page": 1,
    "totalPages": 3
  }
}
```
  *(Android accepts `_id` for `id`, `name` for `authorName`, `url` for `uri`, `postedTime` for `createdAt`, `pages` for `totalPages`.)*

### 2.4 `GET /api/posts/{id}`
- **Called from**: `PostDetailViewModel.loadPostDetails` (`DetailScreens.kt:485`).
- **Path Param**: `id` (Post ID).
- **Success Response (200)**:
  - **Android expects (`ApiResponse<Post>`, `HomiesApiService.kt:78`)**: `data` is the `Post` object directly.
  - **RN Discrepancy (`CONFIRMED-IN-CODE`)**: RN `PostDetailsScreen.tsx:73` read `json.data?.post`. Backend must return `Post` directly in `data` for Android.

### 2.5 `POST /api/posts`
- **Called from**: `PostDetailViewModel.createPost` (`DetailScreens.kt:459`).
- **Request Body** (`CreatePostRequest`, `PostModels.kt:47-52`):
```json
{
  "type": "HELP",
  "content": "How do you guys decompress after a 10-hour sprint?",
  "media": [{ "type": "image", "uri": "https://cdn.homies.support/uploads/img_123.jpg" }],
  "hashtags": ["CareerStress"]
}
```
  *(Note: Author `userId` and `authorName` are NOT in the request body; server derives author from JWT.)*
- **Success Response (200/201)** (`ApiResponse<Post>`).

### 2.6 `POST /api/posts/{id}/toggle-like`
- **Called from**: `DashboardViewModel.togglePat` (`DashboardScreens.kt:167`), `PostDetailViewModel.togglePostPat` (`DetailScreens.kt:524`).
- **Path Param**: `id` (Post ID).
- **Request Body**: Empty.
- **Success Response (200)** (`ApiResponse<Unit>`): `{ "success": true }`.

### 2.7 `GET /api/comments`
- **Called from**: `PostDetailViewModel.loadPostDetails`, `loadMoreComments` (`DetailScreens.kt:486, 504`).
- **Query Params**:
  - `page` (Int, 1-based)
  - `limit` (Int, default `5`)
  - `postId` (String?, present for top-level comments; `null`/omitted for replies)
  - `commentId` (String?, present for nested replies; `null`/omitted for top-level comments)
- **Success Response (200)** (`ApiResponse<CommentListResponse>`, `PostModels.kt:66-84`):
```json
{
  "success": true,
  "data": {
    "comments": [
      {
        "id": "comment_1",
        "postId": "post_1",
        "userId": "usr_102",
        "name": "rahul_k",
        "content": "Take a 20-minute walk without your phone.",
        "parentCommentId": null,
        "pats": 5,
        "isPatted": false,
        "repliesCount": 1,
        "postedTime": "2026-11-12T19:00:00.000Z"
      }
    ],
    "page": 1,
    "totalPages": 2
  }
}
```
  **CRITICAL (`CONFIRMED-IN-CODE`)**: `CommentListResponse.totalPages` does **not** have `@SerializedName(alternate = ["pages"])`, unlike `PostListResponse`. Backend MUST return `"totalPages"` (not `"pages"`) for comment pagination to work on Android.

### 2.8 `POST /api/comments`
- **Called from**: `PostDetailViewModel.addComment` (`DetailScreens.kt:550`).
- **Request Body** (`CreateCommentRequest`, `PostModels.kt:86-90`):
```json
{
  "postId": "post_1",
  "content": "Thanks, trying this tonight!",
  "parentCommentId": null
}
```
- **Success Response (200/201)** (`ApiResponse<Comment>`).
- **Persistence**: Create comment, increment `Post.totalComments`, and if `parentCommentId != null`, increment parent `Comment.repliesCount`.

### 2.9 `POST /api/comments/{id}/toggle-like`
- **Called from**: `PostDetailViewModel.toggleCommentPat` (`DetailScreens.kt:536`).
- **Path Param**: `id` (Comment ID).
- **Success Response (200)** (`ApiResponse<Unit>`).

---

## 3. Experts & Chat

### 3.1 `GET /api/users/experts`
- **Called from**: `DashboardViewModel.loadChatLists`, `loadMoreExperts` (`DashboardScreens.kt:193, 239`).
- **Query Params**: `page` (Int, default `1`), `limit` (Int, default `10`). *(RN also referenced optional `expert` category filter in commented code `userService.ts:6`.)*
- **Success Response (200)** (`ApiResponse<ExpertListResponse>`, `ChatModels.kt:43-51`, `UserModels.kt:101-112`):
```json
{
  "success": true,
  "data": {
    "list": [
      {
        "id": "expert_1",
        "name": "Dr. Siddharth Rao",
        "email": "siddharth@homies.support",
        "homiesId": "EXP-001",
        "status": "online",
        "profession": "Psychologist",
        "helps": ["Career Stress", "Anxiety"]
      }
    ],
    "pageMeta": {
      "page": 1,
      "pages": 2
    }
  }
}
```

### 3.2 `POST /api/chats/conversations`
- **Called from**: `ChatWindowViewModel.initChat` (`DetailScreens.kt:138`) when opening a chat from the `Experts` tab.
- **Request Body**: `{ "expertId": "expert_1" }`
- **Success Response (200/201)** (`ApiResponse<ConversationData>`, `ChatModels.kt:19-35`):
```json
{
  "success": true,
  "data": {
    "id": "conv_1",
    "status": "active",
    "expert_id": {
      "id": "expert_1",
      "name": "Dr. Siddharth Rao",
      "status": "online"
    }
  }
}
```
  **CRITICAL (`CONFIRMED-IN-CODE`)**: `ConversationData.expert` (`@SerializedName("expert_id")`) is typed as `ChatUserRef?` (an object), whereas RN `ChatWindowScreen.tsx:102` treated `response.data.expert_id` as a string ID. Returning `expert_id` as a populated object `{ "id": "...", "name": "...", "status": "..." }` works safely with Android Gson.

### 3.3 `GET /api/chats/conversations`
- **Called from**: `DashboardViewModel.loadChatLists`, `loadMoreConversations` (`DashboardScreens.kt:186, 257`).
- **Query Params**: `page` (Int, default `1`), `limit` (Int, default `10`).
- **Success Response (200)** (`ApiResponse<ConversationListResponse>`, `ChatModels.kt:37-41`):
```json
{
  "success": true,
  "data": {
    "conversations": [
      {
        "id": "conv_1",
        "status": "active",
        "expert_id": {
          "id": "expert_1",
          "name": "Dr. Siddharth Rao",
          "status": "online"
        },
        "lastMessage": {
          "message": "Just trying to balance work pressure and sleep.",
          "createdAt": "2026-11-13T09:02:00.000Z"
        },
        "updatedAt": "2026-11-13T09:02:00.000Z"
      }
    ],
    "currentPage": 1,
    "totalPages": 2
  }
}
```
  *(Note: `status` can be `"active"` or `"completed"`. Android displays `"Conversation has ended, Please create new conversation."` when `status == "completed"`.)*

### 3.4 `GET /api/chats/conversations/{id}/messages`
- **Called from**: `ChatWindowViewModel.initChat` (`DetailScreens.kt:147`).
- **Path Param**: `id` (Conversation ID).
- **Success Response (200)** (`ApiResponse<List<ChatMessage>>`, `ChatModels.kt:53-73`):
```json
{
  "success": true,
  "data": [
    {
      "_id": "msg_2",
      "convId": "conv_1",
      "sender_id": "usr_101",
      "sender_type": "user",
      "receiver_id": "expert_1",
      "message": "Just trying to balance work pressure and sleep.",
      "read_receipt": false,
      "timestamp": "2026-11-13T09:02:00.000Z",
      "createdAt": "2026-11-13T09:02:00.000Z"
    }
  ]
}
```
  *(Note: `ChatWindowScreen` uses `LazyColumn(reverseLayout = true)`, so messages are expected newest-first, matching `FakeHomiesApiService.getMessages` and RN `ChatWindowScreen`.)*
