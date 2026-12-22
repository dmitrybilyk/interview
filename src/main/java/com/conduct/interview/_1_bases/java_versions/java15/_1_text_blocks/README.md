# Text blocks

Multi-line strings without `\n` and `+`. Great for JSON, SQL, HTML in code and tests.

```java
String json = """
        {
          "name": "Anna",
          "age": 30
        }
        """;
```

## Rules
- It starts with `"""` + **a new line**. The content starts on the next line.
- **Indentation:** the common leading whitespace is removed. The position of the closing `"""` counts
  too, so move it left to keep more indentation.
- The closing `"""` on its own line means the string **ends with `\n`**; put it right after the text to avoid that.
- Trailing spaces on each line are removed.
- `\` at the end of a line: **join with the next line** (no `\n`), for long lines.
- `\s`: a space that is kept (it is not stripped).
- `"` inside needs no escaping. Use `\"""` only for three quotes in a row.
- Formatting: `"""...%s...""".formatted(name)` (Java 15).

Demo: `TextBlocksDemo`
