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

    @Test
    public void testKeySet() {
        // Create a cache with a generous max size.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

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

        // Also verify that the returned set is indeed wrapped by Collections.unmodifiableSet
        // (the concrete class is package‑private, so we check the behavior instead of the type).
        assertTrue("Returned set should be unmodifiable", Collections.unmodifiableSet(keySet) == keySet);
    }
}
