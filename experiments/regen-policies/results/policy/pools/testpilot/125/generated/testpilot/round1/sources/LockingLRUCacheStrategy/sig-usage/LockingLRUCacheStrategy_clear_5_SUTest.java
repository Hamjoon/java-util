package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SUTest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(10);

        // Populate the cache with a few entries
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that the entries are present
        assertEquals("Cache should contain three entries before clear", 3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Invoke the method under test
        cache.clear();

        // After clear the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Entry 'one' should be removed after clear", cache.get("one"));
        assertNull("Entry 'two' should be removed after clear", cache.get("two"));
        assertNull("Entry 'three' should be removed after clear", cache.get("three"));

        // The cache must still be usable after being cleared
        cache.put("four", 4);
        assertEquals("Cache should contain the newly added entry after clear", 1, cache.size());
        assertEquals(Integer.valueOf(4), cache.get("four"));
    }
}
