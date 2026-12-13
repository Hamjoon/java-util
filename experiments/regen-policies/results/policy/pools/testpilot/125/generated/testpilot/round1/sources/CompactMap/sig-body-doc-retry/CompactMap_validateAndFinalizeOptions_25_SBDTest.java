package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_validateAndFinalizeOptions_25_SBDTest {

    @Test
    public void testValidateAndFinalizeOptions() throws Exception {
        /* -------------------------------------------------
         * 1. Verify that an illegal compactSize (<2) throws
         * ------------------------------------------------- */
        Map<String, Object> illegalSize = new HashMap<>();
        illegalSize.put(CompactMap.COMPACT_SIZE, 1); // too small
        try {
            CompactMap.validateAndFinalizeOptions(illegalSize);
            fail("Expected IllegalArgumentException for compactSize < 2");
        } catch (IllegalArgumentException e) {
            assertEquals("compactSize must be >= 2", e.getMessage());
        }

        /* -------------------------------------------------
         * 2. Verify case‑insensitive wrapping for UNORDERED
         * ------------------------------------------------- */
        Map<String, Object> ciOptions = new HashMap<>();
        ciOptions.put(CompactMap.COMPACT_SIZE, 2);
        ciOptions.put(CompactMap.CASE_SENSITIVE, false);
        ciOptions.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        // No explicit MAP_TYPE – let the method decide (defaults to HashMap)
        CompactMap.validateAndFinalizeOptions(ciOptions);

        // The method should have replaced the map type with CaseInsensitiveMap
        assertSame("MAP_TYPE should be CaseInsensitiveMap when caseSensitive=false and ordering=UNORDERED",
                CaseInsensitiveMap.class, ciOptions.get(CompactMap.MAP_TYPE));

        // The original map type (HashMap) must be stored under INNER_MAP_TYPE
        String innerMapKey = (String) getStaticField(CompactMap.class, "INNER_MAP_TYPE");
        assertSame("INNER_MAP_TYPE should retain the original map type (HashMap)",
                HashMap.class, ciOptions.get(innerMapKey));

        // The supplied options must still be present
        assertEquals(2, ciOptions.get(CompactMap.COMPACT_SIZE));
        assertEquals(false, ciOptions.get(CompactMap.CASE_SENSITIVE));

        /* -------------------------------------------------
         * 3. Verify that a sorted ordering prevents wrapping
         * ------------------------------------------------- */
        Map<String, Object> sortedOptions = new HashMap<>();
        sortedOptions.put(CompactMap.COMPACT_SIZE, 2);
        sortedOptions.put(CompactMap.CASE_SENSITIVE, false);
        sortedOptions.put(CompactMap.ORDERING, CompactMap.SORTED);
        CompactMap.validateAndFinalizeOptions(sortedOptions);

        // For a sorted map the MAP_TYPE should NOT be CaseInsensitiveMap
        assertNotSame("Sorted ordering must not be wrapped in CaseInsensitiveMap",
                CaseInsensitiveMap.class, sortedOptions.get(CompactMap.MAP_TYPE));

        // No INNER_MAP_TYPE should be added for sorted maps
        assertNull("INNER_MAP_TYPE should be absent for sorted ordering",
                sortedOptions.get(innerMapKey));
    }

    /**
     * Helper to retrieve a static field value via reflection.
     */
    private static Object getStaticField(Class<?> clazz, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(null);
    }
}
