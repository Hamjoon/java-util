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
     *   <li>When the number of entries exceeds the configured capacity, the cache schedules an immediate cleanup.</li>
     * </ul>
     */
    @Test
    public void testPut() {
        // -----------------------------------------------------------------
        // Create a cache with a tiny capacity (2) so we can trigger the
        // cleanup logic quickly.  The constructor used here matches the
        // public API of ThreadedLRUCacheStrategy (capacity, cleanupIntervalMs).
        // -----------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<String, String>(2, 100L) {
            private boolean cleanupScheduled = false;

            @Override
            protected void scheduleImmediateCleanup() {
                // Record that the cleanup was requested.
                cleanupScheduled = true;
            }

            /** Expose the flag for the test. */
            boolean isCleanupScheduled() {
                return cleanupScheduled;
            }
        };

        // -----------------------------------------------------------------
        // 1. Insert a brand‑new entry – expect a null return value.
        // -----------------------------------------------------------------
        assertNull("First insertion of a new key should return null",
                cache.put("key1", "value1"));

        // -----------------------------------------------------------------
        // 2. Insert the same key again – expect the previous value to be returned.
        // -----------------------------------------------------------------
        String previous = cache.put("key1", "value1‑replaced");
        assertThat("Replacing an existing key should return the old value",
                previous, Matchers.is("value1"));

        // -----------------------------------------------------------------
        // 3. Fill the cache to its capacity and then exceed it.
        //    The third insertion should cause scheduleImmediateCleanup() to be called.
        // -----------------------------------------------------------------
        // Cache currently holds 1 entry ("key1").
        cache.put("key2", "value2"); // size == 2 (capacity reached)
        // At this point cleanup must NOT have been scheduled yet.
        assertFalse("Cleanup should not be scheduled before capacity is exceeded",
                ((ThreadedLRUCacheStrategy<?, ?>) cache).isCleanupScheduled());

        // Adding a third distinct key exceeds the capacity (2) → triggers cleanup.
        cache.put("key3", "value3");
        assertTrue("Cleanup should be scheduled once capacity is exceeded",
                ((ThreadedLRUCacheStrategy<?, ?>) cache).isCleanupScheduled());
    }
}
