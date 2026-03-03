[![Maven Central](https://img.shields.io/maven-central/v/io.github.arowa-z/jdbc-proxy.svg)](https://search.maven.org/artifact/io.github.arowa-z/jdbc-proxy)
[![Javadoc](https://img.shields.io/badge/javadoc-reference-blue.svg)](https://javadoc.io/doc/io.github.arowa-z/jdbc-proxy)
[![License](https://img.shields.io/github/license/Arowa-Z/jdbc-proxy.svg)](https://github.com/Arowa-Z/jdbc-proxy/blob/main/LICENSE)

🇬🇧 [English](./README.md) | 🇨🇳 **中文**

# jdbc-proxy

轻量级、**基于静态代理**的 JDBC 拦截库。  
为 `Driver` / `Connection` / `Statement` / `ResultSet` 等对象的副作用方法提供拦截能力。

> ✔ 拦截副作用方法  
> ✔ 无字节码增强  
> ✔ 无 Java Agent  
> ✔ 无运行时依赖  
> ✔ Java 8+

---

## 一句话说明

通过编译期生成的静态代理类，在运行时拦截 JDBC 方法调用，并把**delegate（真实对象）**与原始参数传给监听器。监听器负责是否调用 delegate、如何测时、如何处理异常以及如何处理/修改返回值——库本身**不再**代为收集或传递耗时/异常/返回等信息。

---

## Maven 坐标

Maven：

```xml
<dependency>
  <groupId>io.github.arowa-z</groupId>
  <artifactId>jdbc-proxy</artifactId>
  <version>0.0.2</version>
</dependency>
```

Gradle：

```kotlin
implementation("io.github.arowa-z:jdbc-proxy:0.0.2")
```

> 发布包已包含全部代理与监听器实现代码，使用方无需启用 annotationProcessor。

---

## 快速开始：监听 `Statement.executeQuery`

```java
import io.github.arowa.z.JdbcProxy;
import io.github.arowa.z.JdbcStatement;
import io.github.arowa.z.OnStatementExecuteQuery;

import java.sql.*;

public class Main {
    public static void main(String[] args) throws Throwable {
        JdbcProxy proxy = JdbcProxy.of("proxy", new OnStatementExecuteQuery() {

            @Override
            public ResultSet onExecuteQuery(JdbcStatement source, Statement delegate, String sql) throws SQLException {
                Throwable error = null;
                long elapsed = System.nanoTime();
                try {
                    return delegate.executeQuery(sql);
                } catch (Throwable throwable) {
                    error = throwable;
                    throw throwable;
                } finally {
                    if (error != null) {
                        System.err.println("SQL failed: " + sql + ", err=" + error);
                    } else {
                        System.out.println("SQL succeeded: " + sql + ", elapsed (ms)=" + ((System.nanoTime() - elapsed)
                                / 1_000_000));
                    }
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

示例展示了拦截模型：监听器会拿到真实 delegate，并负责是否以及如何调用 delegate（例如测时、捕获异常、检查或转换结果等）。库不会为你自动记录耗时/异常/返回等信息。

---

## 设计目标

* 强大的拦截能力
* 对调用方零侵入
* 对 JVM 零侵入
* 可预测的行为
* 可控的性能

---

## 核心特性

### 1️⃣ 静态代理（非动态增强）

* 无字节码修改
* 无运行时生成类
* 无反射代理链
* 无 Java Agent

所有代理代码在构建阶段生成，最终发布包已包含完整实现。

### 2️⃣ 拦截设计（用户可控）

监听器将收到 delegate 对象与原始方法参数，监听器应当在需要时主动调用 delegate。库不再提供额外的辅助元信息（如方法耗时、异常对象或返回摘要），这些由使用者自行采集与处理。此设计赋予使用者最大灵活性：可以自行测时、异常处理、返回值包装或替换等。

> 注意：监听器可能会影响调用链行为，务必谨慎处理资源与语义一致性。

### 3️⃣ 监听器命名规则

接口命名格式：`On<ClassName><MethodName>`，例如 `OnStatementExecuteQuery`、`OnConnectionClose` 等。

### 4️⃣ 零运行时依赖

仅依赖标准 JDBC API，不依赖 ASM、ByteBuddy、Spring 等额外框架或配置。

---

## 适用场景

* SQL 执行耗时监控
* 慢查询统计
* 错误日志采集
* 审计记录
* 连接生命周期统计
* 数据库调用埋点

---

## 兼容性

* Java 8+
* 兼容主流 JDBC 驱动
* 无框架绑定

---

## 性能说明

采用静态代理方式，基础开销为方法分发与监听器调用。总体成本取决于监听器的实现（例如测时、同步 I/O 或重计算会带来额外开销）。高频场景建议将监听器逻辑保持轻量或异步化处理。

---

## 贡献

欢迎提交 Issue 或 PR。请尽量包含可复现示例、受影响的 JDBC 方法及 Java 版本信息。

---

## 许可证

Apache License 2.0

---

## 联系方式

作者：Arowa_Z — 邮箱：[Arowa_Z@outlook.com](mailto:Arowa_Z@outlook.com)