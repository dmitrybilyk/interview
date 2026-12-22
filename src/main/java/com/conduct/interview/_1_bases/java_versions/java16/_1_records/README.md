# Records

A class for **plain immutable data**. One line replaces the constructor, getters, `equals`,
`hashCode` and `toString`.

```java
record Point(int x, int y) {}
```
The compiler generates:
- `private final` fields `x`, `y`
- a canonical constructor `Point(int x, int y)`
- accessors `x()` and `y()`. **Not** `getX()`
- `equals` / `hashCode` over all fields, and `toString()` -> `Point[x=1, y=2]`

## You can add
- A **compact constructor** for validation (no parameter list, fields are assigned automatically after it):
  ```java
  record Range(int from, int to) {
      Range {
          if (from > to) throw new IllegalArgumentException("from > to");
      }
  }
  ```
- Extra methods, static fields and static factory methods
- Implementing interfaces

## You can't
- Extend a class (a record already extends `java.lang.Record`), and nothing can extend a record (it's `final`)
- Add instance fields beyond the components
- Change fields (they're final)

## Shallow immutability
`record Team(List<String> members)`: the reference is final, but the list itself can still be changed.
Fix: `members = List.copyOf(members);` in the compact constructor.

## Where to use
DTOs, API requests/responses, events, map keys, results with several values, value objects.
Jackson supports records. **Not** for JPA entities: those need a no-arg constructor, mutable fields
and proxies.

## Record vs Lombok `@Value`
Similar result. A record is built into the language and needs no library; Lombok gives `getX()` names
and builders.

Demo: `RecordsDemo`
