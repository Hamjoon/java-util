package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code hashCode()} implementation of {@link LockingLRUCacheStrategy}.
 * The test verifies that the hash code is calculated over the cache entries in LRU order
 * and that the order (and therefore the hash) changes after an access that moves an entry
 * to the most‑recently‑used position.
 */
public class LockingLRUCacheStrategy_hashCode_16_SBDUTest {

    @Test
    public void testHashCode() {
        // create a cache with a capacity larger than the number of entries we will add
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // insert three entries – insertion order is the initial LRU order
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // expected hash based on insertion order: a, b, c
        int expectedHash = computeHash(
                new String[]{"a", "b", "c"},
                new Integer[]{1, 2, 3}
        );
        assertEquals("Hash code should reflect insertion order", expectedHash, cache.hashCode());

        // access the first key – this should move it to the most‑recently‑used (tail) position
        cache.get("a");

        // expected hash based on new LRU order: b, c, a
        int expectedHashAfterAccess = computeHash(
                new String[]{"b", "c", "a"},
                new Integer[]{2, 3, 1}
        );
        assertEquals("Hash code should reflect LRU order after access", expectedHashAfterAccess, cache.hashCode());
    }

    /**
     * Replicates the hash‑code algorithm used by {@link LockingLRUCacheStrategy#hashCode()}.
     *
     * @param keys   the keys in LRU order
     * @param values the corresponding values in LRU order
     * @return the combined hash code
     */
    private int computeHash(String[] keys, Integer[] values) {
        int hash = 1;
        for (int i = 0; i < keys.length; i++) {
            Object key = keys[i];
            Object value = values[i];
            hash = 31 * hash + (key == null ? 0 : key.hashCode());
            hash = 31 * hash + (value == null ? 0 : value.hashCode());
        }
        return hash;
    }
}
