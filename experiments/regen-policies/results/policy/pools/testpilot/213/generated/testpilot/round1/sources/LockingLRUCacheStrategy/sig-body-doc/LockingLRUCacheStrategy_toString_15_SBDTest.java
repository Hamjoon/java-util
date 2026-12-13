package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_15_SBDTest {

    @Test
    public void testToString() {
        // Create a cache with a capacity larger than the number of entries we will add
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access 'b' to move it to the most‑recently‑used position
        cache.get("b");

        // The expected LRU order is: most recent first -> b, c, a
        String expected = "{b=2, c=3, a=1}";

        // Verify that toString() reflects the correct order and formatting
        assertEquals(expected, cache.toString());
    }
}
