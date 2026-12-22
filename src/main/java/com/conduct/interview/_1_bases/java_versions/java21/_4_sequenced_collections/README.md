# Sequenced collections

Before Java 21, "get the last element" was different for every collection:
`list.get(list.size() - 1)`, `deque.getLast()`, `sortedSet.last()`, and for a `LinkedHashSet` you had
to iterate through all of it.

New interfaces give every ordered collection the same methods:

| Interface | Implemented by | Methods |
|---|---|---|
| `SequencedCollection` | `List`, `Deque`, `LinkedHashSet`, `SortedSet` | `getFirst`, `getLast`, `addFirst`, `addLast`, `removeFirst`, `removeLast`, `reversed()` |
| `SequencedMap` | `LinkedHashMap`, `SortedMap` | `firstEntry`, `lastEntry`, `pollFirstEntry`, `putFirst`, `putLast`, `reversed()`, `sequencedKeySet()` |

`reversed()` returns a **view**, not a copy: changes go both ways.
On immutable lists (`List.of`), `addFirst` and similar throw `UnsupportedOperationException`.

Demo: `SequencedCollectionsDemo`
