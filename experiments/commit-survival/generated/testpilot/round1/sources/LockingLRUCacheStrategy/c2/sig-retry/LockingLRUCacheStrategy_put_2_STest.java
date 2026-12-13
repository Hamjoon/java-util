package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LockingLRUCacheStrategy#put(Object, Object)}.
 *
 * The test verifies:
 * <ul>
 *   <li>Insertion of a new entry returns {@code null} and the entry can be retrieved.</li>
 *   <li>Updating an existing key returns the new value (as per current implementation) and the new value is stored.</li>
 *   <li>When the cache exceeds its maximum size, the least‑recently‑used entry is evicted.</li>
 * </ul>
 */
public class LockingLRUCacheStrategy_put_2_STest {

    @Test
    public void testPut() {
        // Create a cache with a maximum of 2 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert a new entry – expect null (no previous value) and successful retrieval.
        Integer result = cache.put("one", 1);
        assertNull("First insertion should return null", result);
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), cache.get("one"));

        // 2. Insert a second entry – also expect null.
        result = cache.put("two", 2);
        assertNull("Second insertion should return null", result);
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), cache.get("two"));

        // 3. Update an existing key – the current implementation returns the new value.
        result = cache.put("one", 10);
        assertEquals("Updating existing key should return the new value", Integer.valueOf(10), result);
        assertEquals("Updated value for key 'one' should be 10", Integer.valueOf(10), cache.get("one"));

        // At this point the cache contains "one" (most recently used) and "two".
        // 4. Insert a third distinct key – this should evict the LRU entry ("two").
        result = cache.put("three", 3);
        assertNull("Inserting a new key when capacity is full should return null", result);
        assertEquals("Value for key 'three' should be 3", Integer.valueOf(3), cache.get("three"));

        // Verify eviction: "two" should have been removed.
        assertNull("Least‑recently‑used entry 'two' should have been evicted", cache.get("two"));

        // Verify that the remaining entries are still accessible.
        assertEquals("Key 'one' should still be present", Integer.valueOf(10), cache.get("one"));
        assertEquals("Key 'three' should still be present", Integer.valueOf(3), cache.get("three"));
    }
}
