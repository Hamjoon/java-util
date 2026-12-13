package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the protected {@code getSingleValueKey()} method of {@link CompactMap}.
 * The method should return the sole key when the map contains exactly one entry,
 * and {@code null} otherwise (empty or more than one entry).
 */
public class CompactMap_getSingleValueKey_21_STest {

    /**
     * A concrete subclass that exposes the protected {@code getSingleValueKey()} method
     * via a public wrapper, allowing us to invoke it from the test.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // 1. Empty map – should return null
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        assertNull("Empty map should return null for single value key", map.exposeSingleValueKey());

        // 2. Single entry – should return that key
        map.put("one", 1);
        assertEquals("Map with one entry should return its key", "one", map.exposeSingleValueKey());

        // 3. Adding a second entry – should return null again
        map.put("two", 2);
        assertNull("Map with multiple entries should return null for single value key", map.exposeSingleValueKey());

        // 4. Remove one entry, leaving exactly one again – should return the remaining key
        map.remove("one");
        assertEquals("After removing one entry, map should again return the sole key", "two", map.exposeSingleValueKey());

        // 5. Clear the map – should return null
        map.clear();
        assertNull("Cleared map should return null for single value key", map.exposeSingleValueKey());

        // 6. Verify that the method works with null keys (if allowed)
        map.put(null, 42);
        assertNull("CompactMap does not support null keys; method should still return null", map.exposeSingleValueKey());

        // 7. Re‑add a non‑null key to ensure the method still behaves correctly
        map.put("nonNull", 99);
        assertNull("Map now has two entries (null and non‑null); should return null", map.exposeSingleValueKey());

        // 8. Remove the null key, leaving a single non‑null key
        map.remove(null);
        assertEquals("After removing null key, single remaining key should be returned", "nonNull", map.exposeSingleValueKey());
    }
}
