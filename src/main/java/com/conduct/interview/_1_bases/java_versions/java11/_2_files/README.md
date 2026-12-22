# Files.readString / writeString

Read or write a whole text file in one line. UTF-8 is the default.

```java
Files.writeString(path, "hello");
String content = Files.readString(path);
```
Before Java 11: `new String(Files.readAllBytes(path), StandardCharsets.UTF_8)`.

For big files, use `Files.lines(path)` (a lazy stream, close it with try-with-resources) instead of
loading everything into memory.

Demo: `FilesDemo`
