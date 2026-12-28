# System Design — Combined Reference

> System design = choosing parts (cache, DB, queue...) and **explaining the trade-off** of each choice.

```
Client -> CDN / API Gateway -> Load balancer -> Services -> Cache -> DB (primary + replicas)
                                                    |
                                                    +-> Queue -> Workers
```

| Section | Question it answers |
|---|---|
| Interview Plan | I'm asked to "design X": what do I do in the 45 minutes? |
| Scaling | How do I handle more users? |
| Caching | How do I make reads fast? |
| Database | What if one DB is not enough? |
| Consistency | Can users see old data? |
| Async | What can be done later, without making the user wait? |
| Reliability | What if something fails or is called twice? |
| Edge | What stands between the user and my services? |
| Design Tasks | How does it all work together? |

**Main rules**
- Start simple and add a part only when you can name the problem it solves.
- For every choice say what you **get** and what you **pay**.
- Any network call can fail, and any server can die.
- Short on time? Learn Caching, Database, Reliability and URL Shortener first.

---

## 1. Interview Plan

You get one open task, e.g. **"Design a URL shortener"**, and about 45 minutes. There is no single correct
answer: you lead the conversation, draw the system and explain your choices.

| Step | Time | What to do |
|---|---|---|
| 1. Requirements | 5 min | What must it do? How many users? What matters most? |
| 2. Estimates | 5 min | Requests per second, storage |
| 3. API and data | 5 min | 2-3 endpoints, main tables |
| 4. Simple design | 10 min | Draw: client -> load balancer -> service -> DB |
| 5. Go deeper | 15 min | Find the weak point and fix it: cache, replicas, queue, sharding |
| 6. Summary | 5 min | Trade-offs, what can fail, what to monitor |

**Common mistakes**
- Drawing Kafka and 10 microservices before asking a single question
- Naming a tool without a reason: "I'll use Redis" → "reads are 100x more than writes, so I'll cache them"
- Staying silent: the interviewer wants to hear how you think

### 1.1 Requirements

Ask what the system must do **before** you design anything. The answers give you the numbers for estimation.

| Ask about | Example for a URL shortener |
|---|---|
| What must it do? | Only shorten and redirect, or also count clicks? |
| How many users? | How many new links per day? How often is each one opened? |
| What matters most? | Must redirects be very fast? Is it OK to see data a few seconds old? |
| What can we skip? | Do we need user accounts? |

If the interviewer says "you decide", choose a number and say it out loud: "Let's assume 10 million links per day."

**Two types of requirements**
- **Functional** — what the system does: shorten a link, redirect
- **Non-functional** — how well it does it: speed, number of users, availability, fresh data

**Result: a short list**
- shorten a URL, redirect to the long one
- 10 million new links per day, 100 reads per write
- redirects are fast, links are never lost
- out of scope: accounts, click statistics

### 1.2 Estimation

Roughly calculate how much traffic and data the system will have. The numbers decide the design:
10 reads per second — one DB is enough, 10 000 — you need a cache.

Exact numbers don't matter, only the **size**: is it about 10, 1 000 or 100 000 per second?
Round boldly: 86 400 seconds becomes 100 000, 3.7 million becomes 4 million.

**Numbers to remember**
- 1 day = 86 400 s, round to **100 000 s**
- 1 million requests per day = about **10 per second**
- Peak = about 2-3x the average
- 1 million rows × 1 KB = **1 GB**

| Read from | Time |
|---|---|
| Memory | ~100 ns |
| SSD | ~100 µs |
| Redis in the same data center | ~1 ms or less |
| Another continent | ~100–150 ms |

**Example:** 10 million users, each reads 10 posts and writes 1 per day
- Reads: 100M / 100 000 s = **1000 per second**, peak ~3000
- Writes: 10M / 100 000 s = **100 per second**
- Storage: 10M × 1 KB = **10 GB per day**, ~4 TB per year

**Conclusion:** 10x more reads than writes → a cache and read replicas will help.
The conclusion is what matters: an estimate that doesn't change the design is useless.

---

## 2. Scaling

