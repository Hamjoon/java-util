package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_14_SDTest {

    @Test
    public void testToString() {
        // 1. Verify empty cache representation
        LockingLRUCacheStrategy<String, Integer> emptyCache = new LockingLRUCacheStrategy<>(5);
        assertEquals("{}", emptyCache.toString());

        // 2. Populate cache and manipulate access order
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("A", 1);   // most‑recent: A
        cache.put("B", 2);   // most‑recent: B, A
        cache.put("C", 3);   // most‑recent: C, B, A

        // Access "B" to make it most‑recent
        assertEquals(Integer.valueOf(2), cache.get("B")); // order should become B, C, A

        // 3. Verify string representation reflects LRU order (most‑recent first)
        String expected = "{B=2, C=3, A=1}";
        assertEquals(expected, cache.toString());
    }
}
