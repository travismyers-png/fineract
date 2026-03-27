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
package org.apache.fineract.portfolio.floatingrates.serialization;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.exception.UnsupportedParameterException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.apache.fineract.portfolio.floatingrates.domain.FloatingRate;
import org.apache.fineract.portfolio.floatingrates.domain.FloatingRateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.lang.NonNull;

@ExtendWith(MockitoExtension.class)
class FloatingRateDataValidatorTest {

    private final FromJsonHelper fromJsonHelper = new FromJsonHelper();

    @Mock
    private FloatingRateRepository floatingRateRepository;

    @Test
    void validateForCreate_validJson_passesValidation() throws JsonProcessingException {
        FloatingRateDataValidator underTest = new FloatingRateDataValidator(fromJsonHelper, floatingRateRepository);
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Standard Rate");
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_missingName_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        FloatingRateDataValidator underTest = new FloatingRateDataValidator(fromJsonHelper, floatingRateRepository);
        Map<String, Object> map = new HashMap<>();
        map.put("isActive", true);
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_unsupportedParameter_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        FloatingRateDataValidator underTest = new FloatingRateDataValidator(fromJsonHelper, floatingRateRepository);
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Standard Rate");
        map.put("unsupportedParam", "value");
        String json = createJsonCommand(map);
        assertThrows(UnsupportedParameterException.class, () -> underTest.validateForCreate(json));
    }

    @Test
    void validateForUpdate_validJson_passesValidation() throws JsonProcessingException {
        FloatingRateDataValidator underTest = new FloatingRateDataValidator(fromJsonHelper, floatingRateRepository);
        FloatingRate existingRate = org.mockito.Mockito.mock(FloatingRate.class);
        when(existingRate.isBaseLendingRate()).thenReturn(false);
        when(existingRate.isActive()).thenReturn(true);
        when(floatingRateRepository.retrieveBaseLendingRate()).thenReturn(null);

        Map<String, Object> map = new HashMap<>();
        map.put("name", "Updated Rate");
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForUpdate(json, existingRate));
    }

    @Test
    void validateForUpdate_blankName_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        FloatingRateDataValidator underTest = new FloatingRateDataValidator(fromJsonHelper, floatingRateRepository);
        FloatingRate existingRate = org.mockito.Mockito.mock(FloatingRate.class);
        when(existingRate.isBaseLendingRate()).thenReturn(false);
        when(existingRate.isActive()).thenReturn(true);
        when(floatingRateRepository.retrieveBaseLendingRate()).thenReturn(null);

        Map<String, Object> map = new HashMap<>();
        map.put("name", "");
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForUpdate(json, existingRate));
    }

    // --- helper methods ---

    @NonNull
    private String createJsonCommand(Map<String, Object> jsonMap) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonMap);
    }
}
