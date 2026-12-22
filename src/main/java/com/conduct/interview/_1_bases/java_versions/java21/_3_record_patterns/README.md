# Record patterns

Take a record apart into its components right in `instanceof` or `switch`:

```java
record Point(int x, int y) {}

if (obj instanceof Point(int x, int y)) {      // check the type and extract x, y in one step
    System.out.println(x + y);
}

switch (shape) {
    case Circle(Point(var cx, var cy), double r) -> ...   // nested patterns, var allowed
}
```

The extracted variables come from the record's accessors. Nesting goes as deep as you like.

Combined with sealed types and switch, you can process tree-like data (an expression tree, JSON, events)
without visitors or casts. See the expression evaluator in the demo.

Java 22 added `_` for components you don't need: `case Point(int x, _) -> x`.

Demo: `RecordPatternsDemo`
