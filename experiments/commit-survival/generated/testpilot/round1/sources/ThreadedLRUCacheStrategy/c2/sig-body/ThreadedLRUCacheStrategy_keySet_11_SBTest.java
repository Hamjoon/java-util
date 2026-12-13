package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.Arrays;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // create a cache with a modest capacity
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5);

        // populate the cache
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // obtain the key set
        Set<String> keySet = cache.keySet();

        // the set must contain exactly the inserted keys
        assertEquals(3, keySet.size());
        assertTrue(keySet.containsAll(Arrays.asList("alpha", "beta", "gamma")));

        // the returned set must be unmodifiable
        try {
            keySet.add("delta");
            fail("Expected UnsupportedOperationException when adding to the key set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // modify the underlying cache after the snapshot was taken
        cache.put("delta", 4);
        cache.remove("alpha");   // remove an existing entry (if supported)

        // the original snapshot must remain unchanged
        assertEquals(3, keySet.size());
        assertFalse(keySet.contains("delta"));
        assertTrue(keySet.contains("beta"));
        assertTrue(keySet.contains("gamma"));
        assertTrue(keySet.contains("alpha")); // still present in the snapshot

        // a fresh call to keySet must reflect the current state of the cache
        Set<String> refreshedKeySet = cache.keySet();
        assertEquals(3, refreshedKeySet.size()); // alpha removed, delta added
        assertTrue(refreshedKeySet.containsAll(Arrays.asList("beta", "gamma", "delta")));
        assertFalse(refreshedKeySet.contains("alpha"));
    }
}
