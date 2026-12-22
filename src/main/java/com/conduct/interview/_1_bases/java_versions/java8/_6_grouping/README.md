# groupingBy

Like SQL `GROUP BY`: splits elements into groups by a key and returns `Map<Key, Something>`.

## Three forms
```java
groupingBy(classifier)                              // Map<K, List<T>>
groupingBy(classifier, downstream)                  // Map<K, whatever downstream makes>
groupingBy(classifier, mapFactory, downstream)      // + choose the Map type (TreeMap = sorted keys)
```
- **classifier:** a function that gives the key for each element, e.g. `Employee::getDept`
- **downstream:** a collector that runs **on each group**. The default is `toList()`.

## Downstream collectors: what to do with each group
| SQL | groupingBy | Result per key |
|---|---|---|
| `SELECT dept, *` | `groupingBy(Employee::getDept)` | `List<Employee>` |
| `COUNT(*)` | `groupingBy(dept, counting())` | `Long` |
| `SUM(salary)` | `groupingBy(dept, summingInt(Employee::getSalary))` | `Integer` |
| `AVG(salary)` | `groupingBy(dept, averagingInt(Employee::getSalary))` | `Double` |
| `MAX(salary)` row | `groupingBy(dept, maxBy(comparingInt(Employee::getSalary)))` | `Optional<Employee>` |
| names only | `groupingBy(dept, mapping(Employee::getName, toList()))` | `List<String>` |
| distinct values | `groupingBy(dept, mapping(Employee::getCity, toSet()))` | `Set<String>` |
| names as text | `groupingBy(dept, mapping(Employee::getName, joining(", ")))` | `String` |
| all stats | `groupingBy(dept, summarizingInt(Employee::getSalary))` | `IntSummaryStatistics` |
| `GROUP BY dept, city` | `groupingBy(dept, groupingBy(Employee::getCity))` | `Map<String, List<Employee>>` |

## Useful tricks
- **Sorted keys:** `groupingBy(dept, TreeMap::new, toList())`
- **Remove the Optional from maxBy:** `collectingAndThen(maxBy(cmp), Optional::get)`. It's safe here
  because a group is never empty.
- **Count occurrences** (word frequency): `groupingBy(Function.identity(), counting())`
- **Group by a computed key:** `groupingBy(e -> e.getSalary() >= 4000 ? "high" : "low")`
- **Top-N per group:** `collectingAndThen(toList(), list -> list.stream().sorted(...).limit(2).collect(toList()))`
- **Filter inside a group** (Java 9): `groupingBy(dept, filtering(e -> e.getSalary() > 3000, toList()))`.
  The difference from `filter()` before grouping: with `filtering`, a group whose elements all fail
  stays in the map with an empty list. With `filter()` first, that key disappears.

## groupingBy vs partitioningBy vs toMap
| | Keys | Value |
|---|---|---|
| `groupingBy` | any, only the ones that occur | a list (or downstream result) per key |
| `partitioningBy` | always exactly `true` and `false` | a list per key |
| `toMap` | any | **one** value per key; duplicates throw unless you merge |

## Pitfalls
- The default map is a `HashMap`, so the key order is random. Use `TreeMap::new` or `LinkedHashMap::new`.
- A classifier that returns `null` throws NPE.
- `groupingByConcurrent` exists for parallel streams.

## Interview task examples (all in the demo)
1. Count employees per department.
2. Department with the highest total salary.
3. Highest-paid employee per department.
4. Names per department, sorted by department.
5. Word frequency in a text, top 3 words.
6. Group strings by their length.

Demo: `GroupingDemo`
