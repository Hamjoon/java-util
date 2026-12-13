package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_14_SBDUTest {

    @Test
    public void testToString() {
        // Create a cache with a small capacity so we can easily predict ordering.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Empty cache should be represented by empty braces.
        assertEquals("{}", cache.toString());

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" to make it the most‑recently‑used entry.
        cache.get("a");

        // The toString implementation iterates from the most‑recently‑used (head) to the
        // least‑recently‑used (tail). After the access above the expected order is:
        // a (most recent), c, b (least recent).
        String expected = "{a=1, c=3, b=2}";
        assertEquals(expected, cache.toString());
    }
}
