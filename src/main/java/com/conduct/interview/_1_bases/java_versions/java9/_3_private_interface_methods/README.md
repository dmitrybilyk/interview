# Private methods in interfaces

Java 8 allowed default methods, but code shared between two default methods had to go into another
**public** default method, which leaked a helper into the API.
Java 9 allows `private` (and `private static`) methods in interfaces: helpers that only the interface
itself can call.

```java
interface Logger {
    default void info(String m)  { log("INFO", m); }
    default void error(String m) { log("ERROR", m); }
    private void log(String level, String m) { System.out.println(level + ": " + m); } // hidden
}
```

Demo: `PrivateInterfaceMethodsDemo`
