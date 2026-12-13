package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_2_STest {

    @Test
    public void testPut() {
        // Create a cache with a maximum size of 2 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Insert two entries; both should be present
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // Insert a third entry, causing the least‑recently‑used entry ("a") to be evicted
        cache.put("c", 3);
        assertNull("Entry 'a' should have been evicted", cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Update an existing key ("b") with a new value; this should also move it to most‑recently‑used
        cache.put("b", 20);
        assertEquals(Integer.valueOf(20), cache.get("b"));

        // Adding another entry now should evict the least‑recently‑used entry, which is "c"
        cache.put("d", 4);
        assertNull("Entry 'c' should have been evicted after updating 'b' and adding 'd'", cache.get("c"));
        assertEquals(Integer.valueOf(20), cache.get("b"));
        assertEquals(Integer.valueOf(4), cache.get("d"));
    }
}
