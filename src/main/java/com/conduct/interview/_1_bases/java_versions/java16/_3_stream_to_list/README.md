# Stream.toList()

```java
List<String> names = users.stream().map(User::name).toList();
```
It's shorter than `.collect(Collectors.toList())`, **but it isn't the same**:

| | `collect(Collectors.toList())` | `toList()` (16) | `collect(toUnmodifiableList())` (10) |
|---|---|---|---|
| can modify | yes (an `ArrayList` in practice) | **no** | no |
| allows nulls | yes | **yes** | no (NPE) |

So when switching old code to `toList()`, check that nobody calls `add` / `sort` on the result.

Demo: `StreamToListDemo`
