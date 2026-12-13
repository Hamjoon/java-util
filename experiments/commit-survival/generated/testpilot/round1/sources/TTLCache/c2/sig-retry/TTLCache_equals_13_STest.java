package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_equals_13_STest {

    @Test
    public void testEquals() {
        // Create two caches with identical configuration and identical contents
        TTLCache<String, String> cache1 = new TTLCache<String, String>(5, 1000L);
        TTLCache<String, String> cache2 = new TTLCache<String, String>(5, 1000L);

        cache1.put("key1", "value1");
        cache1.put("key2", "value2");

        cache2.put("key1", "value1");
        cache2.put("key2", "value2");

        // Reflexive
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // Symmetric and content equality
        assertTrue("Caches with same config and same entries should be equal", cache1.equals(cache2));
        assertTrue("Symmetric equality should hold", cache2.equals(cache1));

        // Equality with null should be false
        assertFalse("Cache should not be equal to null", cache1.equals(null));

        // Equality with an object of a different type should be false
        assertFalse("Cache should not be equal to an object of a different type", cache1.equals("some string"));

        // Change the TTL of the second cache – should break equality
        TTLCache<String, String> cache3 = new TTLCache<String, String>(5, 2000L);
        cache3.putAll(cache1);
        assertFalse("Caches with different TTL values should not be equal", cache1.equals(cache3));

        // Change the max size of the second cache – should break equality
        TTLCache<String, String> cache4 = new TTLCache<String, String>(10, 1000L);
        cache4.putAll(cache1);
        assertFalse("Caches with different maxSize values should not be equal", cache1.equals(cache4));

        // Add an extra entry to the second cache – should break equality
        TTLCache<String, String> cache5 = new TTLCache<String, String>(5, 1000L);
        cache5.putAll(cache1);
        cache5.put("extraKey", "extraValue");
        assertFalse("Caches with different entries should not be equal", cache1.equals(cache5));
    }
}
