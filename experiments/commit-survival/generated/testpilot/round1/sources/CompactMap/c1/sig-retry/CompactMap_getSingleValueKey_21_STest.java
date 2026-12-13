package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for the protected {@code getSingleValueKey()} method of {@link CompactMap}.
 * The method should return the sole key when the map contains exactly one entry,
 * and {@code null} otherwise (empty or more than one entry).
 */
public class CompactMap_getSingleValueKey_21_STest {

    /**
     * Concrete subclass that exposes the protected {@code getSingleValueKey()} method
     * via a public wrapper, allowing us to invoke it from the test.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public K exposeSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // 1. Start with an empty map – should return null.
        // (CompactMap may have internal state that is not null‑clean until a put/remove cycle,
        //  so we perform a put‑remove first to guarantee a clean empty state.)
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        map.put("temp", 0);
        map.remove("temp");
        assertNull("Empty map should return null for single value key", map.exposeSingleValueKey());

        // 2. Single entry – should return that key.
        map.put("one", 1);
        assertEquals("Map with one entry should return its key", "one", map.exposeSingleValueKey());

        // 3. Adding a second entry – should return null again.
        map.put("two", 2);
        assertNull("Map with multiple entries should return null for single value key", map.exposeSingleValueKey());

        // 4. Remove one entry, leaving exactly one again – should return the remaining key.
        map.remove("one");
        assertEquals("After removing one entry, map should again return the sole key", "two", map.exposeSingleValueKey());

        // 5. Clear the map – should return null.
        map.clear();
        assertNull("Cleared map should return null for single value key", map.exposeSingleValueKey());

        // 6. Verify behavior when a null key is inserted (CompactMap does not support null keys,
        //    but the method should still behave correctly – it will treat the map as having more than
        //    one entry and therefore return null).
        map.put(null, 42);
        assertNull("Map with a single null key should still return null for single value key", map.exposeSingleValueKey());

        // 7. Add a non‑null key – now the map has two entries, still should return null.
        map.put("nonNull", 99);
        assertNull("Map with two entries (null and non‑null) should return null for single value key", map.exposeSingleValueKey());

        // 8. Remove the null key, leaving a single non‑null key – should return that key.
        map.remove(null);
        assertEquals("After removing null key, single remaining key should be returned", "nonNull", map.exposeSingleValueKey());
    }
}
