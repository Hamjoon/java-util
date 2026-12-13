package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_hashCode_15_SUTest {

    @Test
    public void testHashCode() {
        // Create two caches with identical contents and verify that their hashCodes are equal
        LRUCache<String, Integer> cacheA = new LRUCache<>(5);
        LRUCache<String, Integer> cacheB = new LRUCache<>(5);

        cacheA.put("one", 1);
        cacheA.put("two", 2);
        cacheA.put("three", 3);

        cacheB.put("one", 1);
        cacheB.put("two", 2);
        cacheB.put("three", 3);

        // hashCode must be consistent for the same object
        int firstHash = cacheA.hashCode();
        int secondHash = cacheA.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", firstHash, secondHash);

        // Two caches with the same mappings should produce the same hashCode
        assertEquals("Caches with identical entries must have identical hashCodes",
                cacheA.hashCode(), cacheB.hashCode());

        // Changing the content of one cache must change its hashCode
        cacheB.put("four", 4);
        assertNotEquals("Cache hashCode should change when its contents change",
                cacheA.hashCode(), cacheB.hashCode());
    }
}
