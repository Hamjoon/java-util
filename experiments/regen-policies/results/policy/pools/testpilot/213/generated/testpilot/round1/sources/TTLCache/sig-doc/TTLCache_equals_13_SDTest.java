package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_equals_13_SDTest {

    @Test
    public void testEquals() {
        // two empty caches should be equal
        TTLCache<String, String> empty1 = new TTLCache<>();
        TTLCache<String, String> empty2 = new TTLCache<>();
        assertTrue("Two empty caches must be equal", empty1.equals(empty2));
        assertTrue("Symmetry: empty2 should equal empty1", empty2.equals(empty1));

        // caches with identical content should be equal
        TTLCache<String, String> cacheA = new TTLCache<>();
        TTLCache<String, String> cacheB = new TTLCache<>();
        cacheA.put("key1", "value1");
        cacheA.put("key2", "value2");
        cacheB.put("key1", "value1");
        cacheB.put("key2", "value2");
        assertTrue("Caches with same entries must be equal", cacheA.equals(cacheB));
        assertTrue("Symmetry with same entries", cacheB.equals(cacheA));

        // caches that differ by one entry must not be equal
        TTLCache<String, String> cacheC = new TTLCache<>();
        cacheC.put("key1", "value1");
        cacheC.put("key2", "DIFFERENT");
        assertFalse("Caches with different values must not be equal", cacheA.equals(cacheC));
        assertFalse("Symmetry with different values", cacheC.equals(cacheA));

        // caches that differ by key must not be equal
        TTLCache<String, String> cacheD = new TTLCache<>();
        cacheD.put("key1", "value1");
        cacheD.put("key3", "value2");
        assertFalse("Caches with different keys must not be equal", cacheA.equals(cacheD));

        // comparison with null must return false
        assertFalse("Cache must not be equal to null", cacheA.equals(null));

        // comparison with an unrelated type must return false
        assertFalse("Cache must not be equal to an object of another class", cacheA.equals("some string"));
    }
}
