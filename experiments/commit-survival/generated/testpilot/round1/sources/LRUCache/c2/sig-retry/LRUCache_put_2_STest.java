package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_2_STest {

    @Test
    public void testPut() {
        // Create an LRUCache with a maximum size of 2 entries
        LRUCache<Integer, String> cache = new LRUCache<>(2);

        // 1. Put a new entry – should return null (no previous value)
        assertNull("First put should return null", cache.put(1, "one"));
        assertEquals("one", cache.get(1));
        assertEquals(1, cache.size());

        // 2. Put a second entry – also should return null
        assertNull("Second put should return null", cache.put(2, "two"));
        assertEquals("two", cache.get(2));
        assertEquals(2, cache.size());

        // 3. Put a third entry – cache is full, LRU entry (key 1) should be evicted
        assertNull("Third put (new key) should return null", cache.put(3, "three"));
        assertNull("Key 1 should have been evicted", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());

        // 4. Update an existing key – the cache returns the *new* value on update
        String returned = cache.put(2, "TWO");
        assertEquals("When updating an existing key, put should return the new value", "TWO", returned);
        assertEquals("TWO", cache.get(2));
        assertEquals(2, cache.size());
    }
}
