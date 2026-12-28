# equals and hashCode

By default (`Object`) `equals` compares **references** (`==`), and `hashCode` is
an identity-based number. Override both when two different objects with the same
data should count as equal (value objects, map keys, elements of a `HashSet`).

## The contract

1. Equal objects **must** have equal hash codes.
2. Equal hash codes do **not** mean the objects are equal (that is a collision).
3. `hashCode` must return the same number while the fields used in `equals` do not change.
4. `equals` is reflexive, symmetric, transitive, consistent, and `x.equals(null)` is `false`.

## What breaks

| Mistake | Result |
|---|---|
| Only `equals` overridden | Equal objects usually land in different buckets: `HashSet` keeps duplicates, `map.get(newEqualKey)` returns `null` |
| Only `hashCode` overridden | Same bucket, but `equals` still compares references: also duplicates |
| Mutable field in the key changed after `put` | The entry stays in the old bucket and lookup no longer finds it |
| `hashCode` always returns `1` | Correct but slow: everything is in one bucket |
| `equals(User other)` instead of `equals(Object other)` | It is an overload, not an override. `@Override` catches this |

## How HashMap uses them

`hashCode` chooses the bucket, then `equals` finds the exact key inside it.
See [collections.md](../collections/collections.md).

## How to write them

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof User other)) return false; // also handles null
    return id == other.id && Objects.equals(email, other.email);
}

@Override
public int hashCode() {
    return Objects.hash(id, email); // the same fields as in equals
}
```

- A `record` generates both from all its components.
- `instanceof` or `getClass()`? `getClass()` is strict: a subclass is never equal to its
  parent. `instanceof` allows subclasses, but can break symmetry if a subclass adds
  fields to `equals`. With a `final` class there is no difference.
- Arrays do not override `equals`: use `Arrays.equals` / `Arrays.hashCode`.
- **JPA entities:** avoid Lombok `@Data`; it includes all fields, may trigger lazy loading
  and recurse in bidirectional relations. A generated id is `null` before saving, so a
  hash based on it changes after `persist`. Common solution: compare by non-null id and
  return a constant `hashCode`, or use a natural business key.

## Short interview answer

> If two objects are equal, their hash codes must be equal. HashMap uses `hashCode` to find
> the bucket and `equals` to find the key, so overriding only one of them breaks
> HashMap and HashSet. Keys should be immutable.

Run `EqualsHashCodeDemo.java` to see each mistake.
