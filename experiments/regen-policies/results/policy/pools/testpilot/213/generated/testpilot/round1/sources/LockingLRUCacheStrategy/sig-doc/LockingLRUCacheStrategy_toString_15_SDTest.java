package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_15_SDTest {

    @Test
    public void testToString() {
        // Create a cache with a capacity of 3 entries
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(3);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" to make it the most‑recently‑used entry
        cache.get("a");

        // Expected LRU order: most recent first -> a, c, b
        String expected = "{a=1, c=3, b=2}";
        assertEquals("Cache string representation should reflect LRU order after access", expected, cache.toString());

        // Remove all entries and verify the empty representation
        cache.clear();
        assertEquals("Empty cache should be represented as {}", "{}", cache.toString());
    }
}