| | Vertical (scale up) | Horizontal (scale out) |
|---|---|---|
| How | a bigger server | more servers |
| Plus | simple, no code changes | need more power? add another server. One server dies? the others keep working |
| Minus | even the biggest server has a limit. It dies? everything stops | needs a load balancer and stateless services |

Horizontal scaling needs two things:
- **Stateless services** — any server can handle any request
- **Load balancing** — something shares the requests between the servers

Services are easy to scale this way. The **database** is the hard part (see Section 4).

**Interview answer:** "I start with one server, since it's simple. I add more servers in two cases:
one server can't handle the traffic, or the service must keep working when a server dies. Then I make
the service stateless and run several copies behind a load balancer."

### 2.1 Load Balancing

You run several copies of a service. A load balancer stands in front of them and decides which copy
gets each request. It also checks `/health` on every copy regularly and stops sending requests to a dead one.

```
Users -> Load balancer -> server A
                       -> server B
                       -> server C
```

**How it chooses a server**

| Algorithm | How it works | Use when |
|---|---|---|
| Round robin | in turn: A, B, C, A… | all requests take about the same time |
| Least connections | the server with the fewest active requests | some requests are much slower than others |
| IP hash | the same user always goes to the same server | the server keeps data that can't be moved out, e.g. WebSocket connections in a chat |

**Layer 4 vs Layer 7**

- **Layer 4** reads only the address on the envelope (IP and port). It can only choose a server. Fast.
- **Layer 7** opens the envelope and reads the HTTP request (URL, headers, cookies). It can choose the right **service** by the URL. A bit slower.

```
Layer 7:  /orders/1  -> Orders service
          /users/5   -> Users service
Layer 4:  everything on port 443 -> any server, without looking inside
```

| | Layer 4 | Layer 7 |
|---|---|---|
| Reads | IP and port | URL, headers, cookies |
| Can route by URL | no | yes |
| Examples | AWS NLB | AWS ALB, Nginx |

**Usual choice:** layer 7 for web apps. Layer 4 for maximum speed, or for non-HTTP traffic.

The load balancer itself can fail, so in production there are at least two. Cloud load balancers handle this for you.

### 2.2 Stateless Services

A stateless service keeps **no user data in its own memory** between requests. Sessions, carts and
files live outside: in Redis, a DB or S3.

**Why:** any server can handle any request, so you can add, restart or lose servers safely.

```
Stateful:   user -> A (session here)    next request -> B -> "who are you?"
Stateless:  user -> A or B -> Redis (session here)
```

**Trade-off:** one more network call to get the state, and the shared store must be reliable too.

**Alternative for login:** a JWT. The user data is inside the token, so no session store is needed,
but a token is hard to cancel before it expires.

---

## 3. Caching

Keep often-used data in fast memory, so you don't ask the DB every time.

```
App -> Cache (hit: fast) -> DB (only on a miss)
```

**Good for:** data that is read often and changes rarely: products, profiles, settings.
**Bad for:** data that must always be fresh, such as an account balance before a payment.

**Trade-off:** faster reads and less DB load, but the data **can be old**. Always say how it gets updated.

**Interview answer:** "I use cache-aside with Redis, delete the key on update and set a TTL as a safety net."

### 3.1 Caching Strategies

| Strategy | How it works | Plus | Minus |
|---|---|---|---|
| **Cache-aside** | the app checks the cache, on a miss reads the DB and fills the cache | simple, only used data is cached | the first read is slow |
| **Read-through** | the app talks only to the cache; on a miss the cache loads the value via a loader | simpler app code | the cache must support a loader |
| **Write-through** | write to the DB and the cache together | the cache is up to date | slower writes |
| **Write-behind** | write to the cache, save to the DB later | very fast writes | data is lost if the cache dies |

**Cache-aside** (the app does every step itself):
```java
User get(long id) {
    User u = redis.get("user:" + id);
    if (u == null) {
        u = userRepo.findById(id);
        redis.set("user:" + id, u, ttl);
    }
    return u;
}
```

**Read-through** (Caffeine — give the cache a loader once, then just ask):
```java
LoadingCache<Long, User> users = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(10))
        .build(id -> userRepo.findById(id));

User get(long id) { return users.get(id); }
```

