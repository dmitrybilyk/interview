# Estimation (step 2 of the plan)

Roughly calculate how much traffic and data the system will have. The numbers decide the design: 10 reads
per second - one DB is enough, 10 000 - you need a cache.

Exact numbers don't matter, only the **size**: is it about 10, 1 000 or 100 000 per second?
So round boldly: 86 400 seconds becomes 100 000, 3.7 million becomes 4 million.

### Numbers to remember
- 1 day = 86 400 s, round to **100 000 s**
- 1 million requests per day = about **10 per second**
- Peak = about 2-3x the average
- 1 million rows x 1 KB = **1 GB**

| Read from | Time |
|---|---|
| Memory | ~100 ns |
| SSD | ~100 us |
| Redis in the same data center | ~1 ms or less |
| Another continent | ~100-150 ms |

### Example: 10 million users, each reads 10 posts and writes 1 per day
- Reads: 100M / 100 000 s = **1000 per second**, peak ~3000
- Writes: 10M / 100 000 s = **100 per second**
- Storage: 10M x 1 KB = **10 GB per day**, ~4 TB per year

**Conclusion:** 10x more reads than writes -> a cache and read replicas will help. The conclusion is
what matters: an estimate that doesn't change the design is useless.
