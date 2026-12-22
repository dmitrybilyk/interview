# Pattern matching for instanceof

```java
// before
if (obj instanceof String) {
    String s = (String) obj;
    System.out.println(s.length());
}

// now: test + cast + new variable in one step
if (obj instanceof String s) {
    System.out.println(s.length());
}

if (obj instanceof String s && s.length() > 3) { ... }   // s can be used right away with &&
if (!(obj instanceof String s)) return;                    // after this line s is in scope
```

The variable exists only where the compiler knows the check passed ("flow scoping").
`||` doesn't work: `obj instanceof String s || s.isEmpty()` won't compile, because s may not exist.

It's very handy in `equals`:
```java
public boolean equals(Object o) {
    return o instanceof Point p && x == p.x && y == p.y;
}
```

The next steps: record patterns and `switch` patterns in Java 21.

Demo: `InstanceofPatternDemo`
