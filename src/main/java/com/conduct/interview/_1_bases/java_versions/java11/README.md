# Java 11 (2018, LTS)

The first LTS after Java 8, and for years the most common upgrade target.

| Folder | Feature |
|---|---|
| `_1_string_methods` | `isBlank`, `strip`, `lines`, `repeat` |
| `_2_files` | `Files.readString`, `Files.writeString` |
| `_3_http_client` | `java.net.http.HttpClient` (sync + async, HTTP/2) |
| `_4_small_additions` | `Predicate.not`, `var` in lambdas, `toArray(String[]::new)`, run a `.java` file directly |

Also: the **ZGC** (experimental) and Epsilon GCs, Flight Recorder became free, and **Java EE and CORBA
modules were removed** (`javax.xml.bind` / JAXB, `javax.annotation`): add them as Maven dependencies
when upgrading from 8. JavaFX was moved out of the JDK.
