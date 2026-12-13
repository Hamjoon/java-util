package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_21_SBTest {

    /**
     * Subclass that makes the protected getSingleValueKey() method visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // Create a map with no entries – should return null
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        assertNull("Empty map should return null for single value key", map.exposeSingleValueKey());

        // Add a single entry – should return that key
        map.put("one", 1);
        assertEquals("Map with one entry should return its key", "one", map.exposeSingleValueKey());

        // Add a second entry – should return null because the map is no longer single‑valued
        map.put("two", 2);
        assertNull("Map with more than one entry should return null for single value key", map.exposeSingleValueKey());

        // Remove one entry – map goes back to single entry, should return the remaining key
        map.remove("one");
        assertEquals("After removing one entry, map should again return the remaining key", "two", map.exposeSingleValueKey());

        // Remove the last entry – map becomes empty again, should return null
        map.remove("two");
        assertNull("Empty map after removals should return null for single value key", map.exposeSingleValueKey());

        // Test with a null key – CompactMap allows null keys; single entry with null key should be returned
        map.put(null, 99);
        assertNull("Single entry with null key should return null as the key", map.exposeSingleValueKey());
        // The method returns the key object; since the key is null, the result is null, which is expected.
    }
}
