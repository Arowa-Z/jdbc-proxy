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
import java.util.Map;

abstract class ProxyCallableStatement extends ProxyPreparedStatement implements JdbcCallableStatement {
    final CallableStatement delegate;

    ProxyCallableStatement(CallableStatement delegate, Connection connection, String sql) {
        super(delegate, connection, sql);
        this.delegate = delegate;
    }

    @Event
    @Override
    public abstract void registerOutParameter(int parameterIndex, int sqlType) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(int parameterIndex, int sqlType, int scale) throws SQLException;

    @Override
    public abstract boolean wasNull() throws SQLException;

    @Override
    public abstract String getString(int parameterIndex) throws SQLException;

    @Override
    public abstract boolean getBoolean(int parameterIndex) throws SQLException;

    @Override
    public abstract byte getByte(int parameterIndex) throws SQLException;

    @Override
    public abstract short getShort(int parameterIndex) throws SQLException;

    @Override
    public abstract int getInt(int parameterIndex) throws SQLException;

    @Override
    public abstract long getLong(int parameterIndex) throws SQLException;

    @Override
    public abstract float getFloat(int parameterIndex) throws SQLException;

    @Override
    public abstract double getDouble(int parameterIndex) throws SQLException;

    @Deprecated
    @Override
    public abstract BigDecimal getBigDecimal(int parameterIndex, int scale) throws SQLException;

    @Override
    public abstract byte[] getBytes(int parameterIndex) throws SQLException;

    @Override
    public abstract Date getDate(int parameterIndex) throws SQLException;

    @Override
    public abstract Time getTime(int parameterIndex) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(int parameterIndex) throws SQLException;

    @Override
    public abstract Object getObject(int parameterIndex) throws SQLException;

    @Override
    public abstract BigDecimal getBigDecimal(int parameterIndex) throws SQLException;

    @Override
    public abstract Object getObject(int parameterIndex, Map<String, Class<?>> map) throws SQLException;

    @Override
    public abstract Ref getRef(int parameterIndex) throws SQLException;

    @Override
    public abstract Blob getBlob(int parameterIndex) throws SQLException;

    @Override
    public abstract Clob getClob(int parameterIndex) throws SQLException;

    @Override
    public abstract Array getArray(int parameterIndex) throws SQLException;

    @Override
    public abstract Date getDate(int parameterIndex, Calendar cal) throws SQLException;

    @Override
    public abstract Time getTime(int parameterIndex, Calendar cal) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(int parameterIndex, Calendar cal) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(int parameterIndex, int sqlType, String typeName) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(String parameterName, int sqlType) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(String parameterName, int sqlType, int scale) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(String parameterName, int sqlType, String typeName) throws SQLException;

    @Override
    public abstract URL getURL(int parameterIndex) throws SQLException;

    @Event
    @Override
    public abstract void setURL(String parameterName, URL x) throws SQLException;

    @Event
    @Override
    public abstract void setNull(String parameterName, int sqlType) throws SQLException;

    @Event
    @Override
    public abstract void setBoolean(String parameterName, boolean x) throws SQLException;

    @Event
    @Override
    public abstract void setByte(String parameterName, byte x) throws SQLException;

    @Event
    @Override
    public abstract void setShort(String parameterName, short x) throws SQLException;

    @Event
    @Override
    public abstract void setInt(String parameterName, int x) throws SQLException;

    @Event
    @Override
    public abstract void setLong(String parameterName, long x) throws SQLException;

    @Event
    @Override
    public abstract void setFloat(String parameterName, float x) throws SQLException;

    @Event
    @Override
    public abstract void setDouble(String parameterName, double x) throws SQLException;

    @Event
    @Override
    public abstract void setBigDecimal(String parameterName, BigDecimal x) throws SQLException;

    @Event
    @Override
    public abstract void setString(String parameterName, String x) throws SQLException;

    @Event
    @Override
    public abstract void setBytes(String parameterName, byte[] x) throws SQLException;

    @Event
    @Override
    public abstract void setDate(String parameterName, Date x) throws SQLException;

    @Event
    @Override
    public abstract void setTime(String parameterName, Time x) throws SQLException;

    @Event
    @Override
    public abstract void setTimestamp(String parameterName, Timestamp x) throws SQLException;

