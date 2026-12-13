package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link LockingLRUCacheStrategy#keySet()}.
 */
public class LockingLRUCacheStrategy_keySet_11_STest {

    @Test
    public void testKeySet() {
        // Create a cache strategy with a generous capacity so eviction does not interfere.
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with a few entries.
        strategy.put("alpha", 1);
        strategy.put("beta", 2);
        strategy.put("gamma", 3);

        // Retrieve the key set and verify it contains exactly the inserted keys.
        Set<String> keys = strategy.keySet();
        assertThat(keys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(3, keys.size());

        // Remove one entry via the cache and ensure the key set reflects the change.
        strategy.remove("beta");
        keys = strategy.keySet(); // refresh the view
        assertFalse(keys.contains("beta"));
        assertTrue(keys.contains("alpha"));
        assertTrue(keys.contains("gamma"));
        assertEquals(2, keys.size());

        // Add a new entry and verify the key set updates accordingly.
        strategy.put("delta", 4);
        keys = strategy.keySet(); // refresh the view again
        assertTrue(keys.contains("delta"));
        assertEquals(3, keys.size());

        // Finally, clear the cache and confirm the key set becomes empty.
        strategy.clear();
        assertTrue(strategy.keySet().isEmpty());
    }
}
