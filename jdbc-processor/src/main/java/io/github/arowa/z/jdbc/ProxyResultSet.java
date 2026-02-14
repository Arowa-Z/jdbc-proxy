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

abstract class ProxyResultSet extends ProxyWrapper implements JdbcResultSet {
    final ResultSet delegate;
    final Statement statement;

    ProxyResultSet(ResultSet delegate, Statement statement) {
        super(delegate);
        this.delegate = delegate;
        this.statement = statement;
    }

    @Override
    public abstract long getId();

    @Override
    public abstract JdbcStatement getStatement() throws SQLException;

    @Event
    @Override
    public abstract boolean next() throws SQLException;

    @Event
    @Override
    public abstract void close() throws SQLException;

    @Override
    public abstract boolean wasNull() throws SQLException;

    @Override
    public abstract String getString(int columnIndex) throws SQLException;

    @Override
    public abstract boolean getBoolean(int columnIndex) throws SQLException;

    @Override
    public abstract byte getByte(int columnIndex) throws SQLException;

    @Override
    public abstract short getShort(int columnIndex) throws SQLException;

    @Override
    public abstract int getInt(int columnIndex) throws SQLException;

    @Override
    public abstract long getLong(int columnIndex) throws SQLException;

    @Override
    public abstract float getFloat(int columnIndex) throws SQLException;

    @Override
    public abstract double getDouble(int columnIndex) throws SQLException;

    @Deprecated
    @Override
    public abstract BigDecimal getBigDecimal(int columnIndex, int scale) throws SQLException;

    @Override
    public abstract byte[] getBytes(int columnIndex) throws SQLException;

    @Override
    public abstract Date getDate(int columnIndex) throws SQLException;

    @Override
    public abstract Time getTime(int columnIndex) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(int columnIndex) throws SQLException;

    @Override
    public abstract InputStream getAsciiStream(int columnIndex) throws SQLException;

    @Deprecated
    @Override
    public abstract InputStream getUnicodeStream(int columnIndex) throws SQLException;

    @Override
    public abstract InputStream getBinaryStream(int columnIndex) throws SQLException;

    @Override
    public abstract String getString(String columnLabel) throws SQLException;

    @Override
    public abstract boolean getBoolean(String columnLabel) throws SQLException;

    @Override
    public abstract byte getByte(String columnLabel) throws SQLException;

    @Override
    public abstract short getShort(String columnLabel) throws SQLException;

    @Override
    public abstract int getInt(String columnLabel) throws SQLException;

    @Override
    public abstract long getLong(String columnLabel) throws SQLException;

    @Override
    public abstract float getFloat(String columnLabel) throws SQLException;

    @Override
    public abstract double getDouble(String columnLabel) throws SQLException;

    @Deprecated
    @Override
    public abstract BigDecimal getBigDecimal(String columnLabel, int scale) throws SQLException;

    @Override
    public abstract byte[] getBytes(String columnLabel) throws SQLException;

    @Override
    public abstract Date getDate(String columnLabel) throws SQLException;

    @Override
    public abstract Time getTime(String columnLabel) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(String columnLabel) throws SQLException;

    @Override
    public abstract InputStream getAsciiStream(String columnLabel) throws SQLException;

    @Deprecated
    @Override
    public abstract InputStream getUnicodeStream(String columnLabel) throws SQLException;

    @Override
    public abstract InputStream getBinaryStream(String columnLabel) throws SQLException;

    @Override
    public abstract SQLWarning getWarnings() throws SQLException;

    @Event
    @Override
    public abstract void clearWarnings() throws SQLException;

    @Override
    public abstract String getCursorName() throws SQLException;

    @Override
    public abstract ResultSetMetaData getMetaData() throws SQLException;

    @Override
    public abstract Object getObject(int columnIndex) throws SQLException;

    @Override
    public abstract Object getObject(String columnLabel) throws SQLException;

    @Override
    public abstract int findColumn(String columnLabel) throws SQLException;

    @Override
    public abstract Reader getCharacterStream(int columnIndex) throws SQLException;

    @Override
    public abstract Reader getCharacterStream(String columnLabel) throws SQLException;

    @Override
    public abstract BigDecimal getBigDecimal(int columnIndex) throws SQLException;