    @Event
    @Override
    public abstract void setAsciiStream(String parameterName, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void setBinaryStream(String parameterName, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void setObject(String parameterName, Object x, int targetSqlType, int scale) throws SQLException;

    @Event
    @Override
    public abstract void setObject(String parameterName, Object x, int targetSqlType) throws SQLException;

    @Event
    @Override
    public abstract void setObject(String parameterName, Object x) throws SQLException;

    @Event
    @Override
    public abstract void setCharacterStream(String parameterName, Reader x, int length) throws SQLException;

    @Event
    @Override
    public abstract void setDate(String parameterName, Date x, Calendar cal) throws SQLException;

    @Event
    @Override
    public abstract void setTime(String parameterName, Time x, Calendar cal) throws SQLException;

    @Event
    @Override
    public abstract void setTimestamp(String parameterName, Timestamp x, Calendar cal) throws SQLException;

    @Event
    @Override
    public abstract void setNull(String parameterName, int sqlType, String typeName) throws SQLException;

    @Override
    public abstract String getString(String parameterName) throws SQLException;

    @Override
    public abstract boolean getBoolean(String parameterName) throws SQLException;

    @Override
    public abstract byte getByte(String parameterName) throws SQLException;

    @Override
    public abstract short getShort(String parameterName) throws SQLException;

    @Override
    public abstract int getInt(String parameterName) throws SQLException;

    @Override
    public abstract long getLong(String parameterName) throws SQLException;

    @Override
    public abstract float getFloat(String parameterName) throws SQLException;

    @Override
    public abstract double getDouble(String parameterName) throws SQLException;

    @Override
    public abstract byte[] getBytes(String parameterName) throws SQLException;

    @Override
    public abstract Date getDate(String parameterName) throws SQLException;

    @Override
    public abstract Time getTime(String parameterName) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(String parameterName) throws SQLException;

    @Override
    public abstract Object getObject(String parameterName) throws SQLException;

    @Override
    public abstract BigDecimal getBigDecimal(String parameterName) throws SQLException;

    @Override
    public abstract Object getObject(String parameterName, Map<String, Class<?>> map) throws SQLException;

    @Override
    public abstract Ref getRef(String parameterName) throws SQLException;

    @Override
    public abstract Blob getBlob(String parameterName) throws SQLException;

    @Override
    public abstract Clob getClob(String parameterName) throws SQLException;

    @Override
    public abstract Array getArray(String parameterName) throws SQLException;

    @Override
    public abstract Date getDate(String parameterName, Calendar cal) throws SQLException;

    @Override
    public abstract Time getTime(String parameterName, Calendar cal) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(String parameterName, Calendar cal) throws SQLException;

    @Override
    public abstract URL getURL(String parameterName) throws SQLException;

    @Override
    public abstract RowId getRowId(int parameterIndex) throws SQLException;

    @Override
    public abstract RowId getRowId(String parameterName) throws SQLException;

    @Event
    @Override
    public abstract void setRowId(String parameterName, RowId x) throws SQLException;

    @Event
    @Override
    public abstract void setNString(String parameterName, String x) throws SQLException;

    @Event
    @Override
    public abstract void setNCharacterStream(String parameterName, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setNClob(String parameterName, NClob x) throws SQLException;

    @Event
    @Override
    public abstract void setClob(String parameterName, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setBlob(String parameterName, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setNClob(String parameterName, Reader x, long length) throws SQLException;

    @Override
    public abstract NClob getNClob(int parameterIndex) throws SQLException;

    @Override
    public abstract NClob getNClob(String parameterName) throws SQLException;

    @Event
    @Override
    public abstract void setSQLXML(String parameterName, SQLXML x) throws SQLException;

    @Override
    public abstract SQLXML getSQLXML(int parameterIndex) throws SQLException;

    @Override
    public abstract SQLXML getSQLXML(String parameterName) throws SQLException;

    @Override
    public abstract String getNString(int parameterIndex) throws SQLException;

    @Override
    public abstract String getNString(String parameterName) throws SQLException;

    @Override
    public abstract Reader getNCharacterStream(int parameterIndex) throws SQLException;

    @Override
    public abstract Reader getNCharacterStream(String parameterName) throws SQLException;

    @Override
    public abstract Reader getCharacterStream(int parameterIndex) throws SQLException;

    @Override
    public abstract Reader getCharacterStream(String parameterName) throws SQLException;

    @Event
    @Override
    public abstract void setBlob(String parameterName, Blob x) throws SQLException;

    @Event
    @Override
    public abstract void setClob(String parameterName, Clob x) throws SQLException;

    @Event
    @Override
    public abstract void setAsciiStream(String parameterName, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setBinaryStream(String parameterName, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setCharacterStream(String parameterName, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void setAsciiStream(String parameterName, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void setBinaryStream(String parameterName, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void setCharacterStream(String parameterName, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void setNCharacterStream(String parameterName, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void setClob(String parameterName, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void setBlob(String parameterName, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void setNClob(String parameterName, Reader x) throws SQLException;

    @Override
    public abstract <T> T getObject(int parameterIndex, Class<T> type) throws SQLException;

    @Override
    public abstract <T> T getObject(String parameterName, Class<T> type) throws SQLException;

    @Event
    @Override
    public abstract void setObject(String parameterName, Object x, SQLType targetSqlType, int scaleOrLength) throws SQLException;

    @Event
    @Override
    public abstract void setObject(String parameterName, Object x, SQLType targetSqlType) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(int parameterIndex, SQLType sqlType) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(int parameterIndex, SQLType sqlType, int scale) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(int parameterIndex, SQLType sqlType, String typeName) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(String parameterName, SQLType sqlType) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(String parameterName, SQLType sqlType, int scale) throws SQLException;

    @Event
    @Override
    public abstract void registerOutParameter(String parameterName, SQLType sqlType, String typeName) throws SQLException;
}
