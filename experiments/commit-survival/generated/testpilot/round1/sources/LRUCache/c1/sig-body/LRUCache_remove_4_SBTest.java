package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LRUCache_remove_4_SBTest {

    @Test
    public void testRemove() {
        // Create a small LRUCache and fill it with a few entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Remove an existing key and verify the returned value
        String removed = cache.remove(2);
        assertEquals("two", removed);

        // The removed key must no longer be present
        assertFalse(cache.containsKey(2));

        // Other entries must remain untouched
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));

        // Removing a non‑existent key should return null and not change the cache size
        assertNull(cache.remove(99));
        assertEquals(2, cache.size());
    }
}
