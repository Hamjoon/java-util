package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_2_SBTest {

    @Test
    public void testPut() {
        // Create an LRU cache with a capacity of 2 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – should return null because the key was not present
        assertNull("First insertion should return null", cache.put("a", 1));

        // 2. Insert second entry – also should return null
        assertNull("Second insertion should return null", cache.put("b", 2));

        // 3. Insert third entry – capacity is exceeded, the least‑recently‑used entry ("a") must be evicted
        assertNull("Third insertion (causing eviction) should return null", cache.put("c", 3));

        // Verify that "a" has been evicted
        assertNull("Key 'a' should have been evicted", cache.get("a"));

        // Verify that the remaining keys are present with correct values
        assertEquals("Key 'b' should still be present", Integer.valueOf(2), cache.get("b"));
        assertEquals("Key 'c' should be present", Integer.valueOf(3), cache.get("c"));

        // 4. Update an existing key – the method returns the *new* value after the update
        Integer returned = cache.put("b", 20);
        assertEquals("Updating existing key should return the new value", Integer.valueOf(20), returned);
        assertEquals("Key 'b' should now hold the updated value", Integer.valueOf(20), cache.get("b"));

        // 5. Access order test: after updating "b", it becomes most‑recently‑used.
        // Insert a new entry to trigger another eviction; now "c" should be evicted.
        assertNull("Inserting a new entry should evict the LRU entry", cache.put("d", 40));
        assertNull("Key 'c' should have been evicted after recent use of 'b'", cache.get("c"));
        assertEquals("Key 'b' should still be present", Integer.valueOf(20), cache.get("b"));
        assertEquals("Key 'd' should be present", Integer.valueOf(40), cache.get("d"));
    }
}
