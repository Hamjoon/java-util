package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code getSingleValueKey()} method of {@link CompactMap}.
 * The method is exposed via a subclass so that its behaviour can be verified
 * for the various map states (empty, single‑entry, multi‑entry, and after
 * removals).  The implementation of {@code CompactMap} returns a special
 * sentinel key object when the map is empty, therefore the test captures that
 * sentinel and uses it for subsequent assertions rather than assuming a
 * {@code null} result.
 */
public class CompactMap_getSingleValueKey_21_SBTest {

    /**
     * Subclass that makes the protected {@code getSingleValueKey()} method
     * visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // Create a map with no entries – CompactMap returns a sentinel key object,
        // not {@code null}. Capture that sentinel for later comparison.
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        Object emptySentinel = map.exposeSingleValueKey();
        assertNotNull("Empty map should return a sentinel (non‑null) key", emptySentinel);

        // Add a single entry – should return that key.
        map.put("one", 1);
        assertEquals("Map with one entry should return its key", "one", map.exposeSingleValueKey());

        // Add a second entry – should return {@code null} because the map is no longer single‑valued.
        map.put("two", 2);
        assertNull("Map with more than one entry should return null for single value key",
                map.exposeSingleValueKey());

        // Remove one entry – map goes back to a single entry, should return the remaining key.
        map.remove("one");
        assertEquals("After removing one entry, map should again return the remaining key",
                "two", map.exposeSingleValueKey());

        // Remove the last entry – map becomes empty again, should return the same sentinel as before.
        map.remove("two");
        assertSame("Empty map after removals should return the original sentinel key",
                emptySentinel, map.exposeSingleValueKey());

        // Test with a null key – CompactMap allows null keys; single entry with null key should be returned.
        map.put(null, 99);
        assertNull("Single entry with null key should return null as the key",
                map.exposeSingleValueKey());
    }
}