**Spring `@Cacheable`** — works on top of ConcurrentMap, Caffeine or Redis:
```java
@Cacheable("users")
public User getUser(long id) { return userRepo.findById(id); }

@CacheEvict(value = "users", key = "#id")
public void updateUser(long id, User u) { userRepo.save(u); }
```

**Default choice: cache-aside.** On update, write to the DB and **delete** the key.
Why not update it? Two parallel updates could leave the older value in the cache.

### 3.2 Cache Eviction

Memory is limited and data gets old, so something has to be removed.

| Policy | Removes | Solves |
|---|---|---|
| **LRU** (Least Recently Used) | what was not used for the longest time | no space (the most common choice) |
| **LFU** (Least Frequently Used) | what is used least often | no space, when the popular items rarely change |
| **TTL** (Time To Live) | what is older than N seconds | old data |

**LRU** — looks at *when* an item was last used:
```
Cache for 3 items: [A, B, C]    order of use: A (oldest) ... C (newest)
read A      -> [B, C, A]        A is now the newest
add D       -> [C, A, D]        no space: B was used longest ago, so B goes
```

**LFU** — looks at *how many times* an item was used:
```
Reads so far: A = 50, B = 2, C = 30
add D       -> no space: B was read only 2 times, so B goes
```

**TTL** — each item gets an expiry time:
```
put price = 100, TTL 60 s
after 30 s  -> 100
after 61 s  -> gone, load the fresh price from the DB
```

**How to choose:** LRU is the default. TTL almost always used **together** with LRU/LFU:
one limits the size, TTL limits the age.

**How to choose a TTL?** Ask how old the data may be: prices — seconds, a list of countries — a day.

### 3.3 Common Cache Problems

- **Stale data** — the DB changed, the cache didn't. Fix: delete the value on update, and set a TTL.

- **Stampede** (thundering herd) — many requests miss the cache at the same moment and all rush to the DB:
  - *One popular key expires* → 1000 requests miss at once. Fix: single-flight lock (Caffeine, `@Cacheable(sync=true)`), or refresh before expiry.
  - *Many keys expire at the same second* → after a deploy 100k keys expire at exactly 11:00. Fix: **random TTL (jitter)**: `ttl = 60 min + random(0..5 min)`. Keys expire one by one, the DB gets a trickle instead of a wave.

- **Hot key** — one key gets most of the traffic (viral post, celebrity profile, flash-sale product).
  Redis Cluster stores each key on **one** node, so that node is overloaded while others are idle. Adding nodes doesn't help.
  - Fix: **two-level cache**: `L1 local (Caffeine, inside each service instance) -> L2 Redis -> DB`.
    With 20 instances, the hot key is read from Redis ~20 times per TTL instead of 100k times a second.
  - Catch: each instance has its own copy, so they can briefly disagree after an update.
    Keep local TTL short (a few seconds) or broadcast "evict key X" via Redis Pub/Sub.

---

## 4. Database

Scale step by step, from simple to complex:

1. **Indexes and better queries** — often enough
2. **Connection pool** — reuse connections instead of opening a new one per request
3. **Cache** — fewer reads reach the DB
4. **Read replicas** — for many reads
5. **Sharding** — for many writes or too much data

| | Replication | Sharding |
|---|---|---|
| What | full copies of the same data | each DB has its own part of the data |
| Helps with | reads, and a server failure | writes and data size |
| Problem | a copy can be a bit behind | joins and transactions across shards are hard |

**Interview answer:** "Sharding is my last step, because it makes everything harder. First indexes, a cache and replicas."

### 4.1 Replication

All writes go to one **primary**, which copies them to **replicas**. Reads can go to the replicas.

```
writes -> Primary --copy--> Replica 1 <- reads
                  --copy--> Replica 2 <- reads
```

**Why:** more reads per second, and if the primary dies, a replica can take its place (failover).

| Copying | Plus | Minus |
|---|---|---|
| Async (common) | fast writes | a replica can be behind, the last writes can be lost |
| Sync | no lost data | slower writes, they wait for the replica |

