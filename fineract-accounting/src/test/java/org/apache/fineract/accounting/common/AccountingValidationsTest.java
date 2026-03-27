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
package org.apache.fineract.accounting.common;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AccountingValidationsTest {

    // NONE=1, CASH_BASED=2, ACCRUAL_PERIODIC=3, ACCRUAL_UPFRONT=4

    @Test
    void isCashBasedAccounting_cashBasedValue_returnsTrue() {
        assertTrue(AccountingValidations.isCashBasedAccounting(2));
    }

    @Test
    void isCashBasedAccounting_nonCashBasedValue_returnsFalse() {
        assertFalse(AccountingValidations.isCashBasedAccounting(1));
        assertFalse(AccountingValidations.isCashBasedAccounting(3));
        assertFalse(AccountingValidations.isCashBasedAccounting(4));
    }

    @Test
    void isCashBasedAccounting_null_returnsFalse() {
        assertFalse(AccountingValidations.isCashBasedAccounting(null));
    }

    @Test
    void isAccrualPeriodicBasedAccounting_accrualPeriodicValue_returnsTrue() {
        assertTrue(AccountingValidations.isAccrualPeriodicBasedAccounting(3));
    }

    @Test
    void isAccrualPeriodicBasedAccounting_otherValues_returnsFalse() {
        assertFalse(AccountingValidations.isAccrualPeriodicBasedAccounting(1));
        assertFalse(AccountingValidations.isAccrualPeriodicBasedAccounting(2));
        assertFalse(AccountingValidations.isAccrualPeriodicBasedAccounting(4));
    }

    @Test
    void isUpfrontAccrualAccounting_accrualUpfrontValue_returnsTrue() {
        assertTrue(AccountingValidations.isUpfrontAccrualAccounting(4));
    }

    @Test
    void isUpfrontAccrualAccounting_otherValues_returnsFalse() {
        assertFalse(AccountingValidations.isUpfrontAccrualAccounting(1));
        assertFalse(AccountingValidations.isUpfrontAccrualAccounting(2));
        assertFalse(AccountingValidations.isUpfrontAccrualAccounting(3));
    }

    @Test
    void isAccrualBasedAccounting_accrualPeriodicAndUpfront_returnsTrue() {
        assertTrue(AccountingValidations.isAccrualBasedAccounting(3));
        assertTrue(AccountingValidations.isAccrualBasedAccounting(4));
    }

    @Test
    void isAccrualBasedAccounting_cashBased_returnsFalse() {
        assertFalse(AccountingValidations.isAccrualBasedAccounting(2));
    }

    @Test
    void isAccrualBasedAccounting_none_returnsFalse() {
        assertFalse(AccountingValidations.isAccrualBasedAccounting(1));
    }

    @Test
    void isCashOrAccrualBasedAccounting_cashAndAccrualValues_returnsTrue() {
        assertTrue(AccountingValidations.isCashOrAccrualBasedAccounting(2));
        assertTrue(AccountingValidations.isCashOrAccrualBasedAccounting(3));
        assertTrue(AccountingValidations.isCashOrAccrualBasedAccounting(4));
    }

    @Test
    void isCashOrAccrualBasedAccounting_noneValue_returnsFalse() {
        assertFalse(AccountingValidations.isCashOrAccrualBasedAccounting(1));
    }
}
