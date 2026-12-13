package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_equals_13_SUTest {

    @Test
    public void testEquals() {
        // Create two caches with identical content
        @SuppressWarnings("unchecked")
        TTLCache cache1 = new TTLCache();
        @SuppressWarnings("unchecked")
        TTLCache cache2 = new TTLCache();

        cache1.put("one", 1);
        cache1.put("two", 2);
        cache2.put("one", 1);
        cache2.put("two", 2);

        // Reflexive
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // Symmetric and content equality
        assertTrue("Caches with identical entries should be equal", cache1.equals(cache2));
        assertTrue("Symmetric equality should hold", cache2.equals(cache1));

        // Change content of one cache – equality must break
        cache2.put("three", 3);
        assertFalse("Caches with different entries should not be equal", cache1.equals(cache2));
        assertFalse("Symmetric inequality should hold", cache2.equals(cache1));

        // Null comparison
        assertFalse("Cache should not be equal to null", cache1.equals(null));

        // Different type comparison
        assertFalse("Cache should not be equal to an object of another class", cache1.equals("some string"));
    }
}
