# Default and static methods in interfaces

**Default method:** a method with a body inside an interface. Classes get it for free and may override it.

**Why it was added:** to add new methods to old interfaces without breaking every class that implements
them. That's how `Collection.stream()`, `List.sort()`, `Map.forEach()` and `Iterable.forEach()` were
added in Java 8 without breaking every collection class out there.

**Static method:** a helper that belongs to the interface: `Comparator.naturalOrder()`, `List.of()` (Java 9).
It is called on the interface name, and implementing classes do **not** inherit it.

## The diamond problem
A class implements two interfaces that both have `default void hello()`. That's a **compile error**
until the class overrides `hello()`. Inside the override it can pick one: `A.super.hello()`.

Rules when a method comes from several places:
1. **The class wins:** a method in the class or a superclass beats any default method.
2. **The more specific interface wins:** if `B extends A`, B's default beats A's.
3. Otherwise you must override it yourself.

## Interface vs abstract class after Java 8
| | Interface | Abstract class |
|---|---|---|
| state (fields) | only constants | yes |
| constructor | no | yes |
| multiple inheritance | a class can implement many | extends only one |
| method bodies | default / static (private since 9) | any |

Use an interface for a capability ("can do X"), an abstract class for shared state and code.

Demo: `DefaultMethodsDemo`
