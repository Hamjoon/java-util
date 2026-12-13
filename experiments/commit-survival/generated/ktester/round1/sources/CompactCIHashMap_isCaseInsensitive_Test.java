package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CompactCIHashMap_isCaseInsensitive_Test {

    /**
     * Instance under test.
     */
    private CompactCIHashMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map before each test.
        map = new CompactCIHashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        map = null;
    }

    @Test
    @DisplayName("isCaseInsensitive() should always return true")
    void testIsCaseInsensitiveReturnsTrue() {
        // given: a newly created CompactCIHashMap (setup in @BeforeEach)
        // when: invoking the protected method (accessible because the test class is in the same package)
        boolean result = map.isCaseInsensitive();
        // then: the result must be true
        assertTrue(result, "CompactCIHashMap.isCaseInsensitive() should return true");
    }
}
