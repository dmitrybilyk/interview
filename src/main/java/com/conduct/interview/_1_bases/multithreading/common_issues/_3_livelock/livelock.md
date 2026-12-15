Livelock: threads are **running, but make no progress**, because they keep reacting to each other.
Like two people in a corridor who both step aside to the same side, again and again.

Example: Anna and Bob are hungry but share one spoon. Each one says "you eat first" and gives it away.
The spoon goes back and forth forever, and nobody eats.
- `not_fixed/LivelockDemo` - always gives the spoon away, never ends
- `fixed/FixedLivelockDemo` - gives it away at most 3 times, then eats

Fix:
- limit how many times a thread gives way or retries (as in the demo)
- wait a **random** time before retrying, so the threads stop moving in sync
- with locks: always take them in the same order, so there is no conflict at all

**Deadlock vs livelock:** in a deadlock the threads are blocked and do nothing. In a livelock they
are active and use CPU, but the work still doesn't get done.
