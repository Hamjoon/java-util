package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_SDUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small max size (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);

        // A newly created cache must be empty
        assertTrue("Newly created cache should be empty", cache.isEmpty());

        // After adding an entry the cache must no longer be empty
        cache.put("key1", "value1");
        assertFalse("Cache with an entry should not be empty", cache.isEmpty());

        // Removing the entry (or clearing the cache) should make it empty again
        cache.clear();
        assertTrue("Cache after clear should be empty again", cache.isEmpty());
    }
}
