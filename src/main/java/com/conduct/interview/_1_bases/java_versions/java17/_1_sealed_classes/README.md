# Sealed classes and interfaces

Limit **which classes may extend or implement** a type:

```java
public sealed interface Shape permits Circle, Square, Rectangle {}

public record Circle(double r) implements Shape {}         // records are implicitly final
public final class Square implements Shape { ... }
public non-sealed class Rectangle implements Shape { ... } // open again: anyone may extend Rectangle
```

Each permitted subclass must say one of:
- `final`: no more subclasses
- `sealed`: limits its own subclasses again
- `non-sealed`: open to anyone

The permitted classes must be in the same package (or the same module). If they're in the same file,
`permits` can be left out.

## Why
- **The model says "only these cases exist"**: a payment is Card, Cash or Crypto, and nothing else.
- With Java 21 pattern matching, a `switch` over a sealed type is **exhaustive without `default`**.
  Add a new subclass, and the compiler points to every switch that doesn't handle it.
- `enum` vs sealed: an enum has fixed **instances**; a sealed type has fixed **types**, and each type
  can carry different data.

Together, **sealed + records + switch patterns** give "algebraic data types":
```java
double area(Shape s) {
    return switch (s) {                  // no default needed
        case Circle c -> Math.PI * c.r() * c.r();
        case Square sq -> sq.side() * sq.side();
    };
}
```

Demo: `SealedClassesDemo`
