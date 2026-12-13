package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link LockingLRUCacheStrategy#toString()} implementation.
 */
public class LockingLRUCacheStrategy_toString_14_SBDTest {

    @Test
    public void testToString() throws Exception {
        // Create a cache with a small capacity so we can easily predict ordering.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Empty cache should be represented by "{}"
        assertEquals("{}", cache.toString());

        // Insert three entries.  The most‑recently inserted entry should appear first.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        // Expected order: c (most recent), b, a (least recent)
        assertEquals("{c=3, b=2, a=1}", cache.toString());

        // Access "a" – this makes it the most‑recently used entry.
        cache.get("a");
        // Expected order after access: a, c, b
        assertEquals("{a=1, c=3, b=2}", cache.toString());

        // Add a fourth entry, causing the least‑recently used entry ("b") to be evicted.
        cache.put("d", 4);
        // Expected order: d (newest), a, c (b has been evicted)
        assertEquals("{d=4, a=1, c=3}", cache.toString());
    }
}
