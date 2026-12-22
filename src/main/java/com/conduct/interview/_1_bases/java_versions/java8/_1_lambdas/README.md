# Lambdas, functional interfaces, method references

## Lambda
A short way to write an implementation of an interface that has **one abstract method**.

```java
Comparator<String> old = new Comparator<>() {          // before Java 8
    public int compare(String a, String b) { return a.length() - b.length(); }
};
Comparator<String> byLength = (a, b) -> a.length() - b.length();   // Java 8
```

Syntax: `x -> x * 2`, `(a, b) -> a + b`, `() -> 42`, `s -> { log(s); return s.trim(); }`

## Functional interface
An interface with exactly **one abstract method**. `@FunctionalInterface` is optional: it only makes
the compiler check that rule. Default and static methods don't count.

The ones in `java.util.function` you must know:

| Interface | Method | In -> Out | Example |
|---|---|---|---|
| `Function<T,R>` | `apply` | T -> R | `s -> s.length()` |
| `BiFunction<T,U,R>` | `apply` | T, U -> R | `(a, b) -> a + b` |
| `UnaryOperator<T>` | `apply` | T -> T | `s -> s.toUpperCase()` |
| `BinaryOperator<T>` | `apply` | T, T -> T | `Integer::sum` |
| `Predicate<T>` | `test` | T -> boolean | `s -> s.isEmpty()` |
| `Consumer<T>` | `accept` | T -> nothing | `System.out::println` |
| `Supplier<T>` | `get` | nothing -> T | `ArrayList::new` |

Primitive versions avoid boxing: `IntPredicate`, `IntFunction`, `ToIntFunction`, `IntUnaryOperator`...

Composition:
- `Function`: `f.andThen(g)` = g(f(x)), `f.compose(g)` = f(g(x))
- `Predicate`: `p.and(q)`, `p.or(q)`, `p.negate()`

## Method references
A shorter lambda when it only calls one existing method.

| Kind | Method ref | Same lambda |
|---|---|---|
| static method | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| method of a given object | `System.out::println` | `x -> System.out.println(x)` |
| method of the argument | `String::toUpperCase` | `s -> s.toUpperCase()` |
| constructor | `ArrayList::new` | `() -> new ArrayList<>()` |

## Effectively final
A lambda can use a local variable from outside only if it is never changed after it's set.

```java
int count = 0;
list.forEach(x -> count++);   // compile error
```
Why: the lambda may run later or in another thread, so Java copies the value. A changing value would be
confusing. Workaround: `AtomicInteger`, or better, use `count()` / `reduce`.

## Interview questions
- *What is a functional interface?* One abstract method, so a lambda can implement it.
- *Lambda vs anonymous class?* A lambda has no own `this` (`this` = the outer class), no state, and it is
  compiled with `invokedynamic` rather than a separate `.class` file.
- *Can a lambda throw a checked exception?* Only if the interface method declares it. `Function` doesn't,
  so you wrap it in try/catch.

Demo: `LambdasDemo`
