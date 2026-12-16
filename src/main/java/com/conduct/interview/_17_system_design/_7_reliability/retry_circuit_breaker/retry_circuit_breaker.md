# Retry and circuit breaker

**Retry** - for short problems: try again, usually it works.
**Circuit breaker** - for long problems: stop calling a broken service for a while.

### Retry rules
- wait longer each time (**exponential backoff**: 200, 400, 800 ms) and add a random part (**jitter**)
- limit the number of attempts
- retry only temporary errors (timeout, 503), not 400 or 404
- retry only **idempotent** operations

### Circuit breaker states
```
CLOSED --many failures--> OPEN --pause is over--> HALF_OPEN --test call OK--> CLOSED
                            ^-------------test call failed-----+
```
- **CLOSED** - everything works, calls go through
- **OPEN** - fail at once or return a fallback, so the broken service can recover
- **HALF_OPEN** - one test call decides

**Why both?** Retries alone make an overloaded service even more overloaded. The circuit breaker stops that.

In Java: Resilience4j. Examples: `RetryDemo`, `CircuitBreakerDemo`
