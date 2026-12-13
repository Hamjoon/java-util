package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SBUTest {

    @Test
    public void testClear() {
        // Create a TTLCache with a generous TTL (milliseconds) so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L);

        // Populate the cache
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that the entries are present
        assertEquals("Cache should contain two entries before clear()", 2, cache.size());
        assertNotNull("Entry 'first' should be present", cache.get("first"));
        assertNotNull("Entry 'second' should be present", cache.get("second"));

        // Invoke the method under test
        cache.clear();

        // Verify that the cache is empty and that previously stored keys are no longer retrievable
        assertEquals("Cache should be empty after clear()", 0, cache.size());
        assertTrue("Cache should report empty after clear()", cache.isEmpty());
        assertNull("Entry 'first' should be null after clear()", cache.get("first"));
        assertNull("Entry 'second' should be null after clear()", cache.get("second"));
    }
}
