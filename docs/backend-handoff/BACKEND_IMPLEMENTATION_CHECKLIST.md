# Backend Implementation & Acceptance Checklist

## 1. Recommended Implementation Order

1. **Core Infrastructure & Auth (`POST /auth/register`, `POST /auth/login`, `GET /auth/profile`, `PUT /auth/update-profile`)**
2. **Catalogs (`GET /helps`, `GET /interests`, `GET /hashtags`)**
3. **Face Verification (`POST /verification/image`, `PATCH /auth/verification`)**
4. **Media Upload (`POST /upload/multiple`)**
5. **Posts, Likes & Comments (`GET/POST /posts`, `GET /posts/{id}`, `POST /posts/{id}/toggle-like`, `GET/POST /comments`, `POST /comments/{id}/toggle-like`)**
6. **Experts, Conversations & Messages REST (`GET /users/experts`, `GET/POST /chats/conversations`, `GET /chats/conversations/{id}/messages`)**
7. **Socket.IO Real-Time Gateway (`join_chat`, `leave_room`, `send_message`, `receive_message`, `chat:update`, `status_change`)**

---

## 2. Executable Acceptance Criteria

### Authentication & Onboarding
- [ ] `POST /auth/register` with valid `RegisterRequest` returns HTTP 200/201, `success: true`, JWT `token`, unique `id`, non-empty `homieId`, `isImageVerified: false`, `helps: []`, `interests: []`.
- [ ] `POST /auth/register` with an already-registered `email` returns non-2xx (`409`) with `success: false` and `message`.
- [ ] `POST /auth/login` for an existing user returns HTTP 200 with `user` + `token`; for an unknown email returns 401/404 with `success: false`.
- [ ] `POST /verification/image` returns `faces_detected`, `confidence`, `gender`; `PATCH /auth/verification` persists `isImageVerified: true` so subsequent `POST /auth/login` and `GET /auth/profile` reflect `isImageVerified: true`.
- [ ] `PUT /auth/update-profile` with `{ id, helps }` updates `helps` without clearing `interests`, and `{ id, interests }` updates `interests` without clearing `helps`.
- [ ] `GET /auth/profile?userId=<id>` returns `data` as the `User` object directly (matching Android `ApiResponse<User>`).

### Feeds, Media & Comments
- [ ] `POST /upload/multiple` accepts 1–5 `files` multipart parts (JPEG/PNG/MP4) and returns durable HTTPS `url` + `mimetype` + `filename` accessible from a second device.
- [ ] `POST /posts` creates a `HELP` or `SOCIAL` post attributed to the JWT user; `GET /posts?page=1&limit=10&type=HELP` returns it with `totalPages`.
- [ ] `GET /posts/{id}` returns `data` as the `Post` object directly (matching Android `ApiResponse<Post>`).
- [ ] `POST /posts/{id}/toggle-like` toggles `isPatted` and increments/decrements `pats` idempotently per user.
- [ ] `POST /comments` creates top-level (`parentCommentId: null`) and nested (`parentCommentId: <id>`) comments, incrementing `Post.totalComments` and parent `Comment.repliesCount`.
- [ ] `GET /comments` returns `totalPages` (exact field name `totalPages`, not `pages`) and respects `postId` vs `commentId` filtering at `limit=5`.

### Chat & Socket.IO
- [ ] `GET /users/experts?page=1&limit=10` returns `{ list, pageMeta: { page, pages } }`.
- [ ] `POST /chats/conversations` with `{ expertId }` creates or returns an active conversation with `expert_id` as a `ChatUserRef` object (`{ id, name, status }`).
- [ ] `GET /chats/conversations?page=1&limit=10` returns `{ conversations, currentPage, totalPages }` including `lastMessage` and `status` (`"active"` or `"completed"`).
- [ ] `GET /chats/conversations/{id}/messages` returns messages newest-first (`_id`, `convId`, `sender_id`, `sender_type`, `message`, `timestamp`).
- [ ] Socket.IO accepts `auth.token`, handles `join_chat` (string `convId`), `send_message`, and `leave_room` (`{ conversationId }`).
- [ ] Sending a message via `send_message` persists it to DB, emits `receive_message` to the room, emits `chat:update` to participants, and survives app restart / `ChatList` reload.
- [ ] Connecting/disconnecting sockets emits `status_change` (`{ userId, status: "online" | "offline" }`).
- [ ] Unauthorized requests (missing/invalid JWT) to protected endpoints return `401` with `success: false`.
