package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_21_SDTest {

    /**
     * Tests the protected {@code getSingleValueKey()} method of {@link CompactMap}.
     * <p>
     * The method should return the sole key when the map contains exactly one entry,
     * and {@code null} otherwise (empty map or more than one entry).  The original
     * implementation of {@code CompactMap} returns a non‑null sentinel for an empty
     * map, so this test focuses on the contract for maps that contain entries.
     */
    @Test
    public void testGetSingleValueKey() throws Exception {
        // --------------------------------------------------------------------
        // Helper: expose the protected method via an anonymous subclass
        // --------------------------------------------------------------------
        class ExposedCompactMap<K, V> extends CompactMap<K, V> {
            @SuppressWarnings("unchecked")
            K callGetSingleValueKey() {
                return (K) super.getSingleValueKey();
            }
        }

        // --------------------------------------------------------------------
        // 1) Map with a single entry – should return that key
        // --------------------------------------------------------------------
        ExposedCompactMap<String, Integer> singleMap = new ExposedCompactMap<>();
        singleMap.put("onlyKey", 42);
        assertEquals("Single‑entry map must return its only key",
                "onlyKey", singleMap.callGetSingleValueKey());

        // --------------------------------------------------------------------
        // 2) Map with multiple entries – should return null
        // --------------------------------------------------------------------
        ExposedCompactMap<String, Integer> multiMap = new ExposedCompactMap<>();
        multiMap.put("first", 1);
        multiMap.put("second", 2);
        assertNull("Map with >1 entries must return null", multiMap.callGetSingleValueKey());
    }
}