**Replication lag** — a user changes their name, refreshes the page and sees the old one, because the replica is behind.
Fix: for a short time after a write, read that user's own data from the primary (read-your-writes).

Replicas **don't help with writes**: every replica must apply all of them too.

### 4.2 Sharding

Split the data between several DBs. Each one (a shard) holds only its own part of the rows.

```
user 1, 4, 7 -> shard 1      user 2, 5, 8 -> shard 2      user 3, 6, 9 -> shard 0
```

**How to choose the shard**

| Way | Plus | Minus |
|---|---|---|
| Range (A-M, N-Z) | easy range queries | one shard can get most of the load |
| `hash(key) % N` | even load | a new shard moves most of the data |
| Consistent hashing | a new shard moves only its own part | more complex |

Adding a 4th shard to 3: `% N` moves **75%** of users, consistent hashing about **25%**.

**Shard key** — the most important decision. A good key spreads the load evenly and is in most queries,
e.g. `user_id`: all the data of one user is in one place. A bad key is `country`: one huge shard and many tiny ones.

**What you pay**
- Joins and transactions between shards are hard
- A query without the shard key must ask all shards
- Auto-increment IDs are not unique across shards — use UUIDs or an ID generator

### 4.3 SQL vs NoSQL

| | SQL (PostgreSQL, MySQL) | NoSQL (MongoDB, Cassandra, DynamoDB) |
|---|---|---|
| Schema | fixed tables | flexible |
| Joins | yes | usually no, related data is stored together |
| Transactions | strong, across tables | often limited |
| Scaling writes | harder, manual sharding | often built in |
| Good for | orders, payments, related data | huge volume, simple queries by key |

**Which one?**

| Need | Choice |
|---|---|
| Orders, payments, bookings | SQL |
| Cache, sessions, counters | Redis (key-value) |
| Documents with different fields | MongoDB (document) |
| Huge number of writes: messages, events | Cassandra (wide-column) |
| Text search | Elasticsearch, next to the main DB |

**Document DB (MongoDB)** — each record is a JSON document, related data stored inside it, no join needed:
```json
{ "_id": 1, "customer": "Anna", "status": "paid",
  "items": [ {"product": "book", "qty": 2}, {"product": "pen", "qty": 1} ] }
```

**Wide-column DB (Cassandra)** — think `Map<partitionKey, SortedMap<clusteringKey, row>>`:
```
partition key = chat_id       clustering key = time (sorted)
chat 42  ->  10:01 "hi"  |  10:02 "how are you"  |  10:05 "ok"  | ...
```
One partition holds millions of rows sorted by time — "last 50 messages of chat 42" = one node, one sorted slice.
Cost: you can only query efficiently by the key; different queries need a separate table (duplication on purpose).

**Why NoSQL handles many writes better**
1. Many servers take writes (sharding is built in) — multiple primaries in total
2. Cheap writes on disk (Cassandra LSM tree) — append to a log, flush to disk later in big sequential chunks
3. Fewer guarantees = less work per write (no joins, no foreign keys, often eventual consistency)

**Interview answer:** "I start with PostgreSQL. I choose NoSQL when I have a concrete reason: very many writes, or simple access by key at a huge scale."

---

## 5. Consistency and CAP

When data is stored on several servers: does everyone see the latest value?

### CAP

Sometimes servers lose connection to each other (a **network partition**). You can't prevent it, so you choose what happens meanwhile:

```
[ node A ]  --X--  [ node B ]     both are alive and get requests, but can't sync
```

| Choice | During a partition | Use for | Examples |
|---|---|---|---|
| **CP** — consistency | returns an error rather than old data | payments, bookings | etcd, ZooKeeper |
| **AP** — availability | always answers, maybe with old data | likes, news feed | Cassandra, DynamoDB (default) |

```
Two ATMs lose connection to each other:
CP: "Sorry, try later"           - no mistakes, but no service
AP: gives the money on both      - works, but the balance can go below zero
```

**PACELC** adds: even **without** a partition you choose between lower latency and consistency.

### Consistency models (strong to weak)

