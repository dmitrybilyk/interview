# Async processing with a queue

Do only what the user must wait for, and put the rest in a queue.

```
Sync:   order -> payment -> email -> analytics -> answer            (slow, any failure breaks it)
Async:  order -> payment -> answer
                    +-> queue -> email, analytics                   (later, at their own speed)
```

**Why:**
- the user gets an answer faster
- a traffic peak waits in the queue instead of breaking the service
- if the email service is down, messages wait for it

**Trade-off:** the result is not ready at once, and it's harder to debug.

### What to remember
- Messages can come **twice** (at-least-once delivery), so consumers must be idempotent: `_7_reliability/idempotency`
- A message that always fails goes to a **dead letter queue**, so it doesn't block the others
- **Don't use it** when the user needs the result right now, e.g. a login

| | Kafka | RabbitMQ |
|---|---|---|
| Idea | a log: messages stay and can be read again | a queue: a message is removed after processing |
| Good for | event streams, many consumers | background tasks, flexible routing |

Example: `QueueBetweenServicesDemo`
More: `_13_event_driven/message_brokers`, outbox pattern in `_13_event_driven/_04_reliability.md`
