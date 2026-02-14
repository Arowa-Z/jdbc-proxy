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

import io.github.arowa.z.annotation.Event;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.*;
import java.util.Calendar;

abstract class ProxyPreparedStatement extends ProxyStatement implements JdbcPreparedStatement {
    final PreparedStatement delegate;
    final String sql;

    ProxyPreparedStatement(PreparedStatement delegate, Connection connection, String sql) {
        super(delegate, connection);
        this.delegate = delegate;
        this.sql = sql;
    }

    @Override
    public abstract String getSql();

    @Event
    @Override
    public abstract ResultSet executeQuery() throws SQLException;

    @Event
    @Override
    public abstract int executeUpdate() throws SQLException;

    @Event
    @Override
    public abstract void setNull(int parameterIndex, int sqlType) throws SQLException;

    @Event
    @Override
    public abstract void setBoolean(int parameterIndex, boolean x) throws SQLException;

    @Event
    @Override
    public abstract void setByte(int parameterIndex, byte x) throws SQLException;

    @Event
    @Override
    public abstract void setShort(int parameterIndex, short x) throws SQLException;

    @Event
    @Override
    public abstract void setInt(int parameterIndex, int x) throws SQLException;

    @Event
    @Override
    public abstract void setLong(int parameterIndex, long x) throws SQLException;

    @Event
    @Override
    public abstract void setFloat(int parameterIndex, float x) throws SQLException;

    @Event
    @Override
    public abstract void setDouble(int parameterIndex, double x) throws SQLException;

    @Event
    @Override
    public abstract void setBigDecimal(int parameterIndex, BigDecimal x) throws SQLException;

    @Event
    @Override
    public abstract void setString(int parameterIndex, String x) throws SQLException;

    @Event
    @Override
    public abstract void setBytes(int parameterIndex, byte[] x) throws SQLException;

    @Event
    @Override
    public abstract void setDate(int parameterIndex, Date x) throws SQLException;

    @Event
    @Override
    public abstract void setTime(int parameterIndex, Time x) throws SQLException;

    @Event
    @Override
    public abstract void setTimestamp(int parameterIndex, Timestamp x) throws SQLException;

    @Event
    @Override
    public abstract void setAsciiStream(int parameterIndex, InputStream x, int length) throws SQLException;

    @Event
    @Deprecated
    @Override
    public abstract void setUnicodeStream(int parameterIndex, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void setBinaryStream(int parameterIndex, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void clearParameters() throws SQLException;

    @Event
    @Override
    public abstract void setObject(int parameterIndex, Object x, int targetSqlType) throws SQLException;

    @Event
    @Override
    public abstract void setObject(int parameterIndex, Object x) throws SQLException;

    @Event
    @Override
    public abstract boolean execute() throws SQLException;

    @Event
    @Override
    public abstract void addBatch() throws SQLException;

    @Event
    @Override
    public abstract void setCharacterStream(int parameterIndex, Reader x, int length) throws SQLException;

    @Event
    @Override
    public abstract void setRef(int parameterIndex, Ref x) throws SQLException;

    @Event
    @Override
    public abstract void setBlob(int parameterIndex, Blob x) throws SQLException;

    @Event
    @Override
    public abstract void setClob(int parameterIndex, Clob x) throws SQLException;

    @Event
    @Override
    public abstract void setArray(int parameterIndex, Array x) throws SQLException;

    @Override
    public abstract ResultSetMetaData getMetaData() throws SQLException;

    @Event
    @Override
    public abstract void setDate(int parameterIndex, Date x, Calendar cal) throws SQLException;

    @Event
    @Override
    public abstract void setTime(int parameterIndex, Time x, Calendar cal) throws SQLException;

    @Event
    @Override
    public abstract void setTimestamp(int parameterIndex, Timestamp x, Calendar cal) throws SQLException;

    @Event
    @Override
    public abstract void setNull(int parameterIndex, int sqlType, String typeName) throws SQLException;

    @Event
    @Override
    public abstract void setURL(int parameterIndex, URL x) throws SQLException;

    @Override
    public abstract ParameterMetaData getParameterMetaData() throws SQLException;

    @Event
    @Override
    public abstract void setRowId(int parameterIndex, RowId x) throws SQLException;

    @Event
    @Override
    public abstract void setNString(int parameterIndex, String x) throws SQLException;

    @Event
    @Override
    public abstract void setNCharacterStream(int parameterIndex, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setNClob(int parameterIndex, NClob x) throws SQLException;

    @Event
    @Override
    public abstract void setClob(int parameterIndex, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setBlob(int parameterIndex, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setNClob(int parameterIndex, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setSQLXML(int parameterIndex, SQLXML x) throws SQLException;

    @Event
    @Override
    public abstract void setObject(int parameterIndex, Object x, int targetSqlType, int scaleOrLength) throws SQLException;

    @Event
    @Override
    public abstract void setAsciiStream(int parameterIndex, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setBinaryStream(int parameterIndex, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setCharacterStream(int parameterIndex, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setAsciiStream(int parameterIndex, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void setBinaryStream(int parameterIndex, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void setCharacterStream(int parameterIndex, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void setNCharacterStream(int parameterIndex, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void setClob(int parameterIndex, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void setBlob(int parameterIndex, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void setNClob(int parameterIndex, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void setObject(int parameterIndex, Object x, SQLType targetSqlType, int scaleOrLength) throws SQLException;

    @Event
    @Override
    public abstract void setObject(int parameterIndex, Object x, SQLType targetSqlType) throws SQLException;

    @Event
    @Override
    public abstract long executeLargeUpdate() throws SQLException;
}
