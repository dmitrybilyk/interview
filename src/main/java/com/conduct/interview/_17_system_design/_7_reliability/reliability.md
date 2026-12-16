# Reliability

In a distributed system something is always failing. The goal: **a small failure must not become a big one**.

| Problem | Solution |
|---|---|
| Too many requests | `rate_limiting` |
| The same request comes twice | `idempotency` |
| A short network problem | `retry_circuit_breaker` - retry |
| A service is down for a long time | `retry_circuit_breaker` - circuit breaker |
| A service answers too slowly | timeout: **every** network call needs one |
| One slow service takes all the threads | bulkhead: a separate thread pool for each service |
| A server dies | several copies in different availability zones |

### Availability in numbers
| | Downtime per year |
|---|---|
| 99% | ~3.7 days |
| 99.9% | ~9 hours |
| 99.99% | ~53 minutes |

**Single point of failure** - a part without which everything stops. Find it in your design before the
interviewer does.

More details: `_16_resilience_patterns/resilience.md`
