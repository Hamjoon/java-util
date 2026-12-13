package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ThreadedLRUCacheStrategy_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // create a cache strategy with a modest capacity.
        // ThreadedLRUCacheStrategy expects a capacity and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 4);

        // populate the cache
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // obtain the key set
        Set<String> keySet = cache.keySet();

        // verify that the set contains exactly the inserted keys
        assertEquals(3, keySet.size());
        assertTrue(keySet.containsAll(Arrays.asList("alpha", "beta", "gamma")));
        assertThat(keySet, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // the returned set must be unmodifiable
        try {
            keySet.add("delta");
            fail("Expected UnsupportedOperationException when adding to keySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            keySet.remove("alpha");
            fail("Expected UnsupportedOperationException when removing from keySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // modifications to the underlying cache after keySet() should not affect the previously obtained set
        cache.put("delta", 4);
        assertFalse("Original keySet should not reflect newly added key", keySet.contains("delta"));

        // a fresh call should see the new key
        Set<String> refreshedKeySet = cache.keySet();
        assertTrue("Refreshed keySet should contain the newly added key", refreshedKeySet.contains("delta"));
        assertEquals(4, refreshedKeySet.size());
        assertThat(refreshedKeySet, Matchers.containsInAnyOrder("alpha", "beta", "gamma", "delta"));
    }
}
