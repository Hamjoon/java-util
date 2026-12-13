package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code put(K,V)} method of {@link ThreadedLRUCacheStrategy}.
 *
 * The test verifies three behaviours:
 * <ul>
 *   <li>Inserting a new key returns {@code null}.</li>
 *   <li>Inserting a key that already exists returns the previous value.</li>
 *   <li>When the cache size exceeds its capacity, {@code scheduleImmediateCleanup()}
 *       is invoked.</li>
 * </ul>
 */
public class ThreadedLRUCacheStrategy_put_3_SBUTest {

    @Test
    public void testPut() {
        // Create a cache with a tiny capacity so we can trigger cleanup easily.
        ThreadedLRUCacheStrategy<Integer, String> realCache = new ThreadedLRUCacheStrategy<>(1);
        // Spy on the real instance so we can verify internal method calls.
        ThreadedLRUCacheStrategy<Integer, String> cache = Mockito.spy(realCache);

        // Stub out the cleanup scheduling – we only want to know that it was called,
        // not to execute the actual cleanup logic.
        Mockito.doNothing().when(cache).scheduleImmediateCleanup();

        // --------------------------------------------------------------------
        // 1. Put a brand‑new entry – should return null and increase size to 1.
        // --------------------------------------------------------------------
        String result1 = cache.put(1, "one");
        assertNull("First insertion of a new key must return null", result1);
        assertThat("Cache size after first insertion", cache.size(), is(1));

        // --------------------------------------------------------------------
        // 2. Put the same key again – should return the previous value.
        // --------------------------------------------------------------------
        String result2 = cache.put(1, "uno");
        assertThat("Re‑inserting an existing key must return the old value",
                result2, is("one"));
        assertThat("Cache size must stay at capacity after updating an existing key",
                cache.size(), is(1));

        // --------------------------------------------------------------------
        // 3. Insert a different key, causing the size to exceed capacity.
        //    The method must return null (new key) and schedule cleanup.
        // --------------------------------------------------------------------
        String result3 = cache.put(2, "two");
        assertNull("Insertion of a new key that exceeds capacity must return null", result3);
        assertThat("Cache size after overflow insertion", cache.size(), is(2));

        // Verify that the cleanup scheduling method was invoked exactly once.
        Mockito.verify(cache, Mockito.times(1)).scheduleImmediateCleanup();
    }
}