    @Override
    public abstract BigDecimal getBigDecimal(String columnLabel) throws SQLException;

    @Override
    public abstract boolean isBeforeFirst() throws SQLException;

    @Override
    public abstract boolean isAfterLast() throws SQLException;

    @Override
    public abstract boolean isFirst() throws SQLException;

    @Override
    public abstract boolean isLast() throws SQLException;

    @Event
    @Override
    public abstract void beforeFirst() throws SQLException;

    @Event
    @Override
    public abstract void afterLast() throws SQLException;

    @Event
    @Override
    public abstract boolean first() throws SQLException;

    @Event
    @Override
    public abstract boolean last() throws SQLException;

    @Override
    public abstract int getRow() throws SQLException;

    @Event
    @Override
    public abstract boolean absolute(int row) throws SQLException;

    @Event
    @Override
    public abstract boolean relative(int rows) throws SQLException;

    @Event
    @Override
    public abstract boolean previous() throws SQLException;

    @Event
    @Override
    public abstract void setFetchDirection(int direction) throws SQLException;

    @Override
    public abstract int getFetchDirection() throws SQLException;

    @Event
    @Override
    public abstract void setFetchSize(int rows) throws SQLException;

    @Override
    public abstract int getFetchSize() throws SQLException;

    @Override
    public abstract int getType() throws SQLException;

    @Override
    public abstract int getConcurrency() throws SQLException;

    @Override
    public abstract boolean rowUpdated() throws SQLException;

    @Override
    public abstract boolean rowInserted() throws SQLException;

    @Override
    public abstract boolean rowDeleted() throws SQLException;

    @Event
    @Override
    public abstract void updateNull(int columnIndex) throws SQLException;

    @Event
    @Override
    public abstract void updateBoolean(int columnIndex, boolean x) throws SQLException;

    @Event
    @Override
    public abstract void updateByte(int columnIndex, byte x) throws SQLException;

    @Event
    @Override
    public abstract void updateShort(int columnIndex, short x) throws SQLException;

    @Event
    @Override
    public abstract void updateInt(int columnIndex, int x) throws SQLException;

    @Event
    @Override
    public abstract void updateLong(int columnIndex, long x) throws SQLException;

    @Event
    @Override
    public abstract void updateFloat(int columnIndex, float x) throws SQLException;

    @Event
    @Override
    public abstract void updateDouble(int columnIndex, double x) throws SQLException;

    @Event
    @Override
    public abstract void updateBigDecimal(int columnIndex, BigDecimal x) throws SQLException;

    @Event
    @Override
    public abstract void updateString(int columnIndex, String x) throws SQLException;

    @Event
    @Override
    public abstract void updateBytes(int columnIndex, byte[] x) throws SQLException;

    @Event
    @Override
    public abstract void updateDate(int columnIndex, Date x) throws SQLException;

    @Event
    @Override
    public abstract void updateTime(int columnIndex, Time x) throws SQLException;

    @Event
    @Override
    public abstract void updateTimestamp(int columnIndex, Timestamp x) throws SQLException;

