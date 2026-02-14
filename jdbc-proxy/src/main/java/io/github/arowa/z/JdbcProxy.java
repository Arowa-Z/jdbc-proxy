/*
 * Copyright © 2026 Arowa_Z (Arowa_Z@outlook.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.arowa.z;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.Objects;

/**
 * Proxy class for JDBC operations
 */
public class JdbcProxy {
    private final String proxyPrefix;
    private final JdbcListener jdbcListener;

    /**
     * Creates a new {@link JdbcProxy} instance with the specified proxy prefix and listener
     *
     * @param proxyPrefix  the prefix for the proxy
     * @param jdbcListener the listener for JDBC events
     * @return a new {@link JdbcProxy} instance
     */
    public static JdbcProxy of(String proxyPrefix, JdbcListener jdbcListener) {
        return new JdbcProxy(proxyPrefix, jdbcListener);
    }

    private JdbcProxy(String proxyPrefix, JdbcListener jdbcListener) {
        this.proxyPrefix = Objects.requireNonNull(proxyPrefix, "proxyPrefix cannot be null");
        if (proxyPrefix.contains(":")) {
            throw new IllegalArgumentException("proxyPrefix must not contain ':'");
        }
        this.jdbcListener = Objects.requireNonNull(jdbcListener, "jdbcListener cannot be null");
    }

    /**
     * Proxies the JDBC driver for the given URL
     *
     * @param jdbcUrl the JDBC URL to proxy
     * @return the proxied driver as a String
     * @throws SQLException if an error occurs while proxying
     */
    public String proxyDriver(String jdbcUrl) throws SQLException {
        Objects.requireNonNull(jdbcUrl, "jdbcUrl cannot be null");
        int firstColon = jdbcUrl.indexOf(':');
        int secondColon = (firstColon >= 0) ? jdbcUrl.indexOf(':', firstColon + 1) : -1;
        if (firstColon < 0 || secondColon < 0) {
            throw new IllegalArgumentException("Invalid JDBC URL (expected format 'jdbc:subprotocol:...'): " + jdbcUrl);
        }
        String prefix = jdbcUrl.substring(0, firstColon + 1);
        String subfix = jdbcUrl.substring(firstColon);
        String fullProxyPrefix = prefix + proxyPrefix + ":";
        String proxiedUrl = prefix + proxyPrefix + subfix;
        synchronized (JdbcProxy.class) {
            Enumeration<Driver> drivers = DriverManager.getDrivers();
            while (drivers.hasMoreElements()) {
                Driver driver = drivers.nextElement();
                if (driver instanceof ProxyDriver) {
                    String existingPrefix = ((ProxyDriver) driver).prefix;
                    if (fullProxyPrefix.equals(existingPrefix)) {
                        return jdbcUrl;
                    }
                    if (driver.acceptsURL(jdbcUrl)) {
                        throw new IllegalStateException("Different proxy driver already registered (existing prefix=" + existingPrefix + ")");
                    }
                } else if (driver.acceptsURL(jdbcUrl)) {
                    ProxyDriver proxyDriver = new ProxyDriver(driver, fullProxyPrefix, jdbcListener);
                    DriverManager.registerDriver(proxyDriver);
                    return proxiedUrl;
                }
            }
        }
        throw new IllegalStateException("No suitable driver found for " + jdbcUrl);
    }
}
