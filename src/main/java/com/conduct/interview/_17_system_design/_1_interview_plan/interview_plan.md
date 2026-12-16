# Plan for a system design interview

You get one open task, e.g. **"Design a URL shortener"**, and about 45 minutes. There is no single correct
answer: you lead the conversation, draw the system and explain your choices. This is the order to follow.

| Step | Time | What to do |
|---|---|---|
| 1. Requirements | 5 min | What must it do? How many users? What matters most? (see `_1_requirements.md`) |
| 2. Estimates | 5 min | Requests per second, storage (see `estimation.md`) |
| 3. API and data | 5 min | 2-3 endpoints, main tables |
| 4. Simple design | 10 min | Draw: client -> load balancer -> service -> DB |
| 5. Go deeper | 15 min | Find the weak point and fix it: cache, replicas, queue, sharding |
| 6. Summary | 5 min | Trade-offs, what can fail, what to monitor |

### Common mistakes
- Drawing Kafka and 10 microservices before asking a single question
- Naming a tool without a reason: "I'll use Redis" -> "reads are 100x more than writes, so I'll cache them"
- Staying silent: the interviewer wants to hear how you think
