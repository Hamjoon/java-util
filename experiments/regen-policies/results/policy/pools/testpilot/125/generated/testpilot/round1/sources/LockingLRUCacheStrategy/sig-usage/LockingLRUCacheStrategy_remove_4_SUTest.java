package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_SUTest {

    @Test
    public void testRemove() {
        // Create a cache with a modest max size (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache with two entries
        cache.put("first", 100);
        cache.put("second", 200);

        // Verify that the entries are present
        assertEquals(Integer.valueOf(100), cache.get("first"));
        assertEquals(Integer.valueOf(200), cache.get("second"));
        assertEquals(2, cache.size());

        // Remove an existing key and verify the returned value
        Integer removedValue = cache.remove("first");
        assertEquals(Integer.valueOf(100), removedValue);

        // The removed key should no longer be in the cache
        assertNull(cache.get("first"));
        // The other entry must still be present
        assertEquals(Integer.valueOf(200), cache.get("second"));
        // Size must have decreased by one
        assertEquals(1, cache.size());

        // Attempt to remove a key that does not exist – should return null and not affect size
        Integer nonExistingRemoval = cache.remove("non‑existent");
        assertNull(nonExistingRemoval);
        assertEquals(1, cache.size());

        // Finally, remove the remaining entry and ensure the cache becomes empty
        Integer lastRemoved = cache.remove("second");
        assertEquals(Integer.valueOf(200), lastRemoved);
        assertNull(cache.get("second"));
        assertEquals(0, cache.size());
    }
}
