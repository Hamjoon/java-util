package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_hashCode_14_SUTest {

    @Test
    public void testHashCode() {
        // Create two caches with identical contents and verify they have the same hash code
        LRUCache<Integer, String> cache1 = new LRUCache<>(5);
        cache1.put(1, "one");
        cache1.put(2, "two");

        LRUCache<Integer, String> cache2 = new LRUCache<>(5);
        cache2.put(1, "one");
        cache2.put(2, "two");

        // hashCode should be stable for the same object
        int h1First = cache1.hashCode();
        int h1Second = cache1.hashCode();
        assertEquals("hashCode should be consistent across calls", h1First, h1Second);

        // Two caches with the same entries should produce the same hash code
        assertEquals("Caches with identical entries must have equal hashCodes",
                cache1.hashCode(), cache2.hashCode());

        // Changing the content of one cache must change its hash code
        cache2.put(3, "three");
        assertNotEquals("Cache hashCode must change when its contents change",
                cache1.hashCode(), cache2.hashCode());

        // Ensure that a cache with no entries has a deterministic hash code (typically 0 for empty maps)
        LRUCache<Integer, String> emptyCache = new LRUCache<>(5);
        assertEquals("Empty cache should have a deterministic hashCode", emptyCache.hashCode(), emptyCache.hashCode());
    }
}
