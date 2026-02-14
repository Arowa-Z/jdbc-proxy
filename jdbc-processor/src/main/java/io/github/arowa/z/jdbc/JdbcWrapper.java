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
package io.github.arowa.z.jdbc;

import java.sql.Wrapper;
import java.util.Map;

/**
 * Lightweight wrapper interface for JDBC-related objects
 */
interface JdbcWrapper extends Wrapper {
    /**
     * Return unique id
     *
     * @return unique id
     */
    long getId();

    /**
     * Return map of extra attributes
     *
     * @param create whether to create the map if absent
     * @return map of extra attributes
     */
    Map<Object, Object> getExtra(boolean create);
}
