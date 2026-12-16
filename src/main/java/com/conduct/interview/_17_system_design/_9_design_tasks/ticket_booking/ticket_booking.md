# Design ticket booking

### 1. Requirements
- see free seats, choose one, pay
- **one seat is never sold twice**
- a popular concert: 100 000 people at the same moment

### 2. Main idea
Different data needs different consistency:
- list of seats - may be a few seconds old -> cache
- booking - strong consistency -> one SQL DB, transactions

### 3. API and data
```
GET  /events/{id}/seats
POST /bookings           {seatId}       -> seat is held for 10 minutes
POST /bookings/{id}/pay  (idempotency key)

seats: id | event_id | status (FREE, HELD, SOLD) | user_id | held_until
```

### 4. Main question: two users, one seat
| Way | How | When |
|---|---|---|
| Atomic update | `UPDATE ... WHERE id = ? AND status = 'FREE'`, 0 rows changed = too late | simple, good default |
| Pessimistic lock | `SELECT ... FOR UPDATE` | many conflicts, several steps in one transaction |
| Optimistic lock | a `version` column | few conflicts |

### 5. Payment takes time
Don't keep a DB transaction open while the user pays. **Hold** the seat for 10 minutes instead. If there is no
payment, the seat becomes free again.

### 6. 100 000 people at once
A **virtual waiting room**: put users in a queue and let them in by groups, so the DB gets only the load it can handle.

Example: `TicketBookingDemo`
