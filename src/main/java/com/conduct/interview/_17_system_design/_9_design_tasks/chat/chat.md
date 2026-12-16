# Design a chat

### 1. Requirements
- one-to-one messages in real time, history, "online" status
- a message must not get lost if the receiver is offline

### 2. Main question: how to deliver a message at once?
| Way | How | For a chat |
|---|---|---|
| Polling | ask "anything new?" every few seconds | many empty requests |
| SSE | the server sends, one direction only | not enough alone |
| **WebSocket** | an open connection, both directions | **best choice** |

### 3. Design
```
Anna -> Chat server 1 -> DB (save first!)
              +-> Redis: "where is Bob?" -> Chat server 2 -> Bob
                                         -> offline? push notification
```

1. Anna sends a message through her WebSocket.
2. The server **saves it**, then confirms to Anna (one tick).
3. Redis knows which server Bob is connected to, and the message goes there.
4. Bob is offline: send a push notification, and he loads the message from the DB later.

### 4. Data
```
messages: chat_id | message_id | sender_id | text | created_at
```
- Very many writes, always read by chat -> Cassandra, or SQL sharded by `chat_id`
- **Order:** sort by `message_id`, which grows within a chat. Clocks on different devices differ.

### 5. Details
- **Lost confirmation:** the client sends the message again with the same ID, and the server ignores the duplicate (idempotency).
- **Online status:** the client sends a heartbeat every ~10 s to a Redis key with a TTL. No heartbeat = offline.
- Chat servers are **stateful** (open connections), so if one dies, its clients reconnect to another.

More: `_13_event_driven/sse_and_polling/sse_and_polling.md`
