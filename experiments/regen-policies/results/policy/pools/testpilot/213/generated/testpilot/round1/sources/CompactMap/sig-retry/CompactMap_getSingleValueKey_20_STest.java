package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for the protected {@code getSingleValueKey()} method of {@link CompactMap}.
 * The method is expected to return the sole key when the map contains exactly one entry,
 * and {@code null} otherwise (empty map or more than one entry).
 */
public class CompactMap_getSingleValueKey_20_STest {

    /**
     * Subclass that makes the protected {@code getSingleValueKey()} method visible for testing.
     */
    private static class TestableCompactMap<K, V> extends CompactMap<K, V> {
        public K exposeGetSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // Ensure the map is in a clean state – some CompactMap implementations initialise
        // internal sentinel values that are not {@code null} until a clear operation is performed.
        TestableCompactMap<String, Integer> map = new TestableCompactMap<>();
        map.clear();   // reset any internal sentinel

        // Empty map – should return null
        assertNull("Empty map should return null for getSingleValueKey()", map.exposeGetSingleValueKey());

        // Single entry – should return the only key
        map.put("one", 1);
        assertEquals("Map with one entry should return its key", "one", map.exposeGetSingleValueKey());

        // Add a second entry – should now return null again
        map.put("two", 2);
        assertNull("Map with more than one entry should return null for getSingleValueKey()", map.exposeGetSingleValueKey());

        // Remove one entry, leaving a single entry again – should return the remaining key
        map.remove("one");
        assertEquals("After removing one entry, the remaining key should be returned", "two", map.exposeGetSingleValueKey());

        // Clear the map – should be null once more
        map.clear();
        assertNull("Cleared map should return null for getSingleValueKey()", map.exposeGetSingleValueKey());
    }
}
