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
package org.apache.fineract.cob;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.TreeMap;
import org.apache.fineract.cob.domain.BatchBusinessStepRepository;
import org.apache.fineract.cob.exceptions.BusinessStepException;
import org.apache.fineract.cob.service.ReloaderService;
import org.apache.fineract.infrastructure.configuration.domain.ConfigurationDomainService;
import org.apache.fineract.infrastructure.core.domain.AbstractPersistableCustom;
import org.apache.fineract.infrastructure.event.business.service.BusinessEventNotifierService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.context.ApplicationContext;

@ExtendWith(MockitoExtension.class)
class COBBusinessStepServiceImplTest {

    @Mock
    private BatchBusinessStepRepository batchBusinessStepRepository;

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private ListableBeanFactory beanFactory;

    @Mock
    private BusinessEventNotifierService businessEventNotifierService;

    @Mock
    private ConfigurationDomainService configurationDomainService;

    @Mock
    private ReloaderService reloaderService;

    @InjectMocks
    private COBBusinessStepServiceImpl underTest;

    @Test
    void run_nullExecutionMap_throwsBusinessStepException() {
        TestEntity item = new TestEntity();
        assertThrows(BusinessStepException.class, () -> underTest.run(null, item));
    }

    @Test
    void run_emptyExecutionMap_throwsBusinessStepException() {
        TestEntity item = new TestEntity();
        TreeMap<Long, String> executionMap = new TreeMap<>();
        assertThrows(BusinessStepException.class, () -> underTest.run(executionMap, item));
    }

    @SuppressWarnings("unchecked")
    @Test
    void run_validExecutionMap_callsBusinessStepExecute() {
        TestEntity item = new TestEntity();
        TreeMap<Long, String> executionMap = new TreeMap<>();
        executionMap.put(1L, "testStep");

        when(configurationDomainService.isCOBBulkEventEnabled()).thenReturn(false);

        COBBusinessStep<TestEntity> mockStep = org.mockito.Mockito.mock(COBBusinessStep.class);
        when(applicationContext.getBean("testStep")).thenReturn(mockStep);
        when(reloaderService.reload(any())).thenReturn(item);
        when(mockStep.execute(item)).thenReturn(item);

        TestEntity result = underTest.run(executionMap, item);

        assertNotNull(result);
        assertEquals(item, result);
        verify(mockStep).execute(item);
    }

    @SuppressWarnings("unchecked")
    @Test
    void run_bulkEventEnabled_startsAndStopsEventRecording() {
        TestEntity item = new TestEntity();
        TreeMap<Long, String> executionMap = new TreeMap<>();
        executionMap.put(1L, "testStep");

        when(configurationDomainService.isCOBBulkEventEnabled()).thenReturn(true);

        COBBusinessStep<TestEntity> mockStep = org.mockito.Mockito.mock(COBBusinessStep.class);
        when(applicationContext.getBean("testStep")).thenReturn(mockStep);
        when(reloaderService.reload(any())).thenReturn(item);
        when(mockStep.execute(item)).thenReturn(item);

        underTest.run(executionMap, item);

        verify(businessEventNotifierService).startExternalEventRecording();
        verify(businessEventNotifierService).stopExternalEventRecording();
    }

    @SuppressWarnings("unchecked")
    @Test
    void run_businessStepThrowsException_wrapsInBusinessStepExceptionAndResetsRecording() {
        TestEntity item = new TestEntity();
        TreeMap<Long, String> executionMap = new TreeMap<>();
        executionMap.put(1L, "failingStep");

        when(configurationDomainService.isCOBBulkEventEnabled()).thenReturn(true);

        COBBusinessStep<TestEntity> mockStep = org.mockito.Mockito.mock(COBBusinessStep.class);
        when(applicationContext.getBean("failingStep")).thenReturn(mockStep);
        when(reloaderService.reload(any())).thenReturn(item);
        when(mockStep.execute(item)).thenThrow(new RuntimeException("step failed"));

        assertThrows(BusinessStepException.class, () -> underTest.run(executionMap, item));

        verify(businessEventNotifierService).startExternalEventRecording();
        verify(businessEventNotifierService).resetEventRecording();
        verify(businessEventNotifierService, never()).stopExternalEventRecording();
    }

    private static class TestEntity extends AbstractPersistableCustom<Long> {

    }
}
