package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_SBTest {

    @Test
    public void testPut() {
        // Create a cache with a TTL of 1 second and a maximum size of 2 entries.
        TTLCache<String, String> cache = new TTLCache<>(1000L, 2);

        // 1. Inserting a new key should return null (no previous value).
        assertNull("First put should return null", cache.put("A", "valueA"));

        // 2. Inserting a second new key should also return null.
        assertNull("Second put should return null", cache.put("B", "valueB"));

        // 3. Updating an existing key should return the old value.
        assertEquals("Updating existing key should return old value",
                     "valueA", cache.put("A", "valueA2"));

        // 4. The cache size must not exceed the configured maxSize.
        assertEquals("Cache size should be maxSize after update", 2, cache.size());

        // 5. Adding a third key forces eviction of the least‑recently‑used entry.
        //    The LRU entry is "B" because "A" was accessed most recently in step 3.
        assertNull("Putting a new key when at maxSize should return null", cache.put("C", "valueC"));

        // 6. Verify that the LRU entry ("B") has been evicted.
        assertNull("Least recently used entry should have been evicted", cache.get("B"));

        // 7. Verify that the remaining entries are still present and correct.
        assertEquals("valueA2", cache.get("A"));
        assertEquals("valueC", cache.get("C"));

        // 8. The cache size should still be equal to maxSize.
        assertEquals("Cache size should remain at maxSize after eviction", 2, cache.size());
    }
}
