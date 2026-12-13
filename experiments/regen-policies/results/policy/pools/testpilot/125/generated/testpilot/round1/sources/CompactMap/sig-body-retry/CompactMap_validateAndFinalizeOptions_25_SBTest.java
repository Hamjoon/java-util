package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Fixed test for {@link CompactMap#validateAndFinalizeOptions(java.util.Map)}.
 * The original test accessed several private members of {@code CompactMap}
 * (DEFAULT_COMPACT_SIZE, DEFAULT_CASE_SENSITIVE, INNER_MAP_TYPE) which caused
 * compilation failures.  The test now verifies the same behaviour using only
 * the public API and runtime inspection.
 */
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

        // defaults should be populated – compactSize must be >= 2
        assertTrue("compactSize should be set to a value >= 2",
                options.get(CompactMap.COMPACT_SIZE) instanceof Integer &&
                ((Integer) options.get(CompactMap.COMPACT_SIZE)) >= 2);

        // caseSensitive should retain the value we supplied (false)
        assertEquals("caseSensitive should be false as supplied", Boolean.FALSE,
                options.get(CompactMap.CASE_SENSITIVE));

        // because caseSensitive == false and ordering is not SORTED/REVERSE,
        // the method should wrap the original map type in a CaseInsensitiveMap
        assertEquals("MAP_TYPE should be a CaseInsensitiveMap wrapper",
                CaseInsensitiveMap.class, options.get(CompactMap.MAP_TYPE));

        // Verify that an inner map type (the concrete map implementation) is also stored.
        // The key for this entry is private, so we locate it by inspecting the values.
        boolean innerMapTypeFound = false;
        for (Map.Entry<String, Object> entry : options.entrySet()) {
            // skip the known public entries
            if (CompactMap.MAP_TYPE.equals(entry.getKey()) ||
                CompactMap.COMPACT_SIZE.equals(entry.getKey()) ||
                CompactMap.CASE_SENSITIVE.equals(entry.getKey()) ||
                CompactMap.ORDERING.equals(entry.getKey())) {
                continue;
            }
            // the inner map type is stored as a Class object that is NOT CaseInsensitiveMap
            if (entry.getValue() instanceof Class &&
                !CaseInsensitiveMap.class.equals(entry.getValue())) {
                innerMapTypeFound = true;
                break;
            }
        }
        assertTrue("INNER_MAP_TYPE should be present when wrapping", innerMapTypeFound);
    }
}
