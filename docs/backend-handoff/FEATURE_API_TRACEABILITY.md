# Feature ↔ API Bidirectional Traceability Matrix

## 1. Screen → Backend Traceability

| Screen | User Action | Android Function | API / Socket Event | Request Data | Backend Operation | Expected Response | UI Result |
|---|---|---|---|---|---|---|---|
| `SplashScreen` | App launch | `SplashViewModel.resolveStartRoute` | `SocketManager.connect` (if cached token) | `auth: { token }` | Validate JWT on socket handshake | Socket connected | Routes via `evaluateAuthRoute(user)` or `Login` |
| `LoginScreen` | Tap Continue with Google | `AuthViewModel.loginWithGoogleEmail` | `POST /auth/login` | `{ email, platform }` | Find user by email, sign JWT | `ApiResponse<UserData>` | Saves session, connects socket, routes via `evaluateAuthRoute` |
| `RegisterScreen` | Tap Google Sign-Up | `AuthViewModel.cacheGoogleProfileAndProceed` | None (local cache) | `GoogleProfileCache` | — | — | Navigates to `BasicDetailsScreen` |
| `BasicDetailsScreen` | Submit 6-step form | `AuthViewModel.registerWithCachedProfile` | `POST /auth/register` | `RegisterRequest` | Create user, generate `homieId`, sign JWT | `ApiResponse<UserData>` | Saves session, connects socket, routes to `FaceVerification` |
| `FaceVerificationScreen` | Tap Verify Face | `AuthViewModel.verifyFaceBitmap` | `POST /verification/image` | `{ image: base64 }` | Detect face count, confidence, gender | `ApiResponse<VerificationResult>` | Checks `faces==1`, `conf>0.75`, `gender==male` |
| `FaceVerificationScreen` | Verification passes | `AuthViewModel.verifyFaceBitmap` | `PATCH /auth/verification` | `{ id, isImageVerified, isVoiceVerified }` | Persist `isImageVerified = true` | `ApiResponse<Unit>` | Updates cached `User`, navigates to `HelpSelection` |
| `HelpSelectionScreen` | Screen open | `AuthViewModel.loadHelps` | `GET /helps`, `GET /auth/profile` | `userId` query param | Fetch help catalog + user's saved `helps` | `HelpsResponse`, `User` | Renders chips, pre-selects saved helps |
| `HelpSelectionScreen` | Tap Continue | `AuthViewModel.saveHelps` | `PUT /auth/update-profile` | `{ id, helps }` | Update `User.helps` | `ApiResponse<User>` | Navigates to `InterestSelection` or pops back |
| `InterestSelectionScreen` | Screen open | `AuthViewModel.loadInterests` | `GET /interests`, `GET /auth/profile` | `userId` query param | Fetch interest catalog + user's `interests` | `InterestsResponse`, `User` | Renders chips, pre-selects saved interests |
| `InterestSelectionScreen` | Tap Continue | `AuthViewModel.saveInterests` | `PUT /auth/update-profile` | `{ id, interests }` | Update `User.interests` | `ApiResponse<User>` | Navigates to `UserIdGenerated` or pops back |
| `UserIdGeneratedScreen` | Screen open | `AuthViewModel.loadProfileForBadge` | `GET /auth/profile` | `userId` query param | Fetch latest `User` incl. `homieId` | `ApiResponse<User>` | Displays `homieId` badge |
| `HelpListScreen` / `SocialScreen` / `TrueEventsScreen` | Load / refresh / paginate | `DashboardViewModel.loadFeed`, `loadNextPage` | `GET /posts` | `page`, `limit=10`, `type` | Query paginated posts by `type` | `PostListResponse` | Renders/appends `PostCard` list |
| Feed / `PostDetailsScreen` | Tap Pat (heart) | `DashboardViewModel.togglePat` / `PostDetailViewModel.togglePostPat` | `POST /posts/{id}/toggle-like` | Path `id` | Toggle user like on post, update count | `ApiResponse<Unit>` | Optimistic/local `isPatted` & `pats` update |
| `CreatePostScreen` | Screen open | `PostDetailViewModel.loadHashtags` | `GET /hashtags` | None | Return available hashtags | `HashtagsResponse` | Renders selectable hashtag chips |
| `CreatePostScreen` | Pick images/videos | `PostDetailViewModel.uploadMediaUris` | `POST /upload/multiple` | Multipart `files` (<=5) | Store files, return URLs & mimetypes | `UploadMultipleResponse` | Adds `MediaAttachment` previews |
| `CreatePostScreen` | Tap Post | `PostDetailViewModel.createPost` | `POST /posts` | `CreatePostRequest` | Create post for JWT user | `ApiResponse<Post>` | Shows success toast, pops back |
| `PostDetailsScreen` | Open post / replies / scroll | `PostDetailViewModel.loadPostDetails`, `loadMoreComments` | `GET /posts/{id}`, `GET /comments` | `page`, `limit=5`, `postId` or `commentId` | Return post + paginated comments/replies | `Post`, `CommentListResponse` | Renders post + threaded comments |
| `PostDetailsScreen` | Submit comment / reply | `PostDetailViewModel.addComment` | `POST /comments` | `CreateCommentRequest` | Create comment, increment counts | `ApiResponse<Comment>` | Reloads comments & clears input |
| `PostDetailsScreen` | Tap comment Pat | `PostDetailViewModel.toggleCommentPat` | `POST /comments/{id}/toggle-like` | Path `id` | Toggle user like on comment | `ApiResponse<Unit>` | Updates comment `isPatted` & `pats` |
| `ChatListScreen` | Open Chat / paginate | `DashboardViewModel.loadChatLists`, `loadMoreExperts`, `loadMoreConversations` | `GET /users/experts`, `GET /chats/conversations` | `page`, `limit=10` | Return paginated experts & user's conversations | `ExpertListResponse`, `ConversationListResponse` | Renders online-sorted tabs |
| `ChatWindowScreen` | Open from Experts | `ChatWindowViewModel.initChat` | `POST /chats/conversations`, `GET /chats/conversations/{id}/messages`, `join_chat` | `{ expertId }`, `id`, `"convId"` | Find/create conversation, return messages, join room | `ConversationData`, `List<ChatMessage>` | Loads history & joins room |
| `ChatWindowScreen` | Open from Conversations | `ChatWindowViewModel.initChat` | `GET /chats/conversations/{id}/messages`, `join_chat` | `id`, `"convId"` | Return messages, join room | `List<ChatMessage>` | Loads history & joins room |
| `ChatWindowScreen` | Tap Send | `ChatWindowViewModel.sendMessage` | Socket `send_message` | Message JSON | Persist message, broadcast to room & list | `receive_message` / `chat:update` | Appends message bubble |
| `ChatWindowScreen` | Close chat | `ChatWindowViewModel.leaveChat` | Socket `leave_room` | `{ conversationId }` | Remove socket from room | — | Navigates back |
| `ProfileScreen` | Tap Logout | `DashboardViewModel.logout` | `SocketManager.disconnect` | — | Close socket (`status_change` offline) | — | Clears DataStore, navigates to `Login` |

