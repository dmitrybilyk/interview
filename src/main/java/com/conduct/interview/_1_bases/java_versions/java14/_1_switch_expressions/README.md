# Switch expressions

```java
// old: statement, fall-through, easy to forget break
String type;
switch (day) {
    case SATURDAY:
    case SUNDAY: type = "weekend"; break;
    default: type = "weekday";
}

// new: an expression that returns a value
String type = switch (day) {
    case SATURDAY, SUNDAY -> "weekend";       // several labels
    case MONDAY -> {
        log("ugh");
        yield "weekday";                      // a block returns its value with yield
    }
    default -> "weekday";
};
```

## What changed
- `case X ->`: **no fall-through**, so no `break` is needed
- Several labels in one case: `case A, B, C ->`
- The switch **returns a value** (it's an expression)
- `yield` returns a value from a `{ }` block
- **Exhaustive:** a switch expression over an enum must cover every value, or have a `default`.
  Then, if someone adds a new enum constant, the compiler shows you every switch to update.

Pattern matching in `switch` (`case Circle c ->`) came later: Java 21, see `java21`.

Demo: `SwitchExpressionsDemo`
