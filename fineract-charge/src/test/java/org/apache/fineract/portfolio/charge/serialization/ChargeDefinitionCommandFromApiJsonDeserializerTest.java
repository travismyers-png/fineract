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
package org.apache.fineract.portfolio.charge.serialization;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.apache.fineract.infrastructure.core.exception.InvalidJsonException;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.exception.UnsupportedParameterException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.junit.jupiter.api.Test;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

class ChargeDefinitionCommandFromApiJsonDeserializerTest {

    private final FromJsonHelper fromJsonHelper = new FromJsonHelper();
    private final ChargeDefinitionCommandFromApiJsonDeserializer underTest = new ChargeDefinitionCommandFromApiJsonDeserializer(
            fromJsonHelper);

    // --- validateForCreate tests ---

    @Test
    void validateForCreate_blankJson_throwsInvalidJsonException() {
        assertThrows(InvalidJsonException.class, () -> underTest.validateForCreate(null));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForCreate(""));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForCreate("   "));
    }

    @Test
    void validateForCreate_validLoanChargeJson_passesValidation() throws JsonProcessingException {
        String json = loanChargeJson("Test Charge", BigDecimal.valueOf(100), "en", "USD", 1, 1, 1, 0);
        assertDoesNotThrow(() -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_missingName_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        String json = loanChargeJson(null, BigDecimal.valueOf(100), "en", "USD", 1, 1, 1, 0);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_missingAmount_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        String json = loanChargeJson("Test Charge", null, "en", "USD", 1, 1, 1, 0);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_missingChargeAppliesTo_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Test Charge");
        map.put("amount", BigDecimal.valueOf(100));
        map.put("locale", "en");
        map.put("currencyCode", "USD");
        map.put("chargeTimeType", 1);
        map.put("chargeCalculationType", 1);
        map.put("chargePaymentMode", 0);
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_invalidChargeAppliesTo_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        String json = loanChargeJson("Test Charge", BigDecimal.valueOf(100), "en", "USD", 99, 1, 1, 0);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_validSavingsChargeJson_passesValidation() throws JsonProcessingException {
        // chargeAppliesTo=2 is savings, chargeTimeType=2 (SPECIFIED_DUE_DATE), chargeCalculationType=1 (flat)
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Savings Charge");
        map.put("amount", BigDecimal.valueOf(50));
        map.put("locale", "en");
        map.put("currencyCode", "USD");
        map.put("chargeAppliesTo", 2);
        map.put("chargeTimeType", 2);
        map.put("chargeCalculationType", 1);
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_validClientChargeJson_passesValidation() throws JsonProcessingException {
        // chargeAppliesTo=3 is client, chargeTimeType=2 (SPECIFIED_DUE_DATE), chargeCalculationType=1 (flat)
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Client Charge");
        map.put("amount", BigDecimal.valueOf(25));
        map.put("locale", "en");
        map.put("currencyCode", "USD");
        map.put("chargeAppliesTo", 3);
        map.put("chargeTimeType", 2);
        map.put("chargeCalculationType", 1);
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForCreate(json));
    }

    @Test
    void validateForCreate_unsupportedParameter_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Test Charge");
        map.put("amount", BigDecimal.valueOf(100));
        map.put("locale", "en");
        map.put("currencyCode", "USD");
        map.put("chargeAppliesTo", 1);
        map.put("chargeTimeType", 1);
        map.put("chargeCalculationType", 1);
        map.put("chargePaymentMode", 0);
        map.put("unsupportedParam", "value");
        String json = createJsonCommand(map);
        assertThrows(UnsupportedParameterException.class, () -> underTest.validateForCreate(json));
    }

    // --- validateForUpdate tests ---

    @Test
    void validateForUpdate_blankJson_throwsInvalidJsonException() {
        assertThrows(InvalidJsonException.class, () -> underTest.validateForUpdate(null));
        assertThrows(InvalidJsonException.class, () -> underTest.validateForUpdate(""));
    }

    @Test
    void validateForUpdate_validPartialUpdateJson_passesValidation() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Updated Name");
        String json = createJsonCommand(map);
        assertDoesNotThrow(() -> underTest.validateForUpdate(json));
    }

    @Test
    void validateForUpdate_nameExceeding100Chars_throwsPlatformApiDataValidationException() throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "A".repeat(101));
        String json = createJsonCommand(map);
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateForUpdate(json));
    }

    // --- validateChargeTimeNCalculationType tests ---

    @Test
    void validateChargeTimeNCalculationType_trancheDisbursementWithPercentOfDisbursement_passesValidation() {
        // ChargeTimeType.TRANCHE_DISBURSEMENT = 12, ChargeCalculationType.PERCENT_OF_DISBURSEMENT_AMOUNT = 5
        assertDoesNotThrow(() -> underTest.validateChargeTimeNCalculationType(12, 5));
    }

    @Test
    void validateChargeTimeNCalculationType_nonTrancheDisbursementWithPercentOfDisbursement_throwsValidationError() {
        // chargeTimeType=1 (non-tranche), chargeCalculationType=5 (PERCENT_OF_DISBURSEMENT_AMOUNT)
        assertThrows(PlatformApiDataValidationException.class, () -> underTest.validateChargeTimeNCalculationType(1, 5));
    }

    // --- helper methods ---

    @NonNull
    private String loanChargeJson(@Nullable String name, @Nullable BigDecimal amount, @Nullable String locale,
            @Nullable String currencyCode, @Nullable Integer chargeAppliesTo, @Nullable Integer chargeTimeType,
            @Nullable Integer chargeCalculationType, @Nullable Integer chargePaymentMode) throws JsonProcessingException {
        Map<String, Object> map = new HashMap<>();
        Optional.ofNullable(name).ifPresent(n -> map.put("name", n));
        Optional.ofNullable(amount).ifPresent(a -> map.put("amount", a));
        Optional.ofNullable(locale).ifPresent(l -> map.put("locale", l));
        Optional.ofNullable(currencyCode).ifPresent(c -> map.put("currencyCode", c));
        Optional.ofNullable(chargeAppliesTo).ifPresent(ca -> map.put("chargeAppliesTo", ca));
        Optional.ofNullable(chargeTimeType).ifPresent(ct -> map.put("chargeTimeType", ct));
        Optional.ofNullable(chargeCalculationType).ifPresent(cc -> map.put("chargeCalculationType", cc));
        Optional.ofNullable(chargePaymentMode).ifPresent(cp -> map.put("chargePaymentMode", cp));
        return createJsonCommand(map);
    }

    @NonNull
    private String createJsonCommand(Map<String, Object> jsonMap) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonMap);
    }
}
