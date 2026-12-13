package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#validateAndFinalizeOptions(java.util.Map)}.
 */
public class CompactMap_validateAndFinalizeOptions_28_STest {

    @Test
    public void testValidateAndFinalizeOptions() {
        // -------------------------------------------------
        // 1. Valid options – the method should accept them and
        //    leave the supplied values unchanged.
        // -------------------------------------------------
        Map<String, Object> valid = new HashMap<>();
        valid.put("initialCapacity", 32);
        valid.put("loadFactor", 0.5f);
        // invoke – no exception expected
        CompactMap.validateAndFinalizeOptions(valid);
        // verify that the supplied entries are still present and unchanged
        assertEquals(32, valid.get("initialCapacity"));
        assertEquals(0.5f, valid.get("loadFactor"));

        // -------------------------------------------------
        // 2. Unknown option – the method must reject it.
        // -------------------------------------------------
        Map<String, Object> unknownOption = new HashMap<>();
        unknownOption.put("initialCapacity", 16);
        unknownOption.put("badOption", "oops");
        try {
            CompactMap.validateAndFinalizeOptions(unknownOption);
            fail("Expected IllegalArgumentException for unknown option key");
        } catch (IllegalArgumentException e) {
            // the message should mention the offending key
            assertThat(e.getMessage(), Matchers.containsString("badOption"));
        }

        // -------------------------------------------------
        // 3. Invalid value type – the method must reject it.
        // -------------------------------------------------
        Map<String, Object> invalidType = new HashMap<>();
        invalidType.put("initialCapacity", "notAnInt"); // should be Integer
        try {
            CompactMap.validateAndFinalizeOptions(invalidType);
            fail("Expected IllegalArgumentException for invalid option value type");
        } catch (IllegalArgumentException e) {
            // the message should mention the offending key
            assertThat(e.getMessage(), Matchers.containsString("initialCapacity"));
        }
    }
}
