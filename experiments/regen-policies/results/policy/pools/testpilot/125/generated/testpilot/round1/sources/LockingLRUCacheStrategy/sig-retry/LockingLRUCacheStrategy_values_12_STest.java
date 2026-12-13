package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.Collection;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategy_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache strategy with a maximum size of 2 entries.
        // The constructor of LockingLRUCacheStrategy expects three arguments:
        //   maxSize, lockCount (concurrency level) and the backing map.
        LockingLRUCacheStrategy<String, Integer> strategy =
                new LockingLRUCacheStrategy<>(2, 16, new ConcurrentHashMapNullSafe<>());

        // Populate the cache with two entries.
        strategy.put("a", 1);
        strategy.put("b", 2);

        // Verify that values() returns both inserted values.
        Collection<Integer> values = strategy.values();
        assertNotNull("values() should never return null", values);
        assertThat(values, containsInAnyOrder(1, 2));
        assertEquals("Cache should contain exactly 2 values", 2, values.size());

        // Insert a third entry – this should evict the least‑recently‑used entry.
        strategy.put("c", 3);

        // After eviction, the cache must still contain only 2 values.
        Collection<Integer> valuesAfterEviction = strategy.values();
        assertEquals("Cache size must stay at the configured max size", 2, valuesAfterEviction.size());

        // The evicted value (1) must no longer be present.
        assertFalse("Evicted value should not be present", valuesAfterEviction.contains(1));
        // The remaining values must be the ones that survived eviction.
        assertThat(valuesAfterEviction, containsInAnyOrder(2, 3));

        // Access 'b' to make it most‑recently used, then add another entry.
        strategy.get("b"); // touch 'b' to update its recency
        strategy.put("d", 4);

        // Now the least‑recently‑used entry ('c') should be evicted.
        Collection<Integer> finalValues = strategy.values();
        assertEquals("Cache size must remain constant", 2, finalValues.size());
        assertTrue("Value 2 (key 'b') must still be present", finalValues.contains(2));
        assertTrue("Value 4 (key 'd') must be present", finalValues.contains(4));
        assertFalse("Value 3 (key 'c') must have been evicted", finalValues.contains(3));
    }
}
