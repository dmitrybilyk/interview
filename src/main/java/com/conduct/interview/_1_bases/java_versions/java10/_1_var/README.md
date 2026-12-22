# var

The compiler works out the type from the right-hand side. It's still **static typing**: the type is
fixed at compile time. `var` is not JavaScript's `var`.

```java
var list = new ArrayList<String>();     // ArrayList<String>
var map = new HashMap<String, List<Integer>>();
for (var entry : map.entrySet()) { }    // instead of Map.Entry<String, List<Integer>>
```

## Where it works
Only **local variables** with an initializer, `for` loops, and try-with-resources.
(Lambda parameters too, since Java 11.)

## Where it doesn't
| | |
|---|---|
| `var x;` | no initializer |
| `var x = null;` | the type can't be inferred |
| fields, method parameters, return types | not allowed |
| `var arr = {1, 2};` | an array initializer needs a type |
| `var f = () -> 1;` | a lambda needs a target type |

## Good style
- Use it when the type is **obvious** from the right side: `var users = new ArrayList<User>();`
- Avoid it when it hides the type: `var result = service.process();` (what type is that?)
- Careful: `var list = new ArrayList<>();` gives `ArrayList<Object>`.
- `var` is not a keyword, it's a "reserved type name", so `int var = 5;` still compiles.

Demo: `VarDemo`
