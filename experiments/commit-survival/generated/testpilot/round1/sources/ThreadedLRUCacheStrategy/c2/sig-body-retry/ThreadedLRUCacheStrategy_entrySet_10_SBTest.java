package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // create a cache with a modest capacity.
        // ThreadedLRUCacheStrategy expects two integer arguments:
        //   1) the maximum number of entries to retain
        //   2) the concurrency level (number of internal lock stripes)
        // Using the same value for both keeps the test simple.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 5);

        // populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // the set should contain exactly the three entries we added
        assertEquals("Entry set size should match number of cached items", 3, entrySet.size());

        // each expected entry must be present
        assertTrue("Entry for key 'a' missing",
                entrySet.stream().anyMatch(e -> "a".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
        assertTrue("Entry for key 'b' missing",
                entrySet.stream().anyMatch(e -> "b".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())));
        assertTrue("Entry for key 'c' missing",
                entrySet.stream().anyMatch(e -> "c".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));

        // the returned set must be unmodifiable
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("d", 4));
            fail("Expected UnsupportedOperationException when adding to the entry set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // changes to the underlying cache after entrySet() should not affect the snapshot
        cache.put("d", 4);
        assertEquals("Entry set should remain a snapshot and not reflect later puts", 3, entrySet.size());
        assertFalse("Entry set should not contain the newly added key 'd'",
                entrySet.stream().anyMatch(e -> "d".equals(e.getKey())));
    }
}
