package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_3_SBTest {

    @Test
    public void testPut() {
        // Create a cache with capacity 2
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert a new entry – should return null and be retrievable
        assertNull("First insertion should return null", cache.put("a", "1"));
        assertEquals("Value for key 'a' should be '1'", "1", cache.get("a"));

        // 2. Update the existing entry – should return the new value and move it to head
        String returned = cache.put("a", "2");
        assertEquals("Updating existing key should return the new value", "2", returned);
        assertEquals("Value for key 'a' should now be '2'", "2", cache.get("a"));

        // 3. Add a second distinct entry – still within capacity
        assertNull("Insertion of a new key should return null", cache.put("b", "B"));
        assertEquals("Value for key 'b' should be 'B'", "B", cache.get("b"));

        // 4. Add a third entry – this exceeds capacity and should evict the LRU entry.
        // After the previous steps, the order (most‑recent → least‑recent) is:
        //   b (head, just inserted), a (tail, LRU).
        // Adding "c" makes "a" the LRU and it should be evicted.
        assertNull("Insertion of a new key should return null", cache.put("c", "C"));
        assertEquals("Value for key 'c' should be 'C'", "C", cache.get("c"));

        // Verify eviction: key "a" should have been removed, "b" and "c" should still be present.
        assertNull("Key 'a' should have been evicted", cache.get("a"));
        assertEquals("Key 'b' should still be present with value 'B'", "B", cache.get("b"));
        assertEquals("Key 'c' should still be present with value 'C'", "C", cache.get("c"));
    }
}
