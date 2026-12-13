package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_equals_13_STest {

    @Test
    public void testEquals() {
        // Create two caches with the same TTL and the same entries
        TTLCache<String, Integer> cache1 = new TTLCache<>(1000);
        TTLCache<String, Integer> cache2 = new TTLCache<>(1000);

        cache1.put("one", 1);
        cache1.put("two", 2);

        cache2.put("one", 1);
        cache2.put("two", 2);

        // Reflexive
        assertTrue(cache1.equals(cache1));

        // Symmetric & logical equality
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // Equality with null must be false
        assertFalse(cache1.equals(null));

        // Equality with an object of a different type must be false
        assertFalse(cache1.equals("not a cache"));

        // Change the content of cache2 – now they must not be equal
        cache2.put("three", 3);
        assertFalse(cache1.equals(cache2));
        assertFalse(cache2.equals(cache1));

        // Restore equality by removing the extra entry
        cache2.remove("three");
        assertTrue(cache1.equals(cache2));
    }
}
