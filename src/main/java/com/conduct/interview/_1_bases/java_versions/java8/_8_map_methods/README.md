# New Map methods: getOrDefault, putIfAbsent, compute*, merge

Java 8 added default methods to `Map` that replace the "get, check for null, put" boilerplate.

## Cheat sheet
| Method | Runs when | Function gets | Function returns `null` | Typical use |
|---|---|---|---|---|
| `getOrDefault(k, def)` | - | - | - | read with a fallback |
| `putIfAbsent(k, v)` | key missing (or null) | - (value given) | - | set once |
| `computeIfAbsent(k, k -> v)` | key missing | key | nothing is stored | **lazy create**: `Map<K, List<V>>`, caches |
| `computeIfPresent(k, (k, old) -> v)` | key present | key, old value | **key is removed** | update only existing keys |
| `compute(k, (k, old) -> v)` | always | key, old value (**may be null**) | **key is removed** | update or create, you handle null |
| `merge(k, v, (old, v) -> new)` | always | old value, given value | **key is removed** | **counting, summing, joining** |

Also: `forEach((k, v) -> ...)`, `replaceAll((k, v) -> newV)`, `remove(k, v)`, `replace(k, old, new)`,
and on collections `removeIf(predicate)`.

## Before / after
```java
// count words, before Java 8
Integer c = counts.get(word);
if (c == null) counts.put(word, 1); else counts.put(word, c + 1);

counts.merge(word, 1, Integer::sum);                       // after: the best choice for counting
counts.compute(word, (k, v) -> v == null ? 1 : v + 1);     // the same with compute
counts.put(word, counts.getOrDefault(word, 0) + 1);        // the same with getOrDefault

// group into lists, before
List<String> list = map.get(key);
if (list == null) { list = new ArrayList<>(); map.put(key, list); }
list.add(value);

map.computeIfAbsent(key, k -> new ArrayList<>()).add(value);   // after
```

## putIfAbsent vs computeIfAbsent
- `putIfAbsent(k, new ExpensiveObject())`: the object is **always created**, even when the key exists.
  It returns the **old** value (null if there was none).
- `computeIfAbsent(k, k -> new ExpensiveObject())`: it's created **only if the key is missing**.
  It returns the **current** value (the existing one or the new one), so you can chain `.add(...)`.

## Pitfalls
- Returning `null` from `compute` / `computeIfPresent` / `merge` **deletes** the key. That's handy for
  "decrement and remove at zero".
- **Don't change the same map inside the function** (e.g. a recursive memoized fibonacci with
  `computeIfAbsent`). `HashMap` throws `ConcurrentModificationException` (Java 9+), and in
  `ConcurrentHashMap` it can deadlock.
- On `ConcurrentHashMap` these methods are **atomic**: `merge` / `compute` are the right way to count
  across threads. `get` + `put` is a race condition.
- `merge` doesn't accept a `null` value (NPE).

Demo: `MapMethodsDemo`
