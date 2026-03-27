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
package org.apache.fineract.infrastructure.security.vote;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;
import java.util.function.Supplier;
import org.apache.fineract.useradministration.domain.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

@ExtendWith(MockitoExtension.class)
class SelfServiceUserAuthorizationManagerTest {

    private SelfServiceUserAuthorizationManager underTest;

    @BeforeEach
    void setUp() {
        underTest = new SelfServiceUserAuthorizationManager();
    }

    @Test
    void check_optionsRequest_returnsGranted() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getMethod()).thenReturn("OPTIONS");
        RequestAuthorizationContext context = new RequestAuthorizationContext(request);

        AuthorizationDecision decision = underTest.check(() -> mock(Authentication.class), context);

        assertNotNull(decision);
        assertTrue(decision.isGranted());
    }

    @Test
    void check_selfServiceUrl_selfServiceUser_returnsGranted() {
        AuthorizationDecision decision = performCheck("/api/v1/self/clients", true);
        assertNotNull(decision);
        assertTrue(decision.isGranted());
    }

    @Test
    void check_selfServiceUrl_nonSelfServiceUser_returnsDenied() {
        AuthorizationDecision decision = performCheck("/api/v1/self/clients", false);
        assertNotNull(decision);
        assertFalse(decision.isGranted());
    }

    @Test
    void check_nonSelfServiceUrl_selfServiceUser_returnsDenied() {
        AuthorizationDecision decision = performCheck("/api/v1/clients", true);
        assertNotNull(decision);
        assertFalse(decision.isGranted());
    }

    @Test
    void check_nonSelfServiceUrl_nonSelfServiceUser_returnsGranted() {
        AuthorizationDecision decision = performCheck("/api/v1/clients", false);
        assertNotNull(decision);
        assertTrue(decision.isGranted());
    }

    @Test
    void selfServiceUserAuthManager_returnsNonNullInstance() {
        assertNotNull(SelfServiceUserAuthorizationManager.selfServiceUserAuthManager());
    }

    private AuthorizationDecision performCheck(String url, boolean isSelfServiceUser) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURL()).thenReturn(new StringBuffer(url));

        AppUser appUser = mock(AppUser.class);
        lenient().when(appUser.isSelfServiceUser()).thenReturn(isSelfServiceUser);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(appUser);

        Supplier<Authentication> authSupplier = () -> authentication;
        RequestAuthorizationContext context = new RequestAuthorizationContext(request);

        return underTest.check(authSupplier, context);
    }
}
