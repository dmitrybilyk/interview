# Consistency and CAP

When data is stored on several servers: does everyone see the latest value?

### CAP
Sometimes servers lose connection to each other (a **partition**). You can't prevent it, so you choose
what happens meanwhile:

> Here "partition" means a **network partition**: the network splits the cluster into groups that can't
> reach each other, but every server is still running. It's the **P** in CAP. It is **not** a data
> partition (a shard), which uses the same word.
> ```
> [ node A ]  --X--  [ node B ]     both are alive and get requests, but can't sync
> ```
> If B accepts a write, A doesn't see it. So A must either refuse to answer (CP) or answer with possibly
> old data (AP).

| Choice | During a partition | Use for | Examples |
|---|---|---|---|
| **CP** - consistency | returns an error rather than old data | payments, bookings | etcd, ZooKeeper |
| **AP** - availability | always answers, maybe with old data | likes, news feed | Cassandra, DynamoDB (default) |

```
Two ATMs lose connection to each other:
CP: "Sorry, try later"           - no mistakes, but no service
AP: gives the money on both      - works, but the balance can go below zero
```

**PACELC** adds: even **without** a partition you choose between lower latency and consistency.

### Consistency models, from strong to weak
| Model | Meaning |
|---|---|
| **Strong** | everyone sees the latest write at once |
| **Causal** | an answer is never shown before the question |
| **Read-your-writes** | you see your own changes at once, others maybe later |
| **Monotonic reads** | after you saw a new value, you don't see an older one |
| **Eventual** | copies may differ now, but will become the same |

**Interview answer:** "It depends on the data, not on the whole system. In a shop, payments are strongly
consistent, while the number of likes can be a few seconds old."
