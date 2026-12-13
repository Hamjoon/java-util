package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_equals_13_SUTest {

    @Test
    public void testEquals() {
        // Create two caches with the same TTL value
        TTLCache<String, Integer> cache1 = new TTLCache<>(1000L);
        TTLCache<String, Integer> cache2 = new TTLCache<>(1000L);

        // Populate both caches with identical data
        cache1.put("one", 1);
        cache2.put("one", 1);

        // Basic equality – same contents, same TTL
        assertTrue("Caches with identical entries should be equal", cache1.equals(cache2));
        assertTrue("Equality should be symmetric", cache2.equals(cache1));

        // Add an extra entry to one cache – they should now differ
        cache2.put("two", 2);
        assertFalse("Caches with different entries must not be equal", cache1.equals(cache2));

        // Equality must return false for null
        assertFalse("Cache should not be equal to null", cache1.equals(null));

        // Equality must return false for objects of a different type
        assertFalse("Cache should not be equal to an unrelated object", cache1.equals("some string"));
    }
}
