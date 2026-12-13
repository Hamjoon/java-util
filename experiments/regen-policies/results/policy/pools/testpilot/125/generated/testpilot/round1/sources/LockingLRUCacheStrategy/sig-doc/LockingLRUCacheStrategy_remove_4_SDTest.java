package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LockingLRUCacheStrategy#remove(Object)}.
 */
public class LockingLRUCacheStrategy_remove_4_SDTest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache.
        cache.put("alpha", 10);
        cache.put("beta", 20);
        cache.put("gamma", 30);

        // Verify initial state.
        assertEquals(Integer.valueOf(10), cache.get("alpha"));
        assertEquals(Integer.valueOf(20), cache.get("beta"));
        assertEquals(Integer.valueOf(30), cache.get("gamma"));
        assertThat(cache.size(), Matchers.is(3));

        // Remove an existing entry and verify the returned value.
        Integer removed = cache.remove("beta");
        assertEquals(Integer.valueOf(20), removed);

        // The removed key should no longer be present.
        assertNull(cache.get("beta"));
        // Size should have decreased by one.
        assertThat(cache.size(), Matchers.is(2));

        // Removing a non‑existent key should return null and leave the cache unchanged.
        Integer notPresent = cache.remove("delta");
        assertNull(notPresent);
        assertThat(cache.size(), Matchers.is(2));

        // Ensure other entries are still intact.
        assertEquals(Integer.valueOf(10), cache.get("alpha"));
        assertEquals(Integer.valueOf(30), cache.get("gamma"));
    }
}
