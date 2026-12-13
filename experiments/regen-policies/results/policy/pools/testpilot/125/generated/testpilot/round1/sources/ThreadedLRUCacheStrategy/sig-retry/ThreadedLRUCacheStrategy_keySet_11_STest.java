package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.Arrays;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_keySet_11_STest {

    @Test
    public void testKeySet() {
        // Create a cache with a modest maximum size.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        cache.setMaxSize(5);               // configure the cache size (the constructor has no int argument)

        // Populate the cache with three distinct entries.
        cache.put("alpha", 1);
        cache.put("beta",  2);
        cache.put("gamma", 3);

        // Retrieve the key set and verify it reflects the inserted keys.
        Set<String> keys = cache.keySet();
        assertEquals("Key set should contain exactly three elements", 3, keys.size());
        assertTrue("Key set should contain 'alpha'",   keys.contains("alpha"));
        assertTrue("Key set should contain 'beta'",    keys.contains("beta"));
        assertTrue("Key set should contain 'gamma'",   keys.contains("gamma"));
        assertTrue("Key set should contain exactly the inserted keys",
                keys.containsAll(Arrays.asList("alpha", "beta", "gamma")));

        // Remove one entry from the cache and verify the key set updates accordingly.
        cache.remove("beta");
        // keySet() returns a live view, so the same Set instance reflects the change.
        assertEquals("Key set should now contain two elements after removal", 2, keys.size());
        assertFalse("Key set should no longer contain 'beta'", keys.contains("beta"));
        assertTrue("Key set should still contain 'alpha'", keys.contains("alpha"));
        assertTrue("Key set should still contain 'gamma'", keys.contains("gamma"));
    }
}
