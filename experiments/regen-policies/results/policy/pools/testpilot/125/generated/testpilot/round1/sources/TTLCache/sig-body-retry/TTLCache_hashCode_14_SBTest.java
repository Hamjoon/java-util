package com.cedarsoftware.util;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testHashCode() {
        // TTLCache in the library is not generic, so we use a raw instance.
        TTLCache cache = new TTLCache();

        // Populate the cache with a mixture of normal and null keys/values
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put(null, 3);
        cache.put("c", null);

        // Compute the expected hash code using the same algorithm as TTLCache.hashCode()
        // (which mirrors AbstractMap's implementation: sum of entry hash codes)
        int expected = 0;
        for (Object o : cache.entrySet()) {
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) o;
            int keyHash = entry.getKey() == null ? 0 : entry.getKey().hashCode();
            int valueHash = entry.getValue() == null ? 0 : entry.getValue().hashCode();
            expected += (keyHash ^ valueHash);
        }

        // Verify that the cache's hashCode matches the manually calculated value
        assertEquals("Hash code should match expected calculation", expected, cache.hashCode());

        // Mutate the cache and ensure the hash code changes accordingly
        cache.put("d", 4);
        assertNotEquals("Hash code should change after modification", expected, cache.hashCode());
    }
}
