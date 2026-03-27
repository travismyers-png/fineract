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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.fineract.cob.COBConstant;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.item.ExecutionContext;

class CatchUpFlagResolverTest {

    @Test
    void resolve_stringTrue_returnsTrue() {
        StepExecution stepExecution = createStepExecutionWithCatchUpFlag("true");
        assertTrue(CatchUpFlagResolver.resolve(stepExecution));
    }

    @Test
    void resolve_stringFalse_returnsFalse() {
        StepExecution stepExecution = createStepExecutionWithCatchUpFlag("false");
        assertFalse(CatchUpFlagResolver.resolve(stepExecution));
    }

    @Test
    void resolve_booleanTrue_returnsTrue() {
        StepExecution stepExecution = createStepExecutionWithCatchUpFlag(Boolean.TRUE);
        assertTrue(CatchUpFlagResolver.resolve(stepExecution));
    }

    @Test
    void resolve_booleanFalse_returnsFalse() {
        StepExecution stepExecution = createStepExecutionWithCatchUpFlag(Boolean.FALSE);
        assertFalse(CatchUpFlagResolver.resolve(stepExecution));
    }

    @Test
    void resolve_null_returnsFalse() {
        StepExecution stepExecution = createStepExecutionWithCatchUpFlag(null);
        assertFalse(CatchUpFlagResolver.resolve(stepExecution));
    }

    @Test
    void resolve_unrecognizableType_throwsIllegalStateException() {
        StepExecution stepExecution = createStepExecutionWithCatchUpFlag(12345);
        assertThrows(IllegalStateException.class, () -> CatchUpFlagResolver.resolve(stepExecution));
    }

    private StepExecution createStepExecutionWithCatchUpFlag(Object catchUpFlag) {
        JobExecution jobExecution = new JobExecution(1L);
        ExecutionContext executionContext = new ExecutionContext();
        if (catchUpFlag != null) {
            executionContext.put(COBConstant.IS_CATCH_UP_PARAMETER_NAME, catchUpFlag);
        }
        jobExecution.setExecutionContext(executionContext);
        StepExecution stepExecution = new StepExecution("testStep", jobExecution);
        return stepExecution;
    }
}
