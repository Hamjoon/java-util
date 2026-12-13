package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

/**
 * Fixed test for {@link LRUCache#keySet()}.
 *
 * The original test assumed that the {@code Set} returned by {@code keySet()}
 * was a live view that supported removal, and that it would automatically reflect
 * subsequent modifications to the cache.  In the current implementation
 * {@code keySet()} returns an unmodifiable snapshot of the keys, so removal
 * is not supported and the set does not update until {@code keySet()} is called
 * again.  This test has been rewritten to match that behaviour.
 */
public class LRUCache_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity larger than the number of entries we will add
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the key set view (snapshot)
        Set<String> keys = cache.keySet();

        // Basic sanity checks
        assertNotNull("keySet() should not return null", keys);
        assertEquals("keySet size should match number of entries", 3, keys.size());
        assertTrue("keySet should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Verify that the key set is *not* backed by the cache – removal via the set is unsupported
        try {
            keys.remove("b");
            fail("Removing a key via keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // The cache should still contain the key after the failed removal attempt
        assertTrue("Cache should still contain the key after failed removal", cache.containsKey("b"));
        assertEquals("Cache size should be unchanged after failed removal", 3, cache.size());

        // Adding a new entry to the cache should be reflected only after obtaining a fresh keySet
        cache.put("d", 4);
        Set<String> keysAfterAdd = cache.keySet();
        assertTrue("New keySet should contain newly added key", keysAfterAdd.contains("d"));
        assertEquals("New keySet size should be updated after addition", 4, keysAfterAdd.size());

        // Ensure the key set reflects the current state of the cache after a clear operation
        cache.clear();
        Set<String> keysAfterClear = cache.keySet();
        assertTrue("KeySet should be empty after cache.clear()", keysAfterClear.isEmpty());
        assertEquals("Cache size should be zero after clear", 0, cache.size());
    }
}
