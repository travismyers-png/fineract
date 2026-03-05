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
package org.apache.fineract.integrationtests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import org.apache.fineract.client.models.GetLoansLoanIdResponse;
import org.apache.fineract.client.models.PostLoansLoanIdRequest;
import org.apache.fineract.client.models.PostLoansLoanIdResponse;
import org.apache.fineract.client.models.PostLoansRequest;
import org.apache.fineract.client.models.PostLoansResponse;
import org.apache.fineract.client.util.CallFailedRuntimeException;
import org.apache.fineract.portfolio.loanaccount.domain.LoanStatus;
import org.junit.jupiter.api.Test;

public class LoanApprovalLifecycleIntegrationTest extends BaseLoanIntegrationTest {

    private static final String LOAN_DATE = "01 January 2024";
    private static final Double LOAN_AMOUNT = 1000.0;

    @Test
    public void testBasicApprovalFlow() {
        runAt(LOAN_DATE, () -> {
            // Create client and loan product
            Long clientId = clientHelper.createClient(ClientHelper.defaultClientCreationRequest()).getClientId();
            Long loanProductId = createOnePeriod30DaysLongNoInterestPeriodicAccrualProduct();

            // Apply for loan
            PostLoansResponse loanResponse = loanTransactionHelper
                    .applyLoan(applyLoanRequest(clientId, loanProductId, LOAN_DATE, LOAN_AMOUNT, 1));
            assertNotNull(loanResponse.getResourceId());
            Long loanId = loanResponse.getResourceId();

            // Approve loan
            PostLoansLoanIdResponse approveResponse = loanTransactionHelper.approveLoan(loanId, approveLoanRequest(LOAN_AMOUNT, LOAN_DATE));
            assertNotNull(approveResponse.getLoanId());

            // Verify loan status is Approved (loanStatusId=200)
            GetLoansLoanIdResponse loanDetails = loanTransactionHelper.getLoanDetails(loanId);
            assertNotNull(loanDetails);
            assertNotNull(loanDetails.getStatus());
            assertEquals(200, loanDetails.getStatus().getId());
            verifyLoanStatus(loanDetails, LoanStatus.APPROVED);

            // Verify response contains correct IDs
            assertNotNull(loanDetails.getClientId());
            assertEquals(clientId, loanDetails.getClientId());
        });
    }

    @Test
    public void testApprovalWithDifferentAmount() {
        runAt(LOAN_DATE, () -> {
            // Create client and loan product
            Long clientId = clientHelper.createClient(ClientHelper.defaultClientCreationRequest()).getClientId();
            Long loanProductId = createOnePeriod30DaysLongNoInterestPeriodicAccrualProduct();

            // Apply for loan with amount 1000
            PostLoansResponse loanResponse = loanTransactionHelper
                    .applyLoan(applyLoanRequest(clientId, loanProductId, LOAN_DATE, LOAN_AMOUNT, 1));
            Long loanId = loanResponse.getResourceId();

            // Approve with a smaller amount (500)
            Double approvedAmount = 500.0;
            PostLoansLoanIdResponse approveResponse = loanTransactionHelper.approveLoan(loanId,
                    approveLoanRequest(approvedAmount, LOAN_DATE));
            assertNotNull(approveResponse.getLoanId());

            // Verify the approved principal is 500
            GetLoansLoanIdResponse loanDetails = loanTransactionHelper.getLoanDetails(loanId);
            assertNotNull(loanDetails);
            assertEquals(200, loanDetails.getStatus().getId());
            assertEquals(0, BigDecimal.valueOf(approvedAmount).compareTo(loanDetails.getApprovedPrincipal()));
        });
    }

    @Test
    public void testApprovalWithNote() {
        runAt(LOAN_DATE, () -> {
            // Create client and loan product
            Long clientId = clientHelper.createClient(ClientHelper.defaultClientCreationRequest()).getClientId();
            Long loanProductId = createOnePeriod30DaysLongNoInterestPeriodicAccrualProduct();

            // Apply for loan
            PostLoansResponse loanResponse = loanTransactionHelper
                    .applyLoan(applyLoanRequest(clientId, loanProductId, LOAN_DATE, LOAN_AMOUNT, 1));
            Long loanId = loanResponse.getResourceId();

            // Approve with a note
            PostLoansLoanIdRequest approveRequest = approveLoanRequest(LOAN_AMOUNT, LOAN_DATE);
            approveRequest.note("Approved after thorough review");
            PostLoansLoanIdResponse approveResponse = loanTransactionHelper.approveLoan(loanId, approveRequest);
            assertNotNull(approveResponse.getLoanId());

            // Verify loan is approved
            GetLoansLoanIdResponse loanDetails = loanTransactionHelper.getLoanDetails(loanId);
            assertNotNull(loanDetails);
            assertEquals(200, loanDetails.getStatus().getId());
        });
    }

