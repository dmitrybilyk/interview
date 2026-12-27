# At-least-once vs at-most-once

The question is: if something crashes, do I prefer a **duplicate** or a **lost** message?

For a consumer, it depends on **when it acknowledges** the message (ack in RabbitMQ, offset commit in Kafka, delete in SQS).

```
At-least-once:  read -> process -> ack
                               ^ crash here: no ack, the message comes again      -> DUPLICATE

At-most-once:   read -> ack -> process
                           ^ crash here: already acked, never processed           -> LOST
```

| | At-least-once | At-most-once |
|---|---|---|
| Ack | after processing | before processing |
| On a crash | message is processed again | message is lost |
| Producer | waits for the broker, retries | sends once, no retries |
| Consumer | must be **idempotent** | can be simple |
| You get | no lost messages | no duplicates, lower latency |
| You pay | handling duplicates | some data can disappear |
| Good for | payments, orders, emails | metrics, live location, "user is typing" |

### How to set it up

| | At-least-once | At-most-once |
|---|---|---|
| Kafka producer | `acks=all` + retries | `acks=0`, `retries=0` |
| Kafka consumer | process, then commit the offset | commit the offset, then process |
| RabbitMQ consumer | manual ack after processing | `autoAck=true` |
| SQS | delete after processing | delete before processing |
| Redis | Streams with `XACK` after processing | Pub/Sub |

The guarantee must hold on **every step**: a careful consumer can't help if the producer already lost the message.

### Example: "charge $10"
- **At-least-once:** the service charges the card and crashes before the ack. The message comes again, and without idempotency the user pays $20.
- **At-most-once:** the service acks and crashes before the charge. The user pays nothing, and nobody notices.

Fix: at-least-once + a unique `paymentId`. If this id was already processed, skip the message.

### What about exactly-once?
- Exactly-once **delivery** over an unreliable network is not possible in general: if the ack is lost, the sender can't know whether the message arrived.
- What you can get is an exactly-once **effect** = at-least-once + idempotent consumer.
- Kafka transactions give exactly-once processing only for Kafka -> Kafka. A DB write or an email is outside of it.

### What to remember
- **Default choice: at-least-once + idempotent consumer.** A duplicate can be ignored, a lost message is hard to get back.
- Choose at-most-once only when losing a message is fine, e.g. a new value comes in a second anyway.
- At-least-once needs a retry limit and a **dead letter queue**, or a broken message is retried forever.

More: `_7_reliability/idempotency`, `_13_event_driven/message_brokers/kafka/examples/_3_AtLeastOnceConsumer.java`
