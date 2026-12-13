package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code keySet()} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that the returned {@code Set} contains all keys
 * currently stored in the cache and that the iteration order of the
 * set reflects the cache's internal ordering (most‑recently‑used first,
 * least‑recently‑used last). This matches the actual behaviour of
 * {@code LockingLRUCacheStrategy.keySet()}.
 */
public class LockingLRUCacheStrategy_keySet_12_SDTest {

    @Test
    public void testKeySet() {
        // Create a cache with a modest capacity (the exact capacity is not critical for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put("A", 1);
        cache.put("B", 2);
        cache.put("C", 3);

        // Access 'B' to make it the most‑recently‑used entry.
        // This should move 'B' to the front of the internal ordering.
        cache.get("B");

        // Retrieve the key set view
        Set<String> keySet = cache.keySet();

        // The set must contain exactly the three keys we inserted
        assertEquals("Key set size should be 3", 3, keySet.size());

        // Verify the ordering: most‑recently‑used first, least‑recently‑used last.
        // After accessing 'B', the expected order is B (newest), C, A (oldest).
        assertThat("Key set should reflect MRU ordering",
                keySet,
                Matchers.contains("B", "C", "A"));
    }
}
