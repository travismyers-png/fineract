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
package org.apache.fineract.cob.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import org.apache.fineract.cob.data.BusinessStep;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.exception.InvalidJsonException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BusinessStepConfigDataParserTest {

    private final FromJsonHelper fromJsonHelper = new FromJsonHelper();
    private final BusinessStepConfigDataParser underTest = new BusinessStepConfigDataParser(fromJsonHelper);

    @Mock
    private JsonCommand jsonCommand;

    @Test
    void parseUpdate_validJson_returnsBusinessSteps() {
        String json = "{\"businessSteps\":[{\"stepName\":\"APPLY_CHARGE\",\"order\":1},{\"stepName\":\"APPLY_PENALTY\",\"order\":2}]}";
        when(jsonCommand.json()).thenReturn(json);

        List<BusinessStep> result = underTest.parseUpdate(jsonCommand);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("APPLY_CHARGE", result.get(0).getStepName());
        assertEquals(1L, result.get(0).getOrder());
        assertEquals("APPLY_PENALTY", result.get(1).getStepName());
        assertEquals(2L, result.get(1).getOrder());
    }

    @Test
    void parseUpdate_blankJson_throwsInvalidJsonException() {
        when(jsonCommand.json()).thenReturn("");
        assertThrows(InvalidJsonException.class, () -> underTest.parseUpdate(jsonCommand));
    }

    @Test
    void parseUpdate_nullJson_throwsInvalidJsonException() {
        when(jsonCommand.json()).thenReturn(null);
        assertThrows(InvalidJsonException.class, () -> underTest.parseUpdate(jsonCommand));
    }

    @Test
    void parseUpdate_singleBusinessStep_returnsOneStep() {
        String json = "{\"businessSteps\":[{\"stepName\":\"LOAN_DELINQUENCY\",\"order\":1}]}";
        when(jsonCommand.json()).thenReturn(json);

        List<BusinessStep> result = underTest.parseUpdate(jsonCommand);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("LOAN_DELINQUENCY", result.get(0).getStepName());
        assertEquals(1L, result.get(0).getOrder());
    }
}
