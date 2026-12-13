package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_STest {

    @Test
    public void testIsEmpty() {
        // Explicitly specify the generic types for the constructor to avoid inference issues.
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 1000L);

        // A newly created cache should be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify that the cache is no longer empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());

        // Remove the entry and verify that the cache becomes empty again.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());
    }
}
