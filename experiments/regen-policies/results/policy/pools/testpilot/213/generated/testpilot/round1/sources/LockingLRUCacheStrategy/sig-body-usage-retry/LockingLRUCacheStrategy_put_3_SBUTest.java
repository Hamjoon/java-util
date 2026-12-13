package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_3_SBUTest {

    @Test
    public void testPut() {
        // Create an LRU cache with a capacity of 2 entries
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1️⃣ First insertion – should return null because the key was not present
        assertNull("First put should return null (new entry)", cache.put("A", "valueA"));

        // 2️⃣ Second insertion – also a new entry, so null again
        assertNull("Second put should return null (new entry)", cache.put("B", "valueB"));

        // 3️⃣ Update an existing key – Map semantics: put returns the *previous* value
        String returned = cache.put("A", "newValueA");
        assertEquals("Update should return the previous value", "valueA", returned);

        // Verify that the values stored are correct after the update
        assertEquals("newValueA", cache.get("A"));
        assertEquals("valueB",   cache.get("B"));

        // 4️⃣ Insert a third key, exceeding capacity.
        // The least‑recently‑used entry (key \"A\" in this implementation) must be evicted.
        assertNull("Put that triggers eviction should still return null", cache.put("C", "valueC"));

        // The evicted key should no longer be present
        assertNull("Evicted key should return null on get", cache.get("A"));

        // Remaining keys should still be accessible
        assertEquals("valueB", cache.get("B"));
        assertEquals("valueC", cache.get("C"));
    }
}
