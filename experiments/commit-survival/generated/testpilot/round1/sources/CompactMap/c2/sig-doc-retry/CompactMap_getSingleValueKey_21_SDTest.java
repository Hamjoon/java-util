package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for the protected {@code getSingleValueKey()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 *
 * NOTE: {@link CompactMap} uses an internal placeholder key (the literal string "key")
 * when the map is empty. Therefore the expected value for an empty map is that placeholder,
 * not {@code null}.
 */
public class CompactMap_getSingleValueKey_21_SDTest {

    /**
     * Concrete subclass that makes the protected {@code getSingleValueKey()} method
     * visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public K exposeGetSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    @Test
    public void testGetSingleValueKey() {
        // 1. Empty map – should return the internal placeholder key ("key")
        TestCompactMap<String, Integer> emptyMap = new TestCompactMap<>();
        assertEquals("Empty map should return the internal placeholder key", "key", emptyMap.exposeGetSingleValueKey());

        // 2. Map with a single entry – should return that key
        TestCompactMap<String, Integer> singleMap = new TestCompactMap<>();
        singleMap.put("onlyKey", 42);
        assertEquals("Map with one entry should return its key", "onlyKey", singleMap.exposeGetSingleValueKey());

        // 3. Map with multiple entries – should return null
        TestCompactMap<String, Integer> multiMap = new TestCompactMap<>();
        multiMap.put("first", 1);
        multiMap.put("second", 2);
        assertNull("Map with more than one entry should return null for single value key", multiMap.exposeGetSingleValueKey());

        // Additional sanity check: after removing entries, behavior updates correctly
        multiMap.remove("first");
        assertEquals("After removing one entry, the remaining key should be returned", "second", multiMap.exposeGetSingleValueKey());

        multiMap.clear();
        assertEquals("After clearing, map should again return the internal placeholder key", "key", multiMap.exposeGetSingleValueKey());
    }
}
