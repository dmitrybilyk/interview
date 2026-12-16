# Replication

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

### Replication lag
A user changes their name, refreshes the page and sees the old one, because the replica is behind.
**Fix:** for a short time after a write, read that user's own data from the primary (read-your-writes).

Replicas **don't help with writes**: every replica must apply all of them too.

Example: `StaleReadDemo`
