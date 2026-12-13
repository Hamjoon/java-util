package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link LRUCache}.
 */
public class LRUCache_values_13_SBTest {

    @Test
    public void testValues() {
        // Create a small cache with a deterministic locking strategy.
        LRUCache<Integer, String> cache = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify that values() reflects the current contents.
        Collection<String> values = cache.values();
        assertThat(values, Matchers.hasSize(3));
        assertThat(values, Matchers.containsInAnyOrder("one", "two", "three"));

        // The collection returned by values() should be unmodifiable.
        try {
            values.add("four");
            fail("Expected UnsupportedOperationException when adding to values() collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Remove an entry from the cache and verify that values() updates accordingly.
        cache.remove(2);
        Collection<String> afterRemoval = cache.values();
        assertThat(afterRemoval, Matchers.hasSize(2));
        assertThat(afterRemoval, Matchers.containsInAnyOrder("one", "three"));
        assertFalse(afterRemoval.contains("two"));
    }
}
