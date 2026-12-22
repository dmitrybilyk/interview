# Optional

A box that holds **one value or nothing**. It's meant as a **return type** that says "this may be
missing", so the caller can't forget to handle that case, instead of returning `null`.

```java
Optional<User> findById(long id);   // the signature itself tells you: maybe no user
```

## Create
| | |
|---|---|
| `Optional.of(x)` | x must not be null (NPE otherwise) |
| `Optional.ofNullable(x)` | x may be null -> empty |
| `Optional.empty()` | nothing |

## Use (best -> worst)
| Method | What it does |
|---|---|
| `map(f)` | transform the value if present |
| `flatMap(f)` | when `f` itself returns an Optional (avoids `Optional<Optional<T>>`) |
| `filter(p)` | keep the value only if it matches |
| `orElse(x)` | value or x. **x is always evaluated**, even when the value is present |
| `orElseGet(() -> x)` | value or x, and x is computed **only if empty**. Use it for expensive defaults |
| `orElseThrow(() -> new NotFound())` | value or throw |
| `ifPresent(consumer)` | run code only if present |
| `isPresent()` + `get()` | works, but it's just a null check with extra steps. Avoid it |

## Chain instead of nested null checks
```java
// before
String city = "unknown";
if (user != null && user.getAddress() != null && user.getAddress().getCity() != null)
    city = user.getAddress().getCity();

// with Optional
String city = Optional.ofNullable(user)
        .map(User::getAddress)
        .map(Address::getCity)
        .orElse("unknown");
```

## Rules
- Use it for return types. **Not** for fields, method parameters or collections (return an empty list instead).
- Never return `null` from a method whose return type is `Optional`.
- `Optional` is not `Serializable`, so don't use it as a field in DTOs or entities.
- For primitives: `OptionalInt`, `OptionalDouble` (returned by `IntStream.max()`, `average()`).

Added later: Java 9 `ifPresentOrElse`, `or`, `stream()`; Java 10 `orElseThrow()` with no arguments;
Java 11 `isEmpty()`.

Demo: `OptionalDemo`
