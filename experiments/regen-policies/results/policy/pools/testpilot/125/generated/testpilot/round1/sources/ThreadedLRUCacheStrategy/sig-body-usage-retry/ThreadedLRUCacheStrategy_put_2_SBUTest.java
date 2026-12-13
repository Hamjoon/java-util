package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Tests the {@code put(K,V)} method of {@link ThreadedLRUCacheStrategy}.
 */
public class ThreadedLRUCacheStrategy_put_2_SBUTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>Putting a new key returns {@code null}.</li>
     *   <li>Putting a key that already exists returns the previous value.</li>
     *   <li>When the number of entries exceeds the configured capacity, the cache evicts the
     *       least‑recently‑used entry.</li>
     * </ul>
     */
    @Test
    public void testPut() {
        // -----------------------------------------------------------------
        // Create a cache with a tiny capacity (2) so we can trigger the
        // eviction logic quickly.  The constructor used here matches the
        // public API of ThreadedLRUCacheStrategy (capacity, cleanupIntervalMs).
        // -----------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, String> cache =
                new ThreadedLRUCacheStrategy<String, String>(2, 100);

        // -----------------------------------------------------------------
        // 1. Insert a brand‑new entry – expect a null return value.
        // -----------------------------------------------------------------
        assertNull("First insertion of a new key should return null",
                cache.put("key1", "value1"));

        // -----------------------------------------------------------------
        // 2. Insert the same key again – expect the previous value to be returned.
        // -----------------------------------------------------------------
        String previous = cache.put("key1", "value1-replaced");
        assertThat("Replacing an existing key should return the old value",
                previous, Matchers.is("value1"));

        // -----------------------------------------------------------------
        // 3. Fill the cache to its capacity and then exceed it.
        //    The third insertion should cause the LRU entry to be evicted.
        // -----------------------------------------------------------------
        cache.put("key2", "value2"); // cache now at capacity (2 entries)

        // At this point the cache should contain key1 and key2.
        assertEquals("value1-replaced", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Adding a third distinct key exceeds the capacity → eviction of the LRU entry (key1).
        cache.put("key3", "value3");

        // key1 should have been evicted, key2 and key3 should be present.
        assertNull("Least‑recently‑used entry (key1) should have been evicted", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));
    }
}
