[![Maven Central](https://img.shields.io/maven-central/v/io.github.arowa-z/jdbc-proxy.svg)](https://search.maven.org/artifact/io.github.arowa-z/jdbc-proxy)
[![Javadoc](https://img.shields.io/badge/javadoc-reference-blue.svg)](https://javadoc.io/doc/io.github.arowa-z/jdbc-proxy)
[![License](https://img.shields.io/github/license/Arowa-Z/jdbc-proxy.svg)](https://github.com/Arowa-Z/jdbc-proxy/blob/main/LICENSE)

🇬🇧 **English** | 🇨🇳 [中文](./README_zh_CN.md)

# jdbc-proxy

A lightweight, **compile-time static-proxy based** JDBC state-change listener library.
Provides event-listening capabilities for side-effect methods of objects such as `Driver`, `Connection`, `Statement`, and `ResultSet`.

> ✔ Observe only — does not modify return values  
> ✔ No bytecode enhancement  
> ✔ No Java Agent  
> ✔ No runtime dependencies  
> ✔ Java 8+  

---

## One-line summary

Using static proxy classes generated at build time, JDBC method calls are intercepted at runtime and the corresponding listeners are triggered.
Listeners can observe:

* Method elapsed time
* Exception information
* Return values (read-only observation)
* Original parameters

But **they will not modify the original method's return value**.

---

## Maven coordinates

Maven:

```xml
<dependency>
  <groupId>io.github.arowa-z</groupId>
  <artifactId>jdbc-proxy</artifactId>
  <version>0.0.1</version>
</dependency>
```

Gradle:

```kotlin
implementation("io.github.arowa-z:jdbc-proxy:0.0.1")
```

> The published package already includes all proxy and listener implementation code; consumers do not need to enable an annotationProcessor.

---

## Quick start: listen to `Statement.executeQuery`

```java
import io.github.arowa.z.JdbcProxy;
import io.github.arowa.z.JdbcResultSet;
import io.github.arowa.z.JdbcStatement;
import io.github.arowa.z.OnStatementExecuteQuery;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) throws Throwable {
        JdbcProxy proxy = JdbcProxy.of("proxy", new OnStatementExecuteQuery() {
            @Override
            public void onExecuteQuery(
                    JdbcStatement source,
                    long elapsed,
                    Throwable error,
                    JdbcResultSet result,
                    String sql) throws Throwable {

                if (error != null) {
                    System.err.println("SQL failed: " + sql + ", err=" + error);
                } else {
                    System.out.println("SQL succeeded: " + sql
                            + ", elapsed (ms)=" + (elapsed / 1_000_000));
                }
            }
        });

        String proxyUrl = proxy.proxyDriver("jdbc:h2:mem:test");

        try (Connection connection = DriverManager.getConnection(proxyUrl);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT 1")) {

            while (resultSet.next()) {
                System.out.println(resultSet.getObject(1));
            }
        }
    }
}
```

After running the example you will see output showing the SQL execution time.

---

## Design goals

* Strong observing capabilities
* Zero intrusion for callers
* Zero intrusion for the JVM
* Predictable behavior
* Controllable performance

---

## Key features

### 1️⃣ Static proxies (no dynamic enhancement)

* No bytecode transformation
* No classes generated at runtime
* No reflection-based proxy chains
* No Java Agent

All proxy code is generated at build time, and the final published package contains the complete implementation.

### 2️⃣ Observe-only design

Listeners only observe invocation behavior — they do not change original method return values, parameters, or execution flow. If a listener throws an exception, that exception will propagate through the call chain (use with caution).

### 3️⃣ Listener naming convention

Listener interfaces follow the naming format `On<ClassName><MethodName>`, for example `OnStatementExecuteQuery`, `OnConnectionClose`, etc.

### 4️⃣ Zero runtime dependencies

Depends only on the standard JDBC API; no reliance on ASM, ByteBuddy, Spring, or other extra frameworks/configuration.

---

## Use cases

* SQL execution latency monitoring
* Slow query aggregation
* Error logging collection
* Auditing records
* Connection lifecycle statistics
* Database call tracing / instrumentation

---

## Compatibility

* Java 8+
* Compatible with mainstream JDBC drivers
* Framework-agnostic

---

## Performance notes

Because it uses static proxies, the overhead is limited to a Java method call and listener dispatching, making it suitable for high-frequency SQL scenarios.

---

## Contributing

Issues and PRs are welcome. Please include reproducible examples, affected JDBC methods, and Java version information when possible.

---

## License

Apache License 2.0

---

## Contact

Author: Arowa_Z — Email: [Arowa_Z@outlook.com](mailto:Arowa_Z@outlook.com)