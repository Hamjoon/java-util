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
        // Create a cache strategy with a small capacity.
        LockingLRUCacheStrategy<Integer, String> strategy = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        strategy.put(1, "one");
        strategy.put(2, "two");
        strategy.put(3, "three");

        // Verify that keySet reflects the inserted keys.
        Set<Integer> keys = strategy.keySet();
        assertEquals("keySet should contain three entries", 3, keys.size());
        assertTrue("keySet should contain key 1", keys.contains(1));
        assertTrue("keySet should contain key 2", keys.contains(2));
        assertTrue("keySet should contain key 3", keys.contains(3));
        assertThat(keys, Matchers.containsInAnyOrder(1, 2, 3));

        // Remove a key via the cache API and verify the view updates.
        strategy.remove(2);
        // Obtain a fresh view because the previous Set may be a snapshot.
        keys = strategy.keySet();
        assertFalse("keySet should no longer contain removed key 2", keys.contains(2));
        assertEquals("keySet size should shrink after removal", 2, keys.size());

        // Verify that the keySet view stays in sync after another removal performed through the view itself.
        boolean removed = keys.remove(1);
        assertTrue("Removing via keySet view should succeed", removed);
        assertNull("Cache should no longer contain value for key 1", strategy.get(1));
        assertFalse("keySet view should no longer contain key 1", keys.contains(1));
        assertEquals("keySet size should be 1 after second removal", 1, keys.size());

        // The keySet should be unmodifiable for addition – attempting to add should throw.
        try {
            keys.add(4);
            fail("Adding to the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Final sanity check: the remaining key should be 3.
        assertThat(strategy.keySet(), Matchers.contains(3));
    }
}