    @Test
    public void testRejectAfterSubmission() {
        runAt(LOAN_DATE, () -> {
            // Create client and loan product
            Long clientId = clientHelper.createClient(ClientHelper.defaultClientCreationRequest()).getClientId();
            Long loanProductId = createOnePeriod30DaysLongNoInterestPeriodicAccrualProduct();

            // Apply for loan
            PostLoansResponse loanResponse = loanTransactionHelper
                    .applyLoan(applyLoanRequest(clientId, loanProductId, LOAN_DATE, LOAN_AMOUNT, 1));
            Long loanId = loanResponse.getResourceId();

            // Reject the loan
            rejectLoan(loanId, LOAN_DATE);

            // Verify loan status is Rejected (loanStatusId=500)
            GetLoansLoanIdResponse loanDetails = loanTransactionHelper.getLoanDetails(loanId);
            assertNotNull(loanDetails);
            assertNotNull(loanDetails.getStatus());
            assertEquals(500, loanDetails.getStatus().getId());
            verifyLoanStatus(loanDetails, LoanStatus.REJECTED);
        });
    }

    @Test
    public void testUndoApproval() {
        runAt(LOAN_DATE, () -> {
            // Create client and loan product
            Long clientId = clientHelper.createClient(ClientHelper.defaultClientCreationRequest()).getClientId();
            Long loanProductId = createOnePeriod30DaysLongNoInterestPeriodicAccrualProduct();

            // Apply for loan
            PostLoansResponse loanResponse = loanTransactionHelper
                    .applyLoan(applyLoanRequest(clientId, loanProductId, LOAN_DATE, LOAN_AMOUNT, 1));
            Long loanId = loanResponse.getResourceId();

            // Approve loan
            loanTransactionHelper.approveLoan(loanId, approveLoanRequest(LOAN_AMOUNT, LOAN_DATE));

            // Verify approved
            GetLoansLoanIdResponse loanDetails = loanTransactionHelper.getLoanDetails(loanId);
            assertEquals(200, loanDetails.getStatus().getId());

            // Undo approval
            undoLoanApproval(loanId);

            // Verify loan status reverts to Pending Approval (loanStatusId=100)
            loanDetails = loanTransactionHelper.getLoanDetails(loanId);
            assertNotNull(loanDetails);
            assertNotNull(loanDetails.getStatus());
            assertEquals(100, loanDetails.getStatus().getId());
            verifyLoanStatus(loanDetails, LoanStatus.SUBMITTED_AND_PENDING_APPROVAL);
        });
    }

    @Test
    public void testWithdrawByApplicant() {
        runAt(LOAN_DATE, () -> {
            // Create client and loan product
            Long clientId = clientHelper.createClient(ClientHelper.defaultClientCreationRequest()).getClientId();
            Long loanProductId = createOnePeriod30DaysLongNoInterestPeriodicAccrualProduct();

            // Apply for loan
            PostLoansResponse loanResponse = loanTransactionHelper
                    .applyLoan(applyLoanRequest(clientId, loanProductId, LOAN_DATE, LOAN_AMOUNT, 1));
            Long loanId = loanResponse.getResourceId();

            // Withdraw by applicant
            loanTransactionHelper.withdrawLoanApplicationByClient(LOAN_DATE, loanId.intValue());

            // Verify loan status is Withdrawn by Applicant (loanStatusId=400)
            GetLoansLoanIdResponse loanDetails = loanTransactionHelper.getLoanDetails(loanId);
            assertNotNull(loanDetails);
            assertNotNull(loanDetails.getStatus());
            assertEquals(400, loanDetails.getStatus().getId());
            verifyLoanStatus(loanDetails, LoanStatus.WITHDRAWN_BY_CLIENT);
        });
    }

    @Test
    public void testApprovalDateValidation() {
        runAt(LOAN_DATE, () -> {
            // Create client and loan product
            Long clientId = clientHelper.createClient(ClientHelper.defaultClientCreationRequest()).getClientId();
            Long loanProductId = createOnePeriod30DaysLongNoInterestPeriodicAccrualProduct();

            // Apply for loan with submission date "01 January 2024"
            PostLoansRequest loanRequest = applyLoanRequest(clientId, loanProductId, LOAN_DATE, LOAN_AMOUNT, 1);
            PostLoansResponse loanResponse = loanTransactionHelper.applyLoan(loanRequest);
            Long loanId = loanResponse.getResourceId();

            // Attempt to approve with a date before the submission date
            String approvalDateBeforeSubmission = "01 December 2023";
            try {
                loanTransactionHelper.approveLoan(loanId, approveLoanRequest(LOAN_AMOUNT, approvalDateBeforeSubmission));
                // Should not reach here
                org.junit.jupiter.api.Assertions.fail("Expected an error for approval date before submission date");
            } catch (CallFailedRuntimeException e) {
                // Verify a 403 or 400 error is returned
                int httpStatus = e.getResponse().code();
                org.junit.jupiter.api.Assertions.assertTrue(httpStatus == 403 || httpStatus == 400,
                        "Expected 403 or 400 but got " + httpStatus);
            }
        });
    }
}
