# Data Dictionary & Persistence Requirements

## 1. Data Persistence & Ownership Matrix

| Entity | Scope / Ownership | Created By | Retrieved By | Updated By | Persists Across Sessions? | Evidence |
|---|---|---|---|---|---|---|
| **User** | User-specific | `POST /auth/register` | `POST /auth/login`, `GET /auth/profile` | `PUT /auth/update-profile`, `PATCH /auth/verification` | Yes | `UserModels.kt:16-36` |
| **HelpCatalog** | Shared (read-only to app) | Admin / Seed | `GET /helps` | Admin / Seed | Yes | `UserModels.kt:83-90` |
| **InterestCatalog** | Shared (read-only to app) | Admin / Seed | `GET /interests` | Admin / Seed | Yes | `UserModels.kt:92-99` |
| **HashtagCatalog** | Shared | Admin / Seed / Post creation (`PROPOSED`) | `GET /hashtags` | Admin / Seed | Yes | `PostModels.kt:43-45` |
| **Post** | Shared feed, owned by `userId` | `POST /posts` | `GET /posts`, `GET /posts/{id}` | `POST /posts/{id}/toggle-like`, `POST /comments` (`totalComments`) | Yes | `PostModels.kt:19-34` |
| **PostLike (Pat)** | User ↔ Post join | `POST /posts/{id}/toggle-like` | Computed as `isPatted` + `pats` on `Post` | `POST /posts/{id}/toggle-like` | Yes | `PostModels.kt:29-30` |
| **Comment** | Shared on Post, owned by `userId` | `POST /comments` | `GET /comments` | `POST /comments/{id}/toggle-like`, `POST /comments` (`repliesCount`) | Yes | `PostModels.kt:66-78` |
| **CommentLike (Pat)** | User ↔ Comment join | `POST /comments/{id}/toggle-like` | Computed as `isPatted` + `pats` on `Comment` | `POST /comments/{id}/toggle-like` | Yes | `PostModels.kt:74-75` |
| **MediaAsset** | Uploaded by User, attached to Post | `POST /upload/multiple` | `GET /posts`, `GET /posts/{id}` | Immutable once uploaded | Yes | `PostModels.kt:11-17, 54-60` |
| **Expert** | Shared directory (`role = expert`) | Admin / Seed (`PROPOSED`) | `GET /users/experts` | Socket presence (`status_change`) | Yes | `UserModels.kt:101-112` |
| **Conversation** | Participant-scoped (`user_id`, `expert_id`) | `POST /chats/conversations` | `GET /chats/conversations` | Socket `send_message` (`lastMessage`), status transition (`completed`) | Yes | `ChatModels.kt:19-35` |
| **ChatMessage** | Conversation-scoped | Socket `send_message` | `GET /chats/conversations/{id}/messages` | Read receipts (`UNRESOLVED`) | Yes | `ChatModels.kt:53-73` |
| **Session / Token** | User-specific | `POST /auth/login`, `POST /auth/register` | Validated by `AuthInterceptor` & Socket handshake | Client `clearSession()` on logout | Yes (until expiry/logout) | `TokenManager.kt:28-50` |
| **VerificationSelfie** | Transient (`PROPOSED`) | `POST /verification/image` | Not retrieved by app | Processed & discarded (`PROPOSED`) | **No** (recommended transient) | `AuthScreens.kt:240` |

---

## 2. Entity Field Specifications (`CONFIRMED-IN-CODE`)

### 2.1 `User` (`UserModels.kt:16-36`)
- `id` (`String`, alternate `_id`): Primary identifier.
- `name` (`String`): Display/username (e.g., `"arjun"`).
- `email` (`String`): Google account email, unique login key.
- `dob` (`String?`): ISO-8601 date string (currently sent as `"2008-03-11T06:35:00.000Z"` placeholder).
- `ageBracket` (`String?`): Selected in UI (`"18-24"` .. `"65+"`), not currently in `RegisterRequest`.
- `country`, `state`, `city` (`String?`): Location strings.
- `mobileNumber` (`String?`): 10-digit string.
- `profession` (`String?`): Free text.
- `workTiming` (`String?`): UTC ISO-8601 timestamp string.
- `typeOfWork` (`String?`): Free text (>= 10 chars).
- `helps` (`List<String>`): Selected help category names.
- `interests` (`List<String>`): Selected specialization/interest names.
- `isImageVerified` (`Boolean`): Default `false`, set `true` via `PATCH /auth/verification`.
- `isVoiceVerified` (`Boolean`): Default `false`.
- `isProfileVerified` (`Boolean`): Default `false`.
- `homieId` (`String?`): Generated unique community ID shown on `UserIdGeneratedScreen` (e.g., `"HOM-10142"`).

