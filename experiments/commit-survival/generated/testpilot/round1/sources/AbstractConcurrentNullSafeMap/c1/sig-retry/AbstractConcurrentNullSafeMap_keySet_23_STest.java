package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code keySet()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_keySet_23_STest {

    @Test
    public void testKeySet() {
        // Create a concrete instance of the abstract map.
        // The concrete implementation lives in the sub‑package
        // {@code com.cedarsoftware.util.concurrent}.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new com.cedarsoftware.util.concurrent.ConcurrentNullSafeHashMap<>();

        // Populate the map.
        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the key set view.
        java.util.Set<String> keySet = map.keySet();

        // The key set must contain exactly the keys we added.
        assertThat(keySet, Matchers.containsInAnyOrder("alpha", "beta"));
        assertEquals(2, keySet.size());

        // Removing a key via the key set must affect the underlying map.
        assertTrue(keySet.remove("alpha"));
        assertFalse(map.containsKey("alpha"));
        assertEquals(1, map.size());
        assertThat(keySet, Matchers.contains("beta"));

        // Adding a new entry to the map must be reflected in the key set.
        map.put("gamma", 3);
        assertTrue(keySet.contains("gamma"));
        assertEquals(2, keySet.size());
        assertThat(keySet, Matchers.containsInAnyOrder("beta", "gamma"));

        // The key set must never contain null (the map is null‑safe).
        assertFalse(keySet.contains(null));
    }
}
