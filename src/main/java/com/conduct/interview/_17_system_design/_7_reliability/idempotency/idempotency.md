# Idempotency

An operation is idempotent if doing it **twice gives the same result as doing it once**.

```
Client -> pay 30 -> Server: OK, charged
       <-   X answer is lost
Client -> pay 30 (retry) -> Server: charges again?!
```

**Solution: an idempotency key.** The client creates a unique ID for each payment and sends the same one on
every retry. The server saves the key with the result, and for a known key returns the saved result.

| HTTP method | Idempotent? |
|---|---|
| GET, PUT, DELETE | yes |
| POST | no, so it needs a key |

In a real system the key is stored in the DB with a **unique constraint**, in the same transaction as the payment.

**When you need it:** whenever there are retries or a queue, because both can repeat a request.

Example: `IdempotentPaymentDemo`
