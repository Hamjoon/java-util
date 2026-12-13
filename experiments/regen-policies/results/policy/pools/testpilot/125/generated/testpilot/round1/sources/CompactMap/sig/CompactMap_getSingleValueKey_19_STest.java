package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_19_STest {

    /**
     * Subclass that makes the protected {@code getSingleValueKey()} method visible for testing.
     */
    private static class TestableCompactMap<K, V> extends CompactMap<K, V> {
        public K exposeSingleValueKey() {
            return getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // 1. Empty map – should return null
        TestableCompactMap<String, Integer> map = new TestableCompactMap<>();
        assertNull("Empty map must return null for single‑value key", map.exposeSingleValueKey());

        // 2. Map with exactly one entry – should return that key
        map.put("one", 1);
        assertEquals("Map with one entry must return its sole key", "one", map.exposeSingleValueKey());

        // 3. Map with more than one entry – should return null again
        map.put("two", 2);
        assertNull("Map with more than one entry must return null for single‑value key", map.exposeSingleValueKey());

        // 4. Remove entries back to a single entry – should again return the remaining key
        map.remove("one");
        assertEquals("After removal, map should again return its sole key", "two", map.exposeSingleValueKey());

        // 5. Clear the map – should be null once more
        map.clear();
        assertNull("Cleared map must return null for single‑value key", map.exposeSingleValueKey());
    }
}
