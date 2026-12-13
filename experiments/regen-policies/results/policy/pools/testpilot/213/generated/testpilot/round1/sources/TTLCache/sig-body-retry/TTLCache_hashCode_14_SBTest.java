package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // Create a TTLCache with a modest capacity and TTL (values are irrelevant for hashCode)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 1000L);

        // Populate the cache – insertion order is the order used by hashCode()
        cache.put("key1", 10);
        cache.put("key2", 20);
        cache.put(null, null);   // test handling of null keys/values

        // Manually compute the expected hash code using the algorithm from TTLCache#hashCode()
        int expected = 1;
        // entry 1: "key1" / 10
        expected = 31 * expected + "key1".hashCode();
        expected = 31 * expected + Integer.valueOf(10).hashCode();
        // entry 2: "key2" / 20
        expected = 31 * expected + "key2".hashCode();
        expected = 31 * expected + Integer.valueOf(20).hashCode();
        // entry 3: null / null
        expected = 31 * expected + 0; // null key
        expected = 31 * expected + 0; // null value

        // Verify that the cache's hashCode matches the manually computed value
        int actualHash = cache.hashCode();
        assertEquals("Hash code should match the expected calculation", expected, actualHash);

        // Re‑invoke hashCode to ensure it is stable when the cache is unchanged
        assertEquals("Hash code should be stable across calls", actualHash, cache.hashCode());

        // Modify the cache and confirm that the hash code changes
        cache.remove("key1");
        int alteredHash = cache.hashCode();
        assertNotEquals("Hash code should change after mutation", actualHash, alteredHash);
    }
}
