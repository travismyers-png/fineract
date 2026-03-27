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
package org.apache.fineract.infrastructure.security.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RandomOTPGeneratorTest {

    private static final String ALLOWED_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVQXYZ";

    @Test
    void generate_correctLength_6() {
        RandomOTPGenerator generator = new RandomOTPGenerator(6);
        String token = generator.generate();
        assertEquals(6, token.length());
    }

    @Test
    void generate_correctLength_8() {
        RandomOTPGenerator generator = new RandomOTPGenerator(8);
        String token = generator.generate();
        assertEquals(8, token.length());
    }

    @Test
    void generate_correctLength_10() {
        RandomOTPGenerator generator = new RandomOTPGenerator(10);
        String token = generator.generate();
        assertEquals(10, token.length());
    }

    @Test
    void generate_containsOnlyAllowedCharacters() {
        RandomOTPGenerator generator = new RandomOTPGenerator(100);
        String token = generator.generate();
        for (char c : token.toCharArray()) {
            assertTrue(ALLOWED_CHARACTERS.indexOf(c) >= 0, "Character '" + c + "' is not in allowed set");
        }
    }

    @Test
    void generate_multipleCallsProduceDifferentTokens() {
        RandomOTPGenerator generator = new RandomOTPGenerator(10);
        String token1 = generator.generate();
        String token2 = generator.generate();
        // Statistically extremely unlikely to be equal for length 10
        assertNotEquals(token1, token2);
    }
}
