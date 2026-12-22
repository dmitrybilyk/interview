# Modules (JPMS, Project Jigsaw)

A **module** is a group of packages with a `module-info.java` file that says:
- what it **needs** (`requires`)
- which packages it **opens to others** (`exports`). Everything else is hidden, even `public` classes.

```java
// module-info.java
module com.shop.orders {
    requires com.shop.common;          // I depend on this module
    requires java.sql;
    exports com.shop.orders.api;       // only this package is visible outside
    // com.shop.orders.internal stays hidden, even its public classes
    opens com.shop.orders.dto to com.fasterxml.jackson.databind;  // allow reflection (for JSON libs)
}
```

## Why
- **Strong encapsulation:** `public` no longer means "everyone". Internal JDK classes like
  `sun.misc.Unsafe` got hidden this way.
- **Reliable configuration:** a missing module is an error at startup, not a `ClassNotFoundException`
  at runtime.
- **Smaller runtime:** `jlink` builds a custom JRE with only the modules the app uses (good for Docker).
- The JDK itself was split into ~70 modules (`java.base`, `java.sql`, `java.net.http`...).

## In practice
Most Spring Boot apps **don't** use `module-info.java`. They run on the classpath, as the "unnamed
module". You mostly meet modules through errors like `InaccessibleObjectException` when a library uses
reflection on JDK internals. The fix is `--add-opens java.base/java.lang=ALL-UNNAMED`.

No demo: a module needs its own `module-info.java` at the source root, and that would turn this
whole project into a module.
