package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_10_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a maximum size of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put(1, "alpha");
        cache.put(2, "bravo");
        cache.put(3, "charlie");

        // Basic positive and negative checks
        assertTrue("Cache should contain value \"bravo\"", cache.containsValue("bravo"));
        assertFalse("Cache should not contain value \"delta\"", cache.containsValue("delta"));

        // Insert a fourth entry, causing the least‑recently‑used entry (key 1) to be evicted
        cache.put(4, "delta");

        // Verify that the evicted value is no longer reported
        assertFalse("Evicted value \"alpha\" should no longer be present", cache.containsValue("alpha"));
        // Verify that the newly added value is present
        assertTrue("Cache should now contain value \"delta\"", cache.containsValue("delta"));

        // Verify that a null value can be stored and detected
        cache.put(5, null);
        assertTrue("Cache should report presence of a null value", cache.containsValue(null));

        // Ensure that containsValue does not mistakenly report a value that is present as absent
        assertTrue("Cache should still contain value \"bravo\"", cache.containsValue("bravo"));
    }
}
