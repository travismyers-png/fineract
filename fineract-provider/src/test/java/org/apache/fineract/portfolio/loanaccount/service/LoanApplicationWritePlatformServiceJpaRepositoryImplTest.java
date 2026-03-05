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
package org.apache.fineract.portfolio.loanaccount.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.apache.fineract.infrastructure.dataqueries.service.EntityDatatableChecksWritePlatformService;
import org.apache.fineract.infrastructure.event.business.domain.loan.LoanApprovedBusinessEvent;
import org.apache.fineract.infrastructure.event.business.domain.loan.LoanRejectedBusinessEvent;
import org.apache.fineract.infrastructure.event.business.domain.loan.LoanUndoApprovalBusinessEvent;
import org.apache.fineract.infrastructure.event.business.domain.loan.LoanWithdrawnByApplicantBusinessEvent;
import org.apache.fineract.infrastructure.event.business.service.BusinessEventNotifierService;
import org.apache.fineract.infrastructure.security.service.PlatformSecurityContext;
import org.apache.fineract.portfolio.account.domain.AccountAssociationsRepository;
import org.apache.fineract.portfolio.calendar.domain.CalendarInstanceRepository;
import org.apache.fineract.portfolio.calendar.domain.CalendarRepository;
import org.apache.fineract.portfolio.calendar.service.CalendarReadPlatformService;
import org.apache.fineract.portfolio.client.domain.Client;
import org.apache.fineract.portfolio.group.domain.Group;
import org.apache.fineract.portfolio.loanaccount.domain.GLIMAccountInfoRepository;
import org.apache.fineract.portfolio.loanaccount.domain.Loan;
import org.apache.fineract.portfolio.loanaccount.domain.LoanBuilder;
import org.apache.fineract.portfolio.loanaccount.domain.LoanEvent;
import org.apache.fineract.portfolio.loanaccount.domain.LoanLifecycleStateMachine;
import org.apache.fineract.portfolio.loanaccount.domain.LoanRepository;
import org.apache.fineract.portfolio.loanaccount.domain.LoanRepositoryWrapper;
import org.apache.fineract.portfolio.loanaccount.domain.LoanStatus;
import org.apache.fineract.portfolio.loanaccount.loanschedule.service.LoanScheduleAssembler;
import org.apache.fineract.portfolio.loanaccount.serialization.LoanApplicationTransitionValidator;
import org.apache.fineract.portfolio.loanaccount.serialization.LoanApplicationValidator;
import org.apache.fineract.portfolio.loanaccount.serialization.LoanDownPaymentTransactionValidator;
import org.apache.fineract.portfolio.loanproduct.domain.LoanProduct;
import org.apache.fineract.portfolio.loanproduct.domain.LoanProductRelatedDetail;
import org.apache.fineract.portfolio.note.domain.NoteRepository;
import org.apache.fineract.portfolio.savings.domain.SavingsAccountRepositoryWrapper;
import org.apache.fineract.portfolio.savings.service.GSIMReadPlatformService;
import org.apache.fineract.useradministration.domain.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class LoanApplicationWritePlatformServiceJpaRepositoryImplTest {

    @Mock
    private PlatformSecurityContext context;
    @Mock
    private LoanApplicationTransitionValidator loanApplicationTransitionValidator;
    @Mock
    private LoanApplicationValidator loanApplicationValidator;
    @Mock
    private LoanRepositoryWrapper loanRepositoryWrapper;
    @Mock
    private NoteRepository noteRepository;
    @Mock
    private LoanAssembler loanAssembler;
    @Mock
    private CalendarRepository calendarRepository;
    @Mock
    private CalendarInstanceRepository calendarInstanceRepository;
    @Mock
    private SavingsAccountRepositoryWrapper savingsAccountRepository;
    @Mock
    private AccountAssociationsRepository accountAssociationsRepository;
    @Mock
    private BusinessEventNotifierService businessEventNotifierService;
    @Mock
    private LoanScheduleAssembler loanScheduleAssembler;
    @Mock
    private LoanUtilService loanUtilService;
    @Mock
    private CalendarReadPlatformService calendarReadPlatformService;
    @Mock
    private EntityDatatableChecksWritePlatformService entityDatatableChecksWritePlatformService;
    @Mock
    private GLIMAccountInfoRepository glimRepository;
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private GSIMReadPlatformService gsimReadPlatformService;
    @Mock
    private LoanLifecycleStateMachine loanLifecycleStateMachine;
    @Mock
    private LoanAccrualsProcessingService loanAccrualsProcessingService;
    @Mock
    private LoanDownPaymentTransactionValidator loanDownPaymentTransactionValidator;
    @Mock
    private LoanScheduleService loanScheduleService;
    @Mock
    private LoanOriginatorLinkingService loanOriginatorLinkingService;

    private LoanApplicationWritePlatformServiceJpaRepositoryImpl underTest;

    private static final Long LOAN_ID = 1L;
    private static final Long OFFICE_ID = 10L;
    private static final Long CLIENT_ID = 20L;
    private static final Long GROUP_ID = 30L;
    private static final Long PRODUCT_ID = 100L;

    private AppUser appUser;
    private LoanProduct loanProduct;
    private LoanProductRelatedDetail loanProductDetail;

    @BeforeEach
    public void setUp() {
        underTest = new LoanApplicationWritePlatformServiceJpaRepositoryImpl(context, loanApplicationTransitionValidator,
                loanApplicationValidator, loanRepositoryWrapper, noteRepository, loanAssembler, calendarRepository,
                calendarInstanceRepository, savingsAccountRepository, accountAssociationsRepository, businessEventNotifierService,
                loanScheduleAssembler, loanUtilService, calendarReadPlatformService, entityDatatableChecksWritePlatformService,
                glimRepository, loanRepository, gsimReadPlatformService, loanLifecycleStateMachine, loanAccrualsProcessingService,
                loanDownPaymentTransactionValidator, loanScheduleService, loanOriginatorLinkingService);

        appUser = mock(AppUser.class);

        loanProductDetail = mock(LoanProductRelatedDetail.class);
        loanProduct = mock(LoanProduct.class);
        when(loanProduct.getLoanProductRelatedDetail()).thenReturn(loanProductDetail);
        when(loanProduct.getId()).thenReturn(PRODUCT_ID);
    }

    // ---- approveApplication tests ----

    @Test
    public void approveApplication_happyPath_shouldReturnCorrectResultAndFireEvent() {
        // given
        Client client = mock(Client.class);
        when(client.getId()).thenReturn(CLIENT_ID);
        when(client.officeId()).thenReturn(OFFICE_ID);

        Group group = mock(Group.class);
        when(group.getId()).thenReturn(GROUP_ID);

        Loan loan = new LoanBuilder(loanProduct).withId(LOAN_ID).withClient(client).withGroup(group).withLoanStatus(LoanStatus.APPROVED)
                .build();

        Map<String, Object> changes = new LinkedHashMap<>();
        changes.put("status", "Approved");

        when(context.getAuthenticatedUserIfPresent()).thenReturn(appUser);
        when(loanScheduleAssembler.assembleLoanApproval(eq(appUser), any(JsonCommand.class), eq(LOAN_ID)))
                .thenReturn(Pair.of(loan, changes));

        JsonCommand command = mock(JsonCommand.class);
        when(command.stringValueOfParameterNamed("note")).thenReturn(null);

        // when
        CommandProcessingResult result = underTest.approveApplication(LOAN_ID, command);

        // then
        assertNotNull(result);
        assertEquals(LOAN_ID, result.getLoanId());
        assertEquals(OFFICE_ID, result.getOfficeId());
        assertEquals(CLIENT_ID, result.getClientId());
        assertFalse(result.getChanges().isEmpty());

        verify(loanApplicationValidator).validateApproval(command, LOAN_ID);
        verify(businessEventNotifierService).notifyPostBusinessEvent(any(LoanApprovedBusinessEvent.class));
    }

    @Test
    public void approveApplication_withNote_shouldIncludeNoteInChanges() {
        // given
        Loan loan = new LoanBuilder(loanProduct).withId(LOAN_ID).withLoanStatus(LoanStatus.APPROVED).build();

        Map<String, Object> changes = new LinkedHashMap<>();
        changes.put("status", "Approved");

        when(context.getAuthenticatedUserIfPresent()).thenReturn(appUser);
        when(loanScheduleAssembler.assembleLoanApproval(eq(appUser), any(JsonCommand.class), eq(LOAN_ID)))
                .thenReturn(Pair.of(loan, changes));

        JsonCommand command = mock(JsonCommand.class);
        when(command.stringValueOfParameterNamed("note")).thenReturn("Approved after review");

        // when
        CommandProcessingResult result = underTest.approveApplication(LOAN_ID, command);

        // then
        assertNotNull(result);
        assertTrue(result.getChanges().containsKey("note"));
        assertEquals("Approved after review", result.getChanges().get("note"));
        verify(noteRepository).save(any());
        verify(businessEventNotifierService).notifyPostBusinessEvent(any(LoanApprovedBusinessEvent.class));
    }

    @Test
    public void approveApplication_emptyChanges_shouldNotFireEventOrCreateNote() {
        // given
        Loan loan = new LoanBuilder(loanProduct).withId(LOAN_ID).withLoanStatus(LoanStatus.APPROVED).build();

        Map<String, Object> emptyChanges = new LinkedHashMap<>();

        when(context.getAuthenticatedUserIfPresent()).thenReturn(appUser);
        when(loanScheduleAssembler.assembleLoanApproval(eq(appUser), any(JsonCommand.class), eq(LOAN_ID)))
                .thenReturn(Pair.of(loan, emptyChanges));

        JsonCommand command = mock(JsonCommand.class);

        // when
        CommandProcessingResult result = underTest.approveApplication(LOAN_ID, command);

        // then
        assertNotNull(result);
        // When changes are empty, CommandProcessingResultBuilder.with(emptyMap) results in null changes
        assertNull(result.getChanges());
        verify(businessEventNotifierService, never()).notifyPostBusinessEvent(any(LoanApprovedBusinessEvent.class));
        verifyNoInteractions(noteRepository);
    }

    // ---- rejectApplication tests ----

    @Test
    public void rejectApplication_happyPath_shouldSaveAndFireEvent() {
        // given
        Loan loan = new LoanBuilder(loanProduct).withId(LOAN_ID).withLoanStatus(LoanStatus.SUBMITTED_AND_PENDING_APPROVAL).build();

        when(context.getAuthenticatedUserIfPresent()).thenReturn(appUser);
        when(loanRepositoryWrapper.findOneWithNotFoundDetection(LOAN_ID, true)).thenReturn(loan);

        Map<String, Object> changes = new LinkedHashMap<>();
        changes.put("status", "Rejected");
        when(loanAssembler.updateLoanApplicationAttributesForRejection(eq(loan), any(JsonCommand.class), eq(appUser))).thenReturn(changes);

        JsonCommand command = mock(JsonCommand.class);
        when(command.stringValueOfParameterNamed("note")).thenReturn(null);

        // when
        CommandProcessingResult result = underTest.rejectApplication(LOAN_ID, command);

        // then
        assertNotNull(result);
        assertEquals(LOAN_ID, result.getLoanId());

        verify(loanApplicationTransitionValidator).validateRejection(command, loan);
        verify(entityDatatableChecksWritePlatformService).runTheCheckForProduct(anyLong(), anyString(), any(Integer.class), anyString(),
                anyLong());
        verify(loanLifecycleStateMachine).transition(LoanEvent.LOAN_REJECTED, loan);
        verify(loanRepositoryWrapper).saveAndFlush(loan);
        verify(businessEventNotifierService).notifyPostBusinessEvent(any(LoanRejectedBusinessEvent.class));
    }

    @Test
    public void rejectApplication_emptyChanges_shouldNotSaveButShouldStillFireEvent() {
        // given
        Loan loan = new LoanBuilder(loanProduct).withId(LOAN_ID).withLoanStatus(LoanStatus.SUBMITTED_AND_PENDING_APPROVAL).build();

        when(context.getAuthenticatedUserIfPresent()).thenReturn(appUser);
        when(loanRepositoryWrapper.findOneWithNotFoundDetection(LOAN_ID, true)).thenReturn(loan);

        Map<String, Object> emptyChanges = new LinkedHashMap<>();
        when(loanAssembler.updateLoanApplicationAttributesForRejection(eq(loan), any(JsonCommand.class), eq(appUser)))
                .thenReturn(emptyChanges);

        JsonCommand command = mock(JsonCommand.class);

        // when
        CommandProcessingResult result = underTest.rejectApplication(LOAN_ID, command);

        // then
        assertNotNull(result);
        verify(loanRepositoryWrapper, never()).saveAndFlush(any(Loan.class));
        verify(businessEventNotifierService).notifyPostBusinessEvent(any(LoanRejectedBusinessEvent.class));
    }

    // ---- undoApplicationApproval tests ----

    @Test
    public void undoApplicationApproval_happyPath_shouldTransitionAndFireEvent() throws Exception {
        // given
        Loan loan = new LoanBuilder(loanProduct).withId(LOAN_ID).withLoanStatus(LoanStatus.APPROVED)
                .withApprovedPrincipal(BigDecimal.valueOf(1000)).withProposedPrincipal(BigDecimal.valueOf(1000)).build();
        // Initialize loanOfficerHistory which is null by default from the constructor
        java.lang.reflect.Field loanOfficerHistoryField = Loan.class.getDeclaredField("loanOfficerHistory");
        loanOfficerHistoryField.setAccessible(true);
        loanOfficerHistoryField.set(loan, new HashSet<>());

        when(loanRepositoryWrapper.findOneWithNotFoundDetection(LOAN_ID, true)).thenReturn(loan);
        when(loanLifecycleStateMachine.dryTransition(LoanEvent.LOAN_APPROVAL_UNDO, loan))
                .thenReturn(LoanStatus.SUBMITTED_AND_PENDING_APPROVAL);
        when(loanRepository.saveAndFlush(loan)).thenReturn(loan);

        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.stringValueOfParameterNamed("note")).thenReturn(null);

        // when
        CommandProcessingResult result = underTest.undoApplicationApproval(LOAN_ID, command);

        // then
        assertNotNull(result);
        assertEquals(LOAN_ID, result.getLoanId());
        verify(loanLifecycleStateMachine).transition(LoanEvent.LOAN_APPROVAL_UNDO, loan);
        verify(loanRepository).saveAndFlush(loan);
        verify(businessEventNotifierService).notifyPostBusinessEvent(any(LoanUndoApprovalBusinessEvent.class));
    }

    // ---- applicantWithdrawsFromApplication tests ----

    @Test
    public void applicantWithdrawsFromApplication_happyPath_shouldTransitionAndFireEvent() throws Exception {
        // given
        Loan loan = new LoanBuilder(loanProduct).withId(LOAN_ID).withLoanStatus(LoanStatus.SUBMITTED_AND_PENDING_APPROVAL).build();
        // Initialize loanCollateralManagements which is null by default for individual accounts without collateral
        java.lang.reflect.Field collateralField = Loan.class.getDeclaredField("loanCollateralManagements");
        collateralField.setAccessible(true);
        collateralField.set(loan, new HashSet<>());

        when(context.getAuthenticatedUserIfPresent()).thenReturn(appUser);
        when(loanRepositoryWrapper.findOneWithNotFoundDetection(LOAN_ID, true)).thenReturn(loan);

        Map<String, Object> changes = new LinkedHashMap<>();
        changes.put("status", "Withdrawn");
        when(loanAssembler.updateLoanApplicationAttributesForWithdrawal(eq(loan), any(JsonCommand.class), eq(appUser))).thenReturn(changes);

        JsonCommand command = mock(JsonCommand.class);
        when(command.stringValueOfParameterNamed("note")).thenReturn(null);

        // when
        CommandProcessingResult result = underTest.applicantWithdrawsFromApplication(LOAN_ID, command);

        // then
        assertNotNull(result);
        assertEquals(LOAN_ID, result.getLoanId());
        verify(loanApplicationTransitionValidator).validateApplicantWithdrawal(command, loan);
        verify(loanLifecycleStateMachine).transition(LoanEvent.LOAN_WITHDRAWN, loan);
        verify(loanRepositoryWrapper).saveAndFlush(loan);
        verify(businessEventNotifierService).notifyPostBusinessEvent(any(LoanWithdrawnByApplicantBusinessEvent.class));
    }
}
