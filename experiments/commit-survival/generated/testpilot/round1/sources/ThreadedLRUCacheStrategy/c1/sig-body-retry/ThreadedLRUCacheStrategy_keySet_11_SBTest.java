package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Collections;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#keySet()}.
 */
public class ThreadedLRUCacheStrategy_keySet_11_SBTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testKeySet() {
        // Create a cache with a generous max size.
        // The constructor of ThreadedLRUCacheStrategy does not accept a single generic
        // argument list with the diamond operator, so we use a raw‑type construction
        // and let the assignment perform the unchecked conversion.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy(10);

        // Populate the cache.
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Obtain the key set.
        Set<String> keySet = cache.keySet();

        // Verify the set contains exactly the keys we added.
        assertEquals("Key set size should match number of entries", 3, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keySet.contains("gamma"));
        assertThat("Key set should contain exactly the expected keys",
                keySet, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Verify the set is unmodifiable.
        try {
            keySet.add("delta");
            fail("keySet should be unmodifiable – add() must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            keySet.remove("alpha");
            fail("keySet should be unmodifiable – remove() must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that the returned set is a snapshot, not a live view.
        cache.put("delta", 4);
        assertFalse("Snapshot key set must not reflect later modifications", keySet.contains("delta"));
        assertEquals("Snapshot size must remain unchanged", 3, keySet.size());

        // No further checks are needed for the unmodifiable wrapper – the attempts above
        // already confirm the set cannot be altered.
    }
}
