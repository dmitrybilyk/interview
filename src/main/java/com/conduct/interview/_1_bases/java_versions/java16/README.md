# Java 16 (2021)

| Folder | Feature |
|---|---|
| `_1_records` | `record`: immutable data classes in one line |
| `_2_pattern_matching_instanceof` | `if (o instanceof String s)`, no cast needed |
| `_3_stream_to_list` | `stream.toList()` |

Also: **strong encapsulation of JDK internals** by default (`--illegal-access` was gone by 17), so old
libraries using reflection on JDK classes started failing. Plus Unix domain sockets and the `jpackage` tool.
