package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests for {@link TTLCache#keySet()}.
 */
public class TTLCache_keySet_10_STest {

    @Test
    public void testKeySet() {
        // Create a cache with the default constructor (no size/TTL limits for this test)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Populate the cache
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Obtain the key set view
        Set<String> keys = cache.keySet();

        // The key set should contain exactly the three inserted keys
        assertThat("Initial key set content", keys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals("Initial key set size", 3, keys.size());

        // Remove a key directly from the cache and verify the view reflects the change
        cache.remove("beta");
        assertFalse("Key set should no longer contain removed key", keys.contains("beta"));
        assertEquals("Key set size after removal", 2, keys.size());

        // Add a new entry and verify the view updates automatically
        cache.put("delta", 4);
        assertTrue("Key set should contain newly added key", keys.contains("delta"));
        assertThat("Key set after addition", keys, Matchers.containsInAnyOrder("alpha", "gamma", "delta"));
        assertEquals("Key set size after addition", 3, keys.size());

        // Clear the cache and ensure the key set becomes empty
        cache.clear();
        assertTrue("Key set should be empty after clear", keys.isEmpty());
        assertEquals("Key set size after clear", 0, keys.size());
    }
}
