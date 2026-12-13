package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_21_SDTest {

    /**
     * Tests the protected {@code getSingleValueKey()} method of {@link CompactMap}.
     * <p>
     * The method should return the sole key when the map contains exactly one entry,
     * and {@code null} otherwise (empty map or more than one entry).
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
        // 1) Empty map – should return null
        // --------------------------------------------------------------------
        ExposedCompactMap<String, Integer> emptyMap = new ExposedCompactMap<>();
        assertNull("Empty map must return null", emptyMap.callGetSingleValueKey());

        // --------------------------------------------------------------------
        // 2) Map with a single entry – should return that key
        // --------------------------------------------------------------------
        ExposedCompactMap<String, Integer> singleMap = new ExposedCompactMap<>();
        singleMap.put("onlyKey", 42);
        assertEquals("Single‑entry map must return its only key",
                "onlyKey", singleMap.callGetSingleValueKey());

        // --------------------------------------------------------------------
        // 3) Map with multiple entries – should return null
        // --------------------------------------------------------------------
        ExposedCompactMap<String, Integer> multiMap = new ExposedCompactMap<>();
        multiMap.put("first", 1);
        multiMap.put("second", 2);
        assertNull("Map with >1 entries must return null", multiMap.callGetSingleValueKey());
    }
}
