package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two caches with identical configuration
        TTLCache<String, String> cacheA = new TTLCache<String, String>(3, 5_000L);
        TTLCache<String, String> cacheB = new TTLCache<String, String>(3, 5_000L);

        // 1. Both empty caches should have the same hash code
        assertEquals("Empty caches must produce identical hash codes", cacheA.hashCode(), cacheB.hashCode());

        // 2. Populate both caches with the same entries
        cacheA.put("key1", "value1");
        cacheA.put("key2", "value2");
        cacheB.put("key1", "value1");
        cacheB.put("key2", "value2");

        // After identical content, hash codes must still match
        assertEquals("Caches with identical content must produce identical hash codes", cacheA.hashCode(), cacheB.hashCode());

        // 3. Change one cache – its hash code must diverge from the unchanged cache
        cacheA.put("key3", "value3");
        assertNotEquals("Caches with different content must produce different hash codes", cacheA.hashCode(), cacheB.hashCode());

        // 4. Verify hashCode consistency on an unchanged cache
        int expectedHash = cacheB.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations", expectedHash, cacheB.hashCode());
        assertEquals("hashCode must be consistent across multiple invocations", expectedHash, cacheB.hashCode());
    }
}
