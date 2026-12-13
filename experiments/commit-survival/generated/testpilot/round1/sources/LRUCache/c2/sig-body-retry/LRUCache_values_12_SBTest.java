package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.util.Collection;
import java.util.Iterator;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code values()} view of {@link LRUCache}.
 */
public class LRUCache_values_12_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a maximum of 3 entries using the default (locking) strategy.
        LRUCache<Integer, String> cache = new LRUCache<>(
                3,
                new LockingLRUCacheStrategy<Integer, String>(3)
        );

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // 1) Verify that values() reflects all entries.
        Collection<String> values = cache.values();
        assertThat(values, Matchers.containsInAnyOrder("one", "two", "three"));
        assertEquals(3, values.size());

        // 2) Remove an entry via the iterator of the values view and verify the cache updates.
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            if ("two".equals(it.next())) {
                it.remove();               // should remove the mapping for key 2
                break;
            }
        }
        assertFalse("Key 2 should have been removed via values().remove()", cache.containsKey(2));
        assertEquals(2, cache.size());
        assertThat(cache.values(), Matchers.containsInAnyOrder("one", "three"));

        // 3) Add more entries to trigger eviction (capacity is 3).
        cache.put(4, "four");   // cache now holds 1,3,4
        cache.put(5, "five");   // exceeds capacity, LRU entry (key 1) should be evicted

        // Verify that the evicted entry is no longer present and the values view is correct.
        Collection<String> finalValues = cache.values();
        assertFalse("Evicted entry 'one' should not be present", finalValues.contains("one"));
        assertFalse("Previously removed entry 'two' should not be present", finalValues.contains("two"));
        assertThat(finalValues, Matchers.containsInAnyOrder("three", "four", "five"));
        assertEquals(3, finalValues.size());
    }
}