    @Event
    @Override
    public abstract void updateAsciiStream(int columnIndex, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void updateBinaryStream(int columnIndex, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void updateCharacterStream(int columnIndex, Reader x, int length) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(int columnIndex, Object x, int scaleOrLength) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(int columnIndex, Object x) throws SQLException;

    @Event
    @Override
    public abstract void updateNull(String columnLabel) throws SQLException;

    @Event
    @Override
    public abstract void updateBoolean(String columnLabel, boolean x) throws SQLException;

    @Event
    @Override
    public abstract void updateByte(String columnLabel, byte x) throws SQLException;

    @Event
    @Override
    public abstract void updateShort(String columnLabel, short x) throws SQLException;

    @Event
    @Override
    public abstract void updateInt(String columnLabel, int x) throws SQLException;

    @Event
    @Override
    public abstract void updateLong(String columnLabel, long x) throws SQLException;

    @Event
    @Override
    public abstract void updateFloat(String columnLabel, float x) throws SQLException;

    @Event
    @Override
    public abstract void updateDouble(String columnLabel, double x) throws SQLException;

    @Event
    @Override
    public abstract void updateBigDecimal(String columnLabel, BigDecimal x) throws SQLException;

    @Event
    @Override
    public abstract void updateString(String columnLabel, String x) throws SQLException;

    @Event
    @Override
    public abstract void updateBytes(String columnLabel, byte[] x) throws SQLException;

    @Event
    @Override
    public abstract void updateDate(String columnLabel, Date x) throws SQLException;

    @Event
    @Override
    public abstract void updateTime(String columnLabel, Time x) throws SQLException;

    @Event
    @Override
    public abstract void updateTimestamp(String columnLabel, Timestamp x) throws SQLException;

    @Event
    @Override
    public abstract void updateAsciiStream(String columnLabel, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void updateBinaryStream(String columnLabel, InputStream x, int length) throws SQLException;

    @Event
    @Override
    public abstract void updateCharacterStream(String columnLabel, Reader reader, int length) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(String columnLabel, Object x, int scaleOrLength) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(String columnLabel, Object x) throws SQLException;

    @Event
    @Override
    public abstract void insertRow() throws SQLException;

    @Event
    @Override
    public abstract void updateRow() throws SQLException;

    @Event
    @Override
    public abstract void deleteRow() throws SQLException;

    @Event
    @Override
    public abstract void refreshRow() throws SQLException;

    @Event
    @Override
    public abstract void cancelRowUpdates() throws SQLException;

    @Event
    @Override
    public abstract void moveToInsertRow() throws SQLException;

    @Event
    @Override
    public abstract void moveToCurrentRow() throws SQLException;

    @Override
    public abstract Object getObject(int columnIndex, Map<String, Class<?>> map) throws SQLException;

    @Override
    public abstract Ref getRef(int columnIndex) throws SQLException;

    @Override
    public abstract Blob getBlob(int columnIndex) throws SQLException;

    @Override
    public abstract Clob getClob(int columnIndex) throws SQLException;

    @Override
    public abstract Array getArray(int columnIndex) throws SQLException;

    @Override
    public abstract Object getObject(String columnLabel, Map<String, Class<?>> map) throws SQLException;

    @Override
    public abstract Ref getRef(String columnLabel) throws SQLException;

    @Override
    public abstract Blob getBlob(String columnLabel) throws SQLException;

    @Override
    public abstract Clob getClob(String columnLabel) throws SQLException;

    @Override
    public abstract Array getArray(String columnLabel) throws SQLException;

    @Override
    public abstract Date getDate(int columnIndex, Calendar cal) throws SQLException;

    @Override
    public abstract Date getDate(String columnLabel, Calendar cal) throws SQLException;

    @Override
    public abstract Time getTime(int columnIndex, Calendar cal) throws SQLException;

    @Override
    public abstract Time getTime(String columnLabel, Calendar cal) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(int columnIndex, Calendar cal) throws SQLException;

    @Override
    public abstract Timestamp getTimestamp(String columnLabel, Calendar cal) throws SQLException;

    @Override
    public abstract URL getURL(int columnIndex) throws SQLException;

    @Override
    public abstract URL getURL(String columnLabel) throws SQLException;

    @Event
    @Override
    public abstract void updateRef(int columnIndex, Ref x) throws SQLException;

    @Event
    @Override
    public abstract void updateRef(String columnLabel, Ref x) throws SQLException;

    @Event
    @Override
    public abstract void updateBlob(int columnIndex, Blob x) throws SQLException;

    @Event
    @Override
    public abstract void updateBlob(String columnLabel, Blob x) throws SQLException;

    @Event
    @Override
    public abstract void updateClob(int columnIndex, Clob x) throws SQLException;

    @Event
    @Override
    public abstract void updateClob(String columnLabel, Clob x) throws SQLException;

    @Event
    @Override
    public abstract void updateArray(int columnIndex, Array x) throws SQLException;

    @Event
    @Override
    public abstract void updateArray(String columnLabel, Array x) throws SQLException;

    @Override
    public abstract RowId getRowId(int columnIndex) throws SQLException;

    @Override
    public abstract RowId getRowId(String columnLabel) throws SQLException;

    @Event
    @Override
    public abstract void updateRowId(int columnIndex, RowId x) throws SQLException;

    @Event
    @Override
    public abstract void updateRowId(String columnLabel, RowId x) throws SQLException;

    @Override
    public abstract int getHoldability() throws SQLException;

    @Override
    public abstract boolean isClosed() throws SQLException;

    @Event
    @Override
    public abstract void updateNString(int columnIndex, String nString) throws SQLException;

    @Event
    @Override
    public abstract void updateNString(String columnLabel, String nString) throws SQLException;

    @Event
    @Override
    public abstract void updateNClob(int columnIndex, NClob nClob) throws SQLException;

    @Event
    @Override
    public abstract void updateNClob(String columnLabel, NClob nClob) throws SQLException;

    @Override
    public abstract NClob getNClob(int columnIndex) throws SQLException;

    @Override
    public abstract NClob getNClob(String columnLabel) throws SQLException;

    @Override
    public abstract SQLXML getSQLXML(int columnIndex) throws SQLException;

    @Override
    public abstract SQLXML getSQLXML(String columnLabel) throws SQLException;

    @Event
    @Override
    public abstract void updateSQLXML(int columnIndex, SQLXML xmlObject) throws SQLException;

    @Event
    @Override
    public abstract void updateSQLXML(String columnLabel, SQLXML xmlObject) throws SQLException;

    @Override
    public abstract String getNString(int columnIndex) throws SQLException;

    @Override
    public abstract String getNString(String columnLabel) throws SQLException;

    @Override
    public abstract Reader getNCharacterStream(int columnIndex) throws SQLException;

    @Override
    public abstract Reader getNCharacterStream(String columnLabel) throws SQLException;

    @Event
    @Override
    public abstract void updateNCharacterStream(int columnIndex, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateNCharacterStream(String columnLabel, Reader reader, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateAsciiStream(int columnIndex, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateBinaryStream(int columnIndex, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateCharacterStream(int columnIndex, Reader x, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateAsciiStream(String columnLabel, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateBinaryStream(String columnLabel, InputStream x, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateCharacterStream(String columnLabel, Reader reader, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateBlob(int columnIndex, InputStream inputStream, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateBlob(String columnLabel, InputStream inputStream, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateClob(int columnIndex, Reader reader, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateClob(String columnLabel, Reader reader, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateNClob(int columnIndex, Reader reader, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateNClob(String columnLabel, Reader reader, long length) throws SQLException;

    @Event
    @Override
    public abstract void updateNCharacterStream(int columnIndex, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void updateNCharacterStream(String columnLabel, Reader reader) throws SQLException;

    @Event
    @Override
    public abstract void updateAsciiStream(int columnIndex, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void updateBinaryStream(int columnIndex, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void updateCharacterStream(int columnIndex, Reader x) throws SQLException;

    @Event
    @Override
    public abstract void updateAsciiStream(String columnLabel, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void updateBinaryStream(String columnLabel, InputStream x) throws SQLException;

    @Event
    @Override
    public abstract void updateCharacterStream(String columnLabel, Reader reader) throws SQLException;

    @Event
    @Override
    public abstract void updateBlob(int columnIndex, InputStream inputStream) throws SQLException;

    @Event
    @Override
    public abstract void updateBlob(String columnLabel, InputStream inputStream) throws SQLException;

    @Event
    @Override
    public abstract void updateClob(int columnIndex, Reader reader) throws SQLException;

    @Event
    @Override
    public abstract void updateClob(String columnLabel, Reader reader) throws SQLException;

    @Event
    @Override
    public abstract void updateNClob(int columnIndex, Reader reader) throws SQLException;

    @Event
    @Override
    public abstract void updateNClob(String columnLabel, Reader reader) throws SQLException;

    @Override
    public abstract <T> T getObject(int columnIndex, Class<T> type) throws SQLException;

    @Override
    public abstract <T> T getObject(String columnLabel, Class<T> type) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(int columnIndex, Object x, SQLType targetSqlType, int scaleOrLength) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(String columnLabel, Object x, SQLType targetSqlType, int scaleOrLength) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(int columnIndex, Object x, SQLType targetSqlType) throws SQLException;

    @Event
    @Override
    public abstract void updateObject(String columnLabel, Object x, SQLType targetSqlType) throws SQLException;
}
