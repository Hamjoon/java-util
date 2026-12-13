package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two caches with identical contents
        TTLCache<String, Integer> cache1 = new TTLCache<String, Integer>();
        cache1.put("alpha", 1);
        cache1.put("beta", 2);
        cache1.put("gamma", 3);

        TTLCache<String, Integer> cache2 = new TTLCache<String, Integer>();
        cache2.put("alpha", 1);
        cache2.put("beta", 2);
        cache2.put("gamma", 3);

        // Hash code must be consistent across multiple invocations
        int hc1First = cache1.hashCode();
        int hc1Second = cache1.hashCode();
        assertEquals("hashCode should be stable across calls", hc1First, hc1Second);

        // Two caches with the same mappings must have the same hash code
        assertEquals("Caches with identical entries should have equal hashCodes",
                cache1.hashCode(), cache2.hashCode());

        // A cache with a different mapping must produce a different hash code
        TTLCache<String, Integer> cache3 = new TTLCache<String, Integer>();
        cache3.put("alpha", 1);
        cache3.put("beta", 2);
        cache3.put("gamma", 99); // different value for "gamma"

        assertNotEquals("Caches with different entries should have different hashCodes",
                cache1.hashCode(), cache3.hashCode());

        // Adding an extra entry changes the hash code
        int hcBefore = cache1.hashCode();
        cache1.put("delta", 4);
        int hcAfter = cache1.hashCode();
        assertNotEquals("Adding a new entry must change the hashCode", hcBefore, hcAfter);
    }
}