| Model | Meaning |
|---|---|
| **Strong** | everyone sees the latest write at once |
| **Causal** | an answer is never shown before the question |
| **Read-your-writes** | you see your own changes at once, others maybe later |
| **Monotonic reads** | after you saw a new value, you don't see an older one |
| **Eventual** | copies may differ now, but will become the same |

**Interview answer:** "It depends on the data, not on the whole system. In a shop, payments are strongly consistent, while the number of likes can be a few seconds old."

---

## 6. Async Processing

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

**Don't use it** when the user needs the result right now, e.g. a login.

| | Kafka | RabbitMQ |
|---|---|---|
| Idea | a log: messages stay and can be read again | a queue: a message is removed after processing |
| Good for | event streams, many consumers | background tasks, flexible routing |

### 6.1 At-least-once vs At-most-once

The question is: if something crashes, do I prefer a **duplicate** or a **lost** message?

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
| Consumer must be | **idempotent** | simple |
| Good for | payments, orders, emails | metrics, live location, "user is typing" |

**How to configure**

| | At-least-once | At-most-once |
|---|---|---|
| Kafka producer | `acks=all` + retries | `acks=0`, `retries=0` |
| Kafka consumer | process, then commit the offset | commit the offset, then process |
| RabbitMQ | manual ack after processing | `autoAck=true` |
| SQS | delete after processing | delete before processing |
| Redis | Streams with `XACK` after processing | Pub/Sub |

**Example: "charge $10"**
- At-least-once: crashes before ack → message comes again → user pays $20 without idempotency.
- At-most-once: acks then crashes → user pays nothing, nobody notices.
- Fix: at-least-once + a unique `paymentId`. If this id was already processed, skip the message.

**Exactly-once?** Exactly-once delivery over an unreliable network is not possible in general.
What you can get: at-least-once + idempotent consumer = exactly-once **effect**.

**Default choice: at-least-once + idempotent consumer.** A duplicate can be ignored, a lost message is hard to get back.

---

## 7. Reliability

In a distributed system something is always failing. The goal: **a small failure must not become a big one**.

| Problem | Solution |
|---|---|
| Too many requests | rate limiting |
| The same request comes twice | idempotency |
| A short network problem | retry |
| A service is down for a long time | circuit breaker |
| A service answers too slowly | timeout — **every** network call needs one |
| One slow service takes all the threads | bulkhead: a separate thread pool per service |
| A server dies | several copies in different availability zones |

**Availability in numbers**

| | Downtime per year |
|---|---|
| 99% | ~3.7 days |
| 99.9% | ~9 hours |
| 99.99% | ~53 minutes |

**Single point of failure** — a part without which everything stops. Find it in your design before the interviewer does.

### 7.1 Idempotency

An operation is idempotent if doing it **twice gives the same result as doing it once**.

```
Client -> pay 30 -> Server: OK, charged
       <- X  answer is lost
Client -> pay 30 (retry) -> Server: charges again?!
```

**Solution: an idempotency key.** The client creates a unique ID for each payment and sends the same one on
every retry. The server saves the key with the result, and for a known key returns the saved result.

| HTTP method | Idempotent? |
|---|---|
| GET, PUT, DELETE | yes |
| POST | no — needs an idempotency key |

**In a real system:** the key is stored in a **separate table** with a unique constraint, in the **same transaction** as the payment.

```sql
CREATE TABLE idempotency_keys (
  key            VARCHAR   PRIMARY KEY,
  request_hash   VARCHAR,          -- same key + different payload = 422
  response_status INT,
  response_body   JSONB,
  created_at     TIMESTAMP,
  expires_at     TIMESTAMP         -- keys typically expire after 24h
);
```

Transaction flow:
```
BEGIN;
  INSERT INTO idempotency_keys (key, request_hash)
    ON CONFLICT (key) → return stored response_body;
  INSERT INTO payments (...);
  UPDATE idempotency_keys SET response_status = 200, response_body = ? WHERE key = ?;
COMMIT;
```

If the payment insert fails, the key insert rolls back — the client can safely retry.

**When you need it:** whenever there are retries or a queue, because both can repeat a request.

### 7.2 Rate Limiting

