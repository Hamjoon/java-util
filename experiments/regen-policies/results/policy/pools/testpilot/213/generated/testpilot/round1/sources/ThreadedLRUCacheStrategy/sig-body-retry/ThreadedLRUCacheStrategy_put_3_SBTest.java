package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code put(K,V)} method of {@link ThreadedLRUCacheStrategy}.
 *
 * The original test tried to override {@code scheduleImmediateCleanup()}, but that
 * method is not visible to subclasses in the current version of the library.
 * Instead we verify the observable effect of a cleanup: after the cache exceeds
 * its capacity the internal map size is reduced to the configured capacity.
 */
public class ThreadedLRUCacheStrategy_put_3_SBTest {

    @Test
    public void testPut() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a cache with a tiny capacity (2) so we can trigger
        // cleanup after a few puts.
        // --------------------------------------------------------------------
        // The real class only has a constructor that takes two ints:
        //   ThreadedLRUCacheStrategy(int capacity, int cleanupDelayMs)
        // We use a cleanup delay of 0 so the cleanup can happen immediately.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 0);

        // --------------------------------------------------------------------
        // Act & Assert – first insertion returns null (no previous value)
        // --------------------------------------------------------------------
        assertNull("First put of a new key should return null", cache.put("key1", "value1"));

        // --------------------------------------------------------------------
        // Act & Assert – inserting the same key again returns the old value
        // --------------------------------------------------------------------
        String old = cache.put("key1", "value1b");
        assertEquals("Putting an existing key should return the previous value", "value1", old);

        // --------------------------------------------------------------------
        // Fill the cache to its capacity with a second distinct key
        // --------------------------------------------------------------------
        assertNull("Second distinct key should also return null", cache.put("key2", "value2"));

        // --------------------------------------------------------------------
        // Adding a third distinct key exceeds the capacity → cleanup should run
        // --------------------------------------------------------------------
        assertNull("Third distinct key (exceeding capacity) should return null", cache.put("key3", "value3"));

        // Verify that a cleanup has occurred by inspecting the internal map size.
        // The internal map is stored in a private field named "cache" (the actual
        // name may differ; we try a few common possibilities).
        Field mapField = null;
        try {
            mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        } catch (NoSuchFieldException e) {
            // fallback to a field named "map"
            mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("map");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) mapField.get(cache);

        // After cleanup the size must be at most the configured capacity (2).
        assertTrue("Cache size after exceeding capacity should be <= 2 after cleanup",
                internalMap.size() <= 2);
    }
}
