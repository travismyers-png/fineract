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
package org.apache.fineract.portfolio.tax.serialization;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.fineract.infrastructure.core.exception.InvalidJsonException;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.exception.UnsupportedParameterException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.junit.jupiter.api.Test;
import org.springframework.lang.NonNull;

class TaxValidatorTest {

    private final FromJsonHelper fromJsonHelper = new FromJsonHelper();
    private final TaxValidator underTest = new TaxValidator(fromJsonHelper);

    // --- validateForTaxComponentCreate tests ---

    @Test
    void validateForTaxComponentCreate_blankJson_throwsInvalidJsonException() {
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxComponentCreate(null));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxComponentCreate(""));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxComponentCreate("   "));
    }

    @Test
    void validateForTaxComponentCreate_validJsonWithNameAndPercentage_passesValidation() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "VAT");
        map.put("percentage", BigDecimal.valueOf(15));
        map.put("locale", "en");
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForTaxComponentCreate(json));
    }

    @Test
    void validateForTaxComponentCreate_missingName_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("percentage", BigDecimal.valueOf(15));
        map.put("locale", "en");
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxComponentCreate(json));
    }

    @Test
    void validateForTaxComponentCreate_missingPercentage_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "VAT");
        map.put("locale", "en");
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxComponentCreate(json));
    }

    @Test
    void validateForTaxComponentCreate_percentageGreaterThan100_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "VAT");
        map.put("percentage", BigDecimal.valueOf(101));
        map.put("locale", "en");
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxComponentCreate(json));
    }

    @Test
    void validateForTaxComponentCreate_percentageZero_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "VAT");
        map.put("percentage", BigDecimal.ZERO);
        map.put("locale", "en");
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxComponentCreate(json));
    }

    @Test
    void validateForTaxComponentCreate_validDebitAccountTypeAndId_passesValidation() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "VAT");
        map.put("percentage", BigDecimal.valueOf(10));
        map.put("locale", "en");
        map.put("debitAccountType", 1); // ASSET
        map.put("debitAccountId", 1L);
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForTaxComponentCreate(json));
    }

    @Test
    void validateForTaxComponentCreate_debitAccountTypeWithoutDebitAccountId_throwsValidationError() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "VAT");
        map.put("percentage", BigDecimal.valueOf(10));
        map.put("locale", "en");
        map.put("debitAccountType", 1);
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxComponentCreate(json));
    }

    @Test
    void validateForTaxComponentCreate_unsupportedParameters_throwsValidationError() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "VAT");
        map.put("percentage", BigDecimal.valueOf(10));
        map.put("locale", "en");
        map.put("unsupportedField", "value");
        String json = createJsonCommand(map);
        assertThrows(UnsupportedParameterException.class, () -> underTest.validateForTaxComponentCreate(json));
    }

    // --- validateForTaxComponentUpdate tests ---

    @Test
    void validateForTaxComponentUpdate_blankJson_throwsInvalidJsonException() {
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxComponentUpdate(null));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxComponentUpdate(""));
    }

    @Test
    void validateForTaxComponentUpdate_validPartialUpdate_passesValidation() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Updated VAT");
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForTaxComponentUpdate(json));
    }

    @Test
    void validateForTaxComponentUpdate_percentageGreaterThan100_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("percentage", BigDecimal.valueOf(150));
        map.put("locale", "en");
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxComponentUpdate(json));
    }

    // --- validateForTaxGroupCreate tests ---

    @Test
    void validateForTaxGroupCreate_blankJson_throwsInvalidJsonException() {
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxGroupCreate(null));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxGroupCreate(""));
    }

    @Test
    void validateForTaxGroupCreate_validJsonWithNameAndTaxComponents_passesValidation() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Tax Group 1");
        List<Map<String, Object>> taxComponents = new ArrayList<>();
        Map<String, Object> component = new HashMap<>();
        component.put("taxComponentId", 1L);
        taxComponents.add(component);
        map.put("taxComponents", taxComponents);
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForTaxGroupCreate(json));
    }

    @Test
    void validateForTaxGroupCreate_missingName_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        List<Map<String, Object>> taxComponents = new ArrayList<>();
        Map<String, Object> component = new HashMap<>();
        component.put("taxComponentId", 1L);
        taxComponents.add(component);
        map.put("taxComponents", taxComponents);
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxGroupCreate(json));
    }

    @Test
    void validateForTaxGroupCreate_emptyTaxComponentsArray_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Tax Group 1");
        List<Map<String, Object>> taxComponents = new ArrayList<>();
        map.put("taxComponents", taxComponents);
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxGroupCreate(json));
    }

    @Test
    void validateForTaxGroupCreate_taxComponentWithoutTaxComponentId_throwsPlatformApiDataValidationException()
            throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Tax Group 1");
        List<Map<String, Object>> taxComponents = new ArrayList<>();
        Map<String, Object> component = new HashMap<>();
        component.put("startDate", "01 January 2024");
        taxComponents.add(component);
        map.put("taxComponents", taxComponents);
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForTaxGroupCreate(json));
    }

    // --- validateForTaxGroupUpdate tests ---

    @Test
    void validateForTaxGroupUpdate_blankJson_throwsInvalidJsonException() {
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxGroupUpdate(null));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForTaxGroupUpdate(""));
    }

    @Test
    void validateForTaxGroupUpdate_validPartialUpdate_passesValidation() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Updated Tax Group");
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForTaxGroupUpdate(json));
    }

    // --- helper methods ---

    @NonNull
    private String createJsonCommand(Map<String, Object> jsonMap) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonMap);
    }
}
