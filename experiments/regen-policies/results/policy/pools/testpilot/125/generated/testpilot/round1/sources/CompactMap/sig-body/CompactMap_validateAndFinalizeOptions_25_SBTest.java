package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CompactMap_validateAndFinalizeOptions_25_SBTest {

    @Test
    public void testValidateAndFinalizeOptions() {
        // ------------------------------------------------------------
        // 1. Verify that an illegal compactSize (<2) triggers an exception
        // ------------------------------------------------------------
        Map<String, Object> illegalOptions = new HashMap<>();
        illegalOptions.put(CompactMap.COMPACT_SIZE, 1); // too small
        try {
            CompactMap.validateAndFinalizeOptions(illegalOptions);
            fail("Expected IllegalArgumentException for compactSize < 2");
        } catch (IllegalArgumentException e) {
            assertEquals("compactSize must be >= 2", e.getMessage());
        }

        // ------------------------------------------------------------
        // 2. Verify normal processing, default insertion and case‑insensitive handling
        // ------------------------------------------------------------
        Map<String, Object> options = new HashMap<>();
        // ordering is UNORDERED (the default) – not SORTED or REVERSE
        options.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        // request a case‑insensitive map
        options.put(CompactMap.CASE_SENSITIVE, false);
        // do NOT provide COMPACT_SIZE, CASE_SENSITIVE (again) or SOURCE_MAP – let the method fill defaults

        CompactMap.validateAndFinalizeOptions(options);

        // defaults should be populated
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, options.get(CompactMap.COMPACT_SIZE));
        assertEquals(CompactMap.DEFAULT_CASE_SENSITIVE, options.get(CompactMap.CASE_SENSITIVE));

        // because caseSensitive == false and ordering is not SORTED/REVERSE,
        // the method should wrap the original map type in a CaseInsensitiveMap
        assertEquals(CaseInsensitiveMap.class, options.get(CompactMap.MAP_TYPE));
        assertTrue("INNER_MAP_TYPE should be present when wrapping", options.containsKey(CompactMap.INNER_MAP_TYPE));
        // the inner map type must be a concrete Map implementation, not the wrapper itself
        assertNotEquals(CaseInsensitiveMap.class, options.get(CompactMap.INNER_MAP_TYPE));
    }
}
