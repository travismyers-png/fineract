/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.fineract.infrastructure.security.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.Set;
import org.apache.fineract.infrastructure.core.service.database.DatabaseTypeResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SqlInjectionPreventerServiceImplTest {

    @Mock
    private DatabaseTypeResolver databaseTypeResolver;

    @InjectMocks
    private SqlInjectionPreventerServiceImpl underTest;

    // --- encodeSql tests ---

    @Test
    void encodeSql_nullInput_returnsNULL() {
        assertEquals("NULL", underTest.encodeSql(null));
    }

    @Test
    void encodeSql_mysql_escapesSingleQuote() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\'", underTest.encodeSql("'"));
    }

    @Test
    void encodeSql_mysql_escapesDoubleQuote() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\\"", underTest.encodeSql("\""));
    }

    @Test
    void encodeSql_mysql_escapesBackslash() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\\\", underTest.encodeSql("\\"));
    }

    @Test
    void encodeSql_mysql_escapesNullByte() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\0", underTest.encodeSql("\0"));
    }

    @Test
    void encodeSql_mysql_escapesNewline() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\n", underTest.encodeSql("\n"));
    }

    @Test
    void encodeSql_mysql_escapesCarriageReturn() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\r", underTest.encodeSql("\r"));
    }

    @Test
    void encodeSql_mysql_escapesTab() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\t", underTest.encodeSql("\t"));
    }

    @Test
    void encodeSql_mysql_escapesAscii26() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("\\Z", underTest.encodeSql("\032"));
    }

    @Test
    void encodeSql_mysql_normalStringPassesThrough() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("hello world", underTest.encodeSql("hello world"));
    }

    @Test
    void encodeSql_postgresql_delegatesToUtils() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String result = underTest.encodeSql("test'value");
        assertEquals("test''value", result);
    }

    @Test
    void encodeSql_unknownDatabase_returnsInputUnchanged() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertEquals("some input", underTest.encodeSql("some input"));
    }

    // --- quoteIdentifier(String) tests ---

    @Test
    void quoteIdentifier_blankIdentifier_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> underTest.quoteIdentifier(""));
    }

    @Test
    void quoteIdentifier_nullIdentifier_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> underTest.quoteIdentifier((String) null));
    }

    @Test
    void quoteIdentifier_invalidFormat_startsWithDigit_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> underTest.quoteIdentifier("1abc"));
    }

    @Test
    void quoteIdentifier_invalidFormat_containsHyphen_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> underTest.quoteIdentifier("a-b"));
    }

    @Test
    void quoteIdentifier_invalidFormat_containsSpace_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> underTest.quoteIdentifier("a b"));
    }

    @Test
    void quoteIdentifier_mysql_returnsBacktickQuoted() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("`my_table`", underTest.quoteIdentifier("my_table"));
    }

    @Test
    void quoteIdentifier_postgresql_returnsDoubleQuoteQuoted() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("\"my_table\"", underTest.quoteIdentifier("my_table"));
    }

    @Test
    void quoteIdentifier_unknownDatabase_returnsIdentifierAsIs() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertEquals("my_table", underTest.quoteIdentifier("my_table"));
    }

    // --- quoteIdentifier(String, Set<String>) tests ---

    @Test
    void quoteIdentifier_notInWhitelist_throwsIllegalArgumentException() {
        Set<String> allowedValues = new HashSet<>();
        allowedValues.add("allowed_col");
        assertThrows(IllegalArgumentException.class, () -> underTest.quoteIdentifier("not_allowed", allowedValues));
    }

    @Test
    void quoteIdentifier_inWhitelist_delegatesToQuoteIdentifier() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        Set<String> allowedValues = new HashSet<>();
        allowedValues.add("my_col");
        assertEquals("`my_col`", underTest.quoteIdentifier("my_col", allowedValues));
    }

    @Test
    void quoteIdentifier_nullAllowedValues_stillWorks() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("`my_col`", underTest.quoteIdentifier("my_col", null));
    }
}