Limits how many requests a client can send, e.g. 100 per minute. Extra requests get **429 Too Many Requests**.

**Why:** protection from attacks, bugs in clients, and one client using up everything.

| Algorithm | How it works | Note |
|---|---|---|
| **Fixed window** | a counter per minute | simple, but allows up to 2x the limit at the border of two windows |
| **Sliding window** | counts the last 60 seconds | accurate, needs more memory |
| **Token bucket** | a request takes a token, tokens come back at a constant speed | allows short bursts, **the most common** |
| **Leaky bucket** | a queue processed at a constant speed | no bursts at all |

**Where?** Usually in the API gateway. With several servers the counters must be **shared** (e.g. in Redis),
otherwise each server has its own limit.

### 7.3 Retry and Circuit Breaker

**Retry** — for short problems: try again, usually it works.
**Circuit breaker** — for long problems: stop calling a broken service for a while.

**Retry rules**
- Wait longer each time (**exponential backoff**: 200, 400, 800 ms) and add a random part (**jitter**)
- Limit the number of attempts
- Retry only temporary errors (timeout, 503), not 400 or 404
- Retry only **idempotent** operations

**Circuit breaker states**
```
CLOSED --many failures--> OPEN --pause is over--> HALF_OPEN --test call OK--> CLOSED
                            ^-----------test call failed---------+
```

- **CLOSED** — everything works, calls go through
- **OPEN** — fail at once or return a fallback, so the broken service can recover
- **HALF_OPEN** — one test call decides

**Why both?** Retries alone make an overloaded service even more overloaded. The circuit breaker stops that.

In Java: Resilience4j.

---

## 8. Edge: API Gateway and CDN

```
User -> CDN (images, JS)
     -> API Gateway -> Users service
                    -> Orders service
```

### API Gateway

One entry point for all services. Handles what every service needs: authentication, rate limiting, routing, HTTPS, logging.

- **Plus:** services contain only business logic, and clients know one address
- **Minus:** one more network step, and it must not be a single point of failure
- Examples: Spring Cloud Gateway, Kong, AWS API Gateway

| | Load balancer | API gateway |
|---|---|---|
| Question | which **copy** of a service? | which **service**, and is the client allowed? |

### CDN

Servers around the world that keep copies of your files. A user in Tokyo gets an image from Tokyo, not from Frankfurt.

- **Good for:** images, video, JS, CSS — everything that is the same for all users
- **Updating files:** put a version in the name (`app.v2.js`), so the old copy is simply not used
- Examples: Cloudflare, CloudFront

---

## 9. Design Tasks

| Task | Main idea to show |
|---|---|
| URL Shortener | unique short codes, many reads → cache. **Start here** |
| Ticket Booking | two users, one seat → consistency and locking |
| News Feed | prepare the feed on write or on read? |
| Chat | real-time messages → WebSocket |

How to practice: read only the **Requirements** part, draw your own design for 20 minutes, then compare.

---

### 9.1 URL Shortener

**Requirements**
- long URL → short URL, and the short URL redirects to the long one
- 10 million new links per day, 100 reads per write
- redirects must be fast, links must not get lost

**Estimates**
- Writes: 10M / 100 000 s = **100 per second**
- Reads: **10 000 per second** → need a cache
- Storage: 10M × 500 bytes = 5 GB per day, ~2 TB per year

**API and data**
```
POST /urls  {longUrl}  -> {shortUrl}
GET  /{code}           -> 302 redirect

urls: code (PK) | long_url | created_at
```

**Design**
```
Client -> Load balancer -> Service -> Redis -> DB
                              +-> ID generator
```

**How to create a short code?**

| Way | Plus | Minus |
|---|---|---|
| Hash of the URL, first 7 chars | no shared counter | collisions, must be checked |
| **Unique number in base 62** | no collisions | needs an ID generator, codes are easy to guess |

7 characters in base 62 = 62⁷ = **3.5 trillion** codes. Several servers: each takes its own range of IDs (1–1000, 1001–2000).

