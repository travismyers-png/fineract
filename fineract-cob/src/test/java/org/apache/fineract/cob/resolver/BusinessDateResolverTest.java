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
package org.apache.fineract.cob.resolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.apache.fineract.cob.COBConstant;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.item.ExecutionContext;

class BusinessDateResolverTest {

    @Test
    void resolve_stringBusinessDate_returnsCorrectLocalDate() {
        StepExecution stepExecution = createStepExecutionWithBusinessDate("2024-01-15");
        LocalDate result = BusinessDateResolver.resolve(stepExecution);
        assertEquals(LocalDate.of(2024, 1, 15), result);
    }

    @Test
    void resolve_localDateBusinessDate_returnsSameLocalDate() {
        LocalDate expected = LocalDate.of(2024, 6, 20);
        StepExecution stepExecution = createStepExecutionWithBusinessDate(expected);
        LocalDate result = BusinessDateResolver.resolve(stepExecution);
        assertEquals(expected, result);
    }

    @Test
    void resolve_nullBusinessDate_throwsIllegalStateException() {
        StepExecution stepExecution = createStepExecutionWithBusinessDate(null);
        assertThrows(IllegalStateException.class, () -> BusinessDateResolver.resolve(stepExecution));
    }

    @Test
    void resolve_unrecognizableType_throwsIllegalStateException() {
        StepExecution stepExecution = createStepExecutionWithBusinessDate(12345);
        assertThrows(IllegalStateException.class, () -> BusinessDateResolver.resolve(stepExecution));
    }

    private StepExecution createStepExecutionWithBusinessDate(Object businessDate) {
        JobExecution jobExecution = new JobExecution(1L);
        ExecutionContext executionContext = new ExecutionContext();
        if (businessDate != null) {
            executionContext.put(COBConstant.BUSINESS_DATE_PARAMETER_NAME, businessDate);
        }
        jobExecution.setExecutionContext(executionContext);
        StepExecution stepExecution = new StepExecution("testStep", jobExecution);
        return stepExecution;
    }
}
