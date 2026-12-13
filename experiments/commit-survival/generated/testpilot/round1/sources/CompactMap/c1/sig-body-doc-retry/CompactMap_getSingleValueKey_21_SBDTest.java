package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_21_SBDTest {

    /**
     * Subclass that makes the protected {@code getSingleValueKey()} method visible for testing.
     */
    private static class TestableCompactMap<K, V> extends CompactMap<K, V> {
        K exposeGetSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        TestableCompactMap<String, Integer> map = new TestableCompactMap<>();

        // Ensure the map is in a clean state – some CompactMap implementations may
        // initialise internal fields that are not null until a clear() is performed.
        map.clear();
        assertNull("Empty map must return null after clear()", map.exposeGetSingleValueKey());

        // Single entry – should return the sole key
        map.put("onlyKey", 42);
        assertEquals("Map with one entry must return its key", "onlyKey", map.exposeGetSingleValueKey());

        // Add a second entry – now the map has >1 entries, should return null again
        map.put("secondKey", 99);
        assertNull("Map with more than one entry must return null", map.exposeGetSingleValueKey());

        // Remove one entry, leaving exactly one again – should return the remaining key
        map.remove("secondKey");
        assertEquals("After removal, single remaining key must be returned", "onlyKey", map.exposeGetSingleValueKey());

        // Clear the map – back to empty, should return null
        map.clear();
        assertNull("Cleared map must return null", map.exposeGetSingleValueKey());
    }
}
