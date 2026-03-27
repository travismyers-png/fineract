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
package org.apache.fineract.accounting.journalentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.fineract.accounting.glaccount.domain.GLAccountType;
import org.apache.fineract.accounting.journalentry.domain.JournalEntryType;
import org.apache.fineract.infrastructure.core.data.EnumOptionData;
import org.apache.fineract.organisation.monetary.data.CurrencyData;
import org.apache.fineract.portfolio.PortfolioProductType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class JournalEntryMapperTest {

    private JournalEntryMapper underTest;

    @BeforeEach
    void setUp() {
        underTest = Mappers.getMapper(JournalEntryMapper.class);
    }

    @Test
    void mapEntityType_integer_returnsCorrectPortfolioProductType() {
        PortfolioProductType result = underTest.mapEntityType(1);
        assertNotNull(result);
        assertEquals(PortfolioProductType.LOAN, result);
    }

    @Test
    void mapGlAccountType_integer_returnsCorrectGLAccountType() {
        GLAccountType result = underTest.mapGlAccountType(1);
        assertNotNull(result);
        assertEquals(GLAccountType.ASSET, result);
    }

    @Test
    void mapJournalEntryType_integer_returnsCorrectJournalEntryType() {
        JournalEntryType result = underTest.mapJournalEntryType(1);
        assertNotNull(result);
        assertEquals(JournalEntryType.CREDIT, result);
    }

    @Test
    void mapCurrency_string_returnsCurrencyDataWithCorrectCode() {
        CurrencyData result = underTest.mapCurrency("USD");
        assertNotNull(result);
        assertEquals("USD", result.getCode());
    }

    @Test
    void mapGlAccountType_glAccountType_returnsCorrectEnumOptionData() {
        EnumOptionData result = underTest.mapGlAccountType(GLAccountType.ASSET);
        assertNotNull(result);
        assertEquals((long) GLAccountType.ASSET.getValue(), result.getId());
        assertEquals(GLAccountType.ASSET.getCode(), result.getCode());
    }

    @Test
    void mapJournalEntryType_journalEntryType_returnsCorrectEnumOptionData() {
        EnumOptionData result = underTest.mapJournalEntryType(JournalEntryType.CREDIT);
        assertNotNull(result);
        assertEquals((long) JournalEntryType.CREDIT.getValue(), result.getId());
        assertEquals(JournalEntryType.CREDIT.getCode(), result.getCode());
    }

    @Test
    void mapEntityType_portfolioProductType_returnsCorrectEnumOptionData() {
        EnumOptionData result = underTest.mapEntityType(PortfolioProductType.LOAN);
        assertNotNull(result);
        assertEquals((long) PortfolioProductType.LOAN.getValue(), result.getId());
        assertEquals(PortfolioProductType.LOAN.getCode(), result.getCode());
    }
}