### 2.2 `Post` (`PostModels.kt:19-34`)
- `id` (`String`, alternate `_id`)
- `userId` (`String`): Author user ID.
- `authorName` (`String`, alternate `name`): Author display name.
- `type` (`PostType` enum: `HELP`, `SOCIAL`, `TRUE_EVENTS`)
- `content` (`String`): Post body text.
- `media` (`List<MediaAttachment>`): `{ type: "image"|"video", uri: String (alt "url"), id?: String }`.
- `hashtags` (`List<String>`): Tags without `#` prefix.
- `pats` (`Int`): Total like count.
- `isPatted` (`Boolean`): Whether the requesting user has liked this post.
- `totalComments` (`Int`): Total comment count.
- `createdAt` (`String`, alternate `postedTime`): ISO-8601 UTC timestamp.

### 2.3 `Comment` (`PostModels.kt:66-78`)
- `id` (`String`, alternate `_id`)
- `postId` (`String`)
- `userId` (`String`)
- `name` (`String`): Commenter display name.
- `content` (`String`)
- `parentCommentId` (`String?`): `null` for top-level comments; parent `Comment.id` for replies (1-level nesting in UI).
- `pats` (`Int`), `isPatted` (`Boolean`)
- `repliesCount` (`Int`)
- `postedTime` (`String`): ISO-8601 UTC timestamp.

### 2.4 `ConversationData` (`ChatModels.kt:19-35`)
- `id` (`String`, alternates `_id`, `convId`)
- `status` (`String?`): `"active"` or `"completed"`.
- `expert` (`ChatUserRef?`, JSON key `expert_id`): `{ id/_id, name, firstName, homiesId, status }`.
- `user` (`ChatUserRef?`, JSON key `user_id`): `{ id/_id, name, firstName, homiesId, status }`.
- `lastMessage` (`LastMessageRef?`): `{ message, createdAt }`.
- `updatedAt` (`String?`)

### 2.5 `ChatMessage` (`ChatModels.kt:53-73`)
- `id` (`String`, JSON key `_id`, alternate `id`)
- `conversationId` (`String`, JSON key `convId`, alternate `conversationId`)
- `senderId` (`String`, JSON key `sender_id`)
- `senderType` (`String`, JSON key `sender_type`): `"user"` or `"expert"`.
- `senderDetails` (`ChatUserRef?`, JSON key `sender_details`)
- `receiverId` (`String`, JSON key `receiver_id`)
- `receiverDetail` (`ChatUserRef?`, JSON key `receiver_detail`)
- `message` (`String`)
- `isRead` (`Boolean`, JSON key `read_receipt`)
- `timestamp` (`String`), `createdAt` (`String?`)

---

## 3. Proposed Logical Data Model (`PROPOSED`)

*Note: Client code does not prescribe a specific database engine. Alternates like `_id` and `expert_id` suggest the original backend used MongoDB, though PostgreSQL or MongoDB both satisfy all contracts.*

```mermaid
erDiagram
    USER ||--o{ POST : authors
    USER ||--o{ COMMENT : authors
    USER ||--o{ POST_LIKE : gives
    POST ||--o{ POST_LIKE : receives
    POST ||--o{ COMMENT : has
    COMMENT ||--o{ COMMENT : replies_to
    COMMENT ||--o{ COMMENT_LIKE : receives
    USER ||--o{ COMMENT_LIKE : gives
    USER ||--o{ CONVERSATION : participates_as_user
    EXPERT ||--o{ CONVERSATION : participates_as_expert
    CONVERSATION ||--o{ CHAT_MESSAGE : contains
```

---

## 4. Media Storage & Playback Requirements

- **Upload Mechanism (`CONFIRMED-IN-CODE`)**: `POST /api/upload/multiple` accepts multipart field `files` (max 5 items per post, enforced in `DetailScreens.kt:383-387` and `CreatePostScreen.tsx:151`).
- **Supported Types (`CONFIRMED-IN-CODE`)**: Images (`image/*`) and Videos (`video/*`, played via Media3 `ExoPlayer` in `FeedVideoPlayer.kt`).
- **Expected Response**: Durable HTTPS URL (`url` or `path`) + `mimetype` + `filename`.
- **Demo vs. Production (`DEMO-ONLY` vs `CONFIRMED-IN-CODE`)**:
  - `FakeHomiesApiService` uses `android.resource://com.homies.men/drawable/guys` and `guys_1` for offline feed rendering, and `PostDetailViewModel` caches picked media to `context.cacheDir` when `DemoModeConfig.isOfflineDemoEnabled == true`.
  - In production (`BuildConfig.DEBUG == false`), uploaded media **must** be stored in shared cloud/object storage (e.g., S3/GCS) and returned as publicly/authenticatedly readable HTTPS URLs so other devices can render images (Coil) and stream videos (Media3).
- **Unspecified (`UNRESOLVED`)**: Max file size limit per image/video, allowed video codecs/durations, and whether URLs are public CDN URLs or signed URLs.
