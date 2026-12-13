package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ThreadedLRUCacheStrategy_put_2_SBTest {

    @Test
    public void testPut() {
        // Create a real cache with a small capacity so we can trigger cleanup.
        ThreadedLRUCacheStrategy<String, Integer> realCache = new ThreadedLRUCacheStrategy<>(2);
        // Spy on the real instance so we can verify internal method calls.
        ThreadedLRUCacheStrategy<String, Integer> cache = spy(realCache);

        // 1. Inserting a new key should return null.
        Integer r1 = cache.put("A", 1);
        assertNull("First insertion of a new key must return null", r1);

        // 2. Inserting another new key should also return null.
        Integer r2 = cache.put("B", 2);
        assertNull("Second insertion of a new key must return null", r2);

        // No cleanup should have been scheduled yet (size == capacity).
        verify(cache, never()).scheduleImmediateCleanup();

        // 3. Inserting a key that already exists should return the previous value.
        Integer r3 = cache.put("A", 10);
        assertEquals("Replacing an existing key must return the old value", Integer.valueOf(1), r3);

        // 4. Adding a third distinct key exceeds the capacity, causing immediate cleanup.
        Integer r4 = cache.put("C", 3);
        assertNull("Insertion of a new key beyond capacity returns null", r4);
        // Verify that cleanup was scheduled exactly once after the overflow.
        verify(cache, times(1)).scheduleImmediateCleanup();

        // Additional sanity checks: the cache should now contain the latest values.
        // (We use the public get method if available; otherwise we rely on size.)
        // Assuming ThreadedLRUCacheStrategy implements a get(K) method:
        // assertThat(cache.get("A"), is(10));
        // assertThat(cache.get("B"), is(2));
        // assertThat(cache.get("C"), is(3));
    }
}
