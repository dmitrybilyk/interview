# REST (Representational State Transfer)

**REST** is an architectural style for designing network applications. It
relies on standard HTTP methods like **GET**, **POST**, **PUT**, and
**DELETE** to manage resources, which are identified by **URIs**.

### Key Features:
- **Stateless**: Each request contains all necessary information, with no
  server-side session.
- **Client-Server**: Separation of client (UI) and server (data handling).
- **Cacheable**: Responses can be marked as cacheable to improve performance.
- **Uniform Interface**: Consistent, predictable structure for requests and
  responses.

## Methods

| Method | Use | Safe | Idempotent | Typical success |
|---|---|---|---|---|
| GET | Read | yes | yes | 200 |
| POST | Create / run an action | no | **no** | 201 + `Location` header |
| PUT | Replace the whole resource | no | yes | 200 / 204 |
| PATCH | Change some fields | no | not guaranteed | 200 / 204 |
| DELETE | Remove | no | yes | 204 |

- **Safe** = does not change data. **Idempotent** = repeating the request leaves the server
  in the same state as sending it once (the response may differ: the second DELETE can return 404).
- **PUT vs PATCH:** PUT sends the full object, so a missing field is reset. PATCH sends only
  the changes. `{"age": 31}` is idempotent, "increase age by 1" is not.
- **POST retries:** the client sends an `Idempotency-Key` header, the server stores the result
  under this key and returns it again instead of creating a second order.

## Status codes to know

| Code | Meaning |
|---|---|
| 200 / 201 / 202 / 204 | OK / created / accepted for async processing / no body |
| 301 / 304 | Moved permanently / not modified (use the cached version) |
| 400 | Invalid request (validation, broken JSON) |
| 401 vs 403 | **401**: who are you? (not authenticated). **403**: I know you, but you may not |
| 404 / 405 | Not found / method not allowed |
| 409 | Conflict with the current state (duplicate, optimistic lock) |
| 422 | JSON is correct but breaks business rules (some teams use 400) |
| 429 | Too many requests |
| 500 / 502 / 503 / 504 | Bug in the server / bad answer from upstream / unavailable / upstream timeout |

## URL design

- Nouns in plural, no verbs: `GET /users/42/orders`, not `/getUserOrders`.
- Filtering, sorting and paging go to the query: `/orders?status=PAID&sort=createdAt,desc`.

## Pagination

| | Offset: `?page=5&size=20` | Cursor: `?after=<last id>&limit=20` |
|---|---|---|
| Good | Simple, can jump to any page | Fast on any depth with an index, stable when new rows appear |
| Bad | Deep pages are slow (`OFFSET` reads and skips rows), rows can repeat or be missed | No jump to page N, needs a unique sort order |

## Versioning

- In the URL, `/api/v1/users`: the most common, visible and easy to route.
- In a header (`Accept: application/vnd.company.v2+json`): clean URLs, harder to test and cache.
- Adding an optional field is not a breaking change. Removing or renaming a field, or changing its type, is.

## Error handling in Spring

One `@RestControllerAdvice` with `@ExceptionHandler` methods, returning the same error
format everywhere. Spring 6 supports the standard `ProblemDetail` (RFC 9457). Never return stack traces.

## REST vs others

- **gRPC:** binary, HTTP/2, strict contract; good between internal services.
- **GraphQL:** the client chooses the fields; good for complex UIs, harder to cache.
