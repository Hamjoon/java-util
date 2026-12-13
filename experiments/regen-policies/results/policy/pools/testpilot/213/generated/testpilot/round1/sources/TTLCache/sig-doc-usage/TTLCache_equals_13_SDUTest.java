package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_equals_13_SDUTest {

    @Test
    public void testEquals() {
        // Create two caches with identical contents
        TTLCache<String, Integer> cacheA = new TTLCache<>();
        cacheA.put("one", 1);
        cacheA.put("two", 2);

        TTLCache<String, Integer> cacheB = new TTLCache<>();
        cacheB.put("one", 1);
        cacheB.put("two", 2);

        // Equality should be true in both directions
        assertTrue("Caches with identical entries should be equal", cacheA.equals(cacheB));
        assertTrue("Symmetric equality failed", cacheB.equals(cacheA));

        // Create a cache with a different value for one key
        TTLCache<String, Integer> cacheC = new TTLCache<>();
        cacheC.put("one", 1);
        cacheC.put("two", 3); // different value

        // Equality should be false
        assertFalse("Caches with differing entries should not be equal", cacheA.equals(cacheC));

        // Equality with null should be false
        assertFalse("Cache should not be equal to null", cacheA.equals(null));

        // Equality with an object of a different type should be false
        assertFalse("Cache should not be equal to an unrelated object", cacheA.equals("some string"));
    }
}