---

## 2. Backend → Screen Traceability

| Backend Data / Event | Contract | Android Consumer | Screen / Component | State / UI Updated |
|---|---|---|---|---|
| `UserData` (`user`, `token`) | `POST /auth/login`, `POST /auth/register` | `AuthViewModel` → `TokenManager` | `LoginScreen`, `BasicDetailsScreen` | `auth_token`, `user_json`, `evaluateAuthRoute` |
| `VerificationResult` | `POST /verification/image` | `AuthViewModel.verifyFaceBitmap` | `FaceVerificationScreen` | Triggers `PATCH /auth/verification` or retry toast |
| `User` | `GET /auth/profile`, `PUT /auth/update-profile` | `AuthViewModel`, `DashboardViewModel` | `HelpSelection`, `InterestSelection`, `UserIdGenerated`, `ProfileScreen` | Pre-selections, `homieId`, profile summary |
| `PostListResponse` | `GET /posts` | `DashboardViewModel.posts` | `HelpList`, `Social`, `TrueEvents` (`PostCard`) | Feed items & `totalPages` |
| `CommentListResponse` | `GET /comments` | `PostDetailViewModel.comments` | `PostDetailsScreen` | Comment/reply cards & `commentTotalPages` |
| `UploadMultipleResponse` | `POST /upload/multiple` | `PostDetailViewModel.uploadedMedia` | `CreatePostScreen` | Attachment preview strip |
| `ExpertListResponse` | `GET /users/experts` | `DashboardViewModel.experts` | `ChatListScreen` (Experts tab) | Online-sorted expert rows |
| `ConversationListResponse` | `GET /chats/conversations` | `DashboardViewModel.conversations` | `ChatListScreen` (Conversations tab) | Online-sorted conversation rows & previews |
| `receive_message` / `message:new` | Socket.IO | `ChatWindowViewModel.messages` | `ChatWindowScreen` | Live message bubble insertion |
| `chat:update` | Socket.IO | `DashboardViewModel.conversations` | `ChatListScreen` | Updates `lastMessage` & moves row to top |
| `status_change` | Socket.IO | `DashboardViewModel.experts`, `conversations` | `ChatListScreen` | Updates green/gray dot & re-sorts online-first |

---

## 3. User-Input Persistence Trace

1. **Profile & Onboarding**: `BasicDetailsScreen` inputs + `HelpSelection` + `InterestSelection` → `RegisterRequest` / `UpdateProfileRequest` → `User` entity → `GET /auth/profile`, `POST /auth/login` → `ProfileScreen`, `UserIdGeneratedScreen`, `HelpSelection`, `InterestSelection`.
2. **Post & Media**: `CreatePostScreen` text + hashtags + Photo Picker media → `POST /upload/multiple` (`MediaAsset`) + `POST /posts` (`Post`) → `GET /posts`, `GET /posts/{id}` → `HelpList`/`Social`/`TrueEvents` & `PostDetailsScreen`.
3. **Comments & Replies**: `PostDetailsScreen` input → `CreateCommentRequest` → `Comment` entity (+ `Post.totalComments`, `Comment.repliesCount`) → `GET /comments` → `PostDetailsScreen`.
4. **Chat Messages**: `ChatWindowScreen` input → Socket `send_message` → `ChatMessage` + `Conversation.lastMessage` → `GET /chats/conversations/{id}/messages`, `GET /chats/conversations` → `ChatWindowScreen` & `ChatListScreen`.
