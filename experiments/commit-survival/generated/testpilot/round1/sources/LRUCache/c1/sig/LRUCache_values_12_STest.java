package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests for {@link LRUCache#values()}.
 */
public class LRUCache_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache with a maximum size of 2 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify that values() reflects the two inserted values.
        Collection<Integer> values = cache.values();
        assertNotNull("values() must not return null", values);
        assertThat("Cache should contain exactly the inserted values",
                values, Matchers.containsInAnyOrder(1, 2));

        // Access 'a' to make it most‑recently used.
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Insert a third entry, which should evict the least‑recently used entry ('b').
        cache.put("c", 3);

        // Verify that the evicted value (2) is no longer present.
        values = cache.values();
        assertThat("After eviction, cache should contain values 1 and 3",
                values, Matchers.containsInAnyOrder(1, 3));
        assertFalse("Evicted value should not be present", values.contains(2));

        // Remove an entry directly from the cache and ensure the view updates.
        cache.remove("a");
        values = cache.values();
        assertThat("After removal, cache should contain only value 3",
                values, Matchers.contains(3));

        // Ensure that the collection returned by values() is live (modifications to the cache are reflected).
        cache.put("d", 4); // This will evict 'c' because capacity is 2.
        values = cache.values();
        assertThat("After adding a new entry, cache should contain values 3 and 4",
                values, Matchers.containsInAnyOrder(3, 4));
        assertFalse("Evicted value 1 should no longer be present", values.contains(1));
    }
}
