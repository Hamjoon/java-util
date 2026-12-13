package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SUTest {

    @Test
    public void testHashCode() {
        // Create three caches with a long TTL so entries do not expire during the test
        TTLCache<String, Integer> cache1 = new TTLCache<>(10_000L); // 10 seconds TTL
        TTLCache<String, Integer> cache2 = new TTLCache<>(10_000L);
        TTLCache<String, Integer> cache3 = new TTLCache<>(10_000L);

        // Populate cache1 and cache2 with identical entries
        cache1.put("alpha", 1);
        cache1.put("beta", 2);
        cache2.put("alpha", 1);
        cache2.put("beta", 2);

        // Populate cache3 with a different set of entries
        cache3.put("alpha", 1);
        cache3.put("beta", 2);
        cache3.put("gamma", 3); // extra entry makes the hash different

        // Consistency: multiple invocations on the same instance must return the same value
        int firstHash = cache1.hashCode();
        int secondHash = cache1.hashCode();
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);

        // Equality of hash codes for caches with identical contents
        assertEquals("Caches with identical entries should have identical hashCodes",
                cache1.hashCode(), cache2.hashCode());

        // Different contents should (very likely) produce different hash codes
        // We use assertNotEquals which is available in JUnit 4.11+. If not available,
        // fall back to a simple inequality check.
        assertNotEquals("Caches with different entries should have different hashCodes",
                cache1.hashCode(), cache3.hashCode());
    }
}
