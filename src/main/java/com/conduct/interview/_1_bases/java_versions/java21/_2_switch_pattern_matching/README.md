# Pattern matching for switch

`switch` can now match on **types**, not only on constants:

```java
String describe(Object o) {
    return switch (o) {
        case null -> "null!";                             // null handled explicitly (no NPE)
        case Integer i when i > 100 -> "big int " + i;    // a guard with `when`
        case Integer i -> "int " + i;
        case String s -> "string " + s.length();
        case int[] arr -> "array of " + arr.length;
        default -> "other";
    };
}
```

## Rules
- **Order matters:** a more specific case must come before a general one. `case Integer i` before
  `case Integer i when i > 100` is a compile error ("dominated").
- **Exhaustive:** you need a `default`, unless the type is **sealed** and every subtype is covered.
- `case null`: without it, `switch(null)` still throws NPE, as before.
- Works with records: `case Point(int x, int y) -> ...` (see `_3_record_patterns`).

## Why it matters
It replaces long `if (o instanceof A a) ... else if (o instanceof B b) ...` chains, and the visitor
pattern for sealed hierarchies.

Demo: `SwitchPatternDemo`
