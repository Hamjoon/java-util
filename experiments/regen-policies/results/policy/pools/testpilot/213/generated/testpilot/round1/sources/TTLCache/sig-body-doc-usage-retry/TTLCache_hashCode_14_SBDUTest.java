package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBDUTest {

    @Test
    public void testHashCode() {
        // Create two caches with identical contents
        TTLCache<Integer, String> cacheA = new TTLCache<Integer, String>(10, 1_000L);
        TTLCache<Integer, String> cacheB = new TTLCache<Integer, String>(10, 1_000L);

        cacheA.put(1, "one");
        cacheA.put(2, "two");
        cacheA.put(3, "three");

        cacheB.put(1, "one");
        cacheB.put(2, "two");
        cacheB.put(3, "three");

        // The hash codes must be equal because the caches contain the same entries
        int hashA1 = cacheA.hashCode();
        int hashB1 = cacheB.hashCode();
        assertEquals("Hash codes should be equal for identical caches", hashA1, hashB1);

        // Re‑invoke hashCode to ensure it is deterministic (does not change between calls)
        assertEquals("Hash code should be deterministic", hashA1, cacheA.hashCode());

        // Change one cache and verify the hash codes diverge
        cacheB.put(4, "four");
        int hashB2 = cacheB.hashCode();
        assertNotEquals("Hash codes should differ after mutation", hashA1, hashB2);
    }
}
