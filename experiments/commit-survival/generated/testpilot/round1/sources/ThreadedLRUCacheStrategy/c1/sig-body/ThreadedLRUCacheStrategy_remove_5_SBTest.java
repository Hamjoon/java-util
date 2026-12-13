package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_5_SBTest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // 1. Insert a key/value pair.
        cache.put("alpha", 42);

        // 2. Removing an existing key should return the associated value.
        Integer removed = cache.remove("alpha");
        assertEquals(Integer.valueOf(42), removed);

        // 3. The key should no longer be present after removal.
        assertNull("Key should be absent after removal", cache.get("alpha"));

        // 4. Removing the same key again must return null.
        assertNull("Second removal of the same key must return null", cache.remove("alpha"));

        // 5. Removing a key that was never present must also return null.
        assertNull("Removal of a non‑existent key must return null", cache.remove("nonexistent"));
    }
}
