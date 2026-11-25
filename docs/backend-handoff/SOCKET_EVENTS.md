# Socket.IO Real-Time Event Contract

**Socket Endpoint** (`CONFIRMED-IN-CODE`, `SocketManager.kt:32`, `src/services/socketService.ts:4`):
- URL: `https://api.homies.support`
- Transport: `websocket` (`IO.Options.transports = arrayOf(WebSocket.NAME)`)
- Handshake Auth: `auth = { "token": "<jwt_token>" }`

---

## 1. Event Inventory

| Event Name | Direction | Trigger | Payload Structure | Receiver Behavior | Evidence |
|---|---|---|---|---|---|
| `join_chat` | Android → Server | User opens `ChatWindowScreen` (after `convId` is resolved) | Raw string: `"<conversationId>"` | Server joins socket to room for `conversationId` | `SocketManager.kt:45`, `ChatWindowScreen.tsx:143` |
| `leave_room` | Android → Server | User closes `ChatWindowScreen` (`onDispose`) | JSON: `{ "conversationId": "<id>" }` | Server removes socket from room | `SocketManager.kt:50-51`, `ChatWindowScreen.tsx:192` |
| `send_message` | Android → Server | User taps Send in `ChatWindowScreen` | JSON (`convId`, `message`, `receiver_id`, `sender_id`, `sender_details`, `receiver_detail`) | Persist `ChatMessage`, update `Conversation.lastMessage`, emit `receive_message` / `message:new` to room and `chat:update` to participants | `SocketManager.kt:112`, `DetailScreens.kt:177-191`, `ChatWindowScreen.tsx:209` |
| `receive_message` | Server → Android | New message in joined conversation | `ChatMessage` JSON object (`_id`, `convId`, `sender_id`, `sender_type`, `message`, `timestamp`, ...) | Appends to `ChatWindowViewModel.messages` if `convId == activeConversationId` and not duplicate | `SocketManager.kt:120-122`, `ChatWindowScreen.tsx:150-158` |
| `message:new` | Server → Android | Alternate new message event | `ChatMessage`-compatible JSON (`convId`, `sender_id`, `sender_type`, `message`, `timestamp`, ...) | Appends to `ChatWindowViewModel.messages` if `convId == activeConversationId` and not duplicate | `SocketManager.kt:123-125`, `ChatWindowScreen.tsx:161-185` |
| `chat:update` | Server → Android | Any message sent in a user's conversation | `{ "convId": "...", "lastMessage": { "message": "...", "createdAt": "..." } }` | Updates `lastMessage` for matching conversation in `DashboardViewModel.conversations` and moves it to top | `SocketManager.kt:137-139`, `DashboardScreens.kt:199-212`, `ChatScreen.tsx:159-176` |
| `status_change` | Server → Android | Expert or user connects/disconnects | `{ "userId": "...", "status": "online" \| "offline" }` | Updates `status` in `experts` and `conversations`, re-sorts online-first | `SocketManager.kt:140-142`, `DashboardScreens.kt:214-228`, `ChatScreen.tsx:178-200` |

**CRITICAL (`CONFIRMED-IN-CODE`)**:
1. Notice the asymmetric room payload: `join_chat` emits a **plain String** (`"conv_1"`), whereas `leave_room` emits a **JSON object** (`{ "conversationId": "conv_1" }`). Both Android and RN do this identically.
2. Notice the mixed naming conventions: `join_chat`, `leave_room`, `send_message`, `receive_message`, `status_change` use underscores, while `message:new` and `chat:update` use colons. The backend MUST support these exact names.

---

## 2. Exact `send_message` Payload (`CONFIRMED-IN-CODE`)

From `DetailScreens.kt:177-190` and `ChatWindowScreen.tsx:199-206`:
```json
{
  "convId": "conv_1",
  "message": "Hello, I need someone to talk to.",
  "receiver_id": "expert_1",
  "sender_id": "usr_101",
  "sender_details": {
    "id": "usr_101",
    "name": "arjun"
  },
  "receiver_detail": {
    "id": "expert_1",
    "name": "Dr. Siddharth Rao"
  }
}
```

---

## 3. Real-Time Sequence Flows

```mermaid
sequenceDiagram
    participant U as Android User
    participant API as REST API
    participant IO as Socket.IO Server
    participant E as Expert / Recipient

    U->>IO: connect(auth: { token })
    IO-->>E: status_change { userId, status: "online" }

    Note over U: Taps Expert (fromTab="Experts", convId="new")
    U->>API: POST /chats/conversations { expertId }
    API-->>U: { data: { id: "conv_1", status: "active", expert_id: {...} } }
    U->>API: GET /chats/conversations/conv_1/messages
    API-->>U: { data: [...] }
    U->>IO: emit("join_chat", "conv_1")

    Note over U: Sends message
    U->>IO: emit("send_message", { convId, message, ... })
    IO->>IO: Persist ChatMessage + update Conversation.lastMessage
    IO-->>U: emit("receive_message", ChatMessage)
    IO-->>E: emit("receive_message", ChatMessage)
    IO-->>U: emit("chat:update", { convId, lastMessage })
    IO-->>E: emit("chat:update", { convId, lastMessage })

    Note over U: Closes ChatWindow
    U->>IO: emit("leave_room", { conversationId: "conv_1" })
```

---

## 4. Demo Simulation vs. Real Server Responsibilities

- **Demo Simulation (`DEMO-ONLY`, `SocketManager.kt:55-111`)**: When `DemoModeConfig.isOfflineDemoEnabled == true`, `SocketManager` does not open a network socket; `sendMessage` locally echoes the user message, records it in `FakeHomiesApiService`, and after `600ms` emits a synthetic expert reply + `chat:update` + `status_change` (`expert_2` → `"online"`).
- **Real Server (`Category A / C`)**: Must authenticate `auth.token` on connection, emit `status_change` on connect/disconnect, persist `send_message` to DB, broadcast `receive_message` (avoid emitting both `receive_message` and `message:new` for the same message unless deduplicated by `_id` + `timestamp`), and push `chat:update` to both participants' user rooms.
- **Unresolved Decisions**: Socket acknowledgement callbacks (`ack`), offline message queueing, and whether `send_message` is rejected if `Conversation.status == "completed"`.