**Trade-offs**
- **301 or 302?** 301 is cached by the browser: less load, but you can't count clicks. 302: every click goes through you.
- **Cache:** links almost never change, so cache-aside + LRU fits very well.
- **DB:** only access by key, so both PostgreSQL and a key-value DB are fine. Shard by `code` if needed.

---

### 9.2 Ticket Booking

**Requirements**
- see free seats, choose one, pay
- **one seat is never sold twice**
- a popular concert: 100 000 people at the same moment

**Main idea**

Different data needs different consistency:
- list of seats — may be a few seconds old → cache
- booking — strong consistency → one SQL DB, transactions

**API and data**
```
GET  /events/{id}/seats
POST /bookings           {seatId}       -> seat is held for 10 minutes
POST /bookings/{id}/pay  (idempotency key)

seats: id | event_id | status (FREE, HELD, SOLD) | user_id | held_until
```

**Two users, one seat**

| Way | How | When |
|---|---|---|
| Atomic update | `UPDATE ... WHERE id = ? AND status = 'FREE'`, 0 rows changed = too late | simple, good default |
| Pessimistic lock | `SELECT ... FOR UPDATE` | many conflicts, several steps in one transaction |
| Optimistic lock | a `version` column | few conflicts |

**Payment takes time** — don't keep a DB transaction open while the user pays.
**Hold** the seat for 10 minutes instead. If there is no payment, the seat becomes free again.

**100 000 people at once** — a **virtual waiting room**: put users in a queue and let them in by groups, so the DB gets only the load it can handle.

---

### 9.3 News Feed

**Requirements**
- a user posts, followers see the post in their feed
- 10 million users per day, many more reads than writes
- the feed opens fast, a post may appear a few seconds later (eventual consistency is OK)

**API and data**
```
POST /posts               {text}
GET  /feed?cursor=...     -> next 20 posts

posts:   id | user_id | text | created_at
follows: follower_id | followee_id
feed:    user_id -> list of post IDs (in Redis)
```

**When to build the feed?**

| | On write (push) | On read (pull) |
|---|---|---|
| How | a new post is added to the feed of every follower | on opening, collect posts of everyone the user follows |
| Reading | very fast | slow |
| Writing | slow if there are many followers | fast |
| Problem | a star with 50M followers = 50M writes | heavy work on every open |

**Answer: both.** Push for regular users, pull for stars. When the feed is opened, the two are merged.

**Design**
```
Post -> Posts service -> DB
              +-> queue -> Feed workers -> Redis (feeds of followers)

Open feed -> Feed service -> Redis + posts of the stars
```

**Details**
- Feeds hold only post **IDs**, and only the latest few hundred. The posts come from a cache.
- Images and video: S3 + CDN.
- **Cursor, not offset:** "20 posts older than post 123". With an offset, new posts shift the page and you see duplicates.

---

### 9.4 Chat

**Requirements**
- one-to-one messages in real time, history, "online" status
- a message must not get lost if the receiver is offline

**How to deliver a message at once?**

| Way | How | For a chat |
|---|---|---|
| Polling | ask "anything new?" every few seconds | many empty requests |
| SSE | the server sends, one direction only | not enough alone |
| **WebSocket** | an open connection, both directions | **best choice** |

**Design**
```
Anna -> Chat server 1 -> DB (save first!)
              +-> Redis: "where is Bob?" -> Chat server 2 -> Bob
                                         -> offline? push notification
```

1. Anna sends a message through her WebSocket.
2. The server **saves it**, then confirms to Anna (one tick).
3. Redis knows which server Bob is connected to, and the message goes there.
4. Bob is offline: send a push notification, he loads the message from the DB later.

**Data**
```
messages: chat_id | message_id | sender_id | text | created_at
```
- Very many writes, always read by chat → Cassandra, or SQL sharded by `chat_id`
- **Order:** sort by `message_id`, which grows within a chat. Clocks on different devices differ.

**Details**
- **Lost confirmation:** the client sends the message again with the same ID, and the server ignores the duplicate (idempotency).
- **Online status:** the client sends a heartbeat every ~10 s to a Redis key with a TTL. No heartbeat = offline.
- Chat servers are **stateful** (open connections), so if one dies, its clients reconnect to another.
