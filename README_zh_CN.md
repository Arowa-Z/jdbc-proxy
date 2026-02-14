[![Maven Central](https://img.shields.io/maven-central/v/io.github.arowa-z/jdbc-proxy.svg)](https://search.maven.org/artifact/io.github.arowa-z/jdbc-proxy)
[![Javadoc](https://img.shields.io/badge/javadoc-reference-blue.svg)](https://javadoc.io/doc/io.github.arowa-z/jdbc-proxy)
[![License](https://img.shields.io/github/license/Arowa-Z/jdbc-proxy.svg)](https://github.com/Arowa-Z/jdbc-proxy/blob/main/LICENSE)

🇬🇧 [English](./README.md) | 🇨🇳 **中文**

# jdbc-proxy

轻量级、**基于静态代理**的 JDBC 状态变更监听库。  
为 `Driver` / `Connection` / `Statement` / `ResultSet` 等对象的副作用方法提供事件监听能力。

> ✔ 只监听，不修改返回值  
> ✔ 无字节码增强  
> ✔ 无 Java Agent  
> ✔ 无运行时依赖  
> ✔ Java 8+  

---

## 一句话说明

通过编译期生成的静态代理类，在运行时拦截 JDBC 方法调用，并触发对应监听器。  
监听器可以观察：

* 方法耗时
* 异常信息
* 返回值（只读观察）
* 原始参数

但**不会修改原方法返回值**。

---

## Maven 坐标

Maven：

```xml
<dependency>
  <groupId>io.github.arowa-z</groupId>
  <artifactId>jdbc-proxy</artifactId>
  <version>0.0.1</version>
</dependency>
```

Gradle：

```kotlin
implementation("io.github.arowa-z:jdbc-proxy:0.0.1")
```

> 发布包已包含全部代理与监听器实现代码，使用方无需启用 annotationProcessor。

---

## 快速开始：监听 `Statement.executeQuery`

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

运行示例后，你会看到 SQL 执行耗时输出。

---

## 设计目标

* 监听能力强
* 对调用方零侵入
* 对 JVM 零侵入
* 行为可预测
* 性能可控

---

## 核心特性

### 1️⃣ 静态代理（非动态增强）

* 无字节码修改
* 无运行时生成类
* 无反射代理链
* 无 Java Agent

所有代理代码在构建阶段生成，最终发布包已包含完整实现。

### 2️⃣ Observe-Only 设计

监听器仅观察调用行为，不会改变原方法返回值、参数或执行流程。若监听器抛出异常，异常将沿调用链抛出（谨慎使用）。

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

采用静态代理方式，额外开销仅为 Java 方法调用与监听器分发开销，适合高频 SQL 场景。

---

## 贡献

欢迎提交 Issue 或 PR。请尽量包含可复现示例、受影响的 JDBC 方法及 Java 版本信息。

---

## 许可证

Apache License 2.0

---

## 联系方式

作者：Arowa_Z — 邮箱：[Arowa_Z@outlook.com](mailto:Arowa_Z@outlook.com)