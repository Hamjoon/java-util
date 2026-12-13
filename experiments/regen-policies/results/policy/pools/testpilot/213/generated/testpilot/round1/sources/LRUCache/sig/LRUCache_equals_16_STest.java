package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_equals_16_STest {

    @Test
    public void testEquals() {
        // Create two caches with the same max size and the same contents
        LRUCache<Integer, String> cacheA = new LRUCache<>(3);
        LRUCache<Integer, String> cacheB = new LRUCache<>(3);

        cacheA.put(1, "one");
        cacheA.put(2, "two");
        cacheB.put(1, "one");
        cacheB.put(2, "two");

        // Reflexive
        assertTrue(cacheA.equals(cacheA));

        // Symmetric and content‑based equality
        assertTrue(cacheA.equals(cacheB));
        assertTrue(cacheB.equals(cacheA));

        // Different content -> not equal
        cacheB.put(3, "three");
        assertFalse(cacheA.equals(cacheB));
        assertFalse(cacheB.equals(cacheA));

        // Null comparison -> not equal
        assertFalse(cacheA.equals(null));

        // Different type -> not equal
        assertFalse(cacheA.equals("some string"));
    }
}
