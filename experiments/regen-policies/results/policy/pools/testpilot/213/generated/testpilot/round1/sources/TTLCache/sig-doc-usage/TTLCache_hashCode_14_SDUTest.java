package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SDUTest {

    @Test
    public void testHashCode() {
        // Two caches with identical contents must have identical hash codes
        TTLCache<String, Integer> cache1 = new TTLCache<>(1000);
        TTLCache<String, Integer> cache2 = new TTLCache<>(1000);
        cache1.put("alpha", 1);
        cache1.put("beta", 2);
        cache2.put("alpha", 1);
        cache2.put("beta", 2);

        assertEquals("Caches with same entries should have same hashCode",
                cache1.hashCode(), cache2.hashCode());

        // Hash code must be stable for the same instance when its contents do not change
        int firstHash = cache1.hashCode();
        assertEquals("hashCode should be stable across calls", firstHash, cache1.hashCode());

        // Changing the contents must affect the hash code
        cache2.put("gamma", 3);
        assertNotEquals("Caches with different entries should have different hashCodes",
                cache1.hashCode(), cache2.hashCode());

        // Two empty caches must also produce the same hash code
        TTLCache<String, Integer> emptyCacheA = new TTLCache<>(1000);
        TTLCache<String, Integer> emptyCacheB = new TTLCache<>(1000);
        assertEquals("Empty caches should have identical hashCodes",
                emptyCacheA.hashCode(), emptyCacheB.hashCode());
    }
}
