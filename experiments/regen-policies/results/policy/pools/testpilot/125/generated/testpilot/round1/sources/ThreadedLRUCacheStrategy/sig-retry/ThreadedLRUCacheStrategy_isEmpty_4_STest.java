package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ThreadedLRUCacheStrategy_isEmpty_4_STest {

    @Test
    public void testIsEmpty() throws Exception {
        // create a cache with a modest max size and a reasonable concurrency level
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 4);

        // freshly created cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // inject an entry directly via reflection (avoids reliance on public put/remove API)
        Field mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> internalMap =
                (ConcurrentHashMapNullSafe<String, Integer>) mapField.get(cache);
        internalMap.put("one", 1);

        // after adding an entry the cache must report non‑empty
        assertFalse("Cache should report non‑empty after an entry is added", cache.isEmpty());

        // clear the internal map and verify the cache is empty again
        internalMap.clear();
        assertTrue("Cache should be empty after clearing all entries", cache.isEmpty());
    }
}
